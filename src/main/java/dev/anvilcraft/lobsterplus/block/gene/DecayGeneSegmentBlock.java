package dev.anvilcraft.lobsterplus.block.gene;

import dev.anvilcraft.lobsterplus.block.entity.GeneWeaverBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.state.BlockState;
import org.jspecify.annotations.NullMarked;

/**
 * 基因段 - 衰亡方块，被转译核心经过时立即终止核心运行。
 */
@NullMarked
public class DecayGeneSegmentBlock extends AbstractGeneSegmentBlock {
    public DecayGeneSegmentBlock(Properties properties) {
        super(properties);
    }

    @Override
    public void onTranslate(ServerLevel level, BlockPos pos, BlockState state, GeneWeaverBlockEntity weaver) {
        weaver.stopCore();
        level.sendParticles(
            ParticleTypes.SMOKE,
            pos.getX() + 0.5d,
            pos.getY() + 0.5d,
            pos.getZ() + 0.5d,
            8,
            0.2d,
            0.2d,
            0.2d,
            0.02d
        );
    }
}
