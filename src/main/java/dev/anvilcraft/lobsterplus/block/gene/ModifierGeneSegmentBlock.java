package dev.anvilcraft.lobsterplus.block.gene;

import org.jspecify.annotations.NullMarked;

/**
 * 基因段 - 修饰方块，作为链路结构占位段，支持副手持虾滑杖时由其他基因段原位替换。
 */
@NullMarked
public class ModifierGeneSegmentBlock extends AbstractGeneSegmentBlock {
    public ModifierGeneSegmentBlock(Properties properties) {
        super(properties);
    }
}
