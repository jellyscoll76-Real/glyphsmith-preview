# Contributing to Glyphsmith

Thanks for your interest. Glyphsmith is an independent, open-source Android
text-on-image editor. Before contributing:

## Ground rules

- **Original work only.** Do not submit proprietary code, assets, icons, fonts
  or text copied from other applications (in particular, do not contribute
  anything extracted from Add Text or any other closed-source editor).
- **Permissive dependencies only.** Apache-2.0, MIT, BSD, ISC, CC0, OFL-1.1.
  Copyleft dependencies are not accepted into the shipped app. See `LICENSES.md`.
- **Licensing for your contribution.** By submitting a contribution you license
  it under Apache-2.0 (the same license as the project). Keep your commits
  free of credentials, keystores and private files.
- **No secrets.** Never commit keystores, passwords, tokens or
  `local.properties`. `.gitignore` covers the common cases — double-check
  `git status` before committing.

## Development setup

- JDK 17 (Temurin recommended)
- Android SDK: platform `android-34`, build-tools, platform-tools
- `./gradlew :core:test` must pass before submitting a PR.
- Build with the provided wrapper only (`./gradlew`), never a locally
  installed Gradle of unknown version.

## Pull requests

1. Keep changes focused; describe *what* and *why*.
2. If you add or upgrade a dependency, update `LICENSES.md` in the same PR
   (license name, source, reason). Unverified dependencies are not merged.
3. If you add a font, update `tools/fonts/fonts.manifest.json` and add the
   license text under `licenses/fonts/`.
4. Run the checks above locally; CI must be green on the PR.

## Code of conduct

Be respectful and constructive. Harassment, discrimination or personal attacks
are not tolerated. Project maintainers may remove comments, issues or commits
that violate this policy.
