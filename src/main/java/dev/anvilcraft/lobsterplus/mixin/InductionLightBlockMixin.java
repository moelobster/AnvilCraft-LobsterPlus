package dev.anvilcraft.lobsterplus.mixin;

import dev.anvilcraft.lobsterplus.event.InductionLightModeHandler;
import dev.dubhe.anvilcraft.block.power.consumer.InductionLightBlock;
import dev.dubhe.anvilcraft.init.item.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import org.jspecify.annotations.NullMarked;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@NullMarked
@Mixin(InductionLightBlock.class)
public abstract class InductionLightBlockMixin {
    @Inject(method = "use", at = @At("HEAD"))
    private void lobsterplus$clearModeOnVanillaSwitch(
        BlockState state,
        Level level,
        BlockPos pos,
        Player player,
        InteractionHand hand,
        BlockHitResult hit,
        CallbackInfoReturnable<InteractionResult> cir
    ) {
        if (level.isClientSide()) {
            return;
        }
        ItemStack itemInHand = player.getItemInHand(hand);
        if (itemInHand.is(Items.REDSTONE)
            || itemInHand.is(Items.GLOWSTONE_DUST)
            || itemInHand.is(ItemTags.AXES)
            || itemInHand.is(ModItems.VOID_MATTER.asItem())) {
            InductionLightModeHandler.clearExtensionMode(level, pos);
        }
    }
}
