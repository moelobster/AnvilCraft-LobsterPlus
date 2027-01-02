package dev.anvilcraft.lobsterplus.mixin.client;

import dev.anvilcraft.lobsterplus.client.GiantResinStaffClient;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import org.jspecify.annotations.NullMarked;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@NullMarked
@Mixin(HumanoidModel.class)
public abstract class HumanoidModelMixin<T extends LivingEntity> {
    @Shadow
    @Final
    public ModelPart rightArm;

    @Shadow
    @Final
    public ModelPart leftArm;

    @Inject(method = "setupAnim(Lnet/minecraft/world/entity/LivingEntity;FFFFF)V", at = @At("TAIL"))
    private void lobsterplus$raiseHangingArm(
        T entity,
        float limbSwing,
        float limbSwingAmount,
        float ageInTicks,
        float netHeadYaw,
        float headPitch,
        CallbackInfo ci
    ) {
        if (!(entity instanceof Player player)) {
            return;
        }
        HumanoidArm hangingArm = GiantResinStaffClient.getHangingArm(player);
        if (hangingArm == null) {
            return;
        }
        ModelPart arm = hangingArm == HumanoidArm.RIGHT ? this.rightArm : this.leftArm;
        arm.xRot = (float) -Math.PI;
        arm.yRot = 0f;
        arm.zRot = 0f;
    }
}
