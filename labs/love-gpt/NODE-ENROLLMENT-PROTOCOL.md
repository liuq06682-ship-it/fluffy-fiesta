# Lumen Node Enrollment Protocol v1

**Status:** first implementation foundation; invitation signing/validation primitives only. There is no live remote pairing service yet.

## Goal

Establish a verifiable identity and a narrow capability declaration before any device can become a Lumen node. The first transport may be a Lumen gateway; later transports may include authenticated relays. A network route alone never grants device authority.

## Invitation envelope

Protocol v1 contains:
- protocol version;
- stable node identifier and human-readable display name;
- X.509-encoded public key and a SHA-256 fingerprint;
- explicit capability allow-list;
- 256-bit cryptographically random nonce;
- issue and expiry timestamps (maximum five-minute lifetime);
- ECDSA signature using SHA256withECDSA over a canonical payload.

The invitation must be verified against the public key it carries, and the fingerprint must be independently compared by the enrolling user through a trusted confirmation channel. A valid self-signature proves key possession, not that the device owner has approved enrollment.

## Consent and enrollment flow

1. Device A creates a short-lived invitation and shows the user its identity, fingerprint, and requested capabilities.
2. Device B's owner explicitly chooses to approve or reject. Approval should require comparing a short authentication string or equivalent trusted confirmation—not merely accepting an unverified network request.
3. The gateway validates protocol version, signature, expiry, nonce uniqueness, and policy; it consumes the nonce once.
4. Each owner sees the exact permissions requested and grants only selected scopes.
5. The gateway issues a revocable credential bound to the enrolled public key.
6. Either owner can revoke the relationship. Revocation invalidates credentials and active sessions.

## Capability vocabulary v1

- `chat_relay`: relay a user-approved conversation turn.
- `local_inference`: accept a bounded inference task.
- `voice_input`: provide voice input only after local OS permission and user action.
- `voice_output`: speak an approved response.
- `file_picker`: access only files explicitly selected through the system picker.
- `compute_tasks`: run a future allow-listed compute task; never arbitrary shell/code.
- `display_output`: display user-approved content.

Capabilities are declarations, not automatic grants. Each task still requires policy checks and the smallest possible data payload.

## Required server-side checks

- Verify signature and key/fingerprint binding.
- Enforce short expiry and clock-skew limits.
- Store and consume nonce atomically to prevent replay.
- Apply per-owner approval and capability policy.
- Bind credentials to the enrolled public key; support rotation and revocation.
- Rate-limit enrollment attempts and protect against brute force.
- Log enrollment/revocation metadata without logging private prompts or secrets.

## Safety and privacy

No background device discovery, arbitrary LAN scanning, self-replication, hidden persistence, or sensor activation. No microphone/camera/location capability is granted by default. The node owner can inspect and revoke access. Offline content is never silently uploaded when connectivity returns.

## Current implementation boundary

The Android source now contains local invitation creation and validation primitives using the existing device key pair. The current UI still only records unpaired devices locally. There is no gateway, nonce database, cross-device handshake, QR scanner, or actual remote enrollment in this milestone. The next milestone must add a user-visible invitation/approval screen and backend validation before any node is shown as connected.
