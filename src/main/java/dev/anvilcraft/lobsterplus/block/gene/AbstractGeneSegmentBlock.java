package dev.anvilcraft.lobsterplus.block.gene;

import dev.anvilcraft.lobsterplus.block.entity.GeneWeaverBlockEntity;
import dev.anvilcraft.lobsterplus.gene.GeneChain;
import dev.anvilcraft.lobsterplus.item.component.GeneBindingData;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jspecify.annotations.NullMarked;

import java.util.EnumMap;
import java.util.Map;

/**
 * 全部 11 种基因段方块的抽象基类，统一维护上游朝向、下游连接与级联破坏规则。
 */
@NullMarked
public abstract class AbstractGeneSegmentBlock extends Block {
    public static final EnumProperty<Direction> FACING = BlockStateProperties.FACING;
    public static final EnumProperty<GeneConnection> NEXT = EnumProperty.create("next", GeneConnection.class);

    private static final VoxelShape CORE_SHAPE = Block.box(4d, 4d, 4d, 12d, 12d, 12d);
    private static final Map<Direction, VoxelShape> ARM_SHAPES = new EnumMap<>(Direction.class);

    static {
        ARM_SHAPES.put(Direction.DOWN, Block.box(5d, 0d, 5d, 11d, 4d, 11d));
        ARM_SHAPES.put(Direction.UP, Block.box(5d, 12d, 5d, 11d, 16d, 11d));
        ARM_SHAPES.put(Direction.NORTH, Block.box(5d, 5d, 0d, 11d, 11d, 4d));
        ARM_SHAPES.put(Direction.SOUTH, Block.box(5d, 5d, 12d, 11d, 11d, 16d));
        ARM_SHAPES.put(Direction.WEST, Block.box(0d, 5d, 5d, 4d, 11d, 11d));
        ARM_SHAPES.put(Direction.EAST, Block.box(12d, 5d, 5d, 16d, 11d, 11d));
    }

    protected AbstractGeneSegmentBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(
            this.stateDefinition.any()
                .setValue(FACING, Direction.NORTH)
                .setValue(NEXT, GeneConnection.NONE)
        );
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, NEXT);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return this.defaultBlockState()
            .setValue(FACING, context.getClickedFace().getOpposite())
            .setValue(NEXT, GeneConnection.NONE);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        VoxelShape shape = Shapes.or(CORE_SHAPE, ARM_SHAPES.get(state.getValue(FACING)));
        Direction nextDir = state.getValue(NEXT).toDirection();
        if (nextDir != null) {
            shape = Shapes.or(shape, ARM_SHAPES.get(nextDir));
        }
        return shape;
    }

    @Override
    protected void affectNeighborsAfterRemoval(
        BlockState state,
        ServerLevel level,
        BlockPos pos,
        boolean movedByPiston
    ) {
        super.affectNeighborsAfterRemoval(state, level, pos, movedByPiston);
        if (!GeneChain.isCascadeSuppressed()) {
            GeneChain.cascadeAfterRemoval(level, pos, state);
        }
    }

    /**
     * 当基因段放置或原位替换完成后，将手中物品的绑定数据写入对应方块实体或初始化同链状态。
     */
    public void onSegmentPlaced(Level level, BlockPos pos, BlockState state, GeneBindingData binding) {
    }

    /**
     * 当织因机释放的转译核心移动至本基因段时触发的具体逻辑。
     */
    public void onTranslate(
        ServerLevel level,
        BlockPos pos,
        BlockState state,
        GeneWeaverBlockEntity weaver
    ) {
    }
}
