package concurrency;

@FunctionalInterface
public interface Checker {

    boolean check(String url);
}