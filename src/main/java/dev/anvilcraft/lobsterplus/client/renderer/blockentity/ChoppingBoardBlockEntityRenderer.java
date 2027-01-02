package dev.anvilcraft.lobsterplus.client.renderer.blockentity;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import dev.anvilcraft.lobsterplus.block.entity.ChoppingBoardBlockEntity;
import dev.dubhe.anvilcraft.client.renderer.blockentity.ProcessingItemStackRenderer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.client.model.data.ModelData;
import org.jspecify.annotations.NullMarked;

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
    protected boolean isBlockStateRenderEnabled() {
        return false;
    }

    @Override
    public void render(
        ChoppingBoardBlockEntity table,
        float partialTick,
        PoseStack pose,
        MultiBufferSource source,
        int light,
        int overlay
    ) {
        super.render(table, partialTick, pose, source, light, overlay);
        BlockState woodState = table.getWoodBlockState();
        BakedModel model = Minecraft.getInstance().getBlockRenderer().getBlockModel(woodState);
        TextureAtlasSprite fallback = model.getParticleIcon(ModelData.EMPTY);
        TextureAtlasSprite topSprite = findFaceSprite(model, woodState, Direction.UP, fallback);
        TextureAtlasSprite bottomSprite = findFaceSprite(model, woodState, Direction.DOWN, fallback);

        VertexConsumer consumer = source.getBuffer(RenderType.entitySolid(InventoryMenu.BLOCK_ATLAS));
        PoseStack.Pose poseEntry = pose.last();
        emitTopFace(poseEntry, consumer, topSprite, light);
        emitBottomFace(poseEntry, consumer, bottomSprite, light);
    }

    private static TextureAtlasSprite findFaceSprite(
        BakedModel model,
        BlockState woodState,
        Direction face,
        TextureAtlasSprite fallback
    ) {
        List<BakedQuad> quads = model.getQuads(woodState, face, RandomSource.create(42L), ModelData.EMPTY, null);
        if (!quads.isEmpty()) {
            return quads.getFirst().getSprite();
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
}
