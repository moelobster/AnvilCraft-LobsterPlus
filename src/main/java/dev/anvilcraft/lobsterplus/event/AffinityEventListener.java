package dev.anvilcraft.lobsterplus.event;

import dev.anvilcraft.lobsterplus.LobsterPlus;
import dev.anvilcraft.lobsterplus.effect.AffinityPacifier;
import dev.anvilcraft.lobsterplus.init.ModMobEffects;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.EnderManAngerEvent;
import net.neoforged.neoforge.event.entity.living.LivingChangeTargetEvent;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.living.MobEffectEvent;
import org.jspecify.annotations.NullMarked;

/**
 * 亲和效果的生物仇恨与激怒拦截事件监听器。
 */
@NullMarked
@EventBusSubscriber(modid = LobsterPlus.MOD_ID)
public final class AffinityEventListener {
    private AffinityEventListener() {
    }

    @SubscribeEvent
    public static void onAffinityAdded(MobEffectEvent.Added event) {
        MobEffectInstance effectInstance = event.getEffectInstance();
        if (!effectInstance.is(ModMobEffects.AFFINITY)) {
            return;
        }
        if (event.getEntity() instanceof Player player && player.level() instanceof ServerLevel serverLevel) {
            AffinityPacifier.pacifyNearbyMobs(serverLevel, player);
        }
    }

    @SubscribeEvent
    public static void onLivingChangeTarget(LivingChangeTargetEvent event) {
        if (!(event.getEntity() instanceof Mob)) {
            return;
        }
        if (event.getNewAboutToBeSetTarget() instanceof Player player && player.hasEffect(ModMobEffects.AFFINITY)) {
            event.setNewAboutToBeSetTarget(null);
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public static void onEndermanAnger(EnderManAngerEvent event) {
        if (event.getPlayer().hasEffect(ModMobEffects.AFFINITY)) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public static void onLivingDamagedByAffinityPlayer(LivingDamageEvent.Post event) {
        if (!(event.getEntity() instanceof Mob mob)) {
            return;
        }
        if (event.getSource().getEntity() instanceof Player player && player.hasEffect(ModMobEffects.AFFINITY)) {
            AffinityPacifier.pacifyMobAgainst(mob, player);
        }
    }
}
