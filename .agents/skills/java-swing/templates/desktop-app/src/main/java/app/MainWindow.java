package app;

import java.awt.Dimension;
import java.awt.GraphicsEnvironment;
import java.awt.Rectangle;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import javax.swing.AbstractAction;
import javax.swing.Action;
import javax.swing.JCheckBoxMenuItem;
import javax.swing.JFrame;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.JOptionPane;
import javax.swing.KeyStroke;
import javax.swing.WindowConstants;

/** The window: menus, size and position remembered, and the {@link Shell} as its content. */
public final class MainWindow extends JFrame {
    private final Shell shell;
    private final JCheckBoxMenuItem darkItem = new JCheckBoxMenuItem();

    public MainWindow(TaskStore store) {
        super("Tasks");
        shell = new Shell(store, this::showSettings);
        setContentPane(shell);
        setJMenuBar(menus());
        setMinimumSize(new Dimension(760, 480));
        restoreBounds();
        setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosed(WindowEvent e) {
                saveBounds();
                System.exit(0);
            }
        });
    }

    private static Action action(String name, KeyStroke key, Runnable r) {
        Action a = new AbstractAction(name) {
            @Override
            public void actionPerformed(ActionEvent e) {
                r.run();
            }
        };
        a.putValue(Action.ACCELERATOR_KEY, key);
        return a;
    }

    private JMenuBar menus() {
        JMenuBar bar = new JMenuBar();

        JMenu file = new JMenu("File");
        file.add(new JMenuItem(action("New task", Keys.menu(KeyEvent.VK_N), shell::focusNewTask)));
        file.add(new JMenuItem(action("Find", Keys.menu(KeyEvent.VK_F), shell::focusSearch)));
        file.addSeparator();
        file.add(new JMenuItem(action("Close window", Keys.menu(KeyEvent.VK_W), this::dispose)));
        if (!Keys.MAC) {
            // macOS has Settings and Quit in the app menu
            file.add(new JMenuItem(action("Settings…", Keys.menu(KeyEvent.VK_COMMA), this::showSettings)));
            file.add(new JMenuItem(action("Exit", null, this::dispose)));
        }
        bar.add(file);

        JMenu view = new JMenu("View");
        int i = 1;
        for (TaskStore.View v : TaskStore.View.values()) {
            view.add(new JMenuItem(action(v.title, Keys.menu(KeyEvent.VK_0 + i++), () -> shell.show(v))));
        }
        view.addSeparator();
        darkItem.setAction(action("Dark mode", Keys.menuShift(KeyEvent.VK_D), () -> setDark(!Theme.isDark())));
        darkItem.setSelected(Theme.isDark());
        view.add(darkItem);
        bar.add(view);

        JMenu help = new JMenu("Help");
        if (!Keys.MAC) {
            help.add(new JMenuItem(action("About Tasks", null, this::showAbout)));
        }
        bar.add(help);
        return bar;
    }

    void setDark(boolean dark) {
        Theme.setDark(dark);
        darkItem.setSelected(dark);
        App.prefs().putBoolean("dark", dark);
    }

    void showSettings() {
        new SettingsDialog(this, this::setDark).setVisible(true);
    }

    void showAbout() {
        JOptionPane.showMessageDialog(this, "Tasks 0.1\nA starter for Swing apps.", "About Tasks",
                JOptionPane.PLAIN_MESSAGE);
    }

    /** First run: three quarters of the screen, centered. Later: where the user left it. */
    private void restoreBounds() {
        Rectangle screen = GraphicsEnvironment.getLocalGraphicsEnvironment().getMaximumWindowBounds();
        int w = App.prefs().getInt("w", -1);
        int h = App.prefs().getInt("h", -1);
        int x = App.prefs().getInt("x", Integer.MIN_VALUE);
        int y = App.prefs().getInt("y", Integer.MIN_VALUE);
        Rectangle saved = new Rectangle(x, y, w, h);
        if (w > 0 && h > 0 && onSomeScreen(saved)) {
            setBounds(saved);
        } else {
            setSize(Math.min(1280, screen.width * 3 / 4), Math.min(820, screen.height * 3 / 4));
            setLocationRelativeTo(null);
        }
    }

    private static boolean onSomeScreen(Rectangle r) {
        for (var d : GraphicsEnvironment.getLocalGraphicsEnvironment().getScreenDevices()) {
            Rectangle b = d.getDefaultConfiguration().getBounds();
            Rectangle visible = b.intersection(r);
            if (visible.width > 200 && visible.height > 100) {
                return true;
            }
        }
        return false;
    }

    private void saveBounds() {
        Rectangle b = getBounds();
        App.prefs().putInt("x", b.x);
        App.prefs().putInt("y", b.y);
        App.prefs().putInt("w", b.width);
        App.prefs().putInt("h", b.height);
    }
}
