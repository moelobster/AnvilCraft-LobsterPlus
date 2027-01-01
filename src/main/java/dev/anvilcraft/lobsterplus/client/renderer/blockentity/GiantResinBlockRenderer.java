package dev.anvilcraft.lobsterplus.client.renderer.blockentity;

import com.mojang.blaze3d.vertex.PoseStack;
import dev.anvilcraft.lobsterplus.block.entity.GiantResinBlockEntity;
import dev.dubhe.anvilcraft.client.renderer.blockentity.state.HasMobBlockRenderState;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;

/**
 * 巨型树脂块内部生物渲染器。
 * 参照树脂块渲染方式按 3x3x3 空间等比例放大 3 倍，并扩展裁剪包围盒防止视锥剔除。
 */
@NullMarked
public class GiantResinBlockRenderer implements BlockEntityRenderer<GiantResinBlockEntity, HasMobBlockRenderState> {
    private static final float RESIN_BASE_SCALE = 0.73125F;
    private static final float GIANT_SCALE_MULTIPLIER = 3.0F;
    private static final float BASE_Y_OFFSET = -1.0F + 0.14F * GIANT_SCALE_MULTIPLIER;

    private final EntityRenderDispatcher dispatcher;

    public GiantResinBlockRenderer(BlockEntityRendererProvider.Context context) {
        this.dispatcher = context.entityRenderer();
    }

    @Override
    public HasMobBlockRenderState createRenderState() {
        return new HasMobBlockRenderState();
    }

    @Override
    public void extractRenderState(
        GiantResinBlockEntity blockEntity,
        HasMobBlockRenderState renderState,
        float partialTick,
        Vec3 cameraPosition,
        ModelFeatureRenderer.@Nullable CrumblingOverlay breakProgress
    ) {
        BlockEntityRenderer.super.extractRenderState(blockEntity, renderState, partialTick, cameraPosition, breakProgress);
        Level level = blockEntity.getLevel();
        if (level == null) {
            renderState.setMob(null);
            return;
        }
        Entity entity = blockEntity.getOrCreateDisplayEntity(level);
        if (entity == null) {
            renderState.setMob(null);
            return;
        }
        renderState.setMob(this.dispatcher.extractEntity(entity, partialTick));
    }

    @Override
    public void submit(
        HasMobBlockRenderState renderState,
        PoseStack poseStack,
        SubmitNodeCollector submitNodeCollector,
        CameraRenderState cameraRenderState
    ) {
        EntityRenderState mob = renderState.getMob();
        if (mob == null) {
            return;
        }
        poseStack.pushPose();
        poseStack.translate(0.5F, BASE_Y_OFFSET, 0.5F);
        float maxDimension = Math.max(mob.boundingBoxWidth, mob.boundingBoxHeight);
        float scale = RESIN_BASE_SCALE * GIANT_SCALE_MULTIPLIER / Math.max(1.0F, maxDimension);
        poseStack.scale(scale, scale, scale);
        this.dispatcher.submit(mob, cameraRenderState, 0.0, 0.0, 0.0, poseStack, submitNodeCollector);
        poseStack.popPose();
    }

    @Override
    public AABB getRenderBoundingBox(GiantResinBlockEntity blockEntity) {
        return AABB.ofSize(Vec3.atCenterOf(blockEntity.getBlockPos()), 3.0, 3.0, 3.0);
    }
}
