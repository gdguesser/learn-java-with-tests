# Learn Java with Tests

A TDD (test-driven development) course for Java, inspired by [Learn Go with Tests](https://quii.gitbook.io/learn-go-with-tests) by Chris James.

The idea is the same: you learn Java **by writing tests first**. Every chapter is a tiny,
self-contained package. You read the failing test, implement the minimum code to make it pass,
then refactor. The feedback loop is as fast as your test runner — no app to boot, no framework
magic, just `gradle test`.

## How to use this course

1. Read the chapter's `README.md` (in each package directory).
2. Don't rush to the solution. The TDD loop matters more than the answer:
   - Write a failing test → run it → watch it fail (**RED**)
   - Write the minimum code to make it pass (**GREEN**)
   - Clean up the code, keeping the tests green (**REFACTOR**)
3. Run the tests.

```bash
# run every chapter
gradle test

# run a single chapter
gradle test --tests "hello.*"
```

Practising this way builds the skills that make you fast at designing testable, well-factored
code — whether you're studying for interviews or shipping a real codebase.

## Requirements

- JDK 21+
- Gradle 8+ (or use your IDE's built-in runner)
- No frameworks, no Spring, no web server. Just JUnit 5 and plain Java.

## Chapters

| # | Package      | Katas | You'll learn |
|---|--------------|-------|--------------|
| 01 | `hello`        | Greeting | Your first test, `@Test`, `assertEquals`, `@DisplayName` |
| 02 | `integers`     | Adder | `assertEquals`, parameterized tests (`@ParameterizedTest`, `@CsvSource`) |
| 03 | `iteration`    | Repeater | Loops, `StringBuilder`, refactoring to `String.repeat` |
| 04 | `collections`  | Sum, SumAll | `List`, `List.of`, enhanced for-loop, streams refactor |
| 05 | `structs`      | Rectangle/Circle/Triangle | Records, methods on records, `assertEquals` with delta |
| 06 | `interfaces`   | Shape + AreaTable | Interfaces, polymorphism, `String.format` |
| 07 | `maps`         | WordCount | `Map`, `HashMap`, `merge`, streams `groupingBy` refactor |
| 08 | `streams`      | Numbers | `filter`, `map`, reduce/`sum`, `toList` |
| 09 | `optionals`    | PhoneBook | `Optional`, `orElse`, `orElseThrow`, `isPresent` |
| 10 | `exceptions`   | Calculator, IntParser | `assertThrows`, `assertAll`, checked vs unchecked |
| 11 | `di`           | Greeter/Application | Constructor injection, `@FunctionalInterface`, composition root |
| 12 | `mocking`      | Countdown | Hand-rolled fakes & spies, testing the choreography not the wait |

They can be read in any order; each chapter is self-contained. Chapters 01–04 are the language
basics, 05–07 build data + behaviour (records → interfaces → maps), and 08–10 are where the
modern Java style — streams, `Optional`, exceptions as design — really earns its keep.

## For readers of Learn Go with Tests

You can work through this course completely standalone. If you are also familiar with the
original, the table below maps its chapters onto this course so you can jump straight in:

| Learn Go with Tests | Here |
|---------------------|------|
| Hello, world        | 01 `hello` |
| Integers            | 02 `integers` |
| Iteration           | 03 `iteration` |
| Arrays & slices     | 04 `collections` |
| Structs, methods & interfaces | 05-06 `structs`, `interfaces` |
| Maps                | 07 `maps` |
| (Not in the original) | 08-10 `streams`, `optionals`, `exceptions` (+ `concurrency`, etc. later) |

## Roadmap

Chapters still planned:

- **Concurrency** — `CompletableFuture`, virtual threads, `ExecutorService`
- **Select / Context** — coordinating multiple futures (`CompletableFuture.anyOf`)
- **Reflection** — `Class`, `Method`, and why you almost never need it
- **Sync** — `synchronized`, `Lock`, `ConcurrentHashMap`, and why "just add a lock" isn't a design
- **Real project** — a small HTTP server built test-first (no framework)
- **AssertJ** — fluent assertions, the modern replacement for raw `assertEquals`

Contributions and pull requests welcome.

## Study tips for interviews

- **Red before green.** Interviewers watch how you drive the design from tests.
- **Say the loop out loud.** "Test fails first, I name the behaviour, that drives the API."
- **Keep tests small and readable** — the test is documentation.
- **Records + streams + Optional** are the modern Java dialect; use them confidently in live coding.

Run the course the way you'd run a kata: `gradle test --tests "<package>.*"` per chapter,
daily, until the loop is muscle memory.