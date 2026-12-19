# Big data in Swing

Swing's standard views assume data that fits comfortably in memory and on a pixel
canvas. Past a point they get slow, then wrong. Plan for size first.

## Where the standard components stop

| Size | `JTable` / `JList` with a default model |
|---|---|
| ≤ 100k rows | Fine. Use them. |
| 100k – 10M rows | Fine with a custom `AbstractTableModel` over compact data (not `DefaultTableModel`). Variable row heights and `TableRowSorter` get slow. |
| > 10M rows | Sorting, filtering and selection need your own indexes. Keep an index of what to show, not copies of rows. |
| ~100M+ rows | The component's height in pixels (`rows × rowHeight`) passes `Integer.MAX_VALUE`; scrolling breaks. Use a virtual view whose scroll bar counts rows (`examples/VirtualRowView.java`). |

Text components have their own limits: `JTextArea`/`JTextPane` with tens of MB of text, or
lines of hundreds of thousands of characters, get slow to lay out, search and highlight.
Show big text through a virtual row view and load only what is visible.

## Models: store compactly, compute lazily

- **Avoid `DefaultTableModel`.** It stores `Vector<Vector<Object>>`: an object per cell,
  synchronized, and slow to fire events. Write an `AbstractTableModel` over your own
  arrays or columnar data.
- **Store numbers and offsets, not strings.** A log viewer can keep the byte offset of
  every 64th line (about 12 MB for 100M lines) and read lines on demand, instead of
  holding 100M `String`s (tens of GB).
- **Cache the visible window.** `getValueAt` is called for every visible cell on every
  repaint. Make it O(1) from memory; if a row must be read from disk, see "Painting must
  never wait" below.
- **Fire the smallest event.** `fireTableRowsInserted(first, last)` for appended rows.
  `fireTableDataChanged()` drops the selection and makes everything repaint;
  `fireTableStructureChanged()` also rebuilds the columns (losing widths and order) when
  `autoCreateColumnsFromModel` is on. Coalesce appends from a worker into one event per
  refresh (see `threading.md`).

## Sorting and filtering big tables

`TableRowSorter` sorts the whole model in memory on each change and calls
`getValueAt` for every row and every sort key. For millions of rows:

- Sort or filter in the background into an `int[]` (or `long[]`) of model rows, and give
  the table a model that reads through that array. Swap the array in on the EDT, then
  fire `fireTableDataChanged()` once.
- For text filters over huge data, search the raw data (bytes, columns) with a fast
  method, and keep the matching row numbers sorted. Combining several filters is then a
  linear merge of sorted lists.
- Keep showing the old result while the new one is built, with a small "Filtering…"
  indicator. Replacing the table with a spinner on every keystroke feels broken.

## Painting must never wait

`paintComponent` runs on the EDT, many times a second while scrolling. If it reads a disk,
especially a network drive, the window stutters or freezes.

Pattern:
1. The data source has a *non-blocking* read (`textIfLoaded(row)` returns null if
   the row isn't in memory).
2. Paint shows a placeholder for missing rows (a faint bar of about a line's length
   works well) and asks the source to load the visible range in the background.
3. The loader calls a coalesced `repaint()` when done.

`examples/VirtualRowView.java` shows the whole loop and `tests/SelfTest.java` proves it
paints 500M rows without waiting for a slow source.

## A virtual view of your own

When rows reach hundreds of millions, or a row's height depends on wrapping, write a view
that doesn't put a giant component in a `JScrollPane`:

- A `JScrollBar` whose model is in **rows** (`setValues(topRow, visibleRows, 0, rowCount)`),
  next to a canvas the size of the window.
- The canvas paints rows `topRow … topRow + visibleRows`. Its cost follows the window size,
  not the data.
- Mouse wheel, keys and dragging move `topRow`. Hit testing maps `y / rowHeight + topRow`.
- With wrapped lines, keep the scroll position as "row + segment within the row" and lay
  out only the visible rows into segments. Don't compute the total height in pixels.
- Past 2^31 rows, scale: scroll bar units = row / factor.

What you lose: built-in selection, keyboard handling, accessibility and renderers. Add the
ones you need; selection as (anchor row, lead row) ranges is usually enough.

## Wide tables (thousands of columns)

- Paint only the columns in view: find the first visible column by binary search over
  column x positions, stop at the right edge of the clip. One app went from 115 ms to
  8 ms a paint on a 6,000-column table this way.
- Don't compute per-row things (colors, regex matches) per repaint over the whole row:
  remember them per row in a small cache keyed by row.
- Dedupe column names with a `Set`, not `List.contains` (quadratic at thousands).
- `JTable` with thousands of `TableColumn`s is slow to create and lay out. Consider a
  frozen first column plus a virtual grid.

## Overview bars and minimaps

A bar beside the scroll bar showing where errors or search hits are: map each pixel row
of the bar to a range of data rows, and for each pixel row binary-search the sorted hit
list for any hit in that range. Painting costs O(bar height × log hits): the same for 10
hits or 10 million.

```java
for (int py = 0; py < barHeight; py++) {
    long from = py * rowCount / barHeight;
    long to = (py + 1) * rowCount / barHeight;
    int i = Arrays.binarySearch(hits, 0, hitCount, from);   // sorted long[]
    if (i < 0) i = -i - 1;
    if (i < hitCount && hits[i] < to) {
        g.fillRect(0, py, barWidth, 1);
    }
}
```

## Long work on large data

- Split files into chunks and process them in parallel, then publish results *in order*
  so the beginning can be shown while the rest is still being read.
- Report progress with a coalesced update, and let the user cancel. Keep partial results
  visible.
- Prefer byte-level scanning over decoding everything to `String`: decode only what is
  shown or matched.
- Keep growth in mind: logs and tables can grow while open. Index what exists, then
  follow the end.

## Measure

- Time `paintComponent`: wrap the body in `System.nanoTime()` while developing, or record
  with Java Flight Recorder (`-XX:StartFlightRecording`) and look at the EDT's samples.
- A smooth scroll needs paint well under 16 ms. Aim for a few ms on the largest data you
  support.
- Build a stress data generator (10 GB file, 300M short lines, one 200 MB line, 6,000
  columns) and run it before a release. Bugs at size don't show up on test files.
