package optionals;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.Map;
import java.util.Optional;
import java.util.NoSuchElementException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PhoneBookTest {

    private final PhoneBook book = new PhoneBook(Map.of(
            "Alice", "111",
            "Bob", "222"
    ));

    @Test
    @DisplayName("find returns what's there, wrapped as Optional")
    void findReturnsAPresentOptionalForAKnownName() {
        Optional<String> found = book.find("Alice");

        assertTrue(found.isPresent());
        assertEquals("111", found.get());
    }

    @Test
    @DisplayName("find returns an empty Optional for an unknown name — never null")
    void findReturnsEmptyOptionalForAnUnknownName() {
        assertFalse(book.find("nobody").isPresent());
    }

    @Test
    void orElseReturnsTheValueWhenPresent() {
        assertEquals("111", book.findOrDefault("Alice", "UNKNOWN"));
    }

    @Test
    void orElseReturnsTheFallbackWhenAbsent() {
        assertEquals("UNKNOWN", book.findOrDefault("nobody", "UNKNOWN"));
    }

    @Test
    void orElseThrowFailsTheDesignatedWay() {
        NoSuchEntryException exception =
                assertThrows(NoSuchEntryException.class, () -> book.findOrThrow("nobody"));

        assertEquals("no entry for 'nobody'", exception.getMessage());
    }
}