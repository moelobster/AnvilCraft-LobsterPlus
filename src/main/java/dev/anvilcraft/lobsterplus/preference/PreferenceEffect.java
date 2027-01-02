package dev.anvilcraft.lobsterplus.preference;

import com.mojang.serialization.Codec;
import dev.anvilcraft.lobsterplus.init.ModMobEffects;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import org.jspecify.annotations.NullMarked;

import java.util.List;

/**
 * 玩家喜爱与厌恶属性可绑定的事件池定义。
 */
@NullMarked
public enum PreferenceEffect implements StringRepresentable {
    SPEED("speed", PreferenceStance.LIKE, true),
    NIGHT_VISION("night_vision", PreferenceStance.LIKE, false),
    AFFINITY("affinity", PreferenceStance.LIKE, false),
    BLINDNESS("blindness", PreferenceStance.DISLIKE, false),
    NAUSEA("nausea", PreferenceStance.DISLIKE, false),
    WEAKNESS("weakness", PreferenceStance.DISLIKE, true);

    public static final Codec<PreferenceEffect> CODEC = StringRepresentable.fromEnum(PreferenceEffect::values);

    private static final List<PreferenceEffect> LIKE_POOL = List.of(SPEED, NIGHT_VISION, AFFINITY);
    private static final List<PreferenceEffect> DISLIKE_POOL = List.of(BLINDNESS, NAUSEA, WEAKNESS);

    private final String serializedName;
    private final PreferenceStance stance;
    private final boolean tieredStrength;

    PreferenceEffect(String serializedName, PreferenceStance stance, boolean tieredStrength) {
        this.serializedName = serializedName;
        this.stance = stance;
        this.tieredStrength = tieredStrength;
    }

    @Override
    public String getSerializedName() {
        return this.serializedName;
    }

    public PreferenceStance stance() {
        return this.stance;
    }

    public boolean isTieredStrength() {
        return this.tieredStrength;
    }

    public Holder<MobEffect> mobEffect() {
        return switch (this) {
            case SPEED -> MobEffects.MOVEMENT_SPEED;
            case NIGHT_VISION -> MobEffects.NIGHT_VISION;
            case AFFINITY -> ModMobEffects.AFFINITY;
            case BLINDNESS -> MobEffects.BLINDNESS;
            case NAUSEA -> MobEffects.CONFUSION;
            case WEAKNESS -> MobEffects.WEAKNESS;
        };
    }

    public Component displayName() {
        return this.mobEffect().value().getDisplayName();
    }

    /**
     * 对目标玩家施加当前绑定事件对应的药水效果。
     */
    public void applyTo(ServerPlayer player, int eatenCount, int attributeIntensity) {
        int durationTicks = PreferenceFormula.effectDurationTicks(eatenCount);
        int amplifier = this.tieredStrength ? PreferenceFormula.tieredAmplifier(attributeIntensity) : 0;
        player.addEffect(new MobEffectInstance(this.mobEffect(), durationTicks, amplifier));
    }

    public static PreferenceEffect pickRandom(PreferenceStance stance, RandomSource random) {
        List<PreferenceEffect> pool = stance == PreferenceStance.LIKE ? LIKE_POOL : DISLIKE_POOL;
        return pool.get(random.nextInt(pool.size()));
    }
}
