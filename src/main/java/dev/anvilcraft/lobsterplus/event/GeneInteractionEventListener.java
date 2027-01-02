package dev.anvilcraft.lobsterplus.event;

import dev.anvilcraft.lobsterplus.LobsterPlus;
import dev.anvilcraft.lobsterplus.block.entity.GeneWeaverBlockEntity;
import dev.anvilcraft.lobsterplus.block.gene.AbstractGeneSegmentBlock;
import dev.anvilcraft.lobsterplus.init.ModBlocks;
import dev.anvilcraft.lobsterplus.init.ModItems;
import dev.anvilcraft.lobsterplus.item.GeneSegmentBlockItem;
import dev.anvilcraft.lobsterplus.item.ShrimpPasteStaffItem;
import dev.anvilcraft.lobsterplus.item.component.GeneBindingData;
import dev.dubhe.anvilcraft.api.event.AnvilEvent;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import org.jspecify.annotations.NullMarked;

/**
 * 湿件与基因链服务端事件监听器，负责铁砧砸击织因机触发转译、虾滑杖潜行破坏及基因段坐标绑定交互。
 */
@NullMarked
@EventBusSubscriber(modid = LobsterPlus.MOD_ID)
public final class GeneInteractionEventListener {
    private GeneInteractionEventListener() {
    }

    @SubscribeEvent
    public static void onAnvilLandOnGeneWeaver(AnvilEvent.OnLand event) {
        ServerLevel level = event.getLevel();
        BlockPos weaverPos = event.getPos().below();
        if (!level.getBlockState(weaverPos).is(ModBlocks.GENE_WEAVER)) {
            return;
        }
        if (level.getBlockEntity(weaverPos) instanceof GeneWeaverBlockEntity weaver) {
            weaver.tryLaunchCore(level);
        }
    }

    @SubscribeEvent(priority = EventPriority.HIGH)
    public static void onLeftClickBlock(PlayerInteractEvent.LeftClickBlock event) {
        Player player = event.getEntity();
        ItemStack stack = player.getMainHandItem();
        if (!isLeftBindableSegment(stack)) {
            return;
        }
        Level level = event.getLevel();
        BlockPos targetPos = event.getPos();
        BlockState targetState = level.getBlockState(targetPos);
        if (!(targetState.getBlock() instanceof AbstractGeneSegmentBlock)) {
            return;
        }

        // 无论客户端还是服务端均取消左键破坏，仅在 START 阶段于服务端更新绑定组件
        event.setCanceled(true);
        if (level.isClientSide() || event.getAction() != PlayerInteractEvent.LeftClickBlock.Action.START) {
            return;
        }

        GeneBindingData current = GeneSegmentBlockItem.getBinding(stack);
        if (stack.is(ModBlocks.MODIFY_GENE_SEGMENT.asItem())) {
            GeneSegmentBlockItem.setBinding(stack, current.withFirst(targetPos));
            notifyBinding(player, level, targetPos, "message.anvilcraft_lobsterplus.gene.bound_read", targetPos);
            return;
        }
        if (stack.is(ModBlocks.JUMP_GENE_SEGMENT.asItem())) {
            GeneSegmentBlockItem.setBinding(stack, current.withFirst(targetPos));
            notifyBinding(player, level, targetPos, "message.anvilcraft_lobsterplus.gene.bound_jump", targetPos);
            return;
        }
        if (stack.is(ModBlocks.TRANSPORT_GENE_SEGMENT.asItem())) {
            if (!targetState.is(ModBlocks.NUTRITION_GENE_SEGMENT)) {
                player.sendOverlayMessage(
                    Component.translatable("message.anvilcraft_lobsterplus.gene.require_nutrition")
                );
                return;
            }
            GeneSegmentBlockItem.setBinding(stack, current.withFirst(targetPos));
            notifyBinding(player, level, targetPos, "message.anvilcraft_lobsterplus.gene.bound_source", targetPos);
            return;
        }
        if (stack.is(ModBlocks.WETWARE_CORE_GENE_SEGMENT.asItem())) {
            GeneBindingData.ToggleResult toggle = current.toggleOrderedPair(targetPos);
            GeneSegmentBlockItem.setBinding(stack, toggle.data());
            switch (toggle.action()) {
                case BOUND_FIRST -> notifyBinding(
                    player,
                    level,
                    targetPos,
                    "message.anvilcraft_lobsterplus.gene.bound_operand_1",
                    targetPos
                );
                case BOUND_SECOND -> notifyBinding(
                    player,
                    level,
                    targetPos,
                    "message.anvilcraft_lobsterplus.gene.bound_operand_2",
                    targetPos
                );
                case REMOVED -> notifyBinding(
                    player,
                    level,
                    targetPos,
                    "message.anvilcraft_lobsterplus.gene.unbound_target",
                    targetPos
                );
                case FULL -> player.sendOverlayMessage(
                    Component.translatable("message.anvilcraft_lobsterplus.gene.wetware_binding_full")
                );
            }
        }
    }

    @SubscribeEvent(priority = EventPriority.HIGH)
    public static void onRightClickBlock(PlayerInteractEvent.RightClickBlock event) {
        Player player = event.getEntity();
        Level level = event.getLevel();
        BlockPos targetPos = event.getPos();
        BlockState targetState = level.getBlockState(targetPos);
        if (!(targetState.getBlock() instanceof AbstractGeneSegmentBlock)) {
            return;
        }

        InteractionHand hand = event.getHand();
        ItemStack stack = player.getItemInHand(hand);

        if (stack.is(ModItems.SHRIMP_PASTE_STAFF) && player.isSecondaryUseActive()) {
            InteractionResult result = ShrimpPasteStaffItem.tryHarvestGeneSegment(level, targetPos, player, hand, stack);
            if (result.consumesAction()) {
                event.setCanceled(true);
                event.setCancellationResult(result);
            }
            return;
        }

        if (player.isSecondaryUseActive()) {
            return;
        }

        if (stack.is(ModBlocks.MODIFY_GENE_SEGMENT.asItem())) {
            if (!level.isClientSide()) {
                GeneBindingData current = GeneSegmentBlockItem.getBinding(stack);
                GeneSegmentBlockItem.setBinding(stack, current.withSecond(targetPos));
                notifyBinding(player, level, targetPos, "message.anvilcraft_lobsterplus.gene.bound_write", targetPos);
            }
            event.setCanceled(true);
            event.setCancellationResult(level.isClientSide() ? InteractionResult.SUCCESS : InteractionResult.SUCCESS_SERVER);
            return;
        }

        if (stack.is(ModBlocks.TRANSPORT_GENE_SEGMENT.asItem())
            && targetState.is(ModBlocks.NUTRITION_GENE_SEGMENT)
            && !player.getOffhandItem().is(ModItems.SHRIMP_PASTE_STAFF)) {
            if (!level.isClientSide()) {
                GeneBindingData current = GeneSegmentBlockItem.getBinding(stack);
                GeneSegmentBlockItem.setBinding(stack, current.withSecond(targetPos));
                notifyBinding(player, level, targetPos, "message.anvilcraft_lobsterplus.gene.bound_dest", targetPos);
            }
            event.setCanceled(true);
            event.setCancellationResult(level.isClientSide() ? InteractionResult.SUCCESS : InteractionResult.SUCCESS_SERVER);
        }
    }

    private static boolean isLeftBindableSegment(ItemStack stack) {
        return stack.is(ModBlocks.MODIFY_GENE_SEGMENT.asItem())
            || stack.is(ModBlocks.WETWARE_CORE_GENE_SEGMENT.asItem())
            || stack.is(ModBlocks.JUMP_GENE_SEGMENT.asItem())
            || stack.is(ModBlocks.TRANSPORT_GENE_SEGMENT.asItem());
    }

    private static void notifyBinding(Player player, Level level, BlockPos soundPos, String langKey, BlockPos targetPos) {
        level.playSound(null, soundPos, SoundEvents.EXPERIENCE_ORB_PICKUP, SoundSource.PLAYERS, 0.45f, 1.35f);
        player.sendOverlayMessage(
            Component.translatable(langKey, targetPos.getX(), targetPos.getY(), targetPos.getZ())
        );
    }
}
