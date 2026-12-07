package arith;

import java.util.Random;

/**
 * 造题器。从左往右逐个挑运算符和下一个操作数，每一步都保证结果落在 1~99，
 * 最后再用 Problem 按“先乘除后加减”复核一次。
 */
public class ProblemBuilder {

    /** 连续这么多次造不出合格题就认为参数有问题 */
    private static final int MAX_TRY = 200;

    private final Random random;

    public ProblemBuilder(Random random) {
        this.random = random;
    }

    /**
     * 造一道题。
     *
     * @param operandCount 操作数个数，2 或 3
     * @param allowed      允许使用的运算符
     * @return 合法的题目
     */
    public Problem build(int operandCount, Operator[] allowed) {
        for (int attempt = 0; attempt < MAX_TRY; attempt++) {
            Problem problem = tryBuild(operandCount, allowed);
            if (problem != null) {
                return problem;
            }
        }
        throw new IllegalStateException("连续 " + MAX_TRY + " 次都没有造出合法的题目");
    }

    private Problem tryBuild(int operandCount, Operator[] allowed) {
        int[] operands = new int[operandCount];
        Operator[] operators = new Operator[operandCount - 1];
        // 首个操作数取 2~99，避免出现“乘 1”这类没有练习价值的题
        int value = 2 + random.nextInt(98);
        operands[0] = value;
        for (int i = 0; i < operators.length; i++) {
            Operator op = allowed[random.nextInt(allowed.length)];
            int next = pickOperand(value, op);
            if (next < 0) {
                return null; // 这一步挑不出可用的操作数，整题重造
            }
            operators[i] = op;
            operands[i + 1] = next;
            value = op.apply(value, next);
        }
        try {
            // 按运算优先级复核，个别题复核不通过就整题重造
            return new Problem(operands, operators);
        } catch (IllegalArgumentException ex) {
            return null;
        }
    }

    /**
     * 按当前结果 value 和运算符 op 挑下一个操作数，保证这一步的结果仍是 1~99。
     *
     * @return 挑不出合适的数时返回 -1
     */
    private int pickOperand(int value, Operator op) {
        switch (op) {
            case ADD: {
                int max = Problem.MAX_VALUE - value;
                return max < 2 ? -1 : 2 + random.nextInt(max - 1);
            }
            case SUB: {
                int max = value - Problem.MIN_VALUE;
                return max < 2 ? -1 : 2 + random.nextInt(max - 1);
            }
            case MUL: {
                int max = Problem.MAX_VALUE / value;
                return max < 2 ? -1 : 2 + random.nextInt(max - 1);
            }
            default: {
                // 除法取 value 的真约数，保证除数和商都不小于 2
                int limit = value / 2;
                int count = 0;
                for (int d = 2; d <= limit; d++) {
                    if (value % d == 0) {
                        count++;
                    }
                }
                if (count == 0) {
                    return -1;
                }
                int pick = random.nextInt(count);
                int index = 0;
                for (int d = 2; d <= limit; d++) {
                    if (value % d == 0 && index++ == pick) {
                        return d;
                    }
                }
                return -1;
            }
        }
    }
}
