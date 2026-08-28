package webserver;

public final class Router {

    private Router() {
    }

    public static Response route(String path) {
        return switch (path) {
            case "/" -> Response.ok("hello, tests");
            case "/notes" -> Response.ok("buy oat milk, learn Java");
            default -> Response.missing(path);
        };
    }
}