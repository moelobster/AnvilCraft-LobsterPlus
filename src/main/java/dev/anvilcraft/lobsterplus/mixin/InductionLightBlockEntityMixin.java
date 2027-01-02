package dev.anvilcraft.lobsterplus.mixin;

import dev.anvilcraft.lobsterplus.attachment.BlockModelProperties;
import dev.anvilcraft.lobsterplus.attachment.InductionLightExtensionMode;
import dev.anvilcraft.lobsterplus.block.InductionLightModeAccessor;
import dev.anvilcraft.lobsterplus.init.ModDataAttachments;
import dev.dubhe.anvilcraft.AnvilCraft;
import dev.dubhe.anvilcraft.block.entity.InductionLightBlockEntity;
import dev.dubhe.anvilcraft.block.power.consumer.InductionLightBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.neoforged.neoforge.model.data.ModelData;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

@NullMarked
@Mixin(InductionLightBlockEntity.class)
public abstract class InductionLightBlockEntityMixin extends BlockEntity implements InductionLightModeAccessor {
    @Unique
    private int lobsterplus$modeCooldown;

    protected InductionLightBlockEntityMixin(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Shadow
    public abstract AABB getRipeningArea();

    @Override
    public void lobsterplus$resetModeCooldown() {
        this.lobsterplus$modeCooldown = 0;
    }

    @Unique
    private InductionLightExtensionMode lobsterplus$getExtensionMode() {
        InductionLightBlockEntity thiz = (InductionLightBlockEntity) (Object) this;
        if (!thiz.hasData(ModDataAttachments.INDUCTION_LIGHT_MODE)) {
            return InductionLightExtensionMode.NONE;
        }
        return thiz.getData(ModDataAttachments.INDUCTION_LIGHT_MODE);
    }

    @Inject(method = "getInputPower", at = @At("HEAD"), cancellable = true)
    private void lobsterplus$overrideInputPower(CallbackInfoReturnable<Integer> cir) {
        if (this.level == null || this.getBlockState().getValue(InductionLightBlock.POWERED)) {
            return;
        }
        InductionLightExtensionMode mode = this.lobsterplus$getExtensionMode();
        if (mode != InductionLightExtensionMode.NONE) {
            cir.setReturnValue(mode.getDissipation());
        }
    }

    @Inject(method = "shape", at = @At("HEAD"), cancellable = true)
    private void lobsterplus$overrideAffectRange(CallbackInfoReturnable<@Nullable AABB> cir) {
        if (this.lobsterplus$getExtensionMode() != InductionLightExtensionMode.NONE) {
            cir.setReturnValue(this.getRipeningArea());
        }
    }

    @Inject(method = "tick", at = @At("TAIL"))
    private void lobsterplus$tickExtensionMode(Level level, CallbackInfo ci) {
        if (!(level instanceof ServerLevel serverLevel)) {
            return;
        }
        InductionLightExtensionMode mode = this.lobsterplus$getExtensionMode();
        if (mode == InductionLightExtensionMode.NONE) {
            this.lobsterplus$modeCooldown = 0;
            return;
        }
        if (!InductionLightBlock.isLit(this.getBlockState())) {
            return;
        }
        this.lobsterplus$modeCooldown++;
        if (this.lobsterplus$modeCooldown < mode.getIntervalTicks()) {
            return;
        }
        this.lobsterplus$modeCooldown = 0;
        switch (mode) {
            case ANIMAL_BREEDING -> this.lobsterplus$runAnimalBreeding(serverLevel);
            case ANIMAL_MATURING -> this.lobsterplus$runAnimalMaturing(serverLevel);
            case FIRE_EXTINGUISHING -> this.lobsterplus$runFireExtinguishing(serverLevel);
            case NONE -> {
            }
        }
    }

    @Unique
    private void lobsterplus$runAnimalBreeding(ServerLevel level) {
        List<Animal> animals = level.getEntitiesOfClass(Animal.class, this.getRipeningArea(), Entity::isAlive);
        Map<EntityType<?>, List<Animal>> candidatesByType = new HashMap<>();
        Set<EntityType<?>> typesWithInLove = new HashSet<>();
        for (Animal animal : animals) {
            if (animal.isInLove()) {
                typesWithInLove.add(animal.getType());
            } else if (animal.getAge() == 0 && animal.canFallInLove()) {
                candidatesByType.computeIfAbsent(animal.getType(), ignored -> new ArrayList<>()).add(animal);
            }
        }
        for (Map.Entry<EntityType<?>, List<Animal>> entry : candidatesByType.entrySet()) {
            List<Animal> candidates = entry.getValue();
            if (candidates.size() >= 2 || typesWithInLove.contains(entry.getKey())) {
                for (Animal animal : candidates) {
                    animal.setInLove(null);
                }
            }
        }
    }

    @Unique
    private void lobsterplus$runAnimalMaturing(ServerLevel level) {
        List<Animal> animals = level.getEntitiesOfClass(
            Animal.class,
            this.getRipeningArea(),
            animal -> animal.isAlive() && animal.canAgeUp()
        );
        for (Animal animal : animals) {
            int currentAge = animal.getAge();
            if (currentAge >= 0) {
                continue;
            }
            animal.setAge(InductionLightExtensionMode.computeMaturingAge(currentAge));
            level.sendParticles(
                ParticleTypes.HAPPY_VILLAGER,
                animal.getX(),
                animal.getY() + animal.getBbHeight() * 0.5d,
                animal.getZ(),
                3,
                0.3d,
                0.3d,
                0.3d,
                0d
            );
        }
    }

    @Unique
    private void lobsterplus$runFireExtinguishing(ServerLevel level) {
        int radius = AnvilCraft.CONFIG.machines.inductionLightBlockRipeningRange / 2;
        BlockPos center = this.getBlockPos();
        int soundCount = 0;
        for (BlockPos targetPos : BlockPos.betweenClosed(
            center.offset(-radius, -radius, -radius),
            center.offset(radius, radius, radius)
        )) {
            if (!level.getBlockState(targetPos).is(BlockTags.FIRE)) {
                continue;
            }
            level.removeBlock(targetPos, false);
            level.sendParticles(
                ParticleTypes.SMOKE,
                targetPos.getX() + 0.5d,
                targetPos.getY() + 0.25d,
                targetPos.getZ() + 0.5d,
                4,
                0.2d,
                0.1d,
                0.2d,
                0.02d
            );
            if (soundCount < 2) {
                level.playSound(null, targetPos, SoundEvents.FIRE_EXTINGUISH, SoundSource.BLOCKS, 0.5f, 1.8f);
                soundCount++;
            }
        }
        for (Entity entity : level.getEntitiesOfClass(Entity.class, this.getRipeningArea(), Entity::isOnFire)) {
            entity.extinguishFire();
        }
    }

    @Override
    public ModelData getModelData() {
        InductionLightExtensionMode mode = this.lobsterplus$getExtensionMode();
        if (mode != InductionLightExtensionMode.NONE) {
            return ModelData.of(BlockModelProperties.INDUCTION_LIGHT_MODE, mode);
        }
        return super.getModelData();
    }
}
