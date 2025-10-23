package familytree.factory;

import java.util.concurrent.atomic.AtomicInteger;

/**
 * Simple deterministic id generator.
 */
public final class IdGenerator {
    private static final AtomicInteger COUNTER = new AtomicInteger(1);

    private IdGenerator() {}

    public static synchronized String nextId() {
        int n = COUNTER.getAndIncrement();
        return String.format("P%03d", n);
    }
}
