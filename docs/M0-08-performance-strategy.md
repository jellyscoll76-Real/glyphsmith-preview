# M0-08 — Performance Strategy & Measurable Targets

**Honesty note:** none of the numbers below has been measured yet — there is no code. They are **targets with a measurement plan**, set to be challenging-but-realistic for the class of hardware the product aims at. Only on-device measurement moves them from *targets* to *results*. No performance claim appears in release notes until the harness prints it.

**One hard rule from the brief:** smoothness is never established from an emulator. The verification lane is real devices, including at least one low-ender.

---

## 1. Reference hardware classes

| Class | Example | RAM | Purpose |
|---|---|---|---|
| Low-end (must perform) | e.g. Android Go-class, 2 GB | 2 GB | gate for "performant on low-end" requirement |
| Mid-range (mainstream) | 4–6 GB | 6 GB | primary experience target |
| High-end (headroom) | 8+ GB flagship | 8+ GB | stress/QA |

Minimum: one physical low-end + one physical mid-range device available at every milestone gate from M1 onward. If unavailable, perf results are reported as *unmeasured*, never as passed.

---

## 2. Measurable targets

| # | Metric | Target (mid-range) | Target (low-end) | How measured |
|---|---|---|---|---|
| P1 | Cold start to interactive editor | ≤ 1.5 s | ≤ 2.5 s | Macrobenchmark `startupTraces` / `adb shell am start -W` |
| P2 | Frame time p95 — pan/zoom, 20 text layers + 5 image layers, 1080p canvas | ≤ 16 ms | ≤ 33 ms | `FrameMetrics` in a debug perf overlay + Perfetto trace |
| P3 | Slider drag (Depth 0→40) sustained | ≥ 45 fps | ≥ 30 fps | Macrobenchmark `scroll/drag` harness |
| P4 | Erase brush stroke latency (paint → visible) | ≤ 32 ms | ≤ 48 ms | touch-to-rasterinstrumented trace |
| P5 | Canvas raster cache hit rate on re-scroll | ≥ 85 % | ≥ 80 % | internal counter, exposed in debug overlay |
| P6 | Peak RSS — normal editing session, 30 objects | ≤ 350 MB | ≤ 280 MB | Perfetto / `dumpsys meminfo` |
| P7 | Export 4096×4096 PNG, 15 objects | ≤ 3.0 s | ≤ 5.0 s | benchmark task, 10-iteration mean |
| P8 | Export PDF (when delivered) | ≤ 6 s | ≤ 10 s | same |
| P9 | App install size (release, arm64) | ≤ 22 MB | same | `aapt dump badging` + artifact size |
| P10 | 60 s session with 500-entry undo history | ≤ 150 MB extra heap | ≤ 120 MB | leak-instrumented run |
| P11 | Autosave of 25 MB project, fsync to flash | ≤ 800 ms, non-blocking UI | same | instrumented log |
| P12 | Recovery after process death | document restored in ≤ 10 s | same | kill -9 test |

**APK size budget by component (indicative):** Kotlin stdlib ~1.1 MB, Compose runtime ~7–9 MB (release/minified), resources/icons <1 MB, fonts 4–6 MB (subsets), code shrinkage via R8 with keep-rules — measure at M1 and revise.

---

## 3. Techniques

1. **Incremental rendering:** draw cached layer rasters; only the dirty object re-rasterises. Pan/zoom transforms viewport, never re-renders caches.
2. **LRU raster cache** sized by `ActivityManager.getMemoryClass()` (cap 64 MB); text layers re-rasterise only on their parameter changes; images are decoded at display resolution first, full-res only at export.
3. **Hardware layers** (`LAYER_TYPE_HARDWARE`) for objects with blend modes/opacity during interaction; fall back to software only when measurements demand.
4. **Erase path:** brush stamps into the mask buffer on `MOVE` (interpolated between samples), not on `UP`; single channel, `Bitmap.Config.ALPHA_8`.
5. **Perspective warp:** start with a 16×16 sliced `BitmapShader` warp; profile; escalate to GL only if P2/P3 fail.
6. **Background export** (coroutine + `Document` snapshot) so export never janks the UI; progress surfaced via notification or inline progress.
7. **R8/full-mode minification + resource shrinking** at release; baseline profiles for cold start (Macrobenchmark-generated).
8. **Font cache discipline:** ≤ 32 live `Typeface`s; import/export bitmaps pooled; explicit `recycle` where safe (Android 12+ makes this less necessary — rely on GC + bounds by measurement, not superstition).
9. **Texture memory:** images stored `inSampleSize`-decoded to display size; export decodes full once.
10. **History:** byte-capped undo (64 MB default) — see architecture §3.
11. **Avoid allocation storms** in draw loop: preallocated `RectF`/`Matrix` locals; no string building per frame.

---

## 4. Verification harness

- `:app` debug build ships a **Perf overlay** (long-press on version string) showing frame p50/p95/p99, cache hits, RSS — dev tool only, never in release.
- `Macrobenchmark` module measuring P1/P3/P7 on ≥ 2 physical devices in CI's **release lane** (device farms if local devices unavailable — see `M0-09`; if none available, record as *unmeasured*).
- Screenshot/golden tests (`M0-10` §3) double as regression protection for the renderer.
- Every perf-related milestone note must list: device model, Android version, memory class, both p50/p95, and whether measured or not.

## 5. Known risks (named before they bite)

| Risk | Mitigation |
|---|---|
| Perspective/bend re-rasterisation per frame during drags | cache keyed on param value; re-rasterise on `ACTION_UP`, preview with transform during drag |
| Big blurred shadows on low-end | shadow raster cached; quality knob (blur radius capped per device class, documented) |
| Many fonts loaded at once | LRU Typeface pool + lazy sans/serif defaults |
| Checkerboard + large images saturating memory bandwidth on low-end | single `SurfaceView` zero-copy draw, avoid offscreen copies |
| Export producing a GC spike | manual two-pass: compute bounds → render direct to export canvas |

## 6. What "performant" means to the user — the headline acceptance

> On a 2 GB-class low-end phone, typing, dragging sliders, painting erase, and exporting an image feel indistinguishable from any mainstream editor, with no ANRs and no force-closes in a 10-minute session.
