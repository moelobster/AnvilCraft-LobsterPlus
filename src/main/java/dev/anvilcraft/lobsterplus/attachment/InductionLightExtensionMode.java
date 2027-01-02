package dev.anvilcraft.lobsterplus.attachment;

import com.mojang.serialization.Codec;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.ByIdMap;
import net.minecraft.util.StringRepresentable;
import org.jspecify.annotations.NullMarked;

import java.util.function.IntFunction;

/**
 * 电感灯在虾+模组中新增的扩展工作模式。
 * 通过 BlockEntity 附件持久化与同步，不改动 AnvilCraft 原版 LightColor 枚举与方块状态。
 */
@NullMarked
public enum InductionLightExtensionMode implements StringRepresentable {
    NONE("none", 1, 0),
    ANIMAL_BREEDING("animal_breeding", 16, 1200),
    ANIMAL_MATURING("animal_maturing", 16, 100),
    FIRE_EXTINGUISHING("fire_extinguishing", 16, 100);

    public static final Codec<InductionLightExtensionMode> CODEC =
        StringRepresentable.fromEnum(InductionLightExtensionMode::values);
    private static final IntFunction<InductionLightExtensionMode> BY_ID = ByIdMap.continuous(
        InductionLightExtensionMode::ordinal,
        values(),
        ByIdMap.OutOfBoundsStrategy.ZERO
    );
    public static final StreamCodec<ByteBuf, InductionLightExtensionMode> STREAM_CODEC =
        ByteBufCodecs.idMapper(BY_ID, InductionLightExtensionMode::ordinal);

    private final String serializedName;
    private final int dissipation;
    private final int intervalTicks;

    InductionLightExtensionMode(String serializedName, int dissipation, int intervalTicks) {
        this.serializedName = serializedName;
        this.dissipation = dissipation;
        this.intervalTicks = intervalTicks;
    }

    @Override
    public String getSerializedName() {
        return this.serializedName;
    }

    public int getDissipation() {
        return this.dissipation;
    }

    public int getIntervalTicks() {
        return this.intervalTicks;
    }

    /**
     * 计算幼年动物在生物催熟模式下单次触发后的新年龄值。
     * 将剩余生长时间减少 20% 并至少推进 1 tick，避免临近成年时整秒截断失效。
     */
    public static int computeMaturingAge(int currentAge) {
        if (currentAge >= 0) {
            return currentAge;
        }
        int remainingTicks = -currentAge;
        int reduction = Math.max(1, (int) Math.round(remainingTicks * 0.2d));
        return Math.min(0, currentAge + reduction);
    }
}
