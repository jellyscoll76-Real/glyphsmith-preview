# Security Policy

## Supported versions

Glyphsmith is in early development (pre-1.0). Security fixes are applied to the
latest commit on the default branch only.

## Reporting a vulnerability

**Do not open a public issue for security vulnerabilities.**

Once the repository is public with GitHub's private vulnerability reporting
enabled, use that channel (Security → Report a vulnerability). Until then,
contact the maintainer privately through the channel listed in the repository
owner profile. Please include:

- affected version/commit,
- reproduction steps or proof of concept,
- impact assessment.

We aim to acknowledge reports within 7 days.

## What we care about

- The application must not leak user data (projects, imported fonts, images).
  The core editing path is designed to run fully offline; v1 intentionally ships
  without the `INTERNET` permission.
- Imported font files and project files are parsed defensively; malformed files
  must be rejected, never crash the app with sensitive state exposed.
- Signing keys are never committed. Test and release signing keys are stored
  outside the repository.

## Out of scope

- Vulnerabilities in third-party SDKs present in your local toolchain
  (build-only dependencies are tracked in `LICENSES.md`).
- Reports requiring physical device access or social engineering of maintainers.
