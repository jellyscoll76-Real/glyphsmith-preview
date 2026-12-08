# M0-05 — Independent Android Architecture Proposal

**Status:** proposed design, not yet implemented. Nothing here has been built or benchmarked — performance claims live in `M0-08` and are targets unless measured.
**Naming:** all identifiers use the temporary internal codename **Glyphsmith**; no brand, package ID or icon is final. Proposed development identifier: **`dev.glyphsmith.app`** (explicitly temporary, must be re-decided after name-availability check before any release or external CI artifact is published).

---

## 1. Design principles

1. **Familiarity over novelty** — mirror the reference interaction model (`M0-02`): absent rail until selection, context rail of styling tools, inline panels, no styling dialogs.
2. **Non-destructive editing** — every creative act is a parameter or a mask on an object; nothing is baked destructively into a project. Export bakes, never the project.
3. **Offline-first** — no network dependency for any core editing path. Network is used only (and only if the user opts in) for font-pack downloads; those must fail gracefully.
4. **Performance is a feature** — measured on low-end hardware (`M0-08`); no "fast on emulator" claims.
5. **Open-source hygiene** — Apache-2.0 for our code; every adopted dependency/asset licence reviewed (`M0-06`); full OSS notices shipped in-app and in repo.
6. **JVM core is scaffolding, not destination** — a pure Kotlin module for model/logic is used to build and test quickly; the deliverable is the Android app.

---

## 2. Module layout (Gradle multi-module)

```
glyphsmith/
├── build.gradle.kts               (root)
├── settings.gradle.kts
├── gradle.properties              (org.gradle.jvmargs=-Xmx3g -Dfile.encoding=UTF-8)
├── core/                          # PURE Kotlin/JVM — no Android deps
│   └── src/main/kotlin/dev/glyphsmith/core/
│       ├── document/              # Document, Layer, ObjectModel, ids
│       ├── text/                  # TextRun model, style cascade, metrics contracts
│       ├── transform/             # affine + perspective matrices, bend/curve maths
│       ├── effects/               # effect parameter model + validation (pure maths only)
│       ├── erase/                 # mask raster ops (on IntArray buffers)
│       ├── history/               # command pattern, undo/redo stacks
│       ├── io/                    # project (de)serialisation, schema migrations
│       └── geometry/              # AABB, quad, hit-testing, handles
├── renderer/                      # Android module — rasterisation
│   └── .../render/                # draws Document → Canvas/Surface
├── app/                           # The Android application
│   ├── src/main/java/dev/glyphsmith/app/
│   │   ├── ui/                    # Compose chrome: top bar, rail, panels
│   │   ├── canvas/                # EditorCanvas (SurfaceView/TextureView or Compose)
│   │   ├── tools/                 # one Tool per rail item, emits EditCommands
│   │   ├── projects/              # repository, autosave, import/export
│   │   ├── fonts/                 # FontRegistry (bundled + imported + future packs)
│   │   ├── export/                # JPEG/PNG/WebP/PDF writers
│   │   ├── onboarding/            # first-run, sample projects
│   │   └── licenses/              # OSS + font licence screen
│   └── src/main/assets/fonts/…
├── core-testing/                  # shared test fixtures (pure JVM)
└── app/src/androidTest/…          # device tests & perf harness
```

**Dependency rule:** `core` depends on **nothing** outside `kotlin-stdlib` + `kotlinx.serialization`. `renderer` depends on `core` + Android graphics. `app` depends on both. CI builds and tests `core` on every commit; `app` assembles on the build host (`M0-09`).

**Why not one module:** a monolith App module cannot be unit-tested headlessly for the parts that carry the most risk (undo/redo, transform maths, serialisation round-trip, erase masks). Splitting costs one `settings.gradle.kts` entry and buys a fast, always-green signal.

---

## 3. Document model (core)

```kotlin
data class Document(
    val formatVersion: Int,          // project schema, starts at 1
    val canvas: CanvasSpec,          // size + background (solid/gradient/image/transparent)
    val layers: List<Layer<*>>,      // ordered back-to-front
    val selection: SelectionState,   // NON-PERSISTED
)

sealed interface Layer<T : LayerContent> {
    val id: LayerId
    val name: String
    val transform: Affine2D        // translate/rotate/scale/skew, centre-anchored
    val opacity: Float             // 0..1
    val blendMode: BlendMode
    val visible: Boolean
    val locked: Boolean
    val content: T
}

data class TextLayer(
    val runs: List<TextRun>,       // rich text: per-run style deltas
    val baseStyle: TextStyle,      // family, size, weight, italic, underline, strike
    val tracking: Float, val lineSpacing: Float,
    val alignment: Alignment,
    val wrapBox: RectF,            // wrap width, resizable via mid-side handles
    val effects: TextEffects,      // editor-facing effect stack
    val eraseMask: RasterMask?,    // see §9
) : LayerContent

data class ImageLayer(val source: ImageRef, val crop: Quad? /*…*/) : LayerContent
data class ShapeLayer(val shape: ShapeRef, val fill: FillSpec, val stroke: StrokeSpec) : LayerContent
```

**Rich text** is a list of `TextRun(text, styleDelta?)` — this is what the reference's per-word/per-part styling `[D]` maps onto later without a model change (`TextRun` already carries the delta).

**Edit model:** all mutations are `EditCommand`s with `apply(doc)` / `revert(doc)`:

```kotlin
sealed interface EditCommand {
    val label: String
    fun apply(state: DocumentState): DocumentState
    fun revert(state: DocumentState): DocumentState
}
```

Two flavours, chosen per operation:

| Flavour | Use for | Memory |
|---|---|---|
| **Inverse commands** (store deltas, e.g. `SetOpacity(layer, 0.8 → 0.4)`) | scalar edits, slider drags (coalesced), reorder, delete | O(1) per command |
| **Snapshots** (copy the affected subgraph) | structural ops where inverse maths is fragile | bounded — only affected layer |

Slider drags are **coalesced** into one command per gesture (begin/end from the UI layer), so dragging "Depth" for 300 ms is one undo entry, not 90.

**Undo/redo:** stack capped by *bytes*, not count (default 64 MB budget, configurable). Evicting oldest entries preserves "unlimited" feel on small documents while bounding memory on huge ones. Document this honestly in Settings — the reference's `[D]` "unlimited undo/redo" claim is not something we can or must replicate bit-for-bit.

---

## 4. Rendering strategy

Two candidates considered; recommendation and reasons.

| Approach | Verdict |
|---|---|
| **A. Compose `Canvas { drawText/… }` for the artwork too** | Rejected for the artwork surface. `Canvas` in Compose is retained-in-composition; a dragging slider would recompose state-driven draw calls per frame without a retained raster layer — workable, but every effect re-rasterises naively and 60 fps on a low-end device is at risk of jank during erase-brush strokes. |
| **B. Custom Android `View` in `SurfaceView`, Compose only for chrome** | **Recommended.** The artwork surface gets a retained raster cache, dirty-rect invalidation, and an optional `Choreographer`-paced draw loop. Compose handles the panel/rail/top-bar chrome, where recomposition cost is trivial. |

**Architecture B in detail:**

```
EditorSurface (SurfaceView, hardware accel)
   ├─ DrawThread: Choreographer frames → Renderer.draw(doc, caches, viewport)
   ├─ Raster caches (LRU, per layer): prerendered TextLayer bitmap + effects applied
   ├─ Dirty rect tracking: slider drag invalidates only the object bounds
   ├─ Pan/zoom: viewport transform applied at draw time — cached rasters are NOT
   │  re-rendered on zoom (they are scaled); re-rasterised only at rest / on pinch end
   └─ Erase brush: dedicated low-latency path, draws into the layer's mask buffer
```

**Rendering the hard parts, honestly:**

| Effect | Implementation | Risk |
|---|---|---|
| Text + tracking + line spacing | `Canvas.drawText`, custom glyph-run iteration | Low — this is commodity |
| Bold/italic/underline/strike | Paint flags + font selection; strike/underline via `Path` | Low |
| Stroke | `Paint.style = STROKE`, width, colour; rounded/bevel joins | Low |
| Highlight | Behind-text fill of glyph advances (rounded rect per run) | Low |
| Object background box | Rounded rect fill behind run | Low |
| Shadow | Android `Paint` shadow layer (`setShadowLayer`) for simple case; for blur>0 on large text, pre-blur via `RenderScript` is banned (deprecated) — use `BlurMaskFilter` on a bitmap pass | Medium — blur on big glyphs needs profiling |
| Gradient fill | `LinearGradient`/`RadialGradient` shader on `Paint.shader` | Low (2-stop) |
| Texture fill | `BitmapShader`, `REPEAT`/`CLAMP` | Low |
| Opacity | layer row saved with `saveLayer(alpha=…)` — hardware layer | Low |
| Blend with background | `PorterDuff.Mode` mapped from blend set; limited fidelity vs full PDF blend set | Medium — cap blend modes to the set PorterDuff supports natively; extended set = future work |
| **3D rotate (vertical/horizontal/2D)** | `Camera` + `Matrix` (platform API) applied at draw time | Low-Medium |
| **Bend / curve** | per-glyph `translate+rotate` along arc; arbitrary curve via quadratic Bézier offsets; 2000-px-wide text glyph count bounds cost | Medium — needs measuring with real fonts |
| **Perspective** | 4-corner `Matrix` cannot be produced by affine; use manual projection onto `Path` or draw text into offscreen bitmap + mesh-warp via `BitmapShader` + 16-slice approximation **or** `OpenGL ES` if profiling demands | **High risk** — prototype first |
| **Erase mask** | `RasterMask` per layer (§9) | Medium — memory + correctness |
| Blend modes beyond PorterDuff | custom shader — explicitly out of scope initially | — |

**OpenGL ES is a last resort,** not a foundation. We need it only if the perspective/mesh warp cannot hit 60 fps on low-end via rasterised warp. Keep the renderer interface (`Renderer`) free of GL types so an ES-backed path can slot in behind it without touching UI/model.

---

## 5. The tricky layers: transforms

- **Affine** (translate/rotate/scale/flip/2D skew, 3D-rotate-as-fake-skew): 3×3 matrix in `core` (`Affine2D`), unit-tested exhaustively (round-trip identity, composition order, hit-testing transformed bounds).
- **Perspective:** a 3×3 projective matrix or a bilinear quad warp. Represent corners in document space; hit-test via point-in-quad (two triangle tests). The "4-corner" handle mode (p14) is exactly this: the four corners of the selected object's quad are directly draggable. Presets (the four glyph buttons in p14) are canned quads; `RESET` restores identity.
- **Hit-testing** always in *object local space*: inverse-transform the touch point; handles sizes in screen px regardless of zoom (constant-hit-target rule).
- **Text re-layout** happens on: font change, size change, tracking/line-spacing change, wrap-width change, run change. Cached layout (`TextLayout` analogue) invalidated only then — never per frame.

---

## 6. Effects architecture

`TextEffects` is a flat parameter bag, every field with a default and validation range, all editable independently — matching the panel-of-sliders UI:

```
fill:        SolidGradient(stops, angle) | TextureRef(bitmap, scale, offset)
stroke:      {color, width, join}
outlines[]:  [{color, width, join}]        // our extension; ships as list
shadows[]:   [{color, opacity, blur, offsetX, offsetY, direction?}]  // list; UI exposes one + "add"
highlight:   {color, opacity, padding}
box:         {color|none, opacity, roundCorner, padding}
depth3d:     {enabled, depth, darken, color?}
rotate3d:    {vertical, horizontal, twoD}  // degrees
perspective: {quad: 4×Vec2}
bend:        {amount, mode: arc|wave|circle}
opacity:     Float
blend:       PorterDuff-mapped enum | null
erase:       MaskRef
```

Effects apply in a **fixed, documented order**: box → highlight → shadow(s) → depth3d → fill (solid/gradient/texture) → stroke → outlines → opacity → erase mask. Fixed order avoids "what does this do" bugs and makes screenshots reproducible. Order changes are a *document change*, versioned with the project schema.

**Non-destructive guarantee:** effects are parameters; `revert` is just re-setting them. Only rasterisation at export bakes anything.

---

## 7. Project file format (`.glyphsmith`)

Requirements: human-inspectable, merge/diff friendly where possible, safe against interrupted writes, migrations.

**Format:** ZIP container:

```
project.glyphsmith (zip)
├── document.json        # schema v1: canvas, layers, effects, masks refs
├── images/<sha256>      # content-addressed source photos/backgrounds
├── fonts/<sha256>       # copies of *imported* user fonts actually used (OFL note: only if needed)
├── masks/<layerId>.png  # erase masks, 8-bit grey, same size as layer bounding box
└── thumbnails/preview.jpg
```

**Safety:** write to `*.tmp`, fsync, atomic rename. Autosave writes a rolling `autosave.glyphsmith` alongside; crash recovery on next launch offers it — directly answering the reference's `Autosaved` tile `[V p01]` with a documented mechanism.

**Versioning:** `formatVersion` in `document.json`; `core` ships `Migration` chain (`1→2→…`). Forward-compat: unknown keys must be *preserved* on round-trip (write them back) so a newer file opened in an older build doesn't lose data silently.

**Size ceiling:** soft cap 256 MB / mask dimension 4096 px — large enough for real work, small enough to keep autosave cheap.

---

## 8. Font subsystem

See `M0-07` in full. Architecture touch-points:

```
FontRegistry
 ├─ BundledSources   (assets/fonts/ofl/*.ttf)  — indexed at first run, cached
 ├─ ImportedSources  (app-private files/imported) — validated, de-duplicated by sha256
 └─ PackSources      (future: downloaded packs, .glyphpack zips, manifest+dlv)  — NOT in v1
```

- Loading via `Typeface.createFromFile` + LRU of instantiated `Typeface`s; cap ~32 live faces.
- Validation on import: read `name`/`head` tables, TTF/OTF magic, minimum glyph coverage; reject variable-font `fvar` builds unless deliberately supported (they are — record in licence file).
- `My Fonts` tab = union of ImportedSources. `Favorites` = starred ids persisted in DataStore.
- Subset at *import* time is possible with fonttools offline tooling for CI-curated bundled fonts (`M0-07` §7) — never silently subset user fonts.

---

## 9. Erase mask internals

The reference finding (`M0-02` §6.17) is preserved: **Erase pixels are deleted from the selected text object**.

Storage: `RasterMask` = single-channel alpha buffer sized to the layer's *raster bounds* (bounding box at 1× when rasterised). `255` = keep, `0` = erased. Brush paints `0`; "eraser" brush mode paints `255` back (i.e. in our UI it is better named **restore** — but the reference's two modes are brush/eraser, we keep that labelling).

- Bounds grow when the user paints near edges? No — mask is allocated at raster time for the *current* bounds; expanding paint beyond bounds is clamped (document as known limitation, revisited if usability testing demands).
- Render: `Paint.xfermode = PorterDuff.Mode.DST_IN` with mask as shader, applied to the cached layer bitmap.
- Export: mask is applied at export; the project keeps the mask so the user can re-erase later.
- **Not implemented as**: background masking, layer stack masking, "cutout" of the photo — all rejected per the preserved finding.

---

## 10. Dependencies (architecture-relevant; full audit in M0-06)

`core`: `kotlinx-serialization-json` (Apache-2.0). No Android. No crypto.
`renderer`/`app`: `androidx.compose.material3`, `androidx.lifecycle`, `kotlinx-coroutines`, `androidx.datastore-preferences`. **No Compose Modifier extensions, no third-party UI kits, no Coil** (we load bitmaps via `BitmapFactory` with explicit bounds — fewer deps, predictable memory). PDF: `PdfDocument` (platform) initially; reconsider only if export fidelity demands (see `M0-11` Q6). Optional later: `androidx.documentfile` (Apache-2.0) for SAF-based font import.

---

## 11. Build & verification hooks baked into the design

- `versionName`/`versionCode` in root `build.gradle.kts`, single source, surfaced in Settings `About` and in export metadata.
- Signing: separate `debug` (local debug keystore, never committed) / `release` (Play upload key — never in repo or env logs); consistent release keystore across updates via CI secret `keystore.b64`.
- CI gates: (1) JVM `core` tests — blocking; (2) `assembleDebug`; (3) lint (no errors); (4) `assembleRelease` on tags; (5) artifact upload + signature verification step (`apksigner verify --print-certs`) whose output is pasted into the milestone verification note.
- Every milestone that ships an APK must produce `MILESTONE-<n>-VERIFICATION.md` with the APK link, versions, ABI, build type, tests run, and known gaps — see `M0-10` §4.

---

## 12. Alternatives explicitly rejected

| Alternative | Why rejected |
|---|---|
| Flutter / Compose Multiplatform | Adds a second rendering stack for no user-visible gain here; Android-native matches low-end performance goals and keeps the APK small |
| React Native | Bridge overhead for a canvas-heavy editor; rejected |
| Full OpenGL ES renderer | Premature; only if profiling proves raster warp insufficient |
| SVG internally (import) | Interesting later; out of scope for M1–M4 |
| Reuse of Add Text assets/icons | Forbidden by the brief |
| GPL/AGPL dependencies | License incompatibility with an open-source, bundled-font Android app — see M0-06 |
