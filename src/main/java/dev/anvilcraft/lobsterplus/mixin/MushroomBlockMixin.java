package dev.anvilcraft.lobsterplus.mixin;

import dev.anvilcraft.lobsterplus.block.AnvilMushroomBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.MushroomBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * 拦截原版棕/红蘑菇自然蔓延，在铁砧或虾砧影响下按概率转化为砧菌。
 */
@Mixin(MushroomBlock.class)
public class MushroomBlockMixin {
    @Redirect(
        method = "randomTick",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/server/level/ServerLevel;setBlock(Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;I)Z"
        )
    )
    private boolean lobsterplus$interceptSpread(
        ServerLevel level,
        BlockPos targetPos,
        BlockState spreadState,
        int flags,
        BlockState originState,
        ServerLevel originLevel,
        BlockPos originPos,
        RandomSource random
    ) {
        if (spreadState.is(Blocks.BROWN_MUSHROOM) || spreadState.is(Blocks.RED_MUSHROOM)) {
            AnvilMushroomBlock.AnvilInfluence influence = AnvilMushroomBlock.detectNearbyAnvil(
                level,
                originPos,
                targetPos
            );
            if (influence == AnvilMushroomBlock.AnvilInfluence.LOBSTER_ANVIL && random.nextFloat() < 0.5f) {
                return level.setBlock(targetPos, AnvilMushroomBlock.naturalState(true), flags);
            }
            if (influence == AnvilMushroomBlock.AnvilInfluence.NORMAL_ANVIL && random.nextFloat() < 0.05f) {
                return level.setBlock(targetPos, AnvilMushroomBlock.naturalState(false), flags);
            }
        }
        return level.setBlock(targetPos, spreadState, flags);
    }
}
