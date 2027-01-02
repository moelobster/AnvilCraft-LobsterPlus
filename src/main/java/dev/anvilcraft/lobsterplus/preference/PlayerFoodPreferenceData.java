package dev.anvilcraft.lobsterplus.preference;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.anvilcraft.lobsterplus.food.FoodAttribute;
import net.minecraft.util.RandomSource;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/**
 * 玩家全部食物属性的食用计数、喜爱或厌恶倾向与绑定事件存档数据。
 */
@NullMarked
public final class PlayerFoodPreferenceData {
    public static final MapCodec<PlayerFoodPreferenceData> MAP_CODEC = RecordCodecBuilder.mapCodec(instance ->
        instance.group(
            Codec.unboundedMap(FoodAttribute.CODEC, AttributePreferenceRecord.CODEC)
                .optionalFieldOf("records", Map.of())
                .forGetter(PlayerFoodPreferenceData::records)
        ).apply(instance, PlayerFoodPreferenceData::new)
    );

    private final EnumMap<FoodAttribute, AttributePreferenceRecord> records = new EnumMap<>(FoodAttribute.class);

    public PlayerFoodPreferenceData() {
    }

    public PlayerFoodPreferenceData(Map<FoodAttribute, AttributePreferenceRecord> initialRecords) {
        for (Map.Entry<FoodAttribute, AttributePreferenceRecord> entry : initialRecords.entrySet()) {
            if (entry.getValue().hasMemory()) {
                this.records.put(entry.getKey(), entry.getValue());
            }
        }
    }

    public Map<FoodAttribute, AttributePreferenceRecord> records() {
        return this.records;
    }

    public AttributePreferenceRecord get(FoodAttribute attribute) {
        return this.records.getOrDefault(attribute, AttributePreferenceRecord.EMPTY);
    }

    public void put(FoodAttribute attribute, AttributePreferenceRecord record) {
        if (!record.hasMemory()) {
            this.records.remove(attribute);
            return;
        }
        this.records.put(attribute, record);
    }

    /**
     * 随机遗忘一条已有食用记录或喜好倾向的属性。
     * 特殊属性仅清空计数与普通喜好倾向，其固有特殊事件保持生效。
     */
    public @Nullable FoodAttribute forgetRandom(RandomSource random) {
        List<FoodAttribute> candidates = new ArrayList<>();
        for (Map.Entry<FoodAttribute, AttributePreferenceRecord> entry : this.records.entrySet()) {
            if (entry.getValue().hasMemory()) {
                candidates.add(entry.getKey());
            }
        }
        if (candidates.isEmpty()) {
            return null;
        }
        FoodAttribute forgotten = candidates.get(random.nextInt(candidates.size()));
        this.records.remove(forgotten);
        return forgotten;
    }
}
