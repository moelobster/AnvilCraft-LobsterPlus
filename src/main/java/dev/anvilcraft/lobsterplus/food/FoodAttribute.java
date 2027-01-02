package dev.anvilcraft.lobsterplus.food;

import com.mojang.serialization.Codec;
import io.netty.buffer.ByteBuf;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.ByIdMap;
import net.minecraft.util.StringRepresentable;
import org.jspecify.annotations.NullMarked;

import java.util.function.IntFunction;

/**
 * 食物属性枚举，覆盖全部 14 种食物风味与特征属性。
 */
@NullMarked
public enum FoodAttribute implements StringRepresentable {
    FRUIT("fruit", ChatFormatting.RED, false),
    SWEET("sweet", ChatFormatting.LIGHT_PURPLE, false),
    LUXURY("luxury", ChatFormatting.GOLD, false),
    MYSTERIOUS("mysterious", ChatFormatting.AQUA, false),
    VEGETABLE("vegetable", ChatFormatting.GREEN, false),
    FRESH("fresh", ChatFormatting.YELLOW, false),
    MEAT("meat", ChatFormatting.DARK_RED, false),
    SEAFOOD("seafood", ChatFormatting.BLUE, false),
    STAPLE("staple", ChatFormatting.GOLD, false),
    COCOA("cocoa", ChatFormatting.DARK_GRAY, false),
    ROTTEN("rotten", ChatFormatting.DARK_GREEN, false),
    MUSHROOM("mushroom", ChatFormatting.RED, false),
    MILK("milk", ChatFormatting.WHITE, false),
    EERIE("eerie", ChatFormatting.DARK_PURPLE, true);

    public static final Codec<FoodAttribute> CODEC = StringRepresentable.fromEnum(FoodAttribute::values);
    private static final IntFunction<FoodAttribute> BY_ID = ByIdMap.continuous(
        FoodAttribute::ordinal,
        values(),
        ByIdMap.OutOfBoundsStrategy.ZERO
    );
    public static final StreamCodec<ByteBuf, FoodAttribute> STREAM_CODEC = ByteBufCodecs.idMapper(
        BY_ID,
        FoodAttribute::ordinal
    );

    private final String serializedName;
    private final ChatFormatting color;
    private final boolean specialBound;

    FoodAttribute(String serializedName, ChatFormatting color, boolean specialBound) {
        this.serializedName = serializedName;
        this.color = color;
        this.specialBound = specialBound;
    }

    @Override
    public String getSerializedName() {
        return this.serializedName;
    }

    public ChatFormatting color() {
        return this.color;
    }

    /**
     * 标识该属性是否绑定固有特殊事件，遗忘时仅清空计数与喜好而不解绑特殊事件。
     */
    public boolean isSpecialBound() {
        return this.specialBound;
    }

    public String translationKey() {
        return "food_attribute.anvilcraft_lobsterplus." + this.serializedName;
    }

    public MutableComponent displayName() {
        return Component.translatable(this.translationKey()).withStyle(this.color);
    }
}
