package example.swing;

import java.awt.Color;
import java.awt.Component;
import java.awt.Container;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.Window;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import javax.imageio.ImageIO;
import javax.swing.JComponent;
import javax.swing.RootPaneContainer;
import javax.swing.SwingUtilities;

/**
 * Renders a component or window to a PNG, so you (or an agent) can look at the UI that the code
 * builds. Works without a display for any component that isn't a window: build the window's
 * content as a panel and render that panel.
 *
 * <pre>{@code
 * // in a test or a small main, on the EDT:
 * for (boolean dark : new boolean[] {false, true}) {
 *     Theme.setDark(dark);                                   // switch the look and feel
 *     JComponent content = new MainContent(sampleData());    // the window's content pane
 *     Snapshot.save(content, 1280, 800, 1, Path.of("build/snapshots/main-" + (dark ? "dark" : "light") + ".png"));
 *     Snapshot.save(content, 1280, 800, 2, Path.of("build/snapshots/main-" + (dark ? "dark" : "light") + "@2x.png"));
 * }
 * }</pre>
 *
 * <p>Uses {@code printAll}, so it needs no screen-capture permission and captures only the app.
 * It doesn't show popups, tooltips or native title bars.
 */
public final class Snapshot {
    private Snapshot() {
    }

    /** Lays out {@code c} at {@code width x height} (logical pixels) and paints it at {@code scale}. */
    public static BufferedImage render(JComponent c, int width, int height, double scale) {
        if (!SwingUtilities.isEventDispatchThread()) {
            throw new IllegalStateException("render on the EDT");
        }
        boolean added = false;
        if (c.getParent() == null) {
            c.setSize(width, height);
            if (!c.isDisplayable()) {
                // Containers only lay out (validate) once displayable. Without this, list and
                // table cells whose renderer is a panel paint empty: their layout never runs.
                c.addNotify();
                added = true;
            }
        }
        try {
            c.invalidate();
            c.validate();
            layout(c);
            return paint(c, scale);
        } finally {
            if (added) {
                c.removeNotify();
            }
        }
    }

    /** Paints a window that is showing (its content, not the native title bar). */
    public static BufferedImage render(Window w, double scale) {
        if (!SwingUtilities.isEventDispatchThread()) {
            throw new IllegalStateException("render on the EDT");
        }
        JComponent root = ((RootPaneContainer) w).getRootPane();
        return paint(root, scale);
    }

    /** {@link #render(JComponent, int, int, double)} and writes it to {@code file} (folders are created). */
    public static Path save(JComponent c, int width, int height, double scale, Path file) throws IOException {
        return write(render(c, width, height, scale), file);
    }

    /** {@link #render(Window, double)} and writes it to {@code file}. */
    public static Path save(Window w, double scale, Path file) throws IOException {
        return write(render(w, scale), file);
    }

    private static Path write(BufferedImage img, Path file) throws IOException {
        Path parent = file.toAbsolutePath().getParent();
        if (parent != null) {
            Files.createDirectories(parent);
        }
        ImageIO.write(img, "png", file.toFile());
        return file;
    }

    private static BufferedImage paint(JComponent c, double scale) {
        int w = Math.max(1, (int) Math.ceil(c.getWidth() * scale));
        int h = Math.max(1, (int) Math.ceil(c.getHeight() * scale));
        BufferedImage img = new BufferedImage(w, h, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = img.createGraphics();
        try {
            Color bg = c.getBackground();
            g.setColor(bg != null ? bg : Color.WHITE);
            g.fillRect(0, 0, w, h);
            g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            g.scale(scale, scale);
            c.printAll(g);
        } finally {
            g.dispose();
        }
        return img;
    }

    /** Lays out a component tree that isn't in a showing window. */
    private static void layout(Component c) {
        c.doLayout();
        if (c instanceof Container k) {
            for (Component child : k.getComponents()) {
                layout(child);
            }
        }
    }
}
