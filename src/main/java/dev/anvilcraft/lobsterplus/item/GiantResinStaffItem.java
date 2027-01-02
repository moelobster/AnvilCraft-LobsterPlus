package dev.anvilcraft.lobsterplus.item;

import dev.anvilcraft.lobsterplus.attachment.ResinHangState;
import dev.anvilcraft.lobsterplus.init.ModDataAttachments;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.NullMarked;

/**
 * 巨型树脂杖。
 * 耐久 256，仅允许附魔耐久与经验修补，支持主副手免疫摔落与动能伤害、右键捕获生物以及对完整方块下表面悬挂缓降。
 */
@NullMarked
public class GiantResinStaffItem extends Item {
    public static final double INITIAL_HEAD_GAP = 0.5;
    public static final double DESCENT_SPEED_PER_TICK = 0.025;
    public static final double MAX_HANG_DROP_HEIGHT = 64d;
    public static final int CAPTURE_DURABILITY_COST = 16;
    public static final int RESIN_REPAIR_AMOUNT = 16;
    public static final int RESIN_BLOCK_REPAIR_AMOUNT = 160;
    private static final int REQUIRED_CLEAR_AIR_BLOCKS = 3;

    public GiantResinStaffItem(Properties properties) {
        super(properties);
    }

    @Override
    public int getEnchantmentValue() {
        return 14;
    }

    @Override
    public boolean supportsEnchantment(ItemStack stack, Holder<Enchantment> enchantment) {
        return enchantment.is(Enchantments.UNBREAKING) || enchantment.is(Enchantments.MENDING);
    }

    @Override
    public boolean isPrimaryItemFor(ItemStack stack, Holder<Enchantment> enchantment) {
        return enchantment.is(Enchantments.UNBREAKING);
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        if (context.getClickedFace() != Direction.DOWN) {
            return InteractionResult.PASS;
        }
        Player player = context.getPlayer();
        if (player == null || player.isSpectator()) {
            return InteractionResult.PASS;
        }
        Level level = context.getLevel();
        BlockPos anchorPos = context.getClickedPos();
        if (!canHangFrom(level, anchorPos)) {
            return InteractionResult.PASS;
        }
        ResinHangState hangState = new ResinHangState(true, anchorPos.immutable(), context.getHand());
        double anchorCenterX = anchorPos.getX() + 0.5;
        double initialFootY = anchorPos.getY() - INITIAL_HEAD_GAP - player.getBbHeight();
        double anchorCenterZ = anchorPos.getZ() + 0.5;
        player.setData(ModDataAttachments.RESIN_HANG_STATE, hangState);
        player.setPos(anchorCenterX, initialFootY, anchorCenterZ);
        player.setDeltaMovement(Vec3.ZERO);
        player.setNoGravity(true);
        player.resetFallDistance();
        return InteractionResult.SUCCESS;
    }

    public static boolean canHangFrom(Level level, BlockPos anchorPos) {
        BlockState anchorState = level.getBlockState(anchorPos);
        if (!anchorState.isFaceSturdy(level, anchorPos, Direction.DOWN)) {
            return false;
        }
        for (int offset = 1; offset <= REQUIRED_CLEAR_AIR_BLOCKS; offset++) {
            if (!level.getBlockState(anchorPos.below(offset)).isAir()) {
                return false;
            }
        }
        return true;
    }
}
