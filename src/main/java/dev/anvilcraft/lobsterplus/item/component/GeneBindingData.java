package dev.anvilcraft.lobsterplus.item.component;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.netty.buffer.ByteBuf;
import net.minecraft.core.BlockPos;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import org.jspecify.annotations.NullMarked;

import java.util.Optional;

/**
 * 手持基因段物品记录的目标坐标绑定组件，最多保存主次两个方块坐标并同步至客户端渲染高亮线框。
 */
@NullMarked
public record GeneBindingData(Optional<BlockPos> first, Optional<BlockPos> second) {
    public static final GeneBindingData EMPTY = new GeneBindingData(Optional.empty(), Optional.empty());

    public static final Codec<GeneBindingData> CODEC = RecordCodecBuilder.create(instance -> instance.group(
        BlockPos.CODEC.optionalFieldOf("first").forGetter(GeneBindingData::first),
        BlockPos.CODEC.optionalFieldOf("second").forGetter(GeneBindingData::second)
    ).apply(instance, GeneBindingData::new));

    public static final StreamCodec<ByteBuf, GeneBindingData> STREAM_CODEC = StreamCodec.composite(
        ByteBufCodecs.optional(BlockPos.STREAM_CODEC),
        GeneBindingData::first,
        ByteBufCodecs.optional(BlockPos.STREAM_CODEC),
        GeneBindingData::second,
        GeneBindingData::new
    );

    public boolean isEmpty() {
        return this.first.isEmpty() && this.second.isEmpty();
    }

    public int count() {
        return (this.first.isPresent() ? 1 : 0) + (this.second.isPresent() ? 1 : 0);
    }

    public GeneBindingData withFirst(BlockPos pos) {
        return new GeneBindingData(Optional.of(pos.immutable()), this.second);
    }

    public GeneBindingData withSecond(BlockPos pos) {
        return new GeneBindingData(this.first, Optional.of(pos.immutable()));
    }

    /**
     * 湿件核心专用的有序双槽切换：若目标已绑定则取消并前移后续槽位；否则按顺序填入空闲槽位。
     */
    public ToggleResult toggleOrderedPair(BlockPos pos) {
        BlockPos immutable = pos.immutable();
        if (this.first.isPresent() && this.first.get().equals(immutable)) {
            return new ToggleResult(
                new GeneBindingData(this.second, Optional.empty()),
                ToggleAction.REMOVED
            );
        }
        if (this.second.isPresent() && this.second.get().equals(immutable)) {
            return new ToggleResult(
                new GeneBindingData(this.first, Optional.empty()),
                ToggleAction.REMOVED
            );
        }
        if (this.first.isEmpty()) {
            return new ToggleResult(
                new GeneBindingData(Optional.of(immutable), this.second),
                ToggleAction.BOUND_FIRST
            );
        }
        if (this.second.isEmpty()) {
            return new ToggleResult(
                new GeneBindingData(this.first, Optional.of(immutable)),
                ToggleAction.BOUND_SECOND
            );
        }
        return new ToggleResult(this, ToggleAction.FULL);
    }

    public enum ToggleAction {
        BOUND_FIRST,
        BOUND_SECOND,
        REMOVED,
        FULL
    }

    public record ToggleResult(GeneBindingData data, ToggleAction action) {
    }
}
