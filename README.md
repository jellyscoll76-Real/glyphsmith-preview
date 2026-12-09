# BanaText

An independent, open-source Android text and image editor.

BanaText is a clean-room recreation of the observable Add Text 12.8.2 experience, implemented independently in Kotlin and Jetpack Compose. The reference screenshots and the 23-screen audit in docs/M0-02-interface-audit.md define the product requirements. The application does not use Add Text source code, Smali, proprietary assets, fonts, or binaries as its implementation foundation.

- Android application ID: dev.banatext.app
- Version: 0.2.0-preview (version code 2)
- Primary language: Kotlin
- UI: Jetpack Compose / Material 3 primitives
- Storage: app-private BanaText project files plus exported images in Pictures/BanaText
- Network: no INTERNET permission, no analytics, ads, subscriptions, or billing

## Reference-first UI inventory

The reference audit covers:
- Home: Background, Projects, Saved Images, Style.
- Settings: Data, Max image size, Support, About.
- Editor: seven fixed top slots, square checkerboard canvas and 18-item contextual tool rail.
- Tool panels: Style, Font, Format, Color, Stroke, Highlight, Background, Spacing, Position, 3D Rotate, 3D, Perspective, Bend, Shadow, Gradient, Texture, Opacity.
- Erase workspace: its own four-slot top bar and brush/eraser controls.

The tool rail appears only when a layer is selected. The selected layer shows handles on the canvas; the editor does not insert a separate Edit/Copy/Delete toolbar. Tool panels are inline, and the canvas is resized/recentered above them.

## Current implementation

- BanaText app identity, launcher icon, package and version.
- Home background palette, checkerboard, gradient previews, gallery/recent-media rail, projects with local thumbnails, Saved Images rail, and effect-preview cards.
- Settings with JSON project import/export, image resolution, support, and About/licensing entries.
- Editable text layers with canvas hit testing, direct dragging, eight selection affordances, delete/edit/copy/rotate/scale/resize actions, and a separate perspective-handle mode.
- Seven-slot editor top bar and horizontally scrolling 18-tool rail, automatically scrolling the selected tool into view.
- Inline text entry/editing (no text-entry dialog).
- Font, formatting, color, stroke, highlight, background, spacing, position, 3D rotate, depth, perspective, bend, shadow, gradient, texture, opacity and erase panels.
- Private font import and custom typeface rendering.
- Private texture import and cached bitmap shader rendering.
- Persisted erase strokes with brush size, opacity, hardness and brush/eraser modes.
- Offline project JSON persistence, autosave and per-project thumbnails.
- PNG export to a user-selected location and a second copy in Pictures/BanaText.
- Effect registry with typed descriptors; user-installable declarative .glyphfx packs are the next extension milestone.

## Honest gaps

- The currently implemented perspective panel changes a lightweight transform; it is not yet a full projective four-corner mesh warp.
- Shape and sticker layers are not yet a full vector/object library.
- Background crop/resize/flip controls are not all wired to an image transform model.
- Font categories/favorites and the complete font catalogue need their own persistent library index; system fonts and imported custom font files work as the first slice.
- Style panel behaviour, grid panel details and some export/project-management options are still being refined against the reference audit.
- No 100% visual-parity claim is made until the current APK is installed and compared on the same device against the source screenshots.

## Clean-room rule

The Add Text application is a product-behaviour and visual reference only. All BanaText UI, icons, model, renderer, app code and included previews are independently authored. Public libraries may be used only with their own compatible license and attribution. Never transplant Add Text code, Smali, proprietary fonts or images into this repository.

Open-source research notes:
- docs/architecture/OPEN-SOURCE-EDITOR-RESEARCH.md
- docs/architecture/EFFECT-PLUGIN-ARCHITECTURE.md
- docs/design/HOME-SCREEN-VISUAL-AUDIT.md

## Build

Requirements: JDK 17, Android SDK/build-tools matching Gradle configuration.

Run ./gradlew :core:test and ./gradlew :app:assembleDebug.

GitHub Actions runs core JVM tests, builds the universal debug APK, reports SHA-256 and signing certificate fingerprint, and uploads banatext-debug-apk.

## Project files and extension model

Editable projects use the .banatext extension internally. The interchange JSON uses the versioned document schema. Project files and imported fonts/textures are stored in app-private storage.

Effects use a registry and typed parameter descriptors. .glyphfx packs are planned as data-only packages containing validated parameters and supported render operations; downloaded packs will never execute DEX, JAR, native code, or scripts. New executable rendering algorithms are added as reviewed Kotlin modules and require a new APK build.

## Licensing

BanaText code is Apache-2.0 (see LICENSE). Third-party dependencies and notices are tracked in LICENSES.md. BanaText is not affiliated with or endorsed by Add Text or its publisher.
