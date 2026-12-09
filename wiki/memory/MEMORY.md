# Glyphsmith Project Memory

## Product direction
- Glyphsmith is an independent, open-source Android text-on-image editor.
- The intended experience is a high-fidelity clean-room recreation of the observable Add Text-style UI/workflows, not a generic simplified text editor.
- Use independent Kotlin/Jetpack Compose code, original assets/icons, and properly licensed dependencies/assets only. Never transplant third-party Java/Kotlin, Smali, proprietary fonts, images, icons, or libraries.
- Prioritize UI familiarity, smooth canvas editing, offline operation, low memory use, straightforward workflows, and reliable APK builds.

## User and platform constraints
- The user develops and tests from an Android phone; avoid assuming desktop access.
- Prefer free/open-source tooling and dependencies.
- The user wants practical progress and working APK artifacts at milestones; distinguish implemented source, successful build, and device verification.

## Current repository
- GitHub repository: `jellyscoll76-Real/glyphsmith-preview`, branch `main`.
- Current application ID: `dev.glyphsmith.preview` (temporary).
- Stack: Android/Kotlin, Jetpack Compose, pure Kotlin `core` module, offline document renderer and storage.
- No network permission, analytics, ads, subscriptions, or billing in the current design.
- CI workflow builds `:core:test` and `:app:assembleDebug`, then uploads a universal debug APK and reports SHA-256/certificate fingerprint.

## Reference provenance
- The exact APK uploaded by the user and the separately sourced version-matched public decompilation are different artifacts; their DEX hashes differ.
- Only the exact uploaded APK can establish facts about that file. The public decompiled package is contextual reference material only.
- Neither decompilation is an implementation foundation. Use reference screenshots/observable behavior as specifications, independently implement everything.

## Quality rules
- Never claim compile, test, APK build, install, update, or device success without evidence.
- Mark advanced or incomplete controls explicitly; don't ship fake controls silently.
- Keep README and milestone ledgers current.
