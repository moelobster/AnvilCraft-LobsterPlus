package dev.anvilcraft.lobsterplus.mixin;

import dev.anvilcraft.lobsterplus.init.ModMobEffects;
import dev.anvilcraft.lobsterplus.physics.HorizontalMomentum;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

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

    @Inject(method = "canAttack(Lnet/minecraft/world/entity/LivingEntity;)Z", at = @At("HEAD"), cancellable = true)
    private void lobsterplus$blockAttackOnAffinityPlayer(
        LivingEntity target,
        CallbackInfoReturnable<Boolean> cir
    ) {
        LivingEntity thiz = (LivingEntity) (Object) this;
        if (thiz instanceof Mob && target instanceof Player player && player.hasEffect(ModMobEffects.AFFINITY)) {
            cir.setReturnValue(false);
        }
    }

    @Inject(method = "setLastHurtByMob", at = @At("HEAD"), cancellable = true)
    private void lobsterplus$preventAngerFromAffinityPlayer(
        @Nullable LivingEntity hurtBy,
        CallbackInfo ci
    ) {
        LivingEntity thiz = (LivingEntity) (Object) this;
        if (thiz instanceof Mob && hurtBy instanceof Player player && player.hasEffect(ModMobEffects.AFFINITY)) {
            ci.cancel();
        }
    }
}
