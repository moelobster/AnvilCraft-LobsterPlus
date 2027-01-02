package dev.anvilcraft.lobsterplus;

import com.mojang.logging.LogUtils;
import dev.anvilcraft.lib.v2.registrum.Registrum;
import dev.anvilcraft.lobsterplus.data.ModDatagen;
import dev.anvilcraft.lobsterplus.init.ModBlockEntities;
import dev.anvilcraft.lobsterplus.init.ModBlocks;
import dev.anvilcraft.lobsterplus.init.ModComponents;
import dev.anvilcraft.lobsterplus.init.ModDataAttachments;
import dev.anvilcraft.lobsterplus.init.ModEntities;
import dev.anvilcraft.lobsterplus.init.ModItemGroups;
import dev.anvilcraft.lobsterplus.init.ModItems;
import dev.anvilcraft.lobsterplus.init.ModMobEffects;
import dev.anvilcraft.lobsterplus.init.recipe.ModRecipeSerializers;
import dev.anvilcraft.lobsterplus.init.recipe.ModRecipeTypes;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.DispenserBlock;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import org.slf4j.Logger;

@Mod(LobsterPlus.MOD_ID)
public class LobsterPlus {
    public static final String MOD_ID = "anvilcraft_lobsterplus";
    private static final Logger LOGGER = LogUtils.getLogger();
    public static final Registrum REGISTRATE = Registrum.create(MOD_ID);


    public LobsterPlus(IEventBus modEventBus, ModContainer modContainer) {
        LOGGER.info("Hello Lobster");
        ModItemGroups.register(modEventBus);
        ModComponents.register(modEventBus);
        ModMobEffects.register(modEventBus);
        ModDataAttachments.register(modEventBus);
        ModBlocks.register();
        ModBlockEntities.register();
        ModEntities.register();
        ModItems.register();

        ModDatagen.init();
        ModRecipeTypes.register(modEventBus);
        ModRecipeSerializers.register(modEventBus);
        modEventBus.addListener(this::onCommonSetup);
    }

    private void onCommonSetup(FMLCommonSetupEvent event) {
        event.enqueueWork(() -> DispenserBlock.registerProjectileBehavior(ModItems.SHRIMP_PASTE.get()));
    }

    public static ResourceLocation of(String path) {
        return ResourceLocation.fromNamespaceAndPath(MOD_ID, path);
    }
}
