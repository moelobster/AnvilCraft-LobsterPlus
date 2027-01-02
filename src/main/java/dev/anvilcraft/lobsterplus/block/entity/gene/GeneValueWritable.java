package dev.anvilcraft.lobsterplus.block.entity.gene;

import dev.anvilcraft.lobsterplus.gene.GeneValue;
import org.jspecify.annotations.NullMarked;

/**
 * 可被基因段 - 修正写入数据的方块实体接口。
 */
@NullMarked
public interface GeneValueWritable {
    void writeGeneValue(GeneValue value);
}
