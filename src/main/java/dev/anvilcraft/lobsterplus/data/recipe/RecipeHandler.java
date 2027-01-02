package dev.anvilcraft.lobsterplus.data.recipe;

import dev.anvilcraft.lib.v2.registrum.providers.RegistrumRecipeProvider;
import dev.anvilcraft.lobsterplus.LobsterPlus;
import dev.anvilcraft.lobsterplus.recipe.SeasoningJarRecipe;
import net.minecraft.data.recipes.SpecialRecipeBuilder;

public class RecipeHandler {
    public static void init(RegistrumRecipeProvider provider) {
        AnvilFeatureRecipeLoader.init(provider);
        FastCookingRecipeLoader.init(provider);
        MultiblockConversionRecipeLoader.init(provider);
        TimeWarpRecipeLoader.init(provider);
        GiantResinStaffRecipeLoader.init(provider);
        BlockSmearRecipeLoader.init(provider);
        SpecialRecipeBuilder.special(category -> SeasoningJarRecipe.INSTANCE)
            .save(provider, LobsterPlus.of("seasoning_jar"));
        Issue9RecipeLoader.init(provider);
    }
}
