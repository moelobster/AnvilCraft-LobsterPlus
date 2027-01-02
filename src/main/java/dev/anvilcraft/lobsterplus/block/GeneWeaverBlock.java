package dev.anvilcraft.lobsterplus.block;

import dev.anvilcraft.lobsterplus.block.entity.GeneWeaverBlockEntity;
import dev.anvilcraft.lobsterplus.block.gene.AbstractGeneSegmentBlock;
import dev.anvilcraft.lobsterplus.gene.GeneChain;
import dev.anvilcraft.lobsterplus.init.ModBlockEntities;
import dev.dubhe.anvilcraft.api.hammer.HammerRotateBehavior;
import dev.dubhe.anvilcraft.api.hammer.IHammerRemovable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;

/**
 * 织因机方块，支持 6 向朝向与铁砧锤旋转，禁止紧邻基因段放置，转向脱离原起始基因段时立即破坏整条基因链。
 */
@NullMarked
public class GeneWeaverBlock extends Block implements EntityBlock, HammerRotateBehavior, IHammerRemovable {
    public static final EnumProperty<Direction> FACING = BlockStateProperties.FACING;

    public GeneWeaverBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.stateDefinition.any().setValue(FACING, Direction.NORTH));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING);
    }

    @Override
    public @Nullable BlockState getStateForPlacement(BlockPlaceContext context) {
        Level level = context.getLevel();
        BlockPos pos = context.getClickedPos();
        for (Direction dir : Direction.values()) {
            if (level.getBlockState(pos.relative(dir)).getBlock() instanceof AbstractGeneSegmentBlock) {
                return null;
            }
        }
        return this.defaultBlockState().setValue(FACING, context.getNearestLookingDirection().getOpposite());
    }

    @Override
    protected void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean movedByPiston) {
        super.onPlace(state, level, pos, oldState, movedByPiston);
        if (!(level instanceof ServerLevel serverLevel)) {
            return;
        }
        if (oldState.is(this) && oldState.getValue(FACING) != state.getValue(FACING)) {
            Direction oldFacing = oldState.getValue(FACING);
            BlockPos oldHead = pos.relative(oldFacing);
            BlockState oldHeadState = serverLevel.getBlockState(oldHead);
            if (oldHeadState.getBlock() instanceof AbstractGeneSegmentBlock
                && oldHeadState.getValue(AbstractGeneSegmentBlock.FACING) == oldFacing.getOpposite()) {
                GeneChain.destroyFrom(serverLevel, oldHead, false);
            }
            if (serverLevel.getBlockEntity(pos) instanceof GeneWeaverBlockEntity weaver) {
                weaver.stopCore();
            }
        }
    }

    @Override
    public @Nullable BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return ModBlockEntities.GENE_WEAVER.create(pos, state);
    }

    @Override
    public @Nullable <T extends BlockEntity> BlockEntityTicker<T> getTicker(
        Level level,
        BlockState state,
        BlockEntityType<T> blockEntityType
    ) {
        if (level.isClientSide() || blockEntityType != ModBlockEntities.GENE_WEAVER.get()) {
            return null;
        }
        return (lvl, pos, st, be) -> {
            if (be instanceof GeneWeaverBlockEntity weaver) {
                GeneWeaverBlockEntity.serverTick(lvl, pos, st, weaver);
            }
        };
    }
}
