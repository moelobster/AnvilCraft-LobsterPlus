package dev.anvilcraft.lobsterplus.mixin.client;

import dev.anvilcraft.lobsterplus.client.GiantResinStaffClient;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.world.entity.HumanoidArm;
import org.jspecify.annotations.NullMarked;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@NullMarked
@Mixin(HumanoidModel.class)
public abstract class HumanoidModelMixin<T extends HumanoidRenderState> {
    @Shadow
    @Final
    public ModelPart rightArm;

    @Shadow
    @Final
    public ModelPart leftArm;

    @Inject(method = "setupAnim(Lnet/minecraft/client/renderer/entity/state/HumanoidRenderState;)V", at = @At("TAIL"))
    private void lobsterplus$raiseHangingArm(T state, CallbackInfo ci) {
        HumanoidArm hangingArm = state.getRenderData(GiantResinStaffClient.HANGING_ARM_KEY);
        if (hangingArm == null) {
            return;
        }
        ModelPart arm = hangingArm == HumanoidArm.RIGHT ? this.rightArm : this.leftArm;
        arm.xRot = (float) -Math.PI;
        arm.yRot = 0.0F;
        arm.zRot = 0.0F;
    }
}
