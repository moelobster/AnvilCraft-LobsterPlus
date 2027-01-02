package dev.anvilcraft.lobsterplus.attachment;

import net.neoforged.neoforge.client.model.data.ModelProperty;
import org.jspecify.annotations.NullMarked;

/**
 * 供 BlockEntity#getModelData 与客户端 DelegateBlockStateModel 共享的模型数据属性键。
 */
@NullMarked
public final class BlockModelProperties {
    public static final ModelProperty<Boolean> DAYLIGHT_DETECTOR_SMEARED = new ModelProperty<>();
    public static final ModelProperty<InductionLightExtensionMode> INDUCTION_LIGHT_MODE = new ModelProperty<>();

    private BlockModelProperties() {
    }
}
