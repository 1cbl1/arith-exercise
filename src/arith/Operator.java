package arith;

/**
 * 四则运算符。每种运算自己实现计算规则，需要增加新运算时只加一个常量，
 * 用到它的代码不用改。
 */
public enum Operator {

    ADD("+") {
        @Override
        public int apply(int a, int b) {
            return a + b;
        }
    },
    SUB("-") {
        @Override
        public int apply(int a, int b) {
            return a - b;
        }
    },
    MUL("*") {
        @Override
        public int apply(int a, int b) {
            return a * b;
        }
    },
    DIV("/") {
        @Override
        public int apply(int a, int b) {
            return a / b;
        }
    };

    private final String symbol;

    Operator(String symbol) {
        this.symbol = symbol;
    }

    public String getSymbol() {
        return symbol;
    }

    /**
     * 计算 a、b 的运算结果。
     *
     * @param a 左操作数
     * @param b 右操作数
     * @return 运算结果
     */
    public abstract int apply(int a, int b);
}
