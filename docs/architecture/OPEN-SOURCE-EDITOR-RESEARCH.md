# Open-source Android editor research

Reviewed: 2026-12-09

## Decision

No publicly available project found in this review is a drop-in Add Text 12.8.2 replacement. A generic photo editor will not reproduce Add Text's home screen, text-specific settings layout, effect cards, or navigation by itself. Glyphsmith therefore keeps its own product UI and document model, while using mature public projects as technical references and selectively adopting independently useful, properly licensed components only after dependency and license review.

## Candidate 1 — ImageToolbox

Repository: https://github.com/T8RIN/ImageToolbox
License: Apache-2.0 (root LICENSE and the inspected markup-layer source files).
Technology: Kotlin / Jetpack Compose Android app.
Maintenance: repository history showed recent commits on December 8, 2026, at the time of review.

The most relevant source is its feature/markup-layers module. The inspected MarkupLayer.kt model covers:
- text, picture/image, sticker and shape layer types;
- layer scale, rotation, flips, offsets, alpha, visibility and bounds;
- text font, size, decorations, alignment, outline and geometric transform;
- shadow, gradient fills, background gradients and grouped layers.

Relevant source:
- https://github.com/T8RIN/ImageToolbox/blob/master/feature/markup-layers/src/main/java/com/t8rin/imagetoolbox/feature/markup_layers/domain/MarkupLayer.kt
- https://github.com/T8RIN/ImageToolbox/blob/master/feature/markup-layers/src/main/java/com/t8rin/imagetoolbox/feature/markup_layers/data/utils/LayersRenderer.kt
- https://github.com/T8RIN/ImageToolbox/tree/master/feature/markup-layers/src/main/java/com/t8rin/imagetoolbox/feature/markup_layers/presentation
- https://github.com/T8RIN/ImageToolbox/blob/master/ARCHITECTURE.md
- https://github.com/T8RIN/ImageToolbox/blob/master/LICENSE

Why not import the entire module directly: its build file uses ImageToolbox convention plugins (image.toolbox.library, image.toolbox.feature, image.toolbox.hilt, image.toolbox.compose), and the domain model imports ImageToolbox-specific core image, gradient, outline and font settings models. It is not a stand-alone Gradle module that can be added to Glyphsmith with one dependency. Recreating the useful separation (layer domain model, render pipeline, presentation controls) in Glyphsmith is safer and keeps our dependency graph small. Any future code copied or adapted from Apache-2.0 source must retain its notices/license, mark modified files, and include applicable NOTICE attribution.

## Candidate 2 — PhotoEditor Android library

Repository: https://github.com/burhanrashid52/PhotoEditor
License: MIT, as documented in its project documentation.
Technology: Android PhotoEditorView/View-based integration, not a native Compose editor screen.
Documented features: paint/brush, text, filters, emoji, stickers, undo/redo, typeface configuration and text shadow/style APIs.

Relevant links:
- https://github.com/burhanrashid52/PhotoEditor
- https://burhanrashid52.github.io/PhotoEditor/
- https://burhanrashid52.github.io/PhotoEditor/getting-started/

Why not adopt it as the whole editor: it provides an editing View/engine, not the Add Text home screen, project/media rails, style cards or tool-panel interaction. Its integration would require a View interop surface inside Compose and a compatibility pass for the effect behavior Glyphsmith needs. It remains a possible future adapter for brush/sticker capabilities, not the current UI foundation. The README/API surfaced in this review documents custom typefaces, text style, shadows and simple shapes; it does not establish full Add Text-equivalent typography or 3D feature parity.

## Candidate 3 — PixelPerfect PhotoEditor

Repository: https://github.com/ProHussain/PixelPerfect-PhotoEditor

The README advertises filters, text, stickers, gradients, crop and overlays, but the inspected repository is Java-centric, its Kotlin migration is marked as in progress, and its visible release history is old. It is not a better foundation than the first two options.

## Glyphsmith implementation direction

- Keep the Add Text-inspired product layout independently authored in Compose. Product fidelity is driven by the supplied screenshots and observable workflows, not by adopting another application's home screen.
- Use a reusable layer graph and a dedicated renderer with explicit render passes (background, images, shape, text, selection handles, export).
- Separate tool panels from rendering. Each tool edits a typed property model; renderers consume immutable document snapshots.
- Make built-in effects register through an effect registry.
- Support safe, declarative .glyphfx effect packs (JSON manifest + validated parameters + supported render operations) so users can add presets/effect definitions without downloading executable code.
- Allow additional Kotlin effect modules to register at build time for advanced effects that need custom rendering code.
- Do not load arbitrary downloaded executable code into the app. Declarative packs are the safe no-app-update extension path; new custom algorithms require an app/module build and verification.

## Attribution and licensing

No third-party source file or proprietary Add Text asset is transplanted into the current implementation by this research update. If a future change adopts ImageToolbox code, preserve Apache-2.0 headers/notices, mark changes, and include the license and applicable NOTICE. If it adopts PhotoEditor code, include the MIT copyright and permission notice.
