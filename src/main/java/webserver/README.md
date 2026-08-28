# 17 — Webserver

**Kata:** a tiny server that answers `GET /` and `GET /notes` and 404s everything else — over real HTTP, with no framework.
**New ideas:** the JDK's built-in `HttpServer` and `HttpClient`, keeping I/O at the edge, and a test that needs no fixed port, no daemons, and no network.

## Step 1 — the pure logic first (no sockets)

The *decision* — "which response for which path?" — doesn't need a server. Make it a plain function:

```java
public static Response route(String path) {
    return switch (path) {
        case "/" -> Response.ok("hello, tests");
        case "/notes" -> Response.ok("buy oat milk, learn Java");
        default -> Response.missing(path);
    };
}
```

`Response` is a record, `(int status, String body)`. The tests run in milliseconds with zero I/O:

```java
assertEquals(200, Router.route("/").status());
assertEquals("buy oat milk, learn Java", Router.route("/notes").body());
assertEquals(404, Router.route("/nope").status());
```

Every behaviour rule in the whole server lives here, tested without a socket.

## Step 2 — the wiring (thin, and only here)

`com.sun.net.httpserver.HttpServer` ships with the JDK, in module `jdk.httpserver`:

```java
server = HttpServer.create(new InetSocketAddress(port), 0);
server.createContext("/", this::handle);
```

The handler's only job is translation — parse the path, ask `Router`, write the bytes:

```java
private void handle(HttpExchange exchange) throws IOException {
    Response response = Router.route(exchange.getRequestURI().getPath());
    byte[] body = response.body().getBytes(StandardCharsets.UTF_8);
    exchange.getResponseHeaders().set("Content-Type", "text/plain; charset=utf-8");
    exchange.sendResponseHeaders(response.status(), body.length);
    try (OutputStream out = exchange.getResponseBody()) {
        out.write(body);
    }
}
```

All decisions stayed in `Router`; the server is a thin adapter. That is the I/O-at-the-edge habit from chapters 11–12 applied at process scale.

## Step 3 — the honest test: over a real socket

One integration test starts the server on **port 0** — "give me any free port" — then talks to it with the JDK's `HttpClient`:

```java
NotesServer server = new NotesServer(0);
server.start();
try {
    assertEquals("hello, tests", get(server, "/"));
    assertEquals(404, status(server, "/missing"));
} finally {
    server.stop();
}
```

`port()` returns the port the OS actually assigned, and the request goes to `localhost`. No fixed port, no daemons, no mocking — the loop is closed: the same code a real caller would hit, exercised in-process, on every `gradle test`.

## Java-specific notes

- `HttpServer` gives each request its own thread; on JDK 21 with virtual threads that concurrency is cheap.
- Every rule lives in `RouterTest`; the integration test proves the plumbing, not the logic — fast, stable, portable across machines.
- A "real project" is mostly a stack of thin seams like this. Leaning on a pure testable core (`Router`) is what keeps code testable without Docker, mock HTTP layers, or a framework.

## Run it

```bash
gradle test --tests "webserver.*"
```

**Key takeaway:** the JDK already has the web primitives — `HttpServer` to serve, `HttpClient` to call. Build the decision logic as plain testable code, then wrap it in the thinnest possible I/O layer.

Next: [18 — assertj](../assertj/README.md) — assertions that read like sentences.