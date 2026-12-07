package arith;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import java.util.Random;
import org.junit.Test;

/** 造题器的单元测试：重点验证取值范围和除法的整除性。 */
public class ProblemBuilderTest {

    private final ProblemBuilder builder = new ProblemBuilder(new Random(20261207L));

    /** 各种题型造出来的题都必须通过 isValid() 的检查 */
    @Test
    public void testAllProblemsAreValid() {
        ExerciseGenerator generator = new ExerciseGenerator(new Random(1L));
        for (ExerciseGenerator.Type type : ExerciseGenerator.Type.values()) {
            for (Problem p : generator.generate(type, 3, 500)) {
                assertTrue("题不合法：" + p.getExpression(), p.isValid());
            }
        }
    }

    /** 纯乘法题的结果都不超过 99 */
    @Test
    public void testMultiplyStaysInRange() {
        for (int i = 0; i < 500; i++) {
            Problem p = builder.build(2, new Operator[]{Operator.MUL});
            assertTrue(p.getAnswer() <= Problem.MAX_VALUE);
        }
    }

    /** 纯除法题一定整除，商等于答案 */
    @Test
    public void testDivideIsExact() {
        for (int i = 0; i < 500; i++) {
            Problem p = builder.build(2, new Operator[]{Operator.DIV});
            String[] parts = p.getExpression().split(" / ");
            int a = Integer.parseInt(parts[0].trim());
            int b = Integer.parseInt(parts[1].trim());
            assertEquals(0, a % b);
            assertEquals(a / b, p.getAnswer());
        }
    }

    /** 指定题型只会用到该运算符 */
    @Test
    public void testTypeUsesOnlyItsOperator() {
        ExerciseGenerator generator = new ExerciseGenerator(new Random(7L));
        for (Problem p : generator.generate(ExerciseGenerator.Type.MUL, 3, 100)) {
            for (Operator op : p.getOperators()) {
                assertEquals(Operator.MUL, op);
            }
        }
    }

    /** 超出范围的题目应被拒绝 */
    @Test(expected = IllegalArgumentException.class)
    public void testIllegalProblemRejected() {
        new Problem(new int[]{80, 30}, new Operator[]{Operator.MUL});
    }

    /** 运算顺序：前加减后乘除先算后面，乘除同级从左往右 */
    @Test
    public void testPrecedence() {
        assertEquals(20, new Problem(new int[]{8, 3, 4},
                new Operator[]{Operator.ADD, Operator.MUL}).getAnswer());
        assertEquals(4, new Problem(new int[]{36, 4, 5},
                new Operator[]{Operator.DIV, Operator.SUB}).getAnswer());
        assertEquals(72, new Problem(new int[]{72, 3, 3},
                new Operator[]{Operator.DIV, Operator.MUL}).getAnswer());
    }
}
