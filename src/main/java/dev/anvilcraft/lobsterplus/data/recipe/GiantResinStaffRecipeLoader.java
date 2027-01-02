package dev.anvilcraft.lobsterplus.data.recipe;

import dev.anvilcraft.lib.v2.registrum.providers.RegistrumRecipeProvider;
import dev.anvilcraft.lobsterplus.init.ModBlocks;
import dev.anvilcraft.lobsterplus.init.ModItems;
import dev.dubhe.anvilcraft.data.AnvilCraftDatagen;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.data.recipes.ShapelessRecipeBuilder;
import org.jspecify.annotations.NullMarked;

@NullMarked
public final class GiantResinStaffRecipeLoader {
    private GiantResinStaffRecipeLoader() {
    }

    public static void init(RegistrumRecipeProvider provider) {
        ShapelessRecipeBuilder.shapeless(RecipeCategory.TOOLS, ModItems.GIANT_RESIN_STAFF.get())
            .requires(dev.dubhe.anvilcraft.init.item.ModItems.ANVIL_HAMMER.get())
            .requires(ModBlocks.GIANT_RESIN_BLOCK.get())
            .unlockedBy(
                AnvilCraftDatagen.hasItem(ModBlocks.GIANT_RESIN_BLOCK),
                AnvilCraftDatagen.has(ModBlocks.GIANT_RESIN_BLOCK)
            )
            .save(provider);
    }
}
