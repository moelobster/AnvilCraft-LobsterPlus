package dev.anvilcraft.lobsterplus.init;

import dev.anvilcraft.lib.v2.registrum.util.entry.BlockEntityEntry;
import dev.anvilcraft.lobsterplus.block.entity.ChoppingBoardBlockEntity;
import dev.anvilcraft.lobsterplus.block.entity.GeneWeaverBlockEntity;
import dev.anvilcraft.lobsterplus.block.entity.GiantResinBlockEntity;
import dev.anvilcraft.lobsterplus.block.entity.SeasoningJarBlockEntity;
import dev.anvilcraft.lobsterplus.block.entity.gene.JumpGeneSegmentBlockEntity;
import dev.anvilcraft.lobsterplus.block.entity.gene.MemoryGeneSegmentBlockEntity;
import dev.anvilcraft.lobsterplus.block.entity.gene.ModifyGeneSegmentBlockEntity;
import dev.anvilcraft.lobsterplus.block.entity.gene.NutritionGeneSegmentBlockEntity;
import dev.anvilcraft.lobsterplus.block.entity.gene.TransportGeneSegmentBlockEntity;
import dev.anvilcraft.lobsterplus.block.entity.gene.WetwareCoreGeneSegmentBlockEntity;
import dev.anvilcraft.lobsterplus.client.renderer.blockentity.ChoppingBoardBlockEntityRenderer;
import dev.anvilcraft.lobsterplus.client.renderer.blockentity.GiantResinBlockRenderer;
import dev.anvilcraft.lobsterplus.client.renderer.blockentity.SeasoningJarRenderer;
import dev.anvilcraft.lobsterplus.client.renderer.blockentity.WetwareCoreBlockEntityRenderer;
import org.jspecify.annotations.NullMarked;

import static dev.anvilcraft.lobsterplus.LobsterPlus.REGISTRATE;

@NullMarked
public class ModBlockEntities {
    public static final BlockEntityEntry<GiantResinBlockEntity> GIANT_RESIN_BLOCK = REGISTRATE
        .blockEntity("giant_resin_block", GiantResinBlockEntity::new)
        .validBlock(ModBlocks.GIANT_RESIN_BLOCK)
        .renderer(() -> GiantResinBlockRenderer::new)
        .register();

    public static final BlockEntityEntry<SeasoningJarBlockEntity> SEASONING_JAR = REGISTRATE
        .blockEntity("seasoning_jar", SeasoningJarBlockEntity::new)
        .validBlock(ModBlocks.SEASONING_JAR)
        .renderer(() -> SeasoningJarRenderer::new)
        .register();

    public static final BlockEntityEntry<ChoppingBoardBlockEntity> CHOPPING_BOARD = REGISTRATE
        .blockEntity("chopping_board", ChoppingBoardBlockEntity::new)
        .validBlock(ModBlocks.CHOPPING_BOARD)
        .renderer(() -> ChoppingBoardBlockEntityRenderer::new)
        .register();

    public static final BlockEntityEntry<GeneWeaverBlockEntity> GENE_WEAVER = REGISTRATE
        .blockEntity("gene_weaver", GeneWeaverBlockEntity::new)
        .validBlock(ModBlocks.GENE_WEAVER)
        .register();

    public static final BlockEntityEntry<MemoryGeneSegmentBlockEntity> MEMORY_GENE_SEGMENT = REGISTRATE
        .blockEntity("memory_gene_segment", MemoryGeneSegmentBlockEntity::new)
        .validBlock(ModBlocks.MEMORY_GENE_SEGMENT)
        .register();

    public static final BlockEntityEntry<ModifyGeneSegmentBlockEntity> MODIFY_GENE_SEGMENT = REGISTRATE
        .blockEntity("modify_gene_segment", ModifyGeneSegmentBlockEntity::new)
        .validBlock(ModBlocks.MODIFY_GENE_SEGMENT)
        .register();

    public static final BlockEntityEntry<WetwareCoreGeneSegmentBlockEntity> WETWARE_CORE_GENE_SEGMENT = REGISTRATE
        .blockEntity("wetware_core_gene_segment", WetwareCoreGeneSegmentBlockEntity::new)
        .validBlock(ModBlocks.WETWARE_CORE_GENE_SEGMENT)
        .renderer(() -> WetwareCoreBlockEntityRenderer::new)
        .register();

    public static final BlockEntityEntry<JumpGeneSegmentBlockEntity> JUMP_GENE_SEGMENT = REGISTRATE
        .blockEntity("jump_gene_segment", JumpGeneSegmentBlockEntity::new)
        .validBlock(ModBlocks.JUMP_GENE_SEGMENT)
        .register();

    public static final BlockEntityEntry<TransportGeneSegmentBlockEntity> TRANSPORT_GENE_SEGMENT = REGISTRATE
        .blockEntity("transport_gene_segment", TransportGeneSegmentBlockEntity::new)
        .validBlock(ModBlocks.TRANSPORT_GENE_SEGMENT)
        .register();

    public static final BlockEntityEntry<NutritionGeneSegmentBlockEntity> NUTRITION_GENE_SEGMENT = REGISTRATE
        .blockEntity("nutrition_gene_segment", NutritionGeneSegmentBlockEntity::new)
        .validBlock(ModBlocks.NUTRITION_GENE_SEGMENT)
        .register();

    public static void register() {
    }
}
