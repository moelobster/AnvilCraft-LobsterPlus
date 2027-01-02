package dev.anvilcraft.lobsterplus.block.gene;

import dev.anvilcraft.lobsterplus.block.entity.GeneWeaverBlockEntity;
import dev.anvilcraft.lobsterplus.block.entity.gene.MemoryGeneSegmentBlockEntity;
import dev.anvilcraft.lobsterplus.gene.GeneChain;
import dev.anvilcraft.lobsterplus.init.ModBlockEntities;
import dev.anvilcraft.lobsterplus.item.component.GeneBindingData;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;

/**
 * 基因段 - 记忆方块，支持默认编号命名、命名牌重命名与同链重名禁止校验。
 */
@NullMarked
public class MemoryGeneSegmentBlock extends AbstractGeneSegmentBlock implements EntityBlock {
    public MemoryGeneSegmentBlock(Properties properties) {
        super(properties);
    }

    @Override
    public @Nullable BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return ModBlockEntities.MEMORY_GENE_SEGMENT.create(pos, state);
    }

    @Override
    public void onSegmentPlaced(Level level, BlockPos pos, BlockState state, GeneBindingData binding) {
        if (level.isClientSide()) {
            return;
        }
        if (level.getBlockEntity(pos) instanceof MemoryGeneSegmentBlockEntity memory) {
            memory.setMemoryName(GeneChain.allocateDefaultMemoryName(level, pos));
        }
    }

    @Override
    public void onTranslate(ServerLevel level, BlockPos pos, BlockState state, GeneWeaverBlockEntity weaver) {
        if (level.getBlockEntity(pos) instanceof MemoryGeneSegmentBlockEntity memory) {
            memory.activate();
        }
    }

    @Override
    protected InteractionResult useItemOn(
        ItemStack stack,
        BlockState state,
        Level level,
        BlockPos pos,
        Player player,
        InteractionHand hand,
        BlockHitResult hitResult
    ) {
        if (!stack.is(Items.NAME_TAG) || !stack.has(DataComponents.CUSTOM_NAME)) {
            return InteractionResult.TRY_WITH_EMPTY_HAND;
        }
        if (level.isClientSide()) {
            return InteractionResult.SUCCESS;
        }
        String newName = stack.getHoverName().getString().trim();
        if (newName.isEmpty()) {
            return InteractionResult.CONSUME;
        }
        if (!(level.getBlockEntity(pos) instanceof MemoryGeneSegmentBlockEntity memory)) {
            return InteractionResult.PASS;
        }
        if (GeneChain.isMemoryNameTaken(level, pos, newName)) {
            player.sendOverlayMessage(
                Component.translatable("message.anvilcraft_lobsterplus.gene.memory_duplicate_name", newName)
            );
            return InteractionResult.CONSUME;
        }
        memory.setMemoryName(newName);
        if (!player.hasInfiniteMaterials()) {
            stack.shrink(1);
        }
        level.playSound(null, pos, SoundEvents.ANVIL_USE, SoundSource.BLOCKS, 0.5f, 1.4f);
        player.sendOverlayMessage(
            Component.translatable("message.anvilcraft_lobsterplus.gene.memory_renamed", newName)
        );
        return InteractionResult.SUCCESS_SERVER;
    }
}
