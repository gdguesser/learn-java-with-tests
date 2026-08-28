# 11 — Dependency injection

**Kata:** a `Greeter` that depends on *how* it sends a message — and never builds it itself.
**New ideas:** constructor injection, a `@FunctionalInterface`, the composition root, and why in
Java "inject" is just "pass a dependency in".

## The problem with `System.out.println`

Start by writing the greeting the lazy way:

```java
public final class Greeter {
    public void greet(String name) {
        System.out.println("Hello, " + name);
    }
}
```

Works. But how do you *test* it? You'd have to capture `System.out` — global mutable state.
quii's chapter solves this in Go by passing an `io.Writer` in:

```go
func Greet(writer io.Writer, name string) {
    fmt.Fprintf(writer, "Hello, %s", name)
}
```

Java's equivalent: depend on an *interface you define*, not a concrete sink.

## Step 1 — write the test that forces the injection

The test *needs* a way to observe the output. So the first test written is also the one that
decides the design — pass the sink in:

```java
@Test
void sendsTheGreeting() {
    List<String> sent = new ArrayList<>();
    Greeter greeter = new Greeter(sent::add);

    greeter.greet("Gabriel");

    assertEquals(List.of("Hello, Gabriel"), sent);
}
```

`new Greeter(sent::add)` — a `List.add` lambda becomes the "sender". Before this test compiles,
you must define the seam:

```java
@FunctionalInterface
public interface Sender {
    void send(String message);
}
```

A `@FunctionalInterface` is Java's function-typed seam (like Go's `func(string)` params): any
single-method interface can be supplied by a lambda or method reference.

**RED** (`Greeter` missing) → the honest implementation:

```java
public final class Greeter {

    private final Sender sender;

    public Greeter(Sender sender) {
        this.sender = sender;
    }

    public void greet(String name) {
        if (name == null || name.isBlank()) {
            name = "World";
        }
        sender.send("Hello, " + name);
    }
}
```

**GREEN.** `final` field + constructor-assigned once — the dependency cannot be swapped later.
That's constructor injection: the object states "I need a Sender, always".

## Step 2 — PROD wiring is the *composition root*

Somewhere the real world has to supply the real dependency. One place, as far from the logic as
possible — the composition root:

```java
public final class Application {
    public static void main(String[] args) {
        Greeter greeter = new Greeter(System.out::println);
        greeter.greet("Gabriel");
    }
}
```

Now *tests* wire a capture list, *production* wires stdout. Same `Greeter`, zero changes. Run:
`gradle -q run` won't work (no application plugin) — run it from your IDE, or add
`id 'application'` to `build.gradle`. The point isn't the main; it's that wiring lives outside.

## Step 3 — a fake that counts (the mocking preview)

```java
private static final class CountingSender implements Sender {
    private int count;
    @Override public void send(String message) { count++; }
    int count() { return count; }
}

@Test
void canCountWithoutCaringAboutWhatsSent() {
    Greeter greeter = new Greeter(new CountingSender());
    greeter.greet("A");
    greeter.greet("B");
    assertEquals(2, greeter.count());
}
```

The test asserts how many times — not what was sent. That's a test double with a spy-like
behaviour before you ever installed Mockito.

## Java-specific notes

- **Spring does this for you.** Constructor injection is exactly what Spring Boot calls
  "dependency injection": you write the interface (`interface`), Spring supplies the
  implementation (`@Component`/`@Bean`) at the composition root. Interviewers want the *idea*,
  not the annotations.
- `@FunctionalInterface` is a *lint* annotation — a compile error if you add a second abstract
  method. `System.out::println` matches `void send(String)` (println has an overload for
  `String`).
- "Program to an interface, inject the dependency" — the same muscle as `Shape` in chapter 06.
  The difference: 06 wired inside the same class; here the caller *supplies* it.

## Run it

```bash
gradle test --tests "di.GreeterTest"
```

**Key takeaway:** if code is hard to test, it's not the tests' fault — it's the code's. Hardwiring
a side effect (`System.out.println`) outside the object's control is the smell; injecting a seam
makes behaviour observable *and* swap-in by design.

Next: [12 — mocking](../mocking/README.md) — full hand-rolled doubles: fakes + spies.