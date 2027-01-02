package dev.anvilcraft.lobsterplus.init;

import dev.anvilcraft.lib.v2.registrum.util.entry.EntityEntry;
import dev.anvilcraft.lobsterplus.entity.ShrimpPasteProjectile;
import net.minecraft.client.renderer.entity.ThrownItemRenderer;
import net.minecraft.world.entity.MobCategory;
import org.jspecify.annotations.NullMarked;

import static dev.anvilcraft.lobsterplus.LobsterPlus.REGISTRATE;

@NullMarked
public class ModEntities {
    public static final EntityEntry<ShrimpPasteProjectile> SHRIMP_PASTE = REGISTRATE
        .<ShrimpPasteProjectile>entity("shrimp_paste", ShrimpPasteProjectile::new, MobCategory.MISC)
        .properties(builder -> builder
            .sized(0.25f, 0.25f)
            .clientTrackingRange(4)
            .updateInterval(10)
            .noLootTable())
        .renderer(() -> ThrownItemRenderer::new)
        .lang("Thrown Shrimp Paste")
        .register();

    public static void register() {
    }
}
