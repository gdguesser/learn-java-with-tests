package integers;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.assertEquals;

class AdderTest {

    @Test
    void addsTwoIntegers() {
        assertEquals(4, Adder.add(2, 2));
    }

    @ParameterizedTest(name = "{0} + {1} = {2}")
    @CsvSource({
            "1, 2, 3",
            "2, 2, 4",
            "0, 5, 5",
            "-3, 3, 0",
            "100, 100, 200"
    })
    void addsPairsOfIntegers(int a, int b, int expected) {
        assertEquals(expected, Adder.add(a, b));
    }
}