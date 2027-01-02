package dev.anvilcraft.lobsterplus.mixin;

import dev.anvilcraft.lobsterplus.init.ModDataAttachments;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@NullMarked
@Mixin(LevelChunk.class)
public abstract class LevelChunkMixin {
    @Inject(method = "setBlockState", at = @At("RETURN"))
    private void lobsterplus$cleanupSmearedRepeater(
        BlockPos pos,
        BlockState state,
        boolean isMoving,
        CallbackInfoReturnable<@Nullable BlockState> cir
    ) {
        @Nullable BlockState oldState = cir.getReturnValue();
        if (oldState == null || !oldState.is(Blocks.REPEATER) || state.is(Blocks.REPEATER)) {
            return;
        }
        LevelChunk thiz = (LevelChunk) (Object) this;
        if (thiz.hasData(ModDataAttachments.SMEARED_REPEATERS)
            && thiz.getData(ModDataAttachments.SMEARED_REPEATERS).remove(pos)) {
            thiz.setUnsaved(true);
        }
    }
}
