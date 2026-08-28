package exceptions;

public final class Calculator {

    private Calculator() {
    }

    public static double divide(double dividend, double divisor) {
        if (divisor == 0) {
            throw new IllegalArgumentException("division by zero");
        }
        return dividend / divisor;
    }
}