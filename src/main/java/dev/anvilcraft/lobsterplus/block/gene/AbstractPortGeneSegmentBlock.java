package dev.anvilcraft.lobsterplus.block.gene;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.BlockHitResult;
import org.jspecify.annotations.NullMarked;

/**
 * 带有方向端口属性的基因段公共基类（进食与排泄），维护端口随机初值、空手循环切换及下游连接冲突自动改选。
 */
@NullMarked
public abstract class AbstractPortGeneSegmentBlock extends AbstractGeneSegmentBlock {
    public static final EnumProperty<Direction> PORT = EnumProperty.create("port", Direction.class);

    protected AbstractPortGeneSegmentBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(
            this.defaultBlockState().setValue(PORT, Direction.UP)
        );
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(PORT);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        BlockState base = super.getStateForPlacement(context);
        Direction facing = base.getValue(FACING);
        Direction port = GeneConnection.randomSideDirection(facing, context.getLevel().getRandom());
        return base.setValue(PORT, port);
    }

    /**
     * 当下游连接方向恰好覆盖当前端口方向时，在剩余非连接面中随机改选新的端口方向。
     */
    public BlockState resolvePortConflict(BlockState state, RandomSource random) {
        Direction facing = state.getValue(FACING);
        GeneConnection next = state.getValue(NEXT);
        Direction port = state.getValue(PORT);
        if (port == facing || port == next.toDirection()) {
            return state.setValue(PORT, GeneConnection.randomAvailablePort(facing, next, random));
        }
        return state;
    }

    @Override
    protected InteractionResult useItemOn(
        ItemStack stack,
        BlockState state,
        Level level,
        BlockPos pos,
        Player player,
        InteractionHand hand,
        BlockHitResult hitResult
    ) {
        if (!stack.isEmpty()) {
            return InteractionResult.PASS;
        }
        return InteractionResult.TRY_WITH_EMPTY_HAND;
    }

    @Override
    protected InteractionResult useWithoutItem(
        BlockState state,
        Level level,
        BlockPos pos,
        Player player,
        BlockHitResult hitResult
    ) {
        if (player.isSecondaryUseActive()) {
            return InteractionResult.PASS;
        }
        if (level.isClientSide()) {
            return InteractionResult.SUCCESS;
        }
        Direction nextPort = GeneConnection.nextAvailablePort(
            state.getValue(PORT),
            state.getValue(FACING),
            state.getValue(NEXT)
        );
        level.setBlock(pos, state.setValue(PORT, nextPort), Block.UPDATE_ALL);
        level.playSound(null, pos, SoundEvents.UI_BUTTON_CLICK.value(), SoundSource.BLOCKS, 0.5f, 1.2f);
        return InteractionResult.SUCCESS_SERVER;
    }
}
