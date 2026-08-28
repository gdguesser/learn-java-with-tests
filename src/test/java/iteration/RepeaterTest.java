package iteration;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.assertEquals;

class RepeaterTest {

    @Test
    void repeatsACharacterFiveTimes() {
        assertEquals("aaaaa", Repeater.repeat("a", 5));
    }

    @Test
    void repeatsMoreThanOneCharacter() {
        assertEquals("ababab", Repeater.repeat("ab", 3));
    }

    @Test
    void repeatingZeroTimesYieldsEmptyString() {
        assertEquals("", Repeater.repeat("a", 0));
    }

    @ParameterizedTest(name = "repeat(\"{0}\", {1}) = \"{2}\"")
    @CsvSource({
            "a, 1, a",
            "a, 2, aa",
            "ho, 3, hohoho",
            "x, 4, xxxx"
    })
    void repeatsCombinations(String text, int times, String expected) {
        assertEquals(expected, Repeater.repeat(text, times));
    }
}