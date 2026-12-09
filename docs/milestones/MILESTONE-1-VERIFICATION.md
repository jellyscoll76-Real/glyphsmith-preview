# MILESTONE 1 — Verification (status: NOT COMPLETE)

Milestone 1 requires a **real, downloadable, installable debug APK built by CI**,
with evidence recorded here. As of 2026-12-08 that requirement is **not met**.
This file is the honest ledger; update it only when the evidence exists.

## What is done

- [x] Git repository initialized locally (not yet pushed — authorization pending)
- [x] Repository hygiene: `.gitignore` excludes toolchain dirs, keystores, `.secrets/`,
      reference screenshots (`refs/`) and PDFs (`uploads/`)
- [x] Apache-2.0 `LICENSE`, `NOTICE`, `LICENSES.md`, `CONTRIBUTING.md`, `SECURITY.md`
- [x] Milestone 0 package preserved under `docs/`
- [x] Gradle wrapper (8.7) with SHA-256-pinned distribution URL
- [x] `core` pure-JVM module: minimal document header + serialisation round-trip test
      (**verified locally 2026-12-08: `:core:test` → 3 tests, 0 failures** on JDK 21
      targeting 17; CI will re-run on JDK 17)
- [x] Interim application ID labeled as preview: `dev.glyphsmith.preview`
- [x] Dedicated stable **test-signing key** generated (PKCS12, alias `glyphsmith-test`,
      valid 2026-12-08 → 2056-11-30). SHA-256 fingerprint:
      `DA:83:AE:A6:98:72:E9:7C:FD:C6:B8:9F:DE:51:90:25:AA:71:39:A2:10:28:C8:C1:78:DE:46:89:ED:1F:09:F2`
      Keystore + passwords live in `.secrets/` (gitignored), **outside version control**.
- [x] **Phase 4 implemented (source only, unverified):** launcher + About/licenses,
      seven-slot top bar (back/grid functional; undo/redo disabled; rest placeholders),
      dark workspace, square centered canvas with checkerboard + letterbox, empty-editor
      Add Layer/Background strips, horizontally scrolling 18-tool rail — all original
      hand-drawn icons. Responsive via `BoxWithConstraints`. The rail is placeholder-only
      and says so on tap; no editing functionality exists yet.

## What blocks completion (need user action)

1. **GitHub authorization.** Creating/pushing to a public repository requires your
   decision and credentials. The sandbox has no repo, no remote, and no tokens.
2. **CI verification run.** After pushing, the `CI` workflow must go green and the
   `glyphsmith-preview-debug-apk` artifact must be downloaded and signature-checked.
3. **Test-key distribution to CI.** The test keystore is not yet configured as CI
   secrets (`GLYPHSMITH_TEST_KEYSTORE_B64`, `GLYPHSMITH_TEST_STOREPASS`). Until it is,
   the CI debug APK is signed with the runner's ephemeral debug key and
   **cannot update a previous tester install**.
4. **Install verification** on a physical device (fresh install → reinstall/update).

## Phase-2 checklist (to be filled when CI runs)

- [ ] Workflow URL: `https://github.com/<owner>/<repo>/actions/runs/<id>`
- [ ] Commit hash: `__________`
- [ ] Java / Android SDK / Gradle versions (from job logs): JDK `17 (temurin)` / SDK `35?` / Gradle `8.7`
- [ ] SDK licenses accepted step: PASS / FAIL
- [ ] Dependency resolution (`debugRuntimeClasspath`): PASS / FAIL
- [ ] `:core:test`: PASS / FAIL
- [ ] `:app:assembleDebug`: PASS / FAIL
- [ ] Artifact URL (verifier must open it): `__________`
- [ ] APK sha256: `__________`
- [ ] APK size / ABI: `______` / `universal (no splits configured)`
- [ ] Certificate fingerprint (`apksigner verify --print-certs`): `__________`
- [ ] versionName / versionCode: `0.1.0-preview` / `1`
- [ ] Fresh-install launch check on device: PASS / FAIL / not performed
- [ ] Update-over-installed-build check: PASS / FAIL / not performed (only possible with stable test key)

## Current limitations (updated 2026-12-09)

- The first functional editor source slice is now present; it replaces the earlier
  shell-only status described in the historical Phase 4 entry above.
- The new app/editor source has **not yet been compiled by Android Gradle CI**.
- No APK artifact from this editor implementation has been verified.
- No fresh install, launch, export, or device interaction test has been performed.
- The application ID dev.glyphsmith.preview is interim; changing it later requires
  uninstalling this preview build.
- CI signing remains ephemeral until stable test-key secrets are configured.
- Release signing is intentionally unconfigured.

See MILESTONE-2-IMPLEMENTATION.md for the current source feature list and explicit
incomplete features.

## Update 2026-12-08: first CI run failed; root cause fixed

The user pushed `c1a4364` and CI run 48101069405 (commit c1a4364) failed with:

- `android.useAndroidX=true` missing in root `gradle.properties` — AndroidX
  dependencies present but flag not set (GitHub Actions reported exactly this).
- A separate, known Gradle behavior: the `:app:dependencies` report task cannot be
  serialized by the configuration cache (`DefaultProvider` serialization error).
  This is independent of the AndroidX failure; the build itself supports the
  configuration cache, so only the reporting step now passes
  `--no-configuration-cache`. Global configuration cache remains enabled.

Fix (this commit): add `android.useAndroidX=true`; scope `--no-configuration-cache`
to the dependency-report CI step only. No other Gradle settings changed.

## Update 2026-12-08: second CI run failed at Assemble debug APK; cause found & fixed locally

CI run 48119300646 (commit 6fe0b53) — dependency resolution now PASSES;
`:app:compileDebugKotlin` failed with exactly 4 errors, reproduced locally with a
hand-built classpath type check (no Android build in the sandbox):

1. `EditorScreen.kt` — missing `import androidx.compose.foundation.layout.padding`.
2. `AboutScreen.kt` — missing `import androidx.compose.foundation.layout.height`.
3. `HomeScreen.kt` — `androidx.compose.foundation.border(...)` used as a static call;
   replaced with the `Modifier.border` extension (import added).
4. `GlyphIcon.kt` — `Path.quadraticTo` does not exist; renamed to
   `Path.quadraticBezierTo`.

Also verified locally with the SDK's aapt2 (no Gradle build):
`res/` compiles cleanly, and manifest+link succeeds (package injected manually for the
link check only — AGP normally supplies it). Compose frontend/IR check passes.

Assembled APK is still produced only by CI; artifact verification pending push.

## Update 2026-12-08: Phase 4 landed as source

The M1 application shell is implemented and committed (6c04308), but it is **not built
and not tested on any device**. The only verified component remains `:core:test`.
The APK does not exist yet. Do not treat Milestone 1 as complete until the CI build
and device checks above are executed and the artifacts are verified.
