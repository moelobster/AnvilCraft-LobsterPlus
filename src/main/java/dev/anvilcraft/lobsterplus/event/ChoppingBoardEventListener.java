package dev.anvilcraft.lobsterplus.event;

import dev.anvilcraft.lobsterplus.LobsterPlus;
import dev.anvilcraft.lobsterplus.block.ChoppingBoardBlock;
import dev.anvilcraft.lobsterplus.block.entity.ChoppingBoardBlockEntity;
import dev.anvilcraft.lobsterplus.init.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import org.jspecify.annotations.NullMarked;

/**
 * 菜板建造交互监听器，处理手持去皮原木右键加工台 - 冲压将其转化为加工台 - 菜板。
 */
@NullMarked
@EventBusSubscriber(modid = LobsterPlus.MOD_ID)
public final class ChoppingBoardEventListener {
    private ChoppingBoardEventListener() {
    }

    @SubscribeEvent
    public static void onRightClickStampingPlatform(PlayerInteractEvent.RightClickBlock event) {
        Level level = event.getLevel();
        BlockPos pos = event.getPos();
        BlockState state = level.getBlockState(pos);
        if (!state.is(dev.dubhe.anvilcraft.init.block.ModBlocks.STAMPING_PLATFORM.get())) {
            return;
        }
        Player player = event.getEntity();
        if (player.isSecondaryUseActive()) {
            return;
        }
        ItemStack stack = event.getItemStack();
        if (!ChoppingBoardBlockEntity.isStrippedLog(stack)) {
            return;
        }
        if (!level.isClientSide()) {
            boolean waterlogged = state.hasProperty(BlockStateProperties.WATERLOGGED)
                && state.getValue(BlockStateProperties.WATERLOGGED);
            BlockState boardState = ModBlocks.CHOPPING_BOARD.getDefaultState()
                .setValue(ChoppingBoardBlock.WATERLOGGED, waterlogged);
            if (level.setBlock(pos, boardState, Block.UPDATE_ALL)) {
                if (level.getBlockEntity(pos) instanceof ChoppingBoardBlockEntity board) {
                    board.setWood(stack.copyWithCount(1));
                }
                if (!player.hasInfiniteMaterials()) {
                    stack.shrink(1);
                }
                level.playSound(null, pos, SoundEvents.AXE_STRIP.value(), SoundSource.BLOCKS, 1f, 1f);
            }
        }
        event.setCanceled(true);
        event.setCancellationResult(level.isClientSide() ? InteractionResult.SUCCESS : InteractionResult.SUCCESS_SERVER);
    }
}
