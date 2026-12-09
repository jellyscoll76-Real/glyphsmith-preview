# Project Memory Log

## 2026-12-09
- Imported the existing public `jellyscoll76-Real/glyphsmith-preview` repository into the cloud development workspace.
- Confirmed the checked-out GitHub `main` did not include Bob's unpublished S2–S4 bundle. Built on the checked-out branch as the source of truth.
- Added a first independent editor slice: document/text-layer model, JSON persistence, autosave, canvas renderer, home/editor/settings UI, photo background selection, formatting/effects panels, drag positioning, undo/redo snapshot handling, grid snapping, and PNG export.
- Confirmed the cloud shell has no JDK or Android SDK; Android build must be checked by repository GitHub Actions.
- Explicit gaps documented: pixel eraser, image texture fills, full shape/sticker library, advanced mesh transforms, custom font manager, multiple named projects, and device parity.
- Clean-room rule reaffirmed: source/assets are independently written and no proprietary Add Text code/assets are reused.
