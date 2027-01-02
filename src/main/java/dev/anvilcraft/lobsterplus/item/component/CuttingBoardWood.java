package dev.anvilcraft.lobsterplus.item.component;

import com.mojang.serialization.Codec;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;

/**
 * 菜板所用去皮原木的不可变数据组件包装，满足 1.21.1 DataComponent 的不可变性与相等性校验。
 */
@NullMarked
public final class CuttingBoardWood {
    public static final CuttingBoardWood DEFAULT = new CuttingBoardWood(new ItemStack(Items.STRIPPED_OAK_LOG));

    public static final Codec<CuttingBoardWood> CODEC = ItemStack.SINGLE_ITEM_CODEC
        .xmap(CuttingBoardWood::of, CuttingBoardWood::create);

    public static final StreamCodec<RegistryFriendlyByteBuf, CuttingBoardWood> STREAM_CODEC = ItemStack.STREAM_CODEC
        .map(CuttingBoardWood::of, CuttingBoardWood::create);

    private final ItemStack stack;

    private CuttingBoardWood(ItemStack stack) {
        this.stack = stack.isEmpty() ? new ItemStack(Items.STRIPPED_OAK_LOG) : stack.copyWithCount(1);
    }

    public static CuttingBoardWood of(ItemStack stack) {
        if (stack.isEmpty()) {
            return DEFAULT;
        }
        return new CuttingBoardWood(stack);
    }

    public ItemStack create() {
        return this.stack.copy();
    }

    @Override
    public boolean equals(@Nullable Object obj) {
        if (this == obj) {
            return true;
        }
        if (!(obj instanceof CuttingBoardWood other)) {
            return false;
        }
        return ItemStack.isSameItemSameComponents(this.stack, other.stack);
    }

    @Override
    public int hashCode() {
        return ItemStack.hashItemAndComponents(this.stack);
    }
}
