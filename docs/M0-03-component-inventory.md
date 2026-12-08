# M0-03 — Component Inventory & Measured Design Tokens

Everything here is intended to be directly implementable: colours, positions, labels, values.
Tags: **[M]** measured from pixels, **[V]** visually read, **[D]** documented externally, **[U]** unknown.

**Caveat on precision:** the source screenshots are 720 px wide — i.e. a *scaled* capture of a likely 1080 px-wide screen (720/1080 = 0.667). All pixel values here are **in the 720-wide coordinate space of the screenshots**. Implement against dp computed from these ratios, not against literal px. Densities in `docs/ui-measurements.json`.

---

## 1. Design tokens

### 1.1 Colour **[M]**

| Token | Value | Where measured |
|---|---|---|
| `surface.chrome` | `#121212` | status bar; Home/Settings background; empty-state panel |
| `surface.base` | `#101010` | dominant Home background |
| `surface.panel` | `#3E3E3E` | tool panel behind sliders |
| `canvas.letterbox` | `#505050` | out-of-canvas area |
| `navBar` | `#000000` | Android navigation bar |
| `checker.light` | `#999999` | transparent-canvas checkerboard |
| `checker.dark` | `#666666` | transparent-canvas checkerboard |
| `accent.active` | blue (cyan-ish) | active rail label (`Font`, `Text Size 46` chip, `Color` tab) — **[V]**, exact hex not isolated |
| `text.primary` | near-white `#F8F8F8`–`#FFFFFF` | labels **[M] on Home (p01)** |
| `text.secondary` | grey | subtitles (`No Limit`, `Please describe the problem…`) — **[V]** |

`accent.active` is deliberately **not** given a hex: I could not isolate it cleanly from JPEG-compressed screenshots without risk of publishing a wrong value. It is a single blue used for active-tool tint, active pill, active sub-tab and numeric values. Confirm from a lossless capture before hard-coding.

**Note:** the screenshots show **dark mode only**. Light mode is `[D]` ("Dark mode to reduce eye strain…" implies a toggle) and its palette is **[U]**.

### 1.2 Layout **[M]**

| Element | Position / size (720-space) |
|---|---|
| Status bar | y 0–81 |
| Top bar icon band | y 83–112 (icon glyphs ≈ 20–30 px) |
| Top bar slot centres | **24, 136, 248, 359, 471, 583, 696** → pitch **112 px**, 7 slots |
| Canvas area (panel open) | y 114–1069 → h **956** |
| Canvas area (no panel, empty state) | y 114–1309 → h **1196** |
| Upper letterbox (panel open) | y 114–348 → h 235 |
| Lower letterbox (panel open) | y 1070–1309 → h 240 |
| Tool panel | y ≈ 1311–1550, height **varies by tool** |
| Rail icon row | y ≈ 1455–1492 (≈30 px icons) |
| Rail item pitch | ≈ **68 px** → ≈10 items fully visible + 11th clipped at 720 px |
| Android nav bar | y 1552–1609 |
| Checkerboard cell | **12 × 12 px** (period 24 px across both colours) |

**Derived rule (important):** the letterbox is not fixed chrome. Canvas + letterbox occupy the space between top bar and panel and are **centred**, preserving canvas aspect ratio. Implement as a layout constraint, not constants.

### 1.3 Typography **[V]**

- UI typeface is the platform sans (Roboto-like), sentence case for subtitles, Title Case for section headers (`Background`, `Projects`, `Saved Images`, `Add Layer`).
- Section headers: bold, ~15–16 px in 720-space.
- Rail labels: ~10 px, single line, below icon (`3D Rotate` wraps/fits tightly — needs a slightly smaller size or tighter tracking than others).
- Numeric slider values are **right-aligned, tabular**, same size as their label.
- Panel sub-tab labels: underlined when active.

---

## 2. Component inventory

### 2.1 Top bar
- **Type:** fixed 7-slot row, flat, no elevation, `#121212` background.
- **Slots:** back · grid · undo · add(`+`) · redo · style(diamond) · export(circle-arrow).
- **States:** per-slot enabled/disabled; disabled = reduced opacity (~35%), no ripple. Undo/redo dim when history is empty **[M]**.
- **Variant:** Erase modal replaces the whole bar with `×` · undo · redo · `✓` (4 items, different layout, checkmark on the right).
- **Not present in editor:** settings gear, overflow menu.

### 2.2 Bottom tool rail
- **Type:** single horizontally scrollable row, 18 items (list in `M0-02` §4.3).
- **Item:** icon (≈30 px) above a 1-line label; active item tinted `accent.active`, label too.
- **Scroll:** horizontal; **auto-scrolls to keep active tool visible** **[M, inferred from leftmost-item shifts]**.
- **Conditional:** rail is absent when no object is selected (p03) — replaced by two labelled action strips.
- **Special case:** `Erase` opens a full-screen modal instead of an inline panel.

### 2.3 Slider (the workhorse control)
Layout, left to right: `−` button · track · knob · **value label** · `+` button.
- Value label sits **above/right of the track**, right-aligned, e.g. `Text Size 46`.
- Label text sits **centred above the track** when the whole row is the slider (`Opacity`, `Blur`, `Angle`, `Depth`, `Darken`, `Letter spacing`, `Line spacing`, `Round Corner`).
- Some panels add a **circular reset arrow** pinned at the far left of the panel (p10, p12, p13, p16, p17).
- Ranges/steps: **[U]** per control, except observed values in §4.

### 2.4 Numeric stepper
Compact `label  value  −  +` on one line — used for `Text Size 46`, `Zoom 356`, `Width 237`, `Step 10`. Distinct from §2.3: no visible track.

### 2.5 Swatch component
- **Leading utility slots, in fixed order:** `⊘` none (only where applicable, p09/p13) · eyedropper · colour-picker palette · then fixed colours.
- Selected swatch has a **ring**.
- Row scrolls horizontally; ~11 swatches visible at 720 px.

### 2.6 Pill tab group
`Standard` · `1800+` · `My Fonts` · `Favorites` — outlined pills, active = filled/outlined-lighter. Trailing utility icons vary by mode (`?`/`+` in My Fonts, star in Favorites).

### 2.7 Sub-tab group (in-panel)
`Color` · `Size` · `Opacity` (p09) — text labels, active underlined. Distinct visual language from pills.

### 2.8 Font tile
- Wide tile (≈110 × 44 px), 1 px border, **name rendered in its own typeface**, 2-line when needed (`ADLaM Display`, `Mortal Kombat 5`).
- Favorites mode adds a star in the top-right of the tile.
- Horizontally scrolling row.

### 2.9 Style preview tile
Larger tile (~140 × 110 px) showing the style applied to sample text (`Shadow`, `Bend`, `Stroke`, `3D`, `Gradient`), label inside.

### 2.10 Section strip (empty state)
Bold section label + row of icon+label buttons; primary item is shown in a **filled blue rounded square** (`Add Text`).

### 2.11 Selection overlay
Two modes — see `M0-02` §5. Summary:
- *Transform mode:* wireframe rect + 8 affordances (×, ↑↓, ↻, ↔ ×2, keyboard, copy, scale, resize).
- *Perspective mode:* rect + 4 large corner circles, no other handles.
- *Erase:* no overlay.

### 2.12 Dialogs
**None observed in the 23 screenshots.** Confirmed absent: no font-size dialog, no colour-picker dialog, no export dialog, no confirmations. All editing happens **inline in the panel**. That is a strong, useful signal: *prefer inline panels over dialogs*, matching the brief's "do not bury essential editing functions".

### 2.13 Toasts / snackbars / undo bars
Not observed. **[U]**

---

## 3. Exact labels and default values observed

Verbatim strings — use these, they define the house voice.

| Context | Label | Value / state | Ref |
|---|---|---|---|
| Format | `Text Size` | `46` | p05 |
| Format | `Zoom` | `356` | p05 |
| Format | `Width` | `237` | p05 |
| Color | `Opacity` | `100%` | p06 |
| Stroke | (unlabelled width) | `10` | p07 |
| Highlight | `Opacity` | `100%` | p08 |
| Background | tabs | `Color` (active) · `Size` · `Opacity` | p09 |
| Background | `Round Corner` | `30%` | p09 |
| Spacing | `Letter spacing` | `0` | p10 |
| Spacing | `Line spacing` | `0` | p10 |
| Position | headers | `Move` · `Zoom` · `Rotate` · `Layer Order` | p11 |
| Position | `Step` | `10` | p11 |
| 3D Rotate | `Vertical` | `0°` | p12 |
| 3D Rotate | `Horizontal` | `0°` | p12 |
| 3D Rotate | `2D` | `0°` | p12 |
| 3D | `Depth` | `20` | p13 |
| 3D | `Darken` | `40` | p13 |
| Perspective | (presets) | `RESET` + 4 glyphs | p14 |
| Bend | (slider) | `0`, `RESET` | p15 |
| Shadow | `Opacity` | `75%` | p16 |
| Shadow | `Blur` | `25` | p16 |
| Gradient | `Angle` | `0°` | p17 |
| Texture | button | `SELECT IMAGE` | p18 |
| Opacity | checkbox | `Blend` (unchecked) | p19 |
| Opacity | slider | `100%` | p19 |
| Erase | `Size` | `50` | p20 |
| Erase | `Opacity` | `100` | p20 |
| Erase | `Hardness` | `50` | p20 |
| Font pills | `Standard` · `1800+` · `My Fonts` · `Favorites` | — | p04 |
| Empty state | `Add Layer` section | `Add Text` · `Photo` · `Shape` · `Sticker` · `Style` | p03 |
| Empty state | `Background` section | `Replace` · `Effects` · `Crop` · `Resize` · `Flip/Rotate` · `Square Fit` | p03 |
| Home | sections | `Background` · `Projects` · `Saved Images` · `Style` | p01 |
| Home | toggles | `Dark mode` | p01 |
| Home | projects tile | `Autosaved` | p01 |
| Settings | groups | `Data` · `Max image size` · `Shop` · `Support` · `Support Us` · `About` | p02 |
| Settings | rows | `Export` · `Import` · `Resolution` (`No Limit`) · `Subscriptions` · `Report` · `Tutorials` · `Priority Support` · `Rate Us on Google Play!` · `Try our "Text on Video" app` · `Invite Friends` · `Privacy Policy` · `Open Source Licenses` · `Version` (`12.8.2`) | p02 |

---

## 4. Interaction inventory (what we can and cannot assert)

| Interaction | Evidence | Confidence |
|---|---|---|
| Tap object → select → rail switches to property tools | p03 vs p04 | high [V] |
| Select tool → its panel appears above rail, canvas shrinks and re-centres | p03 vs p05 [M] | high |
| Rail auto-scrolls to active tool | leftmost-item shifts [M] | high (inferred) |
| Tap font tile → applies immediately, canvas re-renders | p23 | high [V] |
| Drag swatch → colour applies; ring marks selection | p06–p09 | high [V] |
| Slider `−`/`+` and knob both adjust value | consistent layout | high [V] |
| Perspective tool → canvas switches to 4-corner mode | p14 | high [V] |
| Erase tool → full-screen modal, brush/eraser toggle | p20 | high [V] |
| Pan/zoom gestures, pinch, Pan Mode, Pin Mode | **[not in screenshots]** | **[U]** |
| Text-behind-image as distinct feature | **[not in screenshots]**; `[D]` frames erase as the mechanism | **[U]** |
| Undo/redo depth, grouping behaviour | only dimmed/bright states | **[U]** |
| Long-press, double-tap, multi-select | — | **[U]** |

---

## 5. What "matching the reference" means concretely

For an implementer, fidelity reduces to these checkable properties:

1. Seven fixed top-bar slots at even pitch; dim, never re-flow.
2. One horizontally scrolling, auto-scrolling rail of 18 tools; never a grid.
3. Rail is **absent** until an object is selected.
4. Inline panels only — no modal dialogs for styling.
5. Every numeric control is `−`/`+` with a right-aligned value; never a spinner.
6. Swatch rows always begin with eyedropper + picker after any `⊘` none slot.
7. Selection overlay changes with mode (8 handles vs 4 corners vs none).
8. Canvas re-centres and shrinks when a panel opens.
9. Transparent canvas always shows the 12 px checkerboard.
10. Active tool tinted one accent blue, everywhere consistently.

---

## 6. Open design questions blocking pixel fidelity

- Exact hex of `accent.active`.
- Light-mode palette (only dark mode captured).
- Icon set: are they custom-drawn or an existing icon library? Shapes suggest a bespoke stroke set. **We must draw our own regardless** (see `M0-06`).
- Whether the rail scrolls with momentum/snap or free-scrolls.
- Rail item `Style` vs Home section `Style` — same collection? (**most likely yes**)
- `Zoom` (356) and `Width` (237) semantics — see `M0-11`.

---

## 7. Correction log

Requested explicitly by the brief. Earlier statements vs. what the evidence supports.

| # | Earlier | Now | Why |
|---|---|---|---|
| 1 | Rail has "approximately 12–13 items" | **18 tools; ~10 fully visible + 1 clipped per viewport; horizontally scrollable.** | Counted union across 23 shots [V]; clipping/pitch measured [M] |
| 2 | Inventory lists 18 rail items (contradicting #1) | The **18-item list is correct as inventory**; 12–13 was a viewport count mistakenly presented as an inventory. Both statements were about different things. | [V]/[M] |
| 3 | "12–13 items" | Do **not** treat as a requirement. Requirement is: 18 tools, scrollable, ~10 visible at 720 px. | above |
| 4 | Top bar "7 controls identical in every state" | **7 fixed slots, constant pitch; per-slot enabled state varies; replaced entirely in Erase mode.** | p03/p05/p20 [M] |
| 5 | Canvas is "y=114–1309" | Correct only with no panel open. Panel open → **y=114–1069**. Canvas area is dynamic. | [M] |
| 6 | Font browser is "a screen" | It is an **inline panel row**, not a screen; four pill modes. | p04/p21/p22/p23 [V] |
| 7 | Erase = background masking | **Erase deletes pixels of the selected text object.** Preserved. | p20 [V] + [D] |
| 8 | Settings gear in editor | Gear is on **Home only**; editor has no settings entry. | p01 vs p03–p23 |
| 9 | "1,800+ fonts" as a build target | Reference *advertises* it [D]; we ship **50–100 curated + import + future packs**. | decision |
| 10 | Everything else marked exact | Only values in §3 are observed exact defaults. Panel ranges, steps and unlabelled slider semantics are **[U]**. | — |
