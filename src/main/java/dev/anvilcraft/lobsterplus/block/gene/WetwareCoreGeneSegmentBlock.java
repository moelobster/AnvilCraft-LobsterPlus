package dev.anvilcraft.lobsterplus.block.gene;

import dev.anvilcraft.lobsterplus.block.entity.GeneWeaverBlockEntity;
import dev.anvilcraft.lobsterplus.block.entity.gene.WetwareCoreGeneSegmentBlockEntity;
import dev.anvilcraft.lobsterplus.gene.WetwareOperator;
import dev.anvilcraft.lobsterplus.init.ModBlockEntities;
import dev.anvilcraft.lobsterplus.init.ModItems;
import dev.anvilcraft.lobsterplus.item.GeneSegmentBlockItem;
import dev.anvilcraft.lobsterplus.item.component.GeneBindingData;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;

/**
 * 基因段 - 湿件核心方块，右键循环切换一元或二元运算符并在外表面渲染符号。
 */
@NullMarked
public class WetwareCoreGeneSegmentBlock extends AbstractGeneSegmentBlock implements EntityBlock {
    public WetwareCoreGeneSegmentBlock(Properties properties) {
        super(properties);
    }

    @Override
    public @Nullable BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return ModBlockEntities.WETWARE_CORE_GENE_SEGMENT.create(pos, state);
    }

    @Override
    public void onSegmentPlaced(Level level, BlockPos pos, BlockState state, GeneBindingData binding) {
        if (level.isClientSide()) {
            return;
        }
        if (level.getBlockEntity(pos) instanceof WetwareCoreGeneSegmentBlockEntity core) {
            core.applyBinding(binding);
        }
    }

    @Override
    public void onTranslate(ServerLevel level, BlockPos pos, BlockState state, GeneWeaverBlockEntity weaver) {
        if (level.getBlockEntity(pos) instanceof WetwareCoreGeneSegmentBlockEntity core) {
            core.execute(level);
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
        if (stack.getItem() instanceof GeneSegmentBlockItem || stack.is(ModItems.SHRIMP_PASTE_STAFF)) {
            return InteractionResult.PASS;
        }
        return InteractionResult.TRY_WITH_EMPTY_HAND;
    }

    @Override
    protected InteractionResult useWithoutItem(
        BlockState state,
        Level level,
        BlockPos pos,
        Player player,
        BlockHitResult hitResult
    ) {
        if (player.isSecondaryUseActive()) {
            return InteractionResult.PASS;
        }
        if (level.isClientSide()) {
            return InteractionResult.SUCCESS;
        }
        if (level.getBlockEntity(pos) instanceof WetwareCoreGeneSegmentBlockEntity core) {
            WetwareOperator next = core.cycleOperator();
            level.playSound(null, pos, SoundEvents.UI_BUTTON_CLICK.value(), SoundSource.BLOCKS, 0.5f, 1.35f);
            player.sendOverlayMessage(
                Component.translatable("message.anvilcraft_lobsterplus.gene.wetware_operator", next.symbol())
            );
            return InteractionResult.SUCCESS_SERVER;
        }
        return InteractionResult.PASS;
    }
}
