# M0-09 — Build Environment & CI: the honest picture

**Bottom line up front:** this sandbox (2 vCPU / 1.9 GB / no swap; JVM died after 22 min with `SIGBUS`) must not be used for Android builds. A viable CI path exists and is well-understood (GitHub-hosted runners for a public open-source repo get **4 vCPU / 16 GB RAM / 14 GB SSD, free and unlimited**), **but it cannot be verified until a repository exists — and there is no repository and no credentials in this sandbox.** So: not assumed, not yet available. The user must create the repo (or point us at one) and authorize a push; then the verification in §4 takes minutes.

---

## 1. What this sandbox can and cannot do (measured)

| Capability | Status | Evidence |
|---|---|---|
| Android SDK present & working | ✅ downloaded (428 MB) — **not usable for builds here** | `.android-sdk/` intact |
| Gradle 8.7 works | ✅ for tiny pure-JVM tasks (it printed `--version`) | `.gradle-dist/` |
| Pure-JVM `core` module build | ⚠️ *plausible but unverified* — one bounded attempt only, build dir on `/home/user` not `/tmp`, capped heap; if it crashes, stop | not tried; deliberately cautious |
| `assembleDebug` | ❌ **measured failure** (22 min → `SIGBUS`, mount temporarily dead) | `M0-01` |
| Emulator | ❌ no KVM / no RAM | — |
| Instrumented / perf tests | ❌ | — |

**RAM budget arithmetic that rules out local builds:** Gradle daemon (~1–1.5 GB) + Kotlin daemon (~0.5–1 GB) + AGP + AAPT2 + dex — routinely ≥ 2.5–3 GB peak; box has 1.9 GB and no swap. This is not a "tune the flags" problem.

## 2. Requirements for a reliable build location

| Resource | Minimum | Comfortable |
|---|---|---|
| CPU | 4 vCPU | 8 vCPU |
| RAM | 8 GB | 16 GB |
| Disk | 25 GB free | 40 GB |
| JDK | 17 (AGP minimum) — we ran 21 fine as a runtime | 17 LTS for toolchain parity |
| Network | SDK licenses accepted; Maven Central reachable | Gradle cache primed |
| OS | Linux | Linux |

The Android SDK (428 MB), Gradle (142 MB) and caches (792 MB) survived intact here; they are small enough to move via `tar`/`rsync` if a build host is provided — no re-download needed in that case. Otherwise CI fetches fresh.

## 3. Candidate CI — status honestly stated

| Option | Machine | Cost | **Verified?** |
|---|---|---|---|
| **GitHub-hosted `ubuntu-latest` on a public repo** | public repos: 4 vCPU, 16 GB RAM, 14 GB SSD | **free, unlimited minutes for public repos** | ❌ **Not available yet** — no repo/credentials exist in this sandbox; `api.github.com` reachability ≠ authorization |
| GitHub-hosted `ubuntu-latest` on a private repo | 2 vCPU, 8 GB RAM (4 GB free tier enough for one module, tight for AGP) | 2,000 free min/mo, then billed | ❌ Same blocker |
| Larger runners (`ubuntu-latest-4-cores` etc.) | configurable | billed even for public repos | ❌ Not needed (public runner is already 4 vCPU/16 GB) |
| Self-hosted runner (user's workstation) | varies | free | ❌ Not authorized / unknown machine |
| Other hosted CI (GitLab, CircleCI, Bitrise, Codemagic) | various | varies | ❌ Not connected; no credentials verified |

**Recommended:** public GitHub repo + GitHub Actions standard runner + JDK 17 + Gradle wrapper + Gradle cache. It matches every requirement (permissive environment, free for public repos, artifacts + release provenance, no secrets beyond the release keystore).

### What "verify it's actually available" means here (§4) — do not skip

1. User creates (or authorizes creation of) a **public** repository, e.g. `glyphsmith-app`, and grants push access (or acts on our behalf).
2. Push a trivial skeleton (settings.gradle.kts + empty `core` + README).
3. Push `.github/workflows/ci.yml` with one job: `actions/checkout` → `setup-java@v4 (temurin 17)` → `gradle --no-daemon test` — must go green.
4. Add an `assemble` job for the empty Android skeleton; must produce an APK artifact.
5. **Open the artifact link from the Actions run and confirm it downloads**; run `apksigner verify --print-certs` locally or in-job and paste output into the milestone note.
6. Only then is "CI available" a true statement for this project.

Any step failing = not verified; report exactly which step and stop rather than working around it.

**Also required before release:** branch protection on `main`, secrets for the release keystore (`RELEASE_KEYSTORE_B64`, passwords), and Dependabot/Renovate for dependency freshness (free for public repos).

## 4. Gradle configuration for the build host

```properties
# gradle.properties
org.gradle.jvmargs=-Xmx4g -Dfile.encoding=UTF-8
org.gradle.parallel=true
org.gradle.caching=true
org.gradle.configuration-cache=true
org.gradle.daemon=true            # on CI, still fine with the cache
android.nonTransitiveRClass=true
```
- Gradle **wrapper** pinned in-repo (distribution URL + checksum); nobody builds with a random local Gradle.
- Version catalog `libs.versions.toml` for all dependencies; licences via `LICENSES.md` + `app/src/main/res/raw/notices.txt`.
- `minSdk 24` (Android 7.0, ~94–95 % device coverage), `compileSdk 35`, `targetSdk 35`; revisit at release against Play's target-API deadline.
- ABI: arm64-v8a + armeabi-v7a release splits or universal; decide at M5 (size vs coverage).

## 5. Build failure playbook (learned the hard way)

1. Always `--no-daemon` on constrained hosts; heap capped explicitly.
2. `buildDir` and `GRADLE_USER_HOME` on the **persistent** filesystem (`/home/user` equivalent), never on tmpfs.
3. If a build dies, capture `hs_err_pid*.log` **before** anything deletes `/tmp`; root-cause by frame, never assume.
4. Keep the two known-bad `/tmp` paths in mind; prefer environment variables over `/tmp` defaults.
5. On CI, `GRADLE_USER_HOME` inside the workspace + `actions/cache` keyed on lockfile hashes.

## 6. What stays in this sandbox

Docs, measurement tools, fonts pipeline, licence records — everything except the Android build itself. The Android work is prepared here (Gradle files, source), **pushed**, and **built and verified on the CI host**. APK links in milestone notes will be Actions artifact URLs or GitHub Release assets — only after being clicked and checked.
