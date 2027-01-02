package dev.anvilcraft.lobsterplus.data.recipe;

import dev.anvilcraft.lib.v2.registrum.providers.DataGenContext;
import dev.anvilcraft.lib.v2.registrum.providers.generators.RegistrumRecipeProvider;
import dev.anvilcraft.lobsterplus.LobsterPlus;
import dev.anvilcraft.lobsterplus.init.ModBlocks;
import dev.anvilcraft.lobsterplus.init.ModItems;
import dev.dubhe.anvilcraft.data.AnvilCraftDatagen;
import net.minecraft.core.HolderGetter;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.data.recipes.ShapedRecipeBuilder;
import net.minecraft.data.recipes.ShapelessRecipeBuilder;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;

public class RegistrumBlockRecipeLoader {
    public static <T extends Block> void LobsterAnvil(DataGenContext<Block, T> ctx, RegistrumRecipeProvider provider) {
        HolderGetter<Item> lookup = provider.getItems();
        ShapedRecipeBuilder.shaped(lookup, RecipeCategory.MISC, ctx.get())
                .pattern("AAA")
                .pattern(" B ")
                .pattern("BBB")
                .define('A', Items.NAUTILUS_SHELL)
                .define('B', Items.FIRE_CORAL_BLOCK)
                .unlockedBy(AnvilCraftDatagen.hasItem(Items.NAUTILUS_SHELL), AnvilCraftDatagen.has(lookup, Items.NAUTILUS_SHELL))
                .save(provider);
    }

    public static <T extends Block> void shrimpPasteBlock(DataGenContext<Block, T> ctx, RegistrumRecipeProvider provider) {
        HolderGetter<Item> lookup = provider.getItems();
        ShapedRecipeBuilder.shaped(lookup, RecipeCategory.BUILDING_BLOCKS, ctx.get())
                .pattern("AAA")
                .pattern("AAA")
                .pattern("AAA")
                .define('A', ModItems.SHRIMP_PASTE.get())
                .unlockedBy(AnvilCraftDatagen.hasItem(ModItems.SHRIMP_PASTE), AnvilCraftDatagen.has(lookup, ModItems.SHRIMP_PASTE))
                .save(provider);
        ShapelessRecipeBuilder.shapeless(lookup, RecipeCategory.FOOD, ModItems.SHRIMP_PASTE.get(), 9)
                .requires(ctx.get())
                .unlockedBy(AnvilCraftDatagen.hasItem(ctx.get()), AnvilCraftDatagen.has(lookup, ctx.get()))
                .save(provider, LobsterPlus.of("shrimp_paste_from_block").toString());
    }

    public static <T extends Block> void shrimpWheel(DataGenContext<Block, T> ctx, RegistrumRecipeProvider provider) {
        HolderGetter<Item> lookup = provider.getItems();
        ShapedRecipeBuilder.shaped(lookup, RecipeCategory.DECORATIONS, ctx.get())
                .pattern("ISI")
                .pattern("P P")
                .define('I', Items.STICK)
                .define('S', ModBlocks.SHRIMP_PASTE_BLOCK.get())
                .define('P', ItemTags.PLANKS)
                .unlockedBy(
                        AnvilCraftDatagen.hasItem(ModBlocks.SHRIMP_PASTE_BLOCK),
                        AnvilCraftDatagen.has(lookup, ModBlocks.SHRIMP_PASTE_BLOCK)
                )
                .save(provider);
    }

    public static <T extends Block> void shrimpPastePressurePlate(
        DataGenContext<Block, T> ctx,
        RegistrumRecipeProvider provider
    ) {
        HolderGetter<Item> lookup = provider.getItems();
        ShapedRecipeBuilder.shaped(lookup, RecipeCategory.REDSTONE, ctx.get())
                .pattern("AA")
                .define('A', ModItems.SHRIMP_PASTE.get())
                .unlockedBy(
                        AnvilCraftDatagen.hasItem(ModItems.SHRIMP_PASTE),
                        AnvilCraftDatagen.has(lookup, ModItems.SHRIMP_PASTE)
                )
                .save(provider);
    }
}
