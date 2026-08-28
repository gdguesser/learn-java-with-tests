package collections;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class SumTest {

    @Test
    void sumsANonEmptyList() {
        assertEquals(15, Sum.sum(List.of(1, 2, 3, 4, 5)));
    }

    @Test
    void sumsAnEmptyListToZero() {
        assertEquals(0, Sum.sum(List.of()));
    }

    @Test
    void sumsASingleElement() {
        assertEquals(7, Sum.sum(List.of(7)));
    }

    @Test
    void sumsManyLists() {
        List<List<Integer>> input = List.of(
                List.of(1, 2),
                List.of(0, 9),
                List.of(3)
        );

        int result = Sum.sumAll(input);

        assertEquals(15, result);
    }

    @Test
    void sumsManyListsWhenSomeAreEmpty() {
        List<List<Integer>> input = List.of(
                List.of(1, 2),
                List.of(),
                List.of(3)
        );

        int result = Sum.sumAll(input);

        assertEquals(6, result);
    }
}