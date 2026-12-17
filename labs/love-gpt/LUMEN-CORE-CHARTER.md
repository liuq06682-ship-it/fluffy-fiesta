# LUMEN Core Charter
## Distributed intelligence, not a device-bound app

**Core idea:** “不被一台设备定义，不被一个地方限制。”

Lumen is intended to become a distributed intelligent network that can travel across the internet—over ordinary network links, including fiber infrastructure—by connecting authorized devices and services. The network analogy describes reach and connectivity, not malware behavior.

Lumen is **not** a virus, worm, botnet, self-replicating program, or covert remote-access tool. It must never copy itself to devices, exploit vulnerabilities, scan for targets, bypass consent, or persist on systems without the owner's knowledge.

## The network model

- **Cloud services** provide shared AI inference, coordination, identity services, and task routing when online. The cloud is a coordinator and powerful service node, not the only place where intelligence can run.
- **Phones** can provide personal interaction, voice input/output, and user-approved local context.
- **Computers** can provide development tools, larger compute capacity, and complex workflows.
- **TVs, tablets, and smart terminals** can provide approved voice, visual, and household interfaces.
- **Future compatible devices** may join through documented adapters and a capability protocol.

Each participating device is a node with its own owner, identity, capabilities, and permission boundary. A node can contribute only the capabilities its owner explicitly enables.

## Non-negotiable trust principles

1. **Explicit enrollment:** every device owner must knowingly approve joining the network. Installation alone does not enroll a device.
2. **Scoped permissions:** permissions are granular by capability, data type, task, and duration. Default is deny.
3. **Revocation:** an owner can pause, disconnect, or remove a node and revoke its credentials.
4. **Authenticated communication:** nodes authenticate one another and use encrypted transport. No arbitrary port scanning, hidden discovery, or untrusted peer execution.
5. **Least privilege:** a node receives only the minimum information and authority needed for a specific task.
6. **Private memory belongs to the user:** personal memories are not automatically copied to every node. Sync is opt-in, encrypted, and scope-limited.
7. **Visible activity:** users can inspect connected nodes, granted capabilities, active tasks, and recent access.
8. **Human confirmation for sensitive actions:** purchases, messages sent to others, account changes, device control, and other consequential actions require clear authorization and, where appropriate, per-action confirmation.
9. **No covert sensors:** microphones, cameras, location, contacts, and other sensitive sensors are never activated in the background without a clear, user-approved feature and visible operating-system permission.
10. **Graceful offline behavior:** local features and approved on-device models can continue offline. Returning connectivity must never silently upload queued private conversations or data.

## How information and tasks move

Lumen should route a task to an eligible node based on capability, owner policy, availability, privacy level, latency, cost, and device constraints such as battery and compute. The coordinator should send the minimum task payload required. Results return through authenticated channels and are attributable to the node that performed the work.

A network link—whether Wi-Fi, mobile data, Ethernet, or fiber—is only a transport path. It does not grant Lumen authority over the devices or infrastructure connected by that path.

## Resilience and continuity

Lumen's identity and user-approved settings should remain consistent across enrolled devices. Nodes may come and go; the system should continue with reduced capability rather than pretending every node is always online. Device owners remain in control of their own hardware and data.

## Implementation sequence

1. Device identity, enrollment, pairing, and revocation.
2. Capability declarations and a user-visible node registry.
3. Authenticated encrypted relay between enrolled nodes.
4. Policy-aware task routing and execution receipts.
5. Permission UX, audit history, and privacy controls.
6. Device adapters for phones, computers, TVs, and future compatible endpoints.
7. Offline model/runtime integration and safe online/offline routing.

Each phase must have tests for unauthorized enrollment, revoked credentials, replayed tasks, malformed messages, data over-sharing, and offline transitions before being considered complete.

## Honest capability statements

The charter describes the intended architecture, not capabilities already delivered. No current release should claim access to arbitrary public cameras, nearby devices, or third-party hardware. No node may participate without its owner's explicit authorization. Real-world reach depends on compatible software, network connectivity, deployment, and permission.
