package app;

import com.formdev.flatlaf.FlatClientProperties;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Locale;
import javax.swing.AbstractAction;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import javax.swing.KeyStroke;
import javax.swing.ListCellRenderer;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.UIManager;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;

/**
 * The window's content: sidebar, header, the list (or its empty state) and a status bar. A
 * plain panel, so tests and screenshots build it without a window or a display.
 */
public final class Shell extends JPanel {
    private static final DateTimeFormatter DAY = DateTimeFormatter.ofPattern("EEE, MMM d", Locale.ENGLISH);

    private final TaskStore store;
    private final DefaultListModel<TaskStore.View> places = new DefaultListModel<>();
    private final JList<TaskStore.View> nav = new JList<>(places);
    private final JLabel title = new JLabel();
    private final JLabel subtitle = new JLabel();
    private final JTextField search = new JTextField(18);
    private final JTextField add = new JTextField();
    private final DefaultListModel<TaskStore.Task> rows = new DefaultListModel<>();
    private final JList<TaskStore.Task> list = new JList<>(rows);
    private final CardLayout cards = new CardLayout();
    private final JPanel body = content(new JPanel(cards));
    private final EmptyState empty = new EmptyState();
    private final JLabel status = new JLabel();
    private final JPanel addRow = content(new JPanel(new BorderLayout()));
    private final Runnable openSettings;

    public Shell(TaskStore store, Runnable openSettings) {
        super(new BorderLayout());
        this.store = store;
        this.openSettings = openSettings;
        add(sidebar(), BorderLayout.LINE_START);
        JPanel main = content(new JPanel(new BorderLayout()));
        main.add(header(), BorderLayout.NORTH);
        JPanel center = content(new JPanel(new BorderLayout()));
        center.add(addRow(), BorderLayout.NORTH);
        center.add(body, BorderLayout.CENTER);
        main.add(center, BorderLayout.CENTER);
        main.add(statusBar(), BorderLayout.SOUTH);
        add(main, BorderLayout.CENTER);
        body.add(listView(), "list");
        body.add(empty, "empty");
        store.addListener(this::refresh);
        nav.setSelectedIndex(0);
        refresh();
    }

    // ------------------------------------------------------------------------------ sidebar

    private JComponent sidebar() {
        for (TaskStore.View v : TaskStore.View.values()) {
            places.addElement(v);
        }
        nav.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        nav.setCellRenderer(new PlaceRenderer());
        nav.setFixedCellHeight(34);
        nav.putClientProperty(FlatClientProperties.STYLE, ""
                + "background: $App.sidebar.background;"
                + "selectionBackground: $App.sidebar.selectionBackground;"
                + "selectionForeground: $List.foreground;"
                + "selectionInactiveBackground: $App.sidebar.selectionBackground;"
                + "selectionInactiveForeground: $List.foreground;"
                + "selectionArc: 8;"
                + "selectionInsets: 0,0,0,0");
        nav.addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                refresh();
            }
        });

        JLabel name = new JLabel("Tasks");
        name.putClientProperty(FlatClientProperties.STYLE_CLASS, "h3");
        name.setBorder(BorderFactory.createEmptyBorder(Theme.XL, Theme.S, Theme.L, 0));

        JButton settings = new JButton("Settings", Icons.settings(16));
        settings.putClientProperty(FlatClientProperties.BUTTON_TYPE, FlatClientProperties.BUTTON_TYPE_TOOLBAR_BUTTON);
        settings.setHorizontalAlignment(SwingConstants.LEADING);
        settings.setIconTextGap(Theme.S);
        settings.addActionListener(e -> openSettings.run());
        settings.setToolTipText("Settings (" + Keys.label(KeyEvent.VK_COMMA) + ")");

        JPanel side = new JPanel(new BorderLayout());
        side.putClientProperty(FlatClientProperties.STYLE, "background: $App.sidebar.background");
        side.setBorder(BorderFactory.createEmptyBorder(0, Theme.M, Theme.M, Theme.M));
        side.setPreferredSize(new Dimension(220, 0));
        side.add(name, BorderLayout.NORTH);
        side.add(nav, BorderLayout.CENTER);
        side.add(settings, BorderLayout.SOUTH);
        return side;
    }

    private final class PlaceRenderer extends JPanel implements ListCellRenderer<TaskStore.View> {
        private final JLabel label = new JLabel();
        private final JLabel count = new JLabel();

        PlaceRenderer() {
            super(new BorderLayout());
            // opaque, with the selection color as background: FlatLaf then paints the
            // selection rounded (it skips renderers that aren't opaque)
            setOpaque(true);
            setBorder(BorderFactory.createEmptyBorder(0, Theme.S, 0, Theme.S));
            label.setIconTextGap(Theme.S + 2);
            count.putClientProperty(FlatClientProperties.STYLE, Theme.MUTED);
            add(label, BorderLayout.CENTER);
            add(count, BorderLayout.LINE_END);
        }

        @Override
        public Component getListCellRendererComponent(JList<? extends TaskStore.View> l, TaskStore.View v,
                int index, boolean selected, boolean focus) {
            label.setText(v.title);
            label.setIcon(switch (v) {
                case INBOX -> Icons.inbox(16);
                case TODAY -> Icons.today(16);
                case UPCOMING -> Icons.upcoming(16);
                case DONE -> Icons.done(16);
            });
            // FlatLaf paints the rounded selection in the renderer's background color
            setBackground(selected ? l.getSelectionBackground() : l.getBackground());
            label.setForeground(l.getForeground());
            label.putClientProperty(FlatClientProperties.STYLE, selected ? "font: bold" : null);
            int n = store.count(v);
            count.setText(n == 0 || v == TaskStore.View.DONE ? "" : Integer.toString(n));
            return this;
        }
    }

    // ------------------------------------------------------------------------------ header

    private JComponent header() {
        title.putClientProperty(FlatClientProperties.STYLE_CLASS, "h1");
        subtitle.putClientProperty(FlatClientProperties.STYLE, Theme.MUTED);
        JPanel words = content(new JPanel());
        words.setLayout(new BoxLayout(words, BoxLayout.PAGE_AXIS));
        words.add(title);
        words.add(Box.createVerticalStrut(Theme.XS));
        words.add(subtitle);

        search.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "Search tasks");
        search.putClientProperty(FlatClientProperties.TEXT_FIELD_LEADING_ICON,
                Icons.tinted(Icons.search(16), "Label.disabledForeground"));
        search.putClientProperty(FlatClientProperties.TEXT_FIELD_SHOW_CLEAR_BUTTON, true);
        search.getDocument().addDocumentListener(onChange(this::refresh));

        JButton newTask = new JButton("New task", Icons.plus(14));
        newTask.putClientProperty(FlatClientProperties.STYLE, Theme.PRIMARY);
        newTask.setToolTipText("New task (" + Keys.label(KeyEvent.VK_N) + ")");
        newTask.addActionListener(e -> focusNewTask());

        JPanel actions = content(new JPanel(new FlowLayout(FlowLayout.TRAILING, Theme.S, 0)));
        actions.add(search);
        actions.add(newTask);

        JPanel h = content(new JPanel(new BorderLayout(Theme.L, 0)));
        h.setBorder(BorderFactory.createEmptyBorder(Theme.XL + Theme.XS, Theme.XXL, Theme.L, Theme.XXL));
        h.add(words, BorderLayout.CENTER);
        h.add(actions, BorderLayout.LINE_END);
        return h;
    }

    // ------------------------------------------------------------------------------ list

    private JComponent addRow() {
        add.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "Add a task and press Enter");
        add.putClientProperty(FlatClientProperties.TEXT_FIELD_LEADING_ICON,
                Icons.tinted(Icons.plus(16), "Label.disabledForeground"));
        add.putClientProperty(FlatClientProperties.STYLE, "margin: 6,8,6,8");
        add.addActionListener(e -> {
            String text = add.getText().strip();
            if (!text.isEmpty()) {
                TaskStore.View v = currentView();
                LocalDate due = v == TaskStore.View.TODAY ? store.today()
                        : v == TaskStore.View.UPCOMING ? store.today().plusDays(1) : null;
                store.add(text, null, due);
                add.setText("");
            }
        });
        addRow.setBorder(BorderFactory.createEmptyBorder(Theme.S, Theme.XXL, Theme.M, Theme.XXL));
        addRow.add(add);
        return addRow;
    }

    private JComponent listView() {
        list.setCellRenderer(new TaskRenderer());
        list.setFixedCellHeight(56);
        list.putClientProperty(FlatClientProperties.STYLE, Theme.CONTENT + "; selectionArc: 8; selectionInsets: 0,0,0,0");
        list.addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                int i = list.locationToIndex(e.getPoint());
                Rectangle r = i < 0 ? null : list.getCellBounds(i, i);
                // a click on the circle finishes the task
                if (r != null && r.contains(e.getPoint()) && e.getX() - r.x < TaskRenderer.CHECK_HIT) {
                    TaskStore.Task t = rows.get(i);
                    store.setDone(t.id(), !t.done());
                }
            }
        });
        list.getInputMap().put(KeyStroke.getKeyStroke(KeyEvent.VK_SPACE, 0), "toggleDone");
        list.getActionMap().put("toggleDone", new AbstractAction() {
            @Override
            public void actionPerformed(java.awt.event.ActionEvent e) {
                TaskStore.Task t = list.getSelectedValue();
                if (t != null) {
                    store.setDone(t.id(), !t.done());
                }
            }
        });

        JScrollPane scroll = new JScrollPane(list);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.getViewport().putClientProperty(FlatClientProperties.STYLE, Theme.CONTENT);
        scroll.getVerticalScrollBar().setUnitIncrement(16);

        // rows reach a little further out than the add field, so their text lines up with it
        JPanel p = content(new JPanel(new BorderLayout()));
        p.setBorder(BorderFactory.createEmptyBorder(0, Theme.XXL - Theme.M, 0, Theme.XXL - Theme.M));
        p.add(scroll, BorderLayout.CENTER);
        return p;
    }

    private final class TaskRenderer extends JPanel implements ListCellRenderer<TaskStore.Task> {
        static final int CHECK_HIT = 44;
        private final JLabel check = new JLabel();
        private final JLabel name = new JLabel();
        private final JLabel meta = new JLabel();
        private final Chip tag = new Chip();

        TaskRenderer() {
            super(new BorderLayout(Theme.M, 0));
            setOpaque(true);
            setBorder(BorderFactory.createEmptyBorder(0, Theme.M, 0, Theme.M));
            JPanel words = new JPanel();
            words.setOpaque(false);
            words.setLayout(new BoxLayout(words, BoxLayout.PAGE_AXIS));
            words.add(Box.createVerticalGlue());
            words.add(name);
            words.add(Box.createVerticalStrut(2));
            words.add(meta);
            words.add(Box.createVerticalGlue());
            meta.putClientProperty(FlatClientProperties.STYLE_CLASS, "small");
            JPanel right = new JPanel(new java.awt.GridBagLayout());
            right.setOpaque(false);
            right.add(tag);
            add(check, BorderLayout.LINE_START);
            add(words, BorderLayout.CENTER);
            add(right, BorderLayout.LINE_END);
        }

        @Override
        public Component getListCellRendererComponent(JList<? extends TaskStore.Task> l, TaskStore.Task t,
                int index, boolean selected, boolean focus) {
            setBackground(selected ? l.getSelectionBackground() : l.getBackground());
            check.setIcon(Icons.checkCircle(18, t.done()));
            check.setForeground(UIManager.getColor("Label.disabledForeground"));
            name.setText(t.title());
            name.setForeground(t.done() ? UIManager.getColor("Label.disabledForeground")
                    : selected ? l.getSelectionForeground() : l.getForeground());
            String due = dueText(t.due());
            boolean late = !t.done() && t.due() != null && t.due().isBefore(store.today());
            meta.setText(due.isEmpty() ? "No date" : due);
            meta.setForeground(late ? UIManager.getColor("App.danger")
                    : UIManager.getColor("Label.disabledForeground"));
            tag.setText(t.tag());
            tag.setVisible(t.tag() != null);
            return this;
        }
    }

    /** Small rounded label for a tag. */
    private static final class Chip extends JLabel {
        Chip() {
            putClientProperty(FlatClientProperties.STYLE_CLASS, "small");
            setBorder(BorderFactory.createEmptyBorder(2, Theme.S, 2, Theme.S));
        }

        @Override
        protected void paintComponent(Graphics g0) {
            Graphics2D g = (Graphics2D) g0.create();
            try {
                g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g.setColor(UIManager.getColor("App.chip.background"));
                g.fillRoundRect(0, 0, getWidth(), getHeight(), getHeight(), getHeight());
            } finally {
                g.dispose();
            }
            super.paintComponent(g0);
        }
    }

    String dueText(LocalDate due) {
        if (due == null) {
            return "";
        }
        long days = ChronoUnit.DAYS.between(store.today(), due);
        if (days == 0) {
            return "Today";
        }
        if (days == 1) {
            return "Tomorrow";
        }
        if (days == -1) {
            return "Yesterday";
        }
        if (days < 0) {
            return "Overdue · " + DAY.format(due);
        }
        return DAY.format(due);
    }

    // ------------------------------------------------------------------------------ status bar

    private JComponent statusBar() {
        status.putClientProperty(FlatClientProperties.STYLE_CLASS, "small");
        status.putClientProperty(FlatClientProperties.STYLE, Theme.MUTED);
        JPanel bar = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                g.setColor(UIManager.getColor("Separator.foreground"));
                g.fillRect(0, 0, getWidth(), 1);
            }
        };
        content(bar);
        bar.setBorder(BorderFactory.createEmptyBorder(Theme.S - 2, Theme.XXL, Theme.S - 2, Theme.XXL));
        bar.add(status, BorderLayout.LINE_START);
        return bar;
    }

    // ------------------------------------------------------------------------------ state

    public TaskStore.View currentView() {
        TaskStore.View v = nav.getSelectedValue();
        return v == null ? TaskStore.View.INBOX : v;
    }

    public void show(TaskStore.View v) {
        nav.setSelectedValue(v, true);
    }

    public void focusNewTask() {
        if (currentView() == TaskStore.View.DONE) {
            show(TaskStore.View.INBOX);
        }
        add.requestFocusInWindow();
    }

    public void focusSearch() {
        search.requestFocusInWindow();
        search.selectAll();
    }

    /** For tests and screenshots. */
    void setQueryForTest(String q) {
        search.setText(q);
    }

    boolean showsEmptyStateForTest() {
        return empty.isVisible();
    }

    private void refresh() {
        TaskStore.View v = currentView();
        List<TaskStore.Task> shown = store.tasks(v, search.getText());
        rows.clear();
        shown.forEach(rows::addElement);
        title.setText(v.title);
        int n = shown.size();
        subtitle.setText(n == 0 ? v.subtitle : String.format(Locale.ENGLISH, v.count, n));
        boolean searching = !search.getText().isBlank();
        if (n == 0) {
            empty.show(v, searching ? search.getText().strip() : null);
            cards.show(body, "empty");
        } else {
            cards.show(body, "list");
        }
        addRow.setVisible(v != TaskStore.View.DONE);
        int open = store.count(TaskStore.View.INBOX);
        int today = store.count(TaskStore.View.TODAY);
        status.setText(open + " open · " + today + " due today · saved on this computer");
        nav.repaint();
    }

    /** A panel on the content surface (follows theme switches through its style). */
    private static <T extends JComponent> T content(T c) {
        c.putClientProperty(FlatClientProperties.STYLE, Theme.CONTENT);
        return c;
    }

    private static DocumentListener onChange(Runnable r) {
        return new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                r.run();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                r.run();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                r.run();
            }
        };
    }

    // ------------------------------------------------------------------------------ empty state

    private final class EmptyState extends JPanel {
        private final JLabel icon = new JLabel();
        private final JLabel heading = new JLabel();
        private final JLabel line = new JLabel();
        private final JButton action = new JButton();

        EmptyState() {
            super(new java.awt.GridBagLayout());
            content(this);
            JPanel col = content(new JPanel());
            col.setLayout(new BoxLayout(col, BoxLayout.PAGE_AXIS));
            for (JComponent c : new JComponent[] {icon, heading, line, action}) {
                c.setAlignmentX(CENTER_ALIGNMENT);
            }
            heading.putClientProperty(FlatClientProperties.STYLE_CLASS, "h3");
            line.putClientProperty(FlatClientProperties.STYLE, Theme.MUTED);
            action.addActionListener(e -> {
                if (!search.getText().isBlank()) {
                    search.setText("");
                } else {
                    focusNewTask();
                }
            });
            col.add(icon);
            col.add(Box.createVerticalStrut(Theme.L));
            col.add(heading);
            col.add(Box.createVerticalStrut(Theme.S));
            col.add(line);
            col.add(Box.createVerticalStrut(Theme.XL));
            col.add(action);
            add(col);
            setBorder(BorderFactory.createEmptyBorder(0, 0, Theme.XXL * 2, 0));
        }

        void show(TaskStore.View v, String query) {
            icon.setIcon(Icons.tinted(switch (v) {
                case INBOX -> Icons.inbox(40);
                case TODAY -> Icons.today(40);
                case UPCOMING -> Icons.upcoming(40);
                case DONE -> Icons.done(40);
            }, "Label.disabledForeground"));
            action.setVisible(true);
            if (query != null) {
                heading.setText("No tasks match “" + query + "”");
                line.setText("Try fewer words, or search in another list.");
                action.setText("Clear search");
            } else {
                heading.setText(switch (v) {
                    case INBOX -> "You're all caught up";
                    case TODAY -> "Nothing due today";
                    case UPCOMING -> "Nothing coming up";
                    case DONE -> "Nothing finished yet";
                });
                line.setText(switch (v) {
                    case INBOX -> "New tasks you add will appear here.";
                    case TODAY -> "Tasks due today or overdue show up here.";
                    case UPCOMING -> "Tasks due in the next two weeks show up here.";
                    case DONE -> "Click the circle in front of a task to finish it.";
                });
                action.setText("New task");
                action.setVisible(v != TaskStore.View.DONE);
            }
        }
    }
}
