package dev.anvilcraft.lobsterplus.init;

import dev.anvilcraft.lobsterplus.LobsterPlus;
import dev.anvilcraft.lobsterplus.effect.AffinityMobEffect;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.effect.MobEffect;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import org.jspecify.annotations.NullMarked;

/**
 * 模组自定义药水效果注册表。
 */
@NullMarked
public final class ModMobEffects {
    private static final DeferredRegister<MobEffect> MOB_EFFECTS =
        DeferredRegister.create(Registries.MOB_EFFECT, LobsterPlus.MOD_ID);

    public static final DeferredHolder<MobEffect, MobEffect> AFFINITY =
        MOB_EFFECTS.register("affinity", AffinityMobEffect::new);

    private ModMobEffects() {
    }

    public static void register(IEventBus modEventBus) {
        MOB_EFFECTS.register(modEventBus);
    }
}
