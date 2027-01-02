package dev.anvilcraft.lobsterplus.block.entity.gene;

import dev.anvilcraft.lobsterplus.gene.GeneChain;
import dev.anvilcraft.lobsterplus.gene.GeneValue;
import dev.anvilcraft.lobsterplus.item.component.GeneBindingData;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;

/**
 * 基因段 - 转运方块实体，保存同链起止营养段坐标与可选物品过滤模板，每次转译搬运 1 个匹配物品。
 */
@NullMarked
public class TransportGeneSegmentBlockEntity extends BlockEntity implements GeneValueWritable {
    private static final String TAG_SOURCE_POS = "SourcePos";
    private static final String TAG_DEST_POS = "DestPos";
    private static final String TAG_FILTER_ITEM = "FilterItem";

    private @Nullable BlockPos sourcePos;
    private @Nullable BlockPos destPos;
    private ItemStack filterItem = ItemStack.EMPTY;

    public TransportGeneSegmentBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    public void applyBinding(GeneBindingData binding) {
        this.sourcePos = binding.first().map(BlockPos::immutable).orElse(null);
        this.destPos = binding.second().map(BlockPos::immutable).orElse(null);
        this.setChanged();
    }

    @Override
    public void writeGeneValue(GeneValue value) {
        this.filterItem = value.asItemOrEmpty();
        this.setChanged();
    }

    public void execute(ServerLevel level) {
        if (this.sourcePos == null || this.destPos == null || this.sourcePos.equals(this.destPos)) {
            return;
        }
        if (!GeneChain.isSameChain(level, this.worldPosition, this.sourcePos)
            || !GeneChain.isSameChain(level, this.worldPosition, this.destPos)) {
            return;
        }
        if (!(level.getBlockEntity(this.sourcePos) instanceof NutritionGeneSegmentBlockEntity source)) {
            return;
        }
        if (!(level.getBlockEntity(this.destPos) instanceof NutritionGeneSegmentBlockEntity dest)) {
            return;
        }

        int size = source.getContainerSize();
        for (int slot = 0; slot < size; slot++) {
            ItemStack candidate = source.getItem(slot);
            if (candidate.isEmpty()) {
                continue;
            }
            if (!this.filterItem.isEmpty() && !ItemStack.isSameItemSameComponents(candidate, this.filterItem)) {
                continue;
            }
            ItemStack single = candidate.copyWithCount(1);
            if (!dest.canAcceptSingle(single)) {
                continue;
            }
            ItemStack remaining = dest.insertStack(single);
            if (remaining.isEmpty()) {
                source.consumeOneFromSlot(slot);
                return;
            }
        }
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        if (this.sourcePos != null) {
            output.store(TAG_SOURCE_POS, BlockPos.CODEC, this.sourcePos);
        }
        if (this.destPos != null) {
            output.store(TAG_DEST_POS, BlockPos.CODEC, this.destPos);
        }
        if (!this.filterItem.isEmpty()) {
            output.store(TAG_FILTER_ITEM, ItemStack.CODEC, this.filterItem);
        }
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        this.sourcePos = input.read(TAG_SOURCE_POS, BlockPos.CODEC).orElse(null);
        this.destPos = input.read(TAG_DEST_POS, BlockPos.CODEC).orElse(null);
        this.filterItem = input.read(TAG_FILTER_ITEM, ItemStack.CODEC).orElse(ItemStack.EMPTY);
    }
}
