package exceptions;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class IntParserTest {

    @Test
    void parsesAValidInteger() {
        assertEquals(42, IntParser.parse("42"));
    }

    @Test
    @DisplayName("garbage input raises a NumberFormatException")
    void parsesGarbageInputAsNumberFormatException() {
        assertThrows(NumberFormatException.class, () -> IntParser.parse("not-a-number"));
    }
}