# 14 — Select

**Kata:** a `Racer` that returns whichever of two tasks finishes first — and fails loudly if neither does in time.
**New ideas:** `CompletableFuture.anyOf`, timeouts with `get(long, TimeUnit)`, and turning a "might hang forever" into a tested failure.

## The pattern: the caller doesn't know who wins

Some decisions can't be made by the caller: "call the primary, but if it's slow, use the backup" is a **race**. No amount of inspection tells you which will finish first — so the answer is "whichever completes first, give me that one."

## Step 1 — the test: the slow one cannot win

Make the two tasks so far apart that the outcome is deterministic without asserting on time:

```java
@Test
void returnsTheFasterResponse() {
    String winner = Racer.race(
            sleepy(10, "fast"),
            sleepy(1_000, "slow"),
            Duration.ofSeconds(3));

    assertEquals("fast", winner);
}
```

The loser takes 100× longer than the winner. No timing assertion — just "the fast one must win."

## Step 2 — `CompletableFuture.anyOf`

Both tasks run as futures; `anyOf` completes as soon as the first one does:

```java
CompletableFuture<Object> winner = CompletableFuture.anyOf(
        CompletableFuture.supplyAsync(asSupplier(first)),
        CompletableFuture.supplyAsync(asSupplier(second)));
return (String) winner.get(timeout.toMillis(), TimeUnit.MILLISECONDS);
```

Note the awkward type: `anyOf` returns `CompletableFuture<Object>` because its parts could have different types. That's the Java flavour of "select over a channel": *first to finish decides*.

## Step 3 — a timeout that fails loudly

`get(timeout)` throws `TimeoutException` when neither task makes it in time. That should surface as a clean, user-visible contract — a request that can't be answered should fail, not hang:

```java
@Test
void givesUpWhenNoOneRespondsInTime() {
    NoResponderException exception = assertThrows(
            NoResponderException.class,
            () -> Racer.race(
                    sleepy(2_000, "first"),
                    sleepy(2_000, "second"),
                    Duration.ofMillis(50)));

    assertTrue(exception.getMessage().contains("no responder"));
}
```

All the failure paths — the loser, the timeout, the exception unwrapping — are now pinned by tests, exactly like the error contracts in chapter 10.

## Java-specific notes

- **Checked exceptions at the async seam:** `Callable` throws `Exception`, but `supplyAsync` takes a `Supplier` that can't. The `asSupplier` helper catches and rethrows as unchecked — the pragmatic modern answer to checked-exception pain at the seam:

```java
private static Supplier<String> asSupplier(Callable<String> task) {
    return () -> {
        try {
            return task.call();
        } catch (Exception e) {
            throw new IllegalStateException(e);
        }
    };
}
```

- **Unwrap `ExecutionException`:** `get()` wraps the real failure; work with `e.getCause()`, not the wrapper.
- **Interrupted ≠ done:** on `InterruptedException`, restore the flag (`Thread.currentThread().interrupt()`) — swallowing it loses the signal that the thread should stop.
- **Abandoned tasks keep running:** the slow loser continues in the background after the winner returns. For fast-fail and cleanup that's the job of `cancel(true)` and, later, structured concurrency (see roadmap).
- On JDK 9+, the same idea reads as `future.orTimeout(duration).join()` — `orTimeout` does the timeout *on* the future.

## Run it

```bash
gradle test --tests "select.*"
```

**Key takeaway:** timeouts turn "might hang forever" into a tested, named failure. `anyOf` is how you race; `get(timeout)` is how you bound the wait.

Next: [15 — sync](../sync/README.md) — thread safety without "just add a lock".