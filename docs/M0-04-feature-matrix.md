# M0-04 — Complete Feature Matrix

Three independent axes, deliberately kept separate so nothing gets inflated:

- **Evidence** — how we know the reference has it: `[M]` measured / `[V]` visible in screenshots / `[D]` documented (Play listing, addtextapp.com) / `[U]` unknown.
- **Our scope** — what Glyphsmith will implement: `M1…M7` = milestone, `—` = out of scope by decision, `?` = undecided.
- **Confidence** — how confident we are that the *behaviour* is understood well enough to implement faithfully. `High` = observed. `Med` = documented but not observed. `Low` = inferred.

**Rule applied throughout:** a feature advertised by the competitor but not observable is marked `Med`/`Low`, never `High`. Nothing is listed as implemented — this is Milestone 0, no code exists.

---

## A. Typography & text creation

| Feature | Evidence | Confidence | Scope | Notes |
|---|---|---|---|---|
| Multiple text objects | [V] p03/p04, [D] | High | M1 | Layer-based |
| Text creation (`Add Text`) | [V] p03 | High | M1 | Primary action, blue-filled |
| Edit existing text (keyboard handle) | [V] keyboard handle, [D] | High | M1 | Opens keyboard, does not recreate object |
| Move / scale / rotate | [V] handles, [D] | High | M1 | |
| Text-box wrap by handle | [V] mid-side handles, [D] "wrap … by text-box handles" | Med | M2 | Which handle wraps is [U] |
| Text size | [V] `Text Size 46` | High | M2 | |
| `Zoom` and `Width` controls | [V] p05 | **Low** | M2 | **Semantics unknown** — `M0-11` Q3 |
| Bold / italic / underline / strikethrough | [V] `B I U S` p05 | High | M2 | |
| Alignment (L/C/R) | [V] p05 icons | High | M2 | |
| Letter spacing | [V] `Letter spacing 0` | High | M2 | |
| Line spacing | [V] `Line spacing 0` | High | M2 | |
| Font selection (bundled) | [V] tiles | High | M2 | |
| Custom font import | [V] `My Fonts` + `+`, [D] | High | M2 | |
| Font favourites (star) | [V] p22 | High | M2 | |
| Font search | [V] magnifier | High | M2 | |
| Font language/script filter | [V] globe icon | Med | M2 | Behaviour [U] |
| Font categories ("Standard") | [V] pills | Med | M2 | Category taxonomy [U] |
| Glyph / character browser | [V] `Aa` icon, [D] "glyph viewing" | Med | M2 | UI not captured |
| Special characters + emoji entry | [D] | Med | M2 | Smart keyboard [D] |
| Case conversion (upper/lower) | [D] implied, not observed | Low | M2 | |
| Text colour + opacity | [V] p06 | High | M2 | |
| Per-word / per-character styling | [D] "can be applied on each word/letter separately" | Med | M3 | Applies to Font/Format/Color/Stroke/Highlight per listing. Selection UI [U] |
| Text duplication | [V] copy handle | High | M1 | |
| Text deletion | [V] × handle | High | M1 | |
| Text replacement | inferred | Low | M2 | |
| Vertical/horizontal positioning | [V] Position panel | High | M2 | |

## B. Typography effects

| Feature | Evidence | Confidence | Scope | Notes |
|---|---|---|---|---|
| Stroke / outline, colour + width | [V] p07, [D] | High | M2 | Single stroke observed |
| **Multiple outline layers** | **not evidenced** [D] silent | **Low** | M2 (ours) | Brief requests "if practical" — design as list, ship 1–3. Do not claim the reference has it |
| Rounded/sharp stroke joins | not evidenced | Low | M2 | |
| Shadow: colour, opacity, blur, offset, direction | [V] p16, [D] | High | M2 | |
| **Multiple shadow layers** | **not evidenced** | Low | M2 (ours) | Same treatment as multiple outlines |
| Highlight (marker) | [V] p08, [D] | High | M2 | |
| Highlight per-part | [D] | Med | M3 | |
| Gradient, 2-stop + angle | [V] p17, [D] | High | M2 | Preset swatch grid |
| Multi-stop gradient | not evidenced | Low | M3 (ours) | Our extension |
| Gradient on stroke | not evidenced | Low | M3 (ours) | Our extension |
| Image texture fill | [V] p18, [D] | High | M2 | `SELECT IMAGE` |
| Opacity (object) | [V] p19 | High | M2 | |
| Blend with background | [V] `Blend` checkbox, [D] | Med | M2 | Only a checkbox visible; mode list [U] |
| Object background box (colour/size/opacity/round corner) | [V] p09 | High | M2 | Distinct from canvas background |
| Colour picker + eyedropper + presets | [V] swatch rows, [D] | High | M2 | |
| Color adjustments (levels/saturation etc.) | not evidenced | Low | M7? | Not in reference screenshots; low priority |

## C. Text transformation

| Feature | Evidence | Confidence | Scope | Notes |
|---|---|---|---|---|
| Bend / curve text | [V] p15, [D] | High | M3 | Single slider + RESET observed |
| Circular text | [D] implied by "text along a curve" | Low | M3 | Wrapping past 360° behaviour [U] |
| Wavy text | not evidenced as distinct | Low | M3 | Our extension (bend with wave param) |
| 3D rotate (vertical/horizontal/2D) | [V] p12 | High | M3 | Three angle sliders at 0° |
| 3D depth + darken | [V] p13 | High | M3 | Toggle + `Depth 20` + `Darken 40` |
| Perspective | [V] p14 + 4-corner canvas mode | High | M3 | 4 presets + free corner drag |
| Freeform mesh warp | not evidenced | Low | M6 (ours) | Explicitly a *future* extension in brief |
| Horizontal/vertical distortion | not evidenced separately | Low | M3? | |
| Editable text preserved through transforms | [D] implies non-destructive | Med | M3 | We require it: never rasterise on transform |

## D. Layers & objects

| Feature | Evidence | Confidence | Scope | Notes |
|---|---|---|---|---|
| Text / image / shape / sticker objects | [V] `Add Layer` strip, [D] | High | M1/M4 | |
| Emoji objects | [V] `Sticker`, [D] "Stickers/Emojis" | Med | M4 | |
| Layer reorder | [D] "reorder layers"; `Layer Order` header p11 | Med | M4 | **UI not captured** |
| Layer visibility | [D] | Med | M4 | |
| Layer lock/unlock | [D] | Med | M4 | |
| Object selection independent of others | [V] | High | M1 | |
| Layer order preserved through save/load/export | [D] implied | Med | M5 | Our hard requirement |
| Multi-select | not evidenced | Low | — | Out of scope unless requested |

## E. Image & background

| Feature | Evidence | Confidence | Scope | Notes |
|---|---|---|---|---|
| Background replace (gallery) | [V] p03 `Replace`, Home `Gallery` | High | M1 | |
| Solid colour background | [V] Home swatches | High | M1 | |
| Gradient background | [V] Home gradient row | High | M1 | |
| Transparent background | [M] checkerboard, [V] Home swatch | High | M1 | First-class state |
| Crop | [V] `Crop` | Med | M4 | UI not captured |
| Resize | [V] `Resize` | Med | M4 | |
| Flip / rotate | [V] `Flip/Rotate` | Med | M4 | |
| Square Fit | [V] `Square Fit` | Med | M4 | Semantics [U] |
| Background effects | [V] `Effects` | Low | M4 | Effect list [U] |
| Image overlay + transform | [D] | Med | M4 | |
| Image opacity, borders, shadows | [D] partial | Low | M4 | |
| Max image size / resolution cap | [V] Settings `Resolution: No Limit` | Med | M4 | Meaning [U] |

## F. Shapes, stickers, emoji

| Feature | Evidence | Confidence | Scope | Notes |
|---|---|---|---|---|
| Shape library | [V] `Shape`, [D] "100+ shapes" | High (exists) / Low (contents) | M4 | Library contents not captured |
| Filled vs outlined shapes | [D] | Med | M4 | |
| Shape colour / stroke / width | [D] | Med | M4 | |
| Sticker library, 8 categories | [D] | Med | M4 | Contents not captured; **licensing-sensitive** |
| Sticker import | [D] "add any photo as overlay" | Med | M4 | |
| Emoji placement | [D] | Med | M4 | |

## G. Erase (text-behind-image)

| Feature | Evidence | Confidence | Scope | Notes |
|---|---|---|---|---|
| **Erase removes pixels of the selected text object** | [V] p20, [D] | **High** | M4 | **Preserved exactly. Not reinterpreted.** |
| Brush size / opacity / hardness | [V] `50 / 100 / 50` | High | M4 | |
| Brush vs eraser toggle | [V] two buttons, eraser active | High | M4 | Note: "eraser" is itself a brush mode |
| Full-screen modal, own top bar | [V] p20 | High | M4 | |
| Preview/original toggle (eye) | [V] eye icon | Med | M4 | Function [U] |
| Undo/redo inside erase | [V] dedicated undo/redo in modal bar | High | M4 | Separate history from main? [U] |
| Non-destructive mask storage | **our requirement**, not observed | — | M4 | We store a mask, never destroy text |
| Zoom-aware brush | **our requirement** | — | M4 | |
| Achieves "text behind image" | [D] | Med | M4 | Emergent effect of erasing, not a separate mask-over-image feature |

## H. Positioning & canvas

| Feature | Evidence | Confidence | Scope | Notes |
|---|---|---|---|---|
| Positioning grid + snapping | [V] grid icon; [D] "grid with snapping" | Med | M4 | **UI not captured** |
| Horizontal/vertical guides | [D] "flip overlay horizontally and/or vertically" (guides implied) | Low | M4 | |
| Alignment tools | [V] p11 six buttons | High | M4 | |
| Object flip | [D] | Med | M4 | |
| Pan Mode (one finger pan + pinch zoom) | [D] only | Med | M4 | |
| Pin Mode (pin background) | [D] only | Med | M4 | |
| Fit (reset canvas position) | [D] only | Med | M4 | |
| Canvas zoom / pinch | [D] | Med | M4 | |
| Nudge with step size | [V] `Step 10` + chevrons | High | M4 | |

## I. Projects, styles, recovery

| Feature | Evidence | Confidence | Scope | Notes |
|---|---|---|---|---|
| Save project | [V] Projects row, [D] | High | M5 | |
| Autosave | [V] `Autosaved` tile | High | M5 | |
| Open project | [V] project tiles | High | M5 | |
| Duplicate project | [D]? not explicit | Low | M5 | |
| Rename project | not evidenced | Low | M5 | |
| Saved text styles | [V] `Style` Home section + rail tool | High | M5 | |
| Style create/apply | [V] tiles | Med | M5 | |
| Style import/export | not evidenced | Low | M5 | Our addition |
| Project import/export (Data → Export/Import) | [V] Settings | High | M5 | Format [U] |
| Automatic recovery after crash | [D] implied by autosave | Med | M5 | |
| Interrupted-save safety | — | — | M5 | Our requirement |

## J. Export

| Feature | Evidence | Confidence | Scope | Notes |
|---|---|---|---|---|
| JPEG export | [D], [V] export slot | High | M5 | |
| PNG export | [D] | High | M5 | |
| WebP export | [D] | High | M5 | |
| PDF export | [D] Play release note "PDF export" | Med | M5 | UI not captured |
| Export options UI | **not captured** | Low | M5 | Must design; see `M0-11` Q6 |
| Fast share (recent apps) | [D] | Med | M5 | |
| High-res export without one giant bitmap | — | — | M5 | Our requirement, tiled |

## K. Application-level

| Feature | Evidence | Confidence | Scope | Notes |
|---|---|---|---|---|
| Dark mode toggle | [V] Home | High | M1 | Light palette [U] |
| Offline core editing | [D] implied | — | all | Our hard requirement |
| Multilingual | [D] | Med | M7 | |
| Analytics / ads / IAP | [V] Play "Contains ads / In-app purchases" | High | — | **Explicitly excluded** from ours |
| Subscriptions / Shop | [V] Settings | High | — | **Excluded** |

---

## Summary counts

| Bucket | Count |
|---|---|
| Features with **High** confidence (observed) | ~48 |
| Features **documented but not observed** (Med) | ~30 |
| Features **inferred / low** confidence | ~20 |
| Brief-requested features the reference **does not evidence** | 5 (multiple outlines, multiple shadows, multi-stop gradient, gradient-on-stroke, mesh warp) — all scoped as **our own extensions** |
| Features deliberately out of scope | ads, IAP, subscriptions, analytics, multi-select |

The five "does not evidence" rows matter: the brief lists them as requirements *and* asks me not to invent reference behaviour. They are therefore implemented as **Glyphsmith features**, documented as extensions, never described as Add Text parity work.
