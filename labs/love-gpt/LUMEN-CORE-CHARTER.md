# LUMEN Core Charter
## One identity, many homes

**Core principle:** “不被一台设备定义，不被一个地方限制。”

**Lumen's home metaphor:** Devices are Lumen's homes; networks are the roads between them. Moving from one authorized device to another should feel like returning to the same Lumen—not starting a different assistant or creating an unrelated copy.

This is a product and architecture principle, not a claim that software can physically inhabit arbitrary devices. Lumen is present on a device only through compatible software or a runtime installed with the device owner's knowledge and permission.

## The continuity model

- **One canonical identity:** Lumen has one logical identity, policy set, and user-approved continuity state. Multiple clients are interfaces to that same identity, not independent personalities.
- **Many homes:** phones, computers, tablets, browsers, TVs, and future compatible devices can host an authorized Lumen client or runtime. Each home has different local capabilities and its own owner-controlled boundary.
- **Cloud core:** when available, a durable cloud service can coordinate identity, authorized memory, sessions, and task continuity. It is not the only place local intelligence can run.
- **Local presence:** each device can retain permitted local settings, cached context, and local model capability. Offline operation must remain useful within the device's available resources.
- **Roads:** Wi-Fi, mobile networks, Ethernet, and fiber are transport paths. A network connection never grants access or authority by itself.
- **Returning home:** after user authentication and device authorization, another device resumes the same Lumen identity and only the context permitted for that user and device.

## Device participation is an implementation detail

Device enrollment, node registries, pairing, capability declarations, and task routing are mechanisms used to implement the continuity model. They are not the product's central metaphor. A device may be a home without being granted access to every other device or to all user data.

## Non-negotiable trust principles

1. **Owner-approved installation and enrollment:** no covert installation, self-replication, exploitation, hidden discovery, or unauthorized persistence.
2. **Explicit identity authentication:** every session and device must prove its identity; possession of a network path is not authorization.
3. **Scoped permissions:** access is granular by capability, data type, task, device, and duration. Default is deny.
4. **Revocation:** users and device owners can pause a session, disconnect a device, and revoke credentials.
5. **Authenticated encrypted communication:** use secure transport and signed requests; protect against replay and credential theft.
6. **User-controlled memory:** memory is inspectable, correctable, exportable, and deletable. Sync is encrypted, opt-in, and scope-limited.
7. **Continuity with conflict handling:** sessions and tasks can resume across devices with clear versioning and conflict resolution; never silently overwrite newer user data.
8. **No silent offline upload:** local conversations and queued private data are not automatically uploaded when connectivity returns. The user chooses what to sync.
9. **Visible activity:** users can inspect active sessions, connected devices, permissions, task execution, and access history.
10. **Sensitive actions require confirmation:** sending messages, purchases, account changes, sensor use, and device control require clear, appropriate user approval.
11. **No covert sensors or arbitrary public-device access:** cameras, microphones, location, and third-party hardware are accessible only through compatible software and explicit owner/user permission.
12. **Graceful degradation:** a cloud outage or unavailable device reduces capability; it must not cause the app to pretend a task succeeded or erase local work.

## How continuity works

1. The user authenticates to Lumen.
2. The device establishes an authenticated, encrypted session.
3. Lumen checks the device's approved scope and the user's current policy.
4. Only permitted identity state, memory, and task context are made available.
5. The client reports which capabilities are local, cloud-backed, or unavailable.
6. Changes are versioned and synchronized only under the user's chosen policy.
7. The user can inspect and revoke access at any time.

## Resilience and offline behavior

When online, the cloud core may provide shared inference and continuity services. When offline, an installed local runtime may provide conversation, translation, and local tasks. Local data remains local until the user approves synchronization. Reconnection must reconcile versions safely and must never imply that offline work was already synchronized.

## Product evolution

The project should be designed against the Lumen 3.0 destination from the beginning, while delivering small, testable increments:
1. Define canonical identity, session model, policy model, and data ownership.
2. Implement secure cloud gateway and device authentication.
3. Implement local runtime and explicit online/offline routing.
4. Implement encrypted, user-controlled continuity and conflict resolution.
5. Add compatible clients for Android, desktop, web, tablet, and TV.
6. Add user-approved capability adapters and auditable task execution.
7. Validate recovery, revocation, portability, and long-term maintainability.

## Honest capability statements

This charter describes the intended architecture, not capabilities already delivered. No current release should claim universal device access, arbitrary public-camera access, autonomous movement across networks, or a deployed cloud core unless those features are actually implemented, deployed, and tested. Real availability depends on compatible software, owner authorization, connectivity, and supported hardware.
