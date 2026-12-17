# Lumen 3.0 · One Identity, Many Homes
## Destination architecture and incremental delivery plan

**North-star statement:** “设备是居所，网络是归途。无论从哪里进入，都回到同一个 Lumen。”

**Decision:** We design toward Lumen 3.0 now. We do not postpone the destination until after a series of unrelated app releases. We also do not skip foundations: every capability is delivered as a small, testable vertical slice.

## 1. What Lumen 3.0 means

Lumen 3.0 is one logical assistant identity available through multiple owner-approved homes:
- Android and iOS clients where supported.
- Desktop clients for Windows, macOS, and Linux.
- A browser-based home.
- Tablet and TV interfaces where platform capabilities permit.
- Local runtimes on supported devices for offline use.

These are not autonomous copies with unrelated identities. They are clients and runtimes that connect to the same logical Lumen identity under explicit user and device permissions.

## 2. Target architecture

### Identity and continuity core
- Canonical user/Lumen identity and session model.
- Versioned conversation and task state.
- User-controlled memory with inspect, correct, export, and delete operations.
- Device-scoped access policies and revocation.
- Conflict resolution for simultaneous edits and reconnects.

### Cloud services
- Authenticated API gateway; provider secrets remain server-side.
- Identity/session service and device credential lifecycle.
- Encrypted synchronization service with explicit retention and deletion policies.
- Task orchestration with idempotency, execution receipts, quotas, and budget controls.
- Health checks, observability, backups, and disaster recovery.

### Device homes
- Thin clients for interaction and session continuity.
- Optional local model runtime and local encrypted data store.
- Capability adapters that expose only explicitly approved functions.
- Clear indicators showing local, cloud, offline, and unavailable capabilities.

### Network roads
- TLS-protected authenticated connections over ordinary internet transports.
- Reconnection and retry with bounded backoff.
- No network scanning, covert tunnels, unauthorized peer discovery, or access based only on network presence.

## 3. Core invariants

1. One logical identity across all authorized clients.
2. Device owners control installation, sensors, and local resources.
3. Least privilege; default deny; revocation must take effect.
4. Offline conversations are never silently uploaded after reconnection.
5. Sensitive actions require user confirmation.
6. No provider secrets in client apps or source history.
7. No self-replication, exploit-based access, or covert persistence.
8. The interface must distinguish implemented, connected, offline, and planned capabilities.
9. Data portability must not depend on a single device vendor.
10. Every milestone includes automated tests and a documented real-device or deployed-service verification where applicable.

## 4. Delivery path toward 3.0

### Foundation slice — canonical identity and session contract
- Define identity, session, device, memory, task, and permission schemas.
- Specify authentication, credential rotation, revocation, and audit events.
- Define versioning and conflict-resolution rules.
- Add protocol tests and threat-model review.

**Acceptance:** schemas are documented; malformed, expired, replayed, and unauthorized requests are rejected in tests.

### Cloud continuity slice
- Deploy a minimal authenticated Lumen service.
- Establish secure sessions and device registration.
- Store only the minimum state needed for continuity.
- Add server-side secrets, quotas, budget caps, deletion, backups, and monitoring.

**Acceptance:** a real integration test authenticates, resumes a session, revokes a device, and proves revoked credentials fail.

### Local/offline slice
- Add a supported local inference runtime behind a stable interface.
- Make engine selection visible and user-controllable.
- Preserve local work during network loss.
- Require explicit selection before any local data is synchronized.

**Acceptance:** airplane-mode conversation works on a tested device after model installation; reconnection causes no automatic prompt upload.

### Cross-home continuity slice
- Resume the same authorized session on a second device.
- Sync selected memory and task state with encryption and version checks.
- Handle concurrent changes and device removal.

**Acceptance:** two real clients can resume the same session; revoked clients lose access; conflicts are surfaced rather than silently overwritten.

### Multi-platform homes
- Android first, then desktop and browser, followed by tablet/TV adapters according to platform support.
- Share protocol contracts and tests, not assumptions about identical hardware features.
- Provide clear capability negotiation for voice, camera, files, and local inference.

**Acceptance:** each platform passes the same identity, permission, session, and revocation conformance tests.

### Trusted task execution
- Add capability-limited tools and adapters.
- Require confirmation for consequential actions.
- Provide execution receipts, audit history, cancellation, and recovery.

**Acceptance:** every task is attributable, scoped, cancellable where possible, and cannot exceed its granted permissions.

## 5. Suggested release milestones

| Milestone | Focus | Exit condition |
|---|---|---|
| 3.0-alpha | Identity and protocol contracts | Reviewed schemas and security tests |
| 3.0-beta | Cloud core and one Android home | Deployed authenticated service, tested end-to-end |
| 3.0-rc | Offline runtime and second home | Real cross-device continuity and offline tests |
| 3.0 | Multi-platform foundation | Supported clients, revocation, portability, operations and recovery documented |

The labels are planning targets, not claims that these features already exist.

## 6. Current repository reality

The existing Android prototypes and 2.0 branch contain useful foundations, including local identity/signing concepts and invitation validation. They do not yet constitute a deployed cloud identity service, working cross-device pairing, encrypted synchronization, or an offline language-model runtime. Keep these boundaries visible in release notes and the UI.

## 7. First implementation tasks

1. Create canonical protocol schemas for Identity, Device, Session, MemoryItem, Task, PermissionGrant, and SyncCursor.
2. Define a threat model and permission matrix.
3. Add protocol validation and conformance tests.
4. Implement a minimal authenticated service contract before building additional platform clients.
5. Keep Android as the first working home while designing the shared protocol for every future home.

## 8. Product promise

Lumen should not ask the user to find a particular device. The user should be able to open an authorized home and continue with the same Lumen identity. This promise is fulfilled only when identity, state, permissions, and recovery actually work across tested clients—not merely when a device appears in a local list.
