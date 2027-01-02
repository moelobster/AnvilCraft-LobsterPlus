package dev.anvilcraft.lobsterplus.block.gene;

import dev.anvilcraft.lobsterplus.block.entity.GeneWeaverBlockEntity;
import dev.anvilcraft.lobsterplus.block.entity.gene.NutritionGeneSegmentBlockEntity;
import dev.anvilcraft.lobsterplus.gene.GeneChain;
import dev.dubhe.anvilcraft.api.entity.fakeplayer.AnvilCraftFakePlayers;
import dev.dubhe.anvilcraft.block.state.Orientation;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.transaction.Transaction;
import org.jspecify.annotations.NullMarked;

import java.util.List;

/**
 * 基因段 - 排泄方块，转译时从同链最近营养段取 1 个物品并按容器、方块放置或物品喷出顺序输出至端口方向。
 */
@NullMarked
public class ExcreteGeneSegmentBlock extends AbstractPortGeneSegmentBlock {
    private static final double EJECT_OFFSET = 0.65d;
    private static final double EJECT_SPEED = 0.18d;

    public ExcreteGeneSegmentBlock(Properties properties) {
        super(properties);
    }

    @Override
    public void onTranslate(ServerLevel level, BlockPos pos, BlockState state, GeneWeaverBlockEntity weaver) {
        List<NutritionGeneSegmentBlockEntity> nutritions = GeneChain.findNearestNutritions(level, pos);
        NutritionGeneSegmentBlockEntity source = null;
        int slot = -1;
        for (NutritionGeneSegmentBlockEntity candidate : nutritions) {
            int found = candidate.findFirstNonEmptySlot();
            if (found >= 0) {
                source = candidate;
                slot = found;
                break;
            }
        }
        if (source == null || slot < 0) {
            return;
        }

        ItemStack single = source.getItem(slot).copyWithCount(1);
        if (single.isEmpty()) {
            return;
        }

        Direction port = state.getValue(PORT);
        BlockPos outPos = pos.relative(port);
        ResourceHandler<ItemResource> targetContainer = level.getCapability(
            Capabilities.Item.BLOCK,
            outPos,
            port.getOpposite()
        );
        if (targetContainer != null) {
            try (Transaction tx = Transaction.openRoot()) {
                int inserted = targetContainer.insert(ItemResource.of(single), 1, tx);
                if (inserted >= 1) {
                    tx.commit();
                    source.consumeOneFromSlot(slot);
                }
            }
            return;
        }

        BlockState outState = level.getBlockState(outPos);
        if (single.getItem() instanceof BlockItem blockItem && outState.canBeReplaced()) {
            InteractionResult result = AnvilCraftFakePlayers.getBlockPlacer().placeBlock(
                level,
                outPos,
                orientationFor(port),
                blockItem,
                single.copy()
            );
            if (result.consumesAction()) {
                source.consumeOneFromSlot(slot);
                return;
            }
        }

        if (outState.isCollisionShapeFullBlock(level, outPos)) {
            return;
        }

        source.consumeOneFromSlot(slot);
        double x = pos.getX() + 0.5d + port.getStepX() * EJECT_OFFSET;
        double y = pos.getY() + 0.5d + port.getStepY() * EJECT_OFFSET;
        double z = pos.getZ() + 0.5d + port.getStepZ() * EJECT_OFFSET;
        ItemEntity entity = new ItemEntity(
            level,
            x,
            y,
            z,
            single,
            port.getStepX() * EJECT_SPEED,
            port.getStepY() * EJECT_SPEED,
            port.getStepZ() * EJECT_SPEED
        );
        level.addFreshEntity(entity);
    }

    public static Orientation orientationFor(Direction direction) {
        return switch (direction) {
            case NORTH -> Orientation.NORTH_UP;
            case SOUTH -> Orientation.SOUTH_UP;
            case WEST -> Orientation.WEST_UP;
            case EAST -> Orientation.EAST_UP;
            case UP -> Orientation.UP_NORTH;
            case DOWN -> Orientation.DOWN_NORTH;
        };
    }
}
