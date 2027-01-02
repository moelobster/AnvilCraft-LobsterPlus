package dev.anvilcraft.lobsterplus.block.gene;

import dev.anvilcraft.lobsterplus.block.entity.gene.NutritionGeneSegmentBlockEntity;
import dev.anvilcraft.lobsterplus.init.ModBlockEntities;
import dev.anvilcraft.lobsterplus.init.ModItems;
import dev.anvilcraft.lobsterplus.item.GeneSegmentBlockItem;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;

/**
 * 基因段 - 营养方块，右键可打开 27 格箱子界面并通过物品能力互通漏斗与溜槽。
 */
@NullMarked
public class NutritionGeneSegmentBlock extends AbstractGeneSegmentBlock implements EntityBlock {
    public NutritionGeneSegmentBlock(Properties properties) {
        super(properties);
    }

    @Override
    public @Nullable BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return ModBlockEntities.NUTRITION_GENE_SEGMENT.create(pos, state);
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
        if (stack.getItem() instanceof GeneSegmentBlockItem || stack.is(ModItems.SHRIMP_PASTE_STAFF)) {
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
        if (level.getBlockEntity(pos) instanceof NutritionGeneSegmentBlockEntity nutrition) {
            player.openMenu(nutrition);
            return InteractionResult.CONSUME;
        }
        return InteractionResult.PASS;
    }
}
