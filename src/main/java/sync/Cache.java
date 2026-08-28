package sync;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Function;

public final class Cache {

    private final Function<String, String> loader;
    private final Map<String, String> values = new ConcurrentHashMap<>();

    public Cache(Function<String, String> loader) {
        this.loader = loader;
    }

    public String compute(String key) {
        return values.computeIfAbsent(key, loader);
    }
}