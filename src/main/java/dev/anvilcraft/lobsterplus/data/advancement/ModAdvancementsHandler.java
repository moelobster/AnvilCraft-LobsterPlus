package dev.anvilcraft.lobsterplus.data.advancement;

import dev.anvilcraft.lib.v2.registrum.providers.RegistrumAdvancementProvider;
import dev.anvilcraft.lobsterplus.LobsterPlus;
import dev.anvilcraft.lobsterplus.init.ModItems;
import dev.dubhe.anvilcraft.AnvilCraft;
import net.minecraft.advancements.Advancement;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.advancements.AdvancementType;
import net.minecraft.advancements.triggers.RecipeCraftedTrigger;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.HolderOwner;
import net.minecraft.core.HolderSet;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.crafting.Recipe;
import org.jspecify.annotations.NullMarked;

import java.util.Objects;
import java.util.Optional;

@NullMarked
public final class ModAdvancementsHandler {
    private ModAdvancementsHandler() {
    }

    public static void init(RegistrumAdvancementProvider provider) {
        HolderLookup.Provider registries = Objects.requireNonNull(provider.getProvider());
        ResourceKey<Recipe<?>> counterfeitRecipeKey = ResourceKey.create(
            Registries.RECIPE,
            LobsterPlus.of("shrimp_paste_counterfeit")
        );
        Holder<Recipe<?>> recipeHolder = resolveOrStandAlone(registries, counterfeitRecipeKey);
        Identifier parentId = AnvilCraft.of("anvilcraft/root");
        AdvancementHolder parentStub = Advancement.Builder.recipeAdvancement().build(parentId);
        AdvancementHolder counterfeit = Advancement.Builder.advancement()
            .parent(parentStub)
            .display(
                ModItems.SHRIMP_PASTE.get(),
                Component.translatable("advancements.anvilcraft_lobsterplus.counterfeit_shrimp_paste.title"),
                Component.translatable("advancements.anvilcraft_lobsterplus.counterfeit_shrimp_paste.description"),
                AdvancementType.TASK,
                true,
                true,
                false
            )
            .addCriterion(
                "craft_counterfeit_shrimp_paste",
                RecipeCraftedTrigger.TriggerInstance.craftedItem(HolderSet.direct(recipeHolder))
            )
            .build(LobsterPlus.of("counterfeit_shrimp_paste"));
        provider.accept(counterfeit);
    }

    private static <T> Holder<T> resolveOrStandAlone(HolderLookup.Provider registries, ResourceKey<T> key) {
        HolderLookup.RegistryLookup<T> lookup = registries.lookupOrThrow(key.registryKey());
        Optional<Holder.Reference<T>> existing = lookup.get(key);
        if (existing.isPresent()) {
            return existing.get();
        }
        HolderOwner<T> owner = lookup;
        while (owner instanceof HolderLookup.RegistryLookup.Delegate<T> delegate) {
            owner = delegate.parent();
        }
        return Holder.Reference.createStandAlone(owner, key);
    }
}
