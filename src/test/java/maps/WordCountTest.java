package maps;

import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;

class WordCountTest {

    @Test
    void countsEachWordOnce() {
        Map<String, Integer> counts = WordCount.count("the quick brown fox");

        assertEquals(Map.of(
                "the", 1,
                "quick", 1,
                "brown", 1,
                "fox", 1
        ), counts);
    }

    @Test
    void countsRepeatedWords() {
        Map<String, Integer> counts = WordCount.count("one two two three three three");

        assertEquals(Map.of(
                "one", 1,
                "two", 2,
                "three", 3
        ), counts);
    }

    @Test
    void countsCaseInsensitively() {
        Map<String, Integer> counts = WordCount.count("Go GO");

        assertEquals(Map.of("go", 2), counts);
    }

    @Test
    void streamVersionCountsTheSame() {
        Map<String, Long> counts = WordCount.countWithStreams("one two two three three three");

        assertEquals(Map.of(
                "one", 1L,
                "two", 2L,
                "three", 3L
        ), counts);
    }
}