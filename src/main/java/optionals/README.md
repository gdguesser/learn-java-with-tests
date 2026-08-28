# 09 — Optionals

**Kata:** a `PhoneBook` whose `find(String)` can miss, without ever returning `null`.
**New ideas:** `Optional<T>`, `orElse`, `orElseThrow`, and *designing absence* before it surprises you.

## No zero values in Java

Go's strategy: a missing map entry yields the zero value (`""`), possibly a `, ok` boolean.

```go
value, ok := m["key"]   // ok tells you it was really there
if !ok { ... }
```

Java's historical trap: `m.get("key")` returns `null` and nothing tells you. `Optional` fixes the
*type*: a method returning `Optional<String>` says "I might not have a value", forcing callers to
handle it.

```java
public Optional<String> find(String name) {
    return Optional.ofNullable(entries.get(name));
}
```

Test-first, across the three ways a caller consumes the result:

```java
@Test
void findReturnsAPresentOptionalForAKnownName() {
    Optional<String> found = book.find("Alice");
    assertTrue(found.isPresent());
    assertEquals("111", found.get());
}

@Test
void findReturnsEmptyOptionalForAnUnknownName() {
    assertFalse(book.find("nobody").isPresent());
}
```

**RED**, then implement, **GREEN**.

## Step 2 — `orElse`: the safe extraction

`present`/`absent` → one usable string:

```java
public String findOrDefault(String name, String fallback) {
    return find(name).orElse(fallback);
}
```

Two tests, one method — the contract is "give me the phone number or this default". No `null`
check at the call site.

## Step 3 — `orElseThrow`: absence becomes an *exception*

Sometimes missing *should* be loud:

```java
public String findOrThrow(String name) {
    return find(name).orElseThrow(() -> new NoSuchEntryException(name));
}
```

Test the failure path with `assertThrows` — first glimpse of chapter 10:

```java
NoSuchEntryException exception =
        assertThrows(NoSuchEntryException.class, () -> book.findOrThrow("nobody"));
assertEquals("no entry for 'nobody'", exception.getMessage());
```

## The three `map` flows

`Optional.get()` + `isPresent` is the *if-null dance*. Production habit, test-driven:

- `.orElse(default)` — value or fallback (covered above)
- `.orElseThrow(Supplier)` — value or fail loudly (covered above)
- `.map(...)` on the Optional, then `.orElse(...)` — transform only if present

Revolut codebases lean on exactly these three. Interviews will hand you "look up X, transform, or
default", and they want `optional.map(...).orElse(...)` — not `if (x == null)`.

## Java-specific notes

- **Never** return `null` from a method that says `Optional`. `Optional.ofNullable` vs `Optional.of`
  — you want the former whenever `null` is possible.
- `Optional` is *not* a collection — no `stream()`, no `forEach` abuse. It's a one-Slot box.
- `Map.copyOf(entries)` defensively clones on construction — the record-immutability habit
  (ch. 05) applied to collections.

## Run it

```bash
gradle test --tests "optionals.*"
```

**Key takeaway:** absence is a *design decision*, not an accident. Returning `Optional` makes the
empty case part of the contract, and the tests lock in how callers must handle it.

Next: [10 — exceptions](../exceptions/README.md) — what `assertThrows` is really telling you.