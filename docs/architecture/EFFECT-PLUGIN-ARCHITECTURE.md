# Glyphsmith effect/plugin architecture

Status: architecture proposal for implementation in the next editor foundation slice.

## Goals

- Let effects be added without coupling every control to the editor screen.
- Keep the document format stable and serializable.
- Allow new built-in Kotlin renderers to register independently.
- Allow users to install safe declarative effect packs without replacing the APK.
- Keep the render pipeline deterministic for preview, thumbnails and PNG export.

## Layers

1. Effect descriptor — stable namespaced ID, display name, category, description, preview example and supported parameter schema.
2. Parameter schema — typed values (Float, Int, Boolean, Color, Enum) with defaults and min/max validation.
3. Effect state — only serializable parameters are stored in a document layer. No arbitrary class names or executable code are serialized.
4. Effect registry — resolves an effect ID to a renderer/adapter. Built-ins and compiled extension modules register at app startup.
5. Render pipeline — applies ordered effect passes to a render context. The same pass sequence is used for canvas preview, project thumbnails and export.
6. Effect packs — .glyphfx archives with a JSON manifest, preview image, parameter defaults and a set of supported declarative operations.

## Safe no-update extension path

A .glyphfx pack can combine already-supported operations (outline, shadow, gradient, background panel, blend/opacity, geometric transform, extrusion and supported filter presets) with user-defined parameter values. The app validates IDs, operation count, numeric ranges, asset sizes, and archive contents before adding the pack to the local registry.

A pack cannot contain executable DEX, JAR, native libraries, scripts, reflection instructions or downloaded code. This allows new combinations/presets/controls within the renderer capability set without shipping another APK.

## Advanced code-plugin path

A contributor can add a separate Kotlin module implementing the documented EffectPlugin interface, register it in the app's build, and add unit/golden-image tests. This requires rebuilding the app because Android does not safely grant arbitrary third-party code a new set of app capabilities after installation.

## Required quality gates

- Stable namespaced effect ID and schema version.
- Explicit license and attribution for any bundled dependency/asset.
- Parameter validation and unknown-field tolerance.
- Preview/export render equivalence tests.
- Deterministic rendering across device density.
- No network access required for a locally installed effect pack.
