package collections;

import java.util.List;

public final class Sum {

    private Sum() {
    }

    public static int sum(List<Integer> numbers) {
        int total = 0;
        for (int number : numbers) {
            total += number;
        }
        return total;
    }

    public static int sumAll(List<List<Integer>> numbersLists) {
        int total = 0;
        for (List<Integer> numbers : numbersLists) {
            total += sum(numbers);
        }
        return total;
    }
}