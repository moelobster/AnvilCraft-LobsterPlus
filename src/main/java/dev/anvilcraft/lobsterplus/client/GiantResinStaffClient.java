package dev.anvilcraft.lobsterplus.client;

import com.mojang.blaze3d.vertex.PoseStack;
import dev.anvilcraft.lobsterplus.LobsterPlus;
import dev.anvilcraft.lobsterplus.attachment.ResinHangState;
import dev.anvilcraft.lobsterplus.init.ModDataAttachments;
import dev.anvilcraft.lobsterplus.init.ModItems;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.ClientAvatarEntity;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.resources.model.ModelManager;
import net.minecraft.client.resources.model.geometry.ItemQuads;
import net.minecraft.client.resources.model.geometry.QuadCollection;
import net.minecraft.core.BlockPos;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.util.Mth;
import net.minecraft.util.context.ContextKey;
import net.minecraft.world.entity.Avatar;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ExtractLevelRenderStateEvent;
import net.neoforged.neoforge.client.event.ModelEvent;
import net.neoforged.neoforge.client.event.RenderHandEvent;
import net.neoforged.neoforge.client.event.SubmitCustomGeometryEvent;
import net.neoforged.neoforge.client.model.standalone.SimpleUnbakedStandaloneModel;
import net.neoforged.neoforge.client.model.standalone.StandaloneModelKey;
import net.neoforged.neoforge.client.renderstate.AvatarRenderStateModifier;
import net.neoforged.neoforge.client.renderstate.RegisterRenderStateModifiersEvent;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

/**
 * 巨型树脂杖客户端悬挂渲染。
 * 悬挂期间在世界坐标系固定杖顶贴合锚点方块下表面中心并实时拉长树脂块段，同时在第三人称举起持杖手臂并隐藏默认旋转手持渲染。
 */
@NullMarked
public final class GiantResinStaffClient {
    public static final ContextKey<HumanoidArm> HANGING_ARM_KEY =
        new ContextKey<>(LobsterPlus.of("giant_resin_staff_hanging_arm"));
    private static final ContextKey<List<HangingStaffRenderData>> HANGING_STAFFS_KEY =
        new ContextKey<>(LobsterPlus.of("giant_resin_staff_hanging_list"));

    private static final StandaloneModelKey<QuadCollection> HANDLE_MODEL_KEY =
        new StandaloneModelKey<>(() -> LobsterPlus.of("item/giant_resin_staff_handle").toString());
    private static final StandaloneModelKey<QuadCollection> RESIN_MODEL_KEY =
        new StandaloneModelKey<>(() -> LobsterPlus.of("item/giant_resin_staff_resin").toString());

    private static final int[] EMPTY_TINTS = new int[0];
    private static final float HANGING_STAFF_SCALE = 0.36F;
    private static final double HANDLE_CRADLE_TOP_OFFSET = (13.0 / 16.0) * HANGING_STAFF_SCALE;
    private static final double RESIN_BOTTOM_ABOVE_HEAD = 0.42;
    private static final double MIN_RESIN_STRETCH = 0.08;

    private static @Nullable QuadCollection cachedHandleSource;
    private static @Nullable ItemQuads cachedHandleQuads;
    private static @Nullable QuadCollection cachedResinSource;
    private static @Nullable ItemQuads cachedResinQuads;

    private GiantResinStaffClient() {
    }

    private static ItemQuads getHandleItemQuads(QuadCollection source) {
        if (cachedHandleSource != source || cachedHandleQuads == null) {
            cachedHandleSource = source;
            cachedHandleQuads = ItemQuads.split(source.getAll());
        }
        return cachedHandleQuads;
    }

    private static ItemQuads getResinItemQuads(QuadCollection source) {
        if (cachedResinSource != source || cachedResinQuads == null) {
            cachedResinSource = source;
            cachedResinQuads = ItemQuads.split(source.getAll());
        }
        return cachedResinQuads;
    }

    public record HangingStaffRenderData(BlockPos anchorPos, double stretch, int lightCoords, boolean hasFoil) {
    }

    @EventBusSubscriber(modid = LobsterPlus.MOD_ID, value = Dist.CLIENT)
    public static final class ModBusEvents {
        private ModBusEvents() {
        }

        @SubscribeEvent
        public static void onRegisterStandaloneModels(ModelEvent.RegisterStandalone event) {
            event.register(
                HANDLE_MODEL_KEY,
                SimpleUnbakedStandaloneModel.quadCollection(LobsterPlus.of("item/giant_resin_staff_handle"))
            );
            event.register(
                RESIN_MODEL_KEY,
                SimpleUnbakedStandaloneModel.quadCollection(LobsterPlus.of("item/giant_resin_staff_resin"))
            );
        }

        @SubscribeEvent
        public static void onRegisterRenderStateModifiers(RegisterRenderStateModifiersEvent event) {
            event.registerAvatarEntityModifier(new AvatarRenderStateModifier() {
                @Override
                public <T extends Avatar & ClientAvatarEntity> void accept(T entity, AvatarRenderState renderState) {
                    if (!(entity instanceof Player player)) {
                        return;
                    }
                    ResinHangState hangState = player.getData(ModDataAttachments.RESIN_HANG_STATE);
                    if (hangState.active() && player.getItemInHand(hangState.hand()).is(ModItems.GIANT_RESIN_STAFF)) {
                        HumanoidArm arm = hangState.hand().asArm(player.getMainArm());
                        renderState.setRenderData(HANGING_ARM_KEY, arm);
                    }
                }
            });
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
        public static void onExtractLevelRenderState(ExtractLevelRenderStateEvent event) {
            ClientLevel level = event.getLevel();
            float partialTick = event.getDeltaTracker().getGameTimeDeltaPartialTick(false);
            List<HangingStaffRenderData> renderList = null;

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
                int light = LightCoordsUtil.max(
                    LightCoordsUtil.getLightCoords(level, anchorPos.below()),
                    LightCoordsUtil.getLightCoords(level, samplePos)
                );
                if (renderList == null) {
                    renderList = new ArrayList<>();
                }
                renderList.add(new HangingStaffRenderData(anchorPos, stretch, light, heldStack.hasFoil()));
            }

            if (renderList != null) {
                event.getRenderState().setRenderData(HANGING_STAFFS_KEY, renderList);
            }
        }

        @SubscribeEvent
        public static void onSubmitCustomGeometry(SubmitCustomGeometryEvent event) {
            List<HangingStaffRenderData> renderList = event.getLevelRenderState().getRenderData(HANGING_STAFFS_KEY);
            if (renderList == null || renderList.isEmpty()) {
                return;
            }
            ModelManager modelManager = Minecraft.getInstance().getModelManager();
            @Nullable QuadCollection handleCollection = modelManager.getStandaloneModel(HANDLE_MODEL_KEY);
            @Nullable QuadCollection resinCollection = modelManager.getStandaloneModel(RESIN_MODEL_KEY);
            if (handleCollection == null || resinCollection == null) {
                return;
            }
            ItemQuads handleQuads = getHandleItemQuads(handleCollection);
            ItemQuads resinQuads = getResinItemQuads(resinCollection);
            Vec3 cameraPos = event.getLevelRenderState().cameraRenderState.pos;
            PoseStack poseStack = event.getPoseStack();
            SubmitNodeCollector collector = event.getSubmitNodeCollector();

            for (HangingStaffRenderData data : renderList) {
                ItemStackRenderState.FoilType foilType = data.hasFoil()
                    ? ItemStackRenderState.FoilType.STANDARD
                    : ItemStackRenderState.FoilType.NONE;
                double centerX = data.anchorPos().getX() + 0.5 - cameraPos.x;
                double resinBottomY = data.anchorPos().getY() - data.stretch() - cameraPos.y;
                double centerZ = data.anchorPos().getZ() + 0.5 - cameraPos.z;

                poseStack.pushPose();
                poseStack.translate(centerX, resinBottomY, centerZ);
                poseStack.scale(HANGING_STAFF_SCALE, (float) data.stretch(), HANGING_STAFF_SCALE);
                poseStack.translate(-0.5, 0.0, -0.5);
                collector.submitItem(
                    poseStack,
                    ItemDisplayContext.NONE,
                    data.lightCoords(),
                    OverlayTexture.NO_OVERLAY,
                    0,
                    EMPTY_TINTS,
                    resinQuads,
                    foilType
                );
                poseStack.popPose();

                poseStack.pushPose();
                poseStack.translate(centerX, resinBottomY - HANDLE_CRADLE_TOP_OFFSET, centerZ);
                poseStack.scale(HANGING_STAFF_SCALE, HANGING_STAFF_SCALE, HANGING_STAFF_SCALE);
                poseStack.translate(-0.5, 0.0, -0.5);
                collector.submitItem(
                    poseStack,
                    ItemDisplayContext.NONE,
                    data.lightCoords(),
                    OverlayTexture.NO_OVERLAY,
                    0,
                    EMPTY_TINTS,
                    handleQuads,
                    foilType
                );
                poseStack.popPose();
            }
        }
    }
}
