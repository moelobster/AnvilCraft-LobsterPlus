package dev.anvilcraft.lobsterplus.effect;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import org.jspecify.annotations.NullMarked;

/**
 * 亲和药水效果，吸引友好动物主动跟随，并阻止敌对与中立生物攻击或激怒携带者。
 */
@NullMarked
public class AffinityMobEffect extends MobEffect {
    public AffinityMobEffect() {
        super(MobEffectCategory.BENEFICIAL, 0xFF9EC4);
    }

    @Override
    public boolean shouldApplyEffectTickThisTick(int duration, int amplifier) {
        return duration % 5 == 0;
    }

    @Override
    public boolean applyEffectTick(LivingEntity entity, int amplifier) {
        if (entity instanceof Player player && entity.level() instanceof ServerLevel level) {
            AffinityPacifier.pacifyNearbyMobs(level, player);
        }
        return true;
    }
}
