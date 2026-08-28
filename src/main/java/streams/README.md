# 08 — Streams

**Kata:** transform and reduce lists functionally — `filter`, `map`, `distinct`, `sum`.
**New ideas:** the `Stream` API, method references, and the three verbs of functional collection
processing.

## Go has no streams; you do

Go's answer to processing slices is loops and, more recently, `slices`/`maps` + generic helpers.
Java's answer is the **Stream API**: a pipeline of operations, `source → filters/maps → reduce`, that
reads like the *intent* rather than the mechanism.

Every stream exercise is written test-first, so the API is self-explanatory:

```java
@Test
void evensFiltersTheList() {
    assertEquals(List.of(2, 4, 6), Numbers.evens(List.of(1, 2, 3, 4, 5, 6)));
}
```

**RED** → implement:

```java
public static List<Integer> evens(List<Integer> numbers) {
    return numbers.stream()
            .filter(n -> n % 2 == 0)
            .toList();
}
```

GREEN. The three stream verbs, all test-first:

| Operation | Mindset | Java |
|-----------|---------|------|
| `filter` | *keep* | `stream().filter(predicate)` |
| `map` | *transform each* | `stream().map(function)` |
| terminal | *produce a result* | `.toList()`, `.count()`, `.sum()` |

## Step 2 — `map` and reduce

```java
@Test
void sumOfSquaresReducesToASingleValue() {
    assertEquals(14, Numbers.sumOfSquares(List.of(1, 2, 3)));
}
```

```java
public static int sumOfSquares(List<Integer> numbers) {
    return numbers.stream()
            .mapToInt(n -> n * n)   // maps AND unboxes to int stream
            .sum();                 // reduces to one number
}
```

`.mapToInt` is the *specialized* stream avoiding boxing — this is the `[]int` equivalent. And
`sum` is a `reduce` in disguise.

## Step 3 — `distinct` collects

```java
public static long countDistinct(List<Integer> numbers) {
    return numbers.stream().distinct().count();
}
```

## Java-specific notes

- **Method references:** `stream().map(s -> s.length())` can be written `stream().map(String::length)`.
  Use them where they read cleanly; interviews read them as fluency.
- **`.toList()`** (Java 16+) returns an unmodifiable list; `.collect(Collectors.toList())` is the
  older form. Prefer `.toList()`.
- **Laziness:** streams are *lazy* (nothing runs until a terminal op). `filter` first means
  `map` runs on fewer elements — performance matters as inputs grow. Tests won't show you this;
  it's a design habit.
- **Parallel:** `stream().parallel()...` exists, but as quii warns: don't reach for concurrency
  until a test *proves* you need it (concurrency chapter, roadmap).

## Why Revolut-style interviews love this

Live-coding a correct, readable pipeline (`filter/map/reduce`) in 30 seconds is a huge signal.
Combine with records (ch. 05) and Optional (ch. 09) and you answer most "write me a function
that processes X" questions with one clean chain.

## Run it

```bash
gradle test --tests "streams.NumbersTest"
```

**Key takeaway:** streams replace loops the way loops replaced goto — the test describes the
*what*, the pipeline describes the *how*. If a pipeline starts feeling clever, your tests will
(out)date you about it.

Next: [09 — optionals](../optionals/README.md) — missing values without `null`.