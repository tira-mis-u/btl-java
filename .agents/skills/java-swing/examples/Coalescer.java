package example.swing;

import java.util.concurrent.atomic.AtomicBoolean;
import javax.swing.SwingUtilities;

/**
 * Turns a flood of "something changed" calls from any thread into at most one pending run of
 * {@code update} on the EDT. The update reads the latest state itself, so nothing is lost when
 * calls are merged.
 *
 * <pre>{@code
 * Coalescer refresh = new Coalescer(() -> label.setText(count.get() + " lines"));
 * // on a worker, per line:
 * count.incrementAndGet();
 * refresh.request();
 * }</pre>
 */
public final class Coalescer {
    private final Runnable update;
    private final AtomicBoolean pending = new AtomicBoolean();

    public Coalescer(Runnable update) {
        this.update = update;
    }

    /** Safe from any thread. Cheap when an update is already waiting. */
    public void request() {
        if (pending.compareAndSet(false, true)) {
            SwingUtilities.invokeLater(() -> {
                // cleared before running: a change made during the update asks again
                pending.set(false);
                update.run();
            });
        }
    }
}
