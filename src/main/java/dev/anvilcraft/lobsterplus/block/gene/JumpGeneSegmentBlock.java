package dev.anvilcraft.lobsterplus.block.gene;

import dev.anvilcraft.lobsterplus.block.entity.GeneWeaverBlockEntity;
import dev.anvilcraft.lobsterplus.block.entity.gene.JumpGeneSegmentBlockEntity;
import dev.anvilcraft.lobsterplus.init.ModBlockEntities;
import dev.anvilcraft.lobsterplus.item.component.GeneBindingData;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;

/**
 * 基因段 - 跳转方块，在转译时引导转译核心直接移至同链目标基因段。
 */
@NullMarked
public class JumpGeneSegmentBlock extends AbstractGeneSegmentBlock implements EntityBlock {
    public JumpGeneSegmentBlock(Properties properties) {
        super(properties);
    }

    @Override
    public @Nullable BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return ModBlockEntities.JUMP_GENE_SEGMENT.create(pos, state);
    }

    @Override
    public void onSegmentPlaced(Level level, BlockPos pos, BlockState state, GeneBindingData binding) {
        if (level.isClientSide()) {
            return;
        }
        if (level.getBlockEntity(pos) instanceof JumpGeneSegmentBlockEntity jump) {
            jump.applyBinding(binding);
        }
    }

    @Override
    public void onTranslate(ServerLevel level, BlockPos pos, BlockState state, GeneWeaverBlockEntity weaver) {
        if (level.getBlockEntity(pos) instanceof JumpGeneSegmentBlockEntity jump) {
            jump.execute(level, weaver);
        }
    }
}
