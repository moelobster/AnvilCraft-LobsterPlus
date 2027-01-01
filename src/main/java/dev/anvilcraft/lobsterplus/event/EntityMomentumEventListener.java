package dev.anvilcraft.lobsterplus.event;

import dev.anvilcraft.lobsterplus.LobsterPlus;
import dev.anvilcraft.lobsterplus.physics.HorizontalMomentum;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.EntityTickEvent;
import org.jspecify.annotations.NullMarked;

import java.util.Map;
import java.util.WeakHashMap;

/**
 * 为非生物实体（如掉落物、船、矿车等）在动量保持方块上维持水平移动动量。
 */
@NullMarked
@EventBusSubscriber(modid = LobsterPlus.MOD_ID)
public class EntityMomentumEventListener {
    private static final double MIN_SPEED_SQ = 1.0E-6;
    private static final ThreadLocal<Map<Entity, Vec3>> PREVIOUS_HORIZONTAL_VELOCITY =
        ThreadLocal.withInitial(WeakHashMap::new);

    @SubscribeEvent
    public static void onEntityTickPre(EntityTickEvent.Pre event) {
        Entity entity = event.getEntity();
        if (entity instanceof LivingEntity) {
            return;
        }
        Map<Entity, Vec3> velocityMap = PREVIOUS_HORIZONTAL_VELOCITY.get();
        if (HorizontalMomentum.isOnMomentumBlock(entity)) {
            Vec3 movement = entity.getDeltaMovement();
            double horizontalSpeedSq = movement.x * movement.x + movement.z * movement.z;
            if (horizontalSpeedSq > MIN_SPEED_SQ) {
                velocityMap.put(entity, new Vec3(movement.x, 0.0, movement.z));
                return;
            }
        }
        velocityMap.remove(entity);
    }

    @SubscribeEvent
    public static void onEntityTickPost(EntityTickEvent.Post event) {
        Entity entity = event.getEntity();
        if (entity instanceof LivingEntity) {
            return;
        }
        Vec3 previous = PREVIOUS_HORIZONTAL_VELOCITY.get().remove(entity);
        if (previous == null || entity.horizontalCollision || !HorizontalMomentum.isOnMomentumBlock(entity)) {
            return;
        }
        Vec3 current = entity.getDeltaMovement();
        double prevSpeedSq = previous.x * previous.x + previous.z * previous.z;
        double currSpeedSq = current.x * current.x + current.z * current.z;
        if (currSpeedSq < prevSpeedSq) {
            if (currSpeedSq > MIN_SPEED_SQ) {
                double scale = Math.sqrt(prevSpeedSq / currSpeedSq);
                entity.setDeltaMovement(current.x * scale, current.y, current.z * scale);
            } else {
                entity.setDeltaMovement(previous.x, current.y, previous.z);
            }
        }
    }
}
