# M0-06 — Dependency & Licensing Review

**Method:** licences below are the *declared* licences of the named projects as publicly published. **No versions are pinned here** — every dependency line carries a licence tag and a decision, and the exact version is chosen and re-checked at implementation time (add each to `LICENSES/` at integration). This is deliberate: licences get verified against the resolved POM/module metadata in the build (`license-report` or manual audit), not from memory alone.

**Hard rules adopted for anything added to this project:**
1. **Permissive only.** Apache-2.0, MIT, BSD-2/3, ISC, CC0/PD. For fonts additionally OFL-1.1 (`M0-07`).
2. **No copyleft in shipped code.** No GPL, LGPL (linked into the APK raises obligations we don't want), AGPL, or "source-available"/Commons-Clause terms. Weak/strong copyleft of *build-time-only* dev tools is acceptable if they never enter the APK and don't infect outputs (e.g. Gradle plugins), but even then prefer permissive equivalents.
3. **No proprietary services.** No analytics, ads, crash reporting SDKs that phone home, or closed-source UI kits. Crash visibility is via Play Console / user reports.
4. **No unvetted third-party UI libraries.** The aesthetic is bespoke (measured in M0-03); we draw our own rail/panels. This avoids exactly the "blindly adopted" trap.
5. **Every adoption recorded** in `LICENSES.md` + `<package>/LICENSE` in-repo, plus a machine-readable notices file in-app.

---

## 1. Core set (recommended) — what ships

| Dependency | Purpose | Licence | Decision | Notes |
|---|---|---|---|---|
| Kotlin stdlib + `kotlin("jvm")` in `core` | Language/runtime | Apache-2.0 | **Adopt** | |
| `kotlinx-serialization-json` | Project (de)serialisation | Apache-2.0 | **Adopt** | Stable, small, no transitive copyleft |
| `kotlinx-coroutines` | Async export/autosave | Apache-2.0 | **Adopt** (app) | |
| Android Gradle Plugin | Build | Apache-2.0 | **Adopt** | Build-time only |
| Gradle 8.7+ | Build | Apache-2.0 | **Adopt** | |
| `androidx.core:core-ktx` | Android idioms | Apache-2.0 | **Adopt** | |
| `androidx.compose.*` (ui, material3, ui-tooling, activity-compose, foundation, runtime, graphics, geometry, animation) | UI chrome | Apache-2.0 | **Adopt** | BOM-managed |
| `androidx.lifecycle:*` | Lifecycle | Apache-2.0 | **Adopt** | |
| `androidx.datastore:datastore-preferences` | prefs (favorites, settings) | Apache-2.0 | **Adopt** | Replaces SharedPreferences |
| `androidx.documentfile` | SAF pickers (font import, image import) | Apache-2.0 | **Adopt** (app, if needed) | |
| `androidx.webkit` | none initially | Apache-2.0 | **Reject for now** | No WebView anywhere |
| `android.graphics.*` (`Paint`, shader, `Camera`) | Artwork rendering | platform (Apache-2.0) | **Adopt** | No library needed |
| `android.graphics.pdf.PdfDocument` | PDF export (candidate) | platform (Apache-2.0) | **Adopt provisionally** | Quality risk — M0-11 Q6 |
| JUnit 4 / kotlin-test | unit tests | EPL-1.0 / Apache-2.0 | **Adopt** (test only) | EPL fine for build-time |
| Robolectric | JVM-shadowed Android tests | Apache-2.0 (+deps) | **Conditional adopt** | Heavy test-time dep; use sparingly |

**Watch items:** AndroidX pulls in Google-licensed Apache-2.0 code — compatible. `license-report`/`app.cash.licensee` (Apache-2.0) as a *CI-only* audit step is a good optional addition; if adopted it must be build-time-only.

## 2. Deliberately not adopted

| Library | Why not |
|---|---|
| Anything from the reference's licence screen (un-audited) | Per brief: research leads only |
| Third-party color pickers | Often GPL-laden; our picker is ~150 lines of Compose |
| Lottie | Not needed for v1; if added later, verify `com.airbnb.android:lottie` (Apache-2.0) — do not copy reference's animation assets |
| Coil / Glide | Unneeded complexity/memory; `BitmapFactory` with bounds suffices |
| Retrofit / OkHttp | No networking in v1 |
| Firebase/Play Services (analytics, crashlytics) | Offline-first product decision; excludes the whole family |
| Material Components **views** (`com.google.android.material`) | We use Compose Material3 only; mixing is noise |
| Room | Project storage is file-based by design (schema-owned files, richer diff story); add only if a measured persistence problem appears |
| Snappy/Brotli compressors | Zip is fine |
| PDF libraries (`pdfbox-android` Apache-2.0, `itext` **AGPL/commercial — forbidden**, `pdfium` BSD) | Revisit only on Q6; iText ruled out on licence grounds |

## 3. Font licensing

**Adopted policy (full detail in M0-07):** bundled starter fonts must be **SIL OFL-1.1** (or Apache-2.0/CC0) from verifiable upstreams (Google Fonts, Velvetyne, The League of Moveable Type, Bold Monday), each with the OFL text and copyright notice bundled both in-repo (`licenses/fonts/<family>/OFL.txt`) and in-app (About → Open source licences). OFL explicitly permits bundling in a program provided the license text accompanies the font — confirmed against the current OFL FAQ/SPDX text. Reserved Font Names are recorded per font; RFNs constrain only *derivatives we redistribute*, which we won't strip. Exports/documents made with the fonts are unencumbered by the OFL.

## 4. Icons & artwork

- We draw our **own icon set** (stroke-based, consistent 1.5–2 dp strokes, 24 dp grid) as vector drawables. Reasons: (a) our measured design language needs exact matches to rail/panel semantics; (b) zero third-party asset licensing; (c) no trademark adjacency.
- If any generic glyph is easier from an existing kit, the candidate is **Material Icons** (Apache-2.0) used sparingly **only** for generic metaphors (download, info), never for the tool-rail set's distinctive glyphs (erase/3D/bend are bespoke).
- Sticker library: any bundled stickers must be original drawings or CC0/PD; **no** sticker pack shipped without per-asset licence records. Simplest safe path: v1 sticker set = original geometric/flat stickers drawn for this project.
- Sample/template projects: use only CC0/PD or our own assets.

## 5. The Android SDK itself

- Accepting the Android SDK licence is required to build with the platform/build-tools; this is standard and is *not* a redistribution licence concern (nothing of the SDK ships in the APK; the runtime is the user's device platform).
- `compileSdk`/`targetSdk` versions are recorded at build time; Play's requirement (target latest when available) applies at release milestones.
- The locally present `.android-sdk` here remains a **reference copy only**; CI downloads a fresh SDK (`sdkmanager`) or uses the image's preinstalled SDK — no manual SDK bundling into the repo, ever.

## 6. Licence roll-up (what the repo must contain)

```
/LICENSES.md                 index of every dependency + licence + how to re-audit
/licenses/fonts/<family>/OFL.txt …   per bundled font
/assets/notices.txt          generated third-party notices (build-time aggregated)
About screen (in app):       → Open source licences (renders licenses/fonts/* and notices)
```

Generator: a small Gradle task we write ourselves (concat `licenses/` + a hand-maintained dependency list). Deliberately avoids adding a licence-plugin dependency.

## 7. Review cadence

- Every new dependency PR requires: licence name + 2-paragraph justification + licence file committed.
- Re-audit whole suite at each milestone gate (`M0-10` §4 checklist includes "dependency licence audit re-run").
