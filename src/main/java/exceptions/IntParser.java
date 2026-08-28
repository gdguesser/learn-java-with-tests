package exceptions;

public final class IntParser {

    private IntParser() {
    }

    public static int parse(String value) {
        return Integer.parseInt(value);
    }
}