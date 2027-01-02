package dev.anvilcraft.lobsterplus.init;

import dev.anvilcraft.lib.v2.registrum.util.entry.ItemEntry;
import dev.anvilcraft.lobsterplus.item.GiantResinStaffItem;
import dev.anvilcraft.lobsterplus.item.SeasoningItem;
import dev.anvilcraft.lobsterplus.item.ShrimpPasteItem;
import dev.anvilcraft.lobsterplus.item.ShrimpPasteStaffItem;
import dev.dubhe.anvilcraft.util.registrater.DataGenUtil;
import net.minecraft.core.dispenser.DispenseBehaviorIds;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.component.Consumable;
import net.minecraft.world.item.component.Consumables;
import net.minecraft.world.item.consume_effects.ApplyStatusEffectsConsumeEffect;
import net.minecraft.world.level.storage.loot.providers.number.ints.ContextIntProviders;
import org.jspecify.annotations.NullMarked;

import static dev.anvilcraft.lobsterplus.LobsterPlus.REGISTRATE;

@NullMarked
public class ModItems {
    static {
        REGISTRATE.defaultCreativeTab(ModItemGroups.Mod_ITEMS.key());
    }

    private static final FoodProperties SHRIMP_PASTE_FOOD = new FoodProperties.Builder()
        .nutrition(2)
        .saturationModifier(0.25F)
        .build();

    private static final Consumable SHRIMP_PASTE_CONSUMABLE = Consumables.defaultFood()
        .onConsume(new ApplyStatusEffectsConsumeEffect(new MobEffectInstance(MobEffects.POISON, 100, 0)))
        .build();

    private static final FoodProperties COOKED_SHRIMP_PASTE_FOOD = new FoodProperties.Builder()
        .nutrition(7)
        .saturationModifier(5.0F / 14.0F)
        .build();

    public static final ItemEntry<ShrimpPasteItem> SHRIMP_PASTE = REGISTRATE
        .item("shrimp_paste", ShrimpPasteItem::new)
        .properties(p -> p
            .food(SHRIMP_PASTE_FOOD, SHRIMP_PASTE_CONSUMABLE)
            .compostable(ContextIntProviders.COMPOSTABLE_LOW)
            .dispensed(DispenseBehaviorIds.DEFAULT_PROJECTILE))
        .model(DataGenUtil::onlyInfo)
        .register();

    public static final ItemEntry<Item> COOKED_SHRIMP_PASTE = REGISTRATE
        .item("cooked_shrimp_paste", Item::new)
        .properties(p -> p
            .food(COOKED_SHRIMP_PASTE_FOOD)
            .compostable(ContextIntProviders.COMPOSTABLE_LOW))
        .model(DataGenUtil::onlyInfo)
        .register();

    public static final ItemEntry<GiantResinStaffItem> GIANT_RESIN_STAFF = REGISTRATE
        .item("giant_resin_staff", GiantResinStaffItem::new)
        .properties(p -> p.stacksTo(1).durability(256).enchantable(14))
        .model(DataGenUtil::onlyInfo)
        .register();

    public static final ItemEntry<SeasoningItem> SEASONING = REGISTRATE
        .item("seasoning", SeasoningItem::new)
        .properties(p -> p.stacksTo(64))
        .model(DataGenUtil::onlyInfo)
        .register();

    public static final ItemEntry<Item> BIOLOGICAL_WETWARE = REGISTRATE
        .item("biological_wetware", Item::new)
        .properties(p -> p.compostable(ContextIntProviders.COMPOSTABLE_MEDIUM))
        .lang("Biological Wetware")
        .model(DataGenUtil::onlyInfo)
        .register();

    public static final ItemEntry<ShrimpPasteStaffItem> SHRIMP_PASTE_STAFF = REGISTRATE
        .item("shrimp_paste_staff", ShrimpPasteStaffItem::new)
        .properties(p -> p.stacksTo(1).durability(ShrimpPasteStaffItem.MAX_DURABILITY))
        .lang("Shrimp Paste Staff")
        .model(DataGenUtil::onlyInfo)
        .register();

    public static void register() {
    }
}
