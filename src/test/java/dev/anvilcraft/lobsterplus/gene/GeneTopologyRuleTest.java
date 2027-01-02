package dev.anvilcraft.lobsterplus.gene;

import dev.anvilcraft.lobsterplus.block.gene.GeneConnection;
import dev.anvilcraft.lobsterplus.item.component.GeneBindingData;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * 验证基因段方向枚举、端口候选集与湿件核心有序绑定切换逻辑。
 */
class GeneTopologyRuleTest {
    @Test
    void directionRoundTripAndPortAvailability() {
        assertNull(GeneConnection.NONE.toDirection());
        assertFalse(GeneConnection.NONE.isConnected());
        assertEquals(GeneConnection.NONE, GeneConnection.fromDirection(null));

        for (Direction dir : Direction.values()) {
            GeneConnection conn = GeneConnection.fromDirection(dir);
            assertTrue(conn.isConnected());
            assertEquals(dir, conn.toDirection());

            List<Direction> sides = GeneConnection.sideDirections(dir);
            assertEquals(4, sides.size());
            assertFalse(sides.contains(dir));
            assertFalse(sides.contains(dir.getOpposite()));
        }

        List<Direction> available = GeneConnection.availablePortDirections(Direction.NORTH, GeneConnection.EAST);
        assertEquals(4, available.size());
        assertFalse(available.contains(Direction.NORTH));
        assertFalse(available.contains(Direction.EAST));

        Direction cycled = GeneConnection.nextAvailablePort(available.getLast(), Direction.NORTH, GeneConnection.EAST);
        assertEquals(available.getFirst(), cycled);
    }

    @Test
    void orderedPairTogglePreservesOrderAndPromotesSecond() {
        BlockPos p1 = new BlockPos(1, 2, 3);
        BlockPos p2 = new BlockPos(4, 5, 6);
        BlockPos p3 = new BlockPos(7, 8, 9);

        GeneBindingData.ToggleResult r1 = GeneBindingData.EMPTY.toggleOrderedPair(p1);
        assertEquals(GeneBindingData.ToggleAction.BOUND_FIRST, r1.action());
        assertEquals(Optional.of(p1), r1.data().first());
        assertEquals(Optional.empty(), r1.data().second());

        GeneBindingData.ToggleResult r2 = r1.data().toggleOrderedPair(p2);
        assertEquals(GeneBindingData.ToggleAction.BOUND_SECOND, r2.action());
        assertEquals(Optional.of(p1), r2.data().first());
        assertEquals(Optional.of(p2), r2.data().second());

        GeneBindingData.ToggleResult rFull = r2.data().toggleOrderedPair(p3);
        assertEquals(GeneBindingData.ToggleAction.FULL, rFull.action());
        assertEquals(r2.data(), rFull.data());

        // 取消第一槽位后，原第二槽位自动前移为第一槽位
        GeneBindingData.ToggleResult rUnbindFirst = r2.data().toggleOrderedPair(p1);
        assertEquals(GeneBindingData.ToggleAction.REMOVED, rUnbindFirst.action());
        assertEquals(Optional.of(p2), rUnbindFirst.data().first());
        assertEquals(Optional.empty(), rUnbindFirst.data().second());

        GeneBindingData.ToggleResult rUnbindRemaining = rUnbindFirst.data().toggleOrderedPair(p2);
        assertEquals(GeneBindingData.ToggleAction.REMOVED, rUnbindRemaining.action());
        assertTrue(rUnbindRemaining.data().isEmpty());
    }
}
