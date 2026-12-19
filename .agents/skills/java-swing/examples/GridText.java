package example.swing;

import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.Toolkit;
import java.awt.font.FontRenderContext;
import java.awt.font.GlyphVector;
import java.awt.image.BufferedImage;
import java.util.Map;

/**
 * Monospaced text that stays on its character grid at any display scale.
 *
 * <p>The problem: a view measures characters with {@code FontMetrics} (8 px for "m") and places
 * highlights, the selection and the caret at {@code column * 8}. At 125% Windows scaling,
 * {@code drawString} lays the text out again at the device scale and rounds each glyph, so 8 px
 * may come out as 7.2 px. After 100 characters the text is 80 px away from its highlights.
 *
 * <p>The fix: measure once at 1x with fixed (non-fractional) metrics, and draw a
 * {@link GlyphVector} made with that same render context. Its advances are kept at every scale.
 *
 * <pre>{@code
 * GridText text = new GridText(new Font(Font.MONOSPACED, Font.PLAIN, 13));
 * int x = gutter + column * text.charWidth();     // highlights use the same grid
 * text.draw(g2, line, gutter, y + text.ascent());
 * }</pre>
 */
public final class GridText {
    private final Font font;
    private final FontMetrics metrics;

    public GridText(Font font) {
        this.font = font;
        this.metrics = measure(font);
    }

    private static FontMetrics measure(Font font) {
        Graphics2D g = new BufferedImage(1, 1, BufferedImage.TYPE_INT_ARGB).createGraphics();
        try {
            // the desktop's own text hints (subpixel on Windows), so the result looks native
            Object hints = Toolkit.getDefaultToolkit().getDesktopProperty("awt.font.desktophints");
            if (hints instanceof Map<?, ?> m) {
                g.addRenderingHints(m);
            } else {
                g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            }
            g.setRenderingHint(RenderingHints.KEY_FRACTIONALMETRICS, RenderingHints.VALUE_FRACTIONALMETRICS_OFF);
            return g.getFontMetrics(font);
        } finally {
            g.dispose();
        }
    }

    public Font font() {
        return font;
    }

    public FontMetrics metrics() {
        return metrics;
    }

    /** Width of one character cell in user-space pixels. */
    public int charWidth() {
        return Math.max(1, metrics.charWidth('m'));
    }

    public int ascent() {
        return metrics.getAscent();
    }

    public int lineHeight() {
        return metrics.getHeight();
    }

    /** Draws {@code s} with its baseline at {@code y}, each character {@link #charWidth()} wide. */
    public void draw(Graphics2D g, String s, float x, float y) {
        if (s.isEmpty()) {
            return;
        }
        char[] c = s.toCharArray();
        FontRenderContext frc = metrics.getFontRenderContext();
        GlyphVector gv = Font.textRequiresLayout(c, 0, c.length)
                ? font.layoutGlyphVector(frc, c, 0, c.length, Font.LAYOUT_LEFT_TO_RIGHT)
                : font.createGlyphVector(frc, c);
        g.drawGlyphVector(gv, x, y);
    }
}
