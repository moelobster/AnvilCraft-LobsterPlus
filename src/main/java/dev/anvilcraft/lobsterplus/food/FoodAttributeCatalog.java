package dev.anvilcraft.lobsterplus.food;

import dev.anvilcraft.lobsterplus.init.ModComponents;
import dev.anvilcraft.lobsterplus.init.ModItems;
import dev.dubhe.anvilcraft.init.item.ModFoodItems;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.neoforged.neoforge.common.Tags;
import org.jspecify.annotations.NullMarked;

/**
 * 食物属性目录，维护全部 19 组默认食物属性映射以及物品覆盖属性的解析与叠加。
 */
@NullMarked
public final class FoodAttributeCatalog {
    private FoodAttributeCatalog() {
    }

    /**
     * 计算物品按默认规则匹配的 19 组食物属性，多条规则命中时按属性叠加合并。
     */
    public static FoodAttributes defaultAttributes(ItemStack stack) {
        if (stack.isEmpty()) {
            return FoodAttributes.EMPTY;
        }
        FoodAttributes.Builder builder = FoodAttributes.builder();

        // 1. 苹果、西瓜、甜浆果、发光浆果：水果 1，甜 1
        if (stack.is(Items.APPLE)
            || stack.is(Items.MELON_SLICE)
            || stack.is(Items.SWEET_BERRIES)
            || stack.is(Items.GLOW_BERRIES)) {
            builder.add(FoodAttribute.FRUIT, 1).add(FoodAttribute.SWEET, 1);
        }

        // 2. 金苹果：水果 1，甜 1，奢侈 1
        if (stack.is(Items.GOLDEN_APPLE)) {
            builder.add(FoodAttribute.FRUIT, 1)
                .add(FoodAttribute.SWEET, 1)
                .add(FoodAttribute.LUXURY, 1);
        }

        // 3. 附魔金苹果、诅咒金苹果：水果 1，甜 1，奢侈 2，神秘 1
        if (stack.is(Items.ENCHANTED_GOLDEN_APPLE) || stack.is(ModFoodItems.CURSED_GOLDEN_APPLE.get())) {
            builder.add(FoodAttribute.FRUIT, 1)
                .add(FoodAttribute.SWEET, 1)
                .add(FoodAttribute.LUXURY, 2)
                .add(FoodAttribute.MYSTERIOUS, 1);
        }

        // 4. 紫颂果：水果 1，甜 1，神秘 1
        if (stack.is(Items.CHORUS_FRUIT)) {
            builder.add(FoodAttribute.FRUIT, 1)
                .add(FoodAttribute.SWEET, 1)
                .add(FoodAttribute.MYSTERIOUS, 1);
        }

        // 5. 胡萝卜、马铃薯、烤马铃薯、干海带：蔬菜 1
        if (stack.is(Items.CARROT)
            || stack.is(Items.POTATO)
            || stack.is(Items.BAKED_POTATO)
            || stack.is(Items.DRIED_KELP)) {
            builder.add(FoodAttribute.VEGETABLE, 1);
        }

        // 6. 金胡萝卜、金蒲公英：蔬菜 1，奢侈 1
        if (stack.is(Items.GOLDEN_CARROT) || stack.is(Items.GOLDEN_DANDELION)) {
            builder.add(FoodAttribute.VEGETABLE, 1).add(FoodAttribute.LUXURY, 1);
        }

        // 7. 所有种类的生肉：生鲜 1，肉类 1
        if (stack.is(Tags.Items.FOODS_RAW_MEAT)) {
            builder.add(FoodAttribute.FRESH, 1).add(FoodAttribute.MEAT, 1);
        }

        // 8. 所有种类的熟肉：肉类 1
        if (stack.is(Tags.Items.FOODS_COOKED_MEAT)) {
            builder.add(FoodAttribute.MEAT, 1);
        }

        // 9. 所有种类的鱼、虾滑：海鲜 1
        if (stack.is(Tags.Items.FOODS_RAW_FISH)
            || stack.is(Tags.Items.FOODS_COOKED_FISH)
            || stack.is(ModItems.SHRIMP_PASTE.get())
            || stack.is(ModItems.COOKED_SHRIMP_PASTE.get())) {
            builder.add(FoodAttribute.SEAFOOD, 1);
        }

        // 10. 面包、南瓜派、奶油面包卷：主食 1
        if (stack.is(Items.BREAD)
            || stack.is(Items.PUMPKIN_PIE)
            || stack.is(ModFoodItems.CREAMY_BREAD_ROLL.get())) {
            builder.add(FoodAttribute.STAPLE, 1);
        }

        // 11. 曲奇、巧克力、黑巧克力、白巧克力：可可 1
        if (stack.is(Items.COOKIE)
            || stack.is(ModFoodItems.CHOCOLATE.get())
            || stack.is(ModFoodItems.BLACK_CHOCOLATE.get())
            || stack.is(ModFoodItems.WHITE_CHOCOLATE.get())) {
            builder.add(FoodAttribute.COCOA, 1);
        }

        // 12. 腐肉：腐败 2
        if (stack.is(Items.ROTTEN_FLESH)) {
            builder.add(FoodAttribute.ROTTEN, 2);
        }

        // 13. 蘑菇煲、所有种类的谜之炖菜：蘑菇 1
        if (stack.is(Items.MUSHROOM_STEW) || stack.is(Items.SUSPICIOUS_STEW)) {
            builder.add(FoodAttribute.MUSHROOM, 1);
        }

        // 14. 甜菜根、甜菜汤：甜 1，蔬菜 1
        if (stack.is(Items.BEETROOT) || stack.is(Items.BEETROOT_SOUP)) {
            builder.add(FoodAttribute.SWEET, 1).add(FoodAttribute.VEGETABLE, 1);
        }

        // 15. 兔肉煲：肉类 1，蔬菜 1
        if (stack.is(Items.RABBIT_STEW)) {
            builder.add(FoodAttribute.MEAT, 1).add(FoodAttribute.VEGETABLE, 1);
        }

        // 16. 奶桶：牛奶 1
        if (stack.is(Items.MILK_BUCKET)) {
            builder.add(FoodAttribute.MILK, 1);
        }

        // 17. 蜂蜜瓶：甜 2
        if (stack.is(Items.HONEY_BOTTLE)) {
            builder.add(FoodAttribute.SWEET, 2);
        }

        // 18. 不详之瓶、蜘蛛眼、河豚：诡异 1（河豚同时命中第 9 组，合并为海鲜 1 + 诡异 1）
        if (stack.is(Items.OMINOUS_BOTTLE)
            || stack.is(Items.SPIDER_EYE)
            || stack.is(Items.PUFFERFISH)) {
            builder.add(FoodAttribute.EERIE, 1);
        }

        // 19. 牛肉炖蘑菇：肉类 1，蘑菇 1
        if (stack.is(ModFoodItems.BEEF_MUSHROOM_STEW.get())) {
            builder.add(FoodAttribute.MEAT, 1).add(FoodAttribute.MUSHROOM, 1);
        }

        return builder.build();
    }

    /**
     * 解析物品当前生效的食物属性，优先读取覆写组件，未覆写时回退默认映射。
     */
    public static FoodAttributes resolveAttributes(ItemStack stack) {
        if (stack.isEmpty()) {
            return FoodAttributes.EMPTY;
        }
        FoodAttributes override = stack.get(ModComponents.FOOD_ATTRIBUTES.get());
        if (override != null) {
            return override;
        }
        return defaultAttributes(stack);
    }

    public static boolean hasAttributes(ItemStack stack) {
        return !resolveAttributes(stack).isEmpty();
    }

    public static boolean isConsumableFood(ItemStack stack) {
        return !stack.isEmpty()
            && !stack.is(ModItems.SEASONING.get())
            && (stack.has(DataComponents.CONSUMABLE) || stack.has(DataComponents.FOOD));
    }

    /**
     * 判定物品是否允许放入菜板，允许全部调味料、可食用物品以及带有食物属性的物品。
     */
    public static boolean canPlaceOnChoppingBoard(ItemStack stack) {
        if (stack.isEmpty()) {
            return false;
        }
        return stack.is(ModItems.SEASONING.get())
            || stack.has(DataComponents.CONSUMABLE)
            || stack.has(DataComponents.FOOD)
            || hasAttributes(stack);
    }

    /**
     * 为单个目标物品叠加调味料属性，返回数量为 1 的新物品拷贝。
     */
    public static ItemStack applySeasoning(ItemStack target, FoodAttributes seasoningAttributes) {
        FoodAttributes merged = resolveAttributes(target).mergeAdd(seasoningAttributes);
        ItemStack result = target.copyWithCount(1);
        if (!merged.isEmpty()) {
            result.set(ModComponents.FOOD_ATTRIBUTES.get(), merged);
        }
        return result;
    }

    /**
     * 创建包含指定属性的 1 个调味料物品。
     */
    public static ItemStack createSeasoning(FoodAttributes attributes) {
        ItemStack stack = new ItemStack(ModItems.SEASONING.get());
        if (!attributes.isEmpty()) {
            stack.set(ModComponents.FOOD_ATTRIBUTES.get(), attributes);
        }
        return stack;
    }
}
