# Desktop integration and packaging

## macOS

Set these before any AWT class loads (first lines of `main`):

```java
System.setProperty("apple.laf.useScreenMenuBar", "true");          // menu bar at the top of the screen
System.setProperty("apple.awt.application.name", "MyApp");         // name in the app menu
System.setProperty("apple.awt.application.appearance", "system");  // title bar follows light/dark
```

- **Files opened from Finder** (double-click, drag onto the Dock icon, "Open With") arrive
  through `Desktop.getDesktop().setOpenFileHandler(...)`, not as `main` arguments. Install
  the handler early in `main`; events can arrive before the window exists, so queue
  them until it does.
- **About and Settings** belong in the app menu: `Desktop.setAboutHandler`,
  `setPreferencesHandler` (⌘,). Don't duplicate them in File or Help on macOS.
- **Quit:** `Desktop.setQuitHandler` to ask about unsaved work; call
  `response.performQuit()` or `cancelQuit()`.
- **Dock icon** when running from a jar: `Taskbar.getTaskbar().setIconImage(image)`. The
  packaged app takes it from the bundle's `.icns`.
- **Unified title bar:** `rootPane.putClientProperty("apple.awt.fullWindowContent", true)`
  and `"apple.awt.transparentTitleBar", true`; then keep ~70 px clear at the top left
  for the window buttons (FlatLaf has a client property to add that space to a toolbar).
- **Shortcuts:** ⌘ via `getMenuShortcutKeyMaskEx()`; ⌘Q, ⌘W, ⌘, and ⌘H behave as macOS
  users expect.
- **Gatekeeper:** unsigned apps downloaded from the web are blocked. Sign and notarize
  (jpackage `--mac-sign` with a Developer ID, then `notarytool`), or tell users how to
  open an unsigned app.

## Windows

- **HiDPI:** Java is per-monitor DPI aware; test at 125%, 150% and 175% (see
  `painting-and-hidpi.md`).
- **Title bar:** FlatLaf can draw a title bar matching the theme with the menu bar inside
  it (`JFrame.setDefaultLookAndFeelDecorated(true)` before creating frames, or FlatLaf's
  native window decorations on Windows 10/11).
- **Taskbar:** `Taskbar.getTaskbar().setWindowProgressValue(window, percent)` shows
  progress on the taskbar button; `requestWindowUserAttention` flashes it.
- **File associations** come from the installer (jpackage `--file-associations`), and so
  do context-menu entries (registry keys under `HKCU\Software\Classes`). Explorer starts
  one process per selected file for a context-menu command: make the app single-instance
  (below).
- **Launcher processes:** a jpackage launcher may show as a parent process with the
  app's JVM as its child, so one running app can appear as two processes with the same
  name. Count apps by parent/child, not by name, when testing.
- **Paths:** never assume `/`; use `Path`. Network paths (`\\server\share`) and long
  paths exist. Users' folders may be redirected to OneDrive (slow, and "files on demand").
- **SmartScreen:** unsigned installers show a warning. Sign with a code-signing
  certificate, or document the "More info → Run anyway" step.

## Linux

- Fonts and scaling vary most: test GNOME and KDE at 100% and 200% (`GDK_SCALE=2`), and
  install a decent font set.
- A `.desktop` file gives the menu entry, icon and file associations (jpackage
  `--linux-shortcut`, `--file-associations`).
- The window's class (shown in docks and used by `StartupWMClass`) comes from the main
  class name; check it with `xprop WM_CLASS` and match the `.desktop` file to it.
- Wayland: Java's AWT runs through XWayland by default. Things that depend on global
  screen coordinates (window positions, `Robot`) can behave differently from X11.

## One window for the whole app (single instance)

A second launch (double-clicked file, "Open with", a multi-file selection in Explorer
starting one process per file) should hand its files to the running window and exit.

Needs three parts, see `examples/SingleInstance.java` (with a test of 6 simultaneous
launches):

1. A **file lock** decides who becomes the window. Without it, launches started at the
   same moment all find nobody listening and all open windows.
2. A **loopback socket** carries the files; its port and a random secret are in a file
   only the user can read. Requests without the secret are ignored.
3. Losers of the lock **retry handing over** until the winner listens.

The launch that handed over must `System.exit(0)` right away. Bring the window forward
when files arrive (`toFront()`, and `Taskbar.requestUserAttention` if the OS won't let
you take focus).

When several files arrive in separate launches but belong together (a "Compare" of two
selected files), collect them for a moment (1–2 s of quiet) before acting.

## Packaging with jpackage

```bash
jpackage --type app-image --name MyApp --app-version 1.2.0 \
  --input build/libs --main-jar myapp.jar --main-class com.acme.App \
  --java-options "-XX:+UseG1GC -Dfile.encoding=UTF-8" \
  --icon packaging/myapp.icns \
  --add-modules java.desktop,java.prefs,java.logging,jdk.charsets,jdk.localedata,jdk.accessibility
```

- Build each platform's installer on that platform (CI matrix: macOS arm64 and x64,
  Windows x64 and arm64, Linux x64 and arm64). jpackage doesn't cross-compile.
- Types: `dmg`/`pkg` on macOS, `msi`/`exe` on Windows (needs the WiX toolset), `deb`/`rpm`
  on Linux; or `app-image` zipped for a portable version.
- Windows: `--win-per-user-install` (no admin), `--win-menu`, `--win-shortcut`, a fixed
  `--win-upgrade-uuid` so new versions upgrade the old one.
- `--file-associations` takes a properties file per type (`extension`, `mime-type`,
  `description`, `icon`).
- A smaller runtime: `jlink` with only the modules you need (find them with
  `jdeps --print-module-deps`), but check the list above: TLS, charsets and locales are
  loaded by name and `jdeps` doesn't see them.
- Use the platform's trust store for TLS in office networks with inspecting proxies:
  `-Djavax.net.ssl.trustStoreType=Windows-ROOT` on Windows,
  `-Djavax.net.ssl.trustStoreType=KeychainStore` on macOS, or merge them in code.
- Test the installed app in CI (see `testing.md`).

## Startup time

- Show the window fast: build only what the first screen needs, load the rest after it's
  visible.
- A splash screen (`-splash:image.png` in `--java-options`) shows instantly while the JVM
  starts. Close it (`SplashScreen.getSplashScreen().close()`) when the window shows.
- Class Data Sharing (AppCDS, `-XX:SharedArchiveFile` / `-XX:+AutoCreateSharedArchive` on
  JDK 19+) cuts startup noticeably for larger apps.
- Avoid heavy static initializers and setting the look and feel twice.

## Settings and files

- Small settings: `java.util.prefs.Preferences` (registry on Windows, plist on macOS,
  files on Linux). Keep the node name configurable for tests.
- Larger data: the platform's app-data folder (`%LOCALAPPDATA%\MyApp`,
  `~/Library/Application Support/MyApp`, `$XDG_DATA_HOME/myapp` or `~/.local/share/myapp`).
- Write files atomically (write a temp file, then `Files.move(…, ATOMIC_MOVE)`), so a
  crash or power loss doesn't leave half a settings file.
- Remember window bounds per screen setup; check saved bounds still fit on a connected
  screen before using them.

## Updates and errors

- Check for updates in the background, at most daily, with an opt-out, and never block
  startup on it.
- Catch uncaught exceptions (`Thread.setDefaultUncaughtExceptionHandler`) and EDT
  exceptions, log them to a file, and show a small, non-modal "Something went wrong" with
  a way to copy the details. Don't let a stack trace pop up in a modal dialog for every
  repaint failure (rate-limit).
