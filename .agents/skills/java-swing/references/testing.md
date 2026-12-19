# Testing Swing apps

Three layers, from cheapest to most realistic. Use all three.

| Layer | What | Needs a display? |
|---|---|---|
| Unit | Logic in plain classes: parsing, filtering, models, wording, formatting | No |
| Component | One component or panel built and painted into an image: layout, renderers, painting at scales, empty states | No (headless) |
| Visual / end-to-end | The real window: open a file, click, type, wait for results, take screenshots | Yes (a desktop, or `xvfb` on Linux) |

## Make code testable

- Logic goes in classes without Swing (`TaskStore`, `SearchQuery`, `Formula`). The
  component only wires them up. These classes get most of the tests.
- Build a window's content as a panel (`Shell`) that the `JFrame` just holds. Tests and
  screenshots create the panel without a window.
- Expose small package-private hooks named for tests (`showsEmptyStateForTest()`,
  `lastDialogForTest()`) rather than digging through the component tree by index.
- Keep user state out: a system property for the `Preferences` node
  (`Preferences.userRoot().node(System.getProperty("app.prefs", "/myapp"))`), another
  for the app's home folder, another to switch off update checks and network calls.
  Set them in the build for every test task. Tests must never read or change the
  developer's real settings, recent files or folders.

## Running on the EDT from a test

Tests run on the JUnit thread. Every touch of a component goes through the EDT, with
exceptions passed back (`examples/OnEdt.java`):

```java
Shell shell = OnEdt.call(() -> new Shell(store, () -> { }));
OnEdt.run(() -> shell.show(View.TODAY));
assertEquals("Today", OnEdt.call(() -> shell.titleForTest()));
```

## Wait, don't sleep

Anything a background thread does finishes "some time later". `Thread.sleep(500)` then
assert is flaky on slow CI machines and slow everywhere else. Poll with a timeout and a
message that says what was expected:

```java
OnEdt.waitFor(() -> tab.document().lineCount() == expected, Duration.ofSeconds(30),
        "all " + expected + " lines indexed");
```

- Give CI generous timeouts (10–60 s), since a wait that succeeds returns early anyway.
- After the condition holds, `OnEdt.settle()` lets queued repaints and coalesced updates
  run before you screenshot or check painted state.
- Wait for *the thing you'll assert on*, not a proxy: wait for the results table to have
  rows, not for "the search thread ended".

## Painting tests without a display

Lightweight components can be created and painted headless
(`-Djava.awt.headless=true`); windows can't.

```java
BufferedImage img = Snapshot.render(panel, 800, 600, 1.25);    // examples/Snapshot.java
```

**The displayable trap:** a container only lays out its children (`validate`) once it is
*displayable*: in a window, or after `addNotify()`. Laying out by hand with `doLayout()`
works for the tree you walk, but list/table/tree renderers that are panels lay out during
painting, and silently stay empty. `Snapshot.render` calls `addNotify()` on a parentless
component for this reason. If rows render blank in a headless test, this is why.

Useful checks on images:
- Text stays on its grid at 1.25/1.5/1.75/2 (`tests/SelfTest.java`, `gridText`).
- Dark theme is dark: average luminance well below the light one.
- An element is where it should be: sample pixels in its bounds for its color.
- Nothing is painted outside the clip, or past the component's edge.

Don't compare whole screenshots pixel by pixel across platforms: fonts and antialiasing
differ between macOS, Windows and Linux. Compare on one pinned platform, or check
properties as above.

## Visual tests with the real window

- Mark them (`@Tag("visual")`) and give them their own Gradle task, with
  `java.awt.headless=false` and the isolation properties.
- One window per test class (`@TestInstance(PER_CLASS)`, create in `@BeforeAll`), tests
  ordered (`@TestMethodOrder(OrderAnnotation.class)`) when they build on each other.
  Close dialogs and tabs a test opened at its end, so the next test starts clean.
- Drive the app through its own methods on the EDT (`frame.openFile(path)`) rather than
  synthesizing mouse clicks with `java.awt.Robot`: faster, less flaky, no OS permissions.
  Use `Robot` only for what must go through real input (drag and drop, focus
  behavior), and expect it to need extra permissions on macOS (Accessibility).
- Check what is shown against an independent, simple implementation (a slow, obvious
  reader of the same file), not against the same code under test.
- Save screenshots from the tests (`printAll` into an image; no screen-capture permission
  needed) and keep them as CI artifacts. When a test fails on CI, the screenshot usually
  shows why.
- Test with real data at size: generate a 1 GB log, a 6,000-column table, a 200 MB single
  line. Many Swing bugs only appear at size.

## Responsiveness tests

Prove the window stays responsive while slow things happen:

```java
App.simulateSlowDisk(Duration.ofMillis(200));   // your own test hook: every read is slow
try (EdtWatchdog w = EdtWatchdog.start(250, "com.acme")) {
    OnEdt.run(() -> frame.openFile(bigFile));
    OnEdt.waitFor(() -> frame.currentTab().isLoaded(), Duration.ofSeconds(60), "the file");
    assertTrue(w.stalls().isEmpty(), "the window froze:" + w.stalls());
}
```

The watchdog reports the EDT's stack at each stall, so a failure names the line that
blocked.

Pair it with `examples/EdtViolationChecker.java` installed for the whole visual suite:
fail the suite if any component was changed off the EDT.

## CI

Linux runners have no display; give them a virtual one, and fonts:

```yaml
- name: Visual tests (Linux)
  run: |
    sudo apt-get update -q && sudo apt-get install -yq xvfb fonts-dejavu fonts-noto-cjk
    xvfb-run -a -s "-screen 0 1600x1000x24" ./gradlew visualTest
- name: Visual tests (Windows)          # GitHub's Windows runners have a desktop
  run: ./gradlew visualTest
```

- Without fonts, text renders as boxes and widths are wrong.
- Pick a screen size at least as big as the window your tests create.
- Upload test reports and screenshots as artifacts, `if: always()`.
- macOS runners can show windows too, but are slower and costlier; run visual tests on
  Linux and Windows, unit and headless component tests everywhere.

## Testing at other scales and themes

- `-Dsun.java2d.uiScale=1.5` for a visual test run at 150%.
- Run the screenshot test for both light and dark, and look at both.
- Run with a bigger default font (FlatLaf: `-Dflatlaf.uiScale=1.25`, or change
  `defaultFont`) to catch clipped labels and fixed sizes.

## Testing the packaged app

The app from `jpackage` isn't the app from the IDE: different launcher, different JVM
options, a smaller runtime (jlink), different working directory, file associations. Bugs
there (a missing module, a launcher that starts a second process, a path that doesn't
exist) don't show in unit tests.

- In CI, build the installer, install it, start it with test settings, check it opens a
  file and exits cleanly, then uninstall and check it's gone.
- Read the installed launcher's configuration (`app/<Name>.cfg` on Windows) to add test
  properties (`-Dapp.prefs=…`) in CI.
- Check the runtime has the modules you need: `java.desktop`, `java.prefs`,
  `jdk.crypto.ec` (TLS, on JDK 21 and older), `jdk.charsets` (non-UTF-8 files), `jdk.localedata` (dates in other
  languages), `jdk.accessibility` (screen readers on Windows), `jdk.management.agent`/
  `jdk.attach` if the app uses them.
