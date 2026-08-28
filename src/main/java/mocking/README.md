# 12 — Mocking

**Kata:** a `Countdown` that prints `3, 2, 1, Go!` with a one-second pause between numbers —
tested *without waiting three seconds*.
**New ideas:** hand-rolled test doubles: a `fake` (RecordingWriter) and a `spy` (RecordingSleeper).
quii builds the same lesson with `Sleeper` + `SpySleeper`.

## Why we need doubles

The production countdown sleeps for real (`Thread.sleep`, `Sleeper.sleep`, ...). A test that let
it sleep would take seconds per run — and worse, would depend on a wall clock. quii's insight:
the *behaviour* to verify is "write line, then sleep, then write next line" — not "actually
waited". So you inject the seam (chapter 11) and provide a *double* that records instead of
sleeping.

## Step 1 — declare the seams

```java
@FunctionalInterface
public interface Writer {
    void write(String line);
}

@FunctionalInterface
public interface Sleeper {
    void sleep(Duration duration);
}
```

## Step 2 — the test first

```java
Countdown countdown = new Countdown(writer, sleeper);
countdown.run();

assertEquals(List.of("3\n", "2\n", "1\n", "Go!\n"), writer.lines());
assertEquals(List.of(Duration.ofSeconds(1), Duration.ofSeconds(1), Duration.ofSeconds(1)), sleeper.sleeps());
```

Two expectations, one loop. **RED** (`Countdown` missing), then:

```java
public void run() {
    for (int i = 3; i > 0; i--) {
        writer.write(i + "\n");
        sleeper.sleep(Duration.ofSeconds(1));
    }
    writer.write("Go!\n");
}
```

## Step 3 — the fake and the spy

The two test classes are tiny and *bespoke* — that's the point:

```java
private static final class RecordingWriter implements Writer {
    private final List<String> lines = new ArrayList<>();
    @Override public void write(String line) { lines.add(line); }
    List<String> lines() { return List.copyOf(lines); }
}

private static final class RecordingSleeper implements Sleeper {
    private final List<Duration> sleeps = new ArrayList<>();
    @Override public void sleep(Duration duration) { sleeps.add(duration); }
    List<Duration> sleeps() { return List.copyOf(sleeps); }
}
```

Vocabulary, because interviews love it:

| Double | What it does | Here |
|--------|--------------|------|
| **Fake** | working but simplified implementation | `RecordingWriter` collects output |
| **Spy** | records calls for later assertions | `RecordingSleeper` records durations |
| **Stub** | returns canned answers | (later, when method returns values) |
| **Mock** | asserts its own calls (verification) | libraries like Mockito add convenience |

Your two classes are a fake + a spy; Mockito just automates the same idea.

## Step 4 — the test proves the ordering

The assertion is *implicit but real*: the expected `List`s are ordered, so the test proves
`write → sleep → write → sleep → write → sleep → Go!` — exactly the contract, without one second
of slow code.

## Java-specific notes

- `Duration.ofSeconds(1)` — `java.time.Duration` is the typed "one second". The spy asserts on
  it, so the test catches someone passing `Duration.ofMillis(500)`.
- The hand-rolled double lives *inside the test class* (`private static final class`) — it's
  private to the test and can't leak into production code.
- In real projects (Spring, JPA, HTTP), the seam is an interface like `UserRepository` or
  `HttpClient`, and the double is a Mockito `@Mock`. Same shape you just built, one annotation
  instead of the class. Mockito adds *verification* (`verify(dao).save(user)`) which equals your
  `Recording` asserts.

## Interview gold

"how would you test code that sleeps / talks to a database / calls an HTTP API?"
→ *"inject the collaborator behind an interface, replace it with a recording double, assert on
the calls"*. That sentence paints the whole picture — the DI of chapter 11 meeting the double of
this chapter.

## Run it

```bash
gradle test --tests "mocking.CountdownTest"
```

**Key takeaway:** never test the slow/fragile thing — test the *contract* it participates in.
Inject the seam, observe through it, assert the choreography.

That closes the quii "fundamentals" arc. Next on the roadmap: concurrency
(`CompletableFuture`), reflection, and a test-first real-world project.