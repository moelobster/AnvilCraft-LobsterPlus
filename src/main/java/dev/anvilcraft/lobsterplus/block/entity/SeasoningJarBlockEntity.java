package dev.anvilcraft.lobsterplus.block.entity;

import dev.anvilcraft.lobsterplus.block.SeasoningJarBlock;
import dev.anvilcraft.lobsterplus.init.ModComponents;
import dev.anvilcraft.lobsterplus.init.ModItems;
import dev.anvilcraft.lobsterplus.item.component.SeasoningJarContents;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.component.DataComponentGetter;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.entity.DecoratedPotBlockEntity;
import net.minecraft.world.level.block.entity.PotDecorations;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.TagValueOutput;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.TransferPreconditions;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.transaction.SnapshotJournal;
import net.neoforged.neoforge.transfer.transaction.TransactionContext;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * 调料罐方块实体，存储四面纹样陶片与有序调味料队列，并提供事务安全的物品能力接口。
 */
@NullMarked
public class SeasoningJarBlockEntity extends BlockEntity {
    public static final int EVENT_WOBBLE = 1;
    private static final String TAG_DECORATIONS = "Decorations";
    private static final String TAG_CONTENTS = "Contents";

    private PotDecorations decorations = PotDecorations.EMPTY;
    private SeasoningJarContents contents = SeasoningJarContents.EMPTY;
    private long wobbleStartedAtTick;
    private DecoratedPotBlockEntity.@Nullable WobbleStyle lastWobbleStyle;

    private final SeasoningJarItemHandler itemHandler = new SeasoningJarItemHandler();

    public SeasoningJarBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    public Direction getFacing() {
        return this.getBlockState().getValue(SeasoningJarBlock.FACING);
    }

    public PotDecorations getDecorations() {
        return this.decorations;
    }

    public SeasoningJarContents getContents() {
        return this.contents;
    }

    public long getWobbleStartedAtTick() {
        return this.wobbleStartedAtTick;
    }

    public DecoratedPotBlockEntity.@Nullable WobbleStyle getLastWobbleStyle() {
        return this.lastWobbleStyle;
    }

    public int getRemainingCapacity() {
        return this.contents.remainingCapacity();
    }

    public boolean insertSeasoning(ItemStack stack) {
        SeasoningJarContents.InsertResult result = this.contents.insert(stack);
        if (result.insertedCount() <= 0) {
            return false;
        }
        this.contents = result.contents();
        this.setChanged();
        this.sendUpdate();
        return true;
    }

    public ItemStack peekFirstSeasoning() {
        return this.contents.peekFirst();
    }

    public ItemStack removeFirstSeasoning() {
        SeasoningJarContents.RemoveResult result = this.contents.removeFirst();
        if (result.removed().isEmpty()) {
            return ItemStack.EMPTY;
        }
        this.contents = result.contents();
        this.setChanged();
        this.sendUpdate();
        return result.removed();
    }

    public ResourceHandler<ItemResource> getItemHandler() {
        return this.itemHandler;
    }

    public void wobble(DecoratedPotBlockEntity.WobbleStyle style) {
        if (this.level == null || this.level.isClientSide()) {
            return;
        }
        this.level.blockEvent(this.getBlockPos(), this.getBlockState().getBlock(), EVENT_WOBBLE, style.ordinal());
    }

    @Override
    public boolean triggerEvent(int id, int type) {
        if (this.level != null && id == EVENT_WOBBLE && type >= 0 && type < DecoratedPotBlockEntity.WobbleStyle.values().length) {
            this.wobbleStartedAtTick = this.level.getGameTime();
            this.lastWobbleStyle = DecoratedPotBlockEntity.WobbleStyle.values()[type];
            return true;
        }
        return super.triggerEvent(id, type);
    }

    private void sendUpdate() {
        if (this.level == null || this.level.isClientSide()) {
            return;
        }
        this.level.sendBlockUpdated(
            this.getBlockPos(),
            this.getBlockState(),
            this.getBlockState(),
            Block.UPDATE_CLIENTS
        );
    }

    @Override
    protected void applyImplicitComponents(DataComponentGetter components) {
        super.applyImplicitComponents(components);
        this.decorations = components.getOrDefault(DataComponents.POT_DECORATIONS, PotDecorations.EMPTY);
        this.contents = components.getOrDefault(ModComponents.SEASONING_JAR_CONTENTS.get(), SeasoningJarContents.EMPTY);
    }

    @Override
    protected void collectImplicitComponents(DataComponentMap.Builder components) {
        super.collectImplicitComponents(components);
        components.set(DataComponents.POT_DECORATIONS, this.decorations);
        if (!this.contents.isEmpty()) {
            components.set(ModComponents.SEASONING_JAR_CONTENTS.get(), this.contents);
        }
    }

    @Override
    public void removeComponentsFromTag(ValueOutput output) {
        super.removeComponentsFromTag(output);
        output.discard(TAG_DECORATIONS);
        output.discard(TAG_CONTENTS);
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        output.store(TAG_DECORATIONS, PotDecorations.CODEC, this.decorations);
        output.store(TAG_CONTENTS, SeasoningJarContents.CODEC, this.contents);
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        this.decorations = input.read(TAG_DECORATIONS, PotDecorations.CODEC).orElse(PotDecorations.EMPTY);
        this.contents = input.read(TAG_CONTENTS, SeasoningJarContents.CODEC).orElse(SeasoningJarContents.EMPTY);
    }

    @Override
    public CompoundTag getUpdateTag(HolderGetter.Provider registries) {
        TagValueOutput output = TagValueOutput.createWithContext(ProblemReporter.DISCARDING, registries);
        this.saveAdditional(output);
        return output.buildResult();
    }

    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    /**
     * 事务安全的调料罐物品处理器，支持原版漏斗与 AnvilCraft 溜槽按先入先出顺序存取调味料。
     */
    private final class SeasoningJarItemHandler extends SnapshotJournal<SeasoningJarContents>
        implements ResourceHandler<ItemResource> {
        @Override
        protected SeasoningJarContents createSnapshot() {
            return SeasoningJarBlockEntity.this.contents;
        }

        @Override
        protected void revertToSnapshot(SeasoningJarContents snapshot) {
            SeasoningJarBlockEntity.this.contents = snapshot;
        }

        @Override
        protected void onRootCommit(SeasoningJarContents originalState) {
            SeasoningJarBlockEntity.this.setChanged();
            SeasoningJarBlockEntity.this.sendUpdate();
        }

        @Override
        public int size() {
            return SeasoningJarContents.MAX_CAPACITY;
        }

        @Override
        public ItemResource getResource(int index) {
            Objects.checkIndex(index, this.size());
            List<ItemStackTemplate> entries = SeasoningJarBlockEntity.this.contents.entries();
            if (index >= entries.size()) {
                return ItemResource.EMPTY;
            }
            return ItemResource.of(entries.get(index));
        }

        @Override
        public long getAmountAsLong(int index) {
            Objects.checkIndex(index, this.size());
            List<ItemStackTemplate> entries = SeasoningJarBlockEntity.this.contents.entries();
            if (index >= entries.size()) {
                return 0L;
            }
            return entries.get(index).count();
        }

        @Override
        public long getCapacityAsLong(int index, ItemResource resource) {
            Objects.checkIndex(index, this.size());
            if (!resource.isEmpty() && !this.isValid(index, resource)) {
                return 0L;
            }
            return SeasoningJarContents.MAX_CAPACITY;
        }

        @Override
        public boolean isValid(int index, ItemResource resource) {
            Objects.checkIndex(index, this.size());
            return resource.is(ModItems.SEASONING.get());
        }

        @Override
        public int insert(int index, ItemResource resource, int amount, TransactionContext transaction) {
            Objects.checkIndex(index, this.size());
            TransferPreconditions.checkNonEmptyNonNegative(resource, amount);
            if (!resource.is(ModItems.SEASONING.get()) || amount == 0) {
                return 0;
            }
            int remaining = SeasoningJarBlockEntity.this.contents.remainingCapacity();
            int accepted = Math.min(amount, remaining);
            if (accepted <= 0) {
                return 0;
            }
            this.updateSnapshots(transaction);
            SeasoningJarContents.InsertResult result = SeasoningJarBlockEntity.this.contents.insert(
                resource.toStack(accepted)
            );
            SeasoningJarBlockEntity.this.contents = result.contents();
            return result.insertedCount();
        }

        @Override
        public int extract(int index, ItemResource resource, int amount, TransactionContext transaction) {
            Objects.checkIndex(index, this.size());
            TransferPreconditions.checkNonEmptyNonNegative(resource, amount);
            List<ItemStackTemplate> entries = SeasoningJarBlockEntity.this.contents.entries();
            if (index >= entries.size() || amount == 0) {
                return 0;
            }
            ItemStackTemplate entry = entries.get(index);
            if (!resource.matches(entry)) {
                return 0;
            }
            int extracted = Math.min(amount, entry.count());
            if (extracted <= 0) {
                return 0;
            }
            this.updateSnapshots(transaction);
            List<ItemStackTemplate> updated = new ArrayList<>(entries);
            if (entry.count() > extracted) {
                updated.set(index, entry.withCount(entry.count() - extracted));
            } else {
                updated.remove(index);
            }
            SeasoningJarBlockEntity.this.contents = SeasoningJarContents.of(updated);
            return extracted;
        }
    }
}
