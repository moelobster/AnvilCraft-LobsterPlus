package dev.anvilcraft.lobsterplus.mixin;

import dev.anvilcraft.lobsterplus.init.ModMobEffects;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.sensing.TemptingSensor;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import org.jspecify.annotations.NullMarked;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@NullMarked
@Mixin(TemptingSensor.class)
public abstract class TemptingSensorMixin {
    @Inject(method = "playerHoldingTemptation", at = @At("HEAD"), cancellable = true)
    private void lobsterplus$temptByAffinity(
        PathfinderMob mob,
        Player player,
        CallbackInfoReturnable<Boolean> cir
    ) {
        if (!(mob instanceof Enemy) && player.hasEffect(ModMobEffects.AFFINITY)) {
            cir.setReturnValue(true);
        }
    }
}
