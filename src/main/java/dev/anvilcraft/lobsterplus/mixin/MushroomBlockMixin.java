package dev.anvilcraft.lobsterplus.mixin;

import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalRef;
import dev.anvilcraft.lobsterplus.block.AnvilMushroomBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.MushroomBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 拦截原版棕/红蘑菇自然蔓延，在铁砧或虾砧影响下按概率转化为砧菌。
 */
@Mixin(MushroomBlock.class)
public class MushroomBlockMixin {
    /**
     * 原版 randomTick 在游走循环内会覆写参数 pos，需在入口保存原始源蘑菇坐标供邻域检测使用。
     */
    @Inject(method = "randomTick", at = @At("HEAD"))
    private void lobsterplus$captureOriginPos(
        BlockState state,
        ServerLevel level,
        BlockPos pos,
        RandomSource random,
        CallbackInfo ci,
        @Share("originPos") LocalRef<BlockPos> originRef
    ) {
        originRef.set(pos.immutable());
    }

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
        BlockPos walkedPos,
        RandomSource random,
        @Share("originPos") LocalRef<BlockPos> originRef
    ) {
        if (spreadState.is(Blocks.BROWN_MUSHROOM) || spreadState.is(Blocks.RED_MUSHROOM)) {
            BlockPos realOriginPos = originRef.get() != null ? originRef.get() : walkedPos;
            AnvilMushroomBlock.AnvilInfluence influence = AnvilMushroomBlock.detectNearbyAnvil(
                level,
                realOriginPos,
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
