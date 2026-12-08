# M0-01 — Workspace Recovery & Build Environment

## 1. Recovery status: full

The workspace went unresponsive on 2026-12-08 immediately after a heavy Gradle build. It recovered on the next turn with **no data loss**. Verified after recovery:

| Asset | Status | Evidence |
|---|---|---|
| `uploads/画像メモ.pdf` | Intact | 6,659,193 bytes, md5 `fcdef6577c385b0bf91607ddacbe0fa2` |
| `refs/screens/p01–p23.png` | All 23 intact, 3.1 MB | directory listing + visual re-read |
| `.android-sdk/` (428 MB) | Intact — no reinstall needed | contains `build-tools`, `cmdline-tools`, `platform-tools`, `platforms` |
| `.gradle-dist/gradle-8.7` (142 MB) | Intact | `gradle --version` OK |
| `.gradle-home/` (792 MB) | Intact — dependency cache warm | directory present |

**No toolchain reinstallation was performed**, per instruction. The Android SDK, Gradle distribution and Gradle cache that survived are exactly what a future build needs, so they are kept.

Deleted as disposable (they were only downloads/scratch, already unpacked elsewhere): the two zip archives in `/tmp` and the throwaway `/tmp/bt` probe project. `tools/` now holds the measurement scripts that replaced it.

Workspace is **not** a git repository and has no remote:
```
git rev-parse --is-inside-work-tree → fatal: not a git repository
git remote -v                        → (none)
```
This matters for CI — see §5.

---

## 2. The failed build: what is actually known

A minimal probe project (`com.android.application` + Kotlin 1.9.24, one `Activity`, one `core-ktx` dependency, `assembleDebug`) was built with Gradle 8.7 / AGP 8.4.2 / JDK 21.

**Result:** wall time **22 min 11 s** (`real`), then the JVM died. Two crash dumps were produced:

| Dump | Fault frame |
|---|---|
| `hs_err_pid2421.log` | `SIGBUS` in `C [ld-linux-x86-64.so.2+0x1fc2]` — the dynamic loader |
| `hs_err_pid2454.log` | `SIGBUS` in JIT-compiled `net.rubygrapefruit.platform.internal.jni.PosixFileFunctions.stat(...)` — Gradle's native file-statting |

Both report `Memory: 1854M`, `SwapTotal: 0 kB`. Neither log is a memory-exhaustion report; `SIGBUS` on a normal heap overflow would be unusual (you would expect `OutOfMemoryError`).

### Root cause: not established

Deliberately not guesswork. Candidate explanations that the evidence is consistent with, but does **not** distinguish between:

1. **tmpfs exhaustion.** `/tmp` is `tmpfs` (RAM-backed) and shared with system RAM budget; only ~1 GB total, and the probe project plus Gradle scratch files live there. A write to a full tmpfs surfaces as `SIGBUS`, not `ENOSPC`, in some paths — this fits both frames.
2. **FUSE workspace instability.** `/home/user` is `fuse.juicefs`. The second crash is inside a *file-stat syscall wrapper*, which points at the filesystem layer rather than at memory.
3. **Memory pressure without swap** (1854 MB, no swap, several JVM daemons: Gradle daemon + Kotlin daemon + AAPT2).
4. Some combination, or something else entirely.

**Conclusion for planning purposes:** this environment is *unsuitable* for Android builds. Not because one cause is proven, but because a 22-minute cold build that terminates the JVM is not a build loop, whatever the mechanism.

---

## 3. Measured environment

| Resource | Value | Consequence |
|---|---|---|
| CPU | 2 vCPU | AGP + Kotlin + AAPT2 + dexing contend for 2 cores |
| RAM | 1,982 MB total, ~1,170 MB available, **no swap** | Cannot host multiple Gradle/Kotlin daemons safely |
| `/tmp` | **tmpfs, 992 MB RAM-backed** | Large scratch → RAM pressure |
| `/home/user` | `fuse.juicefs`, 20 GB, ~19 GB free | Persistent, network-ish filesystem |
| JDK | OpenJDK 21.0.13 (`javac` reports 11) | Usable; Android builds prefer 17 |
| Network | HTTPS egress works (Google SDK, Maven Central, Gradle, api.github.com → 200) | Downloads are fine; compute is the limit |

Snapshotted/excluded paths: `.android-sdk`, `.gradle-home`, `.gradle-dist` are *not* in the exclusion list, so they persist — but note they are large (1.36 GB combined) and will bloat any snapshot.

---

## 4. What is and is not viable *here*

**Not viable (established):** full Android builds (`assembleDebug`/`assembleRelease`), instrumented tests, emulator runs, any device/GPU performance measurement.

**Probably viable but unverified:** a **pure-JVM Gradle module** (no AGP, no AAPT2, no dexing) for the `core` module — object model, undo, transforms, serialisation. It is a much smaller workload: Kotlin compile only, no Android plugin. It has *not* been tried, and should be tried once, bounded, with `-Xmx` capped and build directory pointed at `/home/user` rather than `/tmp`. If it also crashes, JVM-core-first development stops here too and everything moves to CI.

**Falsely reassuring:** "it compiled" in a 1.9 GB box says nothing about performance on a phone. Performance claims require real devices — stated in `M0-08`.

---

## 5. CI: not available, not assumed

The brief said: *"Verify that the selected CI runner is actually available before depending on it. Do not assume GitHub Actions is enabled without checking."*

**Checked. It is not available.** Concretely:

- There is no git repository, no remote, no `origin`.
- There are no git credentials, no `GITHUB_TOKEN`, no deploy key.
- `api.github.com` is reachable (HTTP 200) but reachability is not authorisation — I cannot create a repo, push, or trigger a workflow.
- No Vercel/GitHub connector action has been taken or permissioned for this purpose.

Therefore **no CI provider is verified**, and Milestone 1's APK requirement is currently **blocked on a decision the user must make**. Requirements and a recommended configuration are in `M0-09-build-and-ci.md`. No artifact link is invented, and none will be until an artifact exists and the link has been opened and checked.
