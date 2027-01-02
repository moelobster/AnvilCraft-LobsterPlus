package dev.anvilcraft.lobsterplus.block.entity.gene;

import dev.anvilcraft.lobsterplus.gene.GeneValue;
import org.jspecify.annotations.NullMarked;

/**
 * 可被基因段 - 修正或湿件核心读取数据的方块实体接口。
 */
@NullMarked
public interface GeneValueReadable {
    GeneValue readGeneValue();
}
