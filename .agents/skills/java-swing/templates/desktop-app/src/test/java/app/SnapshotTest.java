package app;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.awt.image.BufferedImage;
import java.nio.file.Path;
import java.time.LocalDate;
import javax.swing.JComponent;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import javax.swing.border.EmptyBorder;
import org.junit.jupiter.api.Test;

/**
 * Renders the UI to build/snapshots (light and dark, 1x and 2x, and the empty states), and
 * checks a few things a screenshot shows. Open the PNGs after changing the UI.
 */
class SnapshotTest {
    private static final Path DIR = Path.of(System.getProperty("snapshots", "build/snapshots"));
    private static final LocalDate TODAY = LocalDate.of(2026, 11, 14);

    private static void onEdt(ThrowingRunnable r) throws Exception {
        Exception[] error = new Exception[1];
        SwingUtilities.invokeAndWait(() -> {
            try {
                r.run();
            } catch (Exception e) {
                error[0] = e;
            }
        });
        if (error[0] != null) {
            throw error[0];
        }
    }

    interface ThrowingRunnable {
        void run() throws Exception;
    }

    private static double luminance(BufferedImage img) {
        long sum = 0;
        int n = 0;
        for (int y = 0; y < img.getHeight(); y += 4) {
            for (int x = 0; x < img.getWidth(); x += 4) {
                int p = img.getRGB(x, y);
                sum += ((p >> 16) & 255) + ((p >> 8) & 255) + (p & 255);
                n++;
            }
        }
        return sum / (3.0 * n);
    }

    @Test
    void mainWindowInBothThemes() throws Exception {
        double[] lum = new double[2];
        onEdt(() -> {
            for (int i = 0; i < 2; i++) {
                boolean dark = i == 1;
                Theme.setup(dark);
                String name = dark ? "dark" : "light";
                Shell shell = new Shell(TaskStore.sample(TODAY), () -> { });
                Snapshot.save(shell, 1200, 760, 1, DIR.resolve("main-" + name + ".png"));
                Snapshot.save(shell, 1200, 760, 2, DIR.resolve("main-" + name + "@2x.png"));
                lum[i] = luminance(Snapshot.render(shell, 1200, 760, 1));

                shell.show(TaskStore.View.TODAY);
                Snapshot.save(shell, 1200, 760, 1, DIR.resolve("today-" + name + ".png"));
            }
            Theme.setup(false);
        });
        assertTrue(lum[1] < lum[0] - 80, "dark is dark: light " + lum[0] + ", dark " + lum[1]);
    }

    @Test
    void emptyStatesSayWhatToDo() throws Exception {
        onEdt(() -> {
            Theme.setup(false);
            Shell empty = new Shell(new TaskStore(TODAY), () -> { });
            assertTrue(empty.showsEmptyStateForTest(), "an empty list shows its empty state");
            Snapshot.save(empty, 1200, 760, 1, DIR.resolve("empty-inbox.png"));

            Shell searching = new Shell(TaskStore.sample(TODAY), () -> { });
            searching.setQueryForTest("dentist");
            assertTrue(searching.showsEmptyStateForTest(), "no match shows the empty state");
            Snapshot.save(searching, 1200, 760, 1, DIR.resolve("search-no-match.png"));
        });
    }

    @Test
    void narrowWindowStillFits() throws Exception {
        onEdt(() -> {
            Theme.setup(false);
            Shell shell = new Shell(TaskStore.sample(TODAY), () -> { });
            Snapshot.save(shell, 760, 520, 1, DIR.resolve("narrow.png"));
        });
    }

    @Test
    void settings() throws Exception {
        onEdt(() -> {
            for (boolean dark : new boolean[] {false, true}) {
                Theme.setup(dark);
                JComponent c = SettingsDialog.content(d -> { });
                JPanel framed = new JPanel(new java.awt.BorderLayout());
                framed.setBorder(new EmptyBorder(Theme.XL, Theme.XL, Theme.XL, Theme.XL));
                framed.add(c);
                java.awt.Dimension size = framed.getPreferredSize();
                Snapshot.save(framed, Math.max(360, size.width), size.height, 2,
                        DIR.resolve("settings-" + (dark ? "dark" : "light") + "@2x.png"));
            }
            Theme.setup(false);
        });
    }
}
