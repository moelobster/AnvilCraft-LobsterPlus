package dev.anvilcraft.lobsterplus.block.entity;

import dev.anvilcraft.lobsterplus.food.FoodAttributeCatalog;
import dev.anvilcraft.lobsterplus.food.FoodAttributes;
import dev.anvilcraft.lobsterplus.init.ModComponents;
import dev.anvilcraft.lobsterplus.init.ModItems;
import dev.anvilcraft.lobsterplus.item.component.CuttingBoardWood;
import dev.dubhe.anvilcraft.block.entity.ProcessingTableBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemHandlerHelper;
import org.jspecify.annotations.NullMarked;

import java.util.ArrayList;
import java.util.List;

/**
 * 加工台 - 菜板方块实体，维护去皮原木材质记录与台面食物及调味料处理逻辑。
 */
@NullMarked
public class ChoppingBoardBlockEntity extends ProcessingTableBlockEntity {
    private static final String TAG_WOOD = "Wood";
    public static final TagKey<Item> STRIPPED_LOGS_TAG = TagKey.create(
        Registries.ITEM,
        ResourceLocation.fromNamespaceAndPath("c", "stripped_logs")
    );

    private ItemStack wood = new ItemStack(Items.STRIPPED_OAK_LOG);
    private final IItemHandler filteredProxy;

    public ChoppingBoardBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
        IItemHandler delegate = super.getItemHandler();
        this.filteredProxy = new IItemHandler() {
            @Override
            public int getSlots() {
                return delegate.getSlots();
            }

            @Override
            public ItemStack getStackInSlot(int slot) {
                return delegate.getStackInSlot(slot);
            }

            @Override
            public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
                if (!FoodAttributeCatalog.canPlaceOnChoppingBoard(stack)) {
                    return stack;
                }
                return delegate.insertItem(slot, stack, simulate);
            }

            @Override
            public ItemStack extractItem(int slot, int amount, boolean simulate) {
                return delegate.extractItem(slot, amount, simulate);
            }

            @Override
            public int getSlotLimit(int slot) {
                return delegate.getSlotLimit(slot);
            }

            @Override
            public boolean isItemValid(int slot, ItemStack stack) {
                return FoodAttributeCatalog.canPlaceOnChoppingBoard(stack) && delegate.isItemValid(slot, stack);
            }
        };
    }

    public static boolean isStrippedLog(ItemStack stack) {
        return !stack.isEmpty()
            && stack.is(STRIPPED_LOGS_TAG)
            && stack.getItem() instanceof BlockItem;
    }

    private static ItemStack normalizeWood(ItemStack stack) {
        if (isStrippedLog(stack)) {
            return stack.copyWithCount(1);
        }
        return new ItemStack(Items.STRIPPED_OAK_LOG);
    }

    public ItemStack copyWood() {
        return this.wood.copy();
    }

    public void setWood(ItemStack stack) {
        this.wood = normalizeWood(stack);
        this.setChanged();
        this.syncWoodToClients();
    }

    private void syncWoodToClients() {
        if (this.level == null
            || this.level.isClientSide
            || this.level.getBlockEntity(this.worldPosition) != this) {
            return;
        }
        BlockState state = this.getBlockState();
        this.level.sendBlockUpdated(this.getBlockPos(), state, state, Block.UPDATE_CLIENTS);
    }

    public BlockState getWoodBlockState() {
        if (this.wood.getItem() instanceof BlockItem blockItem) {
            return blockItem.getBlock().defaultBlockState();
        }
        return Blocks.STRIPPED_OAK_LOG.defaultBlockState();
    }

    @Override
    public IItemHandler getItemHandler() {
        return this.filteredProxy;
    }

    @Override
    public boolean tryInteractItems(Player player, InteractionHand hand) {
        if (hand != InteractionHand.MAIN_HAND) {
            return false;
        }
        ItemStack inHand = player.getItemInHand(hand);
        if (!inHand.isEmpty() && !FoodAttributeCatalog.canPlaceOnChoppingBoard(inHand)) {
            return false;
        }
        return super.tryInteractItems(player, hand);
    }

    /**
     * 检查菜板上是否存在至少一个可被调味的食物或调味料。
     */
    public boolean hasTargetItem() {
        IItemHandler handler = this.getInput();
        for (int slot = 0; slot < handler.getSlots(); slot++) {
            ItemStack stack = handler.getStackInSlot(slot);
            if (!stack.isEmpty() && FoodAttributeCatalog.canPlaceOnChoppingBoard(stack)) {
                return true;
            }
        }
        return false;
    }

    /**
     * 对菜板上的 1 个食物或调味料叠加指定调味料属性。
     * 若菜板上没有食物或调味料，则不执行并返回 {@code false}。
     */
    public boolean applySeasoning(FoodAttributes seasoningAttributes) {
        if (this.level == null || this.level.isClientSide) {
            return false;
        }
        IItemHandler handler = this.getInput();
        int targetSlot = -1;
        for (int slot = 0; slot < handler.getSlots(); slot++) {
            ItemStack stack = handler.getStackInSlot(slot);
            if (!stack.isEmpty() && FoodAttributeCatalog.canPlaceOnChoppingBoard(stack)) {
                targetSlot = slot;
                break;
            }
        }
        if (targetSlot < 0) {
            return false;
        }

        ItemStack extracted = handler.extractItem(targetSlot, 1, false);
        if (extracted.isEmpty()) {
            return false;
        }
        ItemStack seasoned = FoodAttributeCatalog.applySeasoning(extracted.copyWithCount(1), seasoningAttributes);
        ItemStack overflow = ItemHandlerHelper.insertItemStacked(handler, seasoned, false);
        if (!overflow.isEmpty()) {
            Block.popResource(this.level, this.getBlockPos().above(), overflow);
        }
        return true;
    }

    /**
     * 由上方朝下虾轮触发：将菜板上的食物恢复默认属性，若为调味料则直接销毁消失。
     */
    public boolean resetOrClearByShrimpWheel() {
        if (this.level == null || this.level.isClientSide) {
            return false;
        }
        IItemHandler handler = this.getInput();
        boolean changed = false;
        List<ItemStack> restored = new ArrayList<>();
        List<ItemStack> overflow = new ArrayList<>();

        for (int slot = 0; slot < handler.getSlots(); slot++) {
            ItemStack stack = handler.getStackInSlot(slot);
            if (stack.isEmpty()) {
                continue;
            }
            if (stack.is(ModItems.SEASONING.get())) {
                ItemStack extracted = handler.extractItem(slot, stack.getCount(), false);
                if (!extracted.isEmpty()) {
                    changed = true;
                }
                continue;
            }
            if (stack.has(ModComponents.FOOD_ATTRIBUTES.get())) {
                ItemStack extracted = handler.extractItem(slot, stack.getCount(), false);
                if (!extracted.isEmpty()) {
                    extracted.remove(ModComponents.FOOD_ATTRIBUTES.get());
                    restored.add(extracted);
                    changed = true;
                }
            }
        }
        for (ItemStack resetStack : restored) {
            ItemStack remaining = ItemHandlerHelper.insertItemStacked(handler, resetStack, false);
            if (!remaining.isEmpty()) {
                overflow.add(remaining);
            }
        }
        for (ItemStack stack : overflow) {
            Block.popResource(this.level, this.getBlockPos().above(), stack);
        }
        return changed;
    }

    @Override
    protected void applyImplicitComponents(BlockEntity.DataComponentInput components) {
        super.applyImplicitComponents(components);
        CuttingBoardWood savedWood = components.get(ModComponents.CUTTING_BOARD_WOOD.get());
        this.wood = savedWood == null ? new ItemStack(Items.STRIPPED_OAK_LOG) : normalizeWood(savedWood.create());
    }

    @Override
    protected void collectImplicitComponents(DataComponentMap.Builder components) {
        super.collectImplicitComponents(components);
        components.set(ModComponents.CUTTING_BOARD_WOOD.get(), CuttingBoardWood.of(this.wood));
    }

    @Override
    public void removeComponentsFromTag(CompoundTag tag) {
        super.removeComponentsFromTag(tag);
        tag.remove(TAG_WOOD);
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        ItemStack.SINGLE_ITEM_CODEC.encodeStart(registries.createSerializationContext(NbtOps.INSTANCE), this.wood)
            .result()
            .ifPresent(encoded -> tag.put(TAG_WOOD, encoded));
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        if (tag.contains(TAG_WOOD)) {
            ItemStack loaded = ItemStack.SINGLE_ITEM_CODEC
                .parse(registries.createSerializationContext(NbtOps.INSTANCE), tag.get(TAG_WOOD))
                .result()
                .orElse(ItemStack.EMPTY);
            this.wood = normalizeWood(loaded);
        } else {
            this.wood = new ItemStack(Items.STRIPPED_OAK_LOG);
        }
    }
}
