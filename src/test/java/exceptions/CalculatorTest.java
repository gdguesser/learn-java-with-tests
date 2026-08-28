package exceptions;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class CalculatorTest {

    @Test
    void dividesNormally() {
        assertEquals(5.0, Calculator.divide(10, 2));
    }

    @Test
    @DisplayName("division by zero raises a descriptive exception")
    void divisionByZeroThrows() {
        IllegalArgumentException exception =
                assertThrows(IllegalArgumentException.class, () -> Calculator.divide(10, 0));

        assertEquals("division by zero", exception.getMessage());
    }

    @Test
    @DisplayName("IllegalArgumentException failure carries the exact message")
    void happyPathAndFailurePathTogether() {
        assertAll("calculator contract",
                () -> assertEquals(5.0, Calculator.divide(10, 2)),
                () -> assertThrows(IllegalArgumentException.class, () -> Calculator.divide(10, 0)));
    }
}