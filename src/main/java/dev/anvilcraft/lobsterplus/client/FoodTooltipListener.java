package dev.anvilcraft.lobsterplus.client;

import dev.anvilcraft.lobsterplus.LobsterPlus;
import dev.anvilcraft.lobsterplus.food.FoodAttribute;
import dev.anvilcraft.lobsterplus.food.FoodAttributeCatalog;
import dev.anvilcraft.lobsterplus.food.FoodAttributes;
import dev.anvilcraft.lobsterplus.init.ModBlocks;
import dev.anvilcraft.lobsterplus.init.ModComponents;
import dev.anvilcraft.lobsterplus.init.ModItems;
import dev.anvilcraft.lobsterplus.item.SeasoningJarBlockItem;
import dev.anvilcraft.lobsterplus.item.component.SeasoningJarContents;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;
import org.jspecify.annotations.NullMarked;

import java.util.List;
import java.util.Map;

/**
 * 食物属性、调味料、调料罐与菜板客户端提示信息渲染监听器。
 */
@NullMarked
@EventBusSubscriber(modid = LobsterPlus.MOD_ID, value = Dist.CLIENT)
public final class FoodTooltipListener {
    private static final int MAX_JAR_PREVIEW_LINES = 4;

    private FoodTooltipListener() {
    }

    @SubscribeEvent
    public static void onItemTooltip(ItemTooltipEvent event) {
        ItemStack stack = event.getItemStack();
        List<Component> tooltip = event.getToolTip();

        if (stack.is(ModBlocks.SEASONING_JAR.asItem())) {
            appendSeasoningJarTooltip(stack, tooltip);
            return;
        }
        if (stack.is(ModBlocks.CHOPPING_BOARD.asItem())) {
            appendChoppingBoardTooltip(stack, tooltip);
            return;
        }

        FoodAttributes attributes = FoodAttributeCatalog.resolveAttributes(stack);
        if (!attributes.isEmpty()) {
            appendFoodAttributesTooltip(stack, attributes, tooltip);
        }
    }

    private static void appendFoodAttributesTooltip(
        ItemStack stack,
        FoodAttributes attributes,
        List<Component> tooltip
    ) {
        boolean isSeasoning = stack.is(ModItems.SEASONING.get());
        String headerKey = isSeasoning
            ? "tooltip.anvilcraft_lobsterplus.seasoning_attributes"
            : "tooltip.anvilcraft_lobsterplus.food_attributes";
        MutableComponent header = Component.translatable(headerKey).withStyle(ChatFormatting.GRAY);
        if (!isSeasoning && stack.has(ModComponents.FOOD_ATTRIBUTES.get())) {
            header.append(Component.literal(" "))
                .append(Component.translatable("tooltip.anvilcraft_lobsterplus.seasoned").withStyle(ChatFormatting.GOLD));
        }
        tooltip.add(header);
        for (Map.Entry<FoodAttribute, Integer> entry : attributes.values().entrySet()) {
            tooltip.add(
                Component.literal("  ")
                    .append(entry.getKey().displayName())
                    .append(Component.literal(" " + entry.getValue()).withStyle(ChatFormatting.GRAY))
            );
        }
    }

    private static void appendSeasoningJarTooltip(ItemStack stack, List<Component> tooltip) {
        SeasoningJarContents contents = SeasoningJarBlockItem.getContents(stack);
        tooltip.add(
            Component.translatable(
                "tooltip.anvilcraft_lobsterplus.seasoning_jar.capacity",
                contents.totalCount(),
                SeasoningJarContents.MAX_CAPACITY
            ).withStyle(ChatFormatting.GRAY)
        );
        List<ItemStackTemplate> entries = contents.entries();
        int shown = Math.min(entries.size(), MAX_JAR_PREVIEW_LINES);
        for (int i = 0; i < shown; i++) {
            ItemStackTemplate entry = entries.get(i);
            ItemStack previewStack = entry.withCount(1).create();
            FoodAttributes attributes = FoodAttributeCatalog.resolveAttributes(previewStack);
            MutableComponent line = Component.literal("  ")
                .append(formatInlineAttributes(attributes))
                .append(Component.literal(" x" + entry.count()).withStyle(ChatFormatting.DARK_GRAY));
            tooltip.add(line);
        }
        if (entries.size() > shown) {
            tooltip.add(
                Component.translatable(
                    "tooltip.anvilcraft_lobsterplus.seasoning_jar.more",
                    entries.size() - shown
                ).withStyle(ChatFormatting.DARK_GRAY)
            );
        }
    }

    private static void appendChoppingBoardTooltip(ItemStack stack, List<Component> tooltip) {
        ItemStackTemplate woodTemplate = stack.get(ModComponents.CUTTING_BOARD_WOOD.get());
        if (woodTemplate != null) {
            ItemStack woodStack = woodTemplate.create();
            if (!woodStack.isEmpty()) {
                tooltip.add(
                    Component.translatable(
                        "tooltip.anvilcraft_lobsterplus.chopping_board.wood",
                        woodStack.getHoverName()
                    ).withStyle(ChatFormatting.GRAY)
                );
            }
        }
    }

    private static MutableComponent formatInlineAttributes(FoodAttributes attributes) {
        if (attributes.isEmpty()) {
            return Component.translatable("item.anvilcraft_lobsterplus.seasoning").withStyle(ChatFormatting.GRAY);
        }
        MutableComponent result = Component.empty();
        boolean first = true;
        for (Map.Entry<FoodAttribute, Integer> entry : attributes.values().entrySet()) {
            if (!first) {
                result.append(Component.literal(", ").withStyle(ChatFormatting.DARK_GRAY));
            }
            result.append(entry.getKey().displayName())
                .append(Component.literal(" " + entry.getValue()).withStyle(ChatFormatting.GRAY));
            first = false;
        }
        return result;
    }
}
