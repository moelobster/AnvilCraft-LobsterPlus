package dev.anvilcraft.lobsterplus.recipe;

import com.mojang.serialization.MapCodec;
import dev.anvilcraft.lobsterplus.init.ModBlocks;
import dev.anvilcraft.lobsterplus.init.recipe.ModRecipeSerializers;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.CustomRecipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.PotDecorations;
import org.jspecify.annotations.NullMarked;

import java.util.Optional;

/**
 * 调料罐工作台有序合成配方（ABA / B B / ABA），将四面纹样陶片写入产物的陶罐装饰组件。
 */
@NullMarked
public class SeasoningJarRecipe extends CustomRecipe {
    public static final SeasoningJarRecipe INSTANCE = new SeasoningJarRecipe(CraftingBookCategory.MISC);

    public static final RecipeSerializer<SeasoningJarRecipe> SERIALIZER = new RecipeSerializer<>() {
        private static final MapCodec<SeasoningJarRecipe> CODEC = MapCodec.unit(INSTANCE);
        private static final StreamCodec<RegistryFriendlyByteBuf, SeasoningJarRecipe> STREAM_CODEC = StreamCodec.unit(INSTANCE);

        @Override
        public MapCodec<SeasoningJarRecipe> codec() {
            return CODEC;
        }

        @Override
        public StreamCodec<RegistryFriendlyByteBuf, SeasoningJarRecipe> streamCodec() {
            return STREAM_CODEC;
        }
    };

    public SeasoningJarRecipe(CraftingBookCategory category) {
        super(category);
    }

    @Override
    public boolean matches(CraftingInput input, Level level) {
        if (input.width() != 3 || input.height() != 3) {
            return false;
        }
        return isBrick(input.getItem(0, 0))
            && isBrick(input.getItem(2, 0))
            && isBrick(input.getItem(0, 2))
            && isBrick(input.getItem(2, 2))
            && input.getItem(1, 1).isEmpty()
            && isSherd(input.getItem(1, 0))
            && isSherd(input.getItem(0, 1))
            && isSherd(input.getItem(2, 1))
            && isSherd(input.getItem(1, 2));
    }

    @Override
    public ItemStack assemble(CraftingInput input, HolderLookup.Provider registries) {
        PotDecorations decorations = new PotDecorations(
            toItem(input.getItem(1, 0)),
            toItem(input.getItem(0, 1)),
            toItem(input.getItem(2, 1)),
            toItem(input.getItem(1, 2))
        );
        ItemStack result = ModBlocks.SEASONING_JAR.asStack();
        result.set(DataComponents.POT_DECORATIONS, decorations);
        return result;
    }

    @Override
    public boolean canCraftInDimensions(int width, int height) {
        return width >= 3 && height >= 3;
    }

    @Override
    public RecipeSerializer<SeasoningJarRecipe> getSerializer() {
        return ModRecipeSerializers.SEASONING_JAR.get();
    }

    private static boolean isBrick(ItemStack stack) {
        return stack.is(Items.BRICK);
    }

    private static boolean isSherd(ItemStack stack) {
        return stack.is(ItemTags.DECORATED_POT_SHERDS);
    }

    private static Optional<Item> toItem(ItemStack stack) {
        if (stack.isEmpty()) {
            return Optional.empty();
        }
        return Optional.of(stack.getItem());
    }
}
