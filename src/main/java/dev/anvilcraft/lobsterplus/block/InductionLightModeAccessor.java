package dev.anvilcraft.lobsterplus.block;

import org.jspecify.annotations.NullMarked;

/**
 * 电感灯方块实体的扩展模式冷却复位接口，由 InductionLightBlockEntityMixin 实现。
 */
@NullMarked
public interface InductionLightModeAccessor {
    void lobsterplus$resetModeCooldown();
}
