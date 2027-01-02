package dev.anvilcraft.lobsterplus.block.entity.gene;

import dev.anvilcraft.lobsterplus.gene.GeneChain;
import dev.anvilcraft.lobsterplus.gene.GeneValue;
import dev.anvilcraft.lobsterplus.gene.WetwareOperator;
import dev.anvilcraft.lobsterplus.item.component.GeneBindingData;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderGetter;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.TagValueOutput;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;

/**
 * 基因段 - 湿件核心方块实体，保存 1 至 2 个有序读取目标、当前运算符与浮点计算结果。
 */
@NullMarked
public class WetwareCoreGeneSegmentBlockEntity extends BlockEntity implements GeneValueReadable, GeneValueWritable {
    private static final String TAG_FIRST_TARGET = "FirstTarget";
    private static final String TAG_SECOND_TARGET = "SecondTarget";
    private static final String TAG_OPERATOR = "Operator";
    private static final String TAG_STORED_VALUE = "StoredValue";

    private @Nullable BlockPos firstTarget;
    private @Nullable BlockPos secondTarget;
    private WetwareOperator operator = WetwareOperator.FACTORIAL;
    private double storedValue;

    public WetwareCoreGeneSegmentBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    public WetwareOperator getOperator() {
        return this.operator;
    }

    public int getBindingCount() {
        int count = 0;
        if (this.firstTarget != null) {
            count++;
        }
        if (this.secondTarget != null) {
            count++;
        }
        return count;
    }

    public void applyBinding(GeneBindingData binding) {
        this.firstTarget = binding.first().map(BlockPos::immutable).orElse(null);
        this.secondTarget = binding.second().map(BlockPos::immutable).orElse(null);
        this.operator = WetwareOperator.defaultForBindings(this.getBindingCount());
        this.setChanged();
        this.sendUpdate();
    }

    public WetwareOperator cycleOperator() {
        this.operator = this.operator.next(this.getBindingCount());
        this.setChanged();
        this.sendUpdate();
        return this.operator;
    }

    public void execute(ServerLevel level) {
        int bindings = this.getBindingCount();
        if (bindings == 0) {
            this.storedValue = 0d;
            this.setChanged();
            return;
        }
        double first = this.readSameChainNumber(level, this.firstTarget);
        double second = bindings >= 2 ? this.readSameChainNumber(level, this.secondTarget) : 0d;
        this.storedValue = this.operator.evaluate(first, second);
        this.setChanged();
    }

    private double readSameChainNumber(ServerLevel level, @Nullable BlockPos targetPos) {
        if (targetPos == null || !GeneChain.isSameChain(level, this.worldPosition, targetPos)) {
            return 0d;
        }
        if (level.getBlockEntity(targetPos) instanceof GeneValueReadable readable) {
            return readable.readGeneValue().asNumberOrZero();
        }
        return 0d;
    }

    @Override
    public GeneValue readGeneValue() {
        return GeneValue.ofNumber(this.storedValue);
    }

    @Override
    public void writeGeneValue(GeneValue value) {
        this.storedValue = value.asNumberOrZero();
        this.setChanged();
    }

    private void sendUpdate() {
        if (this.level == null || this.level.isClientSide()) {
            return;
        }
        this.level.sendBlockUpdated(
            this.worldPosition,
            this.getBlockState(),
            this.getBlockState(),
            Block.UPDATE_CLIENTS
        );
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        if (this.firstTarget != null) {
            output.store(TAG_FIRST_TARGET, BlockPos.CODEC, this.firstTarget);
        }
        if (this.secondTarget != null) {
            output.store(TAG_SECOND_TARGET, BlockPos.CODEC, this.secondTarget);
        }
        output.store(TAG_OPERATOR, WetwareOperator.CODEC, this.operator);
        output.putDouble(TAG_STORED_VALUE, this.storedValue);
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        this.firstTarget = input.read(TAG_FIRST_TARGET, BlockPos.CODEC).orElse(null);
        this.secondTarget = input.read(TAG_SECOND_TARGET, BlockPos.CODEC).orElse(null);
        this.operator = input.read(TAG_OPERATOR, WetwareOperator.CODEC)
            .orElseGet(() -> WetwareOperator.defaultForBindings(this.getBindingCount()));
        double loaded = input.getDoubleOr(TAG_STORED_VALUE, 0d);
        this.storedValue = Double.isFinite(loaded) ? loaded : 0d;
    }

    @Override
    public CompoundTag getUpdateTag(HolderGetter.Provider registries) {
        TagValueOutput output = TagValueOutput.createWithContext(ProblemReporter.DISCARDING, registries);
        output.store(TAG_OPERATOR, WetwareOperator.CODEC, this.operator);
        return output.buildResult();
    }

    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }
}
