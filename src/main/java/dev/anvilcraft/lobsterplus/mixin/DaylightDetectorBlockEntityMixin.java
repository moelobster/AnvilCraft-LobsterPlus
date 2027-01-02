package dev.anvilcraft.lobsterplus.mixin;

import dev.anvilcraft.lobsterplus.attachment.BlockModelProperties;
import dev.anvilcraft.lobsterplus.init.ModDataAttachments;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.entity.DaylightDetectorBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.client.model.data.ModelData;
import org.jspecify.annotations.NullMarked;
import org.spongepowered.asm.mixin.Mixin;

@NullMarked
@Mixin(DaylightDetectorBlockEntity.class)
public abstract class DaylightDetectorBlockEntityMixin extends BlockEntity {
    protected DaylightDetectorBlockEntityMixin(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    public ModelData getModelData() {
        DaylightDetectorBlockEntity thiz = (DaylightDetectorBlockEntity) (Object) this;
        if (thiz.hasData(ModDataAttachments.DAYLIGHT_DETECTOR_SMEARED)
            && thiz.getData(ModDataAttachments.DAYLIGHT_DETECTOR_SMEARED)) {
            return ModelData.of(BlockModelProperties.DAYLIGHT_DETECTOR_SMEARED, Boolean.TRUE);
        }
        return super.getModelData();
    }
}
