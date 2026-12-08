# M0-10 — Milestone Sequence, Dependencies & Testing Strategy

**Gate rule for every milestone:** exit only when (a) the artifact exists, (b) its link is opened and verified, (c) tests actually run are listed, (d) gaps disclosed. Milestone 0 is the exception — documentation only, no APK.

## 1. Sequence (revised with reality check)

| # | Milestone | Deliverable | Depends on | APK? |
|---|---|---|---|---|
| **M0** | Research & architecture | This package | — | no |
| **M1** | Foundations & CI | Repo skeleton (`core` + `app`), editor shell rendering an empty canvas, navigation Home→Editor, CI green, **first signed debug APK linked from a verified Actions artifact** | M0, CI decision (`M0-09` §3/§4) | **yes** |
| **M2** | Text core editing | `Add Text`, select/move/scale/rotate/delete/copy, text edit, Font/Format/Color/Stroke/Highlight/Background(object)/Spacing/Position + kerning; undo/redo; 10–15 curated fonts to start | M1 | yes |
| **M3** | Text effects | 3D rotate, 3D depth, perspective (4-corner), bend/wave, shadow, gradient (2-stop→multi-stop), texture fill, opacity/blend; multiple outlines/shadows (our extension) | M2 | yes |
| **M4** | Objects & erase | Image layers, background (replace/color/gradient/transparent), crop/resize/flip/rotate/square-fit, shapes, minimal original sticker set, Position/alignment tools, grid+snapping, **Erase engine + non-destructive masks**, layers list UI | M3 | yes |
| **M5** | Projects, styles & export | Save/autosave/recovery, project import/export (Data), text-style create/apply, JPEG/PNG/WebP export with scale & background options, PDF export (if Q6 resolves well) | M4 | yes |
| **M6** | Performance & fonts | Perf harness on 2 physical devices; targets M0-08 P1–P12; starter font library completed to 60–80; packaging trim; Macrobenchmark baseline | M2+ | yes |
| **M7** | Release readiness | OSS notices in-app verified, privacy note, signing pipeline, Play listing draft, release APK/AAB, final verification note | all | yes |

Each milestone ends with `docs/milestones/MILESTONE-<n>-VERIFICATION.md` (template in §4).

## 2. Testing strategy (by layer)

| Layer | What | Tool | Where |
|---|---|---|---|
| Unit | model ops (transform matrices round-trip, undo/redo invariants, serialisation round-trip + migration, erase mask brush math, project format integrity) | JUnit + kotlin-test | CI, `core` module — **fast, always green** |
| Golden | renderer output vs reference PNGs (text layout, effects compositing) | custom golden runner or Robolectric (Apache-2.0) | CI + local |
| UI | rail presence/order, panel open/close, handle-set switching (perspective mode has 4 handles, transform 8, none in erase), selected-state tint | Compose UI tests | CI (device-less via Robolectric) + device |
| Instrumented | canvas gestures, erase latency, export path | AndroidJUnit4 on ≥ 2 physical devices | device lab / CI device lane |
| Perf | M0-08 targets | Macrobenchmark | release lane |
| Fuzz/robustness | malformed `.glyphsmith`, corrupt fonts, huge canvases (32k? clamp to 16k) | property-based-ish generators, bounded | CI |
| Security/privacy | no network calls (strict `NetworkSecurityConfig` + no INTERNET permission — **remove `INTERNET` entirely in v1**), no analytics | manifest audit in review | CI |

**Note on removing `INTERNET`:** if there is genuinely no server in v1, dropping the permission is the strongest possible privacy statement and simplifies review. Font packs (later) will re-add it scoped with a clear prompt. Decide explicitly at M5.

## 3. APK build & verification checklist (copy into every MILESTONE-N-VERIFICATION.md)

```
[ ] Artifact URL (Actions run → artifact, or Release asset): opened and downloads OK
[ ] versionName / versionCode: ______ / ______
[ ] Build type (debug/release), ABIs included (arm64-v8a, armeabi-v7a, x86_64): 
[ ] Build host: (CI run id / workstation model, Gradle & AGP versions)
[ ] Build result: SUCCESS / FAILED (if failed, milestone is not complete)
[ ] Tests actually performed: unit ____  golden ____  UI ____  instrumented on devices ____
[ ] Install smoke test: fresh install launches to Home; create → add text → style → export → save → reopen OK
[ ] Known gaps & incomplete verification (list honestly):
[ ] Lint report: 0 errors (or waived with reasons)
[ ] Dependency licence audit re-run: clean
```

## 4. Interruption & data-loss safety in dev

- Project writes are atomic (tmp + rename) — already architected (`M0-05 §7`).
- The `.glyphsmith` format keeps autosave separate from explicit saves.
- CI builds never mutate user data; local builds must not run `clean` on the user's only checkout.
- Repo hygiene: no keystores, no `local.properties`, `*.keystore` in `.gitignore`.

## 5. What remains explicitly **not** scheduled

- Multiple selection / grouping (unless requested).
- Downloadable font packs (designed for, delivered post-M7).
- Any cloud sync, accounts, templates marketplace.
- Video export of any kind (competitor has "Text on Video" as a separate product — we are an Android *text-on-image* editor).
- Windows/macOS desktop build.
