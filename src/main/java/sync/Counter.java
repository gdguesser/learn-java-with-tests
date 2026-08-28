package sync;

public final class Counter {

    private long count;

    public synchronized void increment() {
        count++;
    }

    public synchronized long count() {
        return count;
    }
}