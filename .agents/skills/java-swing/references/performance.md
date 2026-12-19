# Performance

A Swing app feels slow for three reasons: the EDT is busy (frozen or laggy input), painting
is slow (stuttering scroll), or the app does work it doesn't need (slow start, slow
open). Measure which before changing code.

## Find the cause

1. **Freeze or lag:** take thread dumps while it happens (`jcmd <pid> Thread.print`, or
   `jstack`) and read `AWT-EventQueue-0`. Or run with `EdtWatchdog` (examples) and look
   at the recorded stacks. See `threading.md`.
2. **Slow painting:** time `paintComponent` (log when over 8 ms), or record with Java
   Flight Recorder: `-XX:StartFlightRecording=duration=60s,filename=app.jfr`, then look
   at the EDT's method samples in JDK Mission Control.
3. **Slow operations:** time each phase (read, parse, index, first screen) with
   `System.nanoTime()` and print them in a debug mode or a "stats" panel. Users can then
   send you numbers.
4. **Memory:** `jcmd <pid> GC.class_histogram` for what fills the heap; a heap dump for why.

## Paint fast

- Paint only the clip and only visible items (rows, columns, chart points).
- Nothing in paint that grows with the data: no loops over all rows, no sorting, no
  string splitting of whole rows, no regex compile.
- Cache what is expensive and stable (row colors, layout of a row, text measurements) in
  small caches keyed by row, cleared when the data changes.
- Fewer, bigger primitives: draw a run of same-colored text in one call; aggregate chart
  points per pixel column.
- Avoid `Graphics2D.setComposite`/translucency over large areas and complex `Shape` clips
  in hot paths; avoid antialiasing on axis-aligned rectangles.
- Don't create `Font`s or `BasicStroke`s per paint call in hot loops; keep them in fields
  (they're immutable). Colors read from `UIManager` are cheap.

## Do less on the EDT

- Coalesce updates (`examples/Coalescer.java`): one model event per screen refresh, not
  per item.
- Fire precise model events: rows inserted, not "everything changed".
- Debounce search-as-you-type (200–300 ms) and run the search in the background.
- Lists and trees: fixed cell sizes (`setFixedCellHeight`, `setPrototypeCellValue`,
  `setLargeModel`) so Swing doesn't measure every item.
- Don't call `revalidate()` in loops: change everything, then revalidate once.
- Avoid deep component trees for repeated items (a panel per row × 10,000 rows): use a
  renderer-based list or a custom painted view.

## Work in the background, fast

- Read files with large buffers or memory mapping; scan bytes, decode only what's shown.
- Split big jobs into chunks for all cores, publish results in order.
- Keep data compact: primitive arrays, offsets instead of strings, columnar layouts for
  tables.
- Avoid quadratic hidden costs: `List.contains`/`indexOf` in loops (use a `Set`/`Map`),
  `String +=` in loops (use `StringBuilder`), `removeAll` on lists.

## Start fast

- Show the window first, then load content (see `desktop-integration.md`).
- Look at class loading and static init with `-Xlog:class+load` or a JFR recording of the
  first seconds.
- AppCDS archives for faster JVM start in the packaged app.

## JVM options for desktop apps

- G1 (the default) is a good choice. ZGC/Shenandoah have lower pauses for very large heaps.
- Set `-Xmx` according to the data you support (e.g. a percentage with
  `-XX:MaxRAMPercentage=50`), and handle `OutOfMemoryError` in big operations by stopping
  that operation and telling the user, rather than letting the app die.
- `-Dsun.java2d.metal=true` is the default on recent macOS JDKs; on Windows Direct3D is
  used by default. If a user reports drawing glitches, `-Dsun.java2d.d3d=false` is a
  known workaround on some Windows GPUs/drivers.

## Set budgets and keep them

- Paint: under 8 ms for the largest supported data.
- Input to visible response: under 100 ms.
- First window: under 1–2 s.
- Put the important numbers in an automated test (open a 1 GB file: first lines under
  X s; scroll paint under Y ms) so regressions show up in CI, with generous limits for slow
  machines.
