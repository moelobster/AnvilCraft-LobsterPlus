package dev.anvilcraft.lobsterplus.item;

import dev.anvilcraft.lobsterplus.block.gene.AbstractGeneSegmentBlock;
import dev.anvilcraft.lobsterplus.gene.GeneChain;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import org.jspecify.annotations.NullMarked;

/**
 * 虾滑杖，潜行右键任意基因段可瞬间破坏该段至末端整条链并掉落干净基因段物品，每次消耗 1 点耐久。
 */
@NullMarked
public class ShrimpPasteStaffItem extends Item {
    public static final int MAX_DURABILITY = 1024;

    public ShrimpPasteStaffItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Player player = context.getPlayer();
        if (player == null || !player.isSecondaryUseActive()) {
            return InteractionResult.PASS;
        }
        return tryHarvestGeneSegment(
            context.getLevel(),
            context.getClickedPos(),
            player,
            context.getHand(),
            context.getItemInHand()
        );
    }

    public static InteractionResult tryHarvestGeneSegment(
        Level level,
        BlockPos pos,
        Player player,
        InteractionHand hand,
        ItemStack staffStack
    ) {
        if (!(level.getBlockState(pos).getBlock() instanceof AbstractGeneSegmentBlock)) {
            return InteractionResult.PASS;
        }
        if (level.isClientSide()) {
            return InteractionResult.SUCCESS;
        }
        if (level instanceof ServerLevel serverLevel) {
            GeneChain.destroyFrom(serverLevel, pos, true);
            staffStack.hurtAndBreak(1, player, hand);
            serverLevel.playSound(
                null,
                pos,
                SoundEvents.SLIME_SQUISH,
                SoundSource.BLOCKS,
                0.9f,
                1.1f
            );
        }
        return InteractionResult.SUCCESS_SERVER;
    }
}
