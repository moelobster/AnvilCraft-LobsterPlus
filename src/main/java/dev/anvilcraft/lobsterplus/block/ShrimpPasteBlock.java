package dev.anvilcraft.lobsterplus.block;

import net.minecraft.world.level.block.Block;
import org.jspecify.annotations.NullMarked;

/**
 * 虾滑块，实体在其上方移动时保持水平移动动量。
 */
@NullMarked
public class ShrimpPasteBlock extends Block {
    public ShrimpPasteBlock(Properties properties) {
        super(properties);
    }
}
