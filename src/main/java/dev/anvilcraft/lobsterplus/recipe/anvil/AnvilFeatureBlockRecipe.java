package dev.anvilcraft.lobsterplus.recipe.anvil;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.anvilcraft.lib.v2.util.predicate.BlockStatePredicate;
import dev.anvilcraft.lib.v2.util.predicate.ChanceBlockState;
import dev.anvilcraft.lobsterplus.init.recipe.ModRecipeTypes;
import dev.dubhe.anvilcraft.recipe.anvil.builder.AbstractRecipeBuilder;
import dev.dubhe.anvilcraft.recipe.anvil.predicate.block.HasAnvil;
import dev.dubhe.anvilcraft.recipe.anvil.util.WrapUtils;
import dev.dubhe.anvilcraft.recipe.anvil.wrap.AbstractProcessRecipe;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.Vec3i;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.block.Block;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;

import java.util.Objects;
import java.util.function.Consumer;

@NullMarked
public class AnvilFeatureBlockRecipe extends AbstractProcessRecipe<AnvilFeatureBlockRecipe> {
    public static final RecipeSerializer<AnvilFeatureBlockRecipe> SERIALIZER = new RecipeSerializer<>() {
        private static final MapCodec<AnvilFeatureBlockRecipe> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            BlockStatePredicate.CODEC
                .fieldOf("ingredient")
                .forGetter(AnvilFeatureBlockRecipe::getFirstInputBlock),
            ChanceBlockState.CODEC
                .codec()
                .fieldOf("result")
                .forGetter(AnvilFeatureBlockRecipe::getFirstResultBlock),
            HasAnvil.CODEC
                .forGetter(AnvilFeatureBlockRecipe::getHasAnvil)
        ).apply(instance, AnvilFeatureBlockRecipe::new));

        private static final StreamCodec<RegistryFriendlyByteBuf, AnvilFeatureBlockRecipe> STREAM_CODEC = StreamCodec.composite(
            BlockStatePredicate.STREAM_CODEC,
            AnvilFeatureBlockRecipe::getFirstInputBlock,
            ChanceBlockState.STREAM_CODEC,
            AnvilFeatureBlockRecipe::getFirstResultBlock,
            HasAnvil.STREAM_CODEC,
            AnvilFeatureBlockRecipe::getHasAnvil,
            AnvilFeatureBlockRecipe::new
        );

        @Override
        public MapCodec<AnvilFeatureBlockRecipe> codec() {
            return CODEC;
        }

        @Override
        public StreamCodec<RegistryFriendlyByteBuf, AnvilFeatureBlockRecipe> streamCodec() {
            return STREAM_CODEC;
        }
    };

    /**
     * 构造一个铁砧特性配方
     *
     * @param ingredient    原料方块列表
     * @param result        结果方块列表
     * @param hasAnvil      铁砧条件
     */
    public AnvilFeatureBlockRecipe(
        BlockStatePredicate ingredient,
        ChanceBlockState result,
        HasAnvil hasAnvil
    ) {
        super(
            new Property()
                .setBlockInputOffset(new Vec3i(0, -1, 0))
                .setConsumeInputBlocks(true)
                .setInputBlocks(ingredient)
                .setHasAnvil(hasAnvil)
                .setBlockOutputOffset(new Vec3i(0, -1, 0))
                .setResultBlocks(result)
        );
    }

    @Override
    public RecipeSerializer<AnvilFeatureBlockRecipe> getSerializer() {
        return SERIALIZER;
    }

    @Override
    public RecipeType<AnvilFeatureBlockRecipe> getType() {
        return ModRecipeTypes.ANVIL_FEATURE_BLOCK.get();
    }

    /**
     * 创建一个构建器实例
     *
     * @return 构建器实例
     */
    public static AnvilFeatureBlockRecipe.Builder builder() {
        return new AnvilFeatureBlockRecipe.Builder();
    }

    /**
     * 铁砧特性配方构建器
     */
    public static class Builder extends AbstractRecipeBuilder<AnvilFeatureBlockRecipe> {
        /**
         * 输入方块谓词
         */
        private @Nullable BlockStatePredicate input = null;

        /**
         * 结果方块
         */
        private @Nullable ChanceBlockState result = null;

        /**
         * 铁砧条件构建器
         */
        private HasAnvil hasAnvil = HasAnvil.DEFAULT;


        /**
         * 设置输入方块
         *
         * @param input 输入方块谓词
         *
         * @return 构建器实例
         */
        public AnvilFeatureBlockRecipe.Builder input(BlockStatePredicate input) {
            this.input = (input);
            return this;
        }

        /**
         * 设置输入方块（标签形式）
         *
         * @param input 输入方块标签
         *
         * @return 构建器实例
         */
        public AnvilFeatureBlockRecipe.Builder input(HolderGetter<Block> blocks, TagKey<Block> input) {
            this.input = BlockStatePredicate.builder().of(input).build();
            return this;
        }

        /**
         * 设置输入方块
         *
         * @param input 输入方块
         *
         * @return 构建器实例
         */
        public AnvilFeatureBlockRecipe.Builder input(Block input) {
            this.input = (BlockStatePredicate.builder().of(input).build());
            return this;
        }

        /**
         * 设置结果方块
         *
         * @param result 结果方块
         *
         * @return 构建器实例
         */
        public AnvilFeatureBlockRecipe.Builder result(ChanceBlockState result) {
            this.result = (result);
            return this;
        }

        /**
         * 设置结果方块
         *
         * @param block 结果方块
         *
         * @return 构建器实例
         */
        public AnvilFeatureBlockRecipe.Builder result(Block block) {
            this.result = (new ChanceBlockState(block.defaultBlockState(),1.0f));
            return this;
        }

        /**
         * 设置铁砧条件
         *
         * @param anvil 铁砧方块
         *
         * @return 构建器实例
         */
        public AnvilFeatureBlockRecipe.Builder anvil(Block anvil) {
            this.hasAnvil = new HasAnvil(BlockStatePredicate.builder().of(anvil));
            return this;
        }

        /**
         * 设置铁砧条件
         *
         * @param anvil 铁砧方块标签
         *
         * @return 构建器实例
         */
        public AnvilFeatureBlockRecipe.Builder anvil(HolderGetter<Block> blocks, TagKey<Block> anvil) {
            this.hasAnvil = new HasAnvil(BlockStatePredicate.builder().of(anvil));
            return this;
        }

        /**
         * 设置铁砧条件
         *
         * @param consumer 铁砧条件谓词消费者
         *
         * @return 构建器实例
         */
        public AnvilFeatureBlockRecipe.Builder anvil(Consumer<BlockStatePredicate.Builder> consumer) {
            BlockStatePredicate.Builder builder = BlockStatePredicate.builder();
            consumer.accept(builder);
            this.hasAnvil = new HasAnvil(builder);
            return this;
        }


        @Override
        public AnvilFeatureBlockRecipe buildRecipe() {
            return new AnvilFeatureBlockRecipe(
                Objects.requireNonNull(this.input),
                Objects.requireNonNull(this.result),
                this.hasAnvil
            );
        }

        @Override
        public void validate(ResourceLocation id) {
            if (this.input == null) {
                throw new IllegalArgumentException("Recipe input must not be null, RecipeId: " + id);
            }
            if (this.result == null) {
                throw new IllegalArgumentException("Recipe result must not be null, RecipeId: " + id);
            }
        }

        @Override
        public String getType() {
            return "anvil_feature_block";
        }

        @Override
        public Item getResult() {
            return WrapUtils.getItem(Objects.requireNonNull(this.result));
        }
    }
}
