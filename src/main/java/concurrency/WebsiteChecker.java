package concurrency;

import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.stream.Collectors;

public final class WebsiteChecker {

    private final Checker checker;

    public WebsiteChecker(Checker checker) {
        this.checker = checker;
    }

    public Map<String, Boolean> check(List<String> urls) {
        try (ExecutorService executor = Executors.newVirtualThreadPerTaskExecutor()) {
            List<CompletableFuture<Map.Entry<String, Boolean>>> checks = urls.stream()
                    .map(url -> CompletableFuture.supplyAsync(
                            () -> Map.entry(url, checker.check(url)), executor))
                    .toList();
            return checks.stream()
                    .map(CompletableFuture::join)
                    .collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue));
        }
    }
}