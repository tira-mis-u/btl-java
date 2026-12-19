package app;

import java.awt.Desktop;
import java.time.LocalDate;
import java.util.prefs.Preferences;
import javax.swing.SwingUtilities;

/** Starts the app: platform properties first, then everything Swing on the EDT. */
public final class App {
    private App() {
    }

    /** Settings, kept apart for development and tests with -Dapp.prefs=/some/node. */
    public static Preferences prefs() {
        return Preferences.userRoot().node(System.getProperty("app.prefs", "/tasks-app"));
    }

    public static void main(String[] args) {
        // read by AWT once, before any window exists
        if (Keys.MAC) {
            System.setProperty("apple.laf.useScreenMenuBar", "true");
            System.setProperty("apple.awt.application.name", "Tasks");
            System.setProperty("apple.awt.application.appearance", "system");
        }
        SwingUtilities.invokeLater(() -> {
            Theme.setup(prefs().getBoolean("dark", false));
            TaskStore store = TaskStore.sample(LocalDate.now());
            MainWindow w = new MainWindow(store);
            installDesktopHandlers(w);
            w.setVisible(true);
        });
    }

    /** macOS: About and Settings in the app menu. */
    private static void installDesktopHandlers(MainWindow w) {
        if (!Desktop.isDesktopSupported()) {
            return;
        }
        Desktop d = Desktop.getDesktop();
        if (d.isSupported(Desktop.Action.APP_ABOUT)) {
            d.setAboutHandler(e -> SwingUtilities.invokeLater(w::showAbout));
        }
        if (d.isSupported(Desktop.Action.APP_PREFERENCES)) {
            d.setPreferencesHandler(e -> SwingUtilities.invokeLater(w::showSettings));
        }
    }
}
