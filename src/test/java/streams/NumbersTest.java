package streams;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class NumbersTest {

    @Test
    void evensFiltersTheList() {
        assertEquals(List.of(2, 4, 6), Numbers.evens(List.of(1, 2, 3, 4, 5, 6)));
    }

    @Test
    void squaresTransformsEveryElement() {
        assertEquals(List.of(1, 4, 9), Numbers.squares(List.of(1, 2, 3)));
    }

    @Test
    @DisplayName("sumOfSquares reduces to a single value")
    void sumOfSquaresReducesToASingleValue() {
        assertEquals(14, Numbers.sumOfSquares(List.of(1, 2, 3)));
    }

    @Test
    void countsDistinctElements() {
        assertEquals(3, Numbers.countDistinct(List.of(1, 2, 2, 3, 3, 3)));
    }

    @Test
    void handlesEmptyInput() {
        assertEquals(List.of(), Numbers.evens(List.of()));
        assertEquals(0, Numbers.sumOfSquares(List.of()));
    }
}