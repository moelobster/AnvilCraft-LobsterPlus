package dev.anvilcraft.lobsterplus.block.entity.gene;

import dev.anvilcraft.lobsterplus.gene.GeneChain;
import dev.anvilcraft.lobsterplus.gene.GeneValue;
import dev.anvilcraft.lobsterplus.item.component.GeneBindingData;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;

/**
 * 基因段 - 修正方块实体，保存同链读取目标与修正目标坐标，在转译时完成读取并写入。
 */
@NullMarked
public class ModifyGeneSegmentBlockEntity extends BlockEntity {
    private static final String TAG_READ_TARGET = "ReadTarget";
    private static final String TAG_WRITE_TARGET = "WriteTarget";

    private @Nullable BlockPos readTarget;
    private @Nullable BlockPos writeTarget;

    public ModifyGeneSegmentBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    public void applyBinding(GeneBindingData binding) {
        this.readTarget = binding.first().map(BlockPos::immutable).orElse(null);
        this.writeTarget = binding.second().map(BlockPos::immutable).orElse(null);
        this.setChanged();
    }

    public void execute(ServerLevel level) {
        if (this.writeTarget == null || !GeneChain.isSameChain(level, this.worldPosition, this.writeTarget)) {
            return;
        }
        if (!(level.getBlockEntity(this.writeTarget) instanceof GeneValueWritable writable)) {
            return;
        }
        GeneValue value = GeneValue.ZERO;
        if (this.readTarget != null
            && GeneChain.isSameChain(level, this.worldPosition, this.readTarget)
            && level.getBlockEntity(this.readTarget) instanceof GeneValueReadable readable) {
            value = readable.readGeneValue();
        }
        writable.writeGeneValue(value);
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        if (this.readTarget != null) {
            output.store(TAG_READ_TARGET, BlockPos.CODEC, this.readTarget);
        }
        if (this.writeTarget != null) {
            output.store(TAG_WRITE_TARGET, BlockPos.CODEC, this.writeTarget);
        }
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        this.readTarget = input.read(TAG_READ_TARGET, BlockPos.CODEC).orElse(null);
        this.writeTarget = input.read(TAG_WRITE_TARGET, BlockPos.CODEC).orElse(null);
    }
}
