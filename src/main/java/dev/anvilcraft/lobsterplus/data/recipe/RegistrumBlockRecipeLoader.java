package dev.anvilcraft.lobsterplus.data.recipe;

import dev.anvilcraft.lib.v2.registrum.providers.DataGenContext;
import dev.anvilcraft.lib.v2.registrum.providers.RegistrumRecipeProvider;
import dev.anvilcraft.lobsterplus.LobsterPlus;
import dev.anvilcraft.lobsterplus.init.ModBlocks;
import dev.anvilcraft.lobsterplus.init.ModItems;
import dev.dubhe.anvilcraft.data.AnvilCraftDatagen;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.data.recipes.ShapedRecipeBuilder;
import net.minecraft.data.recipes.ShapelessRecipeBuilder;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;

public class RegistrumBlockRecipeLoader {
    public static <T extends Block> void LobsterAnvil(DataGenContext<Block, T> ctx, RegistrumRecipeProvider provider) {
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ctx.get())
                .pattern("AAA")
                .pattern(" B ")
                .pattern("BBB")
                .define('A', Items.NAUTILUS_SHELL)
                .define('B', Items.FIRE_CORAL_BLOCK)
                .unlockedBy(AnvilCraftDatagen.hasItem(Items.NAUTILUS_SHELL), AnvilCraftDatagen.has(Items.NAUTILUS_SHELL))
                .save(provider);
    }

    public static <T extends Block> void shrimpPasteBlock(DataGenContext<Block, T> ctx, RegistrumRecipeProvider provider) {
        ShapedRecipeBuilder.shaped(RecipeCategory.BUILDING_BLOCKS, ctx.get())
                .pattern("AAA")
                .pattern("AAA")
                .pattern("AAA")
                .define('A', ModItems.SHRIMP_PASTE.get())
                .unlockedBy(AnvilCraftDatagen.hasItem(ModItems.SHRIMP_PASTE), AnvilCraftDatagen.has(ModItems.SHRIMP_PASTE))
                .save(provider);
        ShapelessRecipeBuilder.shapeless(RecipeCategory.FOOD, ModItems.SHRIMP_PASTE.get(), 9)
                .requires(ctx.get())
                .unlockedBy(AnvilCraftDatagen.hasItem(ctx.get()), AnvilCraftDatagen.has(ctx.get()))
                .save(provider, LobsterPlus.of("shrimp_paste_from_block"));
    }

    public static <T extends Block> void shrimpWheel(DataGenContext<Block, T> ctx, RegistrumRecipeProvider provider) {
        ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, ctx.get())
                .pattern("ISI")
                .pattern("P P")
                .define('I', Items.STICK)
                .define('S', ModBlocks.SHRIMP_PASTE_BLOCK.get())
                .define('P', ItemTags.PLANKS)
                .unlockedBy(
                        AnvilCraftDatagen.hasItem(ModBlocks.SHRIMP_PASTE_BLOCK),
                        AnvilCraftDatagen.has(ModBlocks.SHRIMP_PASTE_BLOCK)
                )
                .save(provider);
    }

    public static <T extends Block> void shrimpPastePressurePlate(
        DataGenContext<Block, T> ctx,
        RegistrumRecipeProvider provider
    ) {
        ShapedRecipeBuilder.shaped(RecipeCategory.REDSTONE, ctx.get())
                .pattern("AA")
                .define('A', ModItems.SHRIMP_PASTE.get())
                .unlockedBy(
                        AnvilCraftDatagen.hasItem(ModItems.SHRIMP_PASTE),
                        AnvilCraftDatagen.has(ModItems.SHRIMP_PASTE)
                )
                .save(provider);
    }
}
