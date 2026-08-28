package mocking;

import java.time.Duration;

public final class Countdown {

    private static final int START = 3;

    private final Writer writer;
    private final Sleeper sleeper;

    public Countdown(Writer writer, Sleeper sleeper) {
        this.writer = writer;
        this.sleeper = sleeper;
    }

    public void run() {
        for (int i = START; i > 0; i--) {
            writer.write(i + "\n");
            sleeper.sleep(Duration.ofSeconds(1));
        }
        writer.write("Go!\n");
    }
}