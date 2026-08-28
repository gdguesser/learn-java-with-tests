package optionals;

public final class NoSuchEntryException extends RuntimeException {

    public NoSuchEntryException(String name) {
        super("no entry for '" + name + "'");
    }
}