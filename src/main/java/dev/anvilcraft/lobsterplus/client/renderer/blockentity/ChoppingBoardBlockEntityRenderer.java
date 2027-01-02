package dev.anvilcraft.lobsterplus.client.renderer.blockentity;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import dev.anvilcraft.lobsterplus.block.entity.ChoppingBoardBlockEntity;
import dev.dubhe.anvilcraft.client.renderer.blockentity.ProcessingItemStackRenderer;
import dev.dubhe.anvilcraft.client.renderer.blockentity.state.ProcessingTableRenderState;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.block.dispatch.BlockStateModel;
import net.minecraft.client.renderer.block.dispatch.BlockStateModelPart;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.geometry.BakedQuad;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

/**
 * 加工台 - 菜板方块实体渲染器。
 * 继承加工台物品展示渲染，并动态抽取所用去皮原木的上下表面贴图绘制内部菜板面。
 */
@NullMarked
public class ChoppingBoardBlockEntityRenderer extends ProcessingItemStackRenderer<ChoppingBoardBlockEntity> {
    private static final float BOARD_MIN = 2f / 16f;
    private static final float BOARD_MAX = 14f / 16f;
    private static final float BOARD_BOTTOM_Y = 11f / 16f;
    private static final float BOARD_TOP_Y = 12f / 16f;
    private static final int FULL_WHITE = 0xFFFFFFFF;

    public ChoppingBoardBlockEntityRenderer(BlockEntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    public ProcessingTableRenderState createRenderState() {
        return new RenderState();
    }

    @Override
    protected boolean isBlockStateRenderEnabled() {
        return false;
    }

    @Override
    public void extractRenderState(
        ChoppingBoardBlockEntity table,
        ProcessingTableRenderState state,
        float partialTick,
        Vec3 cameraPosition,
        ModelFeatureRenderer.@Nullable CrumblingOverlay breakProgress
    ) {
        super.extractRenderState(table, state, partialTick, cameraPosition, breakProgress);
        if (state instanceof RenderState boardState) {
            boardState.woodState = table.getWoodBlockState();
        }
    }

    @Override
    public void submit(
        ProcessingTableRenderState state,
        PoseStack pose,
        SubmitNodeCollector collector,
        CameraRenderState camera
    ) {
        super.submit(state, pose, collector, camera);
        BlockState woodState = state instanceof RenderState boardState
            ? boardState.woodState
            : Blocks.STRIPPED_OAK_LOG.defaultBlockState();
        BlockStateModel model = Minecraft.getInstance()
            .getModelManager()
            .getBlockStateModelSet()
            .get(woodState);
        List<BlockStateModelPart> parts = new ArrayList<>();
        model.collectParts(RandomSource.create(42L), parts);

        TextureAtlasSprite fallback = model.particleMaterial().sprite();
        TextureAtlasSprite topSprite = findFaceSprite(parts, Direction.UP, fallback);
        TextureAtlasSprite bottomSprite = findFaceSprite(parts, Direction.DOWN, fallback);
        int lightCoords = state.lightCoords;

        collector.submitCustomGeometry(
            pose,
            RenderTypes.entitySolid(TextureAtlas.LOCATION_BLOCKS),
            (poseEntry, consumer) -> {
                emitTopFace(poseEntry, consumer, topSprite, lightCoords);
                emitBottomFace(poseEntry, consumer, bottomSprite, lightCoords);
            }
        );
    }

    private static TextureAtlasSprite findFaceSprite(
        List<BlockStateModelPart> parts,
        Direction face,
        TextureAtlasSprite fallback
    ) {
        for (BlockStateModelPart part : parts) {
            List<BakedQuad> quads = part.getQuads(face);
            if (!quads.isEmpty()) {
                return quads.getFirst().materialInfo().sprite();
            }
        }
        return fallback;
    }

    private static void emitTopFace(
        PoseStack.Pose poseEntry,
        VertexConsumer consumer,
        TextureAtlasSprite sprite,
        int lightCoords
    ) {
        float u0 = sprite.getU(BOARD_MIN);
        float u1 = sprite.getU(BOARD_MAX);
        float v0 = sprite.getV(BOARD_MIN);
        float v1 = sprite.getV(BOARD_MAX);
        putVertex(consumer, poseEntry, BOARD_MIN, BOARD_TOP_Y, BOARD_MIN, u0, v0, lightCoords, 0f, 1f, 0f);
        putVertex(consumer, poseEntry, BOARD_MIN, BOARD_TOP_Y, BOARD_MAX, u0, v1, lightCoords, 0f, 1f, 0f);
        putVertex(consumer, poseEntry, BOARD_MAX, BOARD_TOP_Y, BOARD_MAX, u1, v1, lightCoords, 0f, 1f, 0f);
        putVertex(consumer, poseEntry, BOARD_MAX, BOARD_TOP_Y, BOARD_MIN, u1, v0, lightCoords, 0f, 1f, 0f);
    }

    private static void emitBottomFace(
        PoseStack.Pose poseEntry,
        VertexConsumer consumer,
        TextureAtlasSprite sprite,
        int lightCoords
    ) {
        float u0 = sprite.getU(BOARD_MIN);
        float u1 = sprite.getU(BOARD_MAX);
        float v0 = sprite.getV(BOARD_MIN);
        float v1 = sprite.getV(BOARD_MAX);
        putVertex(consumer, poseEntry, BOARD_MIN, BOARD_BOTTOM_Y, BOARD_MIN, u0, v0, lightCoords, 0f, -1f, 0f);
        putVertex(consumer, poseEntry, BOARD_MAX, BOARD_BOTTOM_Y, BOARD_MIN, u1, v0, lightCoords, 0f, -1f, 0f);
        putVertex(consumer, poseEntry, BOARD_MAX, BOARD_BOTTOM_Y, BOARD_MAX, u1, v1, lightCoords, 0f, -1f, 0f);
        putVertex(consumer, poseEntry, BOARD_MIN, BOARD_BOTTOM_Y, BOARD_MAX, u0, v1, lightCoords, 0f, -1f, 0f);
    }

    private static void putVertex(
        VertexConsumer consumer,
        PoseStack.Pose poseEntry,
        float x,
        float y,
        float z,
        float u,
        float v,
        int lightCoords,
        float nx,
        float ny,
        float nz
    ) {
        consumer.addVertex(poseEntry, x, y, z)
            .setColor(FULL_WHITE)
            .setUv(u, v)
            .setOverlay(OverlayTexture.NO_OVERLAY)
            .setLight(lightCoords)
            .setNormal(poseEntry, nx, ny, nz);
    }

    public static final class RenderState extends ProcessingTableRenderState {
        public BlockState woodState = Blocks.STRIPPED_OAK_LOG.defaultBlockState();
    }
}
