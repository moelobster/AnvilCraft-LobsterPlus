package dev.anvilcraft.lobsterplus.item;

import dev.anvilcraft.lobsterplus.block.ChoppingBoardBlock;
import dev.anvilcraft.lobsterplus.init.ModComponents;
import dev.anvilcraft.lobsterplus.init.ModItems;
import dev.anvilcraft.lobsterplus.item.component.SeasoningJarContents;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.FastColor;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.SlotAccess;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ClickAction;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import org.jspecify.annotations.NullMarked;

/**
 * 调料罐物品，提供收纳袋式存取交互、水源右键清空销毁与满度进度条显示。
 */
@NullMarked
public class SeasoningJarBlockItem extends BlockItem {
    private static final int BAR_COLOR = FastColor.ARGB32.colorFromFloat(1f, 0.85f, 0.62f, 0.25f);
    private static final int FULL_BAR_COLOR = FastColor.ARGB32.colorFromFloat(1f, 0.95f, 0.35f, 0.2f);

    public SeasoningJarBlockItem(Block block, Properties properties) {
        super(block, properties);
    }

    public static SeasoningJarContents getContents(ItemStack stack) {
        return stack.getOrDefault(ModComponents.SEASONING_JAR_CONTENTS.get(), SeasoningJarContents.EMPTY);
    }

    public static void setContents(ItemStack stack, SeasoningJarContents contents) {
        if (contents.isEmpty()) {
            stack.remove(ModComponents.SEASONING_JAR_CONTENTS.get());
        } else {
            stack.set(ModComponents.SEASONING_JAR_CONTENTS.get(), contents);
        }
    }

    @Override
    public boolean overrideStackedOnOther(ItemStack stack, Slot slot, ClickAction clickAction, Player player) {
        if (stack.getCount() != 1) {
            return false;
        }
        ItemStack other = slot.getItem();
        SeasoningJarContents contents = getContents(stack);

        if (clickAction == ClickAction.PRIMARY && !other.isEmpty()) {
            if (!other.is(ModItems.SEASONING.get())) {
                return false;
            }
            int capacity = contents.remainingCapacity();
            if (capacity <= 0) {
                return false;
            }
            ItemStack taken = slot.safeTake(other.getCount(), capacity, player);
            if (taken.isEmpty()) {
                return false;
            }
            SeasoningJarContents.InsertResult result = contents.insert(taken);
            setContents(stack, result.contents());
            playInsertSound(player);
            broadcastContainerChanges(player);
            return true;
        }

        if (clickAction == ClickAction.SECONDARY && other.isEmpty()) {
            if (contents.isEmpty()) {
                return false;
            }
            SeasoningJarContents.RemoveResult result = contents.removeFirst();
            if (result.removed().isEmpty()) {
                return false;
            }
            ItemStack leftover = slot.safeInsert(result.removed());
            if (!leftover.isEmpty()) {
                return false;
            }
            setContents(stack, result.contents());
            playRemoveSound(player);
            broadcastContainerChanges(player);
            return true;
        }

        return false;
    }

    @Override
    public boolean overrideOtherStackedOnMe(
        ItemStack stack,
        ItemStack other,
        Slot slot,
        ClickAction clickAction,
        Player player,
        SlotAccess carriedItem
    ) {
        if (stack.getCount() != 1 || !slot.allowModification(player)) {
            return false;
        }
        SeasoningJarContents contents = getContents(stack);

        if (clickAction == ClickAction.PRIMARY && !other.isEmpty()) {
            if (!other.is(ModItems.SEASONING.get())) {
                return false;
            }
            SeasoningJarContents.InsertResult result = contents.insert(other);
            if (result.insertedCount() <= 0) {
                return false;
            }
            other.shrink(result.insertedCount());
            setContents(stack, result.contents());
            playInsertSound(player);
            broadcastContainerChanges(player);
            return true;
        }

        if (clickAction == ClickAction.SECONDARY && other.isEmpty()) {
            if (contents.isEmpty()) {
                return false;
            }
            SeasoningJarContents.RemoveResult result = contents.removeFirst();
            if (result.removed().isEmpty()) {
                return false;
            }
            carriedItem.set(result.removed());
            setContents(stack, result.contents());
            playRemoveSound(player);
            broadcastContainerChanges(player);
            return true;
        }

        return false;
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Player player = context.getPlayer();
        Level level = context.getLevel();
        ItemStack held = context.getItemInHand();
        if (player != null
            && !player.isSecondaryUseActive()
            && !(level.getBlockState(context.getClickedPos()).getBlock() instanceof ChoppingBoardBlock)) {
            BlockHitResult fluidHit = getPlayerPOVHitResult(level, player, ClipContext.Fluid.SOURCE_ONLY);
            if (isValidWaterSourceWash(level, player, held, fluidHit)
                && fluidHit.getLocation().distanceToSqr(player.getEyePosition())
                    <= context.getClickLocation().distanceToSqr(player.getEyePosition()) + 1.0E-4d) {
                return emptyIntoWater(level, player, held);
            }
        }
        return super.useOn(context);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack held = player.getItemInHand(hand);
        BlockHitResult fluidHit = getPlayerPOVHitResult(level, player, ClipContext.Fluid.SOURCE_ONLY);
        if (isValidWaterSourceWash(level, player, held, fluidHit)) {
            emptyIntoWater(level, player, held);
            return InteractionResultHolder.sidedSuccess(held, level.isClientSide);
        }
        return super.use(level, player, hand);
    }

    private static boolean isValidWaterSourceWash(
        Level level,
        Player player,
        ItemStack stack,
        BlockHitResult fluidHit
    ) {
        if (getContents(stack).isEmpty()) {
            return false;
        }
        if (fluidHit.getType() != HitResult.Type.BLOCK) {
            return false;
        }
        return level.mayInteract(player, fluidHit.getBlockPos())
            && level.getFluidState(fluidHit.getBlockPos()).isSourceOfType(Fluids.WATER);
    }

    private static InteractionResult emptyIntoWater(Level level, Player player, ItemStack stack) {
        if (!level.isClientSide) {
            setContents(stack, SeasoningJarContents.EMPTY);
        }
        player.playSound(SoundEvents.GENERIC_SPLASH, 0.8f, 1.0f + level.getRandom().nextFloat() * 0.2f);
        return InteractionResult.SUCCESS;
    }

    @Override
    public boolean isBarVisible(ItemStack stack) {
        return !getContents(stack).isEmpty();
    }

    @Override
    public int getBarWidth(ItemStack stack) {
        int count = getContents(stack).totalCount();
        return Math.min(13, 1 + Mth.floor((float) count * 12f / SeasoningJarContents.MAX_CAPACITY));
    }

    @Override
    public int getBarColor(ItemStack stack) {
        return getContents(stack).remainingCapacity() == 0 ? FULL_BAR_COLOR : BAR_COLOR;
    }

    private static void playInsertSound(Player player) {
        player.playSound(SoundEvents.BUNDLE_INSERT, 0.8f, 0.8f + player.level().getRandom().nextFloat() * 0.4f);
    }

    private static void playRemoveSound(Player player) {
        player.playSound(SoundEvents.BUNDLE_REMOVE_ONE, 0.8f, 0.8f + player.level().getRandom().nextFloat() * 0.4f);
    }

    private static void broadcastContainerChanges(Player player) {
        AbstractContainerMenu menu = player.containerMenu;
        if (menu != null) {
            menu.slotsChanged(player.getInventory());
        }
    }
}
