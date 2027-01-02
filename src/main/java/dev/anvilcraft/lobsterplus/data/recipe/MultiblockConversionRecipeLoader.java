package dev.anvilcraft.lobsterplus.data.recipe;

import dev.anvilcraft.lib.v2.registrum.providers.RegistrumRecipeProvider;
import dev.anvilcraft.lib.v2.util.predicate.BlockStatePredicate;
import dev.anvilcraft.lobsterplus.LobsterPlus;
import dev.anvilcraft.lobsterplus.block.GiantResinBlock;
import dev.anvilcraft.lobsterplus.init.ModBlocks;
import dev.dubhe.anvilcraft.block.state.Cube3x3PartHalf;
import dev.dubhe.anvilcraft.recipe.multiblock.MultiblockConversionRecipe;
import org.jspecify.annotations.NullMarked;

import java.util.Map;

@NullMarked
public final class MultiblockConversionRecipeLoader {
    private static final Map<Character, Cube3x3PartHalf> OUTPUT_PARTS = Map.ofEntries(
        Map.entry('0', Cube3x3PartHalf.BOTTOM_WN),
        Map.entry('A', Cube3x3PartHalf.BOTTOM_N),
        Map.entry('B', Cube3x3PartHalf.BOTTOM_EN),
        Map.entry('C', Cube3x3PartHalf.BOTTOM_W),
        Map.entry('D', Cube3x3PartHalf.BOTTOM_CENTER),
        Map.entry('E', Cube3x3PartHalf.BOTTOM_E),
        Map.entry('F', Cube3x3PartHalf.BOTTOM_WS),
        Map.entry('G', Cube3x3PartHalf.BOTTOM_S),
        Map.entry('H', Cube3x3PartHalf.BOTTOM_ES),
        Map.entry('I', Cube3x3PartHalf.MID_WN),
        Map.entry('J', Cube3x3PartHalf.MID_N),
        Map.entry('K', Cube3x3PartHalf.MID_EN),
        Map.entry('L', Cube3x3PartHalf.MID_W),
        Map.entry('M', Cube3x3PartHalf.MID_CENTER),
        Map.entry('N', Cube3x3PartHalf.MID_E),
        Map.entry('O', Cube3x3PartHalf.MID_WS),
        Map.entry('P', Cube3x3PartHalf.MID_S),
        Map.entry('Q', Cube3x3PartHalf.MID_ES),
        Map.entry('R', Cube3x3PartHalf.TOP_WN),
        Map.entry('S', Cube3x3PartHalf.TOP_N),
        Map.entry('T', Cube3x3PartHalf.TOP_EN),
        Map.entry('U', Cube3x3PartHalf.TOP_W),
        Map.entry('V', Cube3x3PartHalf.TOP_CENTER),
        Map.entry('W', Cube3x3PartHalf.TOP_E),
        Map.entry('X', Cube3x3PartHalf.TOP_WS),
        Map.entry('Y', Cube3x3PartHalf.TOP_S),
        Map.entry('Z', Cube3x3PartHalf.TOP_ES)
    );

    private MultiblockConversionRecipeLoader() {
    }

    public static void init(RegistrumRecipeProvider provider) {
        MultiblockConversionRecipe.Builder builder = MultiblockConversionRecipe.builder()
            .inputLayer("AAA", "AAA", "AAA")
            .inputLayer("AAA", "ABA", "AAA")
            .inputLayer("AAA", "AAA", "AAA")
            .inputSymbol('A', dev.dubhe.anvilcraft.init.block.ModBlocks.RESIN_BLOCK.get())
            .inputSymbol('B', ModBlocks.SHRIMP_PASTE_BLOCK.get())
            .outputLayer("0AB", "CDE", "FGH")
            .outputLayer("IJK", "LMN", "OPQ")
            .outputLayer("RST", "UVW", "XYZ");

        for (Map.Entry<Character, Cube3x3PartHalf> entry : OUTPUT_PARTS.entrySet()) {
            builder.outputSymbol(
                entry.getKey(),
                BlockStatePredicate.builder()
                    .of(ModBlocks.GIANT_RESIN_BLOCK.get())
                    .with(GiantResinBlock.HALF, entry.getValue())
            );
        }

        builder.save(provider, LobsterPlus.of("multiblock_conversion/giant_resin_block"));
    }
}
