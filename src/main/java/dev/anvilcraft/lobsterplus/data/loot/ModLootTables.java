package dev.anvilcraft.lobsterplus.data.loot;

import dev.anvilcraft.lobsterplus.LobsterPlus;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.storage.loot.LootTable;
import org.jspecify.annotations.NullMarked;

@NullMarked
public final class ModLootTables {
    public static final ResourceKey<LootTable> NAUTILUS_SHRIMP_PASTE = ResourceKey.create(
        Registries.LOOT_TABLE,
        LobsterPlus.of("entities/nautilus_shrimp_paste")
    );

    private ModLootTables() {
    }
}
