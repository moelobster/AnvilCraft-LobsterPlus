package dev.anvilcraft.lobsterplus.data.lang;

import dev.anvilcraft.lib.v2.config.ConfigData;
import dev.anvilcraft.lib.v2.registrum.providers.RegistrumLangProvider;
import dev.anvilcraft.lobsterplus.config.ModServerConfig;

public class LangHandler {
    /**
     * 初始化英文语言条目与配置翻译。
     *
     * @param provider 语言生成器
     */
    public static void init(RegistrumLangProvider provider) {
        ConfigData.readConfigClass(provider, ModServerConfig.class);
        provider.add("effect.anvilcraft_lobsterplus.affinity", "Affinity");

        provider.add("food_attribute.anvilcraft_lobsterplus.fruit", "Fruit");
        provider.add("food_attribute.anvilcraft_lobsterplus.sweet", "Sweet");
        provider.add("food_attribute.anvilcraft_lobsterplus.luxury", "Luxury");
        provider.add("food_attribute.anvilcraft_lobsterplus.mysterious", "Mysterious");
        provider.add("food_attribute.anvilcraft_lobsterplus.vegetable", "Vegetable");
        provider.add("food_attribute.anvilcraft_lobsterplus.fresh", "Fresh");
        provider.add("food_attribute.anvilcraft_lobsterplus.meat", "Meat");
        provider.add("food_attribute.anvilcraft_lobsterplus.seafood", "Seafood");
        provider.add("food_attribute.anvilcraft_lobsterplus.staple", "Staple");
        provider.add("food_attribute.anvilcraft_lobsterplus.cocoa", "Cocoa");
        provider.add("food_attribute.anvilcraft_lobsterplus.rotten", "Rotten");
        provider.add("food_attribute.anvilcraft_lobsterplus.mushroom", "Mushroom");
        provider.add("food_attribute.anvilcraft_lobsterplus.milk", "Milk");
        provider.add("food_attribute.anvilcraft_lobsterplus.eerie", "Eerie");

        provider.add("tooltip.anvilcraft_lobsterplus.food_attributes", "Food Attributes:");
        provider.add("tooltip.anvilcraft_lobsterplus.seasoning_attributes", "Seasoning Attributes:");
        provider.add("tooltip.anvilcraft_lobsterplus.seasoned", "(Seasoned)");
        provider.add("tooltip.anvilcraft_lobsterplus.seasoning_jar.capacity", "Seasoning: %s/%s");
        provider.add("tooltip.anvilcraft_lobsterplus.seasoning_jar.more", "  ...and %s more");
        provider.add("tooltip.anvilcraft_lobsterplus.chopping_board.wood", "Board Wood: %s");
        provider.add("tooltip.anvilcraft_lobsterplus.shrimp_paste", "Sticky-Slippery Duality");

        provider.add(
            "message.anvilcraft_lobsterplus.preference.awakened_like",
            "You developed a liking for %s (%s)"
        );
        provider.add(
            "message.anvilcraft_lobsterplus.preference.awakened_dislike",
            "You developed a dislike for %s (%s)"
        );
        provider.add(
            "message.anvilcraft_lobsterplus.preference.forgotten",
            "The falling anvil made you forget your preference for %s"
        );
        provider.add(
            "advancements.anvilcraft_lobsterplus.counterfeit_shrimp_paste.title",
            "Counterfeit Product"
        );
        provider.add(
            "advancements.anvilcraft_lobsterplus.counterfeit_shrimp_paste.description",
            "Tastes pretty good actually"
        );
    }
}
