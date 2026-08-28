package webserver;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class RouterTest {

    @Test
    void servesTheRootGreeting() {
        Response response = Router.route("/");

        assertEquals(200, response.status());
        assertEquals("hello, tests", response.body());
    }

    @Test
    void listsNotes() {
        Response response = Router.route("/notes");

        assertEquals(200, response.status());
    }

    @Test
    void answersUnknownPathsWith404() {
        Response response = Router.route("/nope");

        assertEquals(404, response.status());
        assertEquals("/nope not found", response.body());
    }
}