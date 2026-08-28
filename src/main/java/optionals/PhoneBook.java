package optionals;

import java.util.Map;
import java.util.Optional;

public final class PhoneBook {

    private final Map<String, String> entries;

    public PhoneBook(Map<String, String> entries) {
        this.entries = Map.copyOf(entries);
    }

    public Optional<String> find(String name) {
        return Optional.ofNullable(entries.get(name));
    }

    public String findOrDefault(String name, String fallback) {
        return find(name).orElse(fallback);
    }

    public String findOrThrow(String name) {
        return find(name).orElseThrow(() -> new NoSuchEntryException(name));
    }
}