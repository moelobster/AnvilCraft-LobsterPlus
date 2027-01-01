package dev.anvilcraft.lobsterplus.block.entity;

import dev.dubhe.anvilcraft.block.entity.HasMobBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;

/**
 * 巨型树脂块主部件（MID_CENTER）方块实体，用于保存并同步内部捕获的生物。
 */
@NullMarked
public class GiantResinBlockEntity extends HasMobBlockEntity {
    public GiantResinBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    protected @Nullable Entity createDefaultEntity(Level level) {
        return null;
    }
}
