# 05 — Structs (records)

**Kata:** Rectangle, Circle, Triangle with `perimeter()` and `area()`.
**New ideas:** records (Java's struct + methods), behaviour-driven method naming, floating-point
comparison with a delta.

## Go → Java

Go calls it a *struct with a method*:

```go
type Rectangle struct {
    Width  float64
    Height float64
}

func (r Rectangle) Perimeter() float64 {
    return 2 * (r.Width + r.Height)
}
```

Java's modern equivalent is a **record** — an immutable data type where the compiler gives you
the constructor, accessors, `equals`, `hashCode` and `toString` for free:

```java
public record Rectangle(double width, double height) {

    public double perimeter() {
        return 2 * (width + height);
    }

    public double area() {
        return width * height;
    }
}
```

Compare:

| Go | Java record |
|----|-------------|
| `r.Width`, `r.Height` | `width()`, `height()` (accessor, no field access) |
| struct is mutable | immutable by design |
| `func (r Rectangle) Perimeter()` | `double perimeter()` inside the record |
| fields you write yourself | constructor + accessors + `equals`/`hashCode`/`toString` generated |

## Step 1 — write the test first

```java
@Test
void calculatesPerimeter() {
    Rectangle rectangle = new Rectangle(10, 5);

    assertEquals(30, rectangle.perimeter(), 0.0001);
}
```

**RED** — `Rectangle` doesn't exist. Write a *stub*, not the working code:

```java
public record Rectangle(double width, double height) {
}
```

Compiles, `perimeter()` doesn't exist → still **RED**. Good: the test names the method before the
compiler has ever seen it.

## Step 2 — a subtle Java gotcha: floating-point

Now the honest, important part. `assertEquals(10, circle.perimeter(), 0.0001)` — see the **third
argument**?

```java
assertEquals(expected, actual, delta);
```

`double` arithmetic (`0.1 + 0.2 != 0.3` in Java as in every language) means *exact* equality on
floating point is fragile. The delta (`0.0001`) says "equal within one ten-thousandth". If you
forget it, JUnit 5 has a specific overload: `assertEquals(double, double)` warns you to add a
delta.

Use it on all geometry:

```java
@Test
void calculatesPerimeter() {
    Rectangle rectangle = new Rectangle(10, 5);
    assertEquals(30, rectangle.perimeter(), 0.0001);
}
```

**GREEN.**

## Step 3 — Circle and Triangle prove the pattern

`Circle.area()` = `π·r²`, `Triangle.area()` = Heron's formula √(s(s−a)(s−b)(s−c)).
Same shape: test drives the method, delta compares floats. (Also: `Math.sqrt`, `Math.PI` — the
`Math` class is your stdlib maths.)

## REFACTOR — parameterize

Three near-identical cases already? Table-test them. The Go:

```go
cases := []struct{ w, h, expected float64 }{ {10, 5, 30}, ... }
```

becomes JUnit:

```java
@ParameterizedTest(name = "Rectangle({0} x {1}) perimeter = {2}")
@CsvSource({ "10, 5, 30", "3, 4, 14", "1, 1, 4" })
void calculatesPerimeter(double width, double height, double expected) {
    assertEquals(expected, new Rectangle(width, height).perimeter(), 0.0001);
}
```

## Why this matters for interviews

Records are the *default* answer to "what's a plain data holder in modern Java?" (interviewers
will drag you toward `class Foo { private fields; getters; setters; equals... }` — you respond
"a record, unless I need mutability"). Immutability by default is exactly what test-driven
designs want: no hidden mutable state, no `setUp` noise, equals is honest.

## Run it

```bash
gradle test --tests "structs.*"
```

Next: [06 — interfaces](../interfaces/README.md) — make the shapes polymorphic through an interface.