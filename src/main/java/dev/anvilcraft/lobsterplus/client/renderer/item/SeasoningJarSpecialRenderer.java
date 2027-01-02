package dev.anvilcraft.lobsterplus.client.renderer.item;

import com.mojang.blaze3d.vertex.PoseStack;
import dev.anvilcraft.lobsterplus.LobsterPlus;
import dev.anvilcraft.lobsterplus.client.renderer.blockentity.SeasoningJarRenderer;
import dev.anvilcraft.lobsterplus.init.ModBlocks;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.PotDecorations;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions;
import net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;

/**
 * 调料罐物品自定义渲染器，在物品栏、手持与掉落物中保留撒料盖与四面纹样陶片贴图。
 */
@NullMarked
public final class SeasoningJarSpecialRenderer extends BlockEntityWithoutLevelRenderer {
    private @Nullable SeasoningJarRenderer jarRenderer;

    public SeasoningJarSpecialRenderer() {
        super(Minecraft.getInstance().getBlockEntityRenderDispatcher(), Minecraft.getInstance().getEntityModels());
    }

    private SeasoningJarRenderer getJarRenderer() {
        if (this.jarRenderer == null) {
            this.jarRenderer = new SeasoningJarRenderer(Minecraft.getInstance().getEntityModels());
        }
        return this.jarRenderer;
    }

    @Override
    public void renderByItem(
        ItemStack stack,
        ItemDisplayContext displayContext,
        PoseStack poseStack,
        MultiBufferSource buffer,
        int packedLight,
        int packedOverlay
    ) {
        PotDecorations decorations = stack.getOrDefault(DataComponents.POT_DECORATIONS, PotDecorations.EMPTY);
        this.getJarRenderer().renderJar(poseStack, buffer, packedLight, packedOverlay, decorations);
    }

    @EventBusSubscriber(modid = LobsterPlus.MOD_ID, value = Dist.CLIENT)
    public static final class Registration {
        private Registration() {
        }

        @SubscribeEvent
        public static void onRegisterClientExtensions(RegisterClientExtensionsEvent event) {
            event.registerItem(
                new IClientItemExtensions() {
                    private @Nullable SeasoningJarSpecialRenderer renderer;

                    @Override
                    public BlockEntityWithoutLevelRenderer getCustomRenderer() {
                        if (this.renderer == null) {
                            this.renderer = new SeasoningJarSpecialRenderer();
                        }
                        return this.renderer;
                    }
                },
                ModBlocks.SEASONING_JAR.asItem()
            );
        }
    }
}
