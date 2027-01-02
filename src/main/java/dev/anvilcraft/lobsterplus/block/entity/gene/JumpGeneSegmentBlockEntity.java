package dev.anvilcraft.lobsterplus.block.entity.gene;

import dev.anvilcraft.lobsterplus.block.entity.GeneWeaverBlockEntity;
import dev.anvilcraft.lobsterplus.gene.GeneChain;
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
 * 基因段 - 跳转方块实体，保存同链跳转目标坐标，在转译时引导转译核心直接移至目标基因段。
 */
@NullMarked
public class JumpGeneSegmentBlockEntity extends BlockEntity {
    private static final String TAG_JUMP_TARGET = "JumpTarget";

    private @Nullable BlockPos jumpTarget;

    public JumpGeneSegmentBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    public void applyBinding(GeneBindingData binding) {
        this.jumpTarget = binding.first().map(BlockPos::immutable).orElse(null);
        this.setChanged();
    }

    public void execute(ServerLevel level, GeneWeaverBlockEntity weaver) {
        if (this.jumpTarget == null) {
            return;
        }
        if (GeneChain.isSameChain(level, this.worldPosition, this.jumpTarget)) {
            weaver.scheduleJump(this.jumpTarget);
        }
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        if (this.jumpTarget != null) {
            output.store(TAG_JUMP_TARGET, BlockPos.CODEC, this.jumpTarget);
        }
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        this.jumpTarget = input.read(TAG_JUMP_TARGET, BlockPos.CODEC).orElse(null);
    }
}
