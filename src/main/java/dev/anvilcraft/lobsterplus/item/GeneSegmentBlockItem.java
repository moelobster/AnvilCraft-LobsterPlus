package dev.anvilcraft.lobsterplus.item;

import dev.anvilcraft.lobsterplus.block.GeneWeaverBlock;
import dev.anvilcraft.lobsterplus.block.gene.AbstractGeneSegmentBlock;
import dev.anvilcraft.lobsterplus.block.gene.AbstractPortGeneSegmentBlock;
import dev.anvilcraft.lobsterplus.block.gene.GeneConnection;
import dev.anvilcraft.lobsterplus.gene.GeneChain;
import dev.anvilcraft.lobsterplus.init.ModBlocks;
import dev.anvilcraft.lobsterplus.init.ModComponents;
import dev.anvilcraft.lobsterplus.init.ModItems;
import dev.anvilcraft.lobsterplus.item.component.GeneBindingData;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import org.jspecify.annotations.NullMarked;

/**
 * 全部 11 种基因段通用的方块物品，统一处理副手持虾滑杖原位替换修饰段、织因机转向连接、单下游约束及绑定写入。
 */
@NullMarked
public class GeneSegmentBlockItem extends BlockItem {
    public GeneSegmentBlockItem(Block block, Properties properties) {
        super(block, properties);
    }

    public static GeneBindingData getBinding(ItemStack stack) {
        return stack.getOrDefault(ModComponents.GENE_BINDING.get(), GeneBindingData.EMPTY);
    }

    public static void setBinding(ItemStack stack, GeneBindingData data) {
        if (data.isEmpty()) {
            stack.remove(ModComponents.GENE_BINDING.get());
        } else {
            stack.set(ModComponents.GENE_BINDING.get(), data);
        }
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Player player = context.getPlayer();
        if (this.getBlock() == ModBlocks.MODIFY_GENE_SEGMENT.get()
            && (player == null || !player.isSecondaryUseActive())) {
            return InteractionResult.PASS;
        }
        Level level = context.getLevel();
        BlockPos clickedPos = context.getClickedPos();
        BlockState clickedState = level.getBlockState(clickedPos);

        if (player != null
            && player.getOffhandItem().is(ModItems.SHRIMP_PASTE_STAFF)
            && clickedState.is(ModBlocks.MODIFIER_GENE_SEGMENT)
            && this.getBlock() instanceof AbstractGeneSegmentBlock targetSegment) {
            return this.replaceModifierInPlace(level, clickedPos, clickedState, player, context.getItemInHand(), targetSegment);
        }

        return super.useOn(context);
    }

    private InteractionResult replaceModifierInPlace(
        Level level,
        BlockPos pos,
        BlockState oldState,
        Player player,
        ItemStack stack,
        AbstractGeneSegmentBlock replacementBlock
    ) {
        if (level.isClientSide()) {
            return InteractionResult.SUCCESS;
        }
        GeneBindingData binding = getBinding(stack);
        Direction facing = oldState.getValue(AbstractGeneSegmentBlock.FACING);
        GeneConnection next = oldState.getValue(AbstractGeneSegmentBlock.NEXT);
        BlockState newState = replacementBlock.defaultBlockState()
            .setValue(AbstractGeneSegmentBlock.FACING, facing)
            .setValue(AbstractGeneSegmentBlock.NEXT, next);
        if (replacementBlock instanceof AbstractPortGeneSegmentBlock) {
            newState = newState.setValue(
                AbstractPortGeneSegmentBlock.PORT,
                GeneConnection.randomAvailablePort(facing, next, level.getRandom())
            );
        }

        BlockState finalState = newState;
        GeneChain.runWithCascadeSuppressed(() -> level.setBlock(pos, finalState, Block.UPDATE_ALL));
        replacementBlock.onSegmentPlaced(level, pos, finalState, binding);

        if (!player.hasInfiniteMaterials()) {
            stack.shrink(1);
            Block.popResource(level, pos, new ItemStack(ModBlocks.MODIFIER_GENE_SEGMENT.asItem()));
        }
        level.playSound(null, pos, SoundEvents.SLIME_SQUISH_SMALL, SoundSource.BLOCKS, 0.8f, 1.15f);
        return InteractionResult.SUCCESS_SERVER;
    }

    @Override
    public InteractionResult place(BlockPlaceContext context) {
        Level level = context.getLevel();
        BlockPos placePos = context.getClickedPos();
        Direction clickedFace = context.getClickedFace();
        boolean replacing = context.replacingClickedOnBlock();
        BlockPos anchorPos = placePos.relative(clickedFace.getOpposite());
        BlockState anchorState = level.getBlockState(anchorPos);

        if (!replacing && anchorState.getBlock() instanceof AbstractGeneSegmentBlock) {
            if (anchorState.getValue(AbstractGeneSegmentBlock.NEXT) != GeneConnection.NONE
                || clickedFace == anchorState.getValue(AbstractGeneSegmentBlock.FACING)) {
                return InteractionResult.FAIL;
            }
        }

        for (Direction dir : Direction.values()) {
            BlockPos neighborPos = placePos.relative(dir);
            BlockState neighborState = level.getBlockState(neighborPos);
            if (neighborState.getBlock() instanceof GeneWeaverBlock
                && GeneChain.getWeaverHeadSegment(level, neighborPos, neighborState) != null) {
                return InteractionResult.FAIL;
            }
        }

        // 在 super.place 消耗物品前先读取绑定组件，避免最后一格物品数量归零后组件丢失
        GeneBindingData binding = getBinding(context.getItemInHand());
        InteractionResult result = super.place(context);
        if (!result.consumesAction() || level.isClientSide()) {
            return result;
        }

        if (!replacing && anchorState.getBlock() instanceof AbstractGeneSegmentBlock) {
            BlockState refreshedAnchor = level.getBlockState(anchorPos);
            if (refreshedAnchor.getBlock() instanceof AbstractGeneSegmentBlock) {
                BlockState updated = refreshedAnchor.setValue(
                    AbstractGeneSegmentBlock.NEXT,
                    GeneConnection.fromDirection(clickedFace)
                );
                if (updated.getBlock() instanceof AbstractPortGeneSegmentBlock portBlock) {
                    updated = portBlock.resolvePortConflict(updated, level.getRandom());
                }
                level.setBlock(anchorPos, updated, Block.UPDATE_ALL);
            }
        } else if (!replacing && anchorState.getBlock() instanceof GeneWeaverBlock) {
            BlockState refreshedWeaver = level.getBlockState(anchorPos);
            if (refreshedWeaver.getBlock() instanceof GeneWeaverBlock
                && refreshedWeaver.getValue(GeneWeaverBlock.FACING) != clickedFace) {
                level.setBlock(
                    anchorPos,
                    refreshedWeaver.setValue(GeneWeaverBlock.FACING, clickedFace),
                    Block.UPDATE_ALL
                );
            }
        }

        BlockState placedState = level.getBlockState(placePos);
        if (placedState.getBlock() instanceof AbstractGeneSegmentBlock placedSegment) {
            placedSegment.onSegmentPlaced(level, placePos, placedState, binding);
        }
        return result;
    }
}
