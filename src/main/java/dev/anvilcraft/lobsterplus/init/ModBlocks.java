package dev.anvilcraft.lobsterplus.init;

import dev.anvilcraft.lib.v2.registrum.util.entry.BlockEntry;
import dev.anvilcraft.lobsterplus.block.GiantResinBlock;
import dev.anvilcraft.lobsterplus.block.LobsterAnvilBlock;
import dev.anvilcraft.lobsterplus.block.ShrimpPasteBlock;
import dev.anvilcraft.lobsterplus.block.ShrimpWheelBlock;
import dev.anvilcraft.lobsterplus.data.recipe.RegistrumBlockRecipeLoader;
import dev.anvilcraft.lobsterplus.item.GiantResinBlockItem;
import dev.dubhe.anvilcraft.init.block.ModBlockTags;
import dev.dubhe.anvilcraft.util.registrater.DataGenUtil;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.sounds.BlockSoundSets;
import net.minecraft.world.level.material.PushReaction;

import static dev.anvilcraft.lobsterplus.LobsterPlus.REGISTRATE;

public class ModBlocks {
    static {
        REGISTRATE.defaultCreativeTab(ModItemGroups.Mod_ITEMS.key());
    }

    public static final BlockEntry<LobsterAnvilBlock> LOBSTER_ANVIL = REGISTRATE
            .block("lobster_anvil", LobsterAnvilBlock::new)
            .initialProperties(() -> Blocks.FIRE_CORAL_BLOCK)
            .properties(p -> p.noOcclusion().isValidSpawn(Blocks::never))
            .blockstate(DataGenUtil::noExtraModelOrState)
            .item()
            .tag(ItemTags.ANVIL)
            .build()
            .tag(BlockTags.ANVIL, BlockTags.MINEABLE_WITH_PICKAXE, ModBlockTags.NON_MAGNETIC, ModBlockTags.CANT_BROKEN_ANVIL)
            .recipe(RegistrumBlockRecipeLoader::LobsterAnvil)
            .register();

    public static final BlockEntry<ShrimpPasteBlock> SHRIMP_PASTE_BLOCK = REGISTRATE
            .block("shrimp_paste_block", ShrimpPasteBlock::new)
            .initialProperties(() -> Blocks.CLAY)
            .properties(p -> p.friction(0.989F).strength(0.8F).sound(BlockSoundSets.SLIME_BLOCK))
            .blockstate(DataGenUtil::noExtraModelOrState)
            .item()
            .model(DataGenUtil::noExtraModelOrState)
            .build()
            .tag(BlockTags.MINEABLE_WITH_SHOVEL)
            .recipe(RegistrumBlockRecipeLoader::shrimpPasteBlock)
            .register();

    public static final BlockEntry<GiantResinBlock> GIANT_RESIN_BLOCK = REGISTRATE
            .block("giant_resin_block", GiantResinBlock::new)
            .initialProperties(() -> Blocks.SLIME_BLOCK)
            .properties(p -> p
                    .noOcclusion()
                    .isViewBlocking((state, level, pos, aabb) -> false)
                    .sound(BlockSoundSets.HONEY_BLOCK)
                    .strength(0.8F)
                    .pushReaction(PushReaction.IMMOVEABLE)
                    .bounceRestitution(0.0F))
            .blockstate(DataGenUtil::noExtraModelOrState)
            .loot(GiantResinBlock::loot)
            .item(GiantResinBlockItem::new)
            .model(DataGenUtil::onlyInfo)
            .build()
            .register();

    public static final BlockEntry<ShrimpWheelBlock> SHRIMP_WHEEL = REGISTRATE
            .block("shrimp_wheel", ShrimpWheelBlock::new)
            .initialProperties(() -> Blocks.GRINDSTONE)
            .blockstate(DataGenUtil::noExtraModelOrState)
            .item()
            .model(DataGenUtil::noExtraModelOrState)
            .build()
            .tag(BlockTags.MINEABLE_WITH_PICKAXE)
            .recipe(RegistrumBlockRecipeLoader::shrimpWheel)
            .register();

    public static void register() {
    }
}
