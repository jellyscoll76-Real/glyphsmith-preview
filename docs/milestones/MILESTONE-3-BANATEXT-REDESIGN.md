# MILESTONE 3 — BanaText identity and reference-first editor rebuild

Date: 2026-12-09

## Completed in source

- [x] Renamed app label, namespace, application ID and source package to BanaText (dev.banatext.app).
- [x] Added independent BanaText launcher icon and theme.
- [x] Set version to 0.2.0-preview, version code 2.
- [x] Added Saved Images Home section populated from Pictures/BanaText.
- [x] Exported PNGs now also save to Pictures/BanaText on Android 10+.
- [x] Added project JSON Export/Import from Settings.
- [x] Rebuilt Settings to reflect the audited Data / Max image size / Support / About groups, without subscriptions or ads.
- [x] Rebuilt editor with seven-slot top bar, contextual 18-tool rail, inline panels, and no text-entry dialog.
- [x] Rail is hidden without a selected object.
- [x] Selected-object handles have tap actions for delete, edit, duplicate, rotate, scale and width resize.
- [x] Perspective mode visually switches to four corner handles.
- [x] Added inline text edit flow and Add Layer / Background action strips.
- [x] Added reference defaults for text size 46, Zoom 356, Width 237, background corner 30, shadow blur 25, and erase Size 50 / Opacity 100 / Hardness 50.
- [x] Added imported font and texture file copying into app-private storage, renderer typeface/texture caches, and persistent erase-stroke model.
- [x] Added BanaText README, CI artifact naming and .banatext editable project file extension.

## Still open

- [ ] Build/compile this new package and UI in GitHub Actions.
- [ ] Install on the user's Android phone and capture same-device home/editor screenshots.
- [ ] Full four-corner perspective mesh interaction.
- [ ] Complete image-layer, shape-layer and sticker-layer object graph.
- [ ] Fully wire background Crop / Resize / Flip / Rotate / Square Fit.
- [ ] Complete font library categories, search, favourites and imported-font gallery.
- [ ] Full visual tuning against all 23 reference screens, including panel heights and exact toolbar metrics.

## Verification ledger

Source changes are present but have not yet passed CI. No BanaText APK from this milestone is available until the next GitHub Actions build succeeds. No device parity has been verified.

## Clean-room

No Add Text source, Smali, proprietary fonts, images or assets were copied. All code/assets in this milestone are independently authored. The app's visible layout and behaviour are recreated from the supplied 23-screen audit and observable screenshots.
