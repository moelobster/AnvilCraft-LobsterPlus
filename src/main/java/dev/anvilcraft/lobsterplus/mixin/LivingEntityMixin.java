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
import org.spongepowered.asm.mixin.injection.Slice;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@NullMarked
@Mixin(LivingEntity.class)
public abstract class LivingEntityMixin {
    @ModifyVariable(
        method = "travel",
        at = @At("STORE"),
        slice = @Slice(
            from = @At(
                value = "INVOKE",
                target = "Lnet/minecraft/world/level/block/state/BlockState;getFriction(Lnet/minecraft/world/level/LevelReader;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/entity/Entity;)F"
            ),
            to = @At(
                value = "INVOKE",
                target = "Lnet/minecraft/world/entity/LivingEntity;handleRelativeFrictionAndCalculateMovement(Lnet/minecraft/world/phys/Vec3;F)Lnet/minecraft/world/phys/Vec3;"
            )
        ),
        ordinal = 1
    )
    private float lobsterplus$preserveHorizontalMomentum(float friction) {
        LivingEntity thiz = (LivingEntity) (Object) this;
        if (HorizontalMomentum.isOnMomentumBlock(thiz)) {
            return 1f;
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
