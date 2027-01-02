package dev.anvilcraft.lobsterplus.block.entity.gene;

import dev.anvilcraft.lobsterplus.gene.GeneValue;
import net.minecraft.core.BlockPos;
import net.minecraft.core.NonNullList;
import net.minecraft.network.chat.Component;
import net.minecraft.world.Container;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.jspecify.annotations.NullMarked;

/**
 * 基因段 - 营养方块实体，提供 27 格箱子存储、漏斗/溜槽物品能力互通与首物品只读接口。
 */
@NullMarked
public class NutritionGeneSegmentBlockEntity extends BlockEntity implements Container, MenuProvider, GeneValueReadable {
    public static final int SLOT_COUNT = 27;
    private static final Component TITLE = Component.translatable("block.anvilcraft_lobsterplus.nutrition_gene_segment");

    private final NonNullList<ItemStack> items = NonNullList.withSize(SLOT_COUNT, ItemStack.EMPTY);

    public NutritionGeneSegmentBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    public GeneValue readGeneValue() {
        for (ItemStack stack : this.items) {
            if (!stack.isEmpty()) {
                return GeneValue.ofItem(stack);
            }
        }
        return GeneValue.ZERO;
    }

    public int findFirstNonEmptySlot() {
        for (int i = 0; i < SLOT_COUNT; i++) {
            if (!this.items.get(i).isEmpty()) {
                return i;
            }
        }
        return -1;
    }

    public void consumeOneFromSlot(int slot) {
        if (slot < 0 || slot >= SLOT_COUNT) {
            return;
        }
        ItemStack stack = this.items.get(slot);
        if (stack.isEmpty()) {
            return;
        }
        stack.shrink(1);
        if (stack.isEmpty()) {
            this.items.set(slot, ItemStack.EMPTY);
        }
        this.setChanged();
    }

    public boolean canAcceptSingle(ItemStack single) {
        if (single.isEmpty()) {
            return false;
        }
        for (int i = 0; i < SLOT_COUNT; i++) {
            ItemStack existing = this.items.get(i);
            if (existing.isEmpty()) {
                return true;
            }
            if (ItemStack.isSameItemSameComponents(existing, single)
                && existing.getCount() < Math.min(existing.getMaxStackSize(), this.getMaxStackSize())) {
                return true;
            }
        }
        return false;
    }

    /**
     * 尝试将 {@code stack} 依次合并至同类槽位再填入空格，返回未能放入的剩余物品堆。
     */
    public ItemStack insertStack(ItemStack stack) {
        if (stack.isEmpty()) {
            return ItemStack.EMPTY;
        }
        ItemStack remaining = stack.copy();
        boolean changed = false;

        for (int i = 0; i < SLOT_COUNT && !remaining.isEmpty(); i++) {
            ItemStack existing = this.items.get(i);
            if (!existing.isEmpty() && ItemStack.isSameItemSameComponents(existing, remaining)) {
                int limit = Math.min(existing.getMaxStackSize(), this.getMaxStackSize());
                int space = limit - existing.getCount();
                if (space > 0) {
                    int move = Math.min(space, remaining.getCount());
                    existing.grow(move);
                    remaining.shrink(move);
                    changed = true;
                }
            }
        }

        for (int i = 0; i < SLOT_COUNT && !remaining.isEmpty(); i++) {
            if (this.items.get(i).isEmpty()) {
                int limit = Math.min(remaining.getMaxStackSize(), this.getMaxStackSize());
                int move = Math.min(limit, remaining.getCount());
                this.items.set(i, remaining.split(move));
                changed = true;
            }
        }

        if (changed) {
            this.setChanged();
        }
        return remaining;
    }

    @Override
    public Component getDisplayName() {
        return TITLE;
    }

    @Override
    public AbstractContainerMenu createMenu(int containerId, Inventory playerInventory, Player player) {
        return ChestMenu.threeRows(containerId, playerInventory, this);
    }

    @Override
    public int getContainerSize() {
        return SLOT_COUNT;
    }

    @Override
    public boolean isEmpty() {
        for (ItemStack stack : this.items) {
            if (!stack.isEmpty()) {
                return false;
            }
        }
        return true;
    }

    @Override
    public ItemStack getItem(int slot) {
        return this.items.get(slot);
    }

    @Override
    public ItemStack removeItem(int slot, int amount) {
        ItemStack removed = ContainerHelper.removeItem(this.items, slot, amount);
        if (!removed.isEmpty()) {
            this.setChanged();
        }
        return removed;
    }

    @Override
    public ItemStack removeItemNoUpdate(int slot) {
        return ContainerHelper.takeItem(this.items, slot);
    }

    @Override
    public void setItem(int slot, ItemStack stack) {
        this.items.set(slot, stack);
        stack.limitSize(this.getMaxStackSize(stack));
        this.setChanged();
    }

    @Override
    public boolean stillValid(Player player) {
        return Container.stillValidBlockEntity(this, player);
    }

    @Override
    public void clearContent() {
        this.items.clear();
        this.setChanged();
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        ContainerHelper.saveAllItems(output, this.items);
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        this.items.clear();
        ContainerHelper.loadAllItems(input, this.items);
    }
}
