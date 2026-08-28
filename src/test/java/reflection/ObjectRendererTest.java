package reflection;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ObjectRendererTest {

    @Test
    void rendersFieldsOfAnyObject() {
        Person person = new Person("Ada", 42);

        String rendered = new ObjectRenderer().render(person);

        assertTrue(rendered.contains("name=Ada"));
        assertTrue(rendered.contains("age=42"));
    }

    @Test
    void invokesAMethodByName() {
        Object result = new ObjectRenderer().invoke(new Person("Ada", 42), "name");

        assertEquals("Ada", result);
    }

    @Test
    void unwrapsTheCauseOfAThrowingMethod() {
        IllegalStateException exception = assertThrows(
                IllegalStateException.class,
                () -> new ObjectRenderer().invoke(new Person("Ada", 42), "panic"));

        assertEquals("boom", exception.getMessage());
    }

    record Person(String name, int age) {

        public void panic() {
            throw new IllegalStateException("boom");
        }
    }
}