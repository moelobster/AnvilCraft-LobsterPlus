package dev.anvilcraft.lobsterplus.init;

import dev.anvilcraft.lib.v2.registrum.util.entry.BlockEntry;
import dev.anvilcraft.lobsterplus.LobsterPlus;
import dev.anvilcraft.lobsterplus.block.AnvilMushroomBlock;
import dev.anvilcraft.lobsterplus.block.ChoppingBoardBlock;
import dev.anvilcraft.lobsterplus.block.GeneWeaverBlock;
import dev.anvilcraft.lobsterplus.block.GiantResinBlock;
import dev.anvilcraft.lobsterplus.block.LobsterAnvilBlock;
import dev.anvilcraft.lobsterplus.block.SeasoningJarBlock;
import dev.anvilcraft.lobsterplus.block.ShrimpPasteBlock;
import dev.anvilcraft.lobsterplus.block.ShrimpPastePressurePlateBlock;
import dev.anvilcraft.lobsterplus.block.ShrimpWheelBlock;
import dev.anvilcraft.lobsterplus.block.gene.AbstractGeneSegmentBlock;
import dev.anvilcraft.lobsterplus.block.gene.BlankGeneSegmentBlock;
import dev.anvilcraft.lobsterplus.block.gene.DecayGeneSegmentBlock;
import dev.anvilcraft.lobsterplus.block.gene.EatGeneSegmentBlock;
import dev.anvilcraft.lobsterplus.block.gene.ExcreteGeneSegmentBlock;
import dev.anvilcraft.lobsterplus.block.gene.JumpGeneSegmentBlock;
import dev.anvilcraft.lobsterplus.block.gene.MemoryGeneSegmentBlock;
import dev.anvilcraft.lobsterplus.block.gene.ModifierGeneSegmentBlock;
import dev.anvilcraft.lobsterplus.block.gene.ModifyGeneSegmentBlock;
import dev.anvilcraft.lobsterplus.block.gene.NutritionGeneSegmentBlock;
import dev.anvilcraft.lobsterplus.block.gene.TransportGeneSegmentBlock;
import dev.anvilcraft.lobsterplus.block.gene.WetwareCoreGeneSegmentBlock;
import dev.anvilcraft.lobsterplus.client.renderer.item.SeasoningJarSpecialRenderer;
import dev.anvilcraft.lobsterplus.data.recipe.RegistrumBlockRecipeLoader;
import dev.anvilcraft.lobsterplus.item.GeneSegmentBlockItem;
import dev.anvilcraft.lobsterplus.item.GiantResinBlockItem;
import dev.anvilcraft.lobsterplus.item.SeasoningJarBlockItem;
import dev.dubhe.anvilcraft.init.block.ModBlockTags;
import dev.dubhe.anvilcraft.util.registrater.DataGenUtil;
import net.minecraft.client.data.models.model.ItemModelUtils;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.sounds.BlockSoundSets;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.PushReaction;

import java.util.function.Function;

import static dev.anvilcraft.lobsterplus.LobsterPlus.REGISTRATE;

public class ModBlocks {
    static {
        REGISTRATE.defaultCreativeTab(ModItemGroups.Mod_ITEMS.key());
    }

    public static final BlockEntry<LobsterAnvilBlock> LOBSTER_ANVIL = REGISTRATE
            .block("lobster_anvil", LobsterAnvilBlock::new)
            .initialProperties(() -> Blocks.FIRE_CORAL_BLOCK)
            .properties(p -> p.noOcclusion().isValidSpawn(Blocks::never))
            .blockstate(DataGenUtil::noExtraModelOrState)
            .item()
            .tag(ItemTags.ANVIL)
            .build()
            .tag(BlockTags.ANVIL, BlockTags.MINEABLE_WITH_PICKAXE, ModBlockTags.NON_MAGNETIC, ModBlockTags.CANT_BROKEN_ANVIL)
            .recipe(RegistrumBlockRecipeLoader::LobsterAnvil)
            .register();

    public static final BlockEntry<ShrimpPasteBlock> SHRIMP_PASTE_BLOCK = REGISTRATE
            .block("shrimp_paste_block", ShrimpPasteBlock::new)
            .initialProperties(() -> Blocks.CLAY)
            .properties(p -> p.friction(0.989F).strength(0.8F).sound(BlockSoundSets.SLIME_BLOCK))
            .blockstate(DataGenUtil::noExtraModelOrState)
            .item()
            .model(DataGenUtil::noExtraModelOrState)
            .build()
            .tag(BlockTags.MINEABLE_WITH_SHOVEL)
            .recipe(RegistrumBlockRecipeLoader::shrimpPasteBlock)
            .register();

    public static final BlockEntry<GiantResinBlock> GIANT_RESIN_BLOCK = REGISTRATE
            .block("giant_resin_block", GiantResinBlock::new)
            .initialProperties(() -> Blocks.SLIME_BLOCK)
            .properties(p -> p
                    .noOcclusion()
                    .isViewBlocking((state, level, pos, aabb) -> false)
                    .sound(BlockSoundSets.HONEY_BLOCK)
                    .strength(0.8F)
                    .pushReaction(PushReaction.IMMOVEABLE)
                    .bounceRestitution(0.0F))
            .blockstate(DataGenUtil::noExtraModelOrState)
            .loot(GiantResinBlock::loot)
            .item(GiantResinBlockItem::new)
            .model(DataGenUtil::onlyInfo)
            .build()
            .register();

    public static final BlockEntry<ShrimpWheelBlock> SHRIMP_WHEEL = REGISTRATE
            .block("shrimp_wheel", ShrimpWheelBlock::new)
            .initialProperties(() -> Blocks.GRINDSTONE)
            .blockstate(DataGenUtil::noExtraModelOrState)
            .item()
            .model(DataGenUtil::noExtraModelOrState)
            .build()
            .tag(BlockTags.MINEABLE_WITH_PICKAXE)
            .recipe(RegistrumBlockRecipeLoader::shrimpWheel)
            .register();

    public static final BlockEntry<SeasoningJarBlock> SEASONING_JAR = REGISTRATE
            .block("seasoning_jar", SeasoningJarBlock::new)
            .initialProperties(() -> Blocks.DECORATED_POT)
            .properties(p -> p.noOcclusion().strength(0.6F))
            .blockstate(DataGenUtil::noExtraModelOrState)
            .loot(SeasoningJarBlock::loot)
            .item(SeasoningJarBlockItem::new)
            .properties(p -> p.stacksTo(1))
            .model(() -> (ctx, generator) -> generator.itemModelOutput.accept(
                    ctx.get(),
                    ItemModelUtils.specialModel(
                            LobsterPlus.of("item/seasoning_jar"),
                            new SeasoningJarSpecialRenderer.Unbaked()
                    )
            ))
            .build()
            .tag(BlockTags.MINEABLE_WITH_PICKAXE)
            .register();

    public static final BlockEntry<ChoppingBoardBlock> CHOPPING_BOARD = REGISTRATE
            .block("chopping_board", ChoppingBoardBlock::new)
            .initialProperties(() -> Blocks.IRON_BLOCK)
            .properties(p -> p.noOcclusion().strength(3.0F, 3.0F))
            .lang("Processing Table - Chopping Board")
            .blockstate(DataGenUtil::noExtraModelOrState)
            .loot(ChoppingBoardBlock::loot)
            .item()
            .lang("Processing Table - Chopping Board")
            .model(DataGenUtil::onlyInfo)
            .build()
            .tag(BlockTags.MINEABLE_WITH_PICKAXE)
            .register();

    public static final BlockEntry<ShrimpPastePressurePlateBlock> SHRIMP_PASTE_PRESSURE_PLATE = REGISTRATE
            .block("shrimp_paste_pressure_plate", ShrimpPastePressurePlateBlock::new)
            .initialProperties(() -> Blocks.STONE_PRESSURE_PLATE)
            .properties(p -> p.noCollision().strength(0.5f).pushReaction(PushReaction.POPPED))
            .blockstate(DataGenUtil::noExtraModelOrState)
            .item()
            .model(DataGenUtil::noExtraModelOrState)
            .build()
            .tag(BlockTags.PRESSURE_PLATES, BlockTags.MINEABLE_WITH_SHOVEL)
            .recipe(RegistrumBlockRecipeLoader::shrimpPastePressurePlate)
            .register();

    public static final BlockEntry<AnvilMushroomBlock> ANVIL_MUSHROOM = REGISTRATE
            .block("anvil_mushroom", AnvilMushroomBlock::new)
            .initialProperties(() -> Blocks.BROWN_MUSHROOM)
            .properties(p -> p.noCollision().randomTicks().instabreak().pushReaction(PushReaction.POPPED))
            .lang("Anvil Mushroom")
            .blockstate(DataGenUtil::noExtraModelOrState)
            .loot(AnvilMushroomBlock::loot)
            .item()
            .lang("Anvil Mushroom")
            .model(DataGenUtil::onlyInfo)
            .build()
            .register();

    public static final BlockEntry<GeneWeaverBlock> GENE_WEAVER = REGISTRATE
            .block("gene_weaver", GeneWeaverBlock::new)
            .initialProperties(() -> Blocks.IRON_BLOCK)
            .properties(p -> p.noOcclusion().strength(3.0F, 6.0F))
            .lang("Gene Weaver")
            .blockstate(DataGenUtil::noExtraModelOrState)
            .item()
            .lang("Gene Weaver")
            .model(DataGenUtil::onlyInfo)
            .build()
            .tag(BlockTags.MINEABLE_WITH_PICKAXE)
            .register();

    public static final BlockEntry<BlankGeneSegmentBlock> BLANK_GENE_SEGMENT = registerGeneSegment(
            "blank_gene_segment",
            "Blank Gene Segment",
            BlankGeneSegmentBlock::new
    );

    public static final BlockEntry<MemoryGeneSegmentBlock> MEMORY_GENE_SEGMENT = registerGeneSegment(
            "memory_gene_segment",
            "Gene Segment - Memory",
            MemoryGeneSegmentBlock::new
    );

    public static final BlockEntry<ModifyGeneSegmentBlock> MODIFY_GENE_SEGMENT = registerGeneSegment(
            "modify_gene_segment",
            "Gene Segment - Modify",
            ModifyGeneSegmentBlock::new
    );

    public static final BlockEntry<WetwareCoreGeneSegmentBlock> WETWARE_CORE_GENE_SEGMENT = registerGeneSegment(
            "wetware_core_gene_segment",
            "Gene Segment - Wetware Core",
            WetwareCoreGeneSegmentBlock::new
    );

    public static final BlockEntry<JumpGeneSegmentBlock> JUMP_GENE_SEGMENT = registerGeneSegment(
            "jump_gene_segment",
            "Gene Segment - Jump",
            JumpGeneSegmentBlock::new
    );

    public static final BlockEntry<EatGeneSegmentBlock> EAT_GENE_SEGMENT = registerGeneSegment(
            "eat_gene_segment",
            "Gene Segment - Eat",
            EatGeneSegmentBlock::new
    );

    public static final BlockEntry<TransportGeneSegmentBlock> TRANSPORT_GENE_SEGMENT = registerGeneSegment(
            "transport_gene_segment",
            "Gene Segment - Transport",
            TransportGeneSegmentBlock::new
    );

    public static final BlockEntry<ExcreteGeneSegmentBlock> EXCRETE_GENE_SEGMENT = registerGeneSegment(
            "excrete_gene_segment",
            "Gene Segment - Excrete",
            ExcreteGeneSegmentBlock::new
    );

    public static final BlockEntry<NutritionGeneSegmentBlock> NUTRITION_GENE_SEGMENT = registerGeneSegment(
            "nutrition_gene_segment",
            "Gene Segment - Nutrition",
            NutritionGeneSegmentBlock::new
    );

    public static final BlockEntry<ModifierGeneSegmentBlock> MODIFIER_GENE_SEGMENT = registerGeneSegment(
            "modifier_gene_segment",
            "Gene Segment - Modifier",
            ModifierGeneSegmentBlock::new
    );

    public static final BlockEntry<DecayGeneSegmentBlock> DECAY_GENE_SEGMENT = registerGeneSegment(
            "decay_gene_segment",
            "Gene Segment - Decay",
            DecayGeneSegmentBlock::new
    );

    private static <T extends AbstractGeneSegmentBlock> BlockEntry<T> registerGeneSegment(
            String id,
            String englishName,
            Function<BlockBehaviour.Properties, T> factory
    ) {
        return REGISTRATE
                .block(id, factory::apply)
                .initialProperties(() -> Blocks.SLIME_BLOCK)
                .properties(p -> p
                        .noOcclusion()
                        .noLootTable()
                        .strength(0.6F)
                        .sound(BlockSoundSets.SLIME_BLOCK)
                        .pushReaction(PushReaction.POPPED))
                .lang(englishName)
                .blockstate(DataGenUtil::noExtraModelOrState)
                .loot(DataGenUtil::noLoot)
                .item(GeneSegmentBlockItem::new)
                .lang(englishName)
                .model(DataGenUtil::onlyInfo)
                .build()
                .register();
    }
    public static void register() {
    }
}
