package dev.anvilcraft.lobsterplus.block.entity;

import dev.anvilcraft.lobsterplus.food.FoodAttributeCatalog;
import dev.anvilcraft.lobsterplus.food.FoodAttributes;
import dev.anvilcraft.lobsterplus.init.ModComponents;
import dev.anvilcraft.lobsterplus.init.ModItems;
import dev.dubhe.anvilcraft.block.entity.ProcessingTableBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponentGetter;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.TagKey;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.neoforged.neoforge.transfer.DelegatingResourceHandler;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.TransferPreconditions;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.transaction.Transaction;
import net.neoforged.neoforge.transfer.transaction.TransactionContext;
import org.jspecify.annotations.NullMarked;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * 加工台 - 菜板方块实体，维护去皮原木材质记录与台面食物及调味料处理逻辑。
 */
@NullMarked
public class ChoppingBoardBlockEntity extends ProcessingTableBlockEntity {
    private static final String TAG_WOOD = "Wood";
    public static final TagKey<Item> STRIPPED_LOGS_TAG = TagKey.create(
        Registries.ITEM,
        Identifier.fromNamespaceAndPath("c", "stripped_logs")
    );

    private ItemStack wood = new ItemStack(Items.STRIPPED_OAK_LOG);
    private final ResourceHandler<ItemResource> filteredProxy;

    public ChoppingBoardBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
        this.filteredProxy = new DelegatingResourceHandler<>(super.getItemHandler()) {
            @Override
            public boolean isValid(int index, ItemResource resource) {
                Objects.checkIndex(index, this.size());
                return FoodAttributeCatalog.canPlaceOnChoppingBoard(resource.toStack());
            }

            @Override
            public int insert(int index, ItemResource resource, int amount, TransactionContext transaction) {
                Objects.checkIndex(index, this.size());
                TransferPreconditions.checkNonEmptyNonNegative(resource, amount);
                if (!FoodAttributeCatalog.canPlaceOnChoppingBoard(resource.toStack())) {
                    return 0;
                }
                return super.insert(index, resource, amount, transaction);
            }

            @Override
            public int insert(ItemResource resource, int amount, TransactionContext transaction) {
                TransferPreconditions.checkNonEmptyNonNegative(resource, amount);
                if (!FoodAttributeCatalog.canPlaceOnChoppingBoard(resource.toStack())) {
                    return 0;
                }
                return super.insert(resource, amount, transaction);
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
            || this.level.isClientSide()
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
    public ResourceHandler<ItemResource> getItemHandler() {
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
        ResourceHandler<ItemResource> handler = this.getInput();
        for (int slot = 0; slot < handler.size(); slot++) {
            ItemResource resource = handler.getResource(slot);
            if (!resource.isEmpty()
                && handler.getAmountAsInt(slot) > 0
                && FoodAttributeCatalog.canPlaceOnChoppingBoard(resource.toStack())) {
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
        if (this.level == null || this.level.isClientSide()) {
            return false;
        }
        ResourceHandler<ItemResource> handler = this.getInput();
        int targetSlot = -1;
        ItemResource targetResource = ItemResource.EMPTY;
        for (int slot = 0; slot < handler.size(); slot++) {
            ItemResource resource = handler.getResource(slot);
            if (!resource.isEmpty()
                && handler.getAmountAsInt(slot) > 0
                && FoodAttributeCatalog.canPlaceOnChoppingBoard(resource.toStack())) {
                targetSlot = slot;
                targetResource = resource;
                break;
            }
        }
        if (targetSlot < 0) {
            return false;
        }

        ItemStack overflow = ItemStack.EMPTY;
        try (Transaction transaction = Transaction.openRoot()) {
            int extracted = handler.extract(targetSlot, targetResource, 1, transaction);
            if (extracted <= 0) {
                return false;
            }
            ItemStack seasoned = FoodAttributeCatalog.applySeasoning(targetResource.toStack(1), seasoningAttributes);
            int inserted = handler.insert(ItemResource.of(seasoned), 1, transaction);
            if (inserted <= 0) {
                overflow = seasoned;
            }
            transaction.commit();
        }
        if (!overflow.isEmpty()) {
            Block.popResource(this.level, this.getBlockPos().above(), overflow);
        }
        return true;
    }

    /**
     * 由上方朝下虾轮触发：将菜板上的食物恢复默认属性，若为调味料则直接销毁消失。
     */
    public boolean resetOrClearByShrimpWheel() {
        if (this.level == null || this.level.isClientSide()) {
            return false;
        }
        ResourceHandler<ItemResource> handler = this.getInput();
        boolean changed = false;
        List<ItemStack> overflow = new ArrayList<>();

        try (Transaction transaction = Transaction.openRoot()) {
            List<ItemStack> restored = new ArrayList<>();
            for (int slot = 0; slot < handler.size(); slot++) {
                ItemResource resource = handler.getResource(slot);
                int amount = handler.getAmountAsInt(slot);
                if (resource.isEmpty() || amount <= 0) {
                    continue;
                }
                if (resource.is(ModItems.SEASONING.get())) {
                    int extracted = handler.extract(slot, resource, amount, transaction);
                    if (extracted > 0) {
                        changed = true;
                    }
                    continue;
                }
                ItemStack stack = resource.toStack(amount);
                if (stack.has(ModComponents.FOOD_ATTRIBUTES.get())) {
                    int extracted = handler.extract(slot, resource, amount, transaction);
                    if (extracted > 0) {
                        ItemStack resetStack = resource.toStack(extracted);
                        resetStack.remove(ModComponents.FOOD_ATTRIBUTES.get());
                        restored.add(resetStack);
                        changed = true;
                    }
                }
            }
            for (ItemStack resetStack : restored) {
                int inserted = handler.insert(ItemResource.of(resetStack), resetStack.getCount(), transaction);
                if (inserted < resetStack.getCount()) {
                    overflow.add(resetStack.copyWithCount(resetStack.getCount() - inserted));
                }
            }
            if (changed) {
                transaction.commit();
            }
        }
        for (ItemStack stack : overflow) {
            Block.popResource(this.level, this.getBlockPos().above(), stack);
        }
        return changed;
    }

    @Override
    protected void applyImplicitComponents(DataComponentGetter components) {
        super.applyImplicitComponents(components);
        ItemStackTemplate template = components.get(ModComponents.CUTTING_BOARD_WOOD.get());
        this.wood = template == null ? new ItemStack(Items.STRIPPED_OAK_LOG) : normalizeWood(template.create());
    }

    @Override
    protected void collectImplicitComponents(DataComponentMap.Builder components) {
        super.collectImplicitComponents(components);
        components.set(ModComponents.CUTTING_BOARD_WOOD.get(), ItemStackTemplate.fromNonEmptyStack(this.wood).withCount(1));
    }

    @Override
    public void removeComponentsFromTag(ValueOutput output) {
        super.removeComponentsFromTag(output);
        output.discard(TAG_WOOD);
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        output.store(TAG_WOOD, ItemStack.CODEC, this.wood);
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        ItemStack loaded = input.read(TAG_WOOD, ItemStack.CODEC).orElse(ItemStack.EMPTY);
        this.wood = normalizeWood(loaded);
    }
}
