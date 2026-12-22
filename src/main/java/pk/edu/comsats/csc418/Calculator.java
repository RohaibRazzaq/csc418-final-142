package pk.edu.comsats.csc418;

public class Calculator {

    public static final int SCORE_K = 9;
    public static final int SCORE_C = 12;

    public int add(int a, int b) {
        return a + b;
    }

    public int subtract(int a, int b) {
        return a - b;
    }

    public int multiply(int a, int b) {
        return a * b;
    }

    public int divide(int a, int b) {
        if (b == 0) {
            throw new IllegalArgumentException("Cannot divide by zero");
        }
        return a / b;
    }

    /** Personal ShopCalc formula for N=142: 9x + 12. */
    public int score(int x) {
        return x * SCORE_K + SCORE_C;
    }
}
