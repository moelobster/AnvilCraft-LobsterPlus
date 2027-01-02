package dev.anvilcraft.lobsterplus.event.anvil;

import dev.anvilcraft.lobsterplus.LobsterPlus;
import dev.anvilcraft.lobsterplus.block.LobsterAnvilBlock;
import dev.anvilcraft.lobsterplus.block.ShrimpWheelBlock;
import dev.anvilcraft.lobsterplus.init.ModBlocks;
import dev.anvilcraft.lobsterplus.physics.BounceKinematics;
import dev.dubhe.anvilcraft.AnvilCraft;
import dev.dubhe.anvilcraft.api.event.AnvilEvent;
import dev.dubhe.anvilcraft.block.GiantAnvilBlock;
import dev.dubhe.anvilcraft.entity.FallingGiantAnvilEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.FallingBlockEntity;
import net.minecraft.world.entity.monster.Drowned;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.entity.monster.ZombieVillager;
import net.minecraft.world.entity.monster.ZombifiedPiglin;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.WeatheringCopper;
import net.minecraft.world.level.block.piston.PistonBaseBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.AttachFace;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import org.jspecify.annotations.NullMarked;

import java.util.Optional;

@NullMarked
@EventBusSubscriber(modid = LobsterPlus.MOD_ID)
public class AnvilEventListener {
    @SubscribeEvent
    public static void onAnvilHurtEntity(AnvilEvent.HurtEntity event) {
        Entity hurtedEntity = event.getHurtedEntity();
        if (!(hurtedEntity instanceof LivingEntity entity)) {
            return;
        }
        if (!(hurtedEntity.level() instanceof ServerLevel serverLevel)) {
            return;
        }
        if (!(entity instanceof Zombie zombie)) {
            return;
        }
        if (zombie instanceof Drowned || zombie instanceof ZombieVillager || zombie instanceof ZombifiedPiglin) {
            return;
        }
        Block block = event.getEntity().getBlockState().getBlock();
        if (!(block instanceof LobsterAnvilBlock)) {
            return;
        }
        zombie.doUnderWaterConversion();
    }

    @SubscribeEvent
    public static void onAnvilLand(AnvilEvent.OnLand event) {
        // 排除巨型铁砧派生的 9 次子落地事件，由 onGiantAnvilLand 统一处理
        if (event.getEntity() instanceof FallingGiantAnvilEntity) {
            return;
        }
        if (!(event.getLevel() instanceof ServerLevel level)) {
            return;
        }
        BlockPos pos = event.getPos();
        if (!level.getBlockState(pos.below()).is(ModBlocks.GIANT_RESIN_BLOCK)) {
            return;
        }
        int targetHeight = (int) Math.floor(event.getFallDistance() / 2d);
        if (targetHeight < 1) {
            return;
        }
        BlockState anvilState = level.getBlockState(pos);
        if (!anvilState.is(BlockTags.ANVIL)) {
            return;
        }
        event.setAnvilDamage(false);
        FallingBlockEntity bouncing = FallingBlockEntity.fall(level, pos, anvilState);
        if (anvilState.getBlock() instanceof LobsterAnvilBlock lobsterAnvil) {
            lobsterAnvil.falling(bouncing);
        } else {
            bouncing.setHurtsEntities(2f, 40);
        }
        double velocity = BounceKinematics.solveBounceVelocity(
            targetHeight,
            BounceKinematics.FALLING_BLOCK_GRAVITY,
            BounceKinematics.VERTICAL_AIR_DRAG,
            true
        );
        bouncing.setDeltaMovement(0d, velocity, 0d);
        bouncing.hurtMarked = true;
    }

    @SubscribeEvent
    public static void onGiantAnvilLand(AnvilEvent.GiantOnLand event) {
        if (!(event.getLevel() instanceof ServerLevel level)) {
            return;
        }
        BlockPos midCenterPos = event.getPos();
        if (!hasGiantResinSupport(level, midCenterPos.below(2))) {
            return;
        }
        int targetHeight = (int) Math.floor(event.getFallDistance() / 2d);
        if (targetHeight < 1) {
            return;
        }
        BlockState midCenterState = level.getBlockState(midCenterPos);
        if (!(midCenterState.getBlock() instanceof GiantAnvilBlock giantAnvil)) {
            return;
        }
        event.setAnvilDamage(false);
        giantAnvil.removePartsAndUpdate(level, midCenterPos.below());
        FallingGiantAnvilEntity bouncing = FallingGiantAnvilEntity.fall(level, midCenterPos, midCenterState, false);
        int maxFallDamage = AnvilCraft.CONFIG.world.giantAnvilMaxFallDamage;
        bouncing.setHurtsEntities(
            (float) AnvilCraft.CONFIG.world.giantAnvilFallDamagePerBlock,
            maxFallDamage == -1 ? Integer.MAX_VALUE : maxFallDamage
        );
        double velocity = BounceKinematics.solveBounceVelocity(
            targetHeight,
            BounceKinematics.FALLING_BLOCK_GRAVITY,
            BounceKinematics.VERTICAL_AIR_DRAG,
            true
        );
        bouncing.setDeltaMovement(0d, velocity, 0d);
        bouncing.hurtMarked = true;
    }

    private static boolean hasGiantResinSupport(ServerLevel level, BlockPos supportCenter) {
        for (int dx = -1; dx <= 1; dx++) {
            for (int dz = -1; dz <= 1; dz++) {
                if (level.getBlockState(supportCenter.offset(dx, 0, dz)).is(ModBlocks.GIANT_RESIN_BLOCK)) {
                    return true;
                }
            }
        }
        return false;
    }

    @SubscribeEvent
    public static void onAnvilLandShrimpWheelUnstickPiston(AnvilEvent.OnLand event) {
        if (event.getEntity() instanceof FallingGiantAnvilEntity) {
            return;
        }
        if (!(event.getLevel() instanceof ServerLevel level)) {
            return;
        }
        BlockPos wheelPos = event.getPos().below();
        BlockState wheelState = level.getBlockState(wheelPos);
        if (!wheelState.is(ModBlocks.SHRIMP_WHEEL) || wheelState.getValue(ShrimpWheelBlock.FACE) != AttachFace.CEILING) {
            return;
        }
        BlockPos pistonPos = wheelPos.below();
        BlockState pistonState = level.getBlockState(pistonPos);
        if (!pistonState.is(Blocks.STICKY_PISTON)
            || pistonState.getValue(PistonBaseBlock.FACING) != Direction.UP
            || pistonState.getValue(PistonBaseBlock.EXTENDED)) {
            return;
        }
        BlockState normalPiston = Blocks.PISTON.defaultBlockState()
            .setValue(PistonBaseBlock.FACING, pistonState.getValue(PistonBaseBlock.FACING))
            .setValue(PistonBaseBlock.EXTENDED, false);
        level.setBlockAndUpdate(pistonPos, normalPiston);
    }

    @SubscribeEvent(priority = EventPriority.LOW)
    public static void onShrimpWheelSmearModdedCopper(AnvilEvent.OnLand event) {
        if (!(event.getLevel() instanceof ServerLevel level)) {
            return;
        }
        BlockPos pos = event.getPos();
        if (!level.getBlockState(pos.below()).is(ModBlocks.SHRIMP_WHEEL)) {
            return;
        }
        BlockPos targetPos = pos.below(2);
        BlockState targetState = level.getBlockState(targetPos);
        // 原版铜系列方块已由静态 BlockSmearRecipe 处理，此处仅兜底通过 NeoForge OXIDIZABLES 注册的第三方铜方块
        if (WeatheringCopper.NEXT_BY_BLOCK.get().containsKey(targetState.getBlock())) {
            return;
        }
        Optional<Block> nextBlock = WeatheringCopper.getNext(targetState.getBlock());
        if (nextBlock.isEmpty()) {
            return;
        }
        level.setBlockAndUpdate(targetPos, nextBlock.get().withPropertiesOf(targetState));
    }
}
