package dev.anvilcraft.lobsterplus.gene;

import dev.anvilcraft.lobsterplus.block.GeneWeaverBlock;
import dev.anvilcraft.lobsterplus.block.entity.GeneWeaverBlockEntity;
import dev.anvilcraft.lobsterplus.block.entity.gene.MemoryGeneSegmentBlockEntity;
import dev.anvilcraft.lobsterplus.block.entity.gene.NutritionGeneSegmentBlockEntity;
import dev.anvilcraft.lobsterplus.block.gene.AbstractGeneSegmentBlock;
import dev.anvilcraft.lobsterplus.block.gene.GeneConnection;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * 基因链拓扑查询、同链判定、距离计算与级联破坏操作入口。
 */
@NullMarked
public final class GeneChain {
    public static final int MAX_CHAIN_LENGTH = 1024;
    private static final String DEFAULT_MEMORY_PREFIX = "基因记忆";
    private static final ThreadLocal<Integer> SUPPRESS_CASCADE_DEPTH = ThreadLocal.withInitial(() -> 0);

    private GeneChain() {
    }

    /**
     * 基因链头部信息，包含链首基因段坐标与可选的相连织因机坐标。
     */
    public record ChainRoot(BlockPos headSegmentPos, @Nullable BlockPos weaverPos) {
    }

    public static boolean isCascadeSuppressed() {
        return SUPPRESS_CASCADE_DEPTH.get() > 0;
    }

    /**
     * 在抑制级联破坏回调的作用域内执行操作，用于原位替换基因段或内部级联清理。
     */
    public static void runWithCascadeSuppressed(Runnable action) {
        SUPPRESS_CASCADE_DEPTH.set(SUPPRESS_CASCADE_DEPTH.get() + 1);
        try {
            action.run();
        } finally {
            int remaining = SUPPRESS_CASCADE_DEPTH.get() - 1;
            if (remaining <= 0) {
                SUPPRESS_CASCADE_DEPTH.remove();
            } else {
                SUPPRESS_CASCADE_DEPTH.set(remaining);
            }
        }
    }

    /**
     * 校验某基因段与其上游方块之间是否构成双向连接（本段 FACING 指向对方，且对方 NEXT 指回本段）。
     */
    public static boolean isLinkedToUpstreamSegment(LevelReader level, BlockPos pos, BlockState state) {
        if (!(state.getBlock() instanceof AbstractGeneSegmentBlock)) {
            return false;
        }
        Direction facing = state.getValue(AbstractGeneSegmentBlock.FACING);
        BlockPos upstreamPos = pos.relative(facing);
        BlockState upstreamState = level.getBlockState(upstreamPos);
        if (!(upstreamState.getBlock() instanceof AbstractGeneSegmentBlock)) {
            return false;
        }
        return upstreamState.getValue(AbstractGeneSegmentBlock.NEXT).toDirection() == facing.getOpposite();
    }

    /**
     * 校验某基因段是否作为起始基因段直接连接至朝向相反的织因机。
     */
    public static boolean isLinkedToWeaver(LevelReader level, BlockPos segmentPos, BlockState segmentState) {
        if (!(segmentState.getBlock() instanceof AbstractGeneSegmentBlock)) {
            return false;
        }
        Direction facing = segmentState.getValue(AbstractGeneSegmentBlock.FACING);
        BlockPos weaverPos = segmentPos.relative(facing);
        BlockState weaverState = level.getBlockState(weaverPos);
        return weaverState.getBlock() instanceof GeneWeaverBlock
            && weaverState.getValue(GeneWeaverBlock.FACING) == facing.getOpposite();
    }

    /**
     * 检查织因机当前朝向是否已连接着一条基因链的起始基因段。
     */
    public static @Nullable BlockPos getWeaverHeadSegment(LevelReader level, BlockPos weaverPos, BlockState weaverState) {
        if (!(weaverState.getBlock() instanceof GeneWeaverBlock)) {
            return null;
        }
        Direction facing = weaverState.getValue(GeneWeaverBlock.FACING);
        BlockPos frontPos = weaverPos.relative(facing);
        BlockState frontState = level.getBlockState(frontPos);
        if (frontState.getBlock() instanceof AbstractGeneSegmentBlock
            && frontState.getValue(AbstractGeneSegmentBlock.FACING) == facing.getOpposite()) {
            return frontPos;
        }
        return null;
    }

    /**
     * 沿双向握手的 FACING 链路逆向追溯链头基因段，并检查是否与织因机相连。
     */
    public static @Nullable ChainRoot findRoot(LevelReader level, BlockPos startPos) {
        BlockState currentState = level.getBlockState(startPos);
        if (!(currentState.getBlock() instanceof AbstractGeneSegmentBlock)) {
            return null;
        }
        BlockPos current = startPos.immutable();
        Set<BlockPos> visited = new HashSet<>();
        visited.add(current);

        for (int steps = 0; steps < MAX_CHAIN_LENGTH; steps++) {
            Direction facing = currentState.getValue(AbstractGeneSegmentBlock.FACING);
            BlockPos upstreamPos = current.relative(facing);
            BlockState upstreamState = level.getBlockState(upstreamPos);
            if (upstreamState.getBlock() instanceof AbstractGeneSegmentBlock
                && upstreamState.getValue(AbstractGeneSegmentBlock.NEXT).toDirection() == facing.getOpposite()
                && visited.add(upstreamPos)) {
                current = upstreamPos.immutable();
                currentState = upstreamState;
                continue;
            }
            BlockPos weaverPos = null;
            if (upstreamState.getBlock() instanceof GeneWeaverBlock
                && upstreamState.getValue(GeneWeaverBlock.FACING) == facing.getOpposite()) {
                weaverPos = upstreamPos.immutable();
            }
            return new ChainRoot(current, weaverPos);
        }
        return new ChainRoot(current, null);
    }

    /**
     * 从链首沿双向握手的 NEXT 链路顺序收集整条基因链的全部基因段坐标。
     */
    public static List<BlockPos> collectFromHead(LevelReader level, BlockPos headPos) {
        List<BlockPos> result = new ArrayList<>();
        BlockState currentState = level.getBlockState(headPos);
        if (!(currentState.getBlock() instanceof AbstractGeneSegmentBlock)) {
            return result;
        }
        Set<BlockPos> visited = new HashSet<>();
        BlockPos current = headPos.immutable();

        for (int steps = 0; steps < MAX_CHAIN_LENGTH; steps++) {
            if (!visited.add(current)) {
                break;
            }
            result.add(current);
            Direction nextDir = currentState.getValue(AbstractGeneSegmentBlock.NEXT).toDirection();
            if (nextDir == null) {
                break;
            }
            BlockPos nextPos = current.relative(nextDir);
            BlockState nextState = level.getBlockState(nextPos);
            if (!(nextState.getBlock() instanceof AbstractGeneSegmentBlock)) {
                break;
            }
            if (nextState.getValue(AbstractGeneSegmentBlock.FACING) != nextDir.getOpposite()) {
                break;
            }
            current = nextPos.immutable();
            currentState = nextState;
        }
        return result;
    }

    /**
     * 从链上任意基因段出发，先定位链头再顺序收集整条基因链坐标。
     */
    public static List<BlockPos> collectChain(LevelReader level, BlockPos anyPos) {
        ChainRoot root = findRoot(level, anyPos);
        if (root == null) {
            return List.of();
        }
        return collectFromHead(level, root.headSegmentPos());
    }

    /**
     * 严格判定两个方块是否位于同一条双向握手的基因链上。
     */
    public static boolean isSameChain(LevelReader level, @Nullable BlockPos posA, @Nullable BlockPos posB) {
        if (posA == null || posB == null) {
            return false;
        }
        ChainRoot rootA = findRoot(level, posA);
        ChainRoot rootB = findRoot(level, posB);
        if (rootA == null || rootB == null) {
            return false;
        }
        if (!rootA.headSegmentPos().equals(rootB.headSegmentPos())) {
            return false;
        }
        List<BlockPos> chain = collectFromHead(level, rootA.headSegmentPos());
        return chain.contains(posA) && chain.contains(posB);
    }

    /**
     * 计算同一条基因链上两点沿链的跳数距离，任一节点不在链中时返回 {@link Integer#MAX_VALUE}。
     */
    public static int chainDistance(List<BlockPos> orderedChain, BlockPos from, BlockPos to) {
        int fromIdx = orderedChain.indexOf(from);
        int toIdx = orderedChain.indexOf(to);
        if (fromIdx < 0 || toIdx < 0) {
            return Integer.MAX_VALUE;
        }
        return Math.abs(fromIdx - toIdx);
    }

    /**
     * 按沿链跳数从近到远列出同链中全部营养基因段方块实体。
     */
    public static List<NutritionGeneSegmentBlockEntity> findNearestNutritions(Level level, BlockPos originPos) {
        List<BlockPos> chain = collectChain(level, originPos);
        int originIdx = chain.indexOf(originPos);
        if (originIdx < 0) {
            return List.of();
        }
        List<IndexedNutrition> candidates = new ArrayList<>();
        for (int i = 0; i < chain.size(); i++) {
            BlockPos pos = chain.get(i);
            if (level.getBlockEntity(pos) instanceof NutritionGeneSegmentBlockEntity nutrition) {
                candidates.add(new IndexedNutrition(Math.abs(i - originIdx), i, nutrition));
            }
        }
        candidates.sort(Comparator.comparingInt(IndexedNutrition::distance).thenComparingInt(IndexedNutrition::index));
        List<NutritionGeneSegmentBlockEntity> result = new ArrayList<>(candidates.size());
        for (IndexedNutrition entry : candidates) {
            result.add(entry.entity());
        }
        return result;
    }

    /**
     * 为新放置于链上的记忆基因段分配最小的未占用默认名称（{@code 基因记忆0}、{@code 基因记忆1}……）。
     */
    public static String allocateDefaultMemoryName(Level level, BlockPos selfPos) {
        Set<String> existing = collectMemoryNames(level, selfPos);
        int index = 0;
        while (existing.contains(DEFAULT_MEMORY_PREFIX + index)) {
            index++;
        }
        return DEFAULT_MEMORY_PREFIX + index;
    }

    /**
     * 检查目标记忆名称在同链中是否已被除 {@code selfPos} 外的其他记忆基因段占用。
     */
    public static boolean isMemoryNameTaken(Level level, BlockPos selfPos, String name) {
        return collectMemoryNames(level, selfPos).contains(name);
    }

    private static Set<String> collectMemoryNames(Level level, BlockPos excludePos) {
        Set<String> names = new HashSet<>();
        for (BlockPos pos : collectChain(level, excludePos)) {
            if (pos.equals(excludePos)) {
                continue;
            }
            if (level.getBlockEntity(pos) instanceof MemoryGeneSegmentBlockEntity memory) {
                String name = memory.getMemoryName();
                if (!name.isEmpty()) {
                    names.add(name);
                }
            }
        }
        return names;
    }

    /**
     * 从 {@code startPos} 起断开上游连接并顺序破坏至末端全部基因段。
     * 仅当 {@code dropCleanSegments} 为 {@code true} 时（即被虾滑杖破坏）掉落对应干净基因段物品。
     */
    public static void destroyFrom(ServerLevel level, BlockPos startPos, boolean dropCleanSegments) {
        BlockState startState = level.getBlockState(startPos);
        if (!(startState.getBlock() instanceof AbstractGeneSegmentBlock)) {
            return;
        }
        ChainRoot root = findRoot(level, startPos);
        List<BlockPos> targets = collectDownstreamInclusive(level, startPos, startState);
        Direction startFacing = startState.getValue(AbstractGeneSegmentBlock.FACING);

        runWithCascadeSuppressed(() -> {
            disconnectUpstream(level, startPos, startFacing);
            for (BlockPos pos : targets) {
                BlockState state = level.getBlockState(pos);
                if (!(state.getBlock() instanceof AbstractGeneSegmentBlock)) {
                    continue;
                }
                Block block = state.getBlock();
                level.setBlock(pos, Blocks.AIR.defaultBlockState(), Block.UPDATE_ALL);
                if (dropCleanSegments) {
                    Block.popResource(level, pos, new ItemStack(block.asItem()));
                }
            }
        });

        notifyWeaverOfRemovedPositions(level, root, targets);
    }

    /**
     * 当某个基因段已被非虾滑杖方式移除后，由 {@code affectNeighborsAfterRemoval} 调用以断开上游并清理下游全链（不掉落基因段）。
     */
    public static void cascadeAfterRemoval(ServerLevel level, BlockPos removedPos, BlockState oldState) {
        if (!(oldState.getBlock() instanceof AbstractGeneSegmentBlock)) {
            return;
        }
        Direction oldFacing = oldState.getValue(AbstractGeneSegmentBlock.FACING);
        Direction nextDir = oldState.getValue(AbstractGeneSegmentBlock.NEXT).toDirection();

        BlockPos weaverPos = findWeaverUpstream(level, removedPos, oldFacing);
        List<BlockPos> removedSet = new ArrayList<>();
        removedSet.add(removedPos.immutable());

        runWithCascadeSuppressed(() -> {
            disconnectUpstream(level, removedPos, oldFacing);
            if (nextDir != null) {
                BlockPos nextPos = removedPos.relative(nextDir);
                BlockState nextState = level.getBlockState(nextPos);
                if (nextState.getBlock() instanceof AbstractGeneSegmentBlock
                    && nextState.getValue(AbstractGeneSegmentBlock.FACING) == nextDir.getOpposite()) {
                    List<BlockPos> downstream = collectDownstreamInclusive(level, nextPos, nextState);
                    for (BlockPos pos : downstream) {
                        BlockState state = level.getBlockState(pos);
                        if (state.getBlock() instanceof AbstractGeneSegmentBlock) {
                            level.setBlock(pos, Blocks.AIR.defaultBlockState(), Block.UPDATE_ALL);
                            removedSet.add(pos);
                        }
                    }
                }
            }
        });

        if (weaverPos != null && level.getBlockEntity(weaverPos) instanceof GeneWeaverBlockEntity weaver) {
            weaver.onSegmentsDestroyed(removedSet);
        }
    }

    private static List<BlockPos> collectDownstreamInclusive(LevelReader level, BlockPos startPos, BlockState startState) {
        List<BlockPos> result = new ArrayList<>();
        Set<BlockPos> visited = new HashSet<>();
        BlockPos current = startPos.immutable();
        BlockState currentState = startState;

        for (int steps = 0; steps < MAX_CHAIN_LENGTH; steps++) {
            if (!(currentState.getBlock() instanceof AbstractGeneSegmentBlock) || !visited.add(current)) {
                break;
            }
            result.add(current);
            Direction nextDir = currentState.getValue(AbstractGeneSegmentBlock.NEXT).toDirection();
            if (nextDir == null) {
                break;
            }
            BlockPos nextPos = current.relative(nextDir);
            BlockState nextState = level.getBlockState(nextPos);
            if (!(nextState.getBlock() instanceof AbstractGeneSegmentBlock)
                || nextState.getValue(AbstractGeneSegmentBlock.FACING) != nextDir.getOpposite()) {
                break;
            }
            current = nextPos.immutable();
            currentState = nextState;
        }
        return result;
    }

    private static void disconnectUpstream(ServerLevel level, BlockPos removedPos, Direction removedFacing) {
        BlockPos upstreamPos = removedPos.relative(removedFacing);
        BlockState upstreamState = level.getBlockState(upstreamPos);
        if (upstreamState.getBlock() instanceof AbstractGeneSegmentBlock
            && upstreamState.getValue(AbstractGeneSegmentBlock.NEXT).toDirection() == removedFacing.getOpposite()) {
            level.setBlock(
                upstreamPos,
                upstreamState.setValue(AbstractGeneSegmentBlock.NEXT, GeneConnection.NONE),
                Block.UPDATE_ALL
            );
        }
    }

    private static @Nullable BlockPos findWeaverUpstream(ServerLevel level, BlockPos removedPos, Direction removedFacing) {
        BlockPos upstreamPos = removedPos.relative(removedFacing);
        BlockState upstreamState = level.getBlockState(upstreamPos);
        if (upstreamState.getBlock() instanceof GeneWeaverBlock
            && upstreamState.getValue(GeneWeaverBlock.FACING) == removedFacing.getOpposite()) {
            return upstreamPos.immutable();
        }
        if (upstreamState.getBlock() instanceof AbstractGeneSegmentBlock
            && upstreamState.getValue(AbstractGeneSegmentBlock.NEXT).toDirection() == removedFacing.getOpposite()) {
            ChainRoot root = findRoot(level, upstreamPos);
            return root == null ? null : root.weaverPos();
        }
        return null;
    }

    private static void notifyWeaverOfRemovedPositions(
        ServerLevel level,
        @Nullable ChainRoot root,
        List<BlockPos> removed
    ) {
        if (root == null || root.weaverPos() == null) {
            return;
        }
        if (level.getBlockEntity(root.weaverPos()) instanceof GeneWeaverBlockEntity weaver) {
            weaver.onSegmentsDestroyed(removed);
        }
    }

    private record IndexedNutrition(int distance, int index, NutritionGeneSegmentBlockEntity entity) {
    }
}
