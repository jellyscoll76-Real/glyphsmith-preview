# M0-02 — Screen-by-Screen Interface Audit

Source: 23 screenshots, 720 × 1610 px, portrait, dark theme active, from `uploads/画像メモ.pdf` → `refs/screens/`.
All y-coordinates are in these 720 × 1610 images. Tags: **[M]** measured, **[V]** visually read, **[D]** documented, **[U]** unknown.

---

## 1. Navigation model

The reference app is **three top-level surfaces plus one modal state**, not a tab bar:

```
┌─────────────────────────────────────────────────────────────┐
│ HOME  (p01)                                                 │
│  ├─ Settings  (p02)  — pushed, has back arrow                │
│  └─ EDITOR   (p03–p19, p21–p23)                              │
│        ├─ back arrow → Home (with autosave)                  │
│        ├─ export ✓ → export flow [U]                         │
│        └─ ERASE MODAL  (p20) — replaces whole top bar        │
└─────────────────────────────────────────────────────────────┘
```

| Transition | Evidence | Confidence |
|---|---|---|
| Home → Editor (new canvas) | p03 is an empty editor with a transparent background | [V] high |
| Home → Editor (open project) | Project tiles + "Autosaved" tile on p01 | [V] high |
| Editor → Home | `←` at top-left of every editor screenshot | [V] high |
| Editor → Settings | gear only appears on **Home** (p01 top-right), **not** in editor | [V] high |
| Editor → Erase modal | p20; separate chrome, no rail, no grid/add | [V] high |
| Editor → Font browser | not a separate screen — an inline panel row within the Font tool | [V] high |

**Notable:** Settings is reachable only from Home. In the editor there is no settings entry point. The editor's top bar left slot is `←` (back/autosave), not a menu.

---

## 2. Home screen — p01

Vertical scroll, sectioned, all sections independently horizontally scrolling.

| Region | Content | Tag |
|---|---|---|
| Top | "Dark mode" label + toggle (off), gear icon at right | [V] |
| **Background** | Row 1: palette icon · transparent checkerboard swatch · white · black · then vivid hues (red, magenta, purple, blue, cyan, green, lime, yellow…) continuing off-screen → **horizontally scrollable** | [V] |
| | Row 2: gradient swatches, ~12 visible, continuing off-screen | [V] |
| | Row 3: "Gallery" tile (outlined, image glyph + label), then image thumbnails (white document-like images) | [V] |
| **Projects** | "Autosaved" tile (outlined, label only), then project thumbnails with captions: `MONTAGEM SOZES …`, `ACIDA FUNK`, `PEIXE`, `11-15-07.59.06` (a timestamp-named project), one more clipped at the right edge | [V] |
| **Saved Images** | Row of exported images, ~6 visible, clipped at right | [V] |
| **Style** | Pill tabs `Standard` (active) / `My Styles` | [V] |
| | Style preview tiles rendered *in their own styling*: `Shadow`, `Bend`, `Stroke`, `3D`, `Gradient` — clipped at right | [V] |
| Bottom | Large empty area, then Android 3-button navigation bar | [V] |

**Interpretation of "Style" on Home:** the same word labels both the leftmost *rail tool* in the editor and this Home section, and both show user style presets. Almost certainly the same underlying saved-style collection. → reasonable interpretation, not confirmed.

**Where these thumbnails come from** (Projects = project files; Saved Images = exported images folder): consistent with `[D]` "Save project to edit & reuse later" and the Play reviewer reply referencing a folder named after the app. **The exact storage location is [U]** and must not be assumed.

---

## 3. Settings — p02

Single scrolling list. Grouped rows: each group has a left icon, a bold group title, then indented actions. Thin full-width dividers between groups. `←` back + centred title.

| Group (icon) | Rows / subtitles | Tag |
|---|---|---|
| Data (`[ ]`) | `Export`, `Import` | [V] |
| Max image size (image icon) | `Resolution` — subtitle `No Limit` | [V] |
| Shop (bag) | `Subscriptions` | [V] |
| Support (people) | `Report` — `Please describe the problem you encountered.` · `Tutorials` · `Priority Support` | [V] |
| Support Us (heart) | `Rate Us on Google Play!` — `Please describe what you liked in our app` · `Try our "Text on Video" app` · `Invite Friends` | [V] |
| About (info) | `Privacy Policy` · `Open Source Licenses` · `Version` — `12.8.2` | [V] |

**Design notes to carry over:** verbatim label/subtitle pairs are useful because they show the house style — title case, sentence-case subtitles, subtitle directly under the row it qualifies. Our Settings should mirror this structure while dropping monetisation/social rows (Shop, Rate Us, Invite Friends, cross-promo) since those are business, not product, surfaces.

**Reading of `No Limit`:** a resolution cap preference whose default is unlimited. Concrete meaning (cap on imported image pixels vs. project resolution) is **[U]**.

---

## 4. Editor chrome — common to p03–p19, p21–p23

### 4.1 Vertical layout **[M]**

```
 y    0– 81   system status bar            #121212
 y   83–112   TOP BAR  (icons, 7 slots)    (30 px icon band)
 y  114–348   canvas letterbox TOP         #505050      ┐ canvas area
 y  349–1069  CANVAS (checkerboard)                     ┘ y=114..1069  (h=956)
 y 1070–1309  canvas letterbox BOTTOM      #505050
 y ~1311–1550 TOOL PANEL                   #3E3E3E (varies with tool)
 y ~1552–1609 Android navigation bar       #000000
```

- When **no tool panel** is expanded (p03) the canvas area runs **y=114–1309** (h≈1196) with the "Add Layer"/"Background" sections below at panels `#121212`.
- **Canvas height therefore changes with panel height.** The canvas is vertically centred in whatever space remains. This is a layout rule, not a constant: *letterbox + canvas are laid out in the space between top bar and panel, centred, preserving aspect ratio.*

### 4.2 Top bar — 7 fixed slots

Slots are at **112 px pitch**, centres measured at **24, 136, 248, 359, 471, 583, 696** **[M]**.

| # | Slot | Icon | Always enabled? |
|---|---|---|---|
| 1 | Back to Home | `←` | yes |
| 2 | Grid / snapping | grid | yes |
| 3 | Undo | curved arrow | **conditionally dimmed** — dim on p03 (empty), bright on p04 after text exists [M][V] |
| 4 | Add layer | `+` | yes |
| 5 | Redo | curved arrow | conditionally dimmed (same logic) |
| 6 | Style presets | diamond/tag | yes |
| 7 | Export | filled circle with → | yes |

**[M]** Confirmed by bright-column detection: p03 shows 5 bright clusters (slots 3 and 5 dim), p05 shows 6 (slot 5 still dim), p20 shows 3 (different bar entirely). So slot *positions* are constant; only their enabled state changes. Earlier phrasing "7 controls in every state" is corrected in `M0-03` §7.

### 4.3 Bottom tool rail — **18 tools, one scrolling strip**

**This is the correction the brief asked for.** The rail is a single horizontally scrollable strip. I identified **18 distinct tools** by taking the union across all screenshots:

| # | Tool | Icon motif [V] | Panel seen on |
|---|---|---|---|
| 1 | **Style** | page/tag with fold | (opens style presets; not captured) |
| 2 | **Font** | `A` | p04, p21, p22, p23 |
| 3 | **Format** | `A` with dot/degree | p05 |
| 4 | **Color** | palette | p06 |
| 5 | **Stroke** | square outline | p07 |
| 6 | **Highlight** | marker/pen | p08 |
| 7 | **Background** | `A` on filled square | p09 |
| 8 | **Spacing** | `↔` | p10 |
| 9 | **Position** | 4-way move | p11 |
| 10 | **3D Rotate** | cube with rotation arrow | p12 |
| 11 | **3D** | `3D` glyph | p13 |
| 12 | **Perspective** | trapezoid | p14 |
| 13 | **Bend** | arc/curve | p15 |
| 14 | **Shadow** | filled square + offset | p16 |
| 15 | **Gradient** | diagonal hatch | p17 |
| 16 | **Texture** | image tile | p18 |
| 17 | **Opacity** | droplet | p19 |
| 18 | **Erase** | diamond/eraser | p20 (modal) |

**Viewport behaviour [M]:** at 720 px width with ~68 px pitch, **about 10 items are fully visible and the 11th is clipped** at the right edge. Items below the fold are reached by horizontal scroll. The strip **scrolls to keep the active tool in view**, which is why the leftmost visible item differs per screenshot:

| Screenshot | Active tool | Leftmost visible item |
|---|---|---|
| p04 | Font | Style |
| p09 | Background | Font |
| p11 | Position | Color |
| p13 | 3D | Highlight |
| p15 | Bend | Spacing |
| p17 | Gradient | Spacing |
| p18 | Texture | Gradient |
| p19 | Opacity | Texture |

**Do not build this as a fixed grid or a two-row wrap.** It is a single scrollable row of 18, label under each icon, active item tinted blue.

**Erase is special:** tapping it does **not** open an inline panel — it enters a separate full-screen modal (p20) with its own chrome. It is the only rail item that replaces the whole editor shell.

---

## 5. Selection overlay (text object selected)

Two distinct handle sets exist — the mode matters.

### 5.1 Standard transform mode (p04–p13, p15–p19, p21–p23) [V]

Wireframe rectangle with eight affordances around it:

```
        ×                    ↑↓                   ↻
   ┌───────────────────────────────────────────────┐
  ↔│              EXAMPLE                          │↔
   └───────────────────────────────────────────────┘
      ⌨            ⧉                    ⤢             ⧉
  (keyboard)   (copy)             (scale)        (resize)
```

| Position | Icon | Function | Confidence |
|---|---|---|---|
| top-left | `×` | delete object | [V] |
| top-centre | `↑↓` | vertical move/stretch | [V] icon, [U] exact semantic |
| top-right | `↻` circular | rotate | [V] |
| mid-left | `↔` | flip / wrap width | **[U]** — two mid-side handles present, semantics ambiguous |
| mid-right | `↔` | flip / wrap width | **[U]** |
| bottom-left | keyboard | edit text (opens keyboard) | [V] |
| bottom-centre-left | copy glyph | duplicate | [V] |
| bottom-centre-right | arrow/scale | scale | [V] |
| bottom-right | corner | free resize | [V] |

`[D]` Play copy documents handles as: *"Move, scale, rotate, edit, copy, delete and wrap the text by text-box handles"* — that accounts for move/scale/rotate/edit/copy/delete/wrap. It **does not** document flip handles, so the two mid-side handles are most likely **wrap-width** rather than flip. Flip is instead `[D]` offered under "Positioning grid with snapping option, flip overlay horizontally and/or vertically".

### 5.2 Perspective/free-transform mode (p14) [V]

**All eight affordances disappear.** The box becomes a plain rectangle with **four large circular handles at the corners only** — consistent with a 4-corner quad warp. Panel is `RESET` + 4 preset glyphs.

**Architectural consequence:** handle set is a function of the active tool. The selection overlay must be stateful, not a fixed decoration.

### 5.3 Erase modal (p20) [V]

**No selection box and no handles at all.** Full-bleed canvas, top bar reduced to 4 items, brush cursor implied.

---

## 6. Tool panels — captured states

Each panel occupies the strip above the rail (`#3E3E3E`). Several have a **circular reset arrow** pinned at the far left (p10, p12, p13, p16, p17). Sliders are consistently `− [track] value +`.

### 6.1 Font — p04, p21, p22, p23
- Above the panel: a small **text chip showing the current string** (`EXAMPLE`, highlighted).
- Then the **Format block**: align-left/align-centre icons on the left; right column `Text Size 46 − +`, `Zoom 356 − +`, `Width 237 − +`; then `B **I** U ~~S~~`.
- Then the **font browser row**: pills `Standard` · `1800+` · `My Fonts` · `Favorites`, right-side icons `🌐` (language) `⚙/filter` `Aa` (glyphs) `🔍` (search).
- Then **font tiles**: each tile renders its own name in its own typeface (`42dot Sans`, `ABeeZee`, `ADLaM Display`, `AR One Sans`, `Abel`, `Abhay…`), horizontally scrolling.
- **`My Fonts` variant (p21, p23):** pills gain a `?` help button; a `+` (import) button appears; tiles show user font filenames with extensions (`GENOA .OTF`, `GRUMBLES`, `Mortal Kombat 5`, `Seogracia`, `Maranda…`).
- **`Favorites` variant (p22):** tiles carry a **star** affordance; no `+` button.
- p23 demonstrates a font applied to the canvas (a distressed display face), proving tiles preview live and apply immediately.

**Interpretation:** `Standard` = bundled set, `1800+` = the large optional/downloaded set, `My Fonts` = user-imported, `Favorites` = starred. That mapping is an interpretation, not confirmed.

### 6.2 Format — p05
Same block as 6.1 with the `Format` tool active: alignment icons, `Text Size 46`, `Zoom 356`, `Width 237`, `B I U S`.

**Three numeric controls with distinct meanings** (`[U]` for Zoom/Width exact semantics — see `M0-11`): Text Size is clearly font size; "Zoom" and "Width" are additional sizing/wrap controls. `Zoom 356` being larger than text size 46 suggests an independent display/scaling factor, not the canvas zoom.

### 6.3 Color — p06
- `Opacity` slider, `100%`, `−` `+`.
- Swatch row: eyedropper · palette (picker) · then swatches, first swatch white with **selection ring**, then black, then a pink→red ramp.

### 6.4 Stroke — p07
- A single slider, value `10` (no label visible).
- Swatch row: eyedropper · palette · white (selected) · black · pink/red ramp.

### 6.5 Highlight — p08
- `Opacity` slider `100%`.
- Swatch row as above.

### 6.6 Background (object background box) — p09
- Sub-tabs `Color` · `Size` · `Opacity` (**`Color` active**, underlined).
- `Round Corner` slider `30%` with `−` `+`.
- Swatch row begins with a **`⊘` none/transparent** option, then eyedropper, palette, then colours.

**Important:** this is the **background box behind the object**, not the canvas background. Evidence: it has `Round Corner` and `Size`, which only make sense for a box behind text. Canvas background is edited elsewhere (Home Background section, and the editor's `Background → Replace/Effects/Crop/…` strip on p03).

### 6.7 Spacing — p10
- `Letter spacing` `0`, `Line spacing` `0`, both with `−`/`+`, reset arrow at far left.

### 6.8 Position — p11
- Column headers `Move` · `Zoom` · `Rotate` · `Layer Order`.
- **Move**: six alignment buttons (left / centre-h / right, top / centre-v / bottom).
- Divider.
- `Step 10 − +` and a 4-way chevron cluster (`‹ › ˄ ˘`).

**Reading:** alignment + a step-size nudge pad; `Zoom`/`Rotate`/`Layer Order` columns appear to be additional sub-sections not expanded in this screenshot. Whether they are tabs or scrollable columns is **[U]**.

### 6.9 3D Rotate — p12
- `Vertical` `0°`, `Horizontal` `0°`, `2D` `0°`, each `−`/`+`, reset arrow at left.

### 6.10 3D (depth/extrusion) — p13
- On/off toggle at far left (appears **off**).
- `Depth` `20`, `Darken` `40`.
- Swatch row for the extrusion colour: `⊘` · eyedropper · palette · white · black · colour ramp.

### 6.11 Perspective — p14
- `RESET` button, then four **preset glyphs** (small quads in different distortions), drawn as outline icons.
- Canvas switches to the 4-corner handle mode (§5.2).

### 6.12 Bend — p15
- `RESET` + a single slider (`0`), no label visible.

### 6.13 Shadow — p16
- `Opacity` `75%`, `Blur` `25`.
- Colour swatch row.
- A **4-way chevron pad around a centre dot** at the right → shadow direction/offset.
- `[D]` documents "Shadow with colours, opacity, blur and positioning". Note the brief's claim of *multiple* shadow layers is **not** evidenced — see `M0-04`.

### 6.14 Gradient — p17
- Two rows of gradient preset swatches (~16, first is a greyscale ramp).
- `Angle` slider `0°`.
- Four directional arrows (top-centre), an eye/visibility toggle and two palette buttons at the right.
- Direction arrows + `Angle` implies start/end colour pickers plus angle, matching `[D]` "edit start/end colors and gradient angle".

### 6.15 Texture — p18
- A single centred `SELECT IMAGE` button. `[D]` "Texture by adding any photo".

### 6.16 Opacity — p19
- A `Blend` checkbox (unchecked) and a `100%` slider.
- `[D]` documents "Opacity and Blend with background". The **blend-mode picker itself is not visible** — only a checkbox labelled `Blend`. Whether it toggles a blend mode or reveals a list is **[U]**.

### 6.17 Erase modal — p20
- **Whole top bar replaced:** `×` · undo · redo · `✓`. (No back, grid, `+`, diamond, export.)
- Canvas full-bleed, no letterbox, **no selection box**.
- Panel: `Size` `50`, `Opacity` `100`, `Hardness` `50`, each `−`/`+`; an **eye** icon at left.
- Bottom: two toggle buttons — **brush** and **eraser**, with **eraser active** (boxed).

**Behaviour confirmed and preserved: Erase removes pixels from the selected text object.** The eye icon likely previews the object's original state; `[D]` describes the goal as "Clear parts of text with brush to achieve Text Behind effect". Non-destructive storage of the erase mask is our requirement, not an observed property of the original.

---

## 7. Canvas & background presentation

| Property | Value | Tag |
|---|---|---|
| Transparent-canvas indicator | checkerboard, cell **12 × 12 px**, colours `#999999` / `#666666` | **[M]** |
| Letterbox (out-of-canvas) | `#505050` | **[M]** |
| Status bar | `#121212` | **[M]** |
| Editor panel surface | `#3E3E3E` | **[M]** |
| Home / Settings surface | `#121212` with `#101010` base | **[M]** |
| Asset dims | 720 × 1610 | **[M]** |

**[M]** measured via autocorrelation period detection and flat-row medians — see `tools/measure_icons.py`, `probe2.py`.

The checkerboard is the standard "transparent" affordance and confirms transparent canvas is a first-class state, consistent with `[D]` "texts can be added to … a transparent background".

---

## 8. Empty state — p03

- Canvas occupies the full area (y=114–1309) with a transparent checkerboard.
- Undo **and** redo are dimmed (nothing to undo).
- Two labelled sections:
  - **`Add Layer`**: `Add Text` (highlighted with a blue rounded square — it is the default/primary action) · `Photo` · `Shape` · `Sticker` · `Style`
  - **`Background`**: `Replace` · `Effects` · `Crop` · `Resize` · `Flip/Rotate` · `Square Fit`
- No bottom tool rail is shown, because no object is selected.

**Key interaction rule:** the tool rail is **contextual**. No selection → layer-addition and background strips. Text selected → the 18-tool property rail. This conditional rail is central to feeling familiar, and it explains why the rail's leftmost item looked inconsistent between screenshots.

---

## 9. What the screenshots establish vs. don't

**Established by observation:** the whole text styling surface (17 of 18 tools with real defaults), the font browser and its four modes, selection handle sets and their mode-dependence, the erase modal, the empty state, Home, Settings, and the exact layout metrics in `M0-03`.

**Not established by these 23 screenshots** (and therefore explicitly not invented): the Style panel, grid/snapping UI, the `+` add-layer menu, the export flow and its options, layers/reorder UI, crop/resize/flip/rotate/square-fit UI, shapes and sticker libraries, project save/rename/duplicate UI, PDF export, Pan/Pin mode controls, text-behind-image as a separate feature, undo/redo depth behaviour, and pan/zoom gestures. Each is listed in `M0-11` with the screenshot needed to close it.
