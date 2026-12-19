package example.swing;

import java.util.function.Consumer;
import javax.swing.JComponent;
import javax.swing.RepaintManager;
import javax.swing.SwingUtilities;

/**
 * Reports components that are repainted or revalidated off the EDT, which almost always means
 * they were changed off the EDT. Install it in debug builds or tests, never in a release.
 *
 * <p>It catches the common case (a setter that repaints), not every violation: reading a
 * component off the EDT, or changing a model that repaints nothing, goes unnoticed.
 *
 * <pre>{@code
 * EdtViolationChecker.install(stack -> violations.add(stack));
 * }</pre>
 */
public final class EdtViolationChecker extends RepaintManager {
    private final Consumer<String> report;

    private EdtViolationChecker(Consumer<String> report) {
        this.report = report;
    }

    /** Replaces the current RepaintManager. {@code report} gets a stack trace per violation. */
    public static void install(Consumer<String> report) {
        RepaintManager.setCurrentManager(new EdtViolationChecker(report));
    }

    private void check(JComponent c) {
        if (!SwingUtilities.isEventDispatchThread() && c.isShowing()) {
            StringBuilder sb = new StringBuilder(c.getClass().getName()).append(" changed on ")
                    .append(Thread.currentThread().getName());
            for (StackTraceElement e : new Throwable().getStackTrace()) {
                sb.append("\n    at ").append(e);
            }
            report.accept(sb.toString());
        }
    }

    @Override
    public synchronized void addInvalidComponent(JComponent c) {
        check(c);
        super.addInvalidComponent(c);
    }

    @Override
    public void addDirtyRegion(JComponent c, int x, int y, int w, int h) {
        check(c);
        super.addDirtyRegion(c, x, y, w, h);
    }
}
