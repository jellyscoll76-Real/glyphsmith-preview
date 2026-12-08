# M0-07 — Font Strategy

**Acceptance criteria from the brief:** curated ~50–100 starter fonts; verified OFL or compatible; per-font source/version/licence/attribution recorded; notices in-app and in repo; user font import; future downloadable packs; licensing-clean; do **not** imitate the competitor's 1,800+ count.

**Current state:** nothing downloaded or bundled yet — Milestone 0 defines the process and records. The starter library is assembled at the font milestone (M6 groundwork starts in M2), verified member by member.

---

## 1. Sizing the library

- **Target: 60–80 families** (~50–100 fonts counting style variants we actually ship).
- Weight budget: APK ≤ 25 MB installed size target (`M0-08`). A Latin-subset regular TTF averages 30–80 KB; 80 regular faces ≈ 2.5–6 MB — comfortable. Avoid bundling every weight: ship **regular + bold** for text families that need it, and one face for display families.
- Subsetting: offline `pyftsubset` (fonttools, MIT) to Latin + Latin-Ext + common punctuation + currency. **CI produces subsets; source fonts are kept in-repo? No** — sources are large; keep subsets in-repo (they are the redistributable), and a `tools/fetch_fonts.py` + `fonts.manifest.json` that reproduces them from upstream at any time. This makes the licence story auditable end-to-end.
- Never subset user-imported fonts.

## 2. Allowed sources (all OFL-1.1 or equivalent)

| Source | Notes |
|---|---|
| **Google Fonts** (fonts.google.com) | All fonts distributed there are OFL-licensed. Download via the GitHub `google/fonts` repo (raw TTFs) for provenance and stable URLs. |
| **Velvetyne Type Foundry** | OFL libre display/text faces |
| **The League of Moveable Type** | OFL |
| **Bold Monday** | OFL (incl. historical grotesque faces) |
| **Collletttivo / other established libre foundries** | OFL, verified per font |

Rejected for the starter set: 1001Fonts (mixed licensing), dafont (mixed), anything "free for personal use" (not redistributable), anything without a machine-readable OFL.txt at source.

## 3. Per-font record — `fonts.manifest.json`

Every bundled font carries an entry (this is the acceptance-criteria record):

```json
{
  "family": "Example Display",
  "styles": ["Regular", "Bold"],
  "source_url": "https://raw.githubusercontent.com/google/fonts/main/ofl/examplefont/Example-Regular.ttf",
  "upstream_version": "Version 2.010; 2023.11.07",
  "license": "OFL-1.1",
  "license_url": "https://raw.githubusercontent.com/google/fonts/main/ofl/examplefont/OFL.txt",
  "copyright": "Copyright 2023, Example Type (https://example.org)",
  "reserved_font_names": [],
  "attribution_required": false,
  "attribution_text": "Example Display by Example Type — OFL 1.1",
  "subset_used": "latin,latin-ext",
  "sha256_source": "…",
  "sha256_subset": "…",
  "added": "2026-12-08",
  "notes": ""
}
```

- `reserved_font_names` and `copyright` copied verbatim from the upstream `OFL.txt`.
- **RFNs we never strip**; subsets are modified versions but keep the original name only if the licence permits — default policy: **subsets keep the original family name** (allowed — subsets are not derivative *designs*; if any upstream demands a rename for subsets, honour it and set `rename: true`).

## 4. Categories (design intent for the 60–80)

A starter library must cover the genre spread the reference's quick-styles hint at, without imitating its count:

| Bucket | Example style direction | Approx. count |
|---|---|---|
| Grotesques / sans (UI-clean) | Helvetica-like, geometric | 8 |
| Humanist sans | everyday body | 6 |
| Serif — transitional & old style | editorial | 6 |
| Serif — display slabs | poster | 4 |
| Display / decorative | inline, layered, vintage signage | 10 |
| Script / handwritten | monoline ↔ brush | 8 |
| Blackletter / gothic | metal band, dark fantasy | 3 |
| Rustic / distressed / grunge | stencils, worn | 6 |
| Monospace | code-aesthetic memes | 3 |
| Rounded / bubble / cartoon | playful | 4 |
| Condensed / impact | headline | 6 |
| Futuristic / techno | sci-fi | 3 |
| Emoji-capable fallback face | bundled symbol face (OFL) | 1 |

**Weight coverage rule:** for every family we ship, we ship the styles our UI actually offers (Regular; Bold/Italic only when the UI exposes them for that family) — this keeps `B I U S` honest instead of synthetic.

## 5. Where the files live

```
app/src/main/assets/fonts/<slug>/<Style>.ttf   (subsets, shipped)
licenses/fonts/<slug>/OFL.txt                   (shipped in-repo → About screen)
tools/fonts/fonts.manifest.json                 (records)
tools/fonts/fetch_fonts.py, subset_fonts.py     (reproducible pipeline)
```

- In-app: **About → Open source licences** renders every entry from a generated `licenses/index.json` including the full OFL text (user can read without leaving the app).
- Repo: `LICENSES.md` links the font licences; `fonts.manifest.json` is the machine-checkable record; CI validates manifest ↔ files present.

## 6. User font import ("My Fonts")

- Import via SAF `OpenDocument` (`font/*`, `application/x-font-ttf`, `otf`), **any source** — licensing of user fonts is the user's responsibility; we do not redistribute them.
- Validation before accepting: magic bytes (`00 01 00 00` / `OTTO` / `true`), table directory parse via a small embedded parser, name table sanity, family-name collision check (warn, allow), size cap 32 MB, glyph coverage report (show "supports Latin + Cyrillic" etc. — nice-to-have, optional for M2).
- Stored in app-private storage with sha256 filename; **deduplicated**; never bundled back into anything. Imported fonts are available only to this app's documents (they are copied into `.glyphsmith` project archives — this **is** redistribution only if the user exports the project files; document that exported archives may embed fonts and who may receive them, in the privacy/export notice).
- Export of images: fonts rasterise — no licence issue.

## 7. Future font packs (explicitly out of v1, designed for)

- **Format:** `.glyphpack` = zip { `pack.json` (name, version, sha256 of each font), `ofl.txt`, `fonts/*.ttf`, `preview/*.png` }.
- **Delivery (later):** download from a URL we control or a user-provided one; verified by sha256 (list in pack manifest signed? keep simple: TLS + sha256 + size cap, no signature scheme in v1 design).
- **Install:** extracted into app-private `packs/<pack-id>/`; registered in the same `FontRegistry` under a `PackSource` — no model changes.
- **UI:** "Fonts" row gains a "Get more fonts" entry point only when the user enables it; offline core editing untouched.
- **Licensing of packs:** each pack carries its own OFL.txt; pack manifest lists every family's RFN set. Pack contents constrained to OFL-1.1/compatible — never anything needing a per-user licence.

## 8. What we will not do

- Will not bundle fonts we cannot name a source+licence for.
- Will not claim a font count in marketing materially higher than the curated set.
- Will not auto-strip copyright/name tables when subsetting.
- Will not bundle the competitor's proprietary fonts (some of its advertised list are clearly commercial faces).
- Will not block offline use behind font downloads.
