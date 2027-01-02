package dev.anvilcraft.lobsterplus.block.entity;

import dev.anvilcraft.lobsterplus.block.GeneWeaverBlock;
import dev.anvilcraft.lobsterplus.block.gene.AbstractGeneSegmentBlock;
import dev.anvilcraft.lobsterplus.gene.GeneChain;
import dev.dubhe.anvilcraft.api.power.IPowerConsumer;
import dev.dubhe.anvilcraft.api.power.PowerGrid;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;

import java.util.Collection;

/**
 * 织因机方块实体，接入 AnvilCraft 电网并调度单链唯一的转译核心按 10 gt（电网内 1 gt）逐步运行。
 */
@NullMarked
public class GeneWeaverBlockEntity extends BlockEntity implements IPowerConsumer {
    public static final int OFFLINE_STEP_TICKS = 10;
    public static final int GRID_STEP_TICKS = 1;

    private static final String TAG_CORE_ACTIVE = "CoreActive";
    private static final String TAG_CORE_POS = "CorePos";
    private static final String TAG_PENDING_JUMP = "PendingJump";
    private static final String TAG_MOVE_COOLDOWN = "MoveCooldown";

    private static final DustParticleOptions CORE_CYAN_PARTICLE = new DustParticleOptions(0x44FFE8, 1.15f);
    private static final DustParticleOptions GRID_BOOST_PARTICLE = new DustParticleOptions(0xFF7B6B, 0.95f);

    private @Nullable PowerGrid grid;
    private boolean coreActive;
    private @Nullable BlockPos corePos;
    private @Nullable BlockPos pendingJumpTarget;
    private int moveCooldown;

    public GeneWeaverBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    public @Nullable Level getCurrentLevel() {
        return this.level;
    }

    @Override
    public BlockPos getPos() {
        return this.worldPosition;
    }

    @Override
    public int getInputPower() {
        return 0;
    }

    @Override
    public int getRange() {
        return 0;
    }

    @Override
    public void setGrid(@Nullable PowerGrid grid) {
        this.grid = grid;
    }

    @Override
    public @Nullable PowerGrid getGrid() {
        return this.grid;
    }

    /**
     * 孤立 0W 元件会被电网管理器编入单节点孤立网，因此需同时满足节点数大于 1 且电网正常工作才视作接入电网。
     */
    public boolean isInPowerGrid() {
        PowerGrid currentGrid = this.grid;
        return currentGrid != null
            && currentGrid.getComponentCount() > 1
            && currentGrid.isWorking();
    }

    public int getStepInterval() {
        return this.isInPowerGrid() ? GRID_STEP_TICKS : OFFLINE_STEP_TICKS;
    }

    public boolean isCoreActive() {
        return this.coreActive;
    }

    /**
     * 铁砧砸中织因机时尝试沿朝向释放一个转译核心；若链上已有活跃核心或未连接起始基因段则忽略。
     */
    public boolean tryLaunchCore(ServerLevel serverLevel) {
        if (this.coreActive) {
            return false;
        }
        BlockPos headPos = GeneChain.getWeaverHeadSegment(serverLevel, this.worldPosition, this.getBlockState());
        if (headPos == null) {
            return false;
        }
        this.coreActive = true;
        this.corePos = headPos.immutable();
        this.pendingJumpTarget = null;
        this.executeCurrentSegment(serverLevel);
        if (this.coreActive) {
            this.moveCooldown = this.getStepInterval();
        }
        this.setChanged();
        return true;
    }

    public void scheduleJump(BlockPos targetPos) {
        this.pendingJumpTarget = targetPos.immutable();
        this.setChanged();
    }

    public void stopCore() {
        if (!this.coreActive && this.corePos == null && this.pendingJumpTarget == null) {
            return;
        }
        this.coreActive = false;
        this.corePos = null;
        this.pendingJumpTarget = null;
        this.moveCooldown = 0;
        this.setChanged();
    }

    public void onSegmentsDestroyed(Collection<BlockPos> removedPositions) {
        if (this.corePos != null && removedPositions.contains(this.corePos)) {
            this.stopCore();
            return;
        }
        if (this.pendingJumpTarget != null && removedPositions.contains(this.pendingJumpTarget)) {
            this.pendingJumpTarget = null;
            this.setChanged();
        }
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, GeneWeaverBlockEntity weaver) {
        if (!(level instanceof ServerLevel serverLevel) || !weaver.coreActive) {
            return;
        }
        weaver.tickCore(serverLevel);
    }

    private void tickCore(ServerLevel serverLevel) {
        if (this.corePos == null) {
            this.stopCore();
            return;
        }
        BlockPos headPos = GeneChain.getWeaverHeadSegment(serverLevel, this.worldPosition, this.getBlockState());
        if (headPos == null || !GeneChain.isSameChain(serverLevel, headPos, this.corePos)) {
            this.stopCore();
            return;
        }
        BlockState currentState = serverLevel.getBlockState(this.corePos);
        if (!(currentState.getBlock() instanceof AbstractGeneSegmentBlock)) {
            this.stopCore();
            return;
        }

        this.spawnCoreParticles(serverLevel, this.corePos);

        this.moveCooldown--;
        if (this.moveCooldown > 0) {
            return;
        }

        BlockPos nextPos = this.resolveNextCorePos(serverLevel, headPos, currentState);
        if (nextPos == null) {
            this.stopCore();
            return;
        }
        this.corePos = nextPos.immutable();
        this.executeCurrentSegment(serverLevel);
        if (this.coreActive) {
            this.moveCooldown = this.getStepInterval();
        }
        this.setChanged();
    }

    private @Nullable BlockPos resolveNextCorePos(
        ServerLevel serverLevel,
        BlockPos headPos,
        BlockState currentState
    ) {
        if (this.pendingJumpTarget != null) {
            BlockPos jumpTarget = this.pendingJumpTarget;
            this.pendingJumpTarget = null;
            if (GeneChain.isSameChain(serverLevel, headPos, jumpTarget)
                && serverLevel.getBlockState(jumpTarget).getBlock() instanceof AbstractGeneSegmentBlock) {
                return jumpTarget;
            }
            return null;
        }
        if (this.corePos == null) {
            return null;
        }
        Direction nextDir = currentState.getValue(AbstractGeneSegmentBlock.NEXT).toDirection();
        if (nextDir == null) {
            return null;
        }
        BlockPos candidate = this.corePos.relative(nextDir);
        BlockState candidateState = serverLevel.getBlockState(candidate);
        if (!(candidateState.getBlock() instanceof AbstractGeneSegmentBlock)) {
            return null;
        }
        if (candidateState.getValue(AbstractGeneSegmentBlock.FACING) != nextDir.getOpposite()) {
            return null;
        }
        return candidate;
    }

    private void executeCurrentSegment(ServerLevel serverLevel) {
        if (this.corePos == null) {
            this.stopCore();
            return;
        }
        BlockState state = serverLevel.getBlockState(this.corePos);
        if (!(state.getBlock() instanceof AbstractGeneSegmentBlock segment)) {
            this.stopCore();
            return;
        }
        this.spawnCoreParticles(serverLevel, this.corePos);
        segment.onTranslate(serverLevel, this.corePos, state, this);
    }

    private void spawnCoreParticles(ServerLevel serverLevel, BlockPos pos) {
        double cx = pos.getX() + 0.5d;
        double cy = pos.getY() + 0.5d;
        double cz = pos.getZ() + 0.5d;
        serverLevel.sendParticles(CORE_CYAN_PARTICLE, cx, cy, cz, 3, 0.16d, 0.16d, 0.16d, 0.01d);
        serverLevel.sendParticles(ParticleTypes.END_ROD, cx, cy, cz, 1, 0.1d, 0.1d, 0.1d, 0.005d);
        if (this.isInPowerGrid()) {
            serverLevel.sendParticles(GRID_BOOST_PARTICLE, cx, cy, cz, 2, 0.14d, 0.14d, 0.14d, 0.01d);
        }
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        output.putBoolean(TAG_CORE_ACTIVE, this.coreActive);
        output.putInt(TAG_MOVE_COOLDOWN, this.moveCooldown);
        if (this.corePos != null) {
            output.store(TAG_CORE_POS, BlockPos.CODEC, this.corePos);
        }
        if (this.pendingJumpTarget != null) {
            output.store(TAG_PENDING_JUMP, BlockPos.CODEC, this.pendingJumpTarget);
        }
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        this.coreActive = input.getBooleanOr(TAG_CORE_ACTIVE, false);
        this.moveCooldown = input.getIntOr(TAG_MOVE_COOLDOWN, 0);
        this.corePos = input.read(TAG_CORE_POS, BlockPos.CODEC).orElse(null);
        this.pendingJumpTarget = input.read(TAG_PENDING_JUMP, BlockPos.CODEC).orElse(null);
        if (!this.coreActive || this.corePos == null) {
            this.coreActive = false;
            this.corePos = null;
            this.pendingJumpTarget = null;
            this.moveCooldown = 0;
        }
    }
}
