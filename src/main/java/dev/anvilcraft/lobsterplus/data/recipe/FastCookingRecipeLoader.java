package dev.anvilcraft.lobsterplus.data.recipe;

import dev.anvilcraft.lib.v2.registrum.providers.generators.RegistrumRecipeProvider;
import dev.anvilcraft.lobsterplus.LobsterPlus;
import dev.anvilcraft.lobsterplus.init.ModItems;
import dev.dubhe.anvilcraft.recipe.anvil.wrap.FastCookingRecipe;
import net.minecraft.world.level.block.Blocks;
import org.jspecify.annotations.NullMarked;

@NullMarked
public final class FastCookingRecipeLoader {
    private FastCookingRecipeLoader() {
    }

    public static void init(RegistrumRecipeProvider provider) {
        FastCookingRecipe.builder()
            .cauldron(Blocks.WATER_CAULDRON)
            .consume(1000)
            .requires(ModItems.SHRIMP_PASTE)
            .result(ModItems.COOKED_SHRIMP_PASTE)
            .save(provider, LobsterPlus.of("fast_cooking/cooked_shrimp_paste"));
    }
}
