package dev.anvilcraft.lobsterplus.init;

import dev.anvilcraft.lib.v2.registrum.util.entry.BlockEntityEntry;
import dev.anvilcraft.lobsterplus.block.entity.ChoppingBoardBlockEntity;
import dev.anvilcraft.lobsterplus.block.entity.GiantResinBlockEntity;
import dev.anvilcraft.lobsterplus.block.entity.SeasoningJarBlockEntity;
import dev.anvilcraft.lobsterplus.client.renderer.blockentity.ChoppingBoardBlockEntityRenderer;
import dev.anvilcraft.lobsterplus.client.renderer.blockentity.GiantResinBlockRenderer;
import dev.anvilcraft.lobsterplus.client.renderer.blockentity.SeasoningJarRenderer;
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

    public static void register() {
    }
}
