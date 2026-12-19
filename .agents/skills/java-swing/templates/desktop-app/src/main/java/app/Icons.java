package app;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Component;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.Arc2D;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Line2D;
import java.awt.geom.Path2D;
import java.awt.geom.RoundRectangle2D;
import java.util.function.Consumer;
import javax.swing.Icon;
import javax.swing.UIManager;

/**
 * Line icons drawn in code: one style (1.5 px strokes, round ends), sharp at any scale, in the
 * theme's colors. A real app might use SVG icons instead (FlatLaf's FlatSVGIcon in
 * flatlaf-extras); keep to one set and one style either way.
 */
public final class Icons {
    private Icons() {
    }

    /** An icon drawn on a 16-unit grid and scaled to {@code size}. */
    private record Drawn(int size, String colorKey, Consumer<Graphics2D> draw) implements Icon {
        @Override
        public void paintIcon(Component c, Graphics g0, int x, int y) {
            Graphics2D g = (Graphics2D) g0.create();
            try {
                g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
                g.translate(x, y);
                g.scale(size / 16.0, size / 16.0);
                Color color = colorKey == null ? (c != null ? c.getForeground() : Color.GRAY)
                        : UIManager.getColor(colorKey);
                if (c != null && !c.isEnabled()) {
                    color = UIManager.getColor("Label.disabledForeground");
                }
                g.setColor(color);
                // 1.5 px lines at every icon size (the drawing is scaled from a 16-unit grid)
                g.setStroke(new BasicStroke((float) (1.5 * 16.0 / size), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                draw.accept(g);
            } finally {
                g.dispose();
            }
        }

        @Override
        public int getIconWidth() {
            return size;
        }

        @Override
        public int getIconHeight() {
            return size;
        }
    }

    /** Drawn in the component's own foreground (follows the theme and selection). */
    private static Icon icon(int size, Consumer<Graphics2D> draw) {
        return new Drawn(size, null, draw);
    }

    /** Drawn in a UIManager color, read when painted. */
    public static Icon tinted(Icon icon, String colorKey) {
        Drawn d = (Drawn) icon;
        return new Drawn(d.size(), colorKey, d.draw());
    }

    public static Icon inbox(int size) {
        return icon(size, g -> {
            Path2D p = new Path2D.Double();
            p.moveTo(2, 9);
            p.lineTo(5, 9);
            p.lineTo(6.5, 11);
            p.lineTo(9.5, 11);
            p.lineTo(11, 9);
            p.lineTo(14, 9);
            g.draw(p);
            Path2D box = new Path2D.Double();
            box.moveTo(4.5, 3);
            box.lineTo(11.5, 3);
            box.lineTo(14, 9);
            box.lineTo(14, 13);
            box.lineTo(2, 13);
            box.lineTo(2, 9);
            box.closePath();
            g.draw(box);
        });
    }

    public static Icon today(int size) {
        return icon(size, g -> {
            g.draw(new RoundRectangle2D.Double(2, 3, 12, 11, 3, 3));
            g.draw(new Line2D.Double(2, 6.5, 14, 6.5));
            g.draw(new Line2D.Double(5.5, 1.5, 5.5, 4));
            g.draw(new Line2D.Double(10.5, 1.5, 10.5, 4));
            g.fill(new Ellipse2D.Double(7, 9, 2.5, 2.5));
        });
    }

    public static Icon upcoming(int size) {
        return icon(size, g -> {
            g.draw(new Ellipse2D.Double(2, 2, 12, 12));
            Path2D p = new Path2D.Double();
            p.moveTo(8, 4.8);
            p.lineTo(8, 8);
            p.lineTo(10.5, 9.5);
            g.draw(p);
        });
    }

    public static Icon done(int size) {
        return icon(size, g -> {
            g.draw(new Ellipse2D.Double(2, 2, 12, 12));
            Path2D p = new Path2D.Double();
            p.moveTo(5.3, 8.2);
            p.lineTo(7.2, 10);
            p.lineTo(10.8, 6.2);
            g.draw(p);
        });
    }

    public static Icon plus(int size) {
        return icon(size, g -> {
            g.draw(new Line2D.Double(8, 3, 8, 13));
            g.draw(new Line2D.Double(3, 8, 13, 8));
        });
    }

    public static Icon search(int size) {
        return icon(size, g -> {
            g.draw(new Ellipse2D.Double(2.5, 2.5, 8.5, 8.5));
            g.draw(new Line2D.Double(10, 10, 13.5, 13.5));
        });
    }

    public static Icon settings(int size) {
        return icon(size, g -> {
            g.draw(new Ellipse2D.Double(5.5, 5.5, 5, 5));
            for (int i = 0; i < 8; i++) {
                double a = Math.PI / 4 * i;
                g.draw(new Line2D.Double(8 + Math.cos(a) * 4.6, 8 + Math.sin(a) * 4.6,
                        8 + Math.cos(a) * 6.3, 8 + Math.sin(a) * 6.3));
            }
        });
    }

    public static Icon moon(int size) {
        return icon(size, g -> {
            Path2D p = new Path2D.Double();
            p.append(new Arc2D.Double(2, 2, 12, 12, 70, 260, Arc2D.OPEN), false);
            p.quadTo(5, 9, 10.1, 2.4);
            g.draw(p);
        });
    }

    /** The open circle in front of a task (a filled check when done). */
    public static Icon checkCircle(int size, boolean checked) {
        return icon(size, g -> {
            if (checked) {
                Color c = g.getColor();
                g.setColor(UIManager.getColor("Component.accentColor") != null
                        ? UIManager.getColor("Component.accentColor") : UIManager.getColor("Component.focusColor"));
                g.fill(new Ellipse2D.Double(1.5, 1.5, 13, 13));
                g.setColor(Color.WHITE);
                Path2D p = new Path2D.Double();
                p.moveTo(5, 8.2);
                p.lineTo(7.1, 10.2);
                p.lineTo(11, 6);
                g.draw(p);
                g.setColor(c);
            } else {
                g.draw(new Ellipse2D.Double(1.75, 1.75, 12.5, 12.5));
            }
        });
    }
}
