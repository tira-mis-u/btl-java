# Desktop app starter

A small Swing app that already looks and behaves like a current desktop app. Copy this
folder, rename the package and the app, replace the task list with your own content.

![Light](docs/main-light.png)
![Dark](docs/main-dark.png)

What's in it:

- FlatLaf (macOS-style light and dark themes), one accent color, one corner radius
- Sidebar with places and counts, header with a large title and one primary action,
  content, quiet status bar
- A list with a custom renderer: rounded selection, muted secondary text, tag chips,
  overdue dates in a red that reads in both themes
- Empty states for every view and for a search with no results
- Settings that apply immediately; dark mode in View and Settings, remembered
- Platform shortcuts (⌘ on macOS, Ctrl elsewhere) shown in tooltips; About and Settings
  in the macOS app menu
- Window size and position remembered and checked against the connected screens
- Settings kept apart for development and tests (`-Dapp.prefs=...`)
- Icons drawn in code, one style, sharp at any scale, following the theme
- A screenshot test that renders the UI in light and dark, 1x and 2x, empty and narrow

```bash
./gradlew run          # start the app
./gradlew snapshots    # render the UI into build/snapshots, then open the PNGs
./gradlew test         # tests, including the screenshots
```

| File | Role |
|---|---|
| `App.java` | Platform properties, look and feel, the window, macOS handlers |
| `Theme.java` | Accent, spacing scale, surfaces, styles that follow the theme |
| `MainWindow.java` | Menus and shortcuts, window bounds |
| `Shell.java` | The window's content as a plain panel (sidebar, header, list, empty states, status) |
| `TaskStore.java` | Data and views, no Swing |
| `Icons.java` | Line icons drawn in code |
| `SettingsDialog.java` | Settings: headings and space, no boxes |
| `SnapshotTest.java` | Screenshots and checks of what they show |
