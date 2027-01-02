package dev.anvilcraft.lobsterplus.client;

import com.mojang.math.Transformation;
import dev.anvilcraft.lobsterplus.LobsterPlus;
import dev.anvilcraft.lobsterplus.attachment.BlockModelProperties;
import dev.anvilcraft.lobsterplus.attachment.InductionLightExtensionMode;
import dev.dubhe.anvilcraft.block.InductionLightBlock;
import dev.dubhe.anvilcraft.init.block.ModBlocks;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.BlockModelShaper;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.BlockModelRotation;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.ChunkRenderTypeSet;
import net.neoforged.neoforge.client.event.ModelEvent;
import net.neoforged.neoforge.client.model.BakedModelWrapper;
import net.neoforged.neoforge.client.model.IQuadTransformer;
import net.neoforged.neoforge.client.model.QuadTransformers;
import net.neoforged.neoforge.client.model.data.ModelData;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/**
 * 客户端方块动态模型管线：
 * 1. 为被糊虾滑的阳光探测器叠加顶面虾滑覆层模型。
 * 2. 为处于白/米黄/深蓝扩展模式的电感灯替换对应颜色与轴向的已烘焙模型，过载时自动回退原版。
 */
@NullMarked
@EventBusSubscriber(modid = LobsterPlus.MOD_ID, value = Dist.CLIENT)
public final class LobsterPlusBlockModels {
    private static final ModelResourceLocation DAYLIGHT_DETECTOR_OVERLAY_LOC =
        ModelResourceLocation.standalone(LobsterPlus.of("block/daylight_detector_shrimp_paste_overlay"));

    private static final Map<InductionLightExtensionMode, ModeModelIds> INDUCTION_LIGHT_IDS =
        createInductionLightIds();

    private LobsterPlusBlockModels() {
    }

    private static Map<InductionLightExtensionMode, ModeModelIds> createInductionLightIds() {
        Map<InductionLightExtensionMode, ModeModelIds> map = new EnumMap<>(InductionLightExtensionMode.class);
        map.put(
            InductionLightExtensionMode.ANIMAL_BREEDING,
            ModeModelIds.create("block/induction_light_white")
        );
        map.put(
            InductionLightExtensionMode.ANIMAL_MATURING,
            ModeModelIds.create("block/induction_light_beige")
        );
        map.put(
            InductionLightExtensionMode.FIRE_EXTINGUISHING,
            ModeModelIds.create("block/induction_light_dark_blue")
        );
        return map;
    }

    private static BlockModelRotation rotationForAxis(Direction.Axis axis) {
        return switch (axis) {
            case Y -> BlockModelRotation.X0_Y0;
            case Z -> BlockModelRotation.X270_Y0;
            case X -> BlockModelRotation.X270_Y90;
        };
    }

    @SubscribeEvent
    public static void onRegisterAdditionalModels(ModelEvent.RegisterAdditional event) {
        event.register(DAYLIGHT_DETECTOR_OVERLAY_LOC);
        for (ModeModelIds ids : INDUCTION_LIGHT_IDS.values()) {
            event.register(ModelResourceLocation.standalone(ids.litModelId()));
            event.register(ModelResourceLocation.standalone(ids.offModelId()));
        }
    }

    @SubscribeEvent
    public static void onModifyBakingResult(ModelEvent.ModifyBakingResult event) {
        Map<ModelResourceLocation, BakedModel> models = event.getModels();

        @Nullable BakedModel overlayModel = models.get(DAYLIGHT_DETECTOR_OVERLAY_LOC);
        if (overlayModel != null) {
            for (BlockState state : Blocks.DAYLIGHT_DETECTOR.getStateDefinition().getPossibleStates()) {
                ModelResourceLocation loc = BlockModelShaper.stateToModelLocation(state);
                models.computeIfPresent(
                    loc,
                    (ignored, baseModel) -> new DaylightDetectorOverlayModel(baseModel, overlayModel)
                );
            }
        }

        Map<InductionLightExtensionMode, BakedModeModels> bakedModeMap =
            new EnumMap<>(InductionLightExtensionMode.class);
        for (Map.Entry<InductionLightExtensionMode, ModeModelIds> entry : INDUCTION_LIGHT_IDS.entrySet()) {
            bakedModeMap.put(entry.getKey(), entry.getValue().resolve(models));
        }
        for (BlockState state : ModBlocks.INDUCTION_LIGHT.get().getStateDefinition().getPossibleStates()) {
            ModelResourceLocation loc = BlockModelShaper.stateToModelLocation(state);
            models.computeIfPresent(
                loc,
                (ignored, baseModel) -> new InductionLightOverrideModel(baseModel, bakedModeMap)
            );
        }
    }

    private record ModeModelIds(ResourceLocation litModelId, ResourceLocation offModelId) {
        private static ModeModelIds create(String basePath) {
            return new ModeModelIds(LobsterPlus.of(basePath), LobsterPlus.of(basePath + "_off"));
        }

        private BakedModeModels resolve(Map<ModelResourceLocation, BakedModel> models) {
            Map<Direction.Axis, BakedModel> lit = new EnumMap<>(Direction.Axis.class);
            Map<Direction.Axis, BakedModel> off = new EnumMap<>(Direction.Axis.class);
            @Nullable BakedModel litBase = models.get(ModelResourceLocation.standalone(this.litModelId));
            @Nullable BakedModel offBase = models.get(ModelResourceLocation.standalone(this.offModelId));
            for (Direction.Axis axis : Direction.Axis.values()) {
                BlockModelRotation rot = rotationForAxis(axis);
                if (litBase != null) {
                    lit.put(axis, axis == Direction.Axis.Y ? litBase : new RotatedBakedModel(litBase, rot));
                }
                if (offBase != null) {
                    off.put(axis, axis == Direction.Axis.Y ? offBase : new RotatedBakedModel(offBase, rot));
                }
            }
            return new BakedModeModels(lit, off);
        }
    }

    private record BakedModeModels(
        Map<Direction.Axis, BakedModel> lit,
        Map<Direction.Axis, BakedModel> off
    ) {
        private @Nullable BakedModel get(boolean powered, Direction.Axis axis) {
            return (powered ? this.off : this.lit).get(axis);
        }
    }

    private static final class RotatedBakedModel extends BakedModelWrapper<BakedModel> {
        private final IQuadTransformer transformer;
        private final Transformation inverse;

        private RotatedBakedModel(BakedModel base, BlockModelRotation rotation) {
            super(base);
            Transformation centered = rotation.getRotation().blockCenterToCorner();
            this.transformer = QuadTransformers.applying(centered);
            this.inverse = rotation.getRotation().inverse();
        }

        @Override
        public List<BakedQuad> getQuads(
            @Nullable BlockState state,
            @Nullable Direction side,
            RandomSource rand,
            ModelData extraData,
            @Nullable RenderType renderType
        ) {
            @Nullable Direction originalSide = side == null ? null : this.inverse.rotateTransform(side);
            List<BakedQuad> baseQuads = super.getQuads(state, originalSide, rand, extraData, renderType);
            if (baseQuads.isEmpty()) {
                return baseQuads;
            }
            return this.transformer.process(baseQuads);
        }
    }

    private static final class DaylightDetectorOverlayModel extends BakedModelWrapper<BakedModel> {
        private final BakedModel overlay;

        private DaylightDetectorOverlayModel(BakedModel originalModel, BakedModel overlay) {
            super(originalModel);
            this.overlay = overlay;
        }

        private static boolean isSmeared(ModelData data) {
            return Boolean.TRUE.equals(data.get(BlockModelProperties.DAYLIGHT_DETECTOR_SMEARED));
        }

        @Override
        public List<BakedQuad> getQuads(
            @Nullable BlockState state,
            @Nullable Direction side,
            RandomSource rand,
            ModelData extraData,
            @Nullable RenderType renderType
        ) {
            List<BakedQuad> base = super.getQuads(state, side, rand, extraData, renderType);
            if (!isSmeared(extraData)) {
                return base;
            }
            List<BakedQuad> overlayQuads = this.overlay.getQuads(state, side, rand, ModelData.EMPTY, renderType);
            if (overlayQuads.isEmpty()) {
                return base;
            }
            List<BakedQuad> merged = new ArrayList<>(base.size() + overlayQuads.size());
            merged.addAll(base);
            merged.addAll(overlayQuads);
            return merged;
        }

        @Override
        public ChunkRenderTypeSet getRenderTypes(BlockState state, RandomSource rand, ModelData data) {
            ChunkRenderTypeSet base = super.getRenderTypes(state, rand, data);
            if (!isSmeared(data)) {
                return base;
            }
            return ChunkRenderTypeSet.union(base, this.overlay.getRenderTypes(state, rand, ModelData.EMPTY));
        }
    }

    private static final class InductionLightOverrideModel extends BakedModelWrapper<BakedModel> {
        private final Map<InductionLightExtensionMode, BakedModeModels> modeModels;

        private InductionLightOverrideModel(
            BakedModel originalModel,
            Map<InductionLightExtensionMode, BakedModeModels> modeModels
        ) {
            super(originalModel);
            this.modeModels = modeModels;
        }

        private BakedModel resolveModel(@Nullable BlockState state, ModelData data) {
            if (state == null || state.getValue(InductionLightBlock.OVERLOAD)) {
                return this.originalModel;
            }
            @Nullable InductionLightExtensionMode mode = data.get(BlockModelProperties.INDUCTION_LIGHT_MODE);
            if (mode == null || mode == InductionLightExtensionMode.NONE) {
                return this.originalModel;
            }
            @Nullable BakedModeModels variants = this.modeModels.get(mode);
            if (variants == null) {
                return this.originalModel;
            }
            @Nullable BakedModel replacement = variants.get(
                state.getValue(InductionLightBlock.POWERED),
                state.getValue(InductionLightBlock.AXIS)
            );
            return replacement != null ? replacement : this.originalModel;
        }

        @Override
        public List<BakedQuad> getQuads(
            @Nullable BlockState state,
            @Nullable Direction side,
            RandomSource rand,
            ModelData extraData,
            @Nullable RenderType renderType
        ) {
            return this.resolveModel(state, extraData).getQuads(state, side, rand, extraData, renderType);
        }

        @Override
        public TextureAtlasSprite getParticleIcon(ModelData data) {
            @Nullable InductionLightExtensionMode mode = data.get(BlockModelProperties.INDUCTION_LIGHT_MODE);
            if (mode != null && mode != InductionLightExtensionMode.NONE) {
                @Nullable BakedModeModels variants = this.modeModels.get(mode);
                if (variants != null) {
                    @Nullable BakedModel replacement = variants.get(false, Direction.Axis.Y);
                    if (replacement != null) {
                        return replacement.getParticleIcon(data);
                    }
                }
            }
            return super.getParticleIcon(data);
        }

        @Override
        public ChunkRenderTypeSet getRenderTypes(BlockState state, RandomSource rand, ModelData data) {
            return this.resolveModel(state, data).getRenderTypes(state, rand, data);
        }
    }
}
