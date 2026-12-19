# Painting and HiDPI

## Custom painting, the right way

```java
final class Gauge extends JComponent {
    @Override
    protected void paintComponent(Graphics g0) {
        super.paintComponent(g0);                         // background if opaque, UI delegate
        Graphics2D g = (Graphics2D) g0.create();          // a copy: changes don't leak
        try {
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            Insets in = getInsets();                      // respect the border
            int w = getWidth() - in.left - in.right;
            int h = getHeight() - in.top - in.bottom;
            g.setColor(UIManager.getColor("Component.focusColor"));   // read now, not stored
            g.fill(new RoundRectangle2D.Float(in.left, in.top, w * value, h, h, h));
        } finally {
            g.dispose();
        }
    }
}
```

- Override `paintComponent`, not `paint`. `paint` also draws the border and children.
- Never change state, start loading, or call `setXxx` on components from paint. Paint
  can run at any time and many times.
- Paint only the clip (`g.getClipBounds()`) when the component is big.
- `setOpaque(true)` and fill the whole background when you own every pixel; it saves
  Swing from painting the parent first. If `isOpaque()` is true you *must* fill it, or
  old pixels show through.
- `repaint(x, y, w, h)` for small changes (a caret, a progress segment), `repaint()` for
  everything. Repaints are merged; calling it often is cheap.
- Don't call `paintImmediately` except while scrolling-type interactions that must show
  now; it bypasses merging.

## Rendering hints

- Text: use the desktop's own hints, so text matches native apps (subpixel/LCD on
  Windows, grayscale on macOS):

```java
Object hints = Toolkit.getDefaultToolkit().getDesktopProperty("awt.font.desktophints");
if (hints instanceof Map<?, ?> m) {
    g.addRenderingHints(m);
}
```

  Look-and-feels like FlatLaf already do this for their own components.
- Shapes: `KEY_ANTIALIASING = ON` for curves and diagonal lines. Leave it off for
  1-px grid lines and rectangles aligned to pixels, which go blurry with it.
- `KEY_STROKE_CONTROL = VALUE_STROKE_PURE` for precise thin lines in charts.

## How scaling works

Since Java 9, Swing is DPI-aware on Windows, macOS and Linux (JEP 263). Code works in
*user space* pixels; the `Graphics2D` arrives with a transform that maps them to device
pixels (1.25, 1.5, 2.0 …). Consequences:

- Sizes in code (`setPreferredSize(new Dimension(300, 200))`) are logical pixels. Good.
- **Fractional scales (125%, 150%, 175% on Windows; 150% on some Linux desktops)** are
  where bugs appear: a 1-px line at 1.25 covers 1.25 device pixels; positions round
  differently from widths; text measured at one scale is drawn at another.
- Different monitors may have different scales. A window dragged between them repaints
  at the new scale. Never cache "the" scale at startup.

To test: `-Dsun.java2d.uiScale=1.25` (and 1.5, 1.75, 2) forces a scale on any machine.
On Linux, `GDK_SCALE=2` also works. In unit tests, paint into a `BufferedImage` whose
`Graphics2D` you `scale(s, s)` (see `tests/SelfTest.java`, `gridText`).

## Text on a grid (editors, logs, terminals, tables of fixed-width text)

A view measures `charWidth` with `FontMetrics` and places highlights, the selection and
the caret at `column × charWidth`. At 125% Windows draws text with glyphs rounded to
device pixels, so an 8 px character can come out 7.2 px wide: after 100 characters the
text is far from its highlights, and clicks select the wrong characters.

Fix: measure once at 1x with fractional metrics off, and draw a `GlyphVector` made with
that same `FontRenderContext`. Its advances are kept at every scale.
`examples/GridText.java` does this; `tests/SelfTest.java` checks it at 1x–2x.

Also:
- Use the same `FontMetrics` for measuring and hit-testing. Metrics from
  `component.getFontMetrics(font)` and from `g.getFontMetrics()` can differ.
- `Font.textRequiresLayout` tells you when a string needs full layout (Arabic, Hebrew,
  Indic scripts, combining marks): use `layoutGlyphVector` then, and don't assume one
  char = one cell.
- Tabs: expand to spaces before measuring, with your tab width.
- Characters a monospaced font lacks fall back to another font with other widths
  (CJK, emoji). Decide whether such characters take 2 cells or break the grid.

## Lines and borders at fractional scales

- A 1-px line at 1.25 straddles device pixels and looks blurry or uneven. For crisp hairlines,
  draw in device space: read the scale from `g.getTransform()`, reset the transform to
  identity with `g.setTransform(new AffineTransform())`, and draw at rounded device
  coordinates.
- Rectangles that must touch (table cells, timeline buckets) should be computed from
  rounded *edges* (`x0 = round(i * w)`, `x1 = round((i + 1) * w)`), not from rounded
  widths, so there are no gaps or overlaps.

## Images and icons

- Prefer vector icons: SVG through FlatLaf's `FlatSVGIcon` (in `flatlaf-extras`), which
  draws sharply at any scale and can recolor for dark mode. Or draw icons in code with
  `Graphics2D`.
- For bitmaps, give several sizes as a `BaseMultiResolutionImage` (e.g. 16, 24, 32, 48 px
  for a 16-px icon). Swing picks the best one for the current scale.
- `Toolkit.getImage("icon@2x.png")` style naming is picked up on macOS only.
- **Caching your own painting in a `BufferedImage`:** create it at device size
  (`width × scaleX`), paint with `g.scale(scaleX, scaleY)`, and draw it back with the
  transform reset. A cache made at 1x looks blurry on every HiDPI screen. Recreate the
  cache when the scale changes (check in paint).
- Window and taskbar icons: `window.setIconImages(List.of(16, 20, 24, 32, 40, 48, 64, 128,
  256 px images))`. macOS's Dock icon comes from the app bundle, or
  `Taskbar.getTaskbar().setIconImage(...)` when running from a jar.

## Animation

- Use a `javax.swing.Timer` (EDT) at 60 Hz or less, and repaint only the animated area.
- Stop timers when the component isn't showing (`addHierarchyListener` → `isShowing()`),
  or they keep the CPU busy and the JVM alive.
- Respect "reduce motion" where you can (an app setting), and keep animations short.

## Charts

Custom charts are often simpler and faster than a library:

- Compute the data → pixel mapping once per paint (scale and offset), not per point.
- With more points than pixels, aggregate per pixel column (min/max/sum) before drawing.
  Drawing 10M line segments is slow and looks like a block anyway.
- Draw axes and labels with `GridText`-like care for alignment; draw the data with
  antialiasing on.
- Tooltips: `setToolTipText("")` once, then override `getToolTipText(MouseEvent)` to
  compute the text for the point under the mouse.
