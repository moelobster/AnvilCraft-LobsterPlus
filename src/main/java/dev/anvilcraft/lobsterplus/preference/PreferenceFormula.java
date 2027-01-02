package dev.anvilcraft.lobsterplus.preference;

import org.jspecify.annotations.NullMarked;

/**
 * 食物喜好系统的数值换算公式，负责效果时长与属性强度分级计算。
 */
@NullMarked
public final class PreferenceFormula {
    public static final int AWAKENING_THRESHOLD = 4;
    public static final int MAX_TIERED_AMPLIFIER = 7;
    public static final int MAX_EERIE_LEVEL = 5;

    private PreferenceFormula() {
    }

    /**
     * 根据食用次数计算效果持续时间（单位 tick），对应公式为 {@code sqrt(x)} 秒。
     */
    public static int effectDurationTicks(int eatenCount) {
        if (eatenCount <= 0) {
            return 1;
        }
        return Math.max(1, (int) Math.round(Math.sqrt(eatenCount) * 20d));
    }

    /**
     * 按 2 的幂次分界将食物属性强度换算为药水效果倍率（0 对应 1 级，最高 7 对应 8 级）。
     * 分界为：小于 8 为 1 级，8 到 15 为 2 级，16 到 31 为 3 级，依次类推，512 及以上为 8 级。
     */
    public static int tieredAmplifier(int intensity) {
        if (intensity < 8) {
            return 0;
        }
        int level = 2 + (31 - Integer.numberOfLeadingZeros(intensity >> 3));
        return Math.min(MAX_TIERED_AMPLIFIER, level - 1);
    }

    /**
     * 将诡异属性强度换算为不祥之兆倍率（1 到 5 级对应 0 到 4）。
     */
    public static int eerieAmplifier(int intensity) {
        return Math.clamp(intensity, 1, MAX_EERIE_LEVEL) - 1;
    }
}
