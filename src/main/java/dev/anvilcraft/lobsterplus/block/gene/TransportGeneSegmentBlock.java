package dev.anvilcraft.lobsterplus.block.gene;

import dev.anvilcraft.lobsterplus.block.entity.GeneWeaverBlockEntity;
import dev.anvilcraft.lobsterplus.block.entity.gene.TransportGeneSegmentBlockEntity;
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
 * 基因段 - 转运方块，在转译时按过滤条件从同链起始营养段转移 1 个物品至终点营养段。
 */
@NullMarked
public class TransportGeneSegmentBlock extends AbstractGeneSegmentBlock implements EntityBlock {
    public TransportGeneSegmentBlock(Properties properties) {
        super(properties);
    }

    @Override
    public @Nullable BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return ModBlockEntities.TRANSPORT_GENE_SEGMENT.create(pos, state);
    }

    @Override
    public void onSegmentPlaced(Level level, BlockPos pos, BlockState state, GeneBindingData binding) {
        if (level.isClientSide()) {
            return;
        }
        if (level.getBlockEntity(pos) instanceof TransportGeneSegmentBlockEntity transport) {
            transport.applyBinding(binding);
        }
    }

    @Override
    public void onTranslate(ServerLevel level, BlockPos pos, BlockState state, GeneWeaverBlockEntity weaver) {
        if (level.getBlockEntity(pos) instanceof TransportGeneSegmentBlockEntity transport) {
            transport.execute(level);
        }
    }
}
