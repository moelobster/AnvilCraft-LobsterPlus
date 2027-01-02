package dev.anvilcraft.lobsterplus.mixin;

import dev.anvilcraft.lobsterplus.init.ModDataAttachments;
import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RepeaterBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.status.ChunkStatus;
import org.jspecify.annotations.NullMarked;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@NullMarked
@Mixin(RepeaterBlock.class)
public abstract class RepeaterBlockMixin {
    @Inject(method = "isLocked", at = @At("HEAD"), cancellable = true)
    private void lobsterplus$lockSmearedRepeater(
        LevelReader level,
        BlockPos pos,
        BlockState state,
        CallbackInfoReturnable<Boolean> cir
    ) {
        if (!state.is(Blocks.REPEATER)) {
            return;
        }
        ChunkAccess chunk = level.getChunk(
            SectionPos.blockToSectionCoord(pos.getX()),
            SectionPos.blockToSectionCoord(pos.getZ()),
            ChunkStatus.FULL,
            false
        );
        if (chunk != null
            && chunk.hasData(ModDataAttachments.SMEARED_REPEATERS)
            && chunk.getData(ModDataAttachments.SMEARED_REPEATERS).contains(pos)) {
            cir.setReturnValue(true);
        }
    }
}
