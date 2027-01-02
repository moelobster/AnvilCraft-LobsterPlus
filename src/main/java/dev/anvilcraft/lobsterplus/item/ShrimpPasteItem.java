package dev.anvilcraft.lobsterplus.item;

import dev.anvilcraft.lobsterplus.entity.ShrimpPasteProjectile;
import net.minecraft.ChatFormatting;
import net.minecraft.core.Direction;
import net.minecraft.core.Position;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ProjectileItem;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.level.Level;
import org.jspecify.annotations.NullMarked;

import java.util.function.Consumer;

/**
 * 虾滑物品，兼具食物与可投掷弹射物特性。
 * 非潜行且处于非创造饥饿状态时食用，其余右键情形（满饱食、创造或潜行右键）均以雪球方式投出。
 */
@NullMarked
public class ShrimpPasteItem extends Item implements ProjectileItem {
    private static final float THROW_SPEED = 1.5f;
    private static final float THROW_INACCURACY = 1f;

    public ShrimpPasteItem(Properties properties) {
        super(properties);
    }

    @Override
    public void appendHoverText(
        ItemStack stack,
        TooltipContext context,
        TooltipDisplay display,
        Consumer<Component> builder,
        TooltipFlag tooltipFlag
    ) {
        builder.accept(Component.translatable("tooltip.anvilcraft_lobsterplus.shrimp_paste")
            .withStyle(ChatFormatting.GRAY));
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        if (!player.isShiftKeyDown() && !player.getAbilities().instabuild && player.getFoodData().needsFood()) {
            return super.use(level, player, hand);
        }
        ItemStack itemStack = player.getItemInHand(hand);
        level.playSound(
            null,
            player.getX(),
            player.getY(),
            player.getZ(),
            SoundEvents.SNOWBALL_THROW,
            SoundSource.NEUTRAL,
            0.5f,
            0.4f / (level.getRandom().nextFloat() * 0.4f + 0.85f)
        );
        if (level instanceof ServerLevel serverLevel) {
            Projectile.spawnProjectileFromRotation(
                ShrimpPasteProjectile::new,
                serverLevel,
                itemStack,
                player,
                0f,
                THROW_SPEED,
                THROW_INACCURACY
            );
        }
        player.awardStat(Stats.ITEM_USED.get(this));
        itemStack.consume(1, player);
        return InteractionResult.SUCCESS;
    }

    @Override
    public Projectile asProjectile(Level level, Position position, ItemStack itemStack, Direction direction) {
        return new ShrimpPasteProjectile(level, position.x(), position.y(), position.z(), itemStack);
    }
}
