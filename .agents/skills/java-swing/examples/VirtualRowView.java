package example.swing;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import javax.swing.JComponent;
import javax.swing.JPanel;
import javax.swing.JScrollBar;
import javax.swing.UIManager;

/**
 * A minimal virtual list for very many rows (hundreds of millions), as a starting point.
 *
 * <ul>
 *   <li>The scroll bar counts <em>rows</em>, not pixels. {@code JList}/{@code JTable} inside a
 *       {@code JScrollPane} measure their height in int pixels, which overflows near
 *       {@code Integer.MAX_VALUE / rowHeight} rows (about 100 million) and gets slow well before.
 *   <li>Only visible rows are asked for and painted, so cost follows the window, not the data.
 *   <li>Painting never waits: rows that aren't loaded are drawn as placeholders, the source is
 *       asked to load them in the background, and calls {@link #rowsChanged()} when it has.
 * </ul>
 *
 * <p>Add selection, keyboard and horizontal scrolling as the app needs. The scroll bar's model
 * is an int, so past 2^31 rows map rows to scroll bar units.
 */
public final class VirtualRowView extends JPanel {

    /** Where the rows come from. Called on the EDT; must return at once. */
    public interface RowSource {
        long rowCount();

        /** The row's text if it is in memory, else null (and see {@link #load}). */
        String textIfLoaded(long row);

        /**
         * Starts loading rows {@code [first, first + count)} in the background, if they aren't
         * already loading. When done, the source calls {@link VirtualRowView#rowsChanged()}
         * (from any thread).
         */
        void load(long first, int count);
    }

    private final RowSource source;
    private final JScrollBar bar = new JScrollBar(JScrollBar.VERTICAL);
    private final Canvas canvas = new Canvas();
    private final Coalescer changed = new Coalescer(this::refresh);
    private final GridText text;
    private final int rowHeight;
    private long top;

    public VirtualRowView(RowSource source) {
        super(new BorderLayout());
        this.source = source;
        this.text = new GridText(new Font(Font.MONOSPACED, Font.PLAIN, 13));
        this.rowHeight = text.lineHeight() + 2;
        add(canvas, BorderLayout.CENTER);
        add(bar, BorderLayout.EAST);
        bar.addAdjustmentListener(e -> {
            top = e.getValue();
            canvas.repaint();
        });
        canvas.addMouseWheelListener(e -> scrollTo(top + e.getUnitsToScroll()));
        canvas.addComponentListener(new ComponentAdapter() {
            @Override
            public void componentResized(ComponentEvent e) {
                refresh();
            }
        });
    }

    /** Safe from any thread: rows were loaded, added or removed. */
    public void rowsChanged() {
        changed.request();
    }

    public long topRow() {
        return top;
    }

    public int visibleRows() {
        return Math.max(1, canvas.getHeight() / rowHeight);
    }

    public void scrollTo(long row) {
        long max = Math.max(0, source.rowCount() - visibleRows());
        top = Math.max(0, Math.min(row, max));
        refresh();
    }

    private void refresh() {
        long n = source.rowCount();
        int vis = visibleRows();
        top = Math.max(0, Math.min(top, Math.max(0, n - vis)));
        int max = (int) Math.min(Integer.MAX_VALUE, Math.max(n, 1));
        bar.setValues((int) Math.min(top, max), Math.min(vis, max), 0, max);
        bar.setBlockIncrement(Math.max(1, vis - 1));
        canvas.repaint();
    }

    private final class Canvas extends JComponent {
        Canvas() {
            setOpaque(true);
            setPreferredSize(new Dimension(600, 400));
        }

        @Override
        protected void paintComponent(Graphics g0) {
            Graphics2D g = (Graphics2D) g0.create();
            try {
                Rectangle clip = g.getClipBounds();
                if (clip == null) {
                    clip = new Rectangle(0, 0, getWidth(), getHeight());
                }
                Color bg = UIManager.getColor("TextArea.background");
                Color fg = UIManager.getColor("TextArea.foreground");
                g.setColor(bg != null ? bg : Color.WHITE);
                g.fillRect(clip.x, clip.y, clip.width, clip.height);
                Color ink = fg != null ? fg : Color.BLACK;
                int firstVisible = clip.y / rowHeight;
                int lastVisible = Math.min(visibleRows(), (clip.y + clip.height) / rowHeight + 1);
                long n = source.rowCount();
                boolean missing = false;
                for (int i = firstVisible; i <= lastVisible; i++) {
                    long row = top + i;
                    if (row >= n) {
                        break;
                    }
                    int y = i * rowHeight;
                    String s = source.textIfLoaded(row);
                    if (s == null) {
                        missing = true;
                        g.setColor(new Color(ink.getRed(), ink.getGreen(), ink.getBlue(), 40));
                        g.fillRoundRect(4, y + rowHeight / 3, Math.min(getWidth() - 8, 360), rowHeight / 3, 4, 4);
                    } else {
                        g.setColor(ink);
                        text.draw(g, s, 4, y + 1 + text.ascent());
                    }
                }
                if (missing) {
                    // ask, never wait: the source repaints us through rowsChanged()
                    source.load(top, visibleRows() + 1);
                }
            } finally {
                g.dispose();
            }
        }
    }
}
