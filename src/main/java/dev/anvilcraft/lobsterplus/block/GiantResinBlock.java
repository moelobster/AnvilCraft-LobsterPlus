package dev.anvilcraft.lobsterplus.block;

import dev.anvilcraft.lib.v2.registrum.providers.loot.RegistrumBlockLootTables;
import dev.anvilcraft.lobsterplus.block.entity.GiantResinBlockEntity;
import dev.anvilcraft.lobsterplus.init.ModBlockEntities;
import dev.anvilcraft.lobsterplus.physics.BounceKinematics;
import dev.dubhe.anvilcraft.api.hammer.IHammerRemovable;
import dev.dubhe.anvilcraft.block.multipart.SimpleMultiPartBlock;
import dev.dubhe.anvilcraft.block.state.Cube3x3PartHalf;
import dev.dubhe.anvilcraft.init.item.ModComponents;
import net.minecraft.advancements.predicates.StatePropertiesPredicate;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Vec3i;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.functions.CopyComponentsFunction;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.level.storage.loot.predicates.MatchBlock;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;

/**
 * 3x3x3 巨型树脂块。
 * 不可被活塞推动，具有树脂块踩踏减速与无视体型的生物捕获性质，可精确弹起玩家、普通铁砧与巨型铁砧。
 */
@NullMarked
public class GiantResinBlock extends SimpleMultiPartBlock<Cube3x3PartHalf> implements EntityBlock, IHammerRemovable {
    public static final EnumProperty<Cube3x3PartHalf> HALF = EnumProperty.create("half", Cube3x3PartHalf.class);
    private static final double MIN_PLAYER_BOUNCE_FALL_DISTANCE = 0.5;

    public GiantResinBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.stateDefinition.any().setValue(HALF, Cube3x3PartHalf.BOTTOM_CENTER));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(HALF);
    }

    @Override
    public Property<Cube3x3PartHalf> getPart() {
        return HALF;
    }

    @Override
    public Cube3x3PartHalf[] getParts() {
        return Cube3x3PartHalf.values();
    }

    @Override
    public Vec3i getMainPartOffset() {
        return new Vec3i(0, 1, 0);
    }

    @Override
    protected boolean skipRendering(BlockState state, BlockState adjacentState, Direction side) {
        return adjacentState.is(this) || super.skipRendering(state, adjacentState, side);
    }

    @Override
    protected float getShadeBrightness(BlockState state, BlockGetter level, BlockPos pos) {
        return 1.0F;
    }

    @Override
    protected boolean propagatesSkylightDown(BlockState state) {
        return true;
    }

    @Override
    public @Nullable BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        if (this.isMainPart(state)) {
            return new GiantResinBlockEntity(ModBlockEntities.GIANT_RESIN_BLOCK.get(), pos, state);
        }
        return null;
    }

    @Override
    public void stepOn(Level level, BlockPos pos, BlockState state, Entity entity) {
        double verticalSpeed = Math.abs(entity.getDeltaMovement().y);
        if (verticalSpeed < 0.1 && !entity.isSteppingCarefully()) {
            double slowFactor = 0.4 + verticalSpeed * 0.2;
            entity.setDeltaMovement(entity.getDeltaMovement().multiply(slowFactor, 1.0, slowFactor));
        }
        super.stepOn(level, pos, state, entity);
    }

    @Override
    public void fallOn(Level level, BlockState state, BlockPos pos, Entity entity, double fallDistance) {
        if (entity instanceof Player player) {
            player.causeFallDamage(fallDistance, 0.0F, level.damageSources().fall());
            if (!player.isSuppressingBounce() && fallDistance > MIN_PLAYER_BOUNCE_FALL_DISTANCE) {
                double gravity = player.getGravity();
                // 客户端在 LivingEntity#travelInAir 同 tick 末尾会再次施加重力与阻力衰减，服务端 doCheckFallDamage 不会
                double bounceVelocity = level.isClientSide()
                    ? BounceKinematics.solvePlayerFallOnVelocity(
                        fallDistance,
                        gravity,
                        BounceKinematics.VERTICAL_AIR_DRAG
                    )
                    : BounceKinematics.solveBounceVelocity(
                        fallDistance,
                        gravity,
                        BounceKinematics.VERTICAL_AIR_DRAG,
                        false
                    );
                Vec3 movement = player.getDeltaMovement();
                player.setDeltaMovement(movement.x, bounceVelocity, movement.z);
            }
            return;
        }
        super.fallOn(level, state, pos, entity, fallDistance);
    }

    public static void loot(RegistrumBlockLootTables tables, GiantResinBlock block) {
        LootTable.Builder builder = LootTable.lootTable().withPool(
            LootPool.lootPool()
                .when(MatchBlock.blockMatches(
                    tables.getRegistries().lookup(Registries.BLOCK),
                    block,
                    StatePropertiesPredicate.Builder.properties()
                        .hasProperty(HALF, Cube3x3PartHalf.MID_CENTER)
                ))
                .add(LootItem.lootTableItem(block)
                    .apply(CopyComponentsFunction.copyComponentsFromBlockEntity(LootContextParams.BLOCK_ENTITY)
                        .include(ModComponents.SAVED_ENTITY)))
        );
        tables.add(block, builder);
    }
}
