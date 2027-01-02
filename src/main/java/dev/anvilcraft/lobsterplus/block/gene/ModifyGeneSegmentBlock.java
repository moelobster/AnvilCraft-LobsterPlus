package dev.anvilcraft.lobsterplus.block.gene;

import dev.anvilcraft.lobsterplus.block.entity.GeneWeaverBlockEntity;
import dev.anvilcraft.lobsterplus.block.entity.gene.ModifyGeneSegmentBlockEntity;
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
 * 基因段 - 修正方块，在转译时读取同链目标数据并写入修正目标。
 */
@NullMarked
public class ModifyGeneSegmentBlock extends AbstractGeneSegmentBlock implements EntityBlock {
    public ModifyGeneSegmentBlock(Properties properties) {
        super(properties);
    }

    @Override
    public @Nullable BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return ModBlockEntities.MODIFY_GENE_SEGMENT.create(pos, state);
    }

    @Override
    public void onSegmentPlaced(Level level, BlockPos pos, BlockState state, GeneBindingData binding) {
        if (level.isClientSide()) {
            return;
        }
        if (level.getBlockEntity(pos) instanceof ModifyGeneSegmentBlockEntity modify) {
            modify.applyBinding(binding);
        }
    }

    @Override
    public void onTranslate(ServerLevel level, BlockPos pos, BlockState state, GeneWeaverBlockEntity weaver) {
        if (level.getBlockEntity(pos) instanceof ModifyGeneSegmentBlockEntity modify) {
            modify.execute(level);
        }
    }
}
