package dev.anvilcraft.lobsterplus.preference;

import com.mojang.serialization.Codec;
import net.minecraft.util.StringRepresentable;
import org.jspecify.annotations.NullMarked;

/**
 * 玩家对单项食物属性的喜好倾向状态。
 */
@NullMarked
public enum PreferenceStance implements StringRepresentable {
    UNDECIDED("undecided"),
    LIKE("like"),
    DISLIKE("dislike");

    public static final Codec<PreferenceStance> CODEC = StringRepresentable.fromEnum(PreferenceStance::values);

    private final String serializedName;

    PreferenceStance(String serializedName) {
        this.serializedName = serializedName;
    }

    @Override
    public String getSerializedName() {
        return this.serializedName;
    }
}
