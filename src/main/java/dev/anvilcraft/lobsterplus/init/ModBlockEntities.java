package dev.anvilcraft.lobsterplus.init;

import dev.anvilcraft.lib.v2.registrum.util.entry.BlockEntityEntry;
import dev.anvilcraft.lobsterplus.block.entity.GiantResinBlockEntity;
import dev.anvilcraft.lobsterplus.client.renderer.blockentity.GiantResinBlockRenderer;
import org.jspecify.annotations.NullMarked;

import static dev.anvilcraft.lobsterplus.LobsterPlus.REGISTRATE;

@NullMarked
public class ModBlockEntities {
    public static final BlockEntityEntry<GiantResinBlockEntity> GIANT_RESIN_BLOCK = REGISTRATE
        .blockEntity("giant_resin_block", GiantResinBlockEntity::new)
        .validBlock(ModBlocks.GIANT_RESIN_BLOCK)
        .renderer(() -> GiantResinBlockRenderer::new)
        .register();

    public static void register() {
    }
}
