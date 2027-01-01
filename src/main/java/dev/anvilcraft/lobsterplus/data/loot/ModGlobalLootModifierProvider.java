package dev.anvilcraft.lobsterplus.data.loot;

import dev.anvilcraft.lobsterplus.LobsterPlus;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.Identifier;
import net.neoforged.neoforge.common.data.GlobalLootModifierProvider;
import net.neoforged.neoforge.common.loot.AddTableLootModifier;
import net.neoforged.neoforge.common.loot.LootTableIdCondition;
import org.jspecify.annotations.NullMarked;

import java.util.Optional;
import java.util.concurrent.CompletableFuture;

@NullMarked
public class ModGlobalLootModifierProvider extends GlobalLootModifierProvider {
    public ModGlobalLootModifierProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> registries) {
        super(output.withModId(LobsterPlus.MOD_ID), registries);
    }

    @Override
    protected void start() {
        this.add(
            "nautilus_shrimp_paste",
            new AddTableLootModifier(
                Optional.of(Holder.direct(
                    LootTableIdCondition.builder(Identifier.withDefaultNamespace("entities/nautilus")).build()
                )),
                0,
                ModLootTables.NAUTILUS_SHRIMP_PASTE
            )
        );
    }
}
