package app;

import com.formdev.flatlaf.FlatClientProperties;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Window;
import java.awt.event.KeyEvent;
import java.util.function.Consumer;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.ButtonGroup;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JToggleButton;
import javax.swing.KeyStroke;

/**
 * Settings: changes apply at once (no OK/Cancel), Esc or Done closes. Sections are a heading
 * and space, not boxes.
 */
public final class SettingsDialog extends JDialog {

    public SettingsDialog(Window owner, Consumer<Boolean> setDark) {
        super(owner, "Settings", ModalityType.APPLICATION_MODAL);
        JPanel content = content(setDark);
        JButton done = new JButton("Done");
        done.addActionListener(e -> dispose());
        getRootPane().setDefaultButton(done);
        getRootPane().registerKeyboardAction(e -> dispose(), KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0),
                JComponent.WHEN_IN_FOCUSED_WINDOW);
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.TRAILING, 0, 0));
        buttons.setBorder(BorderFactory.createEmptyBorder(Theme.XL, 0, 0, 0));
        buttons.add(done);

        JPanel root = new JPanel(new BorderLayout());
        root.setBorder(BorderFactory.createEmptyBorder(Theme.XL, Theme.XL, Theme.XL, Theme.XL));
        root.add(content, BorderLayout.CENTER);
        root.add(buttons, BorderLayout.SOUTH);
        setContentPane(root);
        pack();
        setResizable(false);
        setLocationRelativeTo(owner);
    }

    /** The settings themselves, as a panel (screenshots render it without a dialog). */
    static JPanel content(Consumer<Boolean> setDark) {
        JPanel p = new JPanel();
        p.setLayout(new BoxLayout(p, BoxLayout.PAGE_AXIS));

        p.add(heading("Appearance"));
        p.add(Box.createVerticalStrut(Theme.S));
        JToggleButton light = new JToggleButton("Light");
        JToggleButton dark = new JToggleButton("Dark");
        ButtonGroup g = new ButtonGroup();
        g.add(light);
        g.add(dark);
        (Theme.isDark() ? dark : light).setSelected(true);
        light.addActionListener(e -> setDark.accept(false));
        dark.addActionListener(e -> setDark.accept(true));
        // a segmented control: the two buttons touch, outer corners rounded
        light.putClientProperty(FlatClientProperties.STYLE, "arc: 8");
        dark.putClientProperty(FlatClientProperties.STYLE, "arc: 8");
        JPanel seg = new JPanel(new FlowLayout(FlowLayout.LEADING, 0, 0));
        seg.add(light);
        seg.add(Box.createHorizontalStrut(Theme.XS));
        seg.add(dark);
        seg.setAlignmentX(LEFT_ALIGNMENT);
        p.add(seg);
        p.add(Box.createVerticalStrut(Theme.S));
        p.add(hint("Also in the View menu (" + Keys.labelShift(KeyEvent.VK_D) + ")."));

        p.add(Box.createVerticalStrut(Theme.XL));
        p.add(heading("Data"));
        p.add(Box.createVerticalStrut(Theme.S));
        p.add(hint("<html>Tasks are kept on this computer only.<br>Nothing is sent anywhere.</html>"));
        return p;
    }

    private static JLabel heading(String text) {
        JLabel l = new JLabel(text);
        l.putClientProperty(FlatClientProperties.STYLE_CLASS, "h4");
        l.setAlignmentX(LEFT_ALIGNMENT);
        return l;
    }

    private static JLabel hint(String text) {
        JLabel l = new JLabel(text);
        l.putClientProperty(FlatClientProperties.STYLE, Theme.MUTED);
        l.setAlignmentX(LEFT_ALIGNMENT);
        return l;
    }
}
