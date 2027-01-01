package dev.anvilcraft.lobsterplus.physics;

import org.jspecify.annotations.NullMarked;

/**
 * 离散 tick 垂直运动学求解器。
 * 考虑 Minecraft 每 tick 固定的重力与垂直空气阻力，用二分搜索求得精确达到目标高度所需的初始向上速度。
 */
@NullMarked
public final class BounceKinematics {
    public static final double FALLING_BLOCK_GRAVITY = 0.04;
    public static final double VERTICAL_AIR_DRAG = 0.98;
    private static final int BINARY_SEARCH_STEPS = 52;
    private static final int MAX_SIMULATION_TICKS = 4000;

    private BounceKinematics() {
    }

    /**
     * 求解实体上升至目标高度所需的初始向上速度。
     *
     * @param targetHeight      目标上升高度（格）
     * @param gravity           每 tick 重力加速度
     * @param drag              每 tick 垂直阻力系数
     * @param gravityBeforeMove 下落方块为 true（先减重力再位移再乘阻力）；生物实体为 false（先位移再减重力再乘阻力）
     * @return 所需的初始垂直速度（格/tick）
     */
    public static double solveBounceVelocity(
        double targetHeight,
        double gravity,
        double drag,
        boolean gravityBeforeMove
    ) {
        if (targetHeight <= 0d || gravity <= 0d || drag <= 0d || drag > 1d) {
            return 0d;
        }
        double lo = 0d;
        double hi = Math.sqrt(2d * gravity * targetHeight) * 2d + 1d;
        while (simulateApexHeight(hi, gravity, drag, gravityBeforeMove) < targetHeight) {
            hi *= 2d;
        }
        for (int i = 0; i < BINARY_SEARCH_STEPS; i++) {
            double mid = 0.5 * (lo + hi);
            if (simulateApexHeight(mid, gravity, drag, gravityBeforeMove) < targetHeight) {
                lo = mid;
            } else {
                hi = mid;
            }
        }
        return hi;
    }

    /**
     * 求解客户端玩家在 {@code fallOn} 中应写入的垂直速度。
     * 在 MC 26.1.2 中，客户端 {@code LocalPlayer} 的 {@code fallOn} 在 {@code LivingEntity#travelInAir}
     * 的 {@code handleRelativeFrictionAndCalculateMovement} 内部触发，同 tick 随后还会执行一次
     * {@code (vy - gravity) * drag}，因此需要预先反算同 tick 衰减以使次帧起跳速度恰好命中目标高度。
     */
    public static double solvePlayerFallOnVelocity(double targetHeight, double gravity, double drag) {
        double nextTickVelocity = solveBounceVelocity(targetHeight, gravity, drag, false);
        if (nextTickVelocity <= 0d) {
            return 0d;
        }
        return nextTickVelocity / drag + gravity;
    }

    /**
     * 离散模拟初速度为 {@code initialVelocity} 时到达最高点的上升总高度。
     */
    public static double simulateApexHeight(
        double initialVelocity,
        double gravity,
        double drag,
        boolean gravityBeforeMove
    ) {
        double velocity = initialVelocity;
        double height = 0d;
        for (int tick = 0; tick < MAX_SIMULATION_TICKS; tick++) {
            if (gravityBeforeMove) {
                velocity -= gravity;
                if (velocity <= 0d) {
                    break;
                }
                height += velocity;
                velocity *= drag;
            } else {
                if (velocity <= 0d) {
                    break;
                }
                height += velocity;
                velocity = (velocity - gravity) * drag;
            }
        }
        return height;
    }
}
