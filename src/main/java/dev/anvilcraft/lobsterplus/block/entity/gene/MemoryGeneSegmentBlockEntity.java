package dev.anvilcraft.lobsterplus.block.entity.gene;

import dev.anvilcraft.lobsterplus.gene.GeneValue;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.TagValueOutput;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.jspecify.annotations.NullMarked;

/**
 * 基因段 - 记忆方块实体，存储链上命名记忆（1 个浮点数与 1 个物品信息，默认 0 与空）并向客户端同步名称。
 */
@NullMarked
public class MemoryGeneSegmentBlockEntity extends BlockEntity implements GeneValueReadable, GeneValueWritable {
    private static final String TAG_NAME = "MemoryName";
    private static final String TAG_ACTIVATED = "Activated";
    private static final String TAG_VALUE_KIND = "ValueKind";
    private static final String TAG_NUMBER = "NumberValue";
    private static final String TAG_ITEM = "ItemValue";

    private String memoryName = "基因记忆0";
    private boolean activated;
    private GeneValue.Kind valueKind = GeneValue.Kind.NUMBER;
    private double numberValue;
    private ItemStack itemValue = ItemStack.EMPTY;

    public MemoryGeneSegmentBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    public String getMemoryName() {
        return this.memoryName;
    }

    public void setMemoryName(String name) {
        this.memoryName = name;
        this.setChanged();
        this.sendUpdate();
    }

    public boolean isActivated() {
        return this.activated;
    }

    /**
     * 被转译核心经过时激活记忆；已激活记忆保留原有数值与物品，支持循环累加。
     */
    public void activate() {
        if (!this.activated) {
            this.activated = true;
            this.setChanged();
        }
    }

    @Override
    public GeneValue readGeneValue() {
        if (this.valueKind == GeneValue.Kind.ITEM && !this.itemValue.isEmpty()) {
            return GeneValue.ofItem(this.itemValue);
        }
        return GeneValue.ofNumber(this.numberValue);
    }

    @Override
    public void writeGeneValue(GeneValue value) {
        this.activated = true;
        if (value.kind() == GeneValue.Kind.ITEM && !value.item().isEmpty()) {
            this.valueKind = GeneValue.Kind.ITEM;
            this.numberValue = 0d;
            this.itemValue = value.asItemOrEmpty();
        } else {
            this.valueKind = GeneValue.Kind.NUMBER;
            this.numberValue = value.asNumberOrZero();
            this.itemValue = ItemStack.EMPTY;
        }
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
        output.putString(TAG_NAME, this.memoryName);
        output.putBoolean(TAG_ACTIVATED, this.activated);
        output.putString(TAG_VALUE_KIND, this.valueKind.name());
        output.putDouble(TAG_NUMBER, this.numberValue);
        if (!this.itemValue.isEmpty()) {
            output.store(TAG_ITEM, ItemStack.CODEC, this.itemValue);
        }
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        this.memoryName = input.getStringOr(TAG_NAME, "基因记忆0");
        this.activated = input.getBooleanOr(TAG_ACTIVATED, false);
        String kindName = input.getStringOr(TAG_VALUE_KIND, GeneValue.Kind.NUMBER.name());
        this.valueKind = GeneValue.Kind.ITEM.name().equals(kindName)
            ? GeneValue.Kind.ITEM
            : GeneValue.Kind.NUMBER;
        double loaded = input.getDoubleOr(TAG_NUMBER, 0d);
        this.numberValue = Double.isFinite(loaded) ? loaded : 0d;
        this.itemValue = input.read(TAG_ITEM, ItemStack.CODEC).orElse(ItemStack.EMPTY);
        if (this.valueKind == GeneValue.Kind.ITEM && this.itemValue.isEmpty()) {
            this.valueKind = GeneValue.Kind.NUMBER;
        }
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        TagValueOutput output = TagValueOutput.createWithContext(ProblemReporter.DISCARDING, registries);
        output.putString(TAG_NAME, this.memoryName);
        return output.buildResult();
    }

    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }
}
