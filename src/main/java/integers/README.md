# 02 — Integers

**Kata:** `Adder.add(a, b)` returns the sum of two integers.
**New ideas:** `assertEquals` on primitives, parameterized tests — Java's answer to table-driven tests.

## The quii connection

The Go chapter "Integers" teaches table-driven tests:

```go
func TestAdder(t *testing.T) {
    sum := Add(2, 2)
    expected := 4
    if sum != expected {
        t.Errorf("expected '%d' but got '%d'", expected, sum)
    }
}
```

Java's equivalent vocabulary:

| Go | Java |
|----|------|
| `myFunction(...)` at package scope | static method on a final class |
| `if got != want { t.Errorf(...) }` | `assertEquals(want, got)` |
| table-driven test (`[]struct{...}` + loop) | `@ParameterizedTest` + `@CsvSource` |

## Step 1 — write the test

```java
package integers;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class AdderTest {

    @Test
    void addsTwoIntegers() {
        assertEquals(4, Adder.add(2, 2));
    }
}
```

Run it: **RED** — `Adder` doesn't exist, compilation fails.

## Step 2 — minimum code, then grow

```java
public static int add(int a, int b) {
    return a + b;   // one line, honest
}
```

**GREEN.**

## Step 3 — table-test it like Go

One test with one input is shallow. In Go you'd write a slice of cases and loop. In JUnit 5 the
idiom is a *parameterized test*:

```java
@ParameterizedTest(name = "{0} + {1} = {2}")
@CsvSource({
        "1, 2, 3",
        "2, 2, 4",
        "0, 5, 5",
        "-3, 3, 0"
})
void addsPairsOfIntegers(int a, int b, int expected) {
    assertEquals(expected, Adder.add(a, b));
}
```

`@CsvSource` gives you one row per input — the CSV table *is* your Go `[]struct`. The `name`
attribute makes every case read like a sentence in the test report: `2 + 2 = 4`.

## Java-specific notes

- `assertEquals` works on primitives directly; `int` vs `long` are different types, so JUnit
  offers overloads for each — the compiler will make you be explicit.
- Order matters: `assertEquals(**expected**, **actual**)`. Get it backwards and the failure
  message lies to you.
- `int` arithmetic doesn't overflow-check. `Integer.MAX_VALUE + 1` silently wraps. For money
  (this is Revolut-prep, after all) you'd reach for `BigDecimal` — but that's a later chapter
  about *types*, not about tests.

## Run it

```bash
gradle test --tests "integers.AdderTest"
```

**Key takeaway:** one test teaches you `assertEquals`; a parameterized test teaches you *value*.
Pairing `@CsvSource` with the test method gives you Go's table tests in one focused method.

Next: [03 — iteration](../iteration/README.md), where the test drives a `for` loop into existence.