package dev.anvilcraft.lobsterplus.block.entity;

import dev.anvilcraft.lobsterplus.block.SeasoningJarBlock;
import dev.anvilcraft.lobsterplus.init.ModComponents;
import dev.anvilcraft.lobsterplus.init.ModItems;
import dev.anvilcraft.lobsterplus.item.component.SeasoningJarContents;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.entity.DecoratedPotBlockEntity;
import net.minecraft.world.level.block.entity.PotDecorations;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.items.IItemHandler;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

/**
 * 调料罐方块实体，存储四面纹样陶片与有序调味料队列，并提供物品能力接口。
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

    public IItemHandler getItemHandler() {
        return this.itemHandler;
    }

    public void wobble(DecoratedPotBlockEntity.WobbleStyle style) {
        if (this.level == null || this.level.isClientSide) {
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
        if (this.level == null || this.level.isClientSide) {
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
    protected void applyImplicitComponents(BlockEntity.DataComponentInput components) {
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
    public void removeComponentsFromTag(CompoundTag tag) {
        super.removeComponentsFromTag(tag);
        tag.remove(TAG_DECORATIONS);
        tag.remove(TAG_CONTENTS);
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        PotDecorations.CODEC.encodeStart(registries.createSerializationContext(NbtOps.INSTANCE), this.decorations)
            .result()
            .ifPresent(encoded -> tag.put(TAG_DECORATIONS, encoded));
        SeasoningJarContents.CODEC.encodeStart(registries.createSerializationContext(NbtOps.INSTANCE), this.contents)
            .result()
            .ifPresent(encoded -> tag.put(TAG_CONTENTS, encoded));
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        this.decorations = tag.contains(TAG_DECORATIONS)
            ? PotDecorations.CODEC.parse(registries.createSerializationContext(NbtOps.INSTANCE), tag.get(TAG_DECORATIONS))
                .result()
                .orElse(PotDecorations.EMPTY)
            : PotDecorations.EMPTY;
        this.contents = tag.contains(TAG_CONTENTS)
            ? SeasoningJarContents.CODEC.parse(registries.createSerializationContext(NbtOps.INSTANCE), tag.get(TAG_CONTENTS))
                .result()
                .orElse(SeasoningJarContents.EMPTY)
            : SeasoningJarContents.EMPTY;
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        return this.saveCustomOnly(registries);
    }

    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    /**
     * 调料罐物品处理器，支持原版漏斗与 AnvilCraft 溜槽按先入先出顺序存取调味料。
     */
    private final class SeasoningJarItemHandler implements IItemHandler {
        @Override
        public int getSlots() {
            return SeasoningJarContents.MAX_CAPACITY;
        }

        @Override
        public ItemStack getStackInSlot(int slot) {
            if (slot < 0 || slot >= SeasoningJarContents.MAX_CAPACITY) {
                return ItemStack.EMPTY;
            }
            List<ItemStack> entries = SeasoningJarBlockEntity.this.contents.entries();
            if (slot >= entries.size()) {
                return ItemStack.EMPTY;
            }
            return entries.get(slot).copy();
        }

        @Override
        public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
            if (slot < 0 || slot >= SeasoningJarContents.MAX_CAPACITY || stack.isEmpty() || !stack.is(ModItems.SEASONING.get())) {
                return stack;
            }
            int remaining = SeasoningJarBlockEntity.this.contents.remainingCapacity();
            int accepted = Math.min(stack.getCount(), remaining);
            if (accepted <= 0) {
                return stack;
            }
            if (!simulate) {
                SeasoningJarContents.InsertResult result = SeasoningJarBlockEntity.this.contents.insert(
                    stack.copyWithCount(accepted)
                );
                SeasoningJarBlockEntity.this.contents = result.contents();
                SeasoningJarBlockEntity.this.setChanged();
                SeasoningJarBlockEntity.this.sendUpdate();
            }
            int leftover = stack.getCount() - accepted;
            return leftover <= 0 ? ItemStack.EMPTY : stack.copyWithCount(leftover);
        }

        @Override
        public ItemStack extractItem(int slot, int amount, boolean simulate) {
            if (slot < 0 || slot >= SeasoningJarContents.MAX_CAPACITY || amount <= 0) {
                return ItemStack.EMPTY;
            }
            List<ItemStack> entries = SeasoningJarBlockEntity.this.contents.entries();
            if (slot >= entries.size()) {
                return ItemStack.EMPTY;
            }
            ItemStack entry = entries.get(slot);
            int extracted = Math.min(amount, entry.getCount());
            if (extracted <= 0) {
                return ItemStack.EMPTY;
            }
            ItemStack result = entry.copyWithCount(extracted);
            if (!simulate) {
                List<ItemStack> updated = new ArrayList<>(entries.size());
                for (int i = 0; i < entries.size(); i++) {
                    ItemStack cur = entries.get(i);
                    if (i == slot) {
                        if (cur.getCount() > extracted) {
                            updated.add(cur.copyWithCount(cur.getCount() - extracted));
                        }
                    } else {
                        updated.add(cur.copy());
                    }
                }
                SeasoningJarBlockEntity.this.contents = SeasoningJarContents.of(updated);
                SeasoningJarBlockEntity.this.setChanged();
                SeasoningJarBlockEntity.this.sendUpdate();
            }
            return result;
        }

        @Override
        public int getSlotLimit(int slot) {
            return SeasoningJarContents.MAX_CAPACITY;
        }

        @Override
        public boolean isItemValid(int slot, ItemStack stack) {
            return stack.is(ModItems.SEASONING.get());
        }
    }
}
