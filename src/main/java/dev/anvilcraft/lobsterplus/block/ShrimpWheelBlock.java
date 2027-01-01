package dev.anvilcraft.lobsterplus.block;

import dev.anvilcraft.lobsterplus.init.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.GrindstoneMenu;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.GrindstoneBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.AttachFace;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;

/**
 * 虾轮，完整支持砂轮交互界面，在非底面朝上（FACE != CEILING）时为上方移动的实体保持水平移动动量。
 */
@NullMarked
public class ShrimpWheelBlock extends GrindstoneBlock {
    private static final Component CONTAINER_TITLE = Component.translatable("container.grindstone_title");

    public ShrimpWheelBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected MenuProvider getMenuProvider(BlockState state, Level level, BlockPos pos) {
        return new SimpleMenuProvider(
            (containerId, inventory, player) -> new ShrimpWheelMenu(
                containerId,
                inventory,
                ContainerLevelAccess.create(level, pos)
            ),
            CONTAINER_TITLE
        );
    }

    @Override
    public float getFriction(BlockState state, LevelReader level, BlockPos pos, @Nullable Entity entity) {
        if (state.getValue(FACE) != AttachFace.CEILING) {
            return 0.989f;
        }
        return super.getFriction(state, level, pos, entity);
    }

    private static final class ShrimpWheelMenu extends GrindstoneMenu {
        private final ContainerLevelAccess wheelAccess;

        private ShrimpWheelMenu(int containerId, Inventory playerInventory, ContainerLevelAccess access) {
            super(containerId, playerInventory, access);
            this.wheelAccess = access;
        }

        @Override
        public boolean stillValid(Player player) {
            return stillValid(this.wheelAccess, player, ModBlocks.SHRIMP_WHEEL.get());
        }
    }
}
