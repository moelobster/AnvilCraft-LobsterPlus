package dev.anvilcraft.lobsterplus.client.renderer.blockentity;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import dev.anvilcraft.lobsterplus.LobsterPlus;
import dev.anvilcraft.lobsterplus.block.entity.SeasoningJarBlockEntity;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.resources.model.Material;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.DecoratedPotBlockEntity;
import net.minecraft.world.level.block.entity.DecoratedPotPatterns;
import net.minecraft.world.level.block.entity.PotDecorations;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;

import java.util.Optional;

/**
 * 调料罐方块实体与共享模型渲染器，使用定制撒料盖基础贴图并动态绘制四面纹样陶片。
 */
@NullMarked
public class SeasoningJarRenderer implements BlockEntityRenderer<SeasoningJarBlockEntity> {
    public static final Material BASE_MATERIAL = new Material(
        Sheets.DECORATED_POT_SHEET,
        LobsterPlus.of("entity/decorated_pot/seasoning_jar_base")
    );

    private static final float POSITIVE_WOBBLE_AMPLITUDE = 0.015625f;
    private static final float NEGATIVE_WOBBLE_AMPLITUDE = 0.125f;

    private final ModelPart neck;
    private final ModelPart frontSide;
    private final ModelPart backSide;
    private final ModelPart leftSide;
    private final ModelPart rightSide;
    private final ModelPart top;
    private final ModelPart bottom;

    public SeasoningJarRenderer(BlockEntityRendererProvider.Context context) {
        this(context.getModelSet());
    }

    public SeasoningJarRenderer(EntityModelSet modelSet) {
        ModelPart base = modelSet.bakeLayer(ModelLayers.DECORATED_POT_BASE);
        this.neck = base.getChild("neck");
        this.top = base.getChild("top");
        this.bottom = base.getChild("bottom");
        ModelPart sides = modelSet.bakeLayer(ModelLayers.DECORATED_POT_SIDES);
        this.frontSide = sides.getChild("front");
        this.backSide = sides.getChild("back");
        this.leftSide = sides.getChild("left");
        this.rightSide = sides.getChild("right");
    }

    @Override
    public void render(
        SeasoningJarBlockEntity blockEntity,
        float partialTick,
        PoseStack poseStack,
        MultiBufferSource bufferSource,
        int packedLight,
        int packedOverlay
    ) {
        poseStack.pushPose();
        applyFacingTransform(poseStack, blockEntity.getFacing());
        DecoratedPotBlockEntity.@Nullable WobbleStyle wobbleStyle = blockEntity.getLastWobbleStyle();
        Level level = blockEntity.getLevel();
        if (wobbleStyle != null && level != null) {
            float elapsed = (float) (level.getGameTime() - blockEntity.getWobbleStartedAtTick()) + partialTick;
            applyWobble(poseStack, wobbleStyle, elapsed / (float) wobbleStyle.duration);
        }
        this.renderJar(poseStack, bufferSource, packedLight, packedOverlay, blockEntity.getDecorations());
        poseStack.popPose();
    }

    public void renderJar(
        PoseStack poseStack,
        MultiBufferSource bufferSource,
        int packedLight,
        int packedOverlay,
        PotDecorations decorations
    ) {
        VertexConsumer baseConsumer = BASE_MATERIAL.buffer(bufferSource, RenderType::entitySolid);
        this.neck.render(poseStack, baseConsumer, packedLight, packedOverlay);
        this.top.render(poseStack, baseConsumer, packedLight, packedOverlay);
        this.bottom.render(poseStack, baseConsumer, packedLight, packedOverlay);

        this.renderSide(this.frontSide, poseStack, bufferSource, packedLight, packedOverlay, decorations.front());
        this.renderSide(this.backSide, poseStack, bufferSource, packedLight, packedOverlay, decorations.back());
        this.renderSide(this.leftSide, poseStack, bufferSource, packedLight, packedOverlay, decorations.left());
        this.renderSide(this.rightSide, poseStack, bufferSource, packedLight, packedOverlay, decorations.right());
    }

    private void renderSide(
        ModelPart part,
        PoseStack poseStack,
        MultiBufferSource bufferSource,
        int packedLight,
        int packedOverlay,
        Optional<Item> item
    ) {
        Material material = getSideMaterial(item);
        part.render(poseStack, material.buffer(bufferSource, RenderType::entitySolid), packedLight, packedOverlay);
    }

    private static Material getSideMaterial(Optional<Item> item) {
        if (item.isPresent()) {
            Material material = Sheets.getDecoratedPotMaterial(DecoratedPotPatterns.getPatternFromItem(item.get()));
            if (material != null) {
                return material;
            }
        }
        return Sheets.DECORATED_POT_SIDE;
    }

    private static void applyFacingTransform(PoseStack poseStack, Direction facing) {
        switch (facing) {
            case UP -> {
            }
            case DOWN -> poseStack.rotateAround(Axis.XP.rotationDegrees(180f), 0.5f, 0.5f, 0.5f);
            case NORTH -> poseStack.rotateAround(Axis.XP.rotationDegrees(-90f), 0.5f, 0.5f, 0.5f);
            case SOUTH -> poseStack.rotateAround(Axis.XP.rotationDegrees(90f), 0.5f, 0.5f, 0.5f);
            case EAST -> poseStack.rotateAround(Axis.ZP.rotationDegrees(-90f), 0.5f, 0.5f, 0.5f);
            case WEST -> poseStack.rotateAround(Axis.ZP.rotationDegrees(90f), 0.5f, 0.5f, 0.5f);
        }
    }

    private static void applyWobble(
        PoseStack poseStack,
        DecoratedPotBlockEntity.WobbleStyle style,
        float progress
    ) {
        if (progress <= 0f || progress >= 1f) {
            return;
        }
        if (style == DecoratedPotBlockEntity.WobbleStyle.POSITIVE) {
            float wobble = progress * (float) (Math.PI * 2d);
            float zRot = -1.5f * (Mth.cos(wobble) + 0.5f) * Mth.sin(wobble / 2f);
            poseStack.rotateAround(Axis.XP.rotation(zRot * POSITIVE_WOBBLE_AMPLITUDE), 0.5f, 0f, 0.5f);
            float xRot = Mth.sin(wobble);
            poseStack.rotateAround(Axis.ZP.rotation(xRot * POSITIVE_WOBBLE_AMPLITUDE), 0.5f, 0f, 0.5f);
        } else {
            float yRot = Mth.sin(-progress * 3f * (float) Math.PI) * NEGATIVE_WOBBLE_AMPLITUDE;
            float damping = 1f - progress;
            poseStack.rotateAround(Axis.YP.rotation(yRot * damping), 0.5f, 0f, 0.5f);
        }
    }
}
