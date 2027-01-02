package dev.anvilcraft.lobsterplus.event;

import dev.anvilcraft.lobsterplus.attachment.InductionLightExtensionMode;
import dev.anvilcraft.lobsterplus.attachment.SmearedRepeaterSet;
import dev.anvilcraft.lobsterplus.init.ModDataAttachments;
import dev.anvilcraft.lobsterplus.init.ModItems;
import dev.dubhe.anvilcraft.init.block.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.core.particles.ItemParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RepeaterBlock;
import net.minecraft.world.level.block.entity.DaylightDetectorBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.status.ChunkStatus;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;

/**
 * 虾滑涂抹方块统一处理器，同时服务手持虾滑右键与投掷虾滑弹射物命中。
 */
@NullMarked
public final class ShrimpPasteSmearHandler {
    private ShrimpPasteSmearHandler() {
    }

    /**
     * 尝试对目标方块执行一次糊虾滑操作。
     * 返回 true 表示目标方块属于支持糊虾滑的类型并已接管交互。
     */
    public static boolean tryApplyShrimpPaste(
        Level level,
        BlockPos pos,
        @Nullable Player player,
        @Nullable InteractionHand hand,
        ItemStack stack,
        boolean consumeItem
    ) {
        BlockState state = level.getBlockState(pos);
        if (state.is(Blocks.DAYLIGHT_DETECTOR)) {
            return applyToDaylightDetector(level, pos, player, stack, consumeItem);
        }
        if (state.is(Blocks.REPEATER)) {
            return applyToRepeater(level, pos, state, player, stack, consumeItem);
        }
        if (state.is(ModBlocks.INDUCTION_LIGHT)) {
            return InductionLightModeHandler.trySetMode(
                level,
                pos,
                state,
                InductionLightExtensionMode.ANIMAL_BREEDING
            );
        }
        return false;
    }

    private static boolean applyToDaylightDetector(
        Level level,
        BlockPos pos,
        @Nullable Player player,
        ItemStack stack,
        boolean consumeItem
    ) {
        if (level.isClientSide()) {
            return true;
        }
        if (!(level.getBlockEntity(pos) instanceof DaylightDetectorBlockEntity detector)) {
            return false;
        }
        if (detector.hasData(ModDataAttachments.DAYLIGHT_DETECTOR_SMEARED)
            && detector.getData(ModDataAttachments.DAYLIGHT_DETECTOR_SMEARED)) {
            return true;
        }
        detector.setData(ModDataAttachments.DAYLIGHT_DETECTOR_SMEARED, true);
        detector.setChanged();
        consumeIfNeeded(player, stack, consumeItem);
        playSmearFeedback(level, pos, 0.42d);
        return true;
    }

    private static boolean applyToRepeater(
        Level level,
        BlockPos pos,
        BlockState state,
        @Nullable Player player,
        ItemStack stack,
        boolean consumeItem
    ) {
        if (level.isClientSide()) {
            return true;
        }
        ChunkAccess chunk = level.getChunk(
            SectionPos.blockToSectionCoord(pos.getX()),
            SectionPos.blockToSectionCoord(pos.getZ()),
            ChunkStatus.FULL,
            false
        );
        if (chunk == null) {
            return false;
        }
        SmearedRepeaterSet smearedSet = chunk.getData(ModDataAttachments.SMEARED_REPEATERS);
        if (smearedSet.contains(pos)) {
            return true;
        }
        smearedSet.add(pos);
        chunk.markUnsaved();
        if (!state.getValue(RepeaterBlock.LOCKED)) {
            level.setBlockAndUpdate(pos, state.setValue(RepeaterBlock.LOCKED, true));
        }
        consumeIfNeeded(player, stack, consumeItem);
        playSmearFeedback(level, pos, 0.2d);
        return true;
    }

    private static void consumeIfNeeded(@Nullable Player player, ItemStack stack, boolean consumeItem) {
        if (consumeItem && player != null && !stack.isEmpty()) {
            stack.consume(1, player);
        }
    }

    private static void playSmearFeedback(Level level, BlockPos pos, double yOffset) {
        level.playSound(null, pos, SoundEvents.SLIME_SQUISH, SoundSource.BLOCKS, 0.8f, 1.1f);
        if (level instanceof ServerLevel serverLevel) {
            ItemParticleOption particle = new ItemParticleOption(
                ParticleTypes.ITEM,
                ItemStackTemplate.fromNonEmptyStack(new ItemStack(ModItems.SHRIMP_PASTE.get()))
            );
            serverLevel.sendParticles(
                particle,
                pos.getX() + 0.5d,
                pos.getY() + yOffset,
                pos.getZ() + 0.5d,
                10,
                0.22d,
                0.08d,
                0.22d,
                0.04d
            );
        }
    }
}
