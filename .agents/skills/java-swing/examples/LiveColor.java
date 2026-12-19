package example.swing;

import java.awt.Color;
import java.util.function.Supplier;

/**
 * A Color that works out its value each time it is used. Set it once
 * ({@code label.setForeground(Theme.muted())}) and it follows later switches between light
 * and dark, without a listener per component.
 *
 * <p>Swing and Java2D read a color through {@link #getRGB()}, so that is the method that
 * resolves. The value is cached per theme switch, so painting stays cheap.
 *
 * <pre>{@code
 * final class Theme {
 *     static volatile boolean dark;
 *     static Color muted() {
 *         return LiveColor.pick(() -> dark, new Color(0x6B6F76), new Color(0x8C9096));
 *     }
 *     static void setDark(boolean d) {
 *         dark = d;
 *         LiveColor.themeChanged();
 *         // then switch the look and feel and repaint every window
 *     }
 * }
 * }</pre>
 *
 * <p>Don't use it as a key in maps or compare it with equals: its value changes.
 */
public final class LiveColor extends Color {
    private static volatile int switches;

    private final transient Supplier<Color> now;
    /** The value (low 32 bits) and the switch it was read after (high 32 bits). */
    private transient volatile long seen;

    public LiveColor(Supplier<Color> now) {
        super(now.get().getRGB(), true);
        this.now = now;
        this.seen = ((long) switches << 32) | (now.get().getRGB() & 0xFFFFFFFFL);
    }

    /** The light or the dark color, whichever {@code dark} says at the time it is read. */
    public static LiveColor pick(java.util.function.BooleanSupplier dark, Color light, Color darkColor) {
        return new LiveColor(() -> dark.getAsBoolean() ? darkColor : light);
    }

    /** Call after the theme changed: every LiveColor reads its value again. */
    public static void themeChanged() {
        switches++;
    }

    @Override
    public int getRGB() {
        long s = seen;
        int at = switches;
        if ((int) (s >>> 32) != at) {
            s = ((long) at << 32) | (now.get().getRGB() & 0xFFFFFFFFL);
            seen = s;
        }
        return (int) s;
    }

    @Override
    public int getRed() {
        return (getRGB() >> 16) & 0xFF;
    }

    @Override
    public int getGreen() {
        return (getRGB() >> 8) & 0xFF;
    }

    @Override
    public int getBlue() {
        return getRGB() & 0xFF;
    }

    @Override
    public int getAlpha() {
        return (getRGB() >>> 24) & 0xFF;
    }

    @Override
    public boolean equals(Object o) {
        return this == o;
    }

    @Override
    public int hashCode() {
        return System.identityHashCode(this);
    }
}
