# Design: making a Swing app look and feel good

A Swing app built with defaults looks like 2005: grey Metal panels, boxes with titled
borders around everything, a row of identical buttons, a `JOptionPane` for every message.
Nothing in Swing stops you from building something that looks like a current desktop
app, but nothing pushes you there either. This guide is the push.

**You can't see your window. Look at it anyway:** render it to PNG
(`examples/Snapshot.java`) in light and dark, at 1x and 2x, and open the images. Review
them against the checklist at the end before calling UI work done. Most of what follows
is invisible in code and obvious in a screenshot.

## Start from a good base

1. **FlatLaf, not Metal or the system look.** `FlatLightLaf`/`FlatDarkLaf` (or the
   `FlatMac…` variants for a macOS-like look). It fixes most of the dated look by itself:
   flat controls, rounded corners, modern scroll bars, good HiDPI, a dark theme.
2. **One accent color**, set globally before `setup()`:
   ```java
   FlatLaf.setGlobalExtraDefaults(Map.of("@accentColor", "#3B82F6"));
   FlatLightLaf.setup();
   ```
   It colors the default button, focus rings, selection, check boxes, links.
3. **Rounded but not bubbly:** `UIManager.put("Component.arc", 8)`,
   `UIManager.put("Button.arc", 8)`, `UIManager.put("TextComponent.arc", 8)`. Pick one
   radius and keep it.
4. **A starter that already looks right:** `templates/desktop-app/` has a window with a
   sidebar, header, content, empty states, status bar, settings and dark mode. Start
   from it when building a new app.

## The window

Most good desktop apps share one anatomy. Use it unless the app has a reason not to:

```
┌──────────────┬──────────────────────────────────────────────────────┐
│  Sidebar     │  Header:  Title (large)          [search]  [Primary] │
│  (nav)       │           subtitle / count (muted)                   │
│              ├──────────────────────────────────────────────────────┤
│  • Inbox  12 │                                                      │
│    Today   3 │  Content: the list, table, editor or canvas          │
│    Done      │  (or an empty state that says what to do)            │
│              │                                                      │
├──────────────┴──────────────────────────────────────────────────────┤
│  Status bar: small, muted text, what's happening                    │
└─────────────────────────────────────────────────────────────────────┘
```

- **Sidebar** for top-level places (5–9 items), 200–240 px, a surface slightly different
  from the content (not a line). Selected item: a soft rounded highlight, not a
  full-width blue bar. Counts right-aligned and muted.
- **Header** for where you are and the main action: the title large, a muted line under
  it, the one primary button at the right.
- **Content** gets the space. Padding 16–24 px from the window edges.
- **Status bar** only if the app has status to show (progress, counts, connection).
  Small, muted, no bevels.
- **Menu bar** always: on macOS it's expected at the top of the screen
  (`apple.laf.useScreenMenuBar`); on Windows/Linux in the window, or embedded in the title
  bar with FlatLaf's window decorations.
- `JTabbedPane` is for documents (open files), not for navigating between an app's
  sections. A sidebar or a segmented control reads better.

## Spacing

Use one scale and nothing else: **4, 8, 12, 16, 24, 32**.

- 4: inside small things (icon to its label).
- 8: between related controls (a field and its button, toolbar items).
- 12–16: inside a panel, between rows of a form.
- 24–32: between groups; window padding.

Rules:
- Every container gets an `EmptyBorder` from the scale. Content that touches the window
  edge is the most common sign of an unpolished app.
- Group with **space and headings**, not boxes. `TitledBorder` and `EtchedBorder` around
  each group is the 2005 look. A bold small heading with 24 px above it groups better.
- Align things on a few vertical lines. Labels left-aligned in one column, fields in the
  next, all fields starting at the same x.
- Don't stretch every field to the window's width. A field's width hints at its content:
  a port is short, a path is long. Cap form width around 480–640 px.

## Type

Two or three sizes, two weights, one muted color. That's the whole hierarchy.

FlatLaf has type styles; use them instead of `deriveFont` everywhere:

```java
title.putClientProperty(FlatClientProperties.STYLE_CLASS, "h2");        // h00, h0, h1, h2, h3, h4
section.putClientProperty(FlatClientProperties.STYLE_CLASS, "h4");
hint.putClientProperty(FlatClientProperties.STYLE_CLASS, "small");      // large, medium, small, mini
hint.setForeground(UIManager.getColor("Label.disabledForeground"));    // muted, follows the theme
```

- Hierarchy by size, weight and color, not by borders, backgrounds or ALL CAPS.
- Secondary text (dates, counts, paths, hints) muted and smaller.
- Sentence case everywhere: "Open recent file", not "Open Recent File" or "OPEN".
- Numbers in tables right-aligned, ideally with tabular digits (a monospaced font
  for columns of numbers if the UI font's digits vary).
- Long text: truncate with an ellipsis; for file paths truncate the *middle*
  (`/Users/…/logs/app.log`) and show the full value in a tooltip.

## Color

- Neutral surfaces, one accent, and semantic colors (red, amber, green) **only** for
  meaning: errors, warnings, success. Never for decoration.
- Distinguish areas with subtle surface differences (2–4% lightness) rather than lines.
  When you do need a line, 1 px in a subtle separator color
  (`UIManager.getColor("Separator.foreground")`).
- Every color you set must work in dark mode (see `theming.md`). Check both screenshots.
- Selection must be visible but calm; with focus lost, use the inactive selection color.
- Don't put white fields on a grey panel (the Windows 95 look). With FlatLaf, panels and
  fields are already balanced: leave their backgrounds alone.

## Controls

- **One primary button per view**, in the accent color. In a dialog, make it the root
  pane's default button (`getRootPane().setDefaultButton(b)`), which FlatLaf styles
  automatically. Elsewhere, style it the same way with
  `b.putClientProperty(FlatClientProperties.STYLE, "background: $Button.default.background; foreground: $Button.default.foreground")`.
  Everything else plain or borderless.
- **Button labels are verbs** that say what happens: "Save changes", "Delete 3 files",
  "Connect". Not "OK", "Submit", "Yes".
- **Toolbars:** icon buttons without borders (`"JButton.buttonType", "toolBarButton"`),
  16 px icons, a tooltip with the name *and* the shortcut ("Find (⌘F)"). Group with
  8–12 px gaps or a separator; don't fill the toolbar with text buttons.
- **Search fields:** placeholder text ("Search tasks"), a search icon, a clear button
  (FlatLaf client properties), results as you type.
- **Check box** for settings that apply on save; **toggle/switch** look for things that
  apply at once. A **segmented control** (a row of `JToggleButton`s in a `ButtonGroup`, no gaps) for
  2–4 views of the same content.
- **Disabled controls** need a reason close by (a tooltip or a hint line), or hide the
  control if it never applies here.
- Don't mix styles: if one list has rounded selection, all do.

## Icons

- One icon set, one style (line or filled, one stroke width), one size per place
  (16 px in menus and toolbars, 20 px in a sidebar).
- Icons follow the theme: SVG with FlatLaf's `FlatSVGIcon` and a color filter, or icons
  drawn in code with the current foreground color (the starter does this).
- Open-licensed sets that fit Swing apps well: IntelliJ Platform icons (Apache 2.0),
  Material Symbols (Apache 2.0), Lucide (ISC). Check and credit the license.
- Not every button needs an icon, but a toolbar without any looks unfinished, and an
  icon nobody can guess needs a label.

## States: empty, loading, error

Every view has these, and they are where an app shows care:

- **Empty state:** never a blank white area. Center a muted icon, one line saying what
  goes here, and the action that fills it: "No tasks yet" / "Tasks you add appear here."
  / [New task]. A first-run screen is the most important empty state.
- **Loading:** show the frame immediately and the content as it arrives. Inline progress
  (a thin bar under the header, or placeholders in the list), not a modal "Please wait".
  Anything over ~1 s gets progress and a Cancel.
- **Errors:** inline, near what failed, in plain words, with what to do next: a banner
  over the content ("Can't reach the server. [Retry]"), or a red outline and hint on a
  field. Stack traces go to a details toggle or the log, not the user's face.
- **Success:** usually nothing, or a brief note in the status bar. Don't show a dialog
  saying "Saved successfully".

## Dialogs

- Prefer no dialog: inline editing, a side panel, undo instead of "Are you sure?".
- When needed: the title names the task ("Connect to server"), the content is padded
  (24 px), the primary action is the default button (Enter), Esc cancels, the size fits
  the content (`pack()`), centered on the parent window.
- Button order follows the platform: macOS puts the primary at the far right with
  Cancel left of it; Windows puts OK/primary then Cancel at the right. FlatLaf's
  `JOptionPane` handles this; for custom dialogs check `UIManager.getBoolean("OptionPane.isYesLast")`.
- Confirm only destructive actions, and name the action in the button: "Delete project".
- Settings: a window with a category list on the left, changes apply immediately where safe.

## Keyboard and behavior

- Every action has a menu item; frequent ones have shortcuts shown in the menu and tooltip.
  Use the platform modifier (`getMenuShortcutKeyMaskEx()`).
- Standard shortcuts work: ⌘/Ctrl+N, O, S, W, F, Z, Shift+Z, comma for settings on macOS,
  F1 help, Esc closes popups and dialogs.
- Focus is visible and the Tab order follows the layout.
- Many actions? A command palette (⌘/Ctrl+K or Shift+Shift) with fuzzy search over
  every action.
- Respond within 100 ms: something visibly changes (pressed state, a placeholder, a
  progress bar) even if the result takes longer.
- Remember things: window size and position, split positions, column widths, last view,
  recent files, theme.

## Windows and platforms

- First launch: about 70–80% of the screen, centered. Later: restore the last bounds
  (checked against the current screens).
- Title: "Document — App name", with the document first.
- macOS: menu bar at the top, About and Settings in the app menu
  (`Desktop.setAboutHandler`, `setPreferencesHandler`), ⌘ shortcuts, a unified title bar
  (`rootPane.putClientProperty("apple.awt.fullWindowContent", true)` and
  `"apple.awt.transparentTitleBar", true`, then leave room for the traffic lights).
- Windows: FlatLaf window decorations (`JFrame.setDefaultLookAndFeelDecorated(true)` or
  `FlatLaf.setUseNativeWindowDecorations(true)`) give a title bar matching the theme,
  with the menu bar embedded.
- Linux: test on GNOME and KDE at 100% and 200%; fonts differ most there.

## Wording

- Short, plain, specific. "Couldn't open app.log: file not found", not "Error: An error
  occurred while processing the request."
- Say what to do next. Use the user's words, not the code's ("server", not "endpoint").
- No "please", no exclamation marks, no blaming ("Invalid input!"): "Enter a port between
  1 and 65535".

## Review checklist (with the screenshots open)

1. **Squint test:** blur your eyes. Is the most important thing the most prominent? Is
   there exactly one primary action?
2. **Edges and alignment:** does any content touch a window or panel edge? Do left edges
   line up? Any odd gaps (5 px here, 11 px there)?
3. **Boxes:** any titled or etched borders, double lines, nested boxes? Replace with
   space and headings.
4. **Type:** more than three sizes? Bold used for more than headings? Anything in
   ALL CAPS or Title Case?
5. **Color:** anything colored that isn't the accent or a meaning? Fixed colors that look
   wrong in the dark screenshot?
6. **Dark mode:** every text readable, no white boxes, icons visible?
7. **2x:** icons sharp, lines crisp, text aligned to its highlights?
8. **Empty, loading, error:** render each state. Is any of them a blank area?
9. **Stress the content:** a 120-character name, 0 items, 10,000 items, a narrow window
   (800 px), a big font. Does it truncate, scroll and wrap gracefully?
10. **Words:** verbs on buttons, sentence case, no "OK" where a verb fits, no jargon.
