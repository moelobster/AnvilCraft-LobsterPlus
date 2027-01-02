package dev.anvilcraft.lobsterplus.data.advancement;

import dev.anvilcraft.lib.v2.registrum.providers.RegistrumAdvancementProvider;
import dev.anvilcraft.lobsterplus.LobsterPlus;
import dev.anvilcraft.lobsterplus.init.ModItems;
import dev.dubhe.anvilcraft.AnvilCraft;
import net.minecraft.advancements.Advancement;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.advancements.AdvancementType;
import net.minecraft.advancements.criterion.RecipeCraftedTrigger;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.crafting.Recipe;
import org.jspecify.annotations.NullMarked;

@NullMarked
public final class ModAdvancementsHandler {
    private ModAdvancementsHandler() {
    }

    public static void init(RegistrumAdvancementProvider provider) {
        ResourceKey<Recipe<?>> counterfeitRecipeKey = ResourceKey.create(
            Registries.RECIPE,
            LobsterPlus.of("shrimp_paste_counterfeit")
        );
        AdvancementHolder parentStub = Advancement.Builder.recipeAdvancement()
            .build(AnvilCraft.of("anvilcraft/root"));
        AdvancementHolder counterfeit = Advancement.Builder.advancement()
            .parent(parentStub)
            .display(
                ModItems.SHRIMP_PASTE.get(),
                Component.translatable("advancements.anvilcraft_lobsterplus.counterfeit_shrimp_paste.title"),
                Component.translatable("advancements.anvilcraft_lobsterplus.counterfeit_shrimp_paste.description"),
                null,
                AdvancementType.TASK,
                true,
                true,
                false
            )
            .addCriterion(
                "craft_counterfeit_shrimp_paste",
                RecipeCraftedTrigger.TriggerInstance.craftedItem(counterfeitRecipeKey)
            )
            .build(LobsterPlus.of("counterfeit_shrimp_paste"));
        provider.accept(counterfeit);
    }
}
