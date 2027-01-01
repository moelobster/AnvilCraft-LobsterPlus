package dev.anvilcraft.lobsterplus.data.recipe;

import dev.anvilcraft.lib.v2.registrum.providers.generators.RegistrumRecipeProvider;
import dev.anvilcraft.lobsterplus.LobsterPlus;
import dev.anvilcraft.lobsterplus.init.ModBlocks;
import dev.dubhe.anvilcraft.recipe.anvil.wrap.BlockSmearRecipe;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.WeatheringCopper;
import org.jspecify.annotations.NullMarked;

import java.util.Map;

@NullMarked
public final class BlockSmearRecipeLoader {
    private BlockSmearRecipeLoader() {
    }

    public static void init(RegistrumRecipeProvider provider) {
        for (Map.Entry<Block, Block> entry : WeatheringCopper.NEXT_BY_BLOCK.get().entrySet()) {
            Block lessOxidized = entry.getKey();
            Block oxidized = entry.getValue();
            String path = BuiltInRegistries.BLOCK.getKey(oxidized).getPath();
            BlockSmearRecipe.builder()
                .input(ModBlocks.SHRIMP_WHEEL.get())
                .input(lessOxidized)
                .result(oxidized)
                .save(provider, LobsterPlus.of("block_smear/" + path + "_oxidize"));
        }
    }
}
