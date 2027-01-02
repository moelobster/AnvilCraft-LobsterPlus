package dev.anvilcraft.lobsterplus.client;

import com.mojang.blaze3d.vertex.PoseStack;
import dev.anvilcraft.lobsterplus.LobsterPlus;
import dev.anvilcraft.lobsterplus.attachment.ResinHangState;
import dev.anvilcraft.lobsterplus.init.ModDataAttachments;
import dev.anvilcraft.lobsterplus.init.ModItems;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.ModelManager;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ModelEvent;
import net.neoforged.neoforge.client.event.RenderHandEvent;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;

/**
 * 巨型树脂杖客户端悬挂渲染。
 * 悬挂期间在世界坐标系固定杖顶贴合锚点方块下表面中心并实时拉长树脂块段，同时在第三人称举起持杖手臂并隐藏默认旋转手持渲染。
 */
@NullMarked
public final class GiantResinStaffClient {
    private static final ModelResourceLocation HANDLE_MODEL_LOC =
        ModelResourceLocation.standalone(LobsterPlus.of("item/giant_resin_staff_handle"));
    private static final ModelResourceLocation RESIN_MODEL_LOC =
        ModelResourceLocation.standalone(LobsterPlus.of("item/giant_resin_staff_resin"));

    private static final float HANGING_STAFF_SCALE = 0.36f;
    private static final double HANDLE_CRADLE_TOP_OFFSET = (13d / 16d) * HANGING_STAFF_SCALE;
    private static final double RESIN_BOTTOM_ABOVE_HEAD = 0.42;
    private static final double MIN_RESIN_STRETCH = 0.08;

    private GiantResinStaffClient() {
    }

    public static @Nullable HumanoidArm getHangingArm(Player player) {
        ResinHangState hangState = player.getData(ModDataAttachments.RESIN_HANG_STATE);
        if (!hangState.active() || !player.getItemInHand(hangState.hand()).is(ModItems.GIANT_RESIN_STAFF)) {
            return null;
        }
        HumanoidArm mainArm = player.getMainArm();
        return hangState.hand() == InteractionHand.MAIN_HAND ? mainArm : mainArm.getOpposite();
    }

    @EventBusSubscriber(modid = LobsterPlus.MOD_ID, value = Dist.CLIENT)
    public static final class ModBusEvents {
        private ModBusEvents() {
        }

        @SubscribeEvent
        public static void onRegisterAdditionalModels(ModelEvent.RegisterAdditional event) {
            event.register(HANDLE_MODEL_LOC);
            event.register(RESIN_MODEL_LOC);
        }
    }

    @EventBusSubscriber(modid = LobsterPlus.MOD_ID, value = Dist.CLIENT)
    public static final class GameBusEvents {
        private GameBusEvents() {
        }

        @SubscribeEvent
        public static void onRenderHand(RenderHandEvent event) {
            LocalPlayer player = Minecraft.getInstance().player;
            if (player == null) {
                return;
            }
            ResinHangState hangState = player.getData(ModDataAttachments.RESIN_HANG_STATE);
            if (hangState.active()
                && event.getHand() == hangState.hand()
                && event.getItemStack().is(ModItems.GIANT_RESIN_STAFF)) {
                event.setCanceled(true);
            }
        }

        @SubscribeEvent
        public static void onRenderLevelStage(RenderLevelStageEvent event) {
            if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_ENTITIES) {
                return;
            }
            Minecraft mc = Minecraft.getInstance();
            ClientLevel level = mc.level;
            if (level == null) {
                return;
            }
            ModelManager modelManager = mc.getModelManager();
            BakedModel handleModel = modelManager.getModel(HANDLE_MODEL_LOC);
            BakedModel resinModel = modelManager.getModel(RESIN_MODEL_LOC);
            if (handleModel == modelManager.getMissingModel() || resinModel == modelManager.getMissingModel()) {
                return;
            }

            float partialTick = event.getPartialTick().getGameTimeDeltaPartialTick(false);
            Vec3 cameraPos = event.getCamera().getPosition();
            PoseStack poseStack = event.getPoseStack();
            MultiBufferSource.BufferSource bufferSource = mc.renderBuffers().bufferSource();
            ItemRenderer itemRenderer = mc.getItemRenderer();
            boolean renderedAny = false;

            for (AbstractClientPlayer player : level.players()) {
                ResinHangState hangState = player.getData(ModDataAttachments.RESIN_HANG_STATE);
                if (!hangState.active()) {
                    continue;
                }
                ItemStack heldStack = player.getItemInHand(hangState.hand());
                if (!heldStack.is(ModItems.GIANT_RESIN_STAFF)) {
                    continue;
                }
                BlockPos anchorPos = hangState.anchorPos();
                double playerTopY = Mth.lerp(partialTick, player.yo, player.getY()) + player.getBbHeight();
                double resinBottomWorldY = playerTopY + RESIN_BOTTOM_ABOVE_HEAD;
                double stretch = Math.max(MIN_RESIN_STRETCH, anchorPos.getY() - resinBottomWorldY);
                BlockPos samplePos = BlockPos.containing(anchorPos.getX() + 0.5, resinBottomWorldY, anchorPos.getZ() + 0.5);
                int lightAnchor = LevelRenderer.getLightColor(level, anchorPos.below());
                int lightSample = LevelRenderer.getLightColor(level, samplePos);
                int blockLight = Math.max(lightAnchor & 0xFFFF, lightSample & 0xFFFF);
                int skyLight = Math.max((lightAnchor >>> 16) & 0xFFFF, (lightSample >>> 16) & 0xFFFF);
                int light = (skyLight << 16) | blockLight;

                double centerX = anchorPos.getX() + 0.5 - cameraPos.x;
                double resinBottomY = anchorPos.getY() - stretch - cameraPos.y;
                double centerZ = anchorPos.getZ() + 0.5 - cameraPos.z;

                poseStack.pushPose();
                poseStack.translate(centerX, resinBottomY, centerZ);
                poseStack.scale(HANGING_STAFF_SCALE, (float) stretch, HANGING_STAFF_SCALE);
                poseStack.translate(-0.5, 0d, -0.5);
                itemRenderer.render(
                    heldStack,
                    ItemDisplayContext.NONE,
                    false,
                    poseStack,
                    bufferSource,
                    light,
                    OverlayTexture.NO_OVERLAY,
                    resinModel
                );
                poseStack.popPose();

                poseStack.pushPose();
                poseStack.translate(centerX, resinBottomY - HANDLE_CRADLE_TOP_OFFSET, centerZ);
                poseStack.scale(HANGING_STAFF_SCALE, HANGING_STAFF_SCALE, HANGING_STAFF_SCALE);
                poseStack.translate(-0.5, 0d, -0.5);
                itemRenderer.render(
                    heldStack,
                    ItemDisplayContext.NONE,
                    false,
                    poseStack,
                    bufferSource,
                    light,
                    OverlayTexture.NO_OVERLAY,
                    handleModel
                );
                poseStack.popPose();
                renderedAny = true;
            }

            if (renderedAny) {
                bufferSource.endBatch(RenderType.cutout());
                bufferSource.endBatch(RenderType.translucent());
            }
        }
    }
}
