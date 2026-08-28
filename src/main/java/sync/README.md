# 15 — Sync

**Kata 1:** a `Counter` that survives 16 threads × 1000 increments without losing a single one.
**Kata 2:** a `Cache` where a given key is loaded exactly once, even when 8 threads ask for it at the same moment.
**New ideas:** data races, `synchronized`, `LongAdder`, `ConcurrentHashMap` — and why "just add a lock" is not a design.

## Step 1 — the test that wants to break

16 threads each run 1000 `increment()` calls. The arithmetic says the answer is 16000:

```java
ExecutorService executor = Executors.newFixedThreadPool(threads);
CyclicBarrier start = new CyclicBarrier(threads);
// ... 16 tasks, each waits on `start`, then increments 1000 times ...
assertEquals(threads * increments, counter.count());
```

The `CyclicBarrier` is the trick: every thread waits until all 16 are lined up, then they all hit `count++` at the same moment. Written naively:

```java
public void increment() {
    count++;
}
```

`count++` reads `count`, adds one, writes it back. Two threads can interleave right between the read and the write, and both write the same number back — **one increment is lost**. RED: run it and 16000 comes back smaller (on a single core the race may stay hidden — that's why we use a barrier and many threads).

## Step 2 — `synchronized`: make read-modify-write atomic

```java
public synchronized void increment() {
    count++;
}
```

`synchronized` takes the object's monitor for the whole body, so one thread owns the read-modify-write at a time. And `count()` must be `synchronized` too — reading while another thread writes needs the same guard to see a consistent value. GREEN.

## Java-specific notes — the vocabulary

- `volatile` buys **visibility** (no stale read) but *not* atomicity: three threads can still race on `count++`. `synchronized` gives both.
- For a single running counter the idiomatic choice is `LongAdder` — built for exactly this read-modify-write storm:

```java
public final class Counter {
    private final LongAdder count = new LongAdder();

    public void increment() {
        count.increment();
    }

    public long count() {
        return count.sum();
    }
}
```

## Kata 2 — the cache: correctness by construction

Loading is expensive, so the same key must trigger the load **once**. A `HashMap` behind one big lock would serialize every read and every load on a single lock — slow and sad. Reach for `ConcurrentHashMap`:

```java
public String compute(String key) {
    return values.computeIfAbsent(key, loader);
}
```

`computeIfAbsent` is atomic *per key*: concurrent callers of the **same** key share the loaded value (the loader runs exactly once); callers of **different** keys proceed in parallel. The test proves it with the same barrier trick — 8 threads hitting 4 keys must trigger exactly 4 loads:

```java
assertEquals(keys.size(), loads.get());
```

## Java-specific notes

- "Just add a lock" fails on two axes: **scope** (lock too big → everything serialized) and **granularity** (one lock for all keys → needlessly slow reads).
- Prefer immutable data and the concurrent collection over hand-rolled locks: you write less code and the invariants come from the JDK rather than from your discipline.

## Run it

```bash
gradle test --tests "sync.*"
```

**Key takeaway:** a data race is invisible until it isn't. Barriers and many threads make it appear; `synchronized` fixes this particular path — but the better fix is choosing the concurrent building block (`LongAdder`, `ConcurrentHashMap`) where correctness is built in, not bolted on.

Next: [16 — reflection](../reflection/README.md) — what frameworks do that you almost never should.