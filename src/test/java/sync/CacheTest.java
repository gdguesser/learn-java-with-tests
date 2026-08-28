package sync;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CyclicBarrier;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.assertEquals;

class CacheTest {

    @Test
    void computesEachKeyOnceWhenManyThreadsAskForTheSameKeys() throws Exception {
        AtomicInteger loads = new AtomicInteger();
        Cache cache = new Cache(key -> {
            loads.incrementAndGet();
            return "loaded:" + key;
        });
        List<String> keys = List.of("a", "b", "c", "d");

        int threads = 8;
        CyclicBarrier start = new CyclicBarrier(threads);
        ExecutorService executor = Executors.newFixedThreadPool(threads);
        try {
            List<Future<?>> futures = new ArrayList<>();
            for (int i = 0; i < threads; i++) {
                futures.add(executor.submit(() -> {
                    awaitBarrier(start);
                    for (String key : keys) {
                        cache.compute(key);
                    }
                    return null;
                }));
            }
            for (Future<?> future : futures) {
                future.get();
            }
        } finally {
            executor.shutdownNow();
        }

        assertEquals(keys.size(), loads.get());
        assertEquals("loaded:a", cache.compute("a"));
    }

    private static void awaitBarrier(CyclicBarrier barrier) {
        try {
            barrier.await();
        } catch (Exception e) {
            throw new IllegalStateException(e);
        }
    }
}