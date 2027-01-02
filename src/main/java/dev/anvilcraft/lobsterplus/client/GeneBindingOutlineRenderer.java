package dev.anvilcraft.lobsterplus.client;

import dev.anvilcraft.lobsterplus.LobsterPlus;
import dev.anvilcraft.lobsterplus.init.ModBlocks;
import dev.anvilcraft.lobsterplus.item.GeneSegmentBlockItem;
import dev.anvilcraft.lobsterplus.item.component.GeneBindingData;
import dev.dubhe.anvilcraft.api.tooltip.TooltipRenderHelper;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.Shapes;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.SubmitCustomGeometryEvent;
import org.jspecify.annotations.NullMarked;

/**
 * 手持绑定类基因段时在 3D 世界中渲染目标方块的彩色高亮边框。
 */
@NullMarked
@EventBusSubscriber(modid = LobsterPlus.MOD_ID, value = Dist.CLIENT)
public final class GeneBindingOutlineRenderer {
    private static final int COLOR_BLUE = 0xFF2E7BFF;
    private static final int COLOR_LIGHT_BLUE = 0xFF66D9FF;
    private static final int COLOR_YELLOW = 0xFFFFD83B;
    private static final int COLOR_GREEN = 0xFF33E066;

    private GeneBindingOutlineRenderer() {
    }

    @SubscribeEvent
    public static void onSubmitCustomGeometry(SubmitCustomGeometryEvent event) {
        LocalPlayer player = Minecraft.getInstance().player;
        if (player == null) {
            return;
        }
        ItemStack held = selectBoundSegmentStack(player);
        if (held.isEmpty()) {
            return;
        }
        GeneBindingData binding = GeneSegmentBlockItem.getBinding(held);
        if (binding.isEmpty()) {
            return;
        }

        int firstColor = resolveFirstColor(held);
        int secondColor = resolveSecondColor(held);
        if (firstColor == 0 && secondColor == 0) {
            return;
        }

        Vec3 camera = event.getLevelRenderState().cameraRenderState.pos;
        event.getSubmitNodeCollector().submitCustomGeometry(
            event.getPoseStack(),
            RenderTypes.lines(),
            (pose, buffer) -> {
                if (firstColor != 0 && binding.first().isPresent()) {
                    BlockPos pos = binding.first().get();
                    TooltipRenderHelper.renderOutline(
                        pose,
                        buffer,
                        camera.x(),
                        camera.y(),
                        camera.z(),
                        pos,
                        Shapes.block(),
                        firstColor
                    );
                }
                if (secondColor != 0 && binding.second().isPresent()) {
                    BlockPos pos = binding.second().get();
                    TooltipRenderHelper.renderOutline(
                        pose,
                        buffer,
                        camera.x(),
                        camera.y(),
                        camera.z(),
                        pos,
                        Shapes.block(),
                        secondColor
                    );
                }
            }
        );
    }

    private static ItemStack selectBoundSegmentStack(LocalPlayer player) {
        ItemStack main = player.getMainHandItem();
        if (hasSupportedBinding(main)) {
            return main;
        }
        ItemStack off = player.getOffhandItem();
        if (hasSupportedBinding(off)) {
            return off;
        }
        return ItemStack.EMPTY;
    }

    private static boolean hasSupportedBinding(ItemStack stack) {
        if (stack.isEmpty() || !(stack.getItem() instanceof GeneSegmentBlockItem)) {
            return false;
        }
        return !GeneSegmentBlockItem.getBinding(stack).isEmpty();
    }

    private static int resolveFirstColor(ItemStack stack) {
        if (stack.is(ModBlocks.JUMP_GENE_SEGMENT.asItem())) {
            return COLOR_GREEN;
        }
        if (stack.is(ModBlocks.MODIFY_GENE_SEGMENT.asItem())
            || stack.is(ModBlocks.WETWARE_CORE_GENE_SEGMENT.asItem())
            || stack.is(ModBlocks.TRANSPORT_GENE_SEGMENT.asItem())) {
            return COLOR_BLUE;
        }
        return 0;
    }

    private static int resolveSecondColor(ItemStack stack) {
        if (stack.is(ModBlocks.WETWARE_CORE_GENE_SEGMENT.asItem())) {
            return COLOR_LIGHT_BLUE;
        }
        if (stack.is(ModBlocks.MODIFY_GENE_SEGMENT.asItem())
            || stack.is(ModBlocks.TRANSPORT_GENE_SEGMENT.asItem())) {
            return COLOR_YELLOW;
        }
        return 0;
    }
}
