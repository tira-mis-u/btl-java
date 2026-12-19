# Dialogs, focus, keyboard and accessibility

## Dialogs

- **Owner:** always pass the parent window (`new JDialog(owner, …)`,
  `JOptionPane.showMessageDialog(parentComponent, …)`). Without one, the dialog can open
  behind the main window, on another screen, or without a taskbar entry, and look lost.
- **Modality:** `ModalityType.DOCUMENT_MODAL` blocks only its window;
  `APPLICATION_MODAL` blocks all. Prefer modeless panels or sheets for anything the user
  may want to look past.
- **Size:** `pack()` after building, then `setLocationRelativeTo(owner)`. Make it
  resizable if it holds lists or text; remember its size if users resize it.
- **Keys:** a default button (`getRootPane().setDefaultButton(primary)`) for Enter, and
  Esc to close:

```java
getRootPane().registerKeyboardAction(e -> dispose(),
        KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), JComponent.WHEN_IN_FOCUSED_WINDOW);
```

- **Initial focus:** the first field the user types in. Focus requests made before the
  dialog is visible are ignored; use a `WindowListener.windowOpened` or
  `addHierarchyListener` and call `requestFocusInWindow()` then.
- **Closing:** `dispose()`, not `setVisible(false)`, unless you reuse the dialog.
  Undisposed dialogs keep the app alive and leak.
- **JOptionPane:** fine for quick confirmations with *custom button labels*:

```java
Object[] options = {"Delete 3 files", "Cancel"};
int r = JOptionPane.showOptionDialog(window, "They will be moved to the trash.",
        "Delete 3 files?", JOptionPane.DEFAULT_OPTION, JOptionPane.WARNING_MESSAGE,
        null, options, options[1]);       // safe choice as the default
```

- **File choosers:** `JFileChooser` looks foreign on macOS; `java.awt.FileDialog` uses
  the native dialog (`System.setProperty("apple.awt.fileDialogForDirectories", "true")`
  to pick folders on macOS). On Windows `JFileChooser` with FlatLaf is acceptable. Opening `JFileChooser` scans
  folders on the EDT: on a dead network drive it freezes. Remember the last folder.

## Focus

- `requestFocusInWindow()`, not `requestFocus()`: it doesn't pull the window to the front
  and behaves the same on every platform.
- Focus moves asynchronously. Don't assert focus right after requesting it in tests; wait
  for it (`KeyboardFocusManager.getCurrentKeyboardFocusManager().getFocusOwner()`).
- Tab order follows the component order in containers. Build forms in reading order
  instead of writing a `FocusTraversalPolicy`.
- `setFocusable(false)` on toolbar buttons, so clicking them doesn't steal focus from the
  editor or list the user is working in.
- Show focus. FlatLaf draws focus rings; custom components should paint one in
  `paintComponent` when `hasFocus()`.
- Virtual displays (xvfb) and CI machines handle focus differently: a text field may lose
  focus and end an edit on its own. Tests should check state, not focus, where they can.

## Keyboard

- **Key bindings, not KeyListeners.** `KeyListener` only fires on the focused component.

```java
static void bind(JComponent c, String name, KeyStroke key, Runnable r) {
    c.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(key, name);
    c.getActionMap().put(name, new AbstractAction() {
        @Override
        public void actionPerformed(ActionEvent e) {
            r.run();
        }
    });
}
bind(root, "find", KeyStroke.getKeyStroke(KeyEvent.VK_F,
        Toolkit.getDefaultToolkit().getMenuShortcutKeyMaskEx()), this::showFind);
```

- `WHEN_FOCUSED` for keys of a component (Space toggles the selected row),
  `WHEN_ANCESTOR_OF_FOCUSED_COMPONENT` for a panel's keys, `WHEN_IN_FOCUSED_WINDOW` for
  window-wide shortcuts.
- **Menus are the source of truth:** an `Action` with `ACCELERATOR_KEY` in a menu item
  makes the shortcut work everywhere in the window and shows it. Share the same `Action`
  between menu, toolbar and buttons: enabling/disabling it updates all of them.
- **Platform modifier:** `getMenuShortcutKeyMaskEx()` is ⌘ on macOS and Ctrl elsewhere.
  Alt/Option shortcuts type characters on macOS (and in some keyboard layouts), so avoid
  Alt+letter for global shortcuts.
- **Text fields eat keys:** a window-wide binding for a plain letter, Space, Delete or
  Ctrl+A breaks typing in fields. Use modifiers for window shortcuts, or bind them on the
  list/canvas only.
- Show shortcuts in tooltips: "Find (⌘F)". Write them as the platform does (⌘⇧F on
  macOS, Ctrl+Shift+F elsewhere).
- Mnemonics (`setMnemonic`, underlined letters) matter on Windows and Linux; macOS
  doesn't show them.

## Accessibility

Swing components carry an `AccessibleContext` that screen readers read (through the
Java Access Bridge on Windows, VoiceOver on macOS).

- Give every control a name a person would say. Icon-only buttons need one:

```java
JButton refresh = new JButton(Icons.refresh(16));
refresh.setToolTipText("Refresh (F5)");
refresh.getAccessibleContext().setAccessibleName("Refresh");
```

- Connect labels to fields: `label.setLabelFor(field)` (also makes the label's mnemonic
  focus the field).
- Custom-painted components are invisible to screen readers unless you override
  `getAccessibleContext()` (extend `AccessibleJComponent`) and give a role, name and
  value. Prefer composing standard components where you can.
- Keyboard: everything reachable without a mouse, logical Tab order, visible focus.
- Don't use color alone (red/green): add text or an icon. Keep text contrast at 4.5:1.
- Respect the user's font size: base sizes on fonts, not pixels, and test with a larger
  default font.

## Tooltips

- `ToolTipManager.sharedInstance().setInitialDelay(500)` feels snappier than the
  default 750 ms; don't go below ~300 ms.
- Long tooltips: `<html><p width="360">…</p></html>` wraps them.
- Per-item tooltips in lists, tables and custom views: override
  `getToolTipText(MouseEvent)`.
- Tooltips aren't documentation: anything essential must be visible without hovering
  (touch screens and keyboard users never see tooltips).

## Popup menus

- `component.setComponentPopupMenu(menu)` handles the right-click (and the platform's
  context-menu key) correctly on every platform. Don't write your own `MouseListener` that
  checks `isPopupTrigger` in only one of pressed/released.
- Update items' enabled state in a `PopupMenuListener.popupMenuWillBecomeVisible`, from
  what's under the mouse or selected.
- Right-click usually selects the row under the mouse first; do that in a mouse listener
  on press before the popup shows.
