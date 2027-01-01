package dev.anvilcraft.lobsterplus.data.loot;

import dev.anvilcraft.lobsterplus.LobsterPlus;
import dev.anvilcraft.lobsterplus.init.ModItems;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.predicates.LootItemRandomChanceWithEnchantedBonusCondition;
import net.minecraft.world.level.storage.loot.providers.number.ints.ConstantValue;
import org.jspecify.annotations.NullMarked;

@NullMarked
public final class ModLootTables {
    public static final ResourceKey<LootTable> NAUTILUS_SHRIMP_PASTE = ResourceKey.create(
        Registries.LOOT_TABLE,
        LobsterPlus.of("entities/nautilus_shrimp_paste")
    );

    private ModLootTables() {
    }

    public static void bootstrap(BootstrapContext<LootTable> context) {
        HolderGetter<Enchantment> enchantments = context.lookup(Registries.ENCHANTMENT);
        context.register(
            NAUTILUS_SHRIMP_PASTE,
            LootTable.lootTable()
                .setParamSet(LootContextParamSets.ENTITY)
                .withPool(
                    LootPool.lootPool()
                        .setRolls(Holder.direct(new ConstantValue(1)))
                        .add(LootItem.lootTableItem(ModItems.SHRIMP_PASTE.get()))
                        .when(LootItemRandomChanceWithEnchantedBonusCondition.randomChanceAndLootingBoost(
                            enchantments,
                            0.4F,
                            0.2F
                        ))
                )
                .build()
        );
    }
}
