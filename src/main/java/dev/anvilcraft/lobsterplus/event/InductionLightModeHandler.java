package dev.anvilcraft.lobsterplus.event;

import dev.anvilcraft.lobsterplus.attachment.InductionLightExtensionMode;
import dev.anvilcraft.lobsterplus.block.InductionLightModeAccessor;
import dev.anvilcraft.lobsterplus.init.ModDataAttachments;
import dev.dubhe.anvilcraft.block.entity.InductionLightBlockEntity;
import dev.dubhe.anvilcraft.block.power.consumer.InductionLightBlock;
import dev.dubhe.anvilcraft.block.state.LightColor;
import dev.dubhe.anvilcraft.init.block.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import org.jspecify.annotations.NullMarked;

/**
 * 统一处理电感灯扩展模式的切换与复位逻辑，供玩家右键交互与投掷虾滑命中共同调用。
 */
@NullMarked
public final class InductionLightModeHandler {
    private InductionLightModeHandler() {
    }

    public static boolean trySetMode(
        Level level,
        BlockPos pos,
        BlockState state,
        InductionLightExtensionMode mode
    ) {
        if (!state.is(ModBlocks.INDUCTION_LIGHT)) {
            return false;
        }
        if (level.isClientSide()) {
            return true;
        }
        if (!(level.getBlockEntity(pos) instanceof InductionLightBlockEntity blockEntity)) {
            return false;
        }
        if (state.getValue(InductionLightBlock.COLOR) != LightColor.PRIMARY) {
            level.setBlockAndUpdate(pos, state.setValue(InductionLightBlock.COLOR, LightColor.PRIMARY));
        }
        blockEntity.setData(ModDataAttachments.INDUCTION_LIGHT_MODE, mode);
        if (blockEntity instanceof InductionLightModeAccessor accessor) {
            accessor.lobsterplus$resetModeCooldown();
        }
        blockEntity.setChanged();
        if (blockEntity.getGrid() != null) {
            blockEntity.getGrid().markChanged();
        }
        playSwitchFeedback(level, pos, mode);
        return true;
    }

    public static void clearExtensionMode(Level level, BlockPos pos) {
        if (level.isClientSide()) {
            return;
        }
        if (!(level.getBlockEntity(pos) instanceof InductionLightBlockEntity blockEntity)) {
            return;
        }
        if (!blockEntity.hasData(ModDataAttachments.INDUCTION_LIGHT_MODE)) {
            return;
        }
        if (blockEntity.getData(ModDataAttachments.INDUCTION_LIGHT_MODE) == InductionLightExtensionMode.NONE) {
            return;
        }
        blockEntity.setData(ModDataAttachments.INDUCTION_LIGHT_MODE, InductionLightExtensionMode.NONE);
        if (blockEntity instanceof InductionLightModeAccessor accessor) {
            accessor.lobsterplus$resetModeCooldown();
        }
        blockEntity.setChanged();
        if (blockEntity.getGrid() != null) {
            blockEntity.getGrid().markChanged();
        }
    }

    private static void playSwitchFeedback(Level level, BlockPos pos, InductionLightExtensionMode mode) {
        SoundEvent sound = mode == InductionLightExtensionMode.FIRE_EXTINGUISHING
            ? SoundEvents.CONDUIT_ACTIVATE
            : SoundEvents.SLIME_SQUISH;
        level.playSound(null, pos, sound, SoundSource.BLOCKS, 0.8f, 1.1f);
        if (level instanceof ServerLevel serverLevel) {
            serverLevel.sendParticles(
                ParticleTypes.HAPPY_VILLAGER,
                pos.getX() + 0.5d,
                pos.getY() + 0.5d,
                pos.getZ() + 0.5d,
                6,
                0.25d,
                0.25d,
                0.25d,
                0.02d
            );
        }
    }
}
