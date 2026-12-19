# Look and feel, dark mode and fonts

## Choosing a look and feel

- **FlatLaf** (`com.formdev:flatlaf`, Apache 2.0) is the usual choice for a modern app:
  light and dark themes, HiDPI-clean painting, many style options, active maintenance.
  `flatlaf-extras` adds SVG icons and an animated theme switch.
- **System look and feel** (`UIManager.getSystemLookAndFeelClassName()`) looks native on
  macOS and Windows, but has no dark mode on Windows and varies a lot on Linux.
- **Metal/Nimbus**: dated. Fine for internal tools.

Set it once, on the EDT, before creating components:

```java
SwingUtilities.invokeLater(() -> {
    FlatLightLaf.setup();          // FlatDarkLaf, FlatMacLightLaf, FlatMacDarkLaf, FlatIntelliJLaf…
    new MainWindow().setVisible(true);
});
```

## How Swing decides a component's colors

- Each component's UI delegate fills in properties (background, foreground, font,
  border) from `UIManager` defaults **when the UI is installed or updated**.
- It only replaces values that are `null` or implement `UIResource` (`ColorUIResource`,
  `FontUIResource`, `BorderUIResource`…). A value your code set with a plain `Color` or
  `Font` is treated as yours and kept across theme switches.

That rule is the source of most dark-mode bugs: `label.setForeground(new Color(0x666666))`
looks right in light mode and stays dark grey on a dark background after switching.

## Dark mode that survives a switch at runtime

Pick one of these for every custom color:

1. **Don't set colors.** Let the look and feel supply them. Best for standard components.
2. **Read from `UIManager` at paint time** in custom painting:
   `g.setColor(UIManager.getColor("Label.disabledForeground"))`.
3. **Use a color that resolves when it is read**: `examples/LiveColor.java`. Set it once
   with `setForeground`; Java2D reads it through `getRGB()`, which returns the light or
   dark value for the current theme. No listeners, no re-setting.
4. **Use `UIResource` colors** (`new ColorUIResource(...)`) if you want the look and feel to
   *replace* yours on a switch: only useful when the UI has a default for that property.
5. **Re-apply on switch**: listen for `UIManager` `"lookAndFeel"` property changes and set
   colors again. Works, but every component must remember to do it.

Switching themes:

```java
void setDark(boolean dark) {
    if (dark) FlatDarkLaf.setup(); else FlatLightLaf.setup();
    Theme.dark = dark;
    LiveColor.themeChanged();
    FlatLaf.updateUI();            // updateComponentTreeUI on every window
    // components not in a window's tree right now need updateUI() themselves:
    // popup menus kept in fields, panels removed from a CardLayout, cached renderers
}
```

With FlatLaf, `FlatAnimatedLafChange.showSnapshot()` before and
`FlatAnimatedLafChange.hideSnapshotWithAnimation()` after fades between themes.

Things that keep the old theme after a switch:
- `JPopupMenu`s, dialogs and panels that exist but aren't in a visible window's tree.
- Table/tree/list **renderers** created once: they are components too. Call
  `SwingUtilities.updateComponentTreeUI(renderer)` or create them from defaults each time.
- Colors and fonts cached in fields, `static final` constants, `HTML` in labels with
  inline `color` styles, images with baked-in colors.
- Borders created with fixed colors (`BorderFactory.createLineBorder(Color.GRAY)`).

Follow the OS setting: on macOS, `System.setProperty("apple.awt.application.appearance",
"system")` before AWT starts makes the title bar follow the system theme. FlatLaf
offers native window decorations and title bar colors on Windows.

## Choosing colors

- Define a small palette in one class (background, foreground, muted, accent, error,
  warning, selection, selection-inactive) with a light and a dark value each.
- Check contrast in both themes: text at least 4.5:1 against its background.
- Don't rely on color alone for meaning (error vs. warning): add an icon, a word or a shape.
- Dark themes are not inverted light themes: use dark grey (`#1E1F22`-ish), not black, and
  soften saturated colors.
- Selection needs two colors: focused and unfocused (inactive) windows/components.

## Fonts

- Use the look and feel's font (`UIManager.getFont("defaultFont")` in FlatLaf,
  `"Label.font"` generally) and derive sizes: `font.deriveFont(font.getSize2D() * 0.9f)`.
  Hard-coded `new Font("Arial", PLAIN, 12)` ignores the user's scaling and may not exist.
- Monospaced text: try a list of good fonts, check `canDisplay` and availability via
  `GraphicsEnvironment.getAvailableFontFamilyNames()`, and fall back to
  `Font.MONOSPACED`. Bundling a font (`Font.createFont` + `registerFont`) gives the
  same look everywhere.
- Let users change the font size (Ctrl/Cmd + and −). FlatLaf supports a global scale
  (`flatlaf.uiScale`) and changing the default font.
- CJK and emoji: Linux CI and minimal images may lack fonts (`fonts-noto-cjk`,
  `fonts-dejavu`): text renders as boxes. Install them where tests run.

## FlatLaf specifics worth knowing

- Client properties change single components: `putClientProperty(FlatClientProperties.STYLE,
  "arc: 8; borderWidth: 0")`, `JTextField.placeholderText`, `JButton.buttonType = "toolBarButton"`,
  `JComponent.outline = "error"` to mark an invalid field.
- Global tweaks via `UIManager.put("Component.arc", 8)` *before* `setup()`, or a
  `.properties` file next to your look and feel class.
- `FlatSVGIcon` can recolor icons for dark mode with a color filter.
