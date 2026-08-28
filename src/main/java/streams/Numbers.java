package streams;

import java.util.List;

public final class Numbers {

    private Numbers() {
    }

    public static List<Integer> evens(List<Integer> numbers) {
        return numbers.stream()
                .filter(n -> n % 2 == 0)
                .toList();
    }

    public static List<Integer> squares(List<Integer> numbers) {
        return numbers.stream()
                .map(n -> n * n)
                .toList();
    }

    public static int sumOfSquares(List<Integer> numbers) {
        return numbers.stream()
                .mapToInt(n -> n * n)
                .sum();
    }

    public static long countDistinct(List<Integer> numbers) {
        return numbers.stream()
                .distinct()
                .count();
    }
}