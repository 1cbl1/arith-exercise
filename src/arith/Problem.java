package arith;

/**
 * 一道练习题：保存操作数、运算符、每一步的中间结果和最终答案。
 * 计算遵循“先乘除后加减”，steps 按实际的运算先后记录。
 */
public class Problem {

    /** 参与运算的数据和结果允许的最小值 */
    public static final int MIN_VALUE = 1;
    /** 参与运算的数据和结果允许的最大值 */
    public static final int MAX_VALUE = 99;

    private final int[] operands;
    private final Operator[] operators;
    private final int[] steps;
    private final int answer;

    /**
     * @param operands  操作数，2 个或 3 个
     * @param operators 运算符，比操作数少 1 个
     */
    public Problem(int[] operands, Operator[] operators) {
        this.operands = operands.clone();
        this.operators = operators.clone();
        this.steps = new int[operators.length];
        if (!isValid()) {
            throw new IllegalArgumentException("题目不满足 1~99 的约束");
        }
        this.answer = steps[operators.length - 1];
    }

    /**
     * 检查操作数、每一步中间结果和最终答案是否都在 1~99 之间，除法能否整除。
     * 检查通过时顺便把 steps 填好。
     *
     * @return 合法返回 true
     */
    public boolean isValid() {
        if (operands.length < 2 || operands.length > 3
                || operands.length != operators.length + 1) {
            return false;
        }
        for (int v : operands) {
            if (v < MIN_VALUE || v > MAX_VALUE) {
                return false;
            }
        }
        if (operators.length == 1) {
            return step(operands[0], operators[0], operands[1], 0);
        }
        boolean firstAddOrSub = operators[0] == Operator.ADD
                || operators[0] == Operator.SUB;
        boolean secondMulOrDiv = operators[1] == Operator.MUL
                || operators[1] == Operator.DIV;
        if (firstAddOrSub && secondMulOrDiv) {
            // 前加减后乘除，先算后面再算前面，例如 8 + 3 * 4
            return step(operands[1], operators[1], operands[2], 0)
                    && step(operands[0], operators[0], steps[0], 1);
        }
        // 同级或前高后低，从左往右算，例如 36 / 4 - 5、72 / 3 * 3
        return step(operands[0], operators[0], operands[1], 0)
                && step(steps[0], operators[1], operands[2], 1);
    }

    /**
     * 计算一步，结果合法就写入 steps[index]。
     */
    private boolean step(int a, Operator op, int b, int index) {
        if (op == Operator.DIV && (b == 0 || a % b != 0)) {
            return false;
        }
        int result = op.apply(a, b);
        if (result < MIN_VALUE || result > MAX_VALUE) {
            return false;
        }
        steps[index] = result;
        return true;
    }

    /**
     * 拼出算式文本，例如 12 / 3 + 45。
     */
    public String getExpression() {
        StringBuilder sb = new StringBuilder();
        sb.append(operands[0]);
        for (int i = 0; i < operators.length; i++) {
            sb.append(' ').append(operators[i].getSymbol()).append(' ');
            sb.append(operands[i + 1]);
        }
        return sb.toString();
    }

    public int getAnswer() {
        return answer;
    }

    public int getOperandCount() {
        return operands.length;
    }

    public Operator[] getOperators() {
        return operators.clone();
    }

    /** 每一步的中间结果，最后一个元素就是最终答案 */
    public int[] getSteps() {
        return steps.clone();
    }
}
