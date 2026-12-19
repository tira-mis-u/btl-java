# Text components

## Which one

| Need | Use |
|---|---|
| One line of input | `JTextField` (`JPasswordField` for secrets, `JFormattedTextField` for numbers/dates) |
| Plain multi-line text, small to medium | `JTextArea` with `setLineWrap(true)` + `setWrapStyleWord(true)` |
| Styled text (colors, bold, links), small | `JTextPane` with a `StyledDocument` |
| Simple HTML (help, about, formatted answers) | `JEditorPane("text/html", …)`, HTML 3.2 + some CSS only |
| Big text (MBs to GBs), logs, fixed-width data | A virtual row view (`big-data.md`), not a text component |
| Code editing | A component built for it (e.g. RSyntaxTextArea, BSD) rather than a home-made one |

## Documents and threads

- A text component's `Document` is part of the UI: change it on the EDT. (`setText` stopped
  being documented as thread-safe in Java 7.)
- Appending a growing stream (console, log) from a worker: buffer in a `StringBuilder`
  under a lock, and let a coalesced EDT task append the buffered text in one
  `doc.insertString(doc.getLength(), chunk, null)`. Trim old text past a limit with
  `doc.remove(0, n)`, or the document grows forever.
- `DocumentListener`s run during the change: don't modify the same document from inside
  one (it throws `IllegalStateException: Attempt to mutate in notification`). Use a
  `DocumentFilter` to change input as it is typed, or `invokeLater` for follow-up changes.

## Input validation and filtering

- `DocumentFilter` on `AbstractDocument` limits what can be typed (digits only, max
  length) and can rewrite input (upper-case).
- `InputVerifier` keeps focus in a field until it's valid. Be gentle: trapping focus annoys
  users; prefer showing the problem (red outline: FlatLaf's `JComponent.outline = "error"`)
  and disabling OK.
- `JFormattedTextField` commits on focus lost by default with `COMMIT_OR_REVERT`; read
  `getValue()` after `commitEdit()`, not `getText()`.

## Placeholders, search fields

- FlatLaf: `field.putClientProperty("JTextField.placeholderText", "Search…")`, and
  `"JTextField.showClearButton", true`.
- Without FlatLaf: paint the placeholder in `paintComponent` when the text is empty and the
  field has no focus.
- Search as you type: debounce with a `javax.swing.Timer` (200–300 ms,
  `setRepeats(false)`, `restart()` on each change) and run the search in the background
  (with a generation number, see `threading.md`).

## Highlights

- `textComponent.getHighlighter().addHighlight(start, end, painter)` for find results.
  Thousands of highlights in `DefaultHighlighter` get slow: highlight only matches in the
  visible area (`viewToModel2D` of the visible rect's corners) and refresh on scroll.
- Remove highlights you added by their tags, not `removeAllHighlights()`, or you also remove
  the selection's highlight in some looks.

## Positions, carets and scrolling

- Use the `2D` methods: `modelToView2D(pos)`, `viewToModel2D(point)` (the int versions are
  deprecated since Java 9 and wrong at fractional scales).
- To scroll to a position: `area.scrollRectToVisible(area.modelToView2D(pos).getBounds())`.
- `DefaultCaret.setUpdatePolicy(DefaultCaret.NEVER_UPDATE)` on a log area keeps the view
  still while text is appended; `ALWAYS_UPDATE` follows the end.
- Line numbers: `area.getLineOfOffset(pos)` / `getLineStartOffset(line)` on `JTextArea`;
  for other components, walk the document's root `Element` children.

## Undo and redo

```java
UndoManager undo = new UndoManager();
area.getDocument().addUndoableEditListener(undo);
bind(area, "undo", menuShortcut(KeyEvent.VK_Z), () -> { if (undo.canUndo()) undo.undo(); });
bind(area, "redo", menuShortcut(KeyEvent.VK_Z, SHIFT_DOWN_MASK), () -> { if (undo.canRedo()) undo.redo(); });
```

Group typing into one edit per word or pause with a `CompoundEdit` if per-character undo
is too fine. Reset the manager when loading a new file.

## HTML in Swing

- Labels, buttons and tooltips accept `<html>…</html>`: handy for two-line labels, bold
  parts, or wrapping a tooltip (`<html><p width=400>…</p></html>`).
- The HTML engine is old: no flexbox, limited CSS, slow for big documents. For long rich
  content (chat answers, reports), render to styled components or a `JEditorPane` with
  small, simple HTML.
- **Escape user text** before putting it in HTML (`&`, `<`, `>`), or a log line containing
  `<html>` changes how a label renders. Labels can also be stopped from interpreting HTML
  with `putClientProperty("html.disable", Boolean.TRUE)`.
- Inline colors in HTML don't follow theme switches: rebuild the HTML on a switch.

## Fonts and text quality

- Use the look and feel's font or a derived one (see `theming.md`).
- For fixed-width views, measure and draw with the same metrics; at fractional scales see
  `painting-and-hidpi.md` (`examples/GridText.java`).
- Very long single lines (100k+ characters) are slow in every text component: cut them for
  display (keep the full text for copy and search).
