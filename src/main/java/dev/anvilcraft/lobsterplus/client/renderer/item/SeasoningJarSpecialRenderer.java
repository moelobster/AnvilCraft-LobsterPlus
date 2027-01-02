package dev.anvilcraft.lobsterplus.client.renderer.item;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.serialization.MapCodec;
import dev.anvilcraft.lobsterplus.LobsterPlus;
import dev.anvilcraft.lobsterplus.client.renderer.blockentity.SeasoningJarRenderer;
import net.minecraft.client.core.registries.ClientRegistries;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.special.SpecialModelRenderer;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.PotDecorations;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.registries.RegisterEvent;
import org.joml.Vector3fc;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;

import java.util.function.Consumer;

/**
 * 调料罐物品特殊模型渲染器，在物品栏、手持与掉落物中保留撒料盖与四面纹样陶片贴图。
 */
@NullMarked
public final class SeasoningJarSpecialRenderer implements SpecialModelRenderer<PotDecorations> {
    private final SeasoningJarRenderer jarRenderer;

    public SeasoningJarSpecialRenderer(SeasoningJarRenderer jarRenderer) {
        this.jarRenderer = jarRenderer;
    }

    @Override
    public PotDecorations extractArgument(ItemStack stack) {
        return stack.getOrDefault(DataComponents.POT_DECORATIONS, PotDecorations.EMPTY);
    }

    @Override
    public void submit(
        @Nullable PotDecorations argument,
        PoseStack poseStack,
        SubmitNodeCollector submitNodeCollector,
        int lightCoords,
        int overlayCoords,
        boolean hasFoil,
        int outlineColor
    ) {
        PotDecorations decorations = argument != null ? argument : PotDecorations.EMPTY;
        this.jarRenderer.submitJar(poseStack, submitNodeCollector, lightCoords, overlayCoords, decorations, outlineColor);
    }

    @Override
    public void getExtents(Consumer<Vector3fc> output) {
        this.jarRenderer.getExtents(output);
    }

    public record Unbaked() implements SpecialModelRenderer.Unbaked<PotDecorations> {
        public static final MapCodec<Unbaked> CODEC = MapCodec.unit(new Unbaked());

        @Override
        public MapCodec<Unbaked> type() {
            return CODEC;
        }

        @Override
        public SeasoningJarSpecialRenderer bake(BakingContext context) {
            return new SeasoningJarSpecialRenderer(new SeasoningJarRenderer(context));
        }
    }

    @EventBusSubscriber(modid = LobsterPlus.MOD_ID, value = Dist.CLIENT)
    public static final class Registration {
        private Registration() {
        }

        @SubscribeEvent
        public static void onRegisterSpecialRenderers(RegisterEvent event) {
            event.register(ClientRegistries.SPECIAL_MODEL_RENDERER_TYPE, registry ->
                registry.register(LobsterPlus.of("seasoning_jar"), Unbaked.CODEC)
            );
        }
    }
}
