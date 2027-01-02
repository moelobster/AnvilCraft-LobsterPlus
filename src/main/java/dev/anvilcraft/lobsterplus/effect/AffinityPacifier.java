package dev.anvilcraft.lobsterplus.effect;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityReference;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.NeutralMob;
import net.minecraft.world.entity.ai.Brain;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.monster.warden.Warden;
import net.minecraft.world.entity.player.Player;
import org.jspecify.annotations.NullMarked;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * 亲和效果的生物仇恨清除器，用于立即解除敌对与中立生物对携带玩家的攻击与激怒记忆。
 */
@NullMarked
public final class AffinityPacifier {
    private static final double PACIFY_RADIUS = 32d;

    private AffinityPacifier() {
    }

    public static void pacifyNearbyMobs(ServerLevel level, Player player) {
        List<Mob> mobs = level.getEntitiesOfClass(Mob.class, player.getBoundingBox().inflate(PACIFY_RADIUS));
        for (Mob mob : mobs) {
            pacifyMobAgainst(mob, player);
        }
    }

    public static void pacifyMobAgainst(Mob mob, Player player) {
        if (mob.getTarget() == player) {
            mob.setTarget(null);
        }
        if (mob.getLastHurtByMob() == player) {
            mob.setLastHurtByMob(null);
        }
        if (mob instanceof NeutralMob neutral) {
            EntityReference<LivingEntity> angerTarget = neutral.getPersistentAngerTarget();
            if (angerTarget != null && angerTarget.matches(player)) {
                neutral.stopBeingAngry();
            }
        }
        if (mob instanceof Warden warden) {
            warden.clearAnger(player);
        }

        Brain<?> brain = mob.getBrain();
        eraseEntityMemoryIfMatches(brain, MemoryModuleType.ATTACK_TARGET, player);
        eraseEntityMemoryIfMatches(brain, MemoryModuleType.ROAR_TARGET, player);
        eraseEntityMemoryIfMatches(brain, MemoryModuleType.NEAREST_ATTACKABLE, player);
        if (brain.hasMemoryValue(MemoryModuleType.ANGRY_AT)) {
            Optional<UUID> angryAt = brain.getMemory(MemoryModuleType.ANGRY_AT);
            if (angryAt.isPresent() && angryAt.get().equals(player.getUUID())) {
                brain.eraseMemory(MemoryModuleType.ANGRY_AT);
            }
        }
    }

    private static void eraseEntityMemoryIfMatches(
        Brain<?> brain,
        MemoryModuleType<? extends LivingEntity> memoryType,
        Player player
    ) {
        if (brain.hasMemoryValue(memoryType)) {
            Optional<? extends LivingEntity> value = brain.getMemory(memoryType);
            if (value.isPresent() && value.get() == player) {
                brain.eraseMemory(memoryType);
            }
        }
    }
}
