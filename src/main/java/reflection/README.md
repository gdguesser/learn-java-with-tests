# 16 — Reflection

**Kata:** an `ObjectRenderer` that turns any object into `field=value` lines — and can call a method by name — without knowing the class at compile time.
**New ideas:** `Class`, `Field`, `Method`, `setAccessible`, and the honest rule: reflection is for *frameworks*, not your application code.

## Step 1 — the test names the behaviour

We don't compile against `Person`; we hand the renderer any `Object`:

```java
@Test
void rendersFieldsOfAnyObject() {
    String rendered = new ObjectRenderer().render(new Person("Ada", 42));

    assertTrue(rendered.contains("name=Ada"));
    assertTrue(rendered.contains("age=42"));
}
```

`assertTrue` + `contains` rather than equality — because `getDeclaredFields()` gives no ordering guarantee. A lovely first lesson in the nature of reflection.

## Step 2 — `Class`, `Field`, `setAccessible`

```java
for (Field field : value.getClass().getDeclaredFields()) {
    field.setAccessible(true);
    result.append(field.getName()).append('=')
          .append(field.get(value)).append(lineSeparator);
}
```

- `getClass()` → the runtime `Class<...>` for the actual object.
- `getDeclaredFields()` returns *all* fields, including `private` (a record's fields are private final).
- `field.get(value)` reads the value; `setAccessible(true)` unlocks the private fields — exactly what JSON or ORM libraries do under the hood.

## Step 3 — calling a method you've never seen

```java
Method method = target.getClass().getMethod("panic");
return method.invoke(target);
```

`invoke` wraps any exception the *target* throws in `InvocationTargetException` — the real failure is one layer down. Unwrap it, keeping its message:

```java
} catch (InvocationTargetException e) {
    throw new IllegalStateException(e.getCause().getMessage(), e.getCause());
}
```

The `unwrapsTheCauseOfAThrowingMethod` test pins that contract: the caller sees the real `IllegalStateException("boom")`, not an opaque wrapper.

## REFACTOR — and now, don't use it

For any *specific* class, reflection is strictly worse than the straightforward direct code: no compile-time checks, slower, and a `NoSuchMethodException` at runtime instead of a compiler error. So the mature version touches the type directly:

```java
public String describe(Person person) {
    return "name=" + person.name() + lineSeparator + "age=" + person.age();
}
```

Keep the generic machinery only where the type genuinely cannot be known: **test frameworks** (JUnit finding `@Test` methods), **JSON mappers** (Jackson), **DI containers** (Spring wiring beans). That is reflection's natural habitat — and now you know what they're all actually doing.

## Java-specific notes

- Reflection trades compile-time safety for runtime flexibility. In application code, "I don't know the type" is usually a smell that a design — an interface, a `Map`, a `Function` — would fix with static types.
- Module system respects `setAccessible` only when the package is open; records make this explicit. Frameworks supply `--add-opens`, which is why you see it in app launchers.

## Run it

```bash
gradle test --tests "reflection.*"
```

**Key takeaway:** knowing `Class`/`Field`/`Method` demystifies every framework you'll ever use — but reach for them in *your* code only when no static type can do the job.

Next: [17 — webserver](../webserver/README.md) — a real HTTP server, built test-first.