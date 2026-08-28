package mocking;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class CountdownTest {

    @Test
    @DisplayName("writes each number, sleeps one second, then Go")
    void countsDownAndStarts() {
        RecordingWriter writer = new RecordingWriter();
        RecordingSleeper sleeper = new RecordingSleeper();
        Countdown countdown = new Countdown(writer, sleeper);

        countdown.run();

        assertEquals(List.of("3\n", "2\n", "1\n", "Go!\n"), writer.lines());
        assertEquals(
                List.of(Duration.ofSeconds(1), Duration.ofSeconds(1), Duration.ofSeconds(1)),
                sleeper.sleeps());
    }

    private static final class RecordingWriter implements Writer {

        private final List<String> lines = new ArrayList<>();

        @Override
        public void write(String line) {
            lines.add(line);
        }

        List<String> lines() {
            return List.copyOf(lines);
        }
    }

    private static final class RecordingSleeper implements Sleeper {

        private final List<Duration> sleeps = new ArrayList<>();

        @Override
        public void sleep(Duration duration) {
            sleeps.add(duration);
        }

        List<Duration> sleeps() {
            return List.copyOf(sleeps);
        }
    }
}