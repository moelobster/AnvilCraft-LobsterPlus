package dev.anvilcraft.lobsterplus.block;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.entity.InsideBlockEffectApplier;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.BasePressurePlateBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockSetType;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;

import java.util.List;

/**
 * 虾滑压力板，根据经过压力板的实体移动速度输出 0 到 15 级红石信号。
 * 当速度满足 2n <= v < 2(n+1)（单位 block/s）时输出信号 n，上限为 15。
 */
@NullMarked
public class ShrimpPastePressurePlateBlock extends BasePressurePlateBlock {
    public static final MapCodec<ShrimpPastePressurePlateBlock> CODEC =
        simpleCodec(ShrimpPastePressurePlateBlock::new);
    public static final IntegerProperty POWER = BlockStateProperties.POWER;
    private static final int PRESSED_DURATION_TICKS = 10;

    public ShrimpPastePressurePlateBlock(Properties properties) {
        super(properties, BlockSetType.IRON);
        this.registerDefaultState(this.stateDefinition.any().setValue(POWER, 0));
    }

    @Override
    protected MapCodec<? extends BasePressurePlateBlock> codec() {
        return CODEC;
    }

    @Override
    public SoundType getSoundType(
        BlockState state,
        LevelReader level,
        BlockPos pos,
        @Nullable Entity entity
    ) {
        return SoundType.SLIME_BLOCK;
    }

    @Override
    protected int getPressedTime() {
        return PRESSED_DURATION_TICKS;
    }

    @Override
    protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        int currentSignal = this.getSignalForState(state);
        if (currentSignal > 0) {
            int expectedSignal = this.getSignalStrength(level, pos);
            this.updatePressedState(null, level, pos, state, currentSignal, expectedSignal);
        }
    }

    @Override
    protected void entityInside(
        BlockState state,
        Level level,
        BlockPos pos,
        Entity entity,
        InsideBlockEffectApplier effectApplier,
        boolean isPrecise
    ) {
        if (!level.isClientSide()) {
            int currentSignal = this.getSignalForState(state);
            int expectedSignal = this.getSignalStrength(level, pos);
            // 首次触发或检测到更高速度实体时立即升档并刷新保持计时，避免高速实体飞掠漏检
            if (expectedSignal > currentSignal) {
                this.updatePressedState(entity, level, pos, state, currentSignal, expectedSignal);
            }
        }
    }

    private void updatePressedState(
        @Nullable Entity sourceEntity,
        Level level,
        BlockPos pos,
        BlockState state,
        int oldSignal,
        int newSignal
    ) {
        boolean wasPressed = oldSignal > 0;
        boolean isPressed = newSignal > 0;
        if (oldSignal != newSignal) {
            BlockState newState = this.setSignalForState(state, newSignal);
            level.setBlock(pos, newState, Block.UPDATE_CLIENTS);
            this.updateNeighbours(level, pos);
            level.setBlocksDirty(pos, state, newState);
        }
        if (!isPressed && wasPressed) {
            level.playSound(null, pos, this.type.pressurePlateClickOff(), SoundSource.BLOCKS);
            level.gameEvent(sourceEntity, GameEvent.BLOCK_DEACTIVATE, pos);
        } else if (isPressed && !wasPressed) {
            level.playSound(null, pos, this.type.pressurePlateClickOn(), SoundSource.BLOCKS);
            level.gameEvent(sourceEntity, GameEvent.BLOCK_ACTIVATE, pos);
        }
        if (isPressed) {
            level.scheduleTick(pos, this, this.getPressedTime());
        }
    }

    @Override
    protected int getSignalStrength(Level level, BlockPos pos) {
        List<Entity> entities = level.getEntitiesOfClass(
            Entity.class,
            TOUCH_AABB.move(pos),
            EntitySelector.NO_SPECTATORS.and(entity -> !entity.isIgnoringBlockTriggers())
        );
        int maxSignal = 0;
        for (Entity entity : entities) {
            int signal = computeSignalForSpeed(measureSpeedBlocksPerSecond(entity));
            if (signal > maxSignal) {
                maxSignal = signal;
            }
        }
        return maxSignal;
    }

    /**
     * 综合服务端可用位移来源测算实体移动速度（block/s），并剥离贴地状态下的向下重力分量。
     */
    public static double measureSpeedBlocksPerSecond(Entity entity) {
        boolean onGround = entity.onGround();
        Vec3 known = stripGroundGravity(onGround, entity.getKnownMovement());
        Vec3 delta = stripGroundGravity(onGround, entity.getDeltaMovement());
        Vec3 posDiff = stripGroundGravity(
            onGround,
            new Vec3(entity.getX() - entity.xo, entity.getY() - entity.yo, entity.getZ() - entity.zo)
        );
        double maxPerTick = Math.max(known.length(), Math.max(delta.length(), posDiff.length()));
        return maxPerTick * 20d;
    }

    /**
     * 在实体着地时剥离负向 Y 分量，防止原版每 tick 静止重力值污染横向测速。
     */
    public static Vec3 stripGroundGravity(boolean onGround, Vec3 velocity) {
        if (onGround && velocity.y < 0d) {
            return new Vec3(velocity.x, 0d, velocity.z);
        }
        return velocity;
    }

    /**
     * 将移动速度（block/s）映射为红石信号强度：clamp(floor(v / 2), 0, 15)。
     */
    public static int computeSignalForSpeed(double speedBlocksPerSecond) {
        if (!Double.isFinite(speedBlocksPerSecond) || speedBlocksPerSecond < 2d) {
            return 0;
        }
        return Math.clamp((int) Math.floor(speedBlocksPerSecond / 2d), 0, 15);
    }

    @Override
    protected int getSignalForState(BlockState state) {
        return state.getValue(POWER);
    }

    @Override
    protected BlockState setSignalForState(BlockState state, int strength) {
        return state.setValue(POWER, Math.clamp(strength, 0, 15));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(POWER);
    }
}
