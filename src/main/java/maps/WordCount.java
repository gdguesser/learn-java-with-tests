package maps;

import java.util.HashMap;
import java.util.Map;

public final class WordCount {

    private WordCount() {
    }

    public static Map<String, Integer> count(String sentence) {
        Map<String, Integer> counts = new HashMap<>();
        for (String word : sentence.toLowerCase().split("\\s+")) {
            if (!word.isBlank()) {
                counts.merge(word, 1, Integer::sum);
            }
        }
        return counts;
    }

    public static Map<String, Long> countWithStreams(String sentence) {
        return sentence.toLowerCase().lines()
                .flatMap(line -> java.util.Arrays.stream(line.split("\\s+")))
                .filter(word -> !word.isBlank())
                .collect(java.util.stream.Collectors.groupingBy(
                        word -> word, java.util.stream.Collectors.counting()));
    }
}