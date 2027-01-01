package dev.anvilcraft.lobsterplus.physics;

import dev.anvilcraft.lobsterplus.init.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.block.GrindstoneBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.AttachFace;
import org.jspecify.annotations.NullMarked;

/**
 * 判定方块是否应为上方移动的实体保持水平移动动量。
 */
@NullMarked
public final class HorizontalMomentum {
    private HorizontalMomentum() {
    }

    public static boolean preserves(BlockState state) {
        if (state.is(ModBlocks.SHRIMP_PASTE_BLOCK)) {
            return true;
        }
        return state.is(ModBlocks.SHRIMP_WHEEL)
            && state.getValue(GrindstoneBlock.FACE) != AttachFace.CEILING;
    }

    public static boolean isOnMomentumBlock(Entity entity) {
        if (!entity.onGround()) {
            return false;
        }
        BlockPos posBelow = entity.getBlockPosBelowThatAffectsMyMovement();
        return preserves(entity.level().getBlockState(posBelow));
    }
}
