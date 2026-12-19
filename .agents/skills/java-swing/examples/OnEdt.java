package example.swing;

import java.time.Duration;
import java.util.concurrent.Callable;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.BooleanSupplier;
import javax.swing.SwingUtilities;

/**
 * Test helpers for Swing: run code on the EDT and get its result, wait for a condition with a
 * clear failure message, and let pending UI updates run.
 *
 * <pre>{@code
 * MainWindow w = OnEdt.call(() -> { var f = new MainWindow(); f.setVisible(true); return f; });
 * OnEdt.run(() -> w.open(file));
 * OnEdt.waitFor(() -> w.tabCount() == 1, Duration.ofSeconds(10), "the file's tab");
 * assertEquals("app.log", OnEdt.call(() -> w.currentTab().title()));
 * }</pre>
 */
public final class OnEdt {
    private OnEdt() {
    }

    /** Runs {@code c} on the EDT and returns its result. Its exception is thrown here. */
    public static <T> T call(Callable<T> c) throws Exception {
        if (SwingUtilities.isEventDispatchThread()) {
            return c.call(); // invokeAndWait would throw an Error on the EDT
        }
        AtomicReference<T> result = new AtomicReference<>();
        AtomicReference<Exception> error = new AtomicReference<>();
        SwingUtilities.invokeAndWait(() -> {
            try {
                result.set(c.call());
            } catch (Exception e) {
                error.set(e);
            }
        });
        if (error.get() != null) {
            throw error.get();
        }
        return result.get();
    }

    /** Interface for {@link #run}: like Runnable, but may throw. */
    @FunctionalInterface
    public interface Action {
        void run() throws Exception;
    }

    /** Runs {@code a} on the EDT and waits for it. */
    public static void run(Action a) throws Exception {
        call(() -> {
            a.run();
            return null;
        });
    }

    /**
     * Waits until {@code condition} (checked on the EDT) is true. Fails with {@code what}, so a
     * timeout says what never appeared instead of only "false".
     */
    public static void waitFor(BooleanSupplier condition, Duration timeout, String what) throws Exception {
        long end = System.nanoTime() + timeout.toNanos();
        while (true) {
            if (call(condition::getAsBoolean)) {
                return;
            }
            if (System.nanoTime() > end) {
                throw new AssertionError("timed out after " + timeout.toMillis() + " ms waiting for " + what);
            }
            Thread.sleep(20);
        }
    }

    /**
     * Lets queued EDT work, and the work it queues in turn, run. Use before screenshots or
     * assertions about what is painted; use {@link #waitFor} for anything a background thread does.
     */
    public static void settle() throws Exception {
        for (int i = 0; i < 3; i++) {
            run(() -> { });
            Thread.sleep(50);
        }
    }
}
