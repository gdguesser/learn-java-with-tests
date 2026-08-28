package concurrency;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class WebsiteCheckerTest {

    private static final List<String> SITES =
            List.of("https://guesser.dev", "http://insecure.example", "https://ok.example");

    @Test
    void reportsWhichSitesRespond() {
        WebsiteChecker checker = new WebsiteChecker(site -> site.startsWith("https"));

        Map<String, Boolean> results = checker.check(SITES);

        assertEquals(Map.of(
                "https://guesser.dev", true,
                "http://insecure.example", false,
                "https://ok.example", true), results);
    }

    @Test
    @DisplayName("starts every check before any finishes — parallel, not sequential")
    void checksSitesConcurrently() throws Exception {
        int sites = 5;
        List<String> urls = new ArrayList<>();
        for (int i = 0; i < sites; i++) {
            urls.add("https://site-" + i + ".example");
        }

        CountDownLatch started = new CountDownLatch(sites);
        CountDownLatch release = new CountDownLatch(1);
        WebsiteChecker checker = new WebsiteChecker(url -> {
            started.countDown();
            awaitQuietly(release);
            return true;
        });

        ExecutorService test = Executors.newSingleThreadExecutor();
        boolean allStarted;
        try {
            Future<Map<String, Boolean>> check = test.submit(() -> checker.check(urls));
            try {
                allStarted = started.await(2, TimeUnit.SECONDS);
            } finally {
                release.countDown();
            }
            check.get(2, TimeUnit.SECONDS);
        } finally {
            test.shutdownNow();
        }

        assertTrue(allStarted, "all five checks should start while the checker is still blocked");
    }

    private static void awaitQuietly(CountDownLatch latch) {
        try {
            latch.await();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}