package dev.anvilcraft.lobsterplus.init;

import dev.anvilcraft.lib.v2.registrum.util.entry.ItemEntry;
import dev.anvilcraft.lobsterplus.item.GiantResinStaffItem;
import dev.anvilcraft.lobsterplus.item.SeasoningItem;
import dev.anvilcraft.lobsterplus.item.ShrimpPasteItem;
import dev.dubhe.anvilcraft.util.DataGenUtil;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.Item;
import org.jspecify.annotations.NullMarked;

import static dev.anvilcraft.lobsterplus.LobsterPlus.REGISTRATE;

@NullMarked
public class ModItems {
    static {
        REGISTRATE.defaultCreativeTab(ModItemGroups.Mod_ITEMS.getKey());
    }

    private static final FoodProperties SHRIMP_PASTE_FOOD = new FoodProperties.Builder()
        .nutrition(2)
        .saturationModifier(0.25f)
        .effect(() -> new MobEffectInstance(MobEffects.POISON, 100, 0), 1.0f)
        .build();

    private static final FoodProperties COOKED_SHRIMP_PASTE_FOOD = new FoodProperties.Builder()
        .nutrition(7)
        .saturationModifier(5f / 14f)
        .build();

    public static final ItemEntry<ShrimpPasteItem> SHRIMP_PASTE = REGISTRATE
        .item("shrimp_paste", ShrimpPasteItem::new)
        .properties(p -> p.food(SHRIMP_PASTE_FOOD))
        .model(DataGenUtil::noExtraModelOrState)
        .register();

    public static final ItemEntry<Item> COOKED_SHRIMP_PASTE = REGISTRATE
        .item("cooked_shrimp_paste", Item::new)
        .properties(p -> p.food(COOKED_SHRIMP_PASTE_FOOD))
        .model(DataGenUtil::noExtraModelOrState)
        .register();

    public static final ItemEntry<GiantResinStaffItem> GIANT_RESIN_STAFF = REGISTRATE
        .item("giant_resin_staff", GiantResinStaffItem::new)
        .properties(p -> p.stacksTo(1).durability(256))
        .model(DataGenUtil::noExtraModelOrState)
        .register();

    public static final ItemEntry<SeasoningItem> SEASONING = REGISTRATE
        .item("seasoning", SeasoningItem::new)
        .properties(p -> p.stacksTo(64))
        .model(DataGenUtil::noExtraModelOrState)
        .register();

    public static void register() {
    }
}
