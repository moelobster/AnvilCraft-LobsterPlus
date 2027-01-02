package dev.anvilcraft.lobsterplus.client.renderer.blockentity;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import dev.anvilcraft.lobsterplus.LobsterPlus;
import dev.anvilcraft.lobsterplus.block.entity.SeasoningJarBlockEntity;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.special.SpecialModelRenderer;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.sprite.SpriteGetter;
import net.minecraft.client.resources.model.sprite.SpriteId;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemInstance;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.DecoratedPotBlockEntity;
import net.minecraft.world.level.block.entity.DecoratedPotPattern;
import net.minecraft.world.level.block.entity.PotDecorations;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3fc;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.function.Consumer;

/**
 * 调料罐方块实体与共享模型渲染器，使用定制撒料盖基础贴图并动态绘制四面纹样陶片。
 */
@NullMarked
public class SeasoningJarRenderer
    implements BlockEntityRenderer<SeasoningJarBlockEntity, SeasoningJarRenderer.RenderState> {
    public static final SpriteId BASE_SPRITE_ID =
        Sheets.DECORATED_POT_MAPPER.apply(LobsterPlus.of("seasoning_jar_base"));

    private static final float POSITIVE_WOBBLE_AMPLITUDE = 0.015625f;
    private static final float NEGATIVE_WOBBLE_AMPLITUDE = 0.125f;

    private final SpriteGetter sprites;
    private final ModelPart neck;
    private final ModelPart frontSide;
    private final ModelPart backSide;
    private final ModelPart leftSide;
    private final ModelPart rightSide;
    private final ModelPart top;
    private final ModelPart bottom;
    private @Nullable ResolvedSprite baseSprite;
    private @Nullable ResolvedSprite blankSideSprite;
    private final Map<Identifier, ResolvedSprite> sideCache = new HashMap<>();

    public SeasoningJarRenderer(BlockEntityRendererProvider.Context context) {
        this(context.entityModelSet(), context.sprites());
    }

    public SeasoningJarRenderer(SpecialModelRenderer.BakingContext context) {
        this(context.entityModelSet(), context.sprites());
    }

    public SeasoningJarRenderer(EntityModelSet modelSet, SpriteGetter sprites) {
        this.sprites = sprites;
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
    public RenderState createRenderState() {
        return new RenderState();
    }

    @Override
    public void extractRenderState(
        SeasoningJarBlockEntity blockEntity,
        RenderState renderState,
        float partialTick,
        Vec3 cameraPosition,
        ModelFeatureRenderer.@Nullable CrumblingOverlay breakProgress
    ) {
        BlockEntityRenderer.super.extractRenderState(blockEntity, renderState, partialTick, cameraPosition, breakProgress);
        renderState.facing = blockEntity.getFacing();
        renderState.decorations = blockEntity.getDecorations();
        renderState.wobbleStyle = blockEntity.getLastWobbleStyle();
        Level level = blockEntity.getLevel();
        if (renderState.wobbleStyle != null && level != null) {
            float elapsed = (float) (level.getGameTime() - blockEntity.getWobbleStartedAtTick()) + partialTick;
            renderState.wobbleProgress = elapsed / (float) renderState.wobbleStyle.duration;
        } else {
            renderState.wobbleProgress = 0f;
        }
    }

    @Override
    public void submit(
        RenderState renderState,
        PoseStack poseStack,
        SubmitNodeCollector submitNodeCollector,
        CameraRenderState cameraRenderState
    ) {
        poseStack.pushPose();
        applyFacingTransform(poseStack, renderState.facing);
        applyWobble(poseStack, renderState.wobbleStyle, renderState.wobbleProgress);
        this.submitJar(
            poseStack,
            submitNodeCollector,
            renderState.lightCoords,
            OverlayTexture.NO_OVERLAY,
            renderState.decorations,
            0
        );
        poseStack.popPose();
    }

    public void submitJar(
        PoseStack poseStack,
        SubmitNodeCollector submitNodeCollector,
        int lightCoords,
        int overlayCoords,
        PotDecorations decorations,
        int outlineColor
    ) {
        ResolvedSprite base = this.getBaseSprite();
        submitPart(this.neck, poseStack, submitNodeCollector, base, lightCoords, overlayCoords, outlineColor);
        submitPart(this.top, poseStack, submitNodeCollector, base, lightCoords, overlayCoords, outlineColor);
        submitPart(this.bottom, poseStack, submitNodeCollector, base, lightCoords, overlayCoords, outlineColor);

        submitPart(
            this.frontSide,
            poseStack,
            submitNodeCollector,
            this.getSideSprite(decorations.front()),
            lightCoords,
            overlayCoords,
            outlineColor
        );
        submitPart(
            this.backSide,
            poseStack,
            submitNodeCollector,
            this.getSideSprite(decorations.back()),
            lightCoords,
            overlayCoords,
            outlineColor
        );
        submitPart(
            this.leftSide,
            poseStack,
            submitNodeCollector,
            this.getSideSprite(decorations.left()),
            lightCoords,
            overlayCoords,
            outlineColor
        );
        submitPart(
            this.rightSide,
            poseStack,
            submitNodeCollector,
            this.getSideSprite(decorations.right()),
            lightCoords,
            overlayCoords,
            outlineColor
        );
    }

    public void getExtents(Consumer<Vector3fc> output) {
        PoseStack poseStack = new PoseStack();
        this.neck.getExtentsForGui(poseStack, output);
        this.top.getExtentsForGui(poseStack, output);
        this.bottom.getExtentsForGui(poseStack, output);
    }

    private ResolvedSprite getBaseSprite() {
        if (this.baseSprite == null) {
            this.baseSprite = resolveSprite(this.sprites, BASE_SPRITE_ID);
        }
        return this.baseSprite;
    }

    private ResolvedSprite getBlankSideSprite() {
        if (this.blankSideSprite == null) {
            this.blankSideSprite = resolveSprite(this.sprites, Sheets.DECORATED_POT_SIDE);
        }
        return this.blankSideSprite;
    }

    private ResolvedSprite getSideSprite(Optional<? extends ItemInstance> item) {
        Optional<Identifier> patternAsset = item
            .map(instance -> instance.get(DataComponents.PROVIDES_POTTERY_PATTERN))
            .map(Holder::value)
            .map(DecoratedPotPattern::assetId);
        if (patternAsset.isEmpty()) {
            return this.getBlankSideSprite();
        }
        return this.sideCache.computeIfAbsent(
            patternAsset.get(),
            id -> resolveSprite(this.sprites, Sheets.DECORATED_POT_MAPPER.apply(id))
        );
    }

    private static ResolvedSprite resolveSprite(SpriteGetter sprites, SpriteId spriteId) {
        RenderType renderType = spriteId.renderType(RenderTypes::entitySolid);
        TextureAtlasSprite sprite = sprites.get(spriteId);
        return new ResolvedSprite(renderType, sprite);
    }

    private static void submitPart(
        ModelPart part,
        PoseStack poseStack,
        SubmitNodeCollector collector,
        ResolvedSprite sprite,
        int lightCoords,
        int overlayCoords,
        int outlineColor
    ) {
        collector.submitModelPart(
            part,
            poseStack,
            sprite.renderType(),
            lightCoords,
            overlayCoords,
            sprite.sprite(),
            -1,
            outlineColor
        );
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
        DecoratedPotBlockEntity.@Nullable WobbleStyle style,
        float progress
    ) {
        if (style == null || progress <= 0f || progress >= 1f) {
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

    private record ResolvedSprite(RenderType renderType, TextureAtlasSprite sprite) {
    }

    public static final class RenderState extends BlockEntityRenderState {
        public Direction facing = Direction.UP;
        public PotDecorations decorations = PotDecorations.EMPTY;
        public DecoratedPotBlockEntity.@Nullable WobbleStyle wobbleStyle;
        public float wobbleProgress;
    }
}
