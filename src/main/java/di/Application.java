package di;

public final class Application {

    private Application() {
    }

    public static void main(String[] args) {
        Greeter greeter = new Greeter(System.out::println);
        greeter.greet("Gabriel");
    }
}