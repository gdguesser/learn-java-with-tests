# 13 — Concurrency

**Kata:** a `WebsiteChecker` that checks a list of URLs and reports which respond — checking them all at once.
**New ideas:** `ExecutorService`, `Future`, `CompletableFuture`, virtual threads — and why the loop that "looks right" isn't actually parallel.

## The problem: checking sites one by one

The naive implementation is a loop:

```java
public Map<String, Boolean> check(List<String> urls) {
    Map<String, Boolean> results = new HashMap<>();
    for (String url : urls) {
        results.put(url, checker.check(url));
    }
    return results;
}
```

GREEN on the first test... but each `checker.check(url)` takes however long the site takes. One slow site and the whole batch waits. Slow endpoints dominate wall time.

## Step 1 — the test that forces parallelism

How do you *test* that checks all start at the same time without touching a real network? Make the fake checker block on a latch:

```java
CountDownLatch started = new CountDownLatch(sites);
CountDownLatch release = new CountDownLatch(1);
WebsiteChecker checker = new WebsiteChecker(url -> {
    started.countDown();
    awaitQuietly(release);      // don't finish yet
    return true;
});
```

If the implementation is sequential, only **one** check ever starts before the first one returns — `started.await(2, SECONDS)` returns `false` and the test fails. Deterministic: no sleeps, no wall-clock flakiness.

## Step 2 — the famous trap: a stream that joins as it maps

An `ExecutorService` submits work; `Future.get()` waits for it:

```java
return urls.stream()
        .map(url -> CompletableFuture.supplyAsync(
                () -> Map.entry(url, checker.check(url)), executor))
        .map(CompletableFuture::join)   // TRAP: joins each before submitting the next
        .collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue));
```

Read the pipeline carefully: `.map(CompletableFuture::join)` **blocks** before the stream ever reaches the next URL. It compiles, passes a correctness test... and runs sequentially anyway. This is arguably the most common concurrency bug in the Java world, and it's invisible without a test like Step 1.

The fix is to submit **everything first**, then join:

```java
List<CompletableFuture<Map.Entry<String, Boolean>>> checks = urls.stream()
        .map(url -> CompletableFuture.supplyAsync(
                () -> Map.entry(url, checker.check(url)), executor))
        .toList();                     // terminal op: submits every task now
return checks.stream()
        .map(CompletableFuture::join)  // now joins are safe — all already running
        .collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue));
```

`.toList()` is the part that walks the whole stream — by the time it returns, every task is running in parallel. Step 1 turns **green**.

## REFACTOR — virtual threads (JDK 21)

The last mystery is the executor. A fixed pool means deciding the pool size; a single `ExecutorService` per call needs `shutdown` or it leaks threads. JDK 21 removes the dilemma:

```java
try (ExecutorService executor = Executors.newVirtualThreadPerTaskExecutor()) {
    ...
}
```

Each task gets its own **virtual thread** — cheap enough to create one per task, so there's no pool to size. Blocking on `LockSupport`/locks no longer ties up an expensive platform thread. And since Java 19, `ExecutorService` is `AutoCloseable`: the `try-with-resources` waits for all work and shuts the pool down for you.

## Java-specific notes

- `join()` wraps failures in `CompletionException`; `get()` throws `ExecutionException`. In this chapter the tasks can't throw, so `join` reads cleaner.
- `CompletableFuture` is composable (`thenApply`, `thenCombine`, `exceptionally`) — that composition is the road into chapter 14.
- Don't reach for parallelism until a test or a profile proves the sequential version is the bottleneck — but when you do, keep the blocking I/O off the caller's thread.

## Run it

```bash
gradle test --tests "concurrency.*"
```

**Key takeaway:** concurrency bugs hide behind code that "looks right". A test that proves N calls start simultaneously is worth more than any cleverness — and the fix is always the same shape: *submit everything, then join*.

Next: [14 — select](../select/README.md) — pick whichever completes first, or fail within a timeout.