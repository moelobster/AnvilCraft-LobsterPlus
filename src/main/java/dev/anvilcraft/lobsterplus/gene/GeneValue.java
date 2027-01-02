package dev.anvilcraft.lobsterplus.gene;

import net.minecraft.world.item.ItemStack;
import org.jspecify.annotations.NullMarked;

/**
 * 基因链内传递的统一值封装，可表示有限浮点数或单个物品模板。
 */
@NullMarked
public record GeneValue(Kind kind, double number, ItemStack item) {
    public enum Kind {
        NUMBER,
        ITEM
    }

    public static final GeneValue ZERO = new GeneValue(Kind.NUMBER, 0d, ItemStack.EMPTY);

    public static GeneValue ofNumber(double value) {
        if (!Double.isFinite(value)) {
            return ZERO;
        }
        return new GeneValue(Kind.NUMBER, value == 0d ? 0d : value, ItemStack.EMPTY);
    }

    public static GeneValue ofItem(ItemStack stack) {
        if (stack.isEmpty()) {
            return ZERO;
        }
        return new GeneValue(Kind.ITEM, 0d, stack.copyWithCount(1));
    }

    public double asNumberOrZero() {
        if (this.kind != Kind.NUMBER || !Double.isFinite(this.number)) {
            return 0d;
        }
        return this.number == 0d ? 0d : this.number;
    }

    public ItemStack asItemOrEmpty() {
        if (this.kind != Kind.ITEM || this.item.isEmpty()) {
            return ItemStack.EMPTY;
        }
        return this.item.copyWithCount(1);
    }
}
