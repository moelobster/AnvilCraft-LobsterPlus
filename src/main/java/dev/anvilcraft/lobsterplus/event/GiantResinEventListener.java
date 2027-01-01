package dev.anvilcraft.lobsterplus.event;

import dev.anvilcraft.lobsterplus.LobsterPlus;
import dev.anvilcraft.lobsterplus.init.ModBlocks;
import dev.anvilcraft.lobsterplus.item.GiantResinBlockItem;
import dev.dubhe.anvilcraft.item.block.HasMobBlockItem;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import org.jspecify.annotations.NullMarked;

/**
 * 处理巨型树脂块对生物的右键捕获交互（无视生物体型大小）。
 */
@NullMarked
@EventBusSubscriber(modid = LobsterPlus.MOD_ID)
public class GiantResinEventListener {
    @SubscribeEvent
    public static void onEntityInteract(PlayerInteractEvent.EntityInteract event) {
        ItemStack stack = event.getItemStack();
        if (!stack.is(ModBlocks.GIANT_RESIN_BLOCK.asItem())) {
            return;
        }
        Entity target = event.getTarget();
        if (!(target instanceof Mob mob)) {
            return;
        }
        Player player = event.getEntity();
        if (!GiantResinBlockItem.canMobBeSaved(mob, player, stack)) {
            return;
        }
        Level level = event.getLevel();
        if (level.isClientSide()) {
            GiantResinBlockItem.playResinPlaceSound(level, player, mob.getOnPos(), ModBlocks.GIANT_RESIN_BLOCK.getDefaultState());
        } else {
            HasMobBlockItem.saveMobInItem(level, mob, player, stack);
        }
        event.setCancellationResult(InteractionResult.SUCCESS);
        event.setCanceled(true);
    }
}
