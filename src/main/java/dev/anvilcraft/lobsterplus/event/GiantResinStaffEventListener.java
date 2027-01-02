package dev.anvilcraft.lobsterplus.event;

import dev.anvilcraft.lobsterplus.LobsterPlus;
import dev.anvilcraft.lobsterplus.attachment.ResinHangState;
import dev.anvilcraft.lobsterplus.init.ModDataAttachments;
import dev.anvilcraft.lobsterplus.init.ModItems;
import dev.anvilcraft.lobsterplus.item.GiantResinBlockItem;
import dev.anvilcraft.lobsterplus.item.GiantResinStaffItem;
import dev.anvilcraft.lobsterplus.mixin.ServerGamePacketListenerImplAccessor;
import dev.dubhe.anvilcraft.block.item.HasMobBlockItem;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.AnvilUpdateEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.living.LivingFallEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import org.jspecify.annotations.NullMarked;

/**
 * 巨型树脂杖相关事件处理：双材料铁砧修复、摔落与动能免伤、右键生物捕获、悬挂缓降物理与解除。
 */
@NullMarked
@EventBusSubscriber(modid = LobsterPlus.MOD_ID)
public class GiantResinStaffEventListener {
    private static final int LANDING_GRACE_TICKS = 5;

    @SubscribeEvent
    public static void onAnvilUpdate(AnvilUpdateEvent event) {
        ItemStack left = event.getLeft();
        ItemStack right = event.getRight();
        if (!left.is(ModItems.GIANT_RESIN_STAFF) || !left.isDamaged() || right.isEmpty()) {
            return;
        }
        int repairPerItem;
        if (right.is(dev.dubhe.anvilcraft.init.item.ModItems.RESIN.get())) {
            repairPerItem = GiantResinStaffItem.RESIN_REPAIR_AMOUNT;
        } else if (right.is(dev.dubhe.anvilcraft.init.block.ModBlocks.RESIN_BLOCK.asItem())) {
            repairPerItem = GiantResinStaffItem.RESIN_BLOCK_REPAIR_AMOUNT;
        } else {
            return;
        }

        int damage = left.getDamageValue();
        int needed = (damage + repairPerItem - 1) / repairPerItem;
        int materialCost = Math.min(right.getCount(), needed);
        if (materialCost <= 0) {
            return;
        }

        ItemStack output = left.copy();
        output.setDamageValue(Math.max(0, damage - materialCost * repairPerItem));

        int baseCost = left.getOrDefault(DataComponents.REPAIR_COST, 0);
        int renameCost = 0;
        String newName = event.getName();
        if (newName != null && !newName.isBlank()) {
            if (!newName.equals(left.getHoverName().getString())) {
                output.set(DataComponents.CUSTOM_NAME, Component.literal(newName));
                renameCost = 1;
            }
        } else if (left.has(DataComponents.CUSTOM_NAME)) {
            output.remove(DataComponents.CUSTOM_NAME);
            renameCost = 1;
        }

        int nextRepairCost = baseCost * 2 + 1;
        output.set(DataComponents.REPAIR_COST, nextRepairCost);
        int totalXpCost = Math.max(1, baseCost + materialCost + renameCost);

        event.setOutput(output);
        event.setMaterialCost(materialCost);
        event.setCost(totalXpCost);
    }

    @SubscribeEvent
    public static void onLivingIncomingDamage(LivingIncomingDamageEvent event) {
        if (!(event.getEntity() instanceof Player player)) {
            return;
        }
        DamageSource source = event.getSource();
        if (!source.is(DamageTypeTags.IS_FALL) && !source.is(DamageTypes.FLY_INTO_WALL)) {
            return;
        }
        if (isHoldingStaff(player) || isProtectedByHang(player)) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public static void onLivingFall(LivingFallEvent event) {
        if (!(event.getEntity() instanceof Player player)) {
            return;
        }
        if (isHoldingStaff(player) || isProtectedByHang(player)) {
            event.setDamageMultiplier(0f);
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public static void onEntityInteract(PlayerInteractEvent.EntityInteract event) {
        ItemStack stack = event.getItemStack();
        if (!stack.is(ModItems.GIANT_RESIN_STAFF)) {
            return;
        }
        Entity target = event.getTarget();
        if (!(target instanceof Mob mob)) {
            return;
        }
        Player player = event.getEntity();
        if (!HasMobBlockItem.canMobBeSaved(mob, player, null)) {
            return;
        }
        Level level = event.getLevel();
        if (level.isClientSide) {
            GiantResinBlockItem.playResinPlaceSound(
                level,
                player,
                mob.getOnPos(),
                dev.dubhe.anvilcraft.init.block.ModBlocks.RESIN_BLOCK.getDefaultState()
            );
        } else {
            ItemStack resinStack = dev.dubhe.anvilcraft.init.block.ModBlocks.RESIN_BLOCK.asStack();
            HasMobBlockItem.saveMobInItem(level, mob, player, resinStack);
            stack.hurtAndBreak(
                GiantResinStaffItem.CAPTURE_DURABILITY_COST,
                player,
                LivingEntity.getSlotForHand(event.getHand())
            );
        }
        event.setCancellationResult(InteractionResult.SUCCESS);
        event.setCanceled(true);
    }

    @SubscribeEvent
    public static void onPlayerTickPre(PlayerTickEvent.Pre event) {
        Player player = event.getEntity();
        int grace = player.getData(ModDataAttachments.HANG_FALL_GRACE_TICKS);
        if (grace > 0) {
            player.setData(ModDataAttachments.HANG_FALL_GRACE_TICKS, grace - 1);
        }

        ResinHangState state = player.getData(ModDataAttachments.RESIN_HANG_STATE);
        if (!state.active()) {
            return;
        }
        if (!canMaintainHang(player, state)) {
            releaseHang(player, false);
            return;
        }

        BlockPos anchorPos = state.anchorPos();
        double anchorCenterX = anchorPos.getX() + 0.5;
        double anchorCenterZ = anchorPos.getZ() + 0.5;
        player.setNoGravity(true);
        player.resetFallDistance();
        player.setPos(anchorCenterX, player.getY(), anchorCenterZ);
        player.setDeltaMovement(0d, -GiantResinStaffItem.DESCENT_SPEED_PER_TICK, 0d);
    }

    @SubscribeEvent
    public static void onPlayerTickPost(PlayerTickEvent.Post event) {
        Player player = event.getEntity();
        ResinHangState state = player.getData(ModDataAttachments.RESIN_HANG_STATE);
        if (!state.active()) {
            return;
        }

        BlockPos anchorPos = state.anchorPos();
        double anchorCenterX = anchorPos.getX() + 0.5;
        double anchorCenterZ = anchorPos.getZ() + 0.5;
        player.setPos(anchorCenterX, player.getY(), anchorCenterZ);
        player.setDeltaMovement(0d, -GiantResinStaffItem.DESCENT_SPEED_PER_TICK, 0d);
        player.resetFallDistance();
        if (player instanceof ServerPlayer serverPlayer) {
            ((ServerGamePacketListenerImplAccessor) serverPlayer.connection).lobsterplus$setAboveGroundTickCount(0);
        }

        if (player.onGround() || player.verticalCollisionBelow) {
            releaseHang(player, true);
            return;
        }
        double dropHeight = anchorPos.getY() - (player.getY() + player.getBbHeight());
        if (dropHeight > GiantResinStaffItem.MAX_HANG_DROP_HEIGHT) {
            releaseHang(player, false);
        }
    }

    @SubscribeEvent
    public static void onPlayerDeath(LivingDeathEvent event) {
        if (event.getEntity() instanceof Player player && player.getData(ModDataAttachments.RESIN_HANG_STATE).active()) {
            releaseHang(player, false);
        }
    }

    @SubscribeEvent
    public static void onPlayerChangedDimension(PlayerEvent.PlayerChangedDimensionEvent event) {
        Player player = event.getEntity();
        if (player.getData(ModDataAttachments.RESIN_HANG_STATE).active()) {
            releaseHang(player, false);
        }
    }

    @SubscribeEvent
    public static void onPlayerLoggedOut(PlayerEvent.PlayerLoggedOutEvent event) {
        Player player = event.getEntity();
        if (player.getData(ModDataAttachments.RESIN_HANG_STATE).active()) {
            releaseHang(player, false);
        }
    }

    private static boolean canMaintainHang(Player player, ResinHangState state) {
        if (!player.isAlive() || player.isSpectator()) {
            return false;
        }
        if (!player.getItemInHand(state.hand()).is(ModItems.GIANT_RESIN_STAFF)) {
            return false;
        }
        BlockPos anchorPos = state.anchorPos();
        Level level = player.level();
        if (!level.isLoaded(anchorPos)) {
            return false;
        }
        return level.getBlockState(anchorPos).isFaceSturdy(level, anchorPos, Direction.DOWN);
    }

    private static void releaseHang(Player player, boolean grantFallImmunity) {
        player.setData(ModDataAttachments.RESIN_HANG_STATE, ResinHangState.INACTIVE);
        player.setNoGravity(false);
        if (grantFallImmunity) {
            player.resetFallDistance();
            player.setData(ModDataAttachments.HANG_FALL_GRACE_TICKS, LANDING_GRACE_TICKS);
            Vec3 movement = player.getDeltaMovement();
            player.setDeltaMovement(movement.x, 0d, movement.z);
        }
    }

    private static boolean isHoldingStaff(Player player) {
        return player.getItemInHand(InteractionHand.MAIN_HAND).is(ModItems.GIANT_RESIN_STAFF)
            || player.getItemInHand(InteractionHand.OFF_HAND).is(ModItems.GIANT_RESIN_STAFF);
    }

    private static boolean isProtectedByHang(Player player) {
        return player.getData(ModDataAttachments.RESIN_HANG_STATE).active()
            || player.getData(ModDataAttachments.HANG_FALL_GRACE_TICKS) > 0;
    }
}
