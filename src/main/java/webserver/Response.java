package webserver;

public record Response(int status, String body) {

    public static Response ok(String body) {
        return new Response(200, body);
    }

    public static Response missing(String path) {
        return new Response(404, path + " not found");
    }
}