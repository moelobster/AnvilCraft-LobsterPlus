package dev.anvilcraft.lobsterplus.preference;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import org.jspecify.annotations.NullMarked;

import java.util.Optional;

/**
 * 玩家针对单个食物属性的持久化记录。
 */
@NullMarked
public record AttributePreferenceRecord(
    int count,
    PreferenceStance stance,
    Optional<PreferenceEffect> boundEffect
) {
    public static final AttributePreferenceRecord EMPTY =
        new AttributePreferenceRecord(0, PreferenceStance.UNDECIDED, Optional.empty());

    public static final Codec<AttributePreferenceRecord> CODEC = RecordCodecBuilder.create(instance -> instance.group(
        Codec.INT.optionalFieldOf("count", 0).forGetter(AttributePreferenceRecord::count),
        PreferenceStance.CODEC.optionalFieldOf("stance", PreferenceStance.UNDECIDED)
            .forGetter(AttributePreferenceRecord::stance),
        PreferenceEffect.CODEC.optionalFieldOf("bound_effect")
            .forGetter(AttributePreferenceRecord::boundEffect)
    ).apply(instance, AttributePreferenceRecord::new));

    public boolean hasMemory() {
        return this.count > 0 || this.stance != PreferenceStance.UNDECIDED || this.boundEffect.isPresent();
    }
}
