# Lumen 3.0 Alpha 01 — Trial Plan

## Purpose

This is the first installable engineering preview on the path to the Lumen 3.0 vision:
**devices are homes; networks are the roads; every authorized entrance returns to one Lumen identity.**

This alpha starts with local continuity-policy primitives. It is not yet a cloud-connected multi-device release.

## What this alpha is intended to verify

- Android package identity and version are distinct from earlier Lumen builds.
- The existing Android shell launches on supported Android devices (minimum SDK 26).
- Continuity-domain models compile with the Android/Kotlin toolchain.
- Unit tests cover authorization, revocation, session expiry, sync consent, conflict detection, and task approval.
- Existing local functions remain available while the new foundation is introduced.

## Not included yet

- No deployed identity or session server.
- No real device-to-device enrollment or cross-device login.
- No remote memory synchronization.
- No on-device language model or offline AI engine.
- No always-on microphone, wake word, arbitrary device access, or autonomous installation.
- The current voice/API-key flow has not yet been replaced by a production cloud gateway.

## Trial gates

1. **Build gate:** Android debug APK builds successfully in CI.
2. **Test gate:** Kotlin unit tests pass in CI.
3. **Install gate:** install on a real Android phone and launch without crashing.
4. **Regression gate:** verify existing local identity, node list, backup/restore, and voice panel.
5. **Alpha acceptance:** publish APK only after the preceding gates pass; publish checksum and known limitations with it.

## Suggested first phone test

1. Install alongside the older app (the alpha uses application ID `com.lumen.mobile.v30`).
2. Open the app and confirm the home screen identifies itself as `3.0.0-alpha01`.
3. Check that the existing local dashboard opens.
4. Exercise local backup and restore with a disposable test backup.
5. Check the voice panel only as a regression test; cloud AI connectivity is not part of this alpha acceptance.
6. Report screenshots, crash text, and steps for any failure. Keep the previous stable app installed for rollback.

## Engineering rule

A source commit is not a release. A successful build is not a phone test. A phone test is not proof of cloud capability. Mark each gate separately and never claim a feature is available before it is verified.
