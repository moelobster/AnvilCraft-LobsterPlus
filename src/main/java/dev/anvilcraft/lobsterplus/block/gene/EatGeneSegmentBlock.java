package dev.anvilcraft.lobsterplus.block.gene;

import dev.anvilcraft.lobsterplus.block.GeneWeaverBlock;
import dev.anvilcraft.lobsterplus.block.entity.GeneWeaverBlockEntity;
import dev.anvilcraft.lobsterplus.block.entity.gene.NutritionGeneSegmentBlockEntity;
import dev.anvilcraft.lobsterplus.gene.GeneChain;
import dev.dubhe.anvilcraft.util.BreakBlockUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.transaction.Transaction;
import org.jspecify.annotations.NullMarked;

import java.util.List;

/**
 * 基因段 - 进食方块，转译时从端口方向容器转移物品或破坏方块并将掉落物存入同链最近的营养基因段。
 */
@NullMarked
public class EatGeneSegmentBlock extends AbstractPortGeneSegmentBlock {
    public EatGeneSegmentBlock(Properties properties) {
        super(properties);
    }

    @Override
    public void onTranslate(ServerLevel level, BlockPos pos, BlockState state, GeneWeaverBlockEntity weaver) {
        Direction port = state.getValue(PORT);
        BlockPos targetPos = pos.relative(port);
        BlockState targetState = level.getBlockState(targetPos);

        if (targetState.getBlock() instanceof AbstractGeneSegmentBlock
            || targetState.getBlock() instanceof GeneWeaverBlock) {
            return;
        }

        List<NutritionGeneSegmentBlockEntity> nutritions = GeneChain.findNearestNutritions(level, pos);
        ResourceHandler<ItemResource> container = level.getCapability(
            Capabilities.Item.BLOCK,
            targetPos,
            port.getOpposite()
        );
        if (container != null) {
            transferFromContainer(container, nutritions);
            return;
        }

        if (targetState.isAir()
            || targetState.getBlock() instanceof LiquidBlock
            || targetState.getDestroySpeed(level, targetPos) < 0f) {
            return;
        }

        List<ItemStack> drops = BreakBlockUtil.drop(level, targetPos);
        if (!level.destroyBlock(targetPos, false)) {
            return;
        }

        for (ItemStack drop : drops) {
            if (drop.isEmpty()) {
                continue;
            }
            ItemStack remainder = insertIntoNutritions(drop, nutritions);
            if (!remainder.isEmpty()) {
                Block.popResource(level, targetPos, remainder);
            }
        }
    }

    private static void transferFromContainer(
        ResourceHandler<ItemResource> container,
        List<NutritionGeneSegmentBlockEntity> nutritions
    ) {
        if (nutritions.isEmpty()) {
            return;
        }
        int slots = container.size();
        for (int slot = 0; slot < slots; slot++) {
            ItemResource resource = container.getResource(slot);
            int available = container.getAmountAsInt(slot);
            if (resource.isEmpty() || available <= 0) {
                continue;
            }
            ItemStack probe = resource.toStack(available);
            ItemStack remainder = insertIntoNutritions(probe, nutritions);
            int accepted = available - remainder.getCount();
            if (accepted <= 0) {
                continue;
            }
            try (Transaction tx = Transaction.openRoot()) {
                int extracted = container.extract(slot, resource, accepted, tx);
                if (extracted == accepted) {
                    tx.commit();
                } else {
                    // 容器未允许等量提取时回退营养段中已写入的数量，避免物品复制
                    rollbackInserted(nutritions, resource, accepted - extracted);
                    if (extracted > 0) {
                        tx.commit();
                    }
                }
            }
        }
    }

    private static void rollbackInserted(
        List<NutritionGeneSegmentBlockEntity> nutritions,
        ItemResource resource,
        int excess
    ) {
        if (excess <= 0) {
            return;
        }
        int remaining = excess;
        ItemStack template = resource.toStack(1);
        for (int i = nutritions.size() - 1; i >= 0 && remaining > 0; i--) {
            NutritionGeneSegmentBlockEntity nutrition = nutritions.get(i);
            for (int slot = nutrition.getContainerSize() - 1; slot >= 0 && remaining > 0; slot--) {
                ItemStack stack = nutrition.getItem(slot);
                if (!stack.isEmpty() && ItemStack.isSameItemSameComponents(stack, template)) {
                    int take = Math.min(remaining, stack.getCount());
                    stack.shrink(take);
                    if (stack.isEmpty()) {
                        nutrition.setItem(slot, ItemStack.EMPTY);
                    } else {
                        nutrition.setChanged();
                    }
                    remaining -= take;
                }
            }
        }
    }

    private static ItemStack insertIntoNutritions(
        ItemStack stack,
        List<NutritionGeneSegmentBlockEntity> nutritions
    ) {
        ItemStack remaining = stack.copy();
        for (NutritionGeneSegmentBlockEntity nutrition : nutritions) {
            if (remaining.isEmpty()) {
                break;
            }
            remaining = nutrition.insertStack(remaining);
        }
        return remaining;
    }
}
