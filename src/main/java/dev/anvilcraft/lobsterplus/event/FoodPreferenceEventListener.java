package dev.anvilcraft.lobsterplus.event;

import dev.anvilcraft.lobsterplus.LobsterPlus;
import dev.anvilcraft.lobsterplus.food.FoodAttribute;
import dev.anvilcraft.lobsterplus.food.FoodAttributeCatalog;
import dev.anvilcraft.lobsterplus.food.FoodAttributes;
import dev.anvilcraft.lobsterplus.init.ModDataAttachments;
import dev.anvilcraft.lobsterplus.preference.AttributePreferenceRecord;
import dev.anvilcraft.lobsterplus.preference.PlayerFoodPreferenceData;
import dev.anvilcraft.lobsterplus.preference.PreferenceEffect;
import dev.anvilcraft.lobsterplus.preference.PreferenceFormula;
import dev.anvilcraft.lobsterplus.preference.PreferenceStance;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.item.FallingBlockEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.AABB;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingEntityUseItemEvent;
import net.neoforged.neoforge.event.tick.EntityTickEvent;
import org.jspecify.annotations.NullMarked;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

/**
 * 玩家食物喜好消费判定与铁砧砸中遗忘事件监听器。
 */
@NullMarked
@EventBusSubscriber(modid = LobsterPlus.MOD_ID)
public final class FoodPreferenceEventListener {
    private FoodPreferenceEventListener() {
    }

    @SubscribeEvent
    public static void onItemUseFinish(LivingEntityUseItemEvent.Finish event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) {
            return;
        }
        ItemStack consumed = event.getItem();
        if (!FoodAttributeCatalog.isConsumableFood(consumed)) {
            return;
        }
        FoodAttributes attributes = FoodAttributeCatalog.resolveAttributes(consumed);
        if (attributes.isEmpty()) {
            return;
        }
        processFoodConsumption(player, attributes);
    }

    private static void processFoodConsumption(ServerPlayer player, FoodAttributes attributes) {
        PlayerFoodPreferenceData data = player.getData(ModDataAttachments.FOOD_PREFERENCE);
        RandomSource random = player.getRandom();

        for (Map.Entry<FoodAttribute, Integer> entry : attributes.values().entrySet()) {
            FoodAttribute attribute = entry.getKey();
            int intensity = entry.getValue();
            AttributePreferenceRecord previous = data.get(attribute);
            int nextCount = previous.count() + 1;

            if (attribute == FoodAttribute.EERIE) {
                int durationTicks = PreferenceFormula.effectDurationTicks(nextCount);
                int amplifier = PreferenceFormula.eerieAmplifier(intensity);
                player.addEffect(new MobEffectInstance(MobEffects.BAD_OMEN, durationTicks, amplifier));
            }

            if (previous.stance() != PreferenceStance.UNDECIDED && previous.boundEffect().isPresent()) {
                previous.boundEffect().get().applyTo(player, nextCount, intensity);
                data.put(attribute, new AttributePreferenceRecord(nextCount, previous.stance(), previous.boundEffect()));
            } else if (nextCount >= PreferenceFormula.AWAKENING_THRESHOLD) {
                PreferenceStance stance = random.nextBoolean() ? PreferenceStance.LIKE : PreferenceStance.DISLIKE;
                PreferenceEffect boundEffect = PreferenceEffect.pickRandom(stance, random);
                data.put(attribute, new AttributePreferenceRecord(nextCount, stance, Optional.of(boundEffect)));
                notifyPreferenceAwakened(player, attribute, stance, boundEffect);
            } else {
                data.put(attribute, new AttributePreferenceRecord(nextCount, PreferenceStance.UNDECIDED, Optional.empty()));
            }
        }
    }

    private static void notifyPreferenceAwakened(
        ServerPlayer player,
        FoodAttribute attribute,
        PreferenceStance stance,
        PreferenceEffect boundEffect
    ) {
        String key = stance == PreferenceStance.LIKE
            ? "message.anvilcraft_lobsterplus.preference.awakened_like"
            : "message.anvilcraft_lobsterplus.preference.awakened_dislike";
        ChatFormatting style = stance == PreferenceStance.LIKE ? ChatFormatting.GREEN : ChatFormatting.RED;
        player.sendSystemMessage(
            Component.translatable(key, attribute.displayName(), boundEffect.displayName()).withStyle(style)
        );
    }

    @SubscribeEvent
    public static void onFallingAnvilTick(EntityTickEvent.Post event) {
        if (!(event.getEntity() instanceof FallingBlockEntity falling)) {
            return;
        }
        if (!(falling.level() instanceof ServerLevel serverLevel)) {
            return;
        }
        if (!falling.getBlockState().is(BlockTags.ANVIL)) {
            return;
        }
        if (falling.getDeltaMovement().y >= -0.01d && falling.yo <= falling.getY() && !falling.onGround()) {
            return;
        }
        AABB currentBox = falling.getBoundingBox();
        AABB previousBox = currentBox.move(
            falling.xo - falling.getX(),
            falling.yo - falling.getY(),
            falling.zo - falling.getZ()
        );
        AABB sweptBox = currentBox.minmax(previousBox);
        List<ServerPlayer> hitPlayers = serverLevel.getEntitiesOfClass(
            ServerPlayer.class,
            sweptBox,
            player -> player.isAlive() && !player.isSpectator()
        );
        if (hitPlayers.isEmpty()) {
            return;
        }
        Set<UUID> hitSet = falling.getData(ModDataAttachments.ANVIL_FORGET_HIT_PLAYERS);
        for (ServerPlayer player : hitPlayers) {
            if (!hitSet.add(player.getUUID())) {
                continue;
            }
            PlayerFoodPreferenceData data = player.getData(ModDataAttachments.FOOD_PREFERENCE);
            FoodAttribute forgotten = data.forgetRandom(player.getRandom());
            if (forgotten != null) {
                player.sendSystemMessage(
                    Component.translatable(
                        "message.anvilcraft_lobsterplus.preference.forgotten",
                        forgotten.displayName()
                    ).withStyle(ChatFormatting.YELLOW)
                );
            }
        }
    }
}
