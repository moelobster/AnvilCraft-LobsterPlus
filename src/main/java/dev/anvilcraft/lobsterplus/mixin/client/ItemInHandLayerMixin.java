package dev.anvilcraft.lobsterplus.mixin.client;

import com.mojang.blaze3d.vertex.PoseStack;
import dev.anvilcraft.lobsterplus.client.GiantResinStaffClient;
import dev.anvilcraft.lobsterplus.init.ModItems;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.layers.ItemInHandLayer;
import net.minecraft.client.renderer.entity.state.ArmedEntityRenderState;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.item.ItemStack;
import org.jspecify.annotations.NullMarked;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@NullMarked
@Mixin(ItemInHandLayer.class)
public abstract class ItemInHandLayerMixin<S extends ArmedEntityRenderState> {
    @Inject(method = "submitArmWithItem", at = @At("HEAD"), cancellable = true)
    private void lobsterplus$skipHangingStaffInHand(
        S state,
        ItemStackRenderState item,
        ItemStack itemStack,
        HumanoidArm arm,
        PoseStack poseStack,
        SubmitNodeCollector submitNodeCollector,
        int lightCoords,
        CallbackInfo ci
    ) {
        HumanoidArm hangingArm = state.getRenderData(GiantResinStaffClient.HANGING_ARM_KEY);
        if (hangingArm == arm && itemStack.is(ModItems.GIANT_RESIN_STAFF)) {
            ci.cancel();
        }
    }
}
