package dev.anvilcraft.lobsterplus.item;

import dev.anvilcraft.lobsterplus.block.GiantResinBlock;
import dev.dubhe.anvilcraft.api.tooltip.providers.IItemTooltipProvider;
import dev.dubhe.anvilcraft.block.state.Cube3x3PartHalf;
import dev.dubhe.anvilcraft.init.item.ModComponents;
import dev.dubhe.anvilcraft.item.block.HasMobBlockItem;
import dev.dubhe.anvilcraft.item.block.ResinBlockItem;
import dev.dubhe.anvilcraft.item.block.SimpleMultiPartBlockItem;
import dev.dubhe.anvilcraft.item.property.component.SavedEntity;
import dev.dubhe.anvilcraft.util.ResentmentUtil;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Containers;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.sounds.BlockSoundSet;
import net.minecraft.world.level.block.state.BlockState;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;

import java.util.function.Consumer;

/**
 * 巨型树脂块物品。
 * 支持无视生物体型大小的生物捕获，放置时同步保存的生物到主部件方块实体，潜行右键含生物方块物品可释放内部生物。
 */
@NullMarked
public class GiantResinBlockItem extends SimpleMultiPartBlockItem<Cube3x3PartHalf> implements IItemTooltipProvider {
    public GiantResinBlockItem(GiantResinBlock block, Item.Properties properties) {
        super(block, properties);
    }

    @Override
    public void appendItemTooltip(
        ItemStack stack,
        Item.TooltipContext context,
        TooltipDisplay tooltipDisplay,
        Consumer<Component> tooltipAdder,
        TooltipFlag flag
    ) {
        if (!HasMobBlockItem.hasMob(stack)) {
            return;
        }
        Level level = context.level();
        if (level == null) {
            return;
        }
        SavedEntity savedEntity = stack.get(ModComponents.SAVED_ENTITY);
        if (savedEntity == null) {
            return;
        }
        Entity entity = HasMobBlockItem.getMobFromItem(level, stack);
        if (entity == null) {
            return;
        }
        tooltipAdder.accept(
            Component.literal("- ")
                .append(entity.getDisplayName())
                .withStyle(ChatFormatting.DARK_GRAY)
        );
        int resentment = savedEntity.isMonster() && entity instanceof LivingEntity living
            ? ResentmentUtil.getResentment(living)
            : 0;
        tooltipAdder.accept(
            Component.translatable("tooltip.anvilcraft.item.resin_block.resentment", resentment)
                .withStyle(ChatFormatting.DARK_RED)
        );
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        ItemStack stack = context.getItemInHand();
        Player player = context.getPlayer();
        if (player != null && player.isShiftKeyDown() && HasMobBlockItem.hasMob(stack)) {
            Level level = context.getLevel();
            BlockPos spawnPos = context.getClickedPos().relative(context.getClickedFace());
            if (!level.isClientSide()) {
                ItemStack emptyStack = ResinBlockItem.spawnMobFromItem(level, spawnPos, stack.copyWithCount(1));
                if (!player.getAbilities().instabuild) {
                    stack.shrink(1);
                    if (!emptyStack.isEmpty() && !player.getInventory().add(emptyStack)) {
                        Containers.dropItemStack(level, player.getX(), player.getY(), player.getZ(), emptyStack);
                    }
                }
            } else {
                playResinPlaceSound(level, player, spawnPos, this.getBlock().defaultBlockState());
            }
            return InteractionResult.SUCCESS;
        }
        return super.useOn(context);
    }

    @Override
    public void onBlockPlacedBy(
        BlockPlaceContext context,
        Level level,
        BlockPos pos,
        BlockState state,
        @Nullable Player player,
        ItemStack stack
    ) {
        super.onBlockPlacedBy(context, level, pos, state, player, stack);
        if (!level.isClientSide() && HasMobBlockItem.hasMob(stack) && this.getBlock() instanceof GiantResinBlock giantResin) {
            BlockPos mainPos = giantResin.getMainPartPos(pos, state);
            BlockState mainState = level.getBlockState(mainPos);
            level.sendBlockUpdated(mainPos, mainState, mainState, Block.UPDATE_ALL);
        }
    }

    /**
     * 校验目标生物能否被巨型树脂块捕获。
     * 保留树脂块对怪物需要虚弱效果（创造模式豁免）的规则，同时移除体型宽高限制。
     */
    public static boolean canMobBeSaved(Mob mob, @Nullable Player player, ItemStack stack) {
        if (HasMobBlockItem.hasMob(stack)) {
            return false;
        }
        if (mob.isRemoved() || !mob.isAlive()) {
            return false;
        }
        if (player != null && player.getAbilities().instabuild) {
            return true;
        }
        if (mob instanceof Monster monster) {
            return monster.hasEffect(MobEffects.WEAKNESS);
        }
        return true;
    }

    public static void playResinPlaceSound(Level level, @Nullable Player player, BlockPos pos, BlockState state) {
        BlockSoundSet sounds = state.getSounds(level, pos, player);
        sounds.placeSound().ifPresent(sound -> level.playSound(
            player,
            pos,
            sound.value(),
            SoundSource.BLOCKS,
            (sounds.volume() + 1.0F) / 2.0F,
            sounds.pitch() * 0.8F
        ));
    }
}
