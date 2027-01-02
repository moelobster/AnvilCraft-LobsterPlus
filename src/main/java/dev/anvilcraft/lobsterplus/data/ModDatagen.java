package dev.anvilcraft.lobsterplus.data;

import dev.anvilcraft.lib.v2.registrum.providers.ProviderType;
import dev.anvilcraft.lobsterplus.LobsterPlus;
import dev.anvilcraft.lobsterplus.data.advancement.ModAdvancementsHandler;
import dev.anvilcraft.lobsterplus.data.lang.LangHandler;
import dev.anvilcraft.lobsterplus.data.loot.ModGlobalLootModifierProvider;
import dev.anvilcraft.lobsterplus.data.loot.ModLootTableProvider;
import dev.anvilcraft.lobsterplus.data.recipe.RecipeHandler;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.DataGenerator;
import net.minecraft.data.PackOutput;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.data.event.GatherDataEvent;
import org.jspecify.annotations.NullMarked;

import java.util.concurrent.CompletableFuture;

import static dev.anvilcraft.lobsterplus.LobsterPlus.REGISTRATE;

@NullMarked
@EventBusSubscriber(modid = LobsterPlus.MOD_ID)
public class ModDatagen {
    /**
     * 初始化生成器
     */
    public static void init() {
        REGISTRATE.addDataGenerator(ProviderType.LANG, LangHandler::init);
        REGISTRATE.addDataGenerator(ProviderType.RECIPE, RecipeHandler::init);
        REGISTRATE.addDataGenerator(ProviderType.ADVANCEMENT, ModAdvancementsHandler::init);
    }

    @SubscribeEvent
    public static void gatherClientData(GatherDataEvent.Client event) {
        addCustomProviders(event);
    }

    @SubscribeEvent
    public static void gatherServerData(GatherDataEvent.Server event) {
        addCustomProviders(event);
    }

    private static void addCustomProviders(GatherDataEvent event) {
        DataGenerator generator = event.getGenerator();
        PackOutput packOutput = generator.getPackOutput();
        CompletableFuture<HolderLookup.Provider> lookupProvider = event.getLookupProvider();
        generator.addProvider(true, new ModLootTableProvider(packOutput, lookupProvider));
        generator.addProvider(true, new ModGlobalLootModifierProvider(packOutput, lookupProvider));
        generator.addProvider(true, new ModDataMapProvider(packOutput, lookupProvider));
    }
}
