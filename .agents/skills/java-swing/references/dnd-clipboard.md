# Drag and drop, clipboard

## Dropping files onto the app

Use a `TransferHandler`, not the low-level `DropTarget` API:

```java
final class FileDrop extends TransferHandler {
    private final Consumer<List<Path>> open;

    FileDrop(Consumer<List<Path>> open) {
        this.open = open;
    }

    @Override
    public boolean canImport(TransferSupport s) {
        return s.isDataFlavorSupported(DataFlavor.javaFileListFlavor) || s.isDataFlavorSupported(URI_LIST);
    }

    @Override
    public boolean importData(TransferSupport s) {
        try {
            List<Path> paths = new ArrayList<>();
            if (s.isDataFlavorSupported(DataFlavor.javaFileListFlavor)) {
                for (Object f : (List<?>) s.getTransferable().getTransferData(DataFlavor.javaFileListFlavor)) {
                    paths.add(((File) f).toPath());
                }
            } else {
                // some Linux file managers offer only text/uri-list
                String uris = (String) s.getTransferable().getTransferData(URI_LIST);
                for (String line : uris.split("\r?\n")) {
                    if (line.startsWith("file:")) {
                        paths.add(Path.of(URI.create(line.strip())));
                    }
                }
            }
            open.accept(paths);           // on the EDT: start the real work in the background
            return true;
        } catch (UnsupportedFlavorException | IOException | IllegalArgumentException e) {
            return false;
        }
    }

    private static final DataFlavor URI_LIST = flavor("text/uri-list;class=java.lang.String");

    private static DataFlavor flavor(String mime) {
        try {
            return new DataFlavor(mime);
        } catch (ClassNotFoundException e) {
            throw new IllegalStateException(e);
        }
    }
}

window.getRootPane().setTransferHandler(new FileDrop(this::open));
```

- Set it on the root pane so a drop anywhere in the window works, and on components
  that have their own handler (text fields, tables), or those swallow the drop.
- Show where a drop will land: highlight the target while dragging over it (override
  `canImport` to set a flag and repaint; clear it on `exportDone`/drag exit), or a
  translucent overlay with "Drop to open".
- Test drops without a display by calling `importData` with a `TransferSupport` built from
  a component and a `Transferable` (headless-safe).

## Dragging within the app

- For lists, tables and trees: `setDragEnabled(true)`, `setDropMode(DropMode.INSERT_ROWS)`,
  and a `TransferHandler` that exports the selected items (`createTransferable`,
  `getSourceActions` = MOVE) and inserts them in `importData` using
  `((JTable.DropLocation) s.getDropLocation()).getRow()`.
- For your own objects, a `DataFlavor` with `DataFlavor.javaJVMLocalObjectMimeType` and
  your class, so they don't go through serialization.
- Moving: remove the originals in `exportDone(…, MOVE)`, after the import succeeded.

## Clipboard

```java
// copy
Toolkit.getDefaultToolkit().getSystemClipboard().setContents(new StringSelection(text), null);

// paste (text)
Clipboard cb = Toolkit.getDefaultToolkit().getSystemClipboard();
if (cb.isDataFlavorAvailable(DataFlavor.stringFlavor)) {
    String s = (String) cb.getData(DataFlavor.stringFlavor);
}
```

- Copy rich and plain together when it helps (an HTML table and tab-separated text): a
  `Transferable` offering both `text/html` and `stringFlavor`. Spreadsheets paste tables
  from tab-separated text.
- Big copies (millions of lines): build the text in the background, then put it on the
  clipboard on the EDT, with progress if it takes long. Or offer "Save to file" instead.
- The clipboard can be busy (another app holds it): `setContents` and `getData` can throw
  `IllegalStateException`. Retry briefly, then tell the user.
- Copying from tables: override the table's `TransferHandler.createTransferable` so
  Ctrl/Cmd+C copies what users expect (visible columns, a header row, the full cell text
  rather than a truncated rendering).
- Respect selection: copy only what's selected; with nothing selected, disable Copy.
