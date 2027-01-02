package dev.anvilcraft.lobsterplus.block;

import com.mojang.serialization.MapCodec;
import dev.anvilcraft.lib.v2.registrum.providers.loot.RegistrumBlockLootTables;
import dev.anvilcraft.lobsterplus.init.ModBlocks;
import net.minecraft.advancements.criterion.StatePropertiesPredicate;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.VegetationBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.predicates.LootItemBlockStatePropertyCondition;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jspecify.annotations.NullMarked;

/**
 * 砧菌方块，可由原版蘑菇受铁砧或虾砧影响蔓延产生，并按原版蘑菇规律自然蔓延与掉落基因段。
 */
@NullMarked
public class AnvilMushroomBlock extends VegetationBlock {
    public static final MapCodec<AnvilMushroomBlock> CODEC = simpleCodec(AnvilMushroomBlock::new);
    public static final BooleanProperty NATURAL = BooleanProperty.create("natural");
    public static final BooleanProperty LOBSTER_INFLUENCED = BooleanProperty.create("lobster_influenced");
    private static final VoxelShape SHAPE = Block.column(6d, 0d, 6d);
    private static final int SPREAD_CHANCE_DENOMINATOR = 25;
    private static final int MAX_NEARBY_MUSHROOMS = 5;
    private static final int FUNCTIONAL_GENE_WEIGHT = 618;
    private static final int BLANK_GENE_WEIGHT_LOBSTER = 3438;

    public enum AnvilInfluence {
        NONE,
        NORMAL_ANVIL,
        LOBSTER_ANVIL
    }

    public AnvilMushroomBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(
            this.stateDefinition.any()
                .setValue(NATURAL, false)
                .setValue(LOBSTER_INFLUENCED, false)
        );
    }

    @Override
    protected MapCodec<? extends VegetationBlock> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(NATURAL, LOBSTER_INFLUENCED);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return this.defaultBlockState();
    }

    @Override
    protected boolean mayPlaceOn(BlockState state, BlockGetter level, BlockPos pos) {
        return state.isSolidRender();
    }

    @Override
    protected boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
        BlockPos below = pos.below();
        BlockState belowState = level.getBlockState(below);
        if (belowState.is(BlockTags.OVERRIDES_MUSHROOM_LIGHT_REQUIREMENT)) {
            return true;
        }
        return level.getRawBrightness(pos, 0) < 13 && this.mayPlaceOn(belowState, level, below);
    }

    @Override
    protected void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (random.nextInt(SPREAD_CHANCE_DENOMINATOR) != 0) {
            return;
        }
        int remaining = MAX_NEARBY_MUSHROOMS;
        for (BlockPos check : BlockPos.betweenClosed(pos.offset(-4, -1, -4), pos.offset(4, 1, 4))) {
            if (level.getBlockState(check).is(this)) {
                remaining--;
                if (remaining <= 0) {
                    return;
                }
            }
        }

        BlockPos originPos = pos;
        BlockPos target = pos.offset(
            random.nextInt(3) - 1,
            random.nextInt(2) - random.nextInt(2),
            random.nextInt(3) - 1
        );
        for (int attempt = 0; attempt < 4; attempt++) {
            if (level.isEmptyBlock(target) && state.canSurvive(level, target)) {
                pos = target;
            }
            target = pos.offset(
                random.nextInt(3) - 1,
                random.nextInt(2) - random.nextInt(2),
                random.nextInt(3) - 1
            );
        }

        if (level.isEmptyBlock(target) && state.canSurvive(level, target)) {
            boolean lobsterNearby = detectNearbyAnvil(level, originPos, target) == AnvilInfluence.LOBSTER_ANVIL;
            level.setBlock(target, naturalState(lobsterNearby), Block.UPDATE_CLIENTS);
        }
    }

    public static BlockState naturalState(boolean lobsterInfluenced) {
        return ModBlocks.ANVIL_MUSHROOM.getDefaultState()
            .setValue(NATURAL, true)
            .setValue(LOBSTER_INFLUENCED, lobsterInfluenced);
    }

    /**
     * 检查源蘑菇或蔓延目标 3x3x3 邻域内是否存在虾砧或普通铁砧，虾砧优先级高于普通铁砧。
     */
    public static AnvilInfluence detectNearbyAnvil(LevelReader level, BlockPos originPos, BlockPos targetPos) {
        AnvilInfluence originInfluence = scanNeighborhood(level, originPos);
        if (originInfluence == AnvilInfluence.LOBSTER_ANVIL) {
            return AnvilInfluence.LOBSTER_ANVIL;
        }
        AnvilInfluence targetInfluence = scanNeighborhood(level, targetPos);
        if (targetInfluence == AnvilInfluence.LOBSTER_ANVIL) {
            return AnvilInfluence.LOBSTER_ANVIL;
        }
        if (originInfluence == AnvilInfluence.NORMAL_ANVIL || targetInfluence == AnvilInfluence.NORMAL_ANVIL) {
            return AnvilInfluence.NORMAL_ANVIL;
        }
        return AnvilInfluence.NONE;
    }

    private static AnvilInfluence scanNeighborhood(LevelReader level, BlockPos center) {
        AnvilInfluence found = AnvilInfluence.NONE;
        for (int dx = -1; dx <= 1; dx++) {
            for (int dy = -1; dy <= 1; dy++) {
                for (int dz = -1; dz <= 1; dz++) {
                    if (dx == 0 && dy == 0 && dz == 0) {
                        continue;
                    }
                    BlockState neighbor = level.getBlockState(center.offset(dx, dy, dz));
                    if (neighbor.is(ModBlocks.LOBSTER_ANVIL)) {
                        return AnvilInfluence.LOBSTER_ANVIL;
                    }
                    if (neighbor.is(BlockTags.ANVIL)) {
                        found = AnvilInfluence.NORMAL_ANVIL;
                    }
                }
            }
        }
        return found;
    }

    public static void loot(RegistrumBlockLootTables tables, AnvilMushroomBlock block) {
        LootTable.Builder builder = LootTable.lootTable()
            .withPool(
                LootPool.lootPool()
                    .add(LootItem.lootTableItem(block))
            )
            .withPool(
                LootPool.lootPool()
                    .when(LootItemBlockStatePropertyCondition.hasBlockStateProperties(block)
                        .setProperties(StatePropertiesPredicate.Builder.properties()
                            .hasProperty(NATURAL, true)
                            .hasProperty(LOBSTER_INFLUENCED, false)))
                    .add(LootItem.lootTableItem(ModBlocks.BLANK_GENE_SEGMENT.get()))
            )
            .withPool(
                LootPool.lootPool()
                    .when(LootItemBlockStatePropertyCondition.hasBlockStateProperties(block)
                        .setProperties(StatePropertiesPredicate.Builder.properties()
                            .hasProperty(NATURAL, true)
                            .hasProperty(LOBSTER_INFLUENCED, true)))
                    // 总权重 9000：9 种功能基因段各 618（合计 61.8%），空白基因段 3438（精确 38.2%）
                    .add(LootItem.lootTableItem(ModBlocks.MEMORY_GENE_SEGMENT.get()).setWeight(FUNCTIONAL_GENE_WEIGHT))
                    .add(LootItem.lootTableItem(ModBlocks.MODIFY_GENE_SEGMENT.get()).setWeight(FUNCTIONAL_GENE_WEIGHT))
                    .add(LootItem.lootTableItem(ModBlocks.JUMP_GENE_SEGMENT.get()).setWeight(FUNCTIONAL_GENE_WEIGHT))
                    .add(LootItem.lootTableItem(ModBlocks.EAT_GENE_SEGMENT.get()).setWeight(FUNCTIONAL_GENE_WEIGHT))
                    .add(LootItem.lootTableItem(ModBlocks.TRANSPORT_GENE_SEGMENT.get()).setWeight(FUNCTIONAL_GENE_WEIGHT))
                    .add(LootItem.lootTableItem(ModBlocks.EXCRETE_GENE_SEGMENT.get()).setWeight(FUNCTIONAL_GENE_WEIGHT))
                    .add(LootItem.lootTableItem(ModBlocks.NUTRITION_GENE_SEGMENT.get()).setWeight(FUNCTIONAL_GENE_WEIGHT))
                    .add(LootItem.lootTableItem(ModBlocks.MODIFIER_GENE_SEGMENT.get()).setWeight(FUNCTIONAL_GENE_WEIGHT))
                    .add(LootItem.lootTableItem(ModBlocks.DECAY_GENE_SEGMENT.get()).setWeight(FUNCTIONAL_GENE_WEIGHT))
                    .add(LootItem.lootTableItem(ModBlocks.BLANK_GENE_SEGMENT.get()).setWeight(BLANK_GENE_WEIGHT_LOBSTER))
            );
        tables.add(block, builder);
    }
}
