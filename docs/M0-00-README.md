# Milestone 0 — Research & Architecture Package

**Project codename:** Glyphsmith *(temporary internal codename — see §3)*
**Status of Milestone 0:** complete for what the supplied reference establishes; open items listed in `M0-11-open-questions.md`
**Date:** 2026-12-08
**Primary reference:** 23 in-app screenshots supplied by the project owner (`refs/screens/p01.png` … `p23.png`, extracted from `uploads/画像メモ.pdf`)

---

## What this package is

Documentation and architecture only. **No APK is produced or claimed for Milestone 0** — that is stated explicitly in the brief, and nothing here should be read as an installable build.

Every interface claim below is tagged:

| Tag | Meaning |
|---|---|
| **[M]** | **Measured** — computed from the screenshot pixels by a script in `tools/`. Reproducible. |
| **[V]** | **Visually read** — I read it off the screenshot by eye. Reliable for labels and order, approximate for pixel positions. |
| **[D]** | **Documented** — stated by the Play listing or addtextapp.com. Not observed in the supplied screenshots. |
| **[U]** | **Unknown** — behaviour not observable from the supplied material. Never a guess. |

Anything not carrying a tag is analysis or a proposal of mine, not a claim about the reference app.

---

## Documents

| File | Contents |
|---|---|
| `M0-01-recovery-and-environment.md` | Workspace recovery status, preserved assets, crash evidence, environment limits |
| `M0-02-interface-audit.md` | Screen-by-screen audit of all 23 screenshots, navigation and state model |
| `M0-03-component-inventory.md` | Measured design tokens, every component, exact labels and values, **correction log** |
| `M0-04-feature-matrix.md` | Full feature matrix with evidence and confidence |
| `M0-05-architecture.md` | Proposed module architecture, rendering strategy, data model, project format |
| `M0-06-dependencies-licensing.md` | Dependency audit, licence compatibility, what to adopt and reject |
| `M0-07-font-strategy.md` | Curated 50–100 font plan, per-font licensing record, import pipeline, future packs |
| `M0-08-performance-strategy.md` | Performance strategy and measurable targets |
| `M0-09-build-and-ci.md` | Real build constraints, why this sandbox cannot build APKs, CI requirements |
| `M0-10-roadmap-testing.md` | Milestone sequence, dependencies, testing strategy, APK delivery checklist |
| `M0-11-open-questions.md` | Everything unresolved, with the specific evidence needed |

## Supporting artefacts

| Path | Contents |
|---|---|
| `refs/screens/p01.png` … `p23.png` | Extracted reference screenshots (720 × 1610) |
| `docs/ui-measurements.json` | Per-screenshot band/colour measurements [M] |
| `tools/measure_rows.py`, `measure_icons.py`, `measure_layout.py`, `probe.py`, `probe2.py` | Scripts that produced the [M] figures — re-runnable |

---

## Executive summary

**The reference is richer than the supplied brief assumed.** The PDF contains 23 screenshots of the real editor across the complete text-tool set — not just the licences screen. This means the audit is grounded in observation rather than in the Play Store marketing copy.

**Three structural findings that shape the architecture:**

1. **The bottom tool rail is one horizontally-scrolling strip of 18 tools, not a fixed row.** At 720 px ~10 items are fully visible and the 11th is clipped; items scroll horizontally and the strip re-renders its window to keep the active tool in view. This is the single most important layout behaviour to reproduce, and it is the thing a naive grid would get wrong.
2. **"Erase" is pixel removal from the selected text object**, not background masking. It runs in a dedicated full-screen modal state with its own top bar. Confirmed and preserved deliberately.
3. **The tools are one long per-text-object property chain** (Font → Format → Color → Stroke → Highlight → Background → Spacing → Position → 3D Rotate → 3D → Perspective → Bend → Shadow → Gradient → Texture → Opacity → Erase), all mutating the same selected object. This is an object-property editor with a wide property surface, not a stack of separate features.

**Naming:** "Glyphsmith" is a **temporary codename only**. No public brand, permanent package ID, logo or identity is finalised, and no name-availability check has been performed — so it must not be shipped or registered as-is.

**Fonts:** a curated 50–100 font starter library, every font recorded with source/version/licence/attribution, replacing the reference app's advertised 1,800+ count with an honest, licensable set plus user import and a future pack mechanism.

**Build reality:** this sandbox **cannot** be trusted to produce APKs. A minimal Kotlin `assembleDebug` ran 22 minutes and then the JVM died (crash evidence in `M0-01`). Root cause is **not** established — I will not claim memory pressure was the cause just because it is a plausible fit. The build location must move to a CI runner or a real workstation, and **no CI provider has been verified as available** because this sandbox has no git remote and no repository credentials. That is an open blocker for Milestone 1, not something to assume.

---

## Correction log (inconsistencies resolved)

The brief asked me to resolve these rather than carry them forward. Full detail in `M0-03-component-inventory.md`.

| # | Earlier statement | Corrected to | Basis |
|---|---|---|---|
| 1 | Bottom tool rail has "approximately 12–13 items" | **18 distinct tools exist; ~10 fully visible + 11th clipped in one viewport; the strip scrolls horizontally.** The 12–13 figure counted visible items in a single viewport and was wrong as an inventory. | Union of all 23 screenshots [V]; clipping and 68 px pitch measured [M] |
| 2 | Written inventory lists 18 rail items but described 12–13 | The 18-item list is correct as an **inventory**; 12–13 was a **viewport count**. Both were "right" about different things; neither alone was correct. | as above |
| 3 | Top bar has "7 controls, identical in every state" | **7 slots at 112 px pitch [M]**; slots are present but individually **dimmed/disabled** depending on state [M][V]; and in **Erase mode the entire top bar is replaced** by a different one (×, undo, redo, ✓). | p03/p05/p20 |
| 4 | Canvas region "y=114–1309" | True only when the lower panel is empty. With a tool panel open the canvas is **y=114–1069** [M]. Canvas height therefore varies with panel height. | p03 vs p05 |
| 5 | "Erase = text-behind-image masking" | **Erase removes pixels from the selected text object.** Preserved exactly as found. Not reinterpreted. | p20, Play copy [D] |
| 6 | Font count "1,800+" as a target | Reference *advertises* 1,800+ [D]; we ship a **curated 50–100** licenced starters + import + future packs. Not a target to imitate. | decision |
| 7 | Play listing "version 12.8.2" treated as current | **Unverified.** The screenshots show 12.8.2 in Settings. Play shows "Updated on Dec 18, 2025" with release note "PDF export", but I did **not** confirm Play's `versionName`. Treat 12.8.2 as screenshot-dated. | [V] + Play page |
| 8 | My earlier "SIGBUS was caused by RAM/tmpfs" | **Root cause not established.** Two JVM crashes observed; nothing isolates the cause. Documented as unknown. | `M0-01` |

---

## Reading order for a new contributor

1. `M0-02` — what the app looks like and how it flows.
2. `M0-03` — the exact tokens, labels and components to build.
3. `M0-05` — how the code is arranged.
4. `M0-10` — what gets built when.
5. `M0-11` — what is still unknown and how to close it.
