---
name: swing-flatlaf-principles
description: FlatLaf Swing form spacing, focus rings, and readable layout guidelines adapted for btl-java (always use NetBeans .form XML GroupLayout instead of MigLayout).
---

# Swing FlatLaf MigLayout Principles

## Forms and focus

- When a field clips on focus, inspect the form layout and immediate child container spacing. Simplify surrounding borders next, then adjust gaps and insets. Prefer a simple line, separator, or empty border around dense forms.
- In a dense connection row with `EasyJSpinner`, MigLayout's baseline calculation can inflate the row. Use `ConnectionToolbarUi.FORM_CONTROL_HEIGHT` as the row height when that happens and check the configured font size. Reuse the same column constraints across rows whose labels and inputs must line up.

## Localized and narrow layouts

- Test width with accented Vietnamese text (`13pt–14pt` at 125%–150% DPI scaling). Keep primary controls and labels readable without fixed pixel clipping (`...`), and give truncated values a tooltip or detail view with the full text.
- For a fixed-width list, put a variable-width title on its own growable row. Put metadata and a compact badge on a second row. Check sibling renderers that share the layout.
- Measure custom-painted text with `FontMetrics` for the actual font. Use concise Vietnamese action labels and give icon-only controls tooltips and accessible names. Follow project `DESIGN.md` for typography changes.

For rounded cards, split panes, and theme ownership, see [tool-window chrome](references/tool-window-chrome.md). For modal surfaces, see [dialog styling](../swing-intellij-dialog-style/SKILL.md).

> **Project Override (`btl-java`):** Do NOT create EasyPostman classes (`EasyJSpinner`, `ConnectionToolbarUi`, `FontsUtil`) or use `MigLayout`. Apply only the spacing, non-clipped focus-ring, and Vietnamese diacritic width verification principles inside NetBeans `.form` XML (`GroupLayout`).

## Verification

Focus the affected text field and combo box and check the entire focus ring on both. For width changes, check the longest accented Vietnamese labels at `1366x768` and `125%` scaling.
