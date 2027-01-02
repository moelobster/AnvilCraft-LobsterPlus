package dev.anvilcraft.lobsterplus.entity;

import dev.anvilcraft.lobsterplus.event.ShrimpPasteSmearHandler;
import dev.anvilcraft.lobsterplus.init.ModEntities;
import dev.anvilcraft.lobsterplus.init.ModItems;
import net.minecraft.core.particles.ItemParticleOption;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityEvent;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.throwableitemprojectile.ThrowableItemProjectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import org.jspecify.annotations.NullMarked;

/**
 * 投掷的虾滑弹射物。
 * 命中实体造成 0 伤害，命中支持糊虾滑的方块时触发一次与手持右键相同的糊虾滑行为。
 */
@NullMarked
public class ShrimpPasteProjectile extends ThrowableItemProjectile {
    public ShrimpPasteProjectile(EntityType<? extends ShrimpPasteProjectile> type, Level level) {
        super(type, level);
    }

    public ShrimpPasteProjectile(Level level, LivingEntity owner, ItemStack itemStack) {
        super(ModEntities.SHRIMP_PASTE.get(), owner, level, itemStack);
    }

    public ShrimpPasteProjectile(Level level, double x, double y, double z, ItemStack itemStack) {
        super(ModEntities.SHRIMP_PASTE.get(), x, y, z, level, itemStack);
    }

    @Override
    protected Item getDefaultItem() {
        return ModItems.SHRIMP_PASTE.get();
    }

    private ParticleOptions createParticle() {
        ItemStack stack = this.getItem();
        if (stack.isEmpty()) {
            stack = new ItemStack(this.getDefaultItem());
        }
        return new ItemParticleOption(ParticleTypes.ITEM, ItemStackTemplate.fromNonEmptyStack(stack));
    }

    @Override
    public void handleEntityEvent(@EntityEvent.Value byte id) {
        if (id == EntityEvent.DEATH) {
            ParticleOptions particle = this.createParticle();
            for (int i = 0; i < 8; i++) {
                this.level().addParticle(particle, this.getX(), this.getY(), this.getZ(), 0d, 0d, 0d);
            }
        }
    }

    @Override
    protected void onHitEntity(EntityHitResult hitResult) {
        super.onHitEntity(hitResult);
        if (this.level() instanceof ServerLevel serverLevel) {
            hitResult.getEntity().hurtServer(
                serverLevel,
                this.damageSources().thrown(this, this.getOwner()),
                0f
            );
        }
    }

    @Override
    protected void onHitBlock(BlockHitResult hitResult) {
        super.onHitBlock(hitResult);
        if (this.level() instanceof ServerLevel serverLevel) {
            ShrimpPasteSmearHandler.tryApplyShrimpPaste(
                serverLevel,
                hitResult.getBlockPos(),
                null,
                null,
                ItemStack.EMPTY,
                false
            );
        }
    }

    @Override
    protected void onHit(HitResult hitResult) {
        super.onHit(hitResult);
        if (!this.level().isClientSide()) {
            this.level().broadcastEntityEvent(this, EntityEvent.DEATH);
            this.discard();
        }
    }
}
