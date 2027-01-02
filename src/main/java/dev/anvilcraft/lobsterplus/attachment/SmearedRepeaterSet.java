package dev.anvilcraft.lobsterplus.attachment;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import org.jspecify.annotations.NullMarked;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * 区块内被糊上虾滑并锁定的红石中继器坐标集合。
 * 所有写入和查询均归一化为不可变 BlockPos，防止 MutableBlockPos 污染集合。
 */
@NullMarked
public final class SmearedRepeaterSet {
    public static final MapCodec<SmearedRepeaterSet> MAP_CODEC = BlockPos.CODEC
        .listOf()
        .xmap(SmearedRepeaterSet::fromList, SmearedRepeaterSet::toList)
        .fieldOf("positions");

    private final Set<BlockPos> positions;

    public SmearedRepeaterSet() {
        this.positions = new HashSet<>();
    }

    private SmearedRepeaterSet(Set<BlockPos> positions) {
        this.positions = positions;
    }

    public static SmearedRepeaterSet fromList(List<BlockPos> list) {
        Set<BlockPos> set = new HashSet<>(list.size());
        for (BlockPos pos : list) {
            set.add(pos.immutable());
        }
        return new SmearedRepeaterSet(set);
    }

    public List<BlockPos> toList() {
        return new ArrayList<>(this.positions);
    }

    public boolean contains(BlockPos pos) {
        return this.positions.contains(pos.immutable());
    }

    public boolean add(BlockPos pos) {
        return this.positions.add(pos.immutable());
    }

    public boolean remove(BlockPos pos) {
        return this.positions.remove(pos.immutable());
    }

    public boolean isEmpty() {
        return this.positions.isEmpty();
    }
}
