package di;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class GreeterTest {

    @Test
    void sendsTheGreeting() {
        List<String> sent = new ArrayList<>();
        Greeter greeter = new Greeter(sent::add);

        greeter.greet("Gabriel");

        assertEquals(List.of("Hello, Gabriel"), sent);
    }

    @Test
    void defaultsToHelloWorld() {
        List<String> sent = new ArrayList<>();
        Greeter greeter = new Greeter(sent::add);

        greeter.greet("");

        assertEquals(List.of("Hello, World"), sent);
    }

    @Test
    void canCountWithoutCaringAboutWhatsSent() {
        CountingSender sender = new CountingSender();
        Greeter greeter = new Greeter(sender);

        greeter.greet("A");
        greeter.greet("B");

        assertEquals(2, sender.count());
    }

    private static final class CountingSender implements Sender {

        private int count;

        @Override
        public void send(String message) {
            count++;
        }

        int count() {
            return count;
        }
    }
}