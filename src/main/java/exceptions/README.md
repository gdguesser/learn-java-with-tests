# 10 — Exceptions

**Kata:** `Calculator.divide` that can't divide by zero, `IntParser.parse` that rejects garbage.
**New ideas:** `assertThrows`, `assertAll`, and why exceptions are a *design* surface you test.

## Go errors vs Java exceptions

Go returns `error` and the caller checks it:

```go
result, err := divide(10, 0)
if err != nil { /* handle */ }
```

Java throws: control unwinds to a `catch`. The turning pair is `throw` (producer) and
`assertThrows` (test):

```java
public static double divide(double dividend, double divisor) {
    if (divisor == 0) {
        throw new IllegalArgumentException("division by zero");
    }
    return dividend / divisor;
}
```

## Step 1 — test the failure path from day one

Write both behaviours as tests (happy + failure), because "it throws" is a contract just like
"it returns 5":

```java
@Test
void dividesNormally() {
    assertEquals(5.0, Calculator.divide(10, 2));
}

@Test
void divisionByZeroThrows() {
    IllegalArgumentException exception =
            assertThrows(IllegalArgumentException.class, () -> Calculator.divide(10, 0));
    assertEquals("division by zero", exception.getMessage());
}
```

**RED** — `divide` doesn't exist. Implement (as above) → **GREEN**. Note what
`assertThrows(...).getMessage()` buys you: the test pins the *exception type* **and** its message.
Revolut-style reviewers read `assertThrows` as documentation of the error contract.

## Step 2 — `assertAll`: one test, many checks, no early abort

A Go table test loops and reports every case. JUnit's `assertEquals` stops at the first failure —
unless you group:

```java
@Test
void happyPathAndFailurePathTogether() {
    assertAll("calculator contract",
            () -> assertEquals(5.0, Calculator.divide(10, 2)),
            () -> assertThrows(IllegalArgumentException.class, () -> Calculator.divide(10, 0)));
}
```

`assertAll` reports *every* failing assertion, not just the first — the closest to quii's
"table-driven" feeling.

## Step 3 — the JDK throws too

`Integer.parseInt("garbage")` throws `NumberFormatException`. Your test just locks it:

```java
assertThrows(NumberFormatException.class, () -> IntParser.parse("not-a-number"));
```

**Checked vs unchecked** — the interview question hiding here: JDK **checked** exceptions
(e.g. `IOException`, `SQLException`) must be declared (`throws`...); runtime ones
(`IllegalArgumentException`, and every exception you throw yourself) don't. Unchecked is the
default for new APIs — that's why all the exceptions in this course are unchecked.

## Java-specific notes

- `assertThrows` needs an *executable*: `() -> Calculator.divide(10, 0)`. That lambda-interface
  is `Executable` — the test framework's equivalent of Go's `t.Fatal` on a `func() error`.
- Match the exception to the *lie*: `IllegalArgumentException` (bad argument) for division by
  zero, `NumberFormatException` (JDK's own) for parse garbage. The type *is* the message.
- Design discipline: throw at the *edge*, catch at the *boundary*. Your tests show both sides:
  the producer contract (`throw` + message) and the caller's weapon (`assertThrows`).

## Run it

```bash
gradle test --tests "exceptions.*"
```

**Key takeaway:** exceptions are return values with a different shape. Spec the failure modes in
tests like any other behaviour — type, message, and both paths — and your error handling stops
being an afterthought.

This wraps the core course: language basics (01–04), records + interfaces (05–06), maps (07),
streams (08), and modern absent/error handling (09–10). Next up on the roadmap: dependency
injection, mocking, and concurrency. Happy test-driving!