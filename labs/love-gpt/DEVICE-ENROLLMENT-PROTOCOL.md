# Lumen 3.0 · Device Enrollment Protocol (Draft)

**Status:** design specification only. No enrollment endpoint is implemented by this document.

## Goal

Allow the Android app to establish a trusted device identity with Lumen Gateway without asking the user to enter an AI-provider API key. The provider credential remains server-side. Device enrollment is a separate trust decision and must never be silently inferred from possession of an app install.

## Existing building blocks

- Android creates a non-exportable EC P-256 signing key in Android Keystore.
- Android exposes the public key as X.509 SubjectPublicKeyInfo DER through `Certificate.publicKey.encoded`.
- Android `SHA256withECDSA` produces an ASN.1 DER ECDSA signature.
- The gateway currently authenticates chat requests using static bearer tokens loaded from `LUMEN_DEVICE_TOKENS`. This is a development bootstrap mechanism, not a production enrollment or revocation system.

## Proposed flow

### 1. User-authorized pairing

A user signs in to their Lumen account or enters a short-lived, single-use pairing code displayed by an already trusted account session. The pairing code is generated and stored server-side; it must never be embedded in the APK, source repository, or public configuration.

### 2. Request a challenge

`POST /v1/enrollment/challenge`

Request fields:

- `public_key_spki`: base64-encoded DER SubjectPublicKeyInfo.
- `pairing_code`: single-use pairing code (or an equivalent authenticated account-session proof).

The server must validate that the public key is EC P-256, apply abuse limits before expensive work, and return a cryptographically random challenge, challenge ID, and short expiry. The challenge must be bound to the public-key fingerprint and pairing authorization.

### 3. Sign and complete

Android signs a canonical UTF-8 payload with `SHA256withECDSA`. The canonical payload must include a fixed protocol/version label, challenge ID, nonce, public-key fingerprint, and expiry. Fields must use an unambiguous encoding (length-prefixed fields or a rigorously specified canonical JSON representation); concatenation without delimiters is forbidden.

`POST /v1/enrollment/complete`

Request fields:

- `challenge_id`
- `public_key_spki`
- `signature_der`: base64-encoded DER ECDSA signature

The gateway must atomically verify and consume the challenge, check expiry and pairing-code state, parse the public key, and verify the signature. A challenge can be consumed at most once. Replays, expired challenges, malformed keys, unsupported curves, mismatched fingerprints, and invalid signatures must fail closed.

### 4. Issue and store device credentials

On successful enrollment, issue a high-entropy, per-device credential. Store only a cryptographic hash of the credential on the server. Return the raw credential once over HTTPS, then store it on Android protected by an Android Keystore-backed encryption key. Never log credentials or include them in analytics, crash reports, URLs, or backups.

The server must support credential revocation and rotation. Revocation must take effect across all gateway instances.

## Required server-side persistence

Production enrollment must not rely on process-local maps for pairing codes, challenges, device records, credential hashes, revocations, or rate limits. Use a transactional persistent store with atomic one-time challenge consumption. Protect database backups and secrets. Document retention and account deletion behavior.

## Security requirements

- HTTPS is mandatory end-to-end; the gateway must not be exposed through a plain-HTTP public listener.
- Pairing codes must be short-lived, single-use, high entropy, rate-limited, and bound to an account authorization.
- Challenge nonces must be generated with a cryptographically secure random source and consumed atomically.
- Device credentials must be scoped, revocable, rotatable, and independently rate-limited.
- Do not treat a public key fingerprint as authentication by itself.
- Do not put OpenAI/provider keys in the Android app. Provider credentials stay in server-side secret storage.
- Do not automatically trust public kiosks, cameras, or third-party devices. Their owners must explicitly authorize the integration.
- Enrollment and chat endpoints must avoid leaking whether an account, pairing code, or device exists.

## Test and acceptance checklist

- Reject missing, malformed, oversized, and unsupported public keys.
- Reject non-P-256 keys and invalid DER signatures.
- Reject unknown, expired, already-consumed, or mismatched challenges.
- Reject invalid, expired, and reused pairing codes.
- Prove that concurrent completion attempts can consume a challenge only once.
- Prove that enrollment and revocation survive process restart and are consistent across instances.
- Verify credential hashing, one-time credential display, rotation, and revocation.
- Verify rate limits and safe error responses.
- Verify Android signs the exact canonical payload and stores the returned credential using Keystore-backed encryption.
- Run Go tests, Android unit tests, and a Debug build before attempting a real-device pairing test.

## Release gate

Do not remove the current API-key dialog and label the app “connected” until the enrollment flow, persistent credential store, Android secure storage, HTTPS deployment, and end-to-end tests are complete. The user should eventually only need to authorize a Lumen device pairing—not supply an AI-provider API key.

## Current limitations

This file is a design contract, not an implemented feature. The gateway remains un-deployed and uses environment-provided static device tokens. The Android app still contains the direct provider configuration dialog. No device has enrolled with a cloud gateway yet.
