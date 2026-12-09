# MILESTONE 2 — First editor implementation

**Source status: implemented, pending Android build and device verification.**
Last updated: 2026-12-09.

## Implemented in source

- [x] Independent document and text-layer model with versioned JSON shape.
- [x] Home background swatches, gradient presets, gallery entry, autosave tile, and style presets.
- [x] Square editor canvas with transparency checkerboard and grid overlay.
- [x] Background solid color, gradient, and photo URI.
- [x] Text add/edit, object selection, drag positioning, duplicate, and delete.
- [x] Seven-slot top bar: back, grid, undo, add, redo, styles, export.
- [x] Eighteen-tool contextual rail and first-pass property panels.
- [x] Text size, system typeface choice, emphasis, alignment, color, opacity, outline, highlight, background box, spacing, position, rotation, perspective presets, bend, extrusion, shadow, and gradient.
- [x] JSON project persistence and debounced local autosave.
- [x] Undo/redo snapshots for command-based edits and completed drag gestures.
- [x] Grid snapping preference stored locally.
- [x] Photo selection through Android's document picker with persistable URI permission.
- [x] PNG renderer/export through Android's document-creation picker.
- [x] No network permission; no analytics, advertising, or billing dependencies.

## Explicitly incomplete

- [ ] Freehand eraser masks; current Erase panel removes the selected object.
- [ ] Text texture/image fill; current Texture panel selects the canvas background.
- [ ] Full vector shapes and sticker library; current shapes/stickers are basic glyph/emoji text layers.
- [ ] Advanced perspective mesh and true 3D camera transform; current transforms are approximate.
- [ ] Custom font import, font manager, favorites, and downloadable font catalogue.
- [ ] Multiple named projects, editable project import/export, and project gallery thumbnails.
- [ ] Image crop/resize/flip/rotate/square-fit controls.
- [ ] Dedicated style library and saved custom styles.
- [ ] Full device screenshot parity audit against all reference screens.

## Verification ledger

| Gate | Status |
|---|---|
| Source written | Implemented |
| Conflict-marker scan | Clean after resolving workspace index conflicts |
| `:core:test` in this run | Pending CI |
| `:app:assembleDebug` in this run | Pending CI |
| APK artifact + SHA-256 | Pending CI |
| Signing certificate fingerprint | Pending CI |
| Fresh install / launch | Not performed |
| Editing / autosave / export on device | Not performed |

Do not describe this milestone as built or device-verified until the corresponding evidence is recorded here.

## Clean-room statement

The implementation is independently written. The app's observable design and workflows are the product specification; third-party source code, Smali, proprietary assets, and private implementation details are not copied into Glyphsmith.

## CI run 13 — 2026-12-09

- Result: dependency-resolution failure before compilation or test execution.
- Cause: Maven Central returned HTTP 429 for Kotlin and transitive dependency POMs.
- `:core:test` did not execute; `:app:assembleDebug` was skipped by the workflow dependency.
- This is an infrastructure/repository throttling failure, not evidence of a source compile or unit-test failure.
- Added Google's Maven Central mirror ahead of Maven Central in plugin and dependency repository lists. Re-run CI to validate the mitigation and expose any real compiler/test failures.
