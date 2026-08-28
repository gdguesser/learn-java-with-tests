# 18 — AssertJ

**Kata:** a `Cart` of `CartItem`s asserted with AssertJ's fluent style — plus one earlier chapter's test converted.
**New ideas:** `assertThat(x).isEqualTo(...)`, `.hasSize(...)`, `.extracting(...)`, `assertThatThrownBy` — assertions that read like sentences and fail with a diff that tells the story.

## Why a whole chapter for assertions?

`assertEquals(expected, actual)` is fine — until the failure message says `expected: <3> but was: <2>` for a list and leaves you guessing which element was wrong. AssertJ reads left-to-right, names what you're checking, and builds failure messages from your *actual data*:

```java
assertThat(cart.items())
        .extracting(CartItem::name)
        .containsExactly("apple", "book");
```

A miss prints the real objects: `containing exactly (and in same order): ["apple", "book"] but could not find the following elements: ["book"]...` — with values, not indexes.

## Step 1 — the kata, asserted fluently

```java
@Test
void addsItemsAndTotalsTheirPrices() {
    Cart cart = new Cart();
    cart.add(new CartItem("apple", 200));
    cart.add(new CartItem("book", 900));

    assertThat(cart.size()).isEqualTo(2);
    assertThat(cart.total()).isEqualTo(1100);
    assertThat(cart.items())
            .extracting(CartItem::name)
            .containsExactly("apple", "book");
}
```

Each assert is self-describing. And because the failure message is derived from the values, the expected-vs-actual argument order from chapter 02 stops mattering entirely.

## Step 2 — converting chapter 04's test

Same `Sum` kata, same purpose, AssertJ voice:

```java
assertThat(Sum.sum(List.of(1, 2, 3))).isEqualTo(6);
assertThat(Sum.sum(List.of())).isZero();
```

`.isZero()` states intent; JUnit's `assertEquals(0, sum)` merely compares numbers.

## Going further — asserting contracts

Error cases read as specifications too:

```java
assertThatThrownBy(() -> racer.race(..., Duration.ofMillis(1)))
        .isInstanceOf(NoResponderException.class)
        .hasMessageContaining("no responder");
```

The exception contract of chapter 10, with less ceremony and a message that reads as documentation in review.

## Java-specific notes

- AssertJ is a **test-only** dependency (`assertj-core`); it never touches production code. It's the de-facto default for readable JUnit tests in the ecosystem.
- It drops into any existing project untouched — no migration needed beyond the import, as the conversion in this chapter showed.
- Chain as far as reads well, then stop; a 20-assert chain is a sign the test covers too much.
- The best two habits for test quality: one clear expectation per assert (or group of same-value asserts), and asserting on *behaviour the reader cares about* via `extracting`, not on internal representation.

## Run it

```bash
gradle test --tests "assertj.*"
```

**Key takeaway:** assertions are part of the API you read. Fluent assertions make the test read as documentation — and on failure, the diff is what actually moves you toward the fix.

Happy test-driving! With structured concurrency (`StructuredTaskScope`), JPMS modules, and JMH benchmarks still open on the roadmap, the loop you now own — kata, seams, tests, publish — carries every new topic.