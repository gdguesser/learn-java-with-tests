package select;

import java.time.Duration;
import java.util.concurrent.Callable;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import java.util.function.Supplier;

public final class Racer {

    private Racer() {
    }

    public static String race(Callable<String> first, Callable<String> second, Duration timeout) {
        CompletableFuture<Object> winner = CompletableFuture.anyOf(
                CompletableFuture.supplyAsync(asSupplier(first)),
                CompletableFuture.supplyAsync(asSupplier(second)));
        try {
            return (String) winner.get(timeout.toMillis(), TimeUnit.MILLISECONDS);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException(e);
        } catch (ExecutionException e) {
            throw new IllegalStateException(e.getCause());
        } catch (TimeoutException e) {
            throw new NoResponderException("no responder within " + timeout);
        }
    }

    private static Supplier<String> asSupplier(Callable<String> task) {
        return () -> {
            try {
                return task.call();
            } catch (Exception e) {
                throw new IllegalStateException(e);
            }
        };
    }
}