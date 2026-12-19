package example.swing;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicLong;
import javax.swing.SwingUtilities;

/**
 * Measures how responsive the EDT is: every few ms it posts an empty task and times how long it
 * waits. When a task waits longer than {@code stallMs}, it records the EDT's stack at that
 * moment, which shows the code that blocked it.
 *
 * <pre>{@code
 * try (EdtWatchdog w = EdtWatchdog.start(250)) {
 *     OnEdt.run(() -> window.open(fileOnSlowDrive));
 *     OnEdt.waitFor(() -> window.isLoaded(), Duration.ofSeconds(30), "the file");
 *     assertTrue(w.worstMillis() < 250, "the window froze for " + w.worstMillis() + " ms:" + w.stalls());
 * }
 * }</pre>
 */
public final class EdtWatchdog implements AutoCloseable {
    private final long stallMs;
    private final String packagePrefix;
    private final AtomicLong worst = new AtomicLong();
    private final List<String> stalls = new CopyOnWriteArrayList<>();
    private final Thread thread;
    private volatile boolean running = true;

    private EdtWatchdog(long stallMs, String packagePrefix) {
        this.stallMs = stallMs;
        this.packagePrefix = packagePrefix;
        this.thread = new Thread(this::watch, "edt-watchdog");
        this.thread.setDaemon(true);
    }

    /** Starts watching. Stacks show every frame. */
    public static EdtWatchdog start(long stallMs) {
        return start(stallMs, "");
    }

    /** Starts watching; recorded stacks keep only frames whose class starts with {@code packagePrefix}. */
    public static EdtWatchdog start(long stallMs, String packagePrefix) {
        EdtWatchdog w = new EdtWatchdog(stallMs, packagePrefix);
        w.thread.start();
        return w;
    }

    private void watch() {
        while (running) {
            CountDownLatch ran = new CountDownLatch(1);
            long t0 = System.nanoTime();
            SwingUtilities.invokeLater(ran::countDown);
            try {
                if (!ran.await(stallMs, TimeUnit.MILLISECONDS)) {
                    stalls.add(edtStack());
                    ran.await();
                }
                worst.accumulateAndGet((System.nanoTime() - t0) / 1_000_000, Math::max);
                Thread.sleep(20);
            } catch (InterruptedException e) {
                return;
            }
        }
    }

    private String edtStack() {
        StringBuilder sb = new StringBuilder();
        for (var e : Thread.getAllStackTraces().entrySet()) {
            if (e.getKey().getName().startsWith("AWT-EventQueue")) {
                for (StackTraceElement el : e.getValue()) {
                    if (el.getClassName().startsWith(packagePrefix)) {
                        sb.append("\n    at ").append(el);
                    }
                }
            }
        }
        return sb.toString();
    }

    /** The longest time a posted task waited, in ms. */
    public long worstMillis() {
        return worst.get();
    }

    /** The EDT's stack each time it was stuck longer than the limit. */
    public List<String> stalls() {
        return List.copyOf(stalls);
    }

    @Override
    public void close() {
        running = false;
        thread.interrupt();
    }
}
