package dev.anvilcraft.lobsterplus.item.component;

import com.mojang.serialization.Codec;
import dev.anvilcraft.lobsterplus.init.ModItems;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

/**
 * 调料罐内部有序调味料存储组件，严格按先入先出顺序保存最多 64 个调味料。
 */
@NullMarked
public final class SeasoningJarContents {
    public static final int MAX_CAPACITY = 64;
    public static final SeasoningJarContents EMPTY = new SeasoningJarContents(List.of());

    public static final Codec<SeasoningJarContents> CODEC = ItemStackTemplate.CODEC.listOf()
        .xmap(SeasoningJarContents::of, SeasoningJarContents::entries);

    public static final StreamCodec<RegistryFriendlyByteBuf, SeasoningJarContents> STREAM_CODEC =
        ItemStackTemplate.STREAM_CODEC.apply(ByteBufCodecs.list())
            .map(SeasoningJarContents::of, SeasoningJarContents::entries);

    private final List<ItemStackTemplate> entries;
    private final int totalCount;

    private SeasoningJarContents(List<ItemStackTemplate> entries) {
        List<ItemStackTemplate> normalized = new ArrayList<>();
        int count = 0;
        for (ItemStackTemplate entry : entries) {
            if (entry.count() <= 0 || entry.item().value() != ModItems.SEASONING.get()) {
                continue;
            }
            int remaining = MAX_CAPACITY - count;
            if (remaining <= 0) {
                break;
            }
            int accepted = Math.min(entry.count(), remaining);
            appendNormalized(normalized, entry.withCount(accepted));
            count += accepted;
        }
        this.entries = normalized.isEmpty() ? List.of() : List.copyOf(normalized);
        this.totalCount = count;
    }

    public static SeasoningJarContents of(List<ItemStackTemplate> entries) {
        if (entries.isEmpty()) {
            return EMPTY;
        }
        SeasoningJarContents contents = new SeasoningJarContents(entries);
        return contents.isEmpty() ? EMPTY : contents;
    }

    private static void appendNormalized(List<ItemStackTemplate> target, ItemStackTemplate addition) {
        if (!target.isEmpty()) {
            int lastIndex = target.size() - 1;
            ItemStackTemplate last = target.get(lastIndex);
            if (isSameTemplate(last, addition)) {
                target.set(lastIndex, last.withCount(last.count() + addition.count()));
                return;
            }
        }
        target.add(addition);
    }

    private static boolean isSameTemplate(ItemStackTemplate a, ItemStackTemplate b) {
        return a.item().equals(b.item()) && a.components().equals(b.components());
    }

    public List<ItemStackTemplate> entries() {
        return this.entries;
    }

    public int totalCount() {
        return this.totalCount;
    }

    public int remainingCapacity() {
        return Math.max(0, MAX_CAPACITY - this.totalCount);
    }

    public boolean isEmpty() {
        return this.totalCount == 0;
    }

    /**
     * 查看队列头部的第 1 个调味料，不修改存储内容。
     */
    public ItemStack peekFirst() {
        if (this.entries.isEmpty()) {
            return ItemStack.EMPTY;
        }
        return this.entries.getFirst().withCount(1).create();
    }

    /**
     * 向队列尾部追加调味料，返回插入后的新组件与实际写入数量。
     */
    public InsertResult insert(ItemStack stack) {
        if (stack.isEmpty() || !stack.is(ModItems.SEASONING.get())) {
            return new InsertResult(this, 0);
        }
        int accepted = Math.min(stack.getCount(), this.remainingCapacity());
        if (accepted <= 0) {
            return new InsertResult(this, 0);
        }
        List<ItemStackTemplate> next = new ArrayList<>(this.entries);
        appendNormalized(next, ItemStackTemplate.fromNonEmptyStack(stack).withCount(accepted));
        return new InsertResult(new SeasoningJarContents(next), accepted);
    }

    /**
     * 从队列头部按顺序取出 1 个调味料，返回取出后的新组件与取出的物品。
     */
    public RemoveResult removeFirst() {
        if (this.entries.isEmpty()) {
            return new RemoveResult(this, ItemStack.EMPTY);
        }
        List<ItemStackTemplate> next = new ArrayList<>(this.entries);
        ItemStackTemplate head = next.getFirst();
        ItemStack removed = head.withCount(1).create();
        if (head.count() > 1) {
            next.set(0, head.withCount(head.count() - 1));
        } else {
            next.removeFirst();
        }
        return new RemoveResult(next.isEmpty() ? EMPTY : new SeasoningJarContents(next), removed);
    }

    @Override
    public boolean equals(@Nullable Object obj) {
        if (this == obj) {
            return true;
        }
        if (!(obj instanceof SeasoningJarContents other)) {
            return false;
        }
        return this.entries.equals(other.entries);
    }

    @Override
    public int hashCode() {
        return this.entries.hashCode();
    }

    public record InsertResult(SeasoningJarContents contents, int insertedCount) {
    }

    public record RemoveResult(SeasoningJarContents contents, ItemStack removed) {
    }
}
