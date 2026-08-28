package di;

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