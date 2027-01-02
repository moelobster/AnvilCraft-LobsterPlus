package dev.anvilcraft.lobsterplus.client;

import dev.anvilcraft.lobsterplus.LobsterPlus;
import dev.anvilcraft.lobsterplus.block.entity.gene.MemoryGeneSegmentBlockEntity;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import org.jspecify.annotations.NullMarked;

/**
 * 准心对准基因段 - 记忆时在准心下方显示当前记忆名称的 HUD 叠加层。
 */
@NullMarked
@EventBusSubscriber(modid = LobsterPlus.MOD_ID, value = Dist.CLIENT)
public final class GeneMemoryHudOverlay {
    private static final int BACKGROUND_COLOR = 0x88101820;
    private static final int TEXT_COLOR = 0xFF88FFF2;

    private GeneMemoryHudOverlay() {
    }

    @SubscribeEvent
    public static void onRegisterGuiLayers(RegisterGuiLayersEvent event) {
        event.registerAboveAll(LobsterPlus.of("gene_memory_name"), GeneMemoryHudOverlay::render);
    }

    private static void render(GuiGraphicsExtractor graphics, DeltaTracker deltaTracker) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.options.hideGui || mc.screen != null || mc.player == null || mc.level == null) {
            return;
        }
        if (!(mc.hitResult instanceof BlockHitResult hit) || hit.getType() != HitResult.Type.BLOCK) {
            return;
        }
        if (!(mc.level.getBlockEntity(hit.getBlockPos()) instanceof MemoryGeneSegmentBlockEntity memory)) {
            return;
        }
        String name = memory.getMemoryName();
        if (name.isEmpty()) {
            return;
        }
        Font font = mc.font;
        Component label = Component.literal(name);
        int textWidth = font.width(label);
        int cx = graphics.guiWidth() / 2;
        int topY = graphics.guiHeight() / 2 + 14;
        int padX = 5;
        int padY = 2;

        graphics.fill(
            cx - textWidth / 2 - padX,
            topY - padY,
            cx + textWidth / 2 + padX,
            topY + font.lineHeight + padY,
            BACKGROUND_COLOR
        );
        graphics.centeredText(font, label, cx, topY, TEXT_COLOR);
    }
}
