# 01 — Hello, world

**Kata:** a `greet(String name)` function that returns a greeting.
**New ideas:** your first JUnit test, `@Test`, `assertEquals`, `@DisplayName`, the TDD loop.

## The TDD loop

This chapter exists to build muscle memory for the loop:

1. **RED** — write a test that describes behaviour you want, run it, watch it fail.
2. **GREEN** — write the minimum code to make that test pass.
3. **REFACTOR** — clean up the code, keeping the tests green.

Notice what writing the test first does: it forces you to decide the *shape* of your API
(the method name, its parameter, its return type) before you've written any implementation.
That's the whole game.

## Step 1 — write a failing test

```java
package hello;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class HelloTest {

    @Test
    void greetsByName() {
        String greeting = Hello.greet("Gabriel");

        assertEquals("Hello, Gabriel!", greeting);
    }
}
```

A few Java reactions to your Go muscle memory:

- Test **classes** go in `src/test/java/<package>/`, production code in `src/main/java/<package>/`.
- Tests are plain methods annotated with `@Test`, not functions starting with `Test`.
- `assertEquals(expected, actual)` — note the order: *expected first*, *actual second*. Go's
  `t.Errorf` had the same convention and the same reason: the diff reads "wanted X, got Y".
- Test classes don't need to be `public`; JUnit 5 runs package-private classes happily.

Run it:

```bash
gradle test --tests "hello.HelloTest"
```

**RED.** The class `Hello` doesn't exist... the test doesn't even compile. In Go that printed a
compiler error too. A test that cannot compile is a failing test — you know the behaviour isn't
there yet.

## Step 2 — make it pass

The *minimum* code. Cheat? No — the minimum:

```java
package hello;

public final class Hello {

    private Hello() {
    }

    public static String greet(String name) {
        return "Hello, Gabriel!";
    }
}
```

Run the tests: **GREEN**. The test passes... because you hard-coded it.

## Step 3 — the real refactor

Now write a second test that *forces* honest behaviour — greet someone else:

```java
@Test
@DisplayName("greets the whole world when no name is given")
void greetsTheWorldByDefault() {
    assertEquals("Hello, World!", Hello.greet(""));
}
```

Run it: **RED** (the hard-coded string is wrong for `""`). Now generalise:

```java
public static String greet(String name) {
    if (name == null || name.isBlank()) {
        return "Hello, World!";
    }
    return "Hello, " + name + "!";
}
```

The second test drove the real implementation out — **the test came first, then the code earned
the right to exist**.

## Java-specific notes

- `String.isBlank()` (Java 11+) — true for `""`, `"   "`, etc. Go's `strings.TrimSpace == ""`.
- `name == null` first: a `null` check must come before calling methods on the reference.
- `private Hello() {}` — a utility class that should never be instantiated. Java has no
  package-level functions, so static methods on a final class are the Go `func` equivalent.
- `assertEquals` with a `String`: fails on *exact* content. In Go you'd often compare
  `strings.EqualFold` for case-insensitivity; in tests, *always* decide the exact contract you
  want to lock in.

## Run it

```bash
gradle test --tests "hello.HelloTest"
```

**Key takeaway:** the test is not a chore — it's a *specification*. It defines the method
signature and the behaviour. Write it first and the design follows.

Next: [02 — integers](../integers/README.md), where one failing test teaches `assertEquals`
and parameterized tests.