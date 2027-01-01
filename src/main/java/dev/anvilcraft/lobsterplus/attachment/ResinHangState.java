package dev.anvilcraft.lobsterplus.attachment;

import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.InteractionHand;
import org.jspecify.annotations.NullMarked;

/**
 * 玩家使用巨型树脂杖悬挂在方块下表面时的同步状态。
 */
@NullMarked
public record ResinHangState(boolean active, BlockPos anchorPos, InteractionHand hand) {
    public static final ResinHangState INACTIVE = new ResinHangState(false, BlockPos.ZERO, InteractionHand.MAIN_HAND);

    private static final StreamCodec<RegistryFriendlyByteBuf, InteractionHand> HAND_STREAM_CODEC =
        ByteBufCodecs.idMapper(
            ordinal -> ordinal == 1 ? InteractionHand.OFF_HAND : InteractionHand.MAIN_HAND,
            InteractionHand::ordinal
        ).cast();

    public static final StreamCodec<RegistryFriendlyByteBuf, ResinHangState> STREAM_CODEC = StreamCodec.composite(
        ByteBufCodecs.BOOL,
        ResinHangState::active,
        BlockPos.STREAM_CODEC,
        ResinHangState::anchorPos,
        HAND_STREAM_CODEC,
        ResinHangState::hand,
        ResinHangState::new
    );
}
