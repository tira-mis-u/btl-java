package app;

import com.formdev.flatlaf.FlatLaf;
import com.formdev.flatlaf.themes.FlatMacDarkLaf;
import com.formdev.flatlaf.themes.FlatMacLightLaf;
import java.util.Map;
import javax.swing.UIManager;

/**
 * The app's look: one accent color, one corner radius, the spacing scale, and light or dark.
 *
 * <p>Components don't store colors. They use FlatLaf styles with {@code $references}
 * ({@code "foreground: $Label.disabledForeground"}), which FlatLaf resolves again after every
 * theme switch, or {@link UIManager} colors read while painting.
 */
public final class Theme {
    private Theme() {
    }

    /** The spacing scale. Use only these. */
    public static final int XS = 4;
    public static final int S = 8;
    public static final int M = 12;
    public static final int L = 16;
    public static final int XL = 24;
    public static final int XXL = 32;

    /** One accent for the whole app: the default button, focus, selection, check boxes. */
    private static final String ACCENT = "#3B6FE0";

    /** The primary button of a view: filled with the accent, in both themes. */
    public static final String PRIMARY = "background: $App.accent; foreground: #fff; borderColor: $App.accent;"
            + "hoverBackground: $App.accent.hover; pressedBackground: $App.accent.hover;"
            + "focusedBackground: $App.accent; font: bold";

    /** Panels in the content area. */
    public static final String CONTENT = "background: $App.content.background";

    /** Muted text: hints, counts, dates. Follows the theme. */
    public static final String MUTED = "foreground: $Label.disabledForeground";

    private static boolean dark;

    /** Sets up the look and feel. Call on the EDT before creating components. */
    public static void setup(boolean darkMode) {
        dark = darkMode;
        FlatLaf.setGlobalExtraDefaults(Map.of(
                "@accentColor", ACCENT,
                // the accent as a key that styles can reference ($App.accent)
                "App.accent", "@accentColor",
                "App.accent.hover", "darken(@accentColor,6%)",
                // content is one calm surface; the sidebar sits a little apart from it
                "App.content.background", "$List.background",
                "App.sidebar.background", darkMode ? "darken($List.background,3%)" : "darken($List.background,4%)",
                "App.sidebar.selectionBackground", darkMode ? "lighten($List.background,7%)" : "darken($List.background,11%)",
                "App.chip.background", darkMode ? "lighten($List.background,8%)" : "darken($List.background,6%)",
                // red that reads well on both surfaces (overdue, errors)
                "App.danger", darkMode ? "#F07A73" : "#D1342B"));
        UIManager.put("Component.arc", 8);
        UIManager.put("Button.arc", 8);
        UIManager.put("TextComponent.arc", 8);
        UIManager.put("ScrollBar.width", 10);
        UIManager.put("ScrollBar.thumbArc", 999);
        UIManager.put("ScrollBar.thumbInsets", new java.awt.Insets(2, 2, 2, 2));
        UIManager.put("List.selectionArc", 8);
        if (darkMode) {
            FlatMacDarkLaf.setup();
        } else {
            FlatMacLightLaf.setup();
        }
    }

    /** Switches light/dark at runtime and updates every window. */
    public static void setDark(boolean darkMode) {
        if (darkMode == dark) {
            return;
        }
        setup(darkMode);
        FlatLaf.updateUI();
    }

    public static boolean isDark() {
        return dark;
    }
}
