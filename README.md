# Glyphsmith

**An independent, open-source Android text-on-image editor.**

Glyphsmith is a clean-room Android application built from scratch. Its product-design goal is to recreate the familiar interaction model of Add Text-style editors—home background/style choices, a square editing canvas, a seven-slot command bar, a contextual horizontally scrolling tool rail, and direct text-object editing—without copying third-party source code, Smali, proprietary assets, fonts, or libraries.

The current application ID is an interim development identifier: `dev.glyphsmith.preview`. It is not the final package name or brand identity.

## Current implementation snapshot — 2026-12-09

The first real editing slice is now implemented in source:

- Home screen with solid background swatches, gradient presets, gallery import, autosaved-project access, style presets, settings, and About/licenses.
- Square canvas with transparency checkerboard, letterbox, background color/gradient/photo, grid overlay, selectable text objects, and drag-to-position.
- Seven-slot editor top bar with back, grid, undo, add layer, redo, styles, and export.
- Eighteen horizontally scrolling tools: Style, Font, Format, Color, Stroke, Highlight, Background, Spacing, Position, 3D Rotate, 3D, Perspective, Bend, Shadow, Gradient, Texture, Opacity, and Erase.
- Text entry/editing, duplicate/delete, system font families, bold/italic/underline/strike, alignment, size, color, opacity, stroke, highlight, background box, spacing, rotation, perspective presets, bend, extrusion depth, shadow, and gradient fill.
- Offline document JSON storage, debounced local autosave, undo/redo snapshots for editing actions, grid-snapping preference, photo background import, and PNG export from the document renderer.
- No analytics, advertisements, subscriptions, or `INTERNET` permission.

**Important verification status:** this source has not yet passed an Android Gradle build in CI and has not been installed or exercised on a physical device. The feature list above describes implemented source paths, not a verified APK. The next gate is GitHub Actions `:core:test` and `:app:assembleDebug`, then install and interaction checks on a real Android phone.

## Known gaps (not hidden)

- Erase is currently an object-removal action; freehand pixel-mask erasing is not implemented.
- Texture currently routes to selecting a canvas background image; text/image texture fill is not implemented.
- Shapes and stickers are represented by basic text glyphs/emoji; there is no full vector-shape or sticker library yet.
- 3D rotation and perspective are lightweight transforms, not a full perspective mesh renderer.
- Bend uses a simple curved text baseline; advanced wrap/warp controls are not implemented.
- Font choices currently use Android system typefaces. There is no custom-font browser, font downloads, or bundled font collection.
- Project storage currently keeps a single autosave document; named projects, multi-project browsing, import/export of editable project files, and style-library management remain future work.
- No final visual-parity claim is made until side-by-side device captures are compared against the reference screens.

## Clean-room boundary

Reference material is used only to understand observable layout, behavior, and product requirements. Glyphsmith uses independently written Kotlin/Compose code and independently created UI elements. Do not copy Add Text source code, decompiled classes, Smali, proprietary libraries, fonts, images, icons, or other protected assets into this repository. Any future third-party dependency or bundled font must have a compatible license and its notices must be retained.

The version-matched public decompilation previously inspected is **not** byte-identical to the exact APK uploaded by the user. It is only a separately sourced reference build. The original uploaded APK, when available, remains the authority for claims about that particular file. Neither reference archive is a code foundation for Glyphsmith.

## Architecture

- `core/` — pure Kotlin/JVM primitives and tests.
- `app/` — Android application, Compose UI, document model, canvas renderer, local storage, and import/export.
- `docs/` — reference audit, UI measurements, roadmap, licensing notes, and verification ledger.
- `licenses/` — notices for third-party components and future bundled assets.

The app is offline-first. Canvas rendering and project storage run locally on the device.

## Build

Prerequisites: JDK 17, Android SDK platform/build-tools matching the Gradle configuration, and network access to Google Maven/Maven Central on first build.

```sh
./gradlew :core:test
./gradlew :app:assembleDebug
```

The repository CI workflow runs the core JVM tests, assembles a universal debug APK, records its SHA-256 and signing-certificate fingerprint, and uploads the APK as a workflow artifact.

## Licensing

Project code is Apache-2.0 (see `LICENSE`). Third-party components and notices are tracked in `LICENSES.md`. No Add Text proprietary code or assets are included.

Glyphsmith is not affiliated with or endorsed by Add Text (`com.nand.addtext`) or its publisher.

## Home-screen rebuild — 2026-12-09

The first fidelity pass now follows the supplied Add Text home screenshot more closely: a palette/checkerboard rail, gradient previews, permission-aware recent media, real autosave/project thumbnail cards, white selected style tab, effect-specific style previews, and thin horizontal rail indicators. The previous footer copy and generic Aa placeholder cards are removed.

Photo-library access is optional and requested only when the user taps the photo-access affordance. The app declares Android media read permissions; it still has no network permission.

Recent project previews are rendered locally and stored alongside each project. Tapping a recent media thumbnail creates a new document with that image as its background. Tapping a project opens its saved editable document.

See:
- docs/design/HOME-SCREEN-VISUAL-AUDIT.md
- docs/architecture/OPEN-SOURCE-EDITOR-RESEARCH.md
- docs/architecture/EFFECT-PLUGIN-ARCHITECTURE.md

**Verification:** this home-screen rebuild is source-complete but still needs a fresh GitHub Actions build and a device screenshot comparison. The earlier run #16 APK predates this redesign and must not be used as evidence of home-screen parity.
