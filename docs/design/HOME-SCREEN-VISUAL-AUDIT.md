# Glyphsmith home-screen visual audit

Date: 2026-12-09  
Reference: the two product screenshots attached in the current conversation (Glyphsmith and Add Text, both 687 × 1536). The three earlier attachments in this turn are CI screenshots, not product UI references. Earlier "23 screenshot" audit material is not present among the current conversation attachments, so no unseen screens are treated as inspected.

## Target composition (Add Text reference)

1. **Header row**
   - Dark-mode label and compact switch at upper left.
   - Settings gear aligned to upper right.
   - A subtle horizontal divider beneath the row.
2. **Background palette**
   - Palette selector icon first.
   - Transparency checkerboard swatch (not a gray square with a Unicode glyph).
   - Large circular solid-color chips in a horizontal rail.
   - A second horizontal rail of rectangular gradient previews with actual gradients.
3. **Gallery and recent media**
   - Gallery entry tile at the beginning of one horizontal media rail.
   - Actual recent image thumbnails appear beside it when access is granted.
4. **Projects**
   - Autosaved project card.
   - User project artwork thumbnails and names, with a compact overflow affordance.
   - A new-project affordance should not dominate or displace actual projects.
5. **Styles**
   - Standard / My Styles are compact segmented pills. The selected Standard pill is white with dark text; the other tab is dark with a light outline.
   - Each style card is a larger preview surface with the effect applied to real sample typography (Shadow, Bend, Stroke, 3D, etc.). The effect name is the visible preview content, not a generic "Aa" plus small caption.
6. **Page rhythm**
   - Tight horizontal padding and distinct, consistent gaps between sections.
   - Horizontal rails, with the user's content continuing off-screen.
   - The reference does not show a marketing/footer block beneath Styles; remove placeholder branding and promotional copy.

## Current implementation gaps (confirmed in Glyphsmith screenshot)

| Area | Current Glyphsmith | Target | Required correction |
|---|---|---|---|
| Header | Toggle appears too high; Unicode gear | Lower, aligned header with real settings icon and divider | Tune top spacing, real icon, divider |
| Palette | Begins with a gray square and glyph | Palette icon, transparency checker, solid circular chips | Draw checker tile and use vector icon |
| Gradients | Flat 58×34 color blocks + symbol | Gradient-filled swatch cards | Use real linear-gradient previews |
| Gallery | Isolated small Gallery card | Gallery and recent media in one rail | MediaStore recent thumbnails, permission-aware |
| Projects | Autosaved placeholder + New tile | Autosaved plus actual artwork thumbnails and titles | Persistent project summaries and thumbnail files |
| Styles | Small generic Aa cards + captions | Larger cards displaying effect-applied sample typography | Draw effect previews on canvas |
| Tabs | Blue selected capsule | White selected pill, dark inactive outlined pill | Match reference state styling |
| Footer | Brand and “no ads” lines | No footer in shown reference | Remove footer copy |
| Scroll rails | No visible user content beyond placeholders | Content-rich horizontal rails | Use LazyRow / horizontal scrolling with real content |

## Visual acceptance checks

- A 687×1536 screenshot must be captured from the same device/emulator configuration as the reference.
- Compare the same screen state and same scroll positions.
- Compare section Y positions, horizontal padding, card dimensions, row gaps, typography scale, chip sizes, and selected-tab colors.
- The home screenshot must show real thumbnails when sample/user data exists; empty-state UI must not replace the populated state.
- Do not declare visual parity from code inspection alone. Device screenshots are required.

## Clean-room boundary

The reference is a product-design specification. Glyphsmith's source, icons, thumbnails, sample artwork, and editor architecture are independently implemented. Public open-source components may be used only under their own licenses with the required notices. No Add Text source code, Smali, fonts, images, or proprietary assets are copied.
