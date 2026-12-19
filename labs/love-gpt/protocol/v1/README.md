# Lumen Continuity Protocol v1

**Status:** initial contract draft. This is a versioned design artifact, not a deployed service or completed cross-device feature.

## Purpose
Define the shared vocabulary used by every Lumen home. A phone, desktop app, browser, or TV client must refer to the same logical identity while retaining device-specific capabilities and owner-controlled permissions.

Machine-readable definitions: [lumen-protocol.schema.json](./lumen-protocol.schema.json).

## Protocol objects
| Object | Meaning | Important boundary |
|---|---|---|
| Identity | One canonical Lumen/user identity namespace | A device ID is never the identity |
| Device | An authorized installation / home | Owner approval and revocation required |
| Session | A time-bounded visit to the same identity | Bound to one device and explicit scopes |
| PermissionGrant | A scoped allow/deny decision | Default deny; expiry and revocation apply |
| MemoryItem | Versioned user memory stored as ciphertext | Local-only unless sync is explicitly approved |
| Task | A versioned unit of work with idempotency | Sensitive actions require confirmation |
| SyncCursor | Progress marker for approved synchronization | No consent means no sync |

## Required security semantics
1. **Identity is not a device.** Multiple authorized devices may access one identity, but no device owns or duplicates the canonical identity.
2. **Authenticate before authorize.** A valid device signature proves key possession; it does not grant scopes. The service checks account/session status and explicit permission grants separately.
3. **Default deny.** Missing, expired, malformed, or ambiguous permission means deny.
4. **Revocation wins.** Revoked device credentials and sessions must be rejected server-side, including after reconnect.
5. **Replay resistance.** Mutating requests require a fresh server challenge or nonce, timestamp bounds, and a unique idempotency key. The server must persist nonce consumption; client-only checks are insufficient.
6. **Confidentiality.** Use TLS for transport. Memory and task payloads are encrypted at rest and in transit; key management and rotation are separate from ciphertext storage.
7. **No silent synchronization.** Local-only data never leaves the device. Ask-each-time data requires per-sync approval. Approved-sync data is limited to the exact user-approved category and device scope.
8. **Conflict safety.** Every mutable object has a version. Concurrent updates produce a detectable conflict; do not silently use last-write-wins for user-authored memory or task state.
9. **Idempotent execution.** The same task/idempotency key must not cause duplicate side effects. Record execution receipts and final state.
10. **Honest status.** Distinguish local saved, queued locally, syncing, synchronized, failed, and unknown. Never display synchronized until the server confirms it.

## Session establishment
1. Client generates or uses a hardware-backed device key where available.
2. User authenticates to the Lumen service.
3. Service issues a short-lived, single-use challenge bound to identity, device public key, and requested scopes.
4. Client signs the exact canonical challenge payload.
5. Service verifies signature, expiry, nonce freshness, device status, and requested scopes.
6. Service applies policy and issues a short-lived session token with granted scopes only.
7. Renewal repeats the authenticated process; revocation invalidates server-side sessions.

Voice or face similarity must never be the sole factor for granting access to private memory or high-impact actions.

## Synchronization rules
- Sync starts disabled unless the user explicitly selects a policy.
- local_only: do not upload or include in sync requests.
- ask_each_time: show the exact data category and destination before each sync.
- approved_sync: sync only categories and devices covered by a currently valid grant.
- Reconnection alone is never consent.
- Use per-object versions and tombstones for deletion propagation. Older offline copies must not resurrect deleted data.
- If two versions conflict, preserve both candidates and ask the user or apply a documented, domain-safe merge.

## Task lifecycle
draft -> awaiting_approval -> queued_local | running -> succeeded | failed | cancelled

A task may execute only on a device with every required scope. A task requiring confirmation cannot run until approval is recorded. Retries reuse the same idempotency key. Cancellation is best-effort once an external side effect has started and must be reported honestly.

## Compatibility and evolution
- Major protocol changes may break compatibility and require explicit migration.
- Additive optional fields may be introduced within v1 only if older clients safely ignore them.
- Unknown enum values, unsupported protocol versions, and ambiguous security-sensitive fields fail closed.
- Timestamps use RFC 3339 UTC strings. Binary keys and ciphertext use base64.
- Every platform implementation must pass the same conformance cases.

## First implementation sequence
1. Validate this schema with a JSON Schema 2020-12 validator in CI.
2. Add protocol model types and serialization tests in Android.
3. Add server-side challenge issuance, nonce persistence, signature verification, scope evaluation, and revocation.
4. Add encrypted local memory storage and explicit sync-policy UX.
5. Add a second client and verify session continuity end-to-end.

## Explicit non-goals
This protocol does not provide autonomous access to arbitrary network devices, public cameras, or infrastructure. It does not self-install, self-replicate, bypass platform permissions, or grant broad remote control. Each home must be installed and authorized by its owner.
