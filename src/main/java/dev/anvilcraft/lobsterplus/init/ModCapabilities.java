package dev.anvilcraft.lobsterplus.init;

import dev.anvilcraft.lobsterplus.LobsterPlus;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.transfer.item.VanillaContainerWrapper;
import org.jspecify.annotations.NullMarked;

/**
 * 模组方块实体能力注册监听器，为调料罐、菜板与营养基因段接入原版漏斗及 AnvilCraft 溜槽。
 */
@NullMarked
@EventBusSubscriber(modid = LobsterPlus.MOD_ID)
public final class ModCapabilities {
    private ModCapabilities() {
    }

    @SubscribeEvent
    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        event.registerBlockEntity(
            Capabilities.Item.BLOCK,
            ModBlockEntities.SEASONING_JAR.get(),
            (blockEntity, side) -> blockEntity.getItemHandler()
        );
        event.registerBlockEntity(
            Capabilities.Item.BLOCK,
            ModBlockEntities.CHOPPING_BOARD.get(),
            (blockEntity, side) -> blockEntity.getItemHandler()
        );
        event.registerBlockEntity(
            Capabilities.Item.BLOCK,
            ModBlockEntities.NUTRITION_GENE_SEGMENT.get(),
            (blockEntity, side) -> VanillaContainerWrapper.of(blockEntity)
        );
    }
}
