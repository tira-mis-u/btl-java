# Threading

Swing has one thread for everything visible: the Event Dispatch Thread (EDT, named
`AWT-EventQueue-0`). It delivers input, runs listeners, lays out and paints. Two rules follow:

- **Only the EDT touches Swing objects.** Components, their models (`TableModel`,
  `ListModel`, `TreeModel`, `Document`, `ButtonModel`, selection models), `UIManager`
  defaults and look-and-feel changes.
- **The EDT never waits.** While it waits, nothing repaints, no click is handled and the OS
  may mark the window "Not responding".

## What goes wrong, and how it shows

| Symptom | Usual cause |
|---|---|
| Window freezes, white or "Not responding" | I/O, `sleep`, `join`, a lock, `Future.get`, `Process.waitFor` or a network call on the EDT |
| Freezes only for some users (office, VPN, cloud drive) | "Fast" file calls on a network or cloud folder: `exists`, `isDirectory`, `size`, `list`, `getCanonicalPath`, `JFileChooser` opening on a dead share, `InetAddress` lookups |
| Random `ArrayIndexOutOfBoundsException` in `BasicTableUI`/`BasicListUI`, `NullPointerException` deep in painting | A model changed off the EDT while the EDT painted it |
| Text half-updated, rows duplicated, selection on the wrong row | Same: a model or document changed off the EDT |
| UI lags more the more data arrives | `invokeLater` per item: the queue holds a million small tasks |
| Deadlock on start or on close | `invokeAndWait` from a thread holding a lock the EDT needs, or from the EDT itself (that one throws `Error: Cannot call invokeAndWait from the event dispatcher thread`) |
| Exceptions disappear | `SwingWorker.done()` never calls `get()`; an executor's `Future` is never read |

## Starting up

```java
public static void main(String[] args) {
    // 1. System properties that AWT reads once, before any AWT/Swing class loads
    System.setProperty("apple.laf.useScreenMenuBar", "true");
    System.setProperty("apple.awt.application.name", "MyApp");

    // 2. Slow non-UI work can start here, on this thread or a worker
    Settings settings = Settings.load();

    // 3. Everything Swing on the EDT, including the look and feel
    SwingUtilities.invokeLater(() -> {
        FlatLightLaf.setup();          // or UIManager.setLookAndFeel(...)
        MainWindow w = new MainWindow(settings);
        w.setVisible(true);
    });
}
```

Show the window first, then load. A window that appears in 300 ms with "Loading…" feels
faster than one that appears in 2 s complete.

## Running work in the background

### SwingWorker (built in)

```java
new SwingWorker<Report, Integer>() {
    @Override
    protected Report doInBackground() throws Exception {      // worker thread
        Report r = new Report();
        for (int i = 0; i < files.size(); i++) {
            if (isCancelled()) {
                return null;
            }
            r.add(parse(files.get(i)));
            setProgress(100 * (i + 1) / files.size());         // coalesced for you
        }
        return r;
    }

    @Override
    protected void done() {                                    // EDT
        if (isCancelled()) {
            return;
        }
        try {
            show(get());
        } catch (ExecutionException e) {
            showError(e.getCause());                           // otherwise lost
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}.execute();
```

Know its limits:

- `execute()` runs on a shared pool of at most **10 threads**. Ten long-running workers
  (a file tail, a socket reader) block every later worker in the app. Long-lived loops get
  their own thread or executor.
- `publish`/`process` merges chunks, but `process` still gets every published item in a
  list. Publishing one item per line of a 10 GB file still allocates a list of millions.
  Publish batches, or publish nothing and post a coalesced "refresh" (below).
- `cancel(true)` interrupts the thread. Code that ignores interrupts (most blocking I/O
  on `java.io`) keeps going: check `isCancelled()` in loops too.

### Your own executor

For apps with many kinds of background work, one executor (or a few, by kind) and
`invokeLater` for results is often clearer than many SwingWorkers:

```java
static final ExecutorService IO = Executors.newFixedThreadPool(4, r -> {
    Thread t = new Thread(r, "app-io");
    t.setDaemon(true);             // doesn't keep the app alive after the last window
    return t;
});

void open(Path file) {                              // EDT
    status.setText("Opening " + file.getFileName() + "…");
    IO.submit(() -> {
        try {
            Doc doc = Doc.read(file);              // worker
            SwingUtilities.invokeLater(() -> showDoc(doc));
        } catch (IOException e) {
            SwingUtilities.invokeLater(() -> showError(file, e));
        }
    });
}
```

Catch everything in the task (or wrap it): an exception inside a submitted `Runnable` is
stored in a `Future` nobody reads and vanishes.

On Java 21, virtual threads (`Executors.newVirtualThreadPerTaskExecutor()`) suit many
blocking I/O tasks. The rules for the EDT don't change.

### Stale results

The user opens file A, then quickly file B. A's result arrives last and overwrites B.
Give each request a generation number and drop old answers:

```java
private int generation;                               // EDT only

void search(String q) {
    int mine = ++generation;
    IO.submit(() -> {
        List<Hit> hits = engine.find(q);
        SwingUtilities.invokeLater(() -> {
            if (mine == generation) {                 // still the latest request
                results.show(hits);
            }
        });
    });
}
```

## Floods of updates: coalesce

A worker reading a growing file, a socket or a long search produces updates far faster
than a screen refreshes (60 Hz). Keep the state in thread-safe fields and post at most one
pending refresh, which reads the latest state:

```java
private final AtomicLong linesRead = new AtomicLong();
private final Coalescer refresh = new Coalescer(() -> {      // examples/Coalescer.java
    status.setText(String.format("%,d lines", linesRead.get()));
    table.rowsAdded();                                       // one model event for many rows
});

// worker, per line:
linesRead.incrementAndGet();
refresh.request();
```

For a steady stream, a `javax.swing.Timer` that polls the state every 100–250 ms is also
fine, and caps the repaint rate. (`javax.swing.Timer` runs on the EDT; `java.util.Timer`
does not.)

## Sharing data between a worker and the EDT

- Hand over **immutable** results (records, `List.copyOf`, arrays nobody writes later).
- A field written by one thread and read by another must be `volatile`, atomic, or
  guarded by a lock. Comment which thread writes it.
- Never let the EDT wait on a lock that a worker holds during I/O. If the EDT must read
  shared state, copy a snapshot under a short lock, or publish immutable snapshots
  through a `volatile` field (readers never block).
- Listeners that a library calls on its own thread (file watchers, HTTP clients, JMX, SSH,
  message buses) must hand off: `SwingUtilities.invokeLater(() -> ...)`. Document on the
  listener interface which thread calls it.

## Modal dialogs and the EDT

`dialog.setVisible(true)` on a modal dialog *blocks the caller* but keeps the EDT pumping
events (it runs a nested event loop). Code after it runs once the dialog closes. So:

- Don't open a modal dialog from a background thread, and don't call
  `invokeAndWait(() -> dialog.setVisible(true))` while holding locks.
- To ask the user from a worker, post the question with `invokeLater` and wait on a
  `CompletableFuture` *in the worker* (never on the EDT):

```java
CompletableFuture<Boolean> answer = new CompletableFuture<>();
SwingUtilities.invokeLater(() -> answer.complete(
        JOptionPane.showConfirmDialog(window, "Overwrite?", "Save", YES_NO_OPTION) == YES_OPTION));
boolean ok = answer.get();          // worker thread waits, EDT is free
```

- Nested event loops mean listeners can run *during* `setVisible(true)`. State the
  caller set up before showing the dialog can change underneath it.

## Finding violations and stalls

- **Off-EDT changes:** install `examples/EdtViolationChecker.java` in debug runs and
  tests. It reports components repainted or revalidated from another thread, with the
  stack.
- **Stalls:** `examples/EdtWatchdog.java` posts a tiny task every 20 ms and records the
  EDT's stack whenever one waits too long. In a test, assert the worst wait stays under
  a limit while the slow operation runs (see `testing.md`).
- **In the field:** take a thread dump while frozen (`jcmd <pid> Thread.print`, or
  `jstack <pid>`) and read the `AWT-EventQueue-0` stack. The frame below the Swing
  frames is the culprit.
- **Assertions in code:** in methods that must run on the EDT,
  `assert SwingUtilities.isEventDispatchThread();` costs nothing in production and
  catches mistakes in tests run with `-ea`.

## Shutting down

- Daemon threads for background work, so they don't keep the JVM alive.
- `JFrame.setDefaultCloseOperation(DO_NOTHING_ON_CLOSE)` plus a `WindowListener` when you
  must ask "Save changes?" or save state. Save, then `dispose()` (and `System.exit(0)` if
  something else may keep the JVM up).
- AWT keeps the JVM alive while any window is displayable. A hidden but not disposed
  window, or a `javax.swing.Timer` still running, keeps the app running with no window.
