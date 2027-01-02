package dev.anvilcraft.lobsterplus.data;

import dev.anvilcraft.lib.v2.registrum.providers.ProviderType;
import dev.anvilcraft.lobsterplus.LobsterPlus;
import dev.anvilcraft.lobsterplus.data.advancement.ModAdvancementsHandler;
import dev.anvilcraft.lobsterplus.data.lang.LangHandler;
import dev.anvilcraft.lobsterplus.data.loot.ModGlobalLootModifierProvider;
import dev.anvilcraft.lobsterplus.data.loot.ModLootTables;
import dev.anvilcraft.lobsterplus.data.recipe.RecipeHandler;
import net.minecraft.core.registries.Registries;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.data.event.GatherDataEvent;
import org.jspecify.annotations.NullMarked;

import static dev.anvilcraft.lobsterplus.LobsterPlus.REGISTRATE;

@NullMarked
@EventBusSubscriber(modid = LobsterPlus.MOD_ID)
public class ModDatagen {
    /**
     * 初始化生成器
     */
    public static void init() {
        REGISTRATE.getDataGenInitializer().add(Registries.LOOT_TABLE, ModLootTables::bootstrap);
        REGISTRATE.addDataGenerator(ProviderType.LANG, LangHandler::init);
        REGISTRATE.addDataGenerator(ProviderType.RECIPE, RecipeHandler::init);
        REGISTRATE.addDataGenerator(ProviderType.ADVANCEMENT, ModAdvancementsHandler::init);
    }

    @SubscribeEvent
    public static void gatherClientData(GatherDataEvent.Client event) {
        event.addProvider((output, registries) -> new ModGlobalLootModifierProvider(output, registries));
    }

    @SubscribeEvent
    public static void gatherServerData(GatherDataEvent.Server event) {
        event.addProvider((output, registries) -> new ModGlobalLootModifierProvider(output, registries));
    }
}
