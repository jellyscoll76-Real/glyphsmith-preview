# Dependency & Asset Notices

Every third-party component used by Glyphsmith, with its license. Entries are
**planned** for components not yet integrated; each entry becomes **adopted**
(with a resolved version and verification of its POM/module license metadata)
when the dependency lands in `gradle/libs.versions.toml`.

Verification rule: a dependency is adopted only after its license is confirmed
from the artifact's POM/module metadata, not from memory. Apache-2.0, MIT,
BSD-2/3, ISC, CC0, OFL-1.1 and similar permissive licenses are acceptable;
copyleft (GPL/LGPL/AGPL) and "source-available" licenses are not admitted
into the shipped application.

## Project code

| Component | License | Status |
|---|---|---|
| Glyphsmith (all modules) | Apache-2.0 | adopted |

## Android build toolchain

| Component | License | Status |
|---|---|---|
| Android Gradle Plugin | Apache-2.0 | planned (M1) |
| Gradle Wrapper 8.7 | Apache-2.0 | adopted |
| Kotlin Gradle plugin / stdlib | Apache-2.0 | planned (M1) |

## Libraries (planned for app; verify at integration)

| Component | License | Status |
|---|---|---|
| androidx.core:core-ktx | Apache-2.0 | planned |
| androidx.compose.* (BOM) | Apache-2.0 | planned |
| androidx.lifecycle:* | Apache-2.0 | planned |
| androidx.datastore:datastore-preferences | Apache-2.0 | planned |
| androidx.documentfile (SAF) | Apache-2.0 | planned |
| androidx.activity:activity-compose | Apache-2.0 | planned |
| kotlinx-serialization-json | Apache-2.0 | planned |
| kotlinx-coroutines | Apache-2.0 | planned |

## Test-only (never shipped in APK)

| Component | License | Status |
|---|---|---|
| JUnit 4 | EPL-1.0 | planned |
| kotlin-test | Apache-2.0 | planned |

## Fonts

Starter library (curated OFL-1.1): **none bundled yet**. When added, every font
will be recorded in `tools/fonts/fonts.manifest.json` with source URL, upstream
version, license, copyright notice, Reserved Font Names, and SHA-256 of both
source and subset. Per-font license texts will live under `licenses/fonts/`.

## Artwork

All icons, glyphs and illustrations are original to this project (drawn for
Glyphsmith) unless explicitly listed here with their license. No third-party
assets are bundled.

## Reference material (not part of the application)

Screenshots and the PDF used during interface research are excluded from this
repository by `.gitignore` and are not redistributed. They are discussed in
`docs/` solely to document publicly observable behavior for compatibility
purposes.
