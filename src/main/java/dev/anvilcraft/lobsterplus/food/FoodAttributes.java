package dev.anvilcraft.lobsterplus.food;

import com.mojang.serialization.Codec;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;

import java.util.Collections;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.Map;

/**
 * 不可变食物属性强度集合，用于存储物品或调味料携带的全部属性与对应正整数强度。
 */
@NullMarked
public final class FoodAttributes {
    public static final FoodAttributes EMPTY = new FoodAttributes(Map.of());

    public static final Codec<FoodAttributes> CODEC = Codec.unboundedMap(FoodAttribute.CODEC, Codec.INT)
        .xmap(FoodAttributes::of, FoodAttributes::values);

    public static final StreamCodec<ByteBuf, FoodAttributes> STREAM_CODEC = ByteBufCodecs
        .map(HashMap::new, FoodAttribute.STREAM_CODEC, ByteBufCodecs.VAR_INT)
        .map(FoodAttributes::of, attributes -> new HashMap<>(attributes.values));

    private final Map<FoodAttribute, Integer> values;

    private FoodAttributes(Map<FoodAttribute, Integer> values) {
        if (values.isEmpty()) {
            this.values = Map.of();
        } else {
            EnumMap<FoodAttribute, Integer> copy = new EnumMap<>(FoodAttribute.class);
            for (Map.Entry<FoodAttribute, Integer> entry : values.entrySet()) {
                int intensity = entry.getValue();
                if (intensity > 0) {
                    copy.put(entry.getKey(), intensity);
                }
            }
            this.values = copy.isEmpty() ? Map.of() : Collections.unmodifiableMap(copy);
        }
    }

    public static FoodAttributes of(Map<FoodAttribute, Integer> map) {
        if (map.isEmpty()) {
            return EMPTY;
        }
        FoodAttributes attributes = new FoodAttributes(map);
        return attributes.values.isEmpty() ? EMPTY : attributes;
    }

    public static Builder builder() {
        return new Builder();
    }

    public Map<FoodAttribute, Integer> values() {
        return this.values;
    }

    public boolean isEmpty() {
        return this.values.isEmpty();
    }

    public int getIntensity(FoodAttribute attribute) {
        return this.values.getOrDefault(attribute, 0);
    }

    /**
     * 将另一组属性按同名相加合并，强度上限钳制至 {@link Integer#MAX_VALUE}。
     */
    public FoodAttributes mergeAdd(FoodAttributes other) {
        if (other.isEmpty()) {
            return this;
        }
        if (this.isEmpty()) {
            return other;
        }
        EnumMap<FoodAttribute, Integer> merged = new EnumMap<>(FoodAttribute.class);
        merged.putAll(this.values);
        for (Map.Entry<FoodAttribute, Integer> entry : other.values.entrySet()) {
            long sum = (long) merged.getOrDefault(entry.getKey(), 0) + entry.getValue();
            int clamped = sum > Integer.MAX_VALUE ? Integer.MAX_VALUE : (int) sum;
            if (clamped > 0) {
                merged.put(entry.getKey(), clamped);
            }
        }
        return new FoodAttributes(merged);
    }

    @Override
    public boolean equals(@Nullable Object obj) {
        if (this == obj) {
            return true;
        }
        if (!(obj instanceof FoodAttributes other)) {
            return false;
        }
        return this.values.equals(other.values);
    }

    @Override
    public int hashCode() {
        return this.values.hashCode();
    }

    @Override
    public String toString() {
        return "FoodAttributes" + this.values;
    }

    public static final class Builder {
        private final EnumMap<FoodAttribute, Integer> values = new EnumMap<>(FoodAttribute.class);

        private Builder() {
        }

        public Builder add(FoodAttribute attribute, int intensity) {
            if (intensity <= 0) {
                return this;
            }
            long sum = (long) this.values.getOrDefault(attribute, 0) + intensity;
            this.values.put(attribute, sum > Integer.MAX_VALUE ? Integer.MAX_VALUE : (int) sum);
            return this;
        }

        public FoodAttributes build() {
            return FoodAttributes.of(this.values);
        }
    }
}
