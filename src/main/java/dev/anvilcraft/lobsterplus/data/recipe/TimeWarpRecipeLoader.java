package dev.anvilcraft.lobsterplus.data.recipe;

import dev.anvilcraft.lib.v2.recipe.data.advancement.predicate.item.NotPredicate;
import dev.anvilcraft.lib.v2.recipe.init.LibItemSubPredicates;
import dev.anvilcraft.lib.v2.registrum.providers.RegistrumRecipeProvider;
import dev.anvilcraft.lib.v2.util.predicate.ItemIngredientPredicate;
import dev.anvilcraft.lobsterplus.LobsterPlus;
import dev.anvilcraft.lobsterplus.init.ModBlocks;
import dev.dubhe.anvilcraft.AnvilCraft;
import dev.dubhe.anvilcraft.block.CorruptedBeaconBlock;
import dev.dubhe.anvilcraft.data.AnvilCraftDatagen;
import dev.dubhe.anvilcraft.init.item.ModComponents;
import dev.dubhe.anvilcraft.init.item.ModItemSubPredicates;
import dev.dubhe.anvilcraft.init.recipe.ModRecipeTriggers;
import dev.dubhe.anvilcraft.item.property.predicate.ItemSavedEntityPredicate;
import dev.dubhe.anvilcraft.recipe.anvil.builder.ExtendInWorldRecipeBuilder;
import dev.dubhe.anvilcraft.recipe.anvil.outcome.ResentmentAmberOutcome;
import dev.dubhe.anvilcraft.recipe.anvil.wrap.TimeWarpRecipe;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.NullMarked;

@NullMarked
public final class TimeWarpRecipeLoader {
    private static final ResourceLocation SAVED_ENTITY_PATH = AnvilCraft.of("saved_entity");

    private TimeWarpRecipeLoader() {
    }

    public static void init(RegistrumRecipeProvider provider) {
        TimeWarpRecipe.builder()
            .requires(ItemIngredientPredicate.Builder.item()
                .of(ModBlocks.GIANT_RESIN_BLOCK)
                .withSubPredicate(
                    LibItemSubPredicates.NOT.get(),
                    NotPredicate.of(
                        ModItemSubPredicates.SAVED_ENTITY.get(),
                        ItemSavedEntityPredicate.any()
                    )
                )
                .build())
            .result(dev.dubhe.anvilcraft.init.block.ModBlocks.AMBER_BLOCK)
            .unlockedBy(
                AnvilCraftDatagen.hasItem(ModBlocks.GIANT_RESIN_BLOCK),
                AnvilCraftDatagen.has(ModBlocks.GIANT_RESIN_BLOCK)
            )
            .save(provider, LobsterPlus.of("giant_resin_to_amber_block").toString());

        ExtendInWorldRecipeBuilder.extendCompatible(ModRecipeTriggers.ON_ANVIL_FALL_ON)
            .hasCauldron(0d, -1d, 0d)
            .hasBlock(builder -> builder
                .of(dev.dubhe.anvilcraft.init.block.ModBlocks.CORRUPTED_BEACON.get())
                .with(CorruptedBeaconBlock.LIT, true)
                .offset(0d, -2d, 0d))
            .hasItemIngredient(builder -> builder
                .of(ModBlocks.GIANT_RESIN_BLOCK)
                .offset(0d, -0.375, 0d)
                .range(0.75, 0.75, 0.75)
                .with(ModItemSubPredicates.SAVED_ENTITY.get(), ItemSavedEntityPredicate.any())
                .with(
                    LibItemSubPredicates.NOT.get(),
                    NotPredicate.of(
                        ModItemSubPredicates.SAVED_ENTITY.get(),
                        ItemSavedEntityPredicate.monster()
                    )
                )
                .saveComponent(ModComponents.SAVED_ENTITY, SAVED_ENTITY_PATH))
            .spawnItem(builder -> builder
                .item(dev.dubhe.anvilcraft.init.block.ModBlocks.MOB_AMBER_BLOCK)
                .offset(0d, -0.75, 0d)
                .applyComponent(ModComponents.SAVED_ENTITY, SAVED_ENTITY_PATH))
            .maxEfficiency(1)
            .unlockedBy(
                AnvilCraftDatagen.hasItem(ModBlocks.GIANT_RESIN_BLOCK),
                AnvilCraftDatagen.has(ModBlocks.GIANT_RESIN_BLOCK)
            )
            .group("time_warp")
            .icon(dev.dubhe.anvilcraft.init.block.ModBlocks.MOB_AMBER_BLOCK.asStack())
            .save(provider, LobsterPlus.of("giant_resin_to_mob_amber_block"));

        ExtendInWorldRecipeBuilder.extendCompatible(ModRecipeTriggers.ON_ANVIL_FALL_ON)
            .hasCauldron(0d, -1d, 0d)
            .hasBlock(builder -> builder
                .of(dev.dubhe.anvilcraft.init.block.ModBlocks.CORRUPTED_BEACON.get())
                .with(CorruptedBeaconBlock.LIT, true)
                .offset(0d, -2d, 0d))
            .hasItemIngredient(builder -> builder
                .of(ModBlocks.GIANT_RESIN_BLOCK)
                .offset(0d, -0.375, 0d)
                .range(0.75, 0.75, 0.75)
                .with(ModItemSubPredicates.SAVED_ENTITY.get(), ItemSavedEntityPredicate.monster())
                .saveComponent(ModComponents.SAVED_ENTITY, SAVED_ENTITY_PATH))
            .out(new ResentmentAmberOutcome(new Vec3(0d, -0.75, 0d), SAVED_ENTITY_PATH))
            .maxEfficiency(1)
            .unlockedBy(
                AnvilCraftDatagen.hasItem(ModBlocks.GIANT_RESIN_BLOCK),
                AnvilCraftDatagen.has(ModBlocks.GIANT_RESIN_BLOCK)
            )
            .group("time_warp")
            .icon(dev.dubhe.anvilcraft.init.block.ModBlocks.RESENTFUL_AMBER_BLOCK.asStack())
            .save(provider, LobsterPlus.of("giant_resin_to_resentful_amber_block"));
    }
}
