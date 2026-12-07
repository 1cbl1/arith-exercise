package arith;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * 按题型批量出题。各题型之间只差“允许用哪些运算符”，造题算法完全共用。
 */
public class ExerciseGenerator {

    /** 题型，每种题型绑定一组允许使用的运算符 */
    public enum Type {
        ADD("纯加法", Operator.ADD),
        SUB("纯减法", Operator.SUB),
        MUL("纯乘法", Operator.MUL),
        DIV("纯除法", Operator.DIV),
        MIXED("四则混合", Operator.values()),
        RANDOM("随机题型", Operator.values());

        private final String title;
        private final Operator[] allowed;

        Type(String title, Operator... allowed) {
            this.title = title;
            this.allowed = allowed;
        }

        public String getTitle() {
            return title;
        }

        public Operator[] getAllowed() {
            return allowed;
        }

        @Override
        public String toString() {
            return title;
        }
    }

    private final Random random;
    private final ProblemBuilder builder;

    public ExerciseGenerator(Random random) {
        this.random = random;
        this.builder = new ProblemBuilder(random);
    }

    /**
     * 生成一份练习。
     *
     * @param type         题型
     * @param operandCount 每道题的操作数个数（随机题型会在 2~3 之间随机）
     * @param total        题目数量
     * @return 题目列表
     */
    public List<Problem> generate(Type type, int operandCount, int total) {
        List<Problem> problems = new ArrayList<Problem>();
        for (int i = 0; i < total; i++) {
            int count = operandCount;
            if (type == Type.RANDOM) {
                count = 2 + random.nextInt(2);
            }
            problems.add(builder.build(count, type.getAllowed()));
        }
        return problems;
    }
}
