package dev.anvilcraft.lobsterplus.data.recipe;

import dev.anvilcraft.lib.v2.registrum.providers.RegistrumRecipeProvider;
import dev.anvilcraft.lobsterplus.LobsterPlus;
import dev.anvilcraft.lobsterplus.init.ModItems;
import dev.dubhe.anvilcraft.data.AnvilCraftDatagen;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.data.recipes.ShapedRecipeBuilder;
import net.minecraft.data.recipes.ShapelessRecipeBuilder;
import net.minecraft.world.item.Items;
import org.jspecify.annotations.NullMarked;

@NullMarked
public final class Issue9RecipeLoader {
    private Issue9RecipeLoader() {
    }

    public static void init(RegistrumRecipeProvider provider) {
        ShapedRecipeBuilder.shaped(RecipeCategory.REDSTONE, Items.STICKY_PISTON)
            .pattern("S")
            .pattern("P")
            .define('S', ModItems.SHRIMP_PASTE.get())
            .define('P', Items.PISTON)
            .unlockedBy(
                AnvilCraftDatagen.hasItem(ModItems.SHRIMP_PASTE),
                AnvilCraftDatagen.has(ModItems.SHRIMP_PASTE)
            )
            .unlockedBy(
                AnvilCraftDatagen.hasItem(Items.PISTON),
                AnvilCraftDatagen.has(Items.PISTON)
            )
            .save(provider, LobsterPlus.of("sticky_piston_from_shrimp_paste"));

        ShapelessRecipeBuilder.shapeless(RecipeCategory.FOOD, ModItems.SHRIMP_PASTE.get())
            .requires(Items.SLIME_BALL)
            .requires(dev.dubhe.anvilcraft.init.item.ModFoodItems.FLOUR.get())
            .unlockedBy(
                AnvilCraftDatagen.hasItem(Items.SLIME_BALL),
                AnvilCraftDatagen.has(Items.SLIME_BALL)
            )
            .unlockedBy(
                AnvilCraftDatagen.hasItem(dev.dubhe.anvilcraft.init.item.ModFoodItems.FLOUR),
                AnvilCraftDatagen.has(dev.dubhe.anvilcraft.init.item.ModFoodItems.FLOUR)
            )
            .save(provider, LobsterPlus.of("shrimp_paste_counterfeit"));
    }
}
