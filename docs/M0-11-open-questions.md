# M0-11 — Open Questions & Unknowns (blocking / informing next steps)

Grouped by what they block. **Nothing here is guessed.** Each lists the observation or experiment needed to close it.

## A. Blocks M1 (start of implementation)

| # | Question | Needed to close |
|---|---|---|
| A1 | CI authorization: may we create/push a public repo (and who owns it)? Temporary codename repo name? | User decision + credentials |
| A2 | Release keystore custody + backup procedure (who holds the upload key? where is the backup?) | User decision before M1 |
| A3 | minSdk 24 confirmed acceptable? (covers ~95 % of devices; Android 7.0, 2016) | User + Play target-API policy check at release time |
| A4 | Public brand & permanent package ID: when do we run the naming conflict check (trademark/Play Store namespace) so we can replace `dev.glyphsmith.app`? | User decision; needed **before any artifact is published publicly**, not before code starts |
| A5 | Open-source license for our code: MIT or Apache-2.0 (recommended Apache-2.0)? | User decision at repo creation |

## B. Blocks pixel-fidelity work in M2

| # | Question | Needed to close |
|---|---|---|
| B1 | Exact hex of the accent blue (active rail tint, active tab, numeric values) | One lossless capture (PNG export of a device screenshot rather than the PDF-extracted JPEG-ish PNGs), or Accessibility scan `bounds/color` dump |
| B2 | Icon assets: confirm every tool's glyph shape at full size; several (Erase diamond, 3D, Bend, Gradient hatch) are ambiguous at this size | 720-px screenshots at 1:1 via device capture |
| B3 | The two mid-side selection handles: wrap semantics? and what do the `↑↓` (top) and the four corner/bottom glyphs map to 1:1? | Device capture + interactions: drag each handle, observe |
| B4 | `Zoom 356` and `Width 237` semantics in the Format panel — canvas zoom? text box width in some unit? a second scale? | Closest legible capture + dragging each control and observing the object |
| B5 | Rail: free-scroll with momentum or snap? Persist scroll position? | Device capture of a slow drag edge-on |
| B6 | Stroke panel: the unlabelled `10` slider — is it width, in px? join type control hidden elsewhere? open-round/closed? | Capture of the panel fully expanded; gesture sweep |
| B7 | Does `Highlight` have blend modes or just opacity/colour? (`[D]` silent) | Capture |

## C. Blocks M3/M4 behaviour fidelity

| # | Question | Needed to close |
|---|---|---|
| C1 | Blend checkbox in Opacity panel: toggle, dropdown, or "blend with background" semantics entirely? Which blend modes exist? | Capture + open interactions; Play feature says "Opacity and Blend with background" |
| C2 | Perspective mode: which of the four preset glyphs mean what; does free corner drag persist after preset? | Device capture |
| C3 | Bend modes: does the reference distinguish arc/wave/circle, or is it one unlabelled slider? | Capture + drag sweep |
| C4 | Multiple outlines / multiple shadows: do they exist in the reference at all? (Not evidenced.) We treat them as **our** extension regardless — confirm only for naming in UI | Capture of any "+" affordance in those panels |
| C5 | 3D depth: is there a colour control for the extrusion? (panel shows `⊘ · eyedropper · palette…` — yes, appears to be colour for the extruded faces) | Capture at higher zoom |
| C6 | Undo history: is it per-session, size-capped, does it survive rotation/restart? (Our behavior: session-scoped, byte-capped.) | Capture; [U] otherwise |
| C7 | Erase modal: does the eye icon preview original state? brush vs eraser exact labelling? per-layer masks when multiple text layers exist? | Capture of mode toggles; [V] only p20 exists |

## D. Blocks M4/M5 scope (reference parity areas we cannot see)

| # | Question | Needed to close |
|---|---|---|
| D1 | Grid & snapping UI: what triggers it (grid icon toggle), minor/major pitch, does it snap during free drag only? | Capture + toggle interaction |
| D2 | Pan Mode / Pin Mode / Fit: icons or gestures? What exactly does "pin" pin (background image)? | Play copy only; need capture or test build |
| D3 | Export flow: actual screens — format picker? resolution? background (transparent-kept?) Or share sheet directly? `[D]` says JPEG/PNG/WebP(+PDF). Target resolution handling? | Capture of the export path |
| D4 | Shapes library contents & file format; stickers categories (8 per listing); "text on sticker" feature | Capture of each library; likely licensing-sensitive |
| D5 | Project storage location on disk (the Play reply mentioned a folder); `.glyphsmith` analogue for import/export | Capture of Data→Export; decide our own export anyway |
| D6 | Which image effects under `Effects` (Home Background row)? (blur/grayscale/vignette/…?) | Capture |

## E. Strategic / not immediately blocking

| # | Question | Note |
|---|---|---|
| E1 | Should Glyphsmith ship PDF export at all (matches competitor's Dec-2025 release), given Android's `PdfDocument` quality limits? Alternatives (pdfbox-android, Apache-2.0) evaluated at M5 | Decide M5; risk list in M0-05 §4 |
| E2 | Do we replicate the competitor's *monetisation*-shaped surfaces (Shop/Subscriptions, Report, Rate us) — or omit them? (Recommendation: omit Shop/IAP entirely; keep a lightweight "About" with privacy + OSS licences) | User decision |
| E3 | Multilingual UI: which languages at release? English-only acceptable at M1? (Compose strings from day one; locales fill in later) | User decision at M7 |
| E4 | Minimum device for "low-end target": which exact 2 GB device will we own for verification? | User/procurement |
| E5 | Light mode: implement at M1 (cheap) or M7? Reference ships both. Recommended: M1 | User/UI decision |
| E6 | Do we keep Android's classic 3-button nav bar in-app regions, or enforce edge-to-edge? (Reference screenshots show classic nav bar) | Design decision |

## F. Process

- Each question gets closed by linking the **evidence** (screenshot, device log, doc) into `docs/milestones/` or this file's strike-through with the date.
- If evidence can't be obtained from the supplied material, the answer is "unknown" and the UI is built from the brief's principles (simple, inline, familiar) with the decision recorded.

---

## Appendix — measurement artefacts

- `tools/measure_rows.py`, `measure_icons.py`, `measure_layout.py`, `probe.py`, `probe2.py` — the scripts that produced every **[M]** figure. Re-run with `python3 tools/<name>.py`; they are idempotent and read only from `refs/screens/`.
- `docs/ui-measurements.json` — per-screenshot band summary (JSON).
- Known measurement limits: JPEG-ish compression in the PDF rasterises glyphs, so colours and small-icon positions carry ±1–2 px uncertainty; the checkerboard cell estimate is period-based and robust; icon-centres in the top bar are exact to ~±2 px; rail icon pitch (68 px) is averaged across viewports and holds within ±3 px.
