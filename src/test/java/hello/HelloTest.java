package hello;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class HelloTest {

    @Test
    @DisplayName("greets someone by name")
    void greetsByName() {
        String greeting = Hello.greet("Gabriel");

        assertEquals("Hello, Gabriel!", greeting);
    }

    @Test
    @DisplayName("greets the whole world when no name is given")
    void greetsTheWorldByDefault() {
        assertEquals("Hello, World!", Hello.greet(""));
    }

    @Test
    @DisplayName("treats null like an empty name")
    void greetsTheWorldForNull() {
        assertEquals("Hello, World!", Hello.greet(null));
    }
}