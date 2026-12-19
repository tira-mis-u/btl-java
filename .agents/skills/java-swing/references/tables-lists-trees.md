# Tables, lists and trees

## Renderers are rubber stamps

A `JTable`, `JList` or `JTree` paints every cell with **one** renderer component: it
configures it for the cell, paints it, then moves on. So:

- Set **every** property you change, every call. If one cell sets red text and the next
  doesn't reset it, red spreads to the wrong cells.
- Don't do work in a renderer: no I/O, no regex compilation, no formatting that allocates
  a lot. It runs per visible cell per repaint.
- Extend `DefaultTableCellRenderer` / `DefaultListCellRenderer` / `DefaultTreeCellRenderer`.
  They override `validate`, `revalidate`, `repaint` and `firePropertyChange` as no-ops for
  speed; a plain `JLabel` renderer doesn't.

```java
final class LevelRenderer extends DefaultTableCellRenderer {
    @Override
    public Component getTableCellRendererComponent(JTable t, Object v, boolean selected,
            boolean focus, int row, int col) {
        super.getTableCellRendererComponent(t, v, selected, focus, row, col); // resets colors
        Level level = (Level) v;
        setText(level.label());
        setIcon(level.icon());                    // set even when null
        if (!selected) {
            setForeground(level.color());         // a LiveColor or UIManager color
        }
        setHorizontalAlignment(LEADING);
        return this;
    }
}
```

- Renderers are components that aren't in any window. After a theme switch, call
  `SwingUtilities.updateComponentTreeUI(renderer)` or they keep the old colors and fonts.
- Tooltips per cell: override the table's `getToolTipText(MouseEvent)` (or set
  `setToolTipText` in the renderer, which `JTable` reads).

## Models

- Write `AbstractTableModel` subclasses over your data. `DefaultTableModel` stores an
  object per cell in `Vector`s.
- `getColumnClass` drives the default renderer and editor (numbers right-aligned,
  `Boolean` as a check box) and sorting by type. Return real classes.
- Fire precise events: `fireTableRowsInserted(first, last)`, `fireTableRowsUpdated`,
  `fireTableCellUpdated`. `fireTableDataChanged` clears the selection.
  `fireTableStructureChanged` rebuilds columns (losing widths/order) when the table
  creates columns from the model.
- Model changes only on the EDT. A worker builds the new data; the EDT swaps it in and
  fires.

## View vs. model indexes

With sorting, filtering or moved columns, the row the user sees isn't the model's row:

```java
int viewRow = table.getSelectedRow();
if (viewRow >= 0) {
    int modelRow = table.convertRowIndexToModel(viewRow);
    int modelCol = table.convertColumnIndexToModel(table.getSelectedColumn());
    Item item = model.itemAt(modelRow);
}
```

Every `getSelectedRow`, `rowAtPoint`, `getValueAt` on the *table* is in view indexes; on
the *model* it's model indexes. Mixing them is the most common table bug and only shows
once the user sorts.

## Sorting and filtering

```java
TableRowSorter<ItemModel> sorter = new TableRowSorter<>(model);
table.setRowSorter(sorter);
sorter.setComparator(SIZE_COL, Comparator.comparingLong(Long.class::cast));
sorter.setRowFilter(RowFilter.regexFilter("(?i)" + Pattern.quote(text), NAME_COL));
```

- Good to about a few hundred thousand rows. It sorts everything in memory and calls
  `getValueAt` for every row. Beyond that, sort in the background into an index array
  (see `big-data.md`).
- `setSortsOnUpdates(true)` resorts on every update, which is expensive for live data.
- Keep the selection by identity across re-sorts: remember the selected items
  (model rows → keys), restore after.

## Editing

- `isCellEditable` in the model decides what can be edited.
- `table.putClientProperty("terminateEditOnFocusLost", Boolean.TRUE)` so a half-typed
  value is committed when the user clicks a button elsewhere. Without it, "Save" misses
  the last edit.
- Before reading values for a save: `if (table.isEditing()) table.getCellEditor().stopCellEditing();`
- Validate in a custom `DefaultCellEditor` by overriding `stopCellEditing()` to return
  `false` (and mark the field red) for bad input.
- On a virtual display the edit can end on its own when focus moves. In tests, cancel an
  edit only if `isEditing()` is still true.

## Column behavior

- `setAutoResizeMode(JTable.AUTO_RESIZE_OFF)` for wide tables (horizontal scroll bar);
  the default squeezes all columns into the width.
- Initial widths: measure a sample of values with the font metrics and set
  `column.setPreferredWidth`; cap at a maximum.
- Save and restore column order, widths, hidden columns and sort per table.
- Hiding columns: remove the `TableColumn` from the `TableColumnModel` and keep it to add back.

## Row heights

- `setRowHeight(int)` for all rows is cheap. Base it on the font: `fm.getHeight() + 4`.
- Per-row heights (`setRowHeight(row, h)`) are stored in a `SizeSequence`; setting many
  is slow. Wrapped multi-line cells in big tables are better done in a custom view.

## Selection

- Selection models: `setSelectionMode(ListSelectionModel.MULTIPLE_INTERVAL_SELECTION)`.
  Listen with `getSelectionModel().addListSelectionListener` and ignore events while
  `e.getValueIsAdjusting()` for expensive reactions.
- Select and show a row: `table.setRowSelectionInterval(r, r);
  table.scrollRectToVisible(table.getCellRect(r, 0, true));`
- Copy (Ctrl/Cmd+C) uses the table's `TransferHandler`; override it to copy what users
  expect (tab-separated values with a header, or the underlying text).

## Lists

- `JList` with a renderer is the right tool for hundreds of thousands of items.
- `setPrototypeCellValue(sample)` or `setFixedCellHeight(h)` (and width) so the list
  doesn't measure every item. Without it, a list of 1M items measures all of them.
- `setLayoutOrientation(JList.HORIZONTAL_WRAP)` + `setVisibleRowCount(-1)` for grids of
  tiles.

## Trees

- Implement `TreeModel` over your data for large or lazy trees; fire
  `treeNodesInserted/Removed/Changed/StructureChanged` with exact paths.
- `DefaultTreeModel` + `DefaultMutableTreeNode` is fine for small trees. Call
  `model.nodeStructureChanged(node)` after changing children, or the tree shows stale
  rows.
- **Lazy loading:** give unloaded nodes a placeholder child; on
  `TreeWillExpandListener.treeWillExpand`, load children in the background, then replace
  the placeholder on the EDT and fire `nodeStructureChanged`.
- `setLargeModel(true)` + `setRowHeight(fixed)` speeds up big trees.
- Expansion state is lost on `nodeStructureChanged` of the root: save expanded paths
  (`getExpandedDescendants`) and restore them.
- Check boxes in trees: a renderer with a check box, toggle on mouse press in a
  `MouseListener` (with the click inside the check box's bounds), keep tri-state for
  parents in your own model.

## Combo boxes

- `JComboBox` with many items: `setPrototypeDisplayValue` to avoid measuring all.
- An editable combo box's text is in `getEditor().getItem()`, not `getSelectedItem()`,
  until the edit is committed.
