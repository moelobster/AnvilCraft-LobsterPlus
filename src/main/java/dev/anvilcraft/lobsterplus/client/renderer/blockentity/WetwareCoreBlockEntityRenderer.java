package dev.anvilcraft.lobsterplus.client.renderer.blockentity;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import dev.anvilcraft.lobsterplus.block.entity.gene.WetwareCoreGeneSegmentBlockEntity;
import dev.anvilcraft.lobsterplus.block.gene.AbstractGeneSegmentBlock;
import dev.anvilcraft.lobsterplus.block.gene.GeneConnection;
import net.minecraft.client.gui.Font;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;

/**
 * 基因段 - 湿件核心方块实体渲染器，在核心未连接的各外表面实时绘制当前运算符文字。
 */
@NullMarked
public class WetwareCoreBlockEntityRenderer
    implements BlockEntityRenderer<WetwareCoreGeneSegmentBlockEntity, WetwareCoreBlockEntityRenderer.RenderState> {
    private static final float SURFACE_OFFSET = 0.258f;
    private static final float TEXT_SCALE = 0.022f;
    private static final int TEXT_COLOR = 0xFF55FFF0;
    private static final int BACKGROUND_COLOR = 0x8808141A;

    private final Font font;

    public WetwareCoreBlockEntityRenderer(BlockEntityRendererProvider.Context context) {
        this.font = context.font();
    }

    @Override
    public RenderState createRenderState() {
        return new RenderState();
    }

    @Override
    public void extractRenderState(
        WetwareCoreGeneSegmentBlockEntity blockEntity,
        RenderState state,
        float partialTick,
        Vec3 cameraPosition,
        ModelFeatureRenderer.@Nullable CrumblingOverlay breakProgress
    ) {
        BlockEntityRenderState.extractBase(blockEntity, state, breakProgress);
        state.operatorSymbol = blockEntity.getOperator().symbol();
        BlockState blockState = blockEntity.getBlockState();
        if (blockState.hasProperty(AbstractGeneSegmentBlock.FACING)) {
            state.facing = blockState.getValue(AbstractGeneSegmentBlock.FACING);
            state.next = blockState.getValue(AbstractGeneSegmentBlock.NEXT);
        } else {
            state.facing = Direction.NORTH;
            state.next = GeneConnection.NONE;
        }
    }

    @Override
    public void submit(
        RenderState state,
        PoseStack pose,
        SubmitNodeCollector collector,
        CameraRenderState camera
    ) {
        String symbol = state.operatorSymbol;
        if (symbol.isEmpty()) {
            return;
        }
        Direction nextDir = state.next.toDirection();
        float halfWidth = this.font.width(symbol) / 2f;
        float halfHeight = this.font.lineHeight / 2f;

        for (Direction face : Direction.values()) {
            if (face == state.facing || face == nextDir) {
                continue;
            }
            pose.pushPose();
            pose.translate(0.5d, 0.5d, 0.5d);
            rotateToFace(pose, face);
            pose.translate(0d, 0d, SURFACE_OFFSET);
            pose.scale(TEXT_SCALE, -TEXT_SCALE, TEXT_SCALE);
            collector.submitText(
                pose,
                -halfWidth,
                -halfHeight,
                Component.literal(symbol).getVisualOrderText(),
                false,
                Font.DisplayMode.POLYGON_OFFSET,
                LightCoordsUtil.FULL_BRIGHT,
                TEXT_COLOR,
                BACKGROUND_COLOR,
                0
            );
            pose.popPose();
        }
    }

    private static void rotateToFace(PoseStack pose, Direction face) {
        switch (face) {
            case SOUTH -> {
            }
            case NORTH -> pose.mulPose(Axis.YP.rotationDegrees(180f));
            case EAST -> pose.mulPose(Axis.YP.rotationDegrees(90f));
            case WEST -> pose.mulPose(Axis.YP.rotationDegrees(-90f));
            case UP -> pose.mulPose(Axis.XP.rotationDegrees(-90f));
            case DOWN -> pose.mulPose(Axis.XP.rotationDegrees(90f));
        }
    }

    public static final class RenderState extends BlockEntityRenderState {
        public String operatorSymbol = "!";
        public Direction facing = Direction.NORTH;
        public GeneConnection next = GeneConnection.NONE;
    }
}
