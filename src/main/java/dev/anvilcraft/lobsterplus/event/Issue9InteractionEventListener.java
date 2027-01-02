package dev.anvilcraft.lobsterplus.event;

import dev.anvilcraft.lobsterplus.LobsterPlus;
import dev.anvilcraft.lobsterplus.attachment.InductionLightExtensionMode;
import dev.anvilcraft.lobsterplus.init.ModItems;
import dev.dubhe.anvilcraft.init.block.ModBlocks;
import dev.dubhe.anvilcraft.init.item.ModFoodItems;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.animal.cow.MushroomCow;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUtils;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import org.jspecify.annotations.NullMarked;

/**
 * 监听玩家与方块、实体的交互事件：
 * 处理阳光探测器/红石中继器糊虾滑、电感灯扩展模式切换以及名为 Xe_Kr 的成年哞菇取汤。
 */
@NullMarked
@EventBusSubscriber(modid = LobsterPlus.MOD_ID)
public final class Issue9InteractionEventListener {
    private static final String XE_KR_NAME = "Xe_Kr";

    private Issue9InteractionEventListener() {
    }

    @SubscribeEvent
    public static void onRightClickBlock(PlayerInteractEvent.RightClickBlock event) {
        Player player = event.getEntity();
        if (player.isSecondaryUseActive()) {
            return;
        }
        ItemStack stack = event.getItemStack();
        Level level = event.getLevel();
        BlockPos pos = event.getPos();
        if (stack.is(ModItems.SHRIMP_PASTE)) {
            if (ShrimpPasteSmearHandler.tryApplyShrimpPaste(level, pos, player, event.getHand(), stack, true)) {
                event.setCanceled(true);
                event.setCancellationResult(InteractionResult.SUCCESS);
            }
            return;
        }
        BlockState state = level.getBlockState(pos);
        if (!state.is(ModBlocks.INDUCTION_LIGHT)) {
            return;
        }
        if (stack.is(ModItems.COOKED_SHRIMP_PASTE)) {
            if (InductionLightModeHandler.trySetMode(level, pos, state, InductionLightExtensionMode.ANIMAL_MATURING)) {
                event.setCanceled(true);
                event.setCancellationResult(InteractionResult.SUCCESS);
            }
        } else if (stack.is(Items.HEART_OF_THE_SEA)) {
            if (InductionLightModeHandler.trySetMode(level, pos, state, InductionLightExtensionMode.FIRE_EXTINGUISHING)) {
                event.setCanceled(true);
                event.setCancellationResult(InteractionResult.SUCCESS);
            }
        }
    }

    @SubscribeEvent
    public static void onEntityInteract(PlayerInteractEvent.EntityInteract event) {
        if (!(event.getTarget() instanceof MushroomCow mooshroom)) {
            return;
        }
        if (mooshroom.isBaby()) {
            return;
        }
        Component customName = mooshroom.getCustomName();
        if (customName == null || !XE_KR_NAME.equals(customName.getString())) {
            return;
        }
        ItemStack stack = event.getItemStack();
        if (!stack.is(Items.BOWL)) {
            return;
        }
        event.setCanceled(true);
        event.setCancellationResult(InteractionResult.SUCCESS);
        if (!event.getLevel().isClientSide()) {
            ItemStack filled = ItemUtils.createFilledResult(
                stack,
                event.getEntity(),
                new ItemStack(ModFoodItems.BEEF_MUSHROOM_STEW.get()),
                false
            );
            event.getEntity().setItemInHand(event.getHand(), filled);
            mooshroom.playSound(SoundEvents.MOOSHROOM_MILK, 1f, 1f);
        }
    }
}
