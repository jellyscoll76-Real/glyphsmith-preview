# Glyphsmith home-screen visual audit

Date: 2026-12-09. Reference: the two product screenshots attached in the current conversation (Glyphsmith and Add Text, both 687 × 1536). The other attachments are CI screenshots, not product UI references. The earlier 23-screenshot audit/PDF is not among the current conversation attachments, so unseen screens are not treated as inspected.

## Target composition (Add Text reference)

1. Header: dark-mode label and compact switch at upper left; settings gear at upper right; subtle divider below.
2. Background palette: palette selector icon, transparency checkerboard swatch, large circular solid-color chips; a second horizontal rail of rectangular gradient previews with actual gradients.
3. Gallery and recent media: Gallery entry tile at the beginning of one horizontal media rail, followed by recent image thumbnails.
4. Projects: Autosaved project card plus user project artwork thumbnails and names; the real artwork is the dominant visual, not placeholder symbols.
5. Styles: Standard / My Styles compact segmented pills. The selected Standard pill is white with dark text, and the other tab is dark and outlined. Each larger style card previews actual effect-applied typography (Shadow, Bend, Stroke, 3D, etc.), not generic Aa plus a small caption.
6. Page rhythm: tight horizontal padding, consistent gaps, populated horizontal rails that continue off-screen; no marketing/footer block below Styles.

## Confirmed gaps in the previous Glyphsmith screenshot

| Area | Previous Glyphsmith | Add Text target | Correction |
|---|---|---|---|
| Header | Toggle too high; Unicode gear | Lower aligned header, real gear, divider | Tune top spacing, draw settings glyph, add divider |
| Palette | Gray square and glyph | Palette icon and checkerboard | Draw palette/checkerboard controls |
| Gradients | Flat color blocks | Gradient preview swatches | Use actual linear-gradient surfaces |
| Gallery | Isolated small tile | Gallery + recent thumbnails in one rail | Query local media after explicit permission |
| Projects | Autosaved placeholder + New | Autosaved and real project artwork thumbnails | Store project thumbnail PNGs and open project files |
| Styles | Small generic Aa cards | Larger effect preview typography | Render effect-specific text samples |
| Tabs | Blue selected chip | White selected pill and dark outlined inactive pill | Match selected-state treatment |
| Footer | Brand/promotional copy | No footer in the supplied reference | Remove it |
| Rails | No visible continuation bar | Horizontal rails with subtle indicators | Add thin scroll indicators |

## Visual acceptance checks

- Capture a 687×1536 screenshot on the same device/configuration and at matching scroll positions.
- Compare section Y positions, horizontal padding, card dimensions, row gaps, text scale, chip sizes and selected-tab colors.
- Home should show real image/project thumbnails when data exists. Empty states must not replace populated states.
- Do not claim parity from source inspection; device screenshots are required.

## Clean-room boundary

The supplied screenshot is a product-design specification. Glyphsmith source, sample previews, icons, project cards and effect renderers are independently authored. Public open-source components may be used under their own licenses with required notices. No Add Text code, Smali, proprietary fonts, images or assets are copied.
