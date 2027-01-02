package dev.anvilcraft.lobsterplus.item;

import net.minecraft.world.item.Item;
import org.jspecify.annotations.NullMarked;

/**
 * 调味料物品，通过数据组件携带食物属性与强度，可存放于调料罐或用于菜板调味。
 */
@NullMarked
public class SeasoningItem extends Item {
    public SeasoningItem(Properties properties) {
        super(properties);
    }
}
