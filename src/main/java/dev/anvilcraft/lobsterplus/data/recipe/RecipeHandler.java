package dev.anvilcraft.lobsterplus.data.recipe;

import dev.anvilcraft.lib.v2.registrum.providers.generators.RegistrumRecipeProvider;
import dev.anvilcraft.lobsterplus.LobsterPlus;
import dev.anvilcraft.lobsterplus.recipe.SeasoningJarRecipe;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.recipes.SpecialRecipeBuilder;
import net.minecraft.resources.ResourceKey;

public class RecipeHandler {
    public static void init(RegistrumRecipeProvider provider) {
        AnvilFeatureRecipeLoader.init(provider);
        FastCookingRecipeLoader.init(provider);
        MultiblockConversionRecipeLoader.init(provider);
        TimeWarpRecipeLoader.init(provider);
        GiantResinStaffRecipeLoader.init(provider);
        BlockSmearRecipeLoader.init(provider);
        WetwareRecipeLoader.init(provider);
        SpecialRecipeBuilder.special(() -> SeasoningJarRecipe.INSTANCE)
            .save(provider, ResourceKey.create(Registries.RECIPE, LobsterPlus.of("seasoning_jar")));
        Issue9RecipeLoader.init(provider);
    }
}
