package dev.anvilcraft.lobsterplus.data;

import dev.anvilcraft.lobsterplus.init.ModItems;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.neoforged.neoforge.common.data.DataMapProvider;
import net.neoforged.neoforge.registries.datamaps.builtin.Compostable;
import net.neoforged.neoforge.registries.datamaps.builtin.NeoForgeDataMaps;
import org.jspecify.annotations.NullMarked;

import java.util.concurrent.CompletableFuture;

@NullMarked
public class ModDataMapProvider extends DataMapProvider {
    public ModDataMapProvider(PackOutput packOutput, CompletableFuture<HolderLookup.Provider> lookupProvider) {
        super(packOutput, lookupProvider);
    }

    @Override
    protected void gather(HolderLookup.Provider provider) {
        Compostable shrimpCompostable = new Compostable(0.3f);
        this.builder(NeoForgeDataMaps.COMPOSTABLES)
            .add(ModItems.SHRIMP_PASTE.getId(), shrimpCompostable, false)
            .add(ModItems.COOKED_SHRIMP_PASTE.getId(), shrimpCompostable, false)
            .add(ModItems.BIOLOGICAL_WETWARE.getId(), new Compostable(0.65f), false);
    }
}
