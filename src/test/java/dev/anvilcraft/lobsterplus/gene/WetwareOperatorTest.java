package dev.anvilcraft.lobsterplus.gene;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * 验证湿件核心全部 11 种一元与二元运算符的正常计算、循环顺序与非法边界归零行为。
 */
class WetwareOperatorTest {
    private static final double EPS = 1e-9;

    @Test
    void unaryOperatorsEvaluateCorrectly() {
        assertEquals(1d, WetwareOperator.FACTORIAL.evaluate(0d, 0d), EPS);
        assertEquals(120d, WetwareOperator.FACTORIAL.evaluate(5d, 0d), EPS);
        assertEquals(Math.sin(1.25d), WetwareOperator.SIN.evaluate(1.25d, 0d), EPS);
        assertEquals(Math.cos(0.75d), WetwareOperator.COS.evaluate(0.75d, 0d), EPS);
        assertEquals(Math.tan(0.5d), WetwareOperator.TAN.evaluate(0.5d, 0d), EPS);
        assertEquals(Math.log(Math.E * Math.E), WetwareOperator.LN.evaluate(Math.E * Math.E, 0d), EPS);
    }

    @Test
    void binaryOperatorsEvaluateCorrectly() {
        assertEquals(9d, WetwareOperator.ADD.evaluate(4d, 5d), EPS);
        assertEquals(-1d, WetwareOperator.SUBTRACT.evaluate(4d, 5d), EPS);
        assertEquals(20d, WetwareOperator.MULTIPLY.evaluate(4d, 5d), EPS);
        assertEquals(2.5d, WetwareOperator.DIVIDE.evaluate(5d, 2d), EPS);
        assertEquals(8d, WetwareOperator.POWER.evaluate(2d, 3d), EPS);
        // log 以第一操作数为底数、第二操作数为真数：log_2(8) == 3
        assertEquals(3d, WetwareOperator.LOG.evaluate(2d, 8d), EPS);
        assertEquals(2d, WetwareOperator.LOG.evaluate(10d, 100d), EPS);
    }

    @Test
    void invalidAndBoundaryInputsReturnZero() {
        assertEquals(0d, WetwareOperator.FACTORIAL.evaluate(-1d, 0d), EPS);
        assertEquals(0d, WetwareOperator.FACTORIAL.evaluate(2.5d, 0d), EPS);
        assertEquals(0d, WetwareOperator.FACTORIAL.evaluate(171d, 0d), EPS);
        assertEquals(0d, WetwareOperator.TAN.evaluate(Math.PI / 2d, 0d), EPS);
        assertEquals(0d, WetwareOperator.LN.evaluate(0d, 0d), EPS);
        assertEquals(0d, WetwareOperator.LN.evaluate(-4d, 0d), EPS);
        assertEquals(0d, WetwareOperator.DIVIDE.evaluate(10d, 0d), EPS);
        assertEquals(0d, WetwareOperator.POWER.evaluate(-2d, 0.5d), EPS);
        assertEquals(0d, WetwareOperator.POWER.evaluate(10d, 1000d), EPS);
        assertEquals(0d, WetwareOperator.LOG.evaluate(1d, 8d), EPS);
        assertEquals(0d, WetwareOperator.LOG.evaluate(0d, 8d), EPS);
        assertEquals(0d, WetwareOperator.LOG.evaluate(-2d, 8d), EPS);
        assertEquals(0d, WetwareOperator.LOG.evaluate(2d, 0d), EPS);
        assertEquals(0d, WetwareOperator.LOG.evaluate(2d, -4d), EPS);
        assertEquals(0d, WetwareOperator.ADD.evaluate(Double.NaN, 1d), EPS);
        assertEquals(0d, WetwareOperator.MULTIPLY.evaluate(Double.POSITIVE_INFINITY, 2d), EPS);
    }

    @Test
    void operatorCyclingMatchesSpecification() {
        WetwareOperator unary = WetwareOperator.defaultForBindings(1);
        assertEquals(WetwareOperator.FACTORIAL, unary);
        unary = unary.next(1);
        assertEquals(WetwareOperator.SIN, unary);
        unary = unary.next(1);
        assertEquals(WetwareOperator.COS, unary);
        unary = unary.next(1);
        assertEquals(WetwareOperator.TAN, unary);
        unary = unary.next(1);
        assertEquals(WetwareOperator.LN, unary);
        unary = unary.next(1);
        assertEquals(WetwareOperator.FACTORIAL, unary);

        WetwareOperator binary = WetwareOperator.defaultForBindings(2);
        assertEquals(WetwareOperator.ADD, binary);
        binary = binary.next(2);
        assertEquals(WetwareOperator.SUBTRACT, binary);
        binary = binary.next(2);
        assertEquals(WetwareOperator.MULTIPLY, binary);
        binary = binary.next(2);
        assertEquals(WetwareOperator.DIVIDE, binary);
        binary = binary.next(2);
        assertEquals(WetwareOperator.POWER, binary);
        binary = binary.next(2);
        assertEquals(WetwareOperator.LOG, binary);
        binary = binary.next(2);
        assertEquals(WetwareOperator.ADD, binary);
    }
}
