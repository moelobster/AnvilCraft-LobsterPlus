package dev.anvilcraft.lobsterplus.data.recipe;

import dev.anvilcraft.lib.v2.recipe.data.advancement.predicate.item.NotPredicate;
import dev.anvilcraft.lib.v2.recipe.init.LibDataComponentPredicates;
import dev.anvilcraft.lib.v2.registrum.providers.generators.RegistrumRecipeProvider;
import dev.anvilcraft.lib.v2.util.predicate.ItemIngredientPredicate;
import dev.anvilcraft.lobsterplus.LobsterPlus;
import dev.anvilcraft.lobsterplus.init.ModBlocks;
import dev.dubhe.anvilcraft.AnvilCraft;
import dev.dubhe.anvilcraft.block.workstation.CorruptedBeaconBlock;
import dev.dubhe.anvilcraft.data.AnvilCraftDatagen;
import dev.dubhe.anvilcraft.init.item.ModComponents;
import dev.dubhe.anvilcraft.init.item.ModDataComponentPredicates;
import dev.dubhe.anvilcraft.init.recipe.ModRecipeTriggers;
import dev.dubhe.anvilcraft.item.property.predicate.ItemSavedEntityPredicate;
import dev.dubhe.anvilcraft.recipe.anvil.builder.ExtendInWorldRecipeBuilder;
import dev.dubhe.anvilcraft.recipe.anvil.outcome.ResentmentAmberOutcome;
import dev.dubhe.anvilcraft.recipe.anvil.wrap.TimeWarpRecipe;
import net.minecraft.advancements.predicates.DataComponentMatchers;
import net.minecraft.core.component.DataComponentExactPredicate;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.NullMarked;

import java.util.Map;

@NullMarked
public final class TimeWarpRecipeLoader {
    private static final Identifier SAVED_ENTITY_PATH = AnvilCraft.of("saved_entity");

    private TimeWarpRecipeLoader() {
    }

    public static void init(RegistrumRecipeProvider provider) {
        TimeWarpRecipe.builder()
            .requires(ItemIngredientPredicate.of(ModBlocks.GIANT_RESIN_BLOCK)
                .hasComponents(new DataComponentMatchers(
                    DataComponentExactPredicate.builder().build(),
                    Map.of(
                        LibDataComponentPredicates.NOT.get(),
                        NotPredicate.of(
                            ModDataComponentPredicates.SAVED_ENTITY.get(),
                            ItemSavedEntityPredicate.any()
                        )
                    )
                ))
                .build())
            .result(dev.dubhe.anvilcraft.init.block.ModBlocks.AMBER_BLOCK)
            .unlockedBy(
                AnvilCraftDatagen.hasItem(ModBlocks.GIANT_RESIN_BLOCK),
                AnvilCraftDatagen.has(provider.getItems(), ModBlocks.GIANT_RESIN_BLOCK)
            )
            .save(provider, LobsterPlus.of("time_warp/giant_resin_to_amber_block").toString());

        ExtendInWorldRecipeBuilder.extendCompatible(ModRecipeTriggers.ON_ANVIL_FALL_ON)
            .hasCauldron(0.0, -1.0, 0.0)
            .hasBlock(builder -> builder
                .of(dev.dubhe.anvilcraft.init.block.ModBlocks.CORRUPTED_BEACON.get())
                .with(CorruptedBeaconBlock.LIT, true)
                .offset(0.0, -2.0, 0.0))
            .hasItemIngredient(builder -> builder
                .of(ModBlocks.GIANT_RESIN_BLOCK)
                .offset(0.0, -0.375, 0.0)
                .range(0.75, 0.75, 0.75)
                .has(new DataComponentMatchers(
                    DataComponentExactPredicate.builder().build(),
                    Map.of(
                        ModDataComponentPredicates.SAVED_ENTITY.get(),
                        ItemSavedEntityPredicate.any(),
                        LibDataComponentPredicates.NOT.get(),
                        NotPredicate.of(
                            ModDataComponentPredicates.SAVED_ENTITY.get(),
                            ItemSavedEntityPredicate.monster()
                        )
                    )
                ))
                .saveComponent(ModComponents.SAVED_ENTITY, SAVED_ENTITY_PATH))
            .spawnItem(builder -> builder
                .item(dev.dubhe.anvilcraft.init.block.ModBlocks.MOB_AMBER_BLOCK)
                .offset(0.0, -0.75, 0.0)
                .applyComponent(ModComponents.SAVED_ENTITY, SAVED_ENTITY_PATH))
            .maxEfficiency(1)
            .unlockedBy(
                AnvilCraftDatagen.hasItem(ModBlocks.GIANT_RESIN_BLOCK),
                AnvilCraftDatagen.has(provider.getItems(), ModBlocks.GIANT_RESIN_BLOCK)
            )
            .group("time_warp")
            .icon(new ItemStackTemplate(dev.dubhe.anvilcraft.init.block.ModBlocks.MOB_AMBER_BLOCK.asItem()))
            .save(provider, LobsterPlus.of("time_warp/giant_resin_to_mob_amber_block"));

        ExtendInWorldRecipeBuilder.extendCompatible(ModRecipeTriggers.ON_ANVIL_FALL_ON)
            .hasCauldron(0.0, -1.0, 0.0)
            .hasBlock(builder -> builder
                .of(dev.dubhe.anvilcraft.init.block.ModBlocks.CORRUPTED_BEACON.get())
                .with(CorruptedBeaconBlock.LIT, true)
                .offset(0.0, -2.0, 0.0))
            .hasItemIngredient(builder -> builder
                .of(ModBlocks.GIANT_RESIN_BLOCK)
                .offset(0.0, -0.375, 0.0)
                .range(0.75, 0.75, 0.75)
                .has(new DataComponentMatchers(
                    DataComponentExactPredicate.builder().build(),
                    Map.of(
                        ModDataComponentPredicates.SAVED_ENTITY.get(),
                        ItemSavedEntityPredicate.monster()
                    )
                ))
                .saveComponent(ModComponents.SAVED_ENTITY, SAVED_ENTITY_PATH))
            .out(new ResentmentAmberOutcome(new Vec3(0.0, -0.75, 0.0), SAVED_ENTITY_PATH))
            .maxEfficiency(1)
            .unlockedBy(
                AnvilCraftDatagen.hasItem(ModBlocks.GIANT_RESIN_BLOCK),
                AnvilCraftDatagen.has(provider.getItems(), ModBlocks.GIANT_RESIN_BLOCK)
            )
            .group("time_warp")
            .icon(new ItemStackTemplate(dev.dubhe.anvilcraft.init.block.ModBlocks.RESENTFUL_AMBER_BLOCK.asItem()))
            .save(provider, LobsterPlus.of("time_warp/giant_resin_to_resentful_amber_block"));
    }
}
