package dev.anvilcraft.lobsterplus.mixin;

import dev.anvilcraft.lobsterplus.init.ModDataAttachments;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.DaylightDetectorBlock;
import net.minecraft.world.level.block.entity.DaylightDetectorBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import org.jspecify.annotations.NullMarked;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@NullMarked
@Mixin(DaylightDetectorBlock.class)
public abstract class DaylightDetectorBlockMixin {
    @Inject(method = "updateSignalStrength", at = @At("HEAD"), cancellable = true)
    private static void lobsterplus$lockSmearedSignal(
        BlockState state,
        Level level,
        BlockPos pos,
        CallbackInfo ci
    ) {
        if (level.getBlockEntity(pos) instanceof DaylightDetectorBlockEntity detector
            && detector.hasData(ModDataAttachments.DAYLIGHT_DETECTOR_SMEARED)
            && detector.getData(ModDataAttachments.DAYLIGHT_DETECTOR_SMEARED)) {
            ci.cancel();
        }
    }

    @Inject(method = "useWithoutItem", at = @At("HEAD"), cancellable = true)
    private void lobsterplus$preventInvertWhenSmeared(
        BlockState state,
        Level level,
        BlockPos pos,
        Player player,
        BlockHitResult hitResult,
        CallbackInfoReturnable<InteractionResult> cir
    ) {
        if (level.getBlockEntity(pos) instanceof DaylightDetectorBlockEntity detector
            && detector.hasData(ModDataAttachments.DAYLIGHT_DETECTOR_SMEARED)
            && detector.getData(ModDataAttachments.DAYLIGHT_DETECTOR_SMEARED)) {
            cir.setReturnValue(InteractionResult.PASS);
        }
    }
}
