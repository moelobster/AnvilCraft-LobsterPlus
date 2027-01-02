package dev.anvilcraft.lobsterplus.block;

import dev.anvilcraft.lib.v2.registrum.providers.loot.RegistrumBlockLootTables;
import dev.anvilcraft.lobsterplus.block.entity.ChoppingBoardBlockEntity;
import dev.anvilcraft.lobsterplus.food.FoodAttributeCatalog;
import dev.anvilcraft.lobsterplus.food.FoodAttributes;
import dev.anvilcraft.lobsterplus.init.ModBlockEntities;
import dev.anvilcraft.lobsterplus.init.ModBlocks;
import dev.anvilcraft.lobsterplus.init.ModComponents;
import dev.anvilcraft.lobsterplus.item.SeasoningJarBlockItem;
import dev.anvilcraft.lobsterplus.item.component.SeasoningJarContents;
import dev.dubhe.anvilcraft.block.ProcessingTableBlock;
import dev.dubhe.anvilcraft.item.tool.AnvilHammerItem;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Prediction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.functions.CopyComponentsFunction;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.BlockHitResult;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;

/**
 * 加工台 - 菜板，支持放置食物或调味料、手持或上方调料罐调味、朝下虾轮重置以及动态去皮原木材质。
 */
@NullMarked
public class ChoppingBoardBlock extends ProcessingTableBlock {
    public ChoppingBoardBlock(Properties properties) {
        super(properties);
    }

    @Override
    public @Nullable BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return ModBlockEntities.CHOPPING_BOARD.create(pos, state);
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
        if (stack.is(ModBlocks.SEASONING_JAR.asItem()) && !player.isSecondaryUseActive()) {
            if (level.getBlockEntity(pos) instanceof ChoppingBoardBlockEntity board) {
                SeasoningJarContents contents = SeasoningJarBlockItem.getContents(stack);
                if (!contents.isEmpty() && board.hasTargetItem()) {
                    if (level.isClientSide()) {
                        return InteractionResult.SUCCESS;
                    }
                    ItemStack firstSeasoning = contents.peekFirst();
                    FoodAttributes seasoningAttributes = FoodAttributeCatalog.resolveAttributes(firstSeasoning);
                    if (board.applySeasoning(seasoningAttributes)) {
                        SeasoningJarContents.RemoveResult removed = contents.removeFirst();
                        SeasoningJarBlockItem.setContents(stack, removed.contents());
                        level.playSound(
                            null,
                            pos,
                            SoundEvents.BUNDLE_REMOVE_ONE,
                            SoundSource.BLOCKS,
                            0.8f,
                            0.9f + level.getRandom().nextFloat() * 0.2f
                        );
                        return InteractionResult.SUCCESS_SERVER;
                    }
                }
            }
            return InteractionResult.CONSUME;
        }

        if (hitResult.getDirection() != Direction.UP) {
            if (stack.getItem() instanceof AnvilHammerItem) {
                if (!level.isClientSide() && level.getBlockEntity(pos) instanceof ChoppingBoardBlockEntity board) {
                    ItemStack wood = board.copyWood();
                    BlockState stampingState = dev.dubhe.anvilcraft.init.block.ModBlocks.STAMPING_PLATFORM
                        .getDefaultState()
                        .setValue(WATERLOGGED, state.getValue(WATERLOGGED));
                    if (level.setBlock(pos, stampingState, Block.UPDATE_ALL)) {
                        player.getInventory().placeItemBackInInventory(wood, Prediction.SERVER_ONLY);
                    }
                }
                return level.isClientSide() ? InteractionResult.SUCCESS : InteractionResult.SUCCESS_SERVER;
            }
            return InteractionResult.TRY_WITH_EMPTY_HAND;
        }

        return super.useItemOn(stack, state, level, pos, player, hand, hitResult);
    }

    @Override
    public ItemStack getCloneItemStack(
        LevelReader level,
        BlockPos pos,
        BlockState state,
        boolean includeData,
        Player player
    ) {
        ItemStack stack = new ItemStack(this);
        if (level.getBlockEntity(pos) instanceof ChoppingBoardBlockEntity board) {
            stack.applyComponents(board.collectComponents());
        }
        return stack;
    }

    public static void loot(RegistrumBlockLootTables tables, ChoppingBoardBlock block) {
        LootTable.Builder builder = LootTable.lootTable().withPool(
            LootPool.lootPool()
                .add(LootItem.lootTableItem(block)
                    .apply(CopyComponentsFunction.copyComponentsFromBlockEntity(LootContextParams.BLOCK_ENTITY)
                        .include(ModComponents.CUTTING_BOARD_WOOD.get())))
        );
        tables.add(block, builder);
    }
}
