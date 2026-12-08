# Glyphsmith

**An independent, open-source Android text-on-image editor.**

> ⚠️ **Preview status.** Glyphsmith is in early development (Milestone 1). The
> internal codename is temporary and no public name, package ID, logo or visual
> identity has been finalized. The application ID used in builds so far
> (`dev.glyphsmith.preview`) is an **interim development identifier**; changing
> it later will require uninstalling this build and reinstalling the renamed
> one. Nothing here should be published or used as a permanent identity yet.

Glyphsmith recreates the *observable* editing experience of mainstream
text-on-photo editors — inline text editing, a contextual property rail, rich
typographic styling, non-destructive editing and offline operation — while being
implemented independently from the ground up. It does **not** reproduce any
proprietary source code, assets, trademarks, or branding of any third-party
product.

## What works today

A **preview application shell** (not an editor yet) is implemented and demonstrated
by this build:

- Original launcher (Home) with two clearly labeled preview paths and an
  About/licenses screen.
- Familiar seven-slot top bar (back, grid, undo, +, redo, style, export) drawn
  with original icons. Back and **Grid (canvas overlay toggle)** are functional;
  undo/redo are intentionally disabled; all other slots report themselves as
  placeholders when tapped.
- Dark editing workspace with the audited square, vertically centered canvas
  (checkerboard transparent-background indicator, #505050 letterbox).
- Empty-editor state (Add Layer / Background action strips) and a preview of
  the horizontally scrolling 18-tool rail, selectable from the launcher.
  Every tool in the preview is a placeholder and says so when tapped.
- Correct measured layout ratios from the reference audit (`docs/M0-03`).

Does **not** work yet: typing, selecting, any styling, saving/loading, export,
layers, erase. See `docs/milestones/MILESTONE-1-VERIFICATION.md` for the real
verification status and known gaps. Nothing here has been built or tested on a
device yet — see that file.

Planned capabilities are tracked in `docs/M0-04-feature-matrix.md`. Milestone 0
(research) is complete and preserved; Milestone 1 (foundation + CI) is in
progress.

## Repository layout

```
core/        Pure Kotlin/JVM module — document model, undo/redo, transforms,
             serialisation. No Android dependencies; unit-tested in CI.
app/         The Android application (Compose UI, editor shell).
docs/        Design & research documentation, milestone verification reports.
tools/       Analysis/measurement scripts used for the research phase.
licenses/    Per-component license texts (fonts, assets).
```

## Building

Prerequisites: JDK 17, Android SDK with platform `android-34` and build-tools,
and network access to Maven Central on first build.

```sh
./gradlew :core:test          # unit tests
./gradlew :app:assembleDebug  # debug APK
```

On constrained machines, avoid building inside tmpfs; set `GRADLE_USER_HOME`
onto persistent storage. See `docs/M0-09-build-and-ci.md`.

## Licensing

Our code is licensed under **Apache-2.0** (see `LICENSE`). Third-party
components and fonts are tracked in `LICENSES.md`; bundled fonts (when added)
will carry their own SIL OFL-1.1 texts under `licenses/fonts/`.

Reference screenshots and the comparison PDF used during the research phase are
**not** part of this repository. They contain third-party material used solely
for interoperability analysis and are excluded by `.gitignore`.

## Contributing & security

See `CONTRIBUTING.md` and `SECURITY.md`.

## Disclaimer

"Glyphsmith" is an internal development codename. This project is not affiliated
with, endorsed by, or derived from Add Text (`com.nand.addtext`) or its
publisher. Any trademarks mentioned in design documents belong to their
respective owners.
