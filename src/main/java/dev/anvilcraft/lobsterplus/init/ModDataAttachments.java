package dev.anvilcraft.lobsterplus.init;

import dev.anvilcraft.lobsterplus.LobsterPlus;
import dev.anvilcraft.lobsterplus.attachment.ResinHangState;
import dev.anvilcraft.lobsterplus.preference.PlayerFoodPreferenceData;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;
import org.jspecify.annotations.NullMarked;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

@NullMarked
public class ModDataAttachments {
    private static final DeferredRegister<AttachmentType<?>> ATTACHMENT_TYPES = DeferredRegister.create(
        NeoForgeRegistries.Keys.ATTACHMENT_TYPES,
        LobsterPlus.MOD_ID
    );

    public static final DeferredHolder<AttachmentType<?>, AttachmentType<ResinHangState>> RESIN_HANG_STATE =
        ATTACHMENT_TYPES.register(
            "resin_hang_state",
            () -> AttachmentType.builder(() -> ResinHangState.INACTIVE)
                .sync(ResinHangState.STREAM_CODEC)
                .build()
        );

    public static final DeferredHolder<AttachmentType<?>, AttachmentType<Integer>> HANG_FALL_GRACE_TICKS =
        ATTACHMENT_TYPES.register(
            "hang_fall_grace_ticks",
            () -> AttachmentType.builder(() -> 0).build()
        );

    public static final DeferredHolder<AttachmentType<?>, AttachmentType<PlayerFoodPreferenceData>> FOOD_PREFERENCE =
        ATTACHMENT_TYPES.register(
            "food_preference",
            () -> AttachmentType.builder(() -> new PlayerFoodPreferenceData())
                .serialize(PlayerFoodPreferenceData.MAP_CODEC)
                .copyOnDeath()
                .build()
        );

    public static final DeferredHolder<AttachmentType<?>, AttachmentType<Set<UUID>>> ANVIL_FORGET_HIT_PLAYERS =
        ATTACHMENT_TYPES.register(
            "anvil_forget_hit_players",
            () -> AttachmentType.<Set<UUID>>builder(() -> new HashSet<>()).build()
        );

    public static void register(IEventBus modEventBus) {
        ATTACHMENT_TYPES.register(modEventBus);
    }
}
