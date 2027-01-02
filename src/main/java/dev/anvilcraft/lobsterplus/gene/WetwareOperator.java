package dev.anvilcraft.lobsterplus.gene;

import com.mojang.serialization.Codec;
import net.minecraft.util.StringRepresentable;
import org.jspecify.annotations.NullMarked;

import java.util.List;

/**
 * 湿件核心支持的全部一元与二元数学运算符。
 */
@NullMarked
public enum WetwareOperator implements StringRepresentable {
    FACTORIAL("!", true),
    SIN("sin", true),
    COS("cos", true),
    TAN("tan", true),
    LN("ln", true),
    ADD("+", false),
    SUBTRACT("-", false),
    MULTIPLY("*", false),
    DIVIDE("/", false),
    POWER("^", false),
    LOG("log", false);

    public static final Codec<WetwareOperator> CODEC = StringRepresentable.fromEnum(WetwareOperator::values);

    private static final List<WetwareOperator> UNARY_OPS = List.of(FACTORIAL, SIN, COS, TAN, LN);
    private static final List<WetwareOperator> BINARY_OPS = List.of(ADD, SUBTRACT, MULTIPLY, DIVIDE, POWER, LOG);
    private static final double INTEGER_TOLERANCE = 1e-9;
    private static final double TAN_COS_EPSILON = 1e-12;
    private static final int MAX_FACTORIAL_N = 170;

    private final String symbol;
    private final boolean unary;

    WetwareOperator(String symbol, boolean unary) {
        this.symbol = symbol;
        this.unary = unary;
    }

    public String symbol() {
        return this.symbol;
    }

    public boolean isUnary() {
        return this.unary;
    }

    @Override
    public String getSerializedName() {
        return this.symbol;
    }

    public static WetwareOperator defaultForBindings(int bindingCount) {
        return bindingCount >= 2 ? ADD : FACTORIAL;
    }

    /**
     * 在当前绑定数量对应的运算符组内循环切换至下一运算符。
     */
    public WetwareOperator next(int bindingCount) {
        List<WetwareOperator> group = bindingCount >= 2 ? BINARY_OPS : UNARY_OPS;
        int index = group.indexOf(this);
        if (index < 0) {
            return group.getFirst();
        }
        return group.get((index + 1) % group.size());
    }

    /**
     * 按当前运算符执行计算；任何非法输入、除零、越界或非有限结果均返回 {@code 0d}。
     */
    public double evaluate(double first, double second) {
        if (!Double.isFinite(first)) {
            return 0d;
        }
        if (!this.unary && !Double.isFinite(second)) {
            return 0d;
        }
        double result = switch (this) {
            case FACTORIAL -> computeFactorial(first);
            case SIN -> Math.sin(first);
            case COS -> Math.cos(first);
            case TAN -> Math.abs(Math.cos(first)) < TAN_COS_EPSILON ? 0d : Math.tan(first);
            case LN -> first > 0d ? Math.log(first) : 0d;
            case ADD -> first + second;
            case SUBTRACT -> first - second;
            case MULTIPLY -> first * second;
            case DIVIDE -> second == 0d ? 0d : first / second;
            case POWER -> Math.pow(first, second);
            case LOG -> (first > 0d && first != 1d && second > 0d) ? Math.log(second) / Math.log(first) : 0d;
        };
        if (!Double.isFinite(result) || result == 0d) {
            return 0d;
        }
        return result;
    }

    private static double computeFactorial(double value) {
        if (value < 0d || value > MAX_FACTORIAL_N) {
            return 0d;
        }
        double rounded = Math.rint(value);
        if (Math.abs(value - rounded) > INTEGER_TOLERANCE) {
            return 0d;
        }
        int n = (int) rounded;
        double acc = 1d;
        for (int i = 2; i <= n; i++) {
            acc *= i;
        }
        return acc;
    }
}
