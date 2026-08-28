package webserver;

import org.junit.jupiter.api.Test;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

import static org.junit.jupiter.api.Assertions.assertEquals;

class NotesServerIntegrationTest {

    private final HttpClient client = HttpClient.newHttpClient();

    @Test
    void answersOverRealHttp() throws Exception {
        NotesServer server = new NotesServer(0);
        server.start();
        try {
            assertEquals("hello, tests", get(server, "/"));
            assertEquals("buy oat milk, learn Java", get(server, "/notes"));
            assertEquals(404, status(server, "/missing"));
        } finally {
            server.stop();
        }
    }

    private String get(NotesServer server, String path) throws Exception {
        return send(server, path).body();
    }

    private int status(NotesServer server, String path) throws Exception {
        return send(server, path).statusCode();
    }

    private HttpResponse<String> send(NotesServer server, String path) throws Exception {
        HttpRequest request = HttpRequest.newBuilder(
                        URI.create("http://localhost:" + server.port() + path))
                .GET()
                .build();
        return client.send(request, HttpResponse.BodyHandlers.ofString());
    }
}