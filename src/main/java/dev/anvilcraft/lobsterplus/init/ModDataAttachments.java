package dev.anvilcraft.lobsterplus.init;

import com.mojang.serialization.Codec;
import dev.anvilcraft.lobsterplus.LobsterPlus;
import dev.anvilcraft.lobsterplus.attachment.InductionLightExtensionMode;
import dev.anvilcraft.lobsterplus.attachment.ResinHangState;
import dev.anvilcraft.lobsterplus.attachment.SmearedRepeaterSet;
import dev.anvilcraft.lobsterplus.preference.PlayerFoodPreferenceData;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.attachment.AttachmentSyncHandler;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.attachment.IAttachmentHolder;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;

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

    public static final DeferredHolder<AttachmentType<?>, AttachmentType<Boolean>> DAYLIGHT_DETECTOR_SMEARED =
        ATTACHMENT_TYPES.register(
            "daylight_detector_smeared",
            () -> AttachmentType.builder(() -> false)
                .serialize(Codec.BOOL.fieldOf("smeared"), Boolean::booleanValue)
                .sync(new AttachmentSyncHandler<>() {
                    @Override
                    public void write(RegistryFriendlyByteBuf buf, Boolean attachment, boolean initialSync) {
                        buf.writeBoolean(attachment);
                    }

                    @Override
                    public Boolean read(
                        IAttachmentHolder holder,
                        RegistryFriendlyByteBuf buf,
                        @Nullable Boolean previousValue
                    ) {
                        boolean value = buf.readBoolean();
                        refreshClientBlockEntityModel(holder);
                        return value;
                    }
                })
                .build()
        );

    public static final DeferredHolder<AttachmentType<?>, AttachmentType<SmearedRepeaterSet>> SMEARED_REPEATERS =
        ATTACHMENT_TYPES.register(
            "smeared_repeaters",
            () -> AttachmentType.builder(SmearedRepeaterSet::new)
                .serialize(SmearedRepeaterSet.MAP_CODEC, set -> !set.isEmpty())
                .build()
        );

    public static final DeferredHolder<AttachmentType<?>, AttachmentType<InductionLightExtensionMode>> INDUCTION_LIGHT_MODE =
        ATTACHMENT_TYPES.register(
            "induction_light_mode",
            () -> AttachmentType.builder(() -> InductionLightExtensionMode.NONE)
                .serialize(
                    InductionLightExtensionMode.CODEC.fieldOf("mode"),
                    mode -> mode != InductionLightExtensionMode.NONE
                )
                .sync(new AttachmentSyncHandler<>() {
                    @Override
                    public void write(
                        RegistryFriendlyByteBuf buf,
                        InductionLightExtensionMode attachment,
                        boolean initialSync
                    ) {
                        InductionLightExtensionMode.STREAM_CODEC.encode(buf, attachment);
                    }

                    @Override
                    public InductionLightExtensionMode read(
                        IAttachmentHolder holder,
                        RegistryFriendlyByteBuf buf,
                        @Nullable InductionLightExtensionMode previousValue
                    ) {
                        InductionLightExtensionMode value = InductionLightExtensionMode.STREAM_CODEC.decode(buf);
                        refreshClientBlockEntityModel(holder);
                        return value;
                    }
                })
                .build()
        );

    private static void refreshClientBlockEntityModel(IAttachmentHolder holder) {
        if (holder instanceof BlockEntity blockEntity) {
            Level level = blockEntity.getLevel();
            if (level != null && level.isClientSide()) {
                blockEntity.requestModelDataUpdate();
                level.sendBlockUpdated(
                    blockEntity.getBlockPos(),
                    blockEntity.getBlockState(),
                    blockEntity.getBlockState(),
                    Block.UPDATE_IMMEDIATE
                );
            }
        }
    }
    public static void register(IEventBus modEventBus) {
        ATTACHMENT_TYPES.register(modEventBus);
    }
}
