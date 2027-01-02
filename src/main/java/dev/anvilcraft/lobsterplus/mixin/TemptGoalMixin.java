package dev.anvilcraft.lobsterplus.mixin;

import dev.anvilcraft.lobsterplus.init.ModMobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.goal.TemptGoal;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@NullMarked
@Mixin(TemptGoal.class)
public abstract class TemptGoalMixin {
    @Shadow
    @Final
    protected PathfinderMob mob;

    @Shadow
    protected @Nullable Player player;

    @Inject(method = "shouldFollow", at = @At("HEAD"), cancellable = true)
    private void lobsterplus$followAffinityPlayer(LivingEntity entity, CallbackInfoReturnable<Boolean> cir) {
        if ((this.mob instanceof Animal || !(this.mob instanceof Enemy))
            && entity instanceof Player targetPlayer
            && targetPlayer.hasEffect(ModMobEffects.AFFINITY)) {
            cir.setReturnValue(true);
        }
    }

    @Inject(method = "canScare", at = @At("HEAD"), cancellable = true)
    private void lobsterplus$preventScareWithAffinity(CallbackInfoReturnable<Boolean> cir) {
        if (this.player != null && this.player.hasEffect(ModMobEffects.AFFINITY)) {
            cir.setReturnValue(false);
        }
    }
}
