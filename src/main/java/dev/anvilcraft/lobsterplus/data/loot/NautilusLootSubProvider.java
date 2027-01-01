package dev.anvilcraft.lobsterplus.data.loot;

import dev.anvilcraft.lobsterplus.init.ModItems;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.loot.LootTableSubProvider;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.predicates.LootItemRandomChanceWithEnchantedBonusCondition;
import net.minecraft.world.level.storage.loot.providers.number.ConstantValue;
import org.jspecify.annotations.NullMarked;

import java.util.function.BiConsumer;

@NullMarked
public class NautilusLootSubProvider implements LootTableSubProvider {
    private final HolderLookup.Provider registries;

    public NautilusLootSubProvider(HolderLookup.Provider registries) {
        this.registries = registries;
    }

    @Override
    public void generate(BiConsumer<ResourceKey<LootTable>, LootTable.Builder> consumer) {
        consumer.accept(
            ModLootTables.NAUTILUS_SHRIMP_PASTE,
            LootTable.lootTable()
                .withPool(
                    LootPool.lootPool()
                        .setRolls(ConstantValue.exactly(1f))
                        .add(LootItem.lootTableItem(ModItems.SHRIMP_PASTE.get()))
                        .when(LootItemRandomChanceWithEnchantedBonusCondition.randomChanceAndLootingBoost(
                            this.registries,
                            0.4f,
                            0.2f
                        ))
                )
        );
    }
}
