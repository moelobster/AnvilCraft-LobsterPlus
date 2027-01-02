package dev.anvilcraft.lobsterplus.init;

import dev.anvilcraft.lobsterplus.LobsterPlus;
import dev.anvilcraft.lobsterplus.food.FoodAttributes;
import dev.anvilcraft.lobsterplus.item.component.GeneBindingData;
import dev.anvilcraft.lobsterplus.item.component.SeasoningJarContents;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.ItemStackTemplate;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import org.jspecify.annotations.NullMarked;

/**
 * 模组自定义物品数据组件注册表。
 */
@NullMarked
public final class ModComponents {
    private static final DeferredRegister.DataComponents DATA_COMPONENTS =
        DeferredRegister.createDataComponents(Registries.DATA_COMPONENT_TYPE, LobsterPlus.MOD_ID);

    public static final DeferredHolder<DataComponentType<?>, DataComponentType<FoodAttributes>> FOOD_ATTRIBUTES =
        DATA_COMPONENTS.registerComponentType(
            "food_attributes",
            builder -> builder
                .persistent(FoodAttributes.CODEC)
                .networkSynchronized(FoodAttributes.STREAM_CODEC)
        );

    public static final DeferredHolder<DataComponentType<?>, DataComponentType<SeasoningJarContents>> SEASONING_JAR_CONTENTS =
        DATA_COMPONENTS.registerComponentType(
            "seasoning_jar_contents",
            builder -> builder
                .persistent(SeasoningJarContents.CODEC)
                .networkSynchronized(SeasoningJarContents.STREAM_CODEC)
        );

    public static final DeferredHolder<DataComponentType<?>, DataComponentType<ItemStackTemplate>> CUTTING_BOARD_WOOD =
        DATA_COMPONENTS.registerComponentType(
            "cutting_board_wood",
            builder -> builder
                .persistent(ItemStackTemplate.CODEC)
                .networkSynchronized(ItemStackTemplate.STREAM_CODEC)
        );

    public static final DeferredHolder<DataComponentType<?>, DataComponentType<GeneBindingData>> GENE_BINDING =
        DATA_COMPONENTS.registerComponentType(
            "gene_binding",
            builder -> builder
                .persistent(GeneBindingData.CODEC)
                .networkSynchronized(GeneBindingData.STREAM_CODEC)
        );

    private ModComponents() {
    }

    public static void register(IEventBus modEventBus) {
        DATA_COMPONENTS.register(modEventBus);
    }
}
