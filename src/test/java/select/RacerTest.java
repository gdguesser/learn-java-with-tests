package select;

import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.util.concurrent.Callable;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RacerTest {

    private static final Duration COMFORTABLE_TIMEOUT = Duration.ofSeconds(3);

    @Test
    void returnsTheFasterResponse() {
        String winner = Racer.race(
                sleepy(10, "fast"),
                sleepy(1_000, "slow"),
                COMFORTABLE_TIMEOUT);

        assertEquals("fast", winner);
    }

    @Test
    void givesUpWhenNoOneRespondsInTime() {
        NoResponderException exception = assertThrows(
                NoResponderException.class,
                () -> Racer.race(
                        sleepy(2_000, "first"),
                        sleepy(2_000, "second"),
                        Duration.ofMillis(50)));

        assertTrue(exception.getMessage().contains("no responder"));
    }

    private static Callable<String> sleepy(long millis, String result) {
        return () -> {
            Thread.sleep(millis);
            return result;
        };
    }
}