package dev.anvilcraft.lobsterplus.client;

import com.mojang.math.Quadrant;
import dev.anvilcraft.lobsterplus.LobsterPlus;
import dev.anvilcraft.lobsterplus.attachment.BlockModelProperties;
import dev.anvilcraft.lobsterplus.attachment.InductionLightExtensionMode;
import dev.dubhe.anvilcraft.block.power.consumer.InductionLightBlock;
import dev.dubhe.anvilcraft.init.block.ModBlocks;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.client.renderer.block.dispatch.BlockModelRotation;
import net.minecraft.client.renderer.block.dispatch.BlockStateModel;
import net.minecraft.client.renderer.block.dispatch.BlockStateModelPart;
import net.minecraft.client.renderer.block.dispatch.ModelState;
import net.minecraft.client.resources.model.geometry.BakedQuad;
import net.minecraft.client.resources.model.sprite.Material;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.Identifier;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ModelEvent;
import net.neoforged.neoforge.client.model.DelegateBlockStateModel;
import net.neoforged.neoforge.client.model.standalone.SimpleUnbakedStandaloneModel;
import net.neoforged.neoforge.client.model.standalone.StandaloneModelKey;
import net.neoforged.neoforge.client.model.standalone.StandaloneModelLoader;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;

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
    private static final StandaloneModelKey<BlockStateModel> DAYLIGHT_DETECTOR_OVERLAY_KEY =
        new StandaloneModelKey<>(() -> LobsterPlus.of("block/daylight_detector_shrimp_paste_overlay").toString());

    private static final Map<InductionLightExtensionMode, ModeModelKeys> INDUCTION_LIGHT_KEYS =
        createInductionLightKeys();

    private LobsterPlusBlockModels() {
    }

    private static Map<InductionLightExtensionMode, ModeModelKeys> createInductionLightKeys() {
        Map<InductionLightExtensionMode, ModeModelKeys> map = new EnumMap<>(InductionLightExtensionMode.class);
        map.put(
            InductionLightExtensionMode.ANIMAL_BREEDING,
            ModeModelKeys.create("block/induction_light_white")
        );
        map.put(
            InductionLightExtensionMode.ANIMAL_MATURING,
            ModeModelKeys.create("block/induction_light_beige")
        );
        map.put(
            InductionLightExtensionMode.FIRE_EXTINGUISHING,
            ModeModelKeys.create("block/induction_light_dark_blue")
        );
        return map;
    }

    private static ModelState rotationForAxis(Direction.Axis axis) {
        return switch (axis) {
            case Y -> BlockModelRotation.IDENTITY;
            case Z -> BlockModelRotation.get(Quadrant.fromXYZAngles(Quadrant.R270, Quadrant.R0, Quadrant.R0));
            case X -> BlockModelRotation.get(Quadrant.fromXYZAngles(Quadrant.R270, Quadrant.R90, Quadrant.R0));
        };
    }

    @SubscribeEvent
    public static void onRegisterStandaloneModels(ModelEvent.RegisterStandalone event) {
        event.register(
            DAYLIGHT_DETECTOR_OVERLAY_KEY,
            SimpleUnbakedStandaloneModel.blockStateModel(
                LobsterPlus.of("block/daylight_detector_shrimp_paste_overlay")
            )
        );
        for (ModeModelKeys keys : INDUCTION_LIGHT_KEYS.values()) {
            keys.registerAll(event);
        }
    }

    @SubscribeEvent
    public static void onModifyBakingResult(ModelEvent.ModifyBakingResult event) {
        Map<BlockState, BlockStateModel> blockModels = event.getBakingResult().blockStateModels();
        StandaloneModelLoader.BakedModels standaloneModels = event.getBakingResult().standaloneModels();

        @Nullable BlockStateModel overlayModel = standaloneModels.get(DAYLIGHT_DETECTOR_OVERLAY_KEY);
        if (overlayModel != null) {
            for (BlockState state : Blocks.DAYLIGHT_DETECTOR.getStateDefinition().getPossibleStates()) {
                blockModels.computeIfPresent(
                    state,
                    (ignored, baseModel) -> new DaylightDetectorOverlayModel(baseModel, overlayModel)
                );
            }
        }

        Map<InductionLightExtensionMode, BakedModeModels> bakedModeMap =
            new EnumMap<>(InductionLightExtensionMode.class);
        for (Map.Entry<InductionLightExtensionMode, ModeModelKeys> entry : INDUCTION_LIGHT_KEYS.entrySet()) {
            bakedModeMap.put(entry.getKey(), entry.getValue().resolve(standaloneModels));
        }
        for (BlockState state : ModBlocks.INDUCTION_LIGHT.get().getStateDefinition().getPossibleStates()) {
            blockModels.computeIfPresent(
                state,
                (ignored, baseModel) -> new InductionLightOverrideModel(baseModel, bakedModeMap)
            );
        }
    }

    private record ModeModelKeys(
        Identifier litModelId,
        Identifier offModelId,
        Map<Direction.Axis, StandaloneModelKey<BlockStateModel>> litKeys,
        Map<Direction.Axis, StandaloneModelKey<BlockStateModel>> offKeys
    ) {
        private static ModeModelKeys create(String basePath) {
            Identifier litId = LobsterPlus.of(basePath);
            Identifier offId = LobsterPlus.of(basePath + "_off");
            Map<Direction.Axis, StandaloneModelKey<BlockStateModel>> lit = new EnumMap<>(Direction.Axis.class);
            Map<Direction.Axis, StandaloneModelKey<BlockStateModel>> off = new EnumMap<>(Direction.Axis.class);
            for (Direction.Axis axis : Direction.Axis.values()) {
                String axisSuffix = "_" + axis.getName();
                lit.put(axis, new StandaloneModelKey<>(() -> litId + axisSuffix));
                off.put(axis, new StandaloneModelKey<>(() -> offId + axisSuffix));
            }
            return new ModeModelKeys(litId, offId, lit, off);
        }

        private void registerAll(ModelEvent.RegisterStandalone event) {
            for (Direction.Axis axis : Direction.Axis.values()) {
                ModelState rotation = rotationForAxis(axis);
                StandaloneModelKey<BlockStateModel> litKey = this.litKeys.get(axis);
                StandaloneModelKey<BlockStateModel> offKey = this.offKeys.get(axis);
                if (litKey != null) {
                    event.register(litKey, SimpleUnbakedStandaloneModel.blockStateModel(this.litModelId, rotation));
                }
                if (offKey != null) {
                    event.register(offKey, SimpleUnbakedStandaloneModel.blockStateModel(this.offModelId, rotation));
                }
            }
        }

        private BakedModeModels resolve(StandaloneModelLoader.BakedModels standaloneModels) {
            Map<Direction.Axis, BlockStateModel> lit = new EnumMap<>(Direction.Axis.class);
            Map<Direction.Axis, BlockStateModel> off = new EnumMap<>(Direction.Axis.class);
            for (Direction.Axis axis : Direction.Axis.values()) {
                StandaloneModelKey<BlockStateModel> litKey = this.litKeys.get(axis);
                if (litKey != null) {
                    @Nullable BlockStateModel model = standaloneModels.get(litKey);
                    if (model != null) {
                        lit.put(axis, model);
                    }
                }
                StandaloneModelKey<BlockStateModel> offKey = this.offKeys.get(axis);
                if (offKey != null) {
                    @Nullable BlockStateModel model = standaloneModels.get(offKey);
                    if (model != null) {
                        off.put(axis, model);
                    }
                }
            }
            return new BakedModeModels(lit, off);
        }
    }

    private record BakedModeModels(
        Map<Direction.Axis, BlockStateModel> lit,
        Map<Direction.Axis, BlockStateModel> off
    ) {
        private @Nullable BlockStateModel get(boolean powered, Direction.Axis axis) {
            return (powered ? this.off : this.lit).get(axis);
        }
    }

    private static final class DaylightDetectorOverlayModel extends DelegateBlockStateModel {
        private final BlockStateModel overlay;

        private DaylightDetectorOverlayModel(BlockStateModel delegate, BlockStateModel overlay) {
            super(delegate);
            this.overlay = overlay;
        }

        private static boolean isSmeared(BlockAndTintGetter level, BlockPos pos) {
            return Boolean.TRUE.equals(level.getModelData(pos).get(BlockModelProperties.DAYLIGHT_DETECTOR_SMEARED));
        }

        @Override
        public void collectParts(
            BlockAndTintGetter level,
            BlockPos pos,
            BlockState state,
            RandomSource random,
            List<BlockStateModelPart> parts
        ) {
            super.collectParts(level, pos, state, random, parts);
            if (isSmeared(level, pos)) {
                this.overlay.collectParts(level, pos, state, random, parts);
            }
        }

        @Override
        @BakedQuad.MaterialFlags
        public int materialFlags(BlockAndTintGetter level, BlockPos pos, BlockState state) {
            int baseFlags = super.materialFlags(level, pos, state);
            if (isSmeared(level, pos)) {
                return baseFlags | this.overlay.materialFlags(level, pos, state);
            }
            return baseFlags;
        }
    }

    private static final class InductionLightOverrideModel extends DelegateBlockStateModel {
        private final Map<InductionLightExtensionMode, BakedModeModels> modeModels;

        private InductionLightOverrideModel(
            BlockStateModel delegate,
            Map<InductionLightExtensionMode, BakedModeModels> modeModels
        ) {
            super(delegate);
            this.modeModels = modeModels;
        }

        private BlockStateModel resolveModel(BlockAndTintGetter level, BlockPos pos, BlockState state) {
            if (state.getValue(InductionLightBlock.OVERLOAD)) {
                return this.delegate;
            }
            @Nullable InductionLightExtensionMode mode =
                level.getModelData(pos).get(BlockModelProperties.INDUCTION_LIGHT_MODE);
            if (mode == null || mode == InductionLightExtensionMode.NONE) {
                return this.delegate;
            }
            @Nullable BakedModeModels variants = this.modeModels.get(mode);
            if (variants == null) {
                return this.delegate;
            }
            @Nullable BlockStateModel replacement = variants.get(
                state.getValue(InductionLightBlock.POWERED),
                state.getValue(InductionLightBlock.AXIS)
            );
            return replacement != null ? replacement : this.delegate;
        }

        @Override
        public void collectParts(
            BlockAndTintGetter level,
            BlockPos pos,
            BlockState state,
            RandomSource random,
            List<BlockStateModelPart> parts
        ) {
            this.resolveModel(level, pos, state).collectParts(level, pos, state, random, parts);
        }

        @Override
        public Material.Baked particleMaterial(BlockAndTintGetter level, BlockPos pos, BlockState state) {
            return this.resolveModel(level, pos, state).particleMaterial(level, pos, state);
        }

        @Override
        @BakedQuad.MaterialFlags
        public int materialFlags(BlockAndTintGetter level, BlockPos pos, BlockState state) {
            return this.resolveModel(level, pos, state).materialFlags(level, pos, state);
        }
    }
}
