package dev.anvilcraft.lobsterplus.data.recipe;

import dev.anvilcraft.lib.v2.registrum.providers.generators.RegistrumRecipeProvider;
import dev.anvilcraft.lobsterplus.init.ModBlocks;
import dev.anvilcraft.lobsterplus.init.ModItems;
import dev.dubhe.anvilcraft.data.AnvilCraftDatagen;
import net.minecraft.core.HolderGetter;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.data.recipes.ShapedRecipeBuilder;
import net.minecraft.data.recipes.ShapelessRecipeBuilder;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import org.jspecify.annotations.NullMarked;

/**
 * 湿件科技相关合成配方生成器（生物湿件、织因机、虾滑杖与湿件核心基因段）。
 */
@NullMarked
public final class WetwareRecipeLoader {
    private WetwareRecipeLoader() {
    }

    public static void init(RegistrumRecipeProvider provider) {
        HolderGetter<Item> lookup = provider.getItems();

        ShapedRecipeBuilder.shaped(lookup, RecipeCategory.MISC, ModItems.BIOLOGICAL_WETWARE.get())
            .pattern("A")
            .pattern("B")
            .pattern("C")
            .define('A', ModBlocks.BLANK_GENE_SEGMENT.get())
            .define('B', ModItems.SHRIMP_PASTE.get())
            .define('C', dev.dubhe.anvilcraft.init.item.ModItems.PROCESSOR.get())
            .unlockedBy(
                AnvilCraftDatagen.hasItem(ModBlocks.BLANK_GENE_SEGMENT),
                AnvilCraftDatagen.has(lookup, ModBlocks.BLANK_GENE_SEGMENT)
            )
            .save(provider);

        ShapedRecipeBuilder.shaped(lookup, RecipeCategory.REDSTONE, ModBlocks.GENE_WEAVER.get())
            .pattern("AB")
            .pattern("CD")
            .define('A', ModItems.BIOLOGICAL_WETWARE.get())
            .define('B', dev.dubhe.anvilcraft.init.item.ModItems.CIRCUIT_BOARD.get())
            .define('C', Items.LOOM)
            .define('D', dev.dubhe.anvilcraft.init.block.ModBlocks.STRUCTURE_SCANNER.get())
            .unlockedBy(
                AnvilCraftDatagen.hasItem(ModItems.BIOLOGICAL_WETWARE),
                AnvilCraftDatagen.has(lookup, ModItems.BIOLOGICAL_WETWARE)
            )
            .save(provider);

        ShapelessRecipeBuilder.shapeless(lookup, RecipeCategory.TOOLS, ModItems.SHRIMP_PASTE_STAFF.get())
            .requires(ModBlocks.SHRIMP_PASTE_BLOCK.get())
            .requires(dev.dubhe.anvilcraft.init.item.ModItems.ANVIL_HAMMER.get())
            .unlockedBy(
                AnvilCraftDatagen.hasItem(ModBlocks.SHRIMP_PASTE_BLOCK),
                AnvilCraftDatagen.has(lookup, ModBlocks.SHRIMP_PASTE_BLOCK)
            )
            .save(provider);

        ShapelessRecipeBuilder.shapeless(lookup, RecipeCategory.REDSTONE, ModBlocks.WETWARE_CORE_GENE_SEGMENT.get())
            .requires(ModBlocks.BLANK_GENE_SEGMENT.get())
            .requires(ModItems.BIOLOGICAL_WETWARE.get())
            .unlockedBy(
                AnvilCraftDatagen.hasItem(ModItems.BIOLOGICAL_WETWARE),
                AnvilCraftDatagen.has(lookup, ModItems.BIOLOGICAL_WETWARE)
            )
            .save(provider);
    }
}
