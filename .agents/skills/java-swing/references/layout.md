# Layout

## Choosing a layout manager

| Need | Use |
|---|---|
| Main window: toolbar, center content, status bar, side panels | `BorderLayout` |
| A row or column of things | `BoxLayout` (or `FlowLayout` for a simple row) |
| Forms: labels and fields aligned in columns | `GridBagLayout`, or MigLayout (a library) if allowed |
| Same-size cells | `GridLayout` |
| One of several views in the same place | `CardLayout` |
| Resizable split | `JSplitPane` |
| Tags/chips/toolbar items that wrap to the next line | A wrap layout (see below); `FlowLayout` can't |
| Pixel-exact custom placement | A custom `LayoutManager`, not `null` layout |

Nest simple layouts instead of one complex one. Avoid `null` layout with `setBounds`: it
breaks with other fonts, scales, languages and window sizes.

## Sizes

- Components report sizes; layouts use them. Override `getPreferredSize()` in custom
  components (based on font metrics and insets), and avoid `setPreferredSize` with
  fixed numbers on standard components.
- Sizes are logical pixels; don't multiply by the screen scale yourself.
- Base sizes on the font: `fm.charWidth('m') * 40` for a 40-character field, or
  `new JTextField(40)`. They then follow the user's font size.
- `pack()` the window after adding content, then `setMinimumSize` so it can't be shrunk
  into a broken state. Restore the user's last size and position from settings, after
  checking it still fits on a connected screen.

## After changing components

```java
panel.remove(old);
panel.add(replacement, BorderLayout.CENTER);
panel.revalidate();   // lay out again (deferred, merged)
panel.repaint();      // removed areas aren't repainted by revalidate
```

- `revalidate()` + `repaint()` after adding, removing or changing anything that affects
  size (text, font, icon, visibility of a child).
- `invalidate()` + `validate()` is the old, immediate form; prefer `revalidate()` on the EDT.
- If a size change doesn't show, a parent may have a fixed preferred size, or the
  change happened off the EDT.

## A component has exactly one parent

`parent2.add(c)` silently removes `c` from `parent1`. Typical bugs:

- A `CardLayout` panel loses a card because the same component was also put into a split
  pane for a "both" view. `cards.show(panel, "chart")` then fails or shows nothing, and
  asking for a card by index throws "No such child". Keep the view's components in one
  container at a time and move them deliberately (remove → add → `revalidate`), or
  create a separate instance for the second place.
- A shared `JLabel` or button added to two toolbars appears only in the last one.
- A renderer component accidentally added to a real container.

## `CardLayout`

- Switch by name: `((CardLayout) cards.getLayout()).show(cards, "results")`. Names don't
  break when cards are added or reordered; indexes do.
- The preferred size of a `CardLayout` panel is the *largest* card. To size to the
  visible card only, override `getPreferredSize()` to return the visible card's.
- Hidden cards are not showing (`isShowing()` false): don't rely on them having a size.

## `JSplitPane`

- `setResizeWeight(0.7)` decides who gets extra space when the window grows.
- `setDividerLocation(double)` only works once the split pane has a size. Call it after
  the window is shown (e.g. from `invokeLater` after `setVisible(true)`), or use the
  `int` form with a computed value.
- Save the divider location (pixels or proportion) in settings and restore it. Users
  notice when splits don't come back.
- Minimum sizes of the two sides limit where the divider can go. Set them small enough
  (`setMinimumSize(new Dimension(0, 0))`) if the user should be able to collapse a side.

## `JScrollPane`

- Put large content in a `JScrollPane`, implement `Scrollable` on custom content to set
  unit/block increments and whether it tracks the viewport width (`true` for wrapping text).
- Set a sensible unit increment: `scroll.getVerticalScrollBar().setUnitIncrement(rowHeight)`.
  The default (1 px) makes wheel scrolling crawl in custom panels.
- For enormous content, don't put it in a scroll pane at all: see `big-data.md`.

## Wrapping rows of components

`FlowLayout` wraps visually, but its preferred size is one long row, so a parent using it
(a `BorderLayout.NORTH` toolbar) cuts off the wrapped rows. Use a "wrap layout": a
`FlowLayout` subclass whose `preferredLayoutSize` computes the height for the target
container's current width. Several small public-domain versions exist; it's about 60
lines.

## Lists of many custom rows

A `JPanel` with 5,000 child panels (one per item) is slow to lay out and paint. Use a
`JList`/`JTable` with a renderer, or a virtual view. Renderers draw any number of rows
with one component.

## Right-to-left languages

- `applyComponentOrientation(ComponentOrientation.getOrientation(locale))` on the
  window flips `BorderLayout` (LINE_START/LINE_END), `FlowLayout`, `BoxLayout` with
  `LINE_AXIS`, and many components.
- Use `LINE_START`/`LINE_END`, not `WEST`/`EAST`, so layouts flip.
