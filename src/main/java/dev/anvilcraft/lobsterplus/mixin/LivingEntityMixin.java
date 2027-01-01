package dev.anvilcraft.lobsterplus.mixin;

import dev.anvilcraft.lobsterplus.physics.HorizontalMomentum;
import net.minecraft.world.entity.LivingEntity;
import org.jspecify.annotations.NullMarked;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@NullMarked
@Mixin(LivingEntity.class)
public abstract class LivingEntityMixin {
    @ModifyVariable(method = "travelInAir", at = @At("STORE"), ordinal = 3)
    private float lobsterplus$preserveHorizontalMomentum(float friction) {
        LivingEntity thiz = (LivingEntity) (Object) this;
        if (HorizontalMomentum.isOnMomentumBlock(thiz)) {
            return 1.0F;
        }
        return friction;
    }
}
