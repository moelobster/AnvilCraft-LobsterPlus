package dev.anvilcraft.lobsterplus.block.gene;

import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.util.StringRepresentable;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

/**
 * 基因段下游连接方向枚举，包含无连接及 6 个三维方向。
 */
@NullMarked
public enum GeneConnection implements StringRepresentable {
    NONE("none", null),
    DOWN("down", Direction.DOWN),
    UP("up", Direction.UP),
    NORTH("north", Direction.NORTH),
    SOUTH("south", Direction.SOUTH),
    WEST("west", Direction.WEST),
    EAST("east", Direction.EAST);

    private final String serializedName;
    private final @Nullable Direction direction;

    GeneConnection(String serializedName, @Nullable Direction direction) {
        this.serializedName = serializedName;
        this.direction = direction;
    }

    @Override
    public String getSerializedName() {
        return this.serializedName;
    }

    public @Nullable Direction toDirection() {
        return this.direction;
    }

    public boolean isConnected() {
        return this.direction != null;
    }

    public static GeneConnection fromDirection(@Nullable Direction direction) {
        if (direction == null) {
            return NONE;
        }
        return switch (direction) {
            case DOWN -> DOWN;
            case UP -> UP;
            case NORTH -> NORTH;
            case SOUTH -> SOUTH;
            case WEST -> WEST;
            case EAST -> EAST;
        };
    }

    /**
     * 列出除 {@code facing} 与其反方向之外的 4 个侧面方向，供进食或排泄端口放置时随机选取。
     */
    public static List<Direction> sideDirections(Direction facing) {
        Direction opposite = facing.getOpposite();
        List<Direction> result = new ArrayList<>(4);
        for (Direction dir : Direction.values()) {
            if (dir != facing && dir != opposite) {
                result.add(dir);
            }
        }
        return result;
    }

    /**
     * 列出当前未被上游 {@code facing} 与下游 {@code next} 占用的全部合法端口方向。
     */
    public static List<Direction> availablePortDirections(Direction facing, GeneConnection next) {
        Direction nextDir = next.toDirection();
        List<Direction> result = new ArrayList<>(5);
        for (Direction dir : Direction.values()) {
            if (dir != facing && dir != nextDir) {
                result.add(dir);
            }
        }
        return result;
    }

    public static Direction randomSideDirection(Direction facing, RandomSource random) {
        List<Direction> candidates = sideDirections(facing);
        return candidates.get(random.nextInt(candidates.size()));
    }

    public static Direction randomAvailablePort(Direction facing, GeneConnection next, RandomSource random) {
        List<Direction> candidates = availablePortDirections(facing, next);
        return candidates.get(random.nextInt(candidates.size()));
    }

    public static Direction nextAvailablePort(Direction currentPort, Direction facing, GeneConnection next) {
        List<Direction> candidates = availablePortDirections(facing, next);
        int idx = candidates.indexOf(currentPort);
        if (idx < 0) {
            return candidates.getFirst();
        }
        return candidates.get((idx + 1) % candidates.size());
    }
}
