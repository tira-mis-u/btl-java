package app;

import java.awt.Toolkit;
import java.awt.event.InputEvent;
import java.awt.event.KeyEvent;
import javax.swing.KeyStroke;

/** Shortcuts with the platform's modifier: Cmd on macOS, Ctrl elsewhere. */
public final class Keys {
    private Keys() {
    }

    public static final boolean MAC = System.getProperty("os.name", "").toLowerCase(java.util.Locale.ROOT).contains("mac");

    private static int menuMask() {
        try {
            return Toolkit.getDefaultToolkit().getMenuShortcutKeyMaskEx();
        } catch (java.awt.HeadlessException e) {
            return MAC ? InputEvent.META_DOWN_MASK : InputEvent.CTRL_DOWN_MASK;
        }
    }

    public static KeyStroke menu(int key) {
        return KeyStroke.getKeyStroke(key, menuMask());
    }

    public static KeyStroke menuShift(int key) {
        return KeyStroke.getKeyStroke(key, menuMask() | InputEvent.SHIFT_DOWN_MASK);
    }

    /** How the shortcut is written in tooltips: "⌘N" on macOS, "Ctrl+N" elsewhere. */
    public static String label(int key) {
        String k = key == KeyEvent.VK_COMMA ? "," : KeyEvent.getKeyText(key);
        return MAC ? "⌘" + k : "Ctrl+" + k;
    }

    /** The same with Shift: "⇧⌘D" on macOS, "Ctrl+Shift+D" elsewhere. */
    public static String labelShift(int key) {
        String k = KeyEvent.getKeyText(key);
        return MAC ? "⇧⌘" + k : "Ctrl+Shift+" + k;
    }
}
