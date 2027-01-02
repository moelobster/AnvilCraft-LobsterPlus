package dev.anvilcraft.lobsterplus.event.anvil;

import dev.anvilcraft.lobsterplus.LobsterPlus;
import dev.anvilcraft.lobsterplus.block.SeasoningJarBlock;
import dev.anvilcraft.lobsterplus.block.ShrimpWheelBlock;
import dev.anvilcraft.lobsterplus.block.entity.ChoppingBoardBlockEntity;
import dev.anvilcraft.lobsterplus.block.entity.SeasoningJarBlockEntity;
import dev.anvilcraft.lobsterplus.food.FoodAttributeCatalog;
import dev.anvilcraft.lobsterplus.food.FoodAttributes;
import dev.anvilcraft.lobsterplus.init.ModBlocks;
import dev.anvilcraft.lobsterplus.init.ModItems;
import dev.dubhe.anvilcraft.api.event.AnvilEvent;
import dev.dubhe.anvilcraft.block.entity.CrushingTableBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.UseRemainder;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.DecoratedPotBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.AttachFace;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.transaction.Transaction;
import org.jspecify.annotations.NullMarked;

/**
 * 食物加工铁砧联动监听器，处理粉碎台产调味料、朝下调料罐自动调味与朝下虾轮重置清除。
 */
@NullMarked
@EventBusSubscriber(modid = LobsterPlus.MOD_ID)
public final class FoodProcessingAnvilListener {
    private FoodProcessingAnvilListener() {
    }

    @SubscribeEvent(priority = EventPriority.HIGH)
    public static void onAnvilLandFoodProcessing(AnvilEvent.OnLand event) {
        ServerLevel level = event.getLevel();
        BlockPos anvilPos = event.getPos();
        BlockPos belowPos = anvilPos.below();
        BlockPos belowTwoPos = anvilPos.below(2);
        BlockState belowState = level.getBlockState(belowPos);
        BlockState belowTwoState = level.getBlockState(belowTwoPos);

        if (tryCrushIntoSeasoningJar(level, belowPos, belowState, belowTwoPos, belowTwoState)) {
            return;
        }
        if (trySeasonChoppingBoard(level, belowPos, belowState, belowTwoPos, belowTwoState)) {
            return;
        }
        tryResetChoppingBoardWithShrimpWheel(level, belowState, belowTwoPos, belowTwoState);
    }

    private static boolean tryCrushIntoSeasoningJar(
        ServerLevel level,
        BlockPos crushingPos,
        BlockState crushingState,
        BlockPos jarPos,
        BlockState jarState
    ) {
        if (!crushingState.is(dev.dubhe.anvilcraft.init.block.ModBlocks.CRUSHING_TABLE.get())) {
            return false;
        }
        if (!jarState.is(ModBlocks.SEASONING_JAR.get())
            || jarState.getValue(SeasoningJarBlock.FACING) != Direction.UP) {
            return false;
        }
        if (!(level.getBlockEntity(crushingPos) instanceof CrushingTableBlockEntity crushingTable)
            || !(level.getBlockEntity(jarPos) instanceof SeasoningJarBlockEntity jar)) {
            return false;
        }
        if (jar.getRemainingCapacity() <= 0) {
            return false;
        }

        ResourceHandler<ItemResource> input = crushingTable.getInput();
        for (int slot = 0; slot < input.size(); slot++) {
            ItemResource resource = input.getResource(slot);
            if (resource.isEmpty() || input.getAmountAsInt(slot) <= 0 || resource.is(ModItems.SEASONING.get())) {
                continue;
            }
            ItemStack candidate = resource.toStack(1);
            FoodAttributes attributes = FoodAttributeCatalog.resolveAttributes(candidate);
            if (attributes.isEmpty()) {
                continue;
            }

            try (Transaction transaction = Transaction.openRoot()) {
                int extracted = input.extract(slot, resource, 1, transaction);
                if (extracted <= 0) {
                    continue;
                }
                ItemStack seasoning = FoodAttributeCatalog.createSeasoning(attributes);
                if (!jar.insertSeasoning(seasoning)) {
                    return false;
                }
                transaction.commit();
            }

            UseRemainder remainder = candidate.get(DataComponents.USE_REMAINDER);
            if (remainder != null) {
                ItemStack container = remainder.convertInto().create();
                if (!container.isEmpty()) {
                    Block.popResource(level, crushingPos.above(), container);
                }
            }
            crushingTable.onRecipeExecuted(10);
            jar.wobble(DecoratedPotBlockEntity.WobbleStyle.POSITIVE);
            level.playSound(
                null,
                jarPos,
                SoundEvents.DECORATED_POT_INSERT,
                SoundSource.BLOCKS,
                1f,
                0.9f + level.getRandom().nextFloat() * 0.2f
            );
            return true;
        }
        return false;
    }

    private static boolean trySeasonChoppingBoard(
        ServerLevel level,
        BlockPos jarPos,
        BlockState jarState,
        BlockPos boardPos,
        BlockState boardState
    ) {
        if (!jarState.is(ModBlocks.SEASONING_JAR.get())
            || jarState.getValue(SeasoningJarBlock.FACING) != Direction.DOWN) {
            return false;
        }
        if (!boardState.is(ModBlocks.CHOPPING_BOARD.get())) {
            return false;
        }
        if (!(level.getBlockEntity(jarPos) instanceof SeasoningJarBlockEntity jar)
            || !(level.getBlockEntity(boardPos) instanceof ChoppingBoardBlockEntity board)) {
            return false;
        }
        ItemStack firstSeasoning = jar.peekFirstSeasoning();
        if (firstSeasoning.isEmpty() || !board.hasTargetItem()) {
            return false;
        }
        FoodAttributes seasoningAttributes = FoodAttributeCatalog.resolveAttributes(firstSeasoning);
        if (!board.applySeasoning(seasoningAttributes)) {
            return false;
        }
        jar.removeFirstSeasoning();
        jar.wobble(DecoratedPotBlockEntity.WobbleStyle.POSITIVE);
        level.playSound(
            null,
            boardPos,
            SoundEvents.BUNDLE_REMOVE_ONE,
            SoundSource.BLOCKS,
            0.8f,
            0.9f + level.getRandom().nextFloat() * 0.2f
        );
        return true;
    }

    private static void tryResetChoppingBoardWithShrimpWheel(
        ServerLevel level,
        BlockState wheelState,
        BlockPos boardPos,
        BlockState boardState
    ) {
        if (!wheelState.is(ModBlocks.SHRIMP_WHEEL.get())
            || wheelState.getValue(ShrimpWheelBlock.FACE) != AttachFace.CEILING) {
            return;
        }
        if (!boardState.is(ModBlocks.CHOPPING_BOARD.get())) {
            return;
        }
        if (!(level.getBlockEntity(boardPos) instanceof ChoppingBoardBlockEntity board)) {
            return;
        }
        if (board.resetOrClearByShrimpWheel()) {
            level.playSound(null, boardPos, SoundEvents.GRINDSTONE_USE, SoundSource.BLOCKS, 1f, 1f);
        }
    }
}
