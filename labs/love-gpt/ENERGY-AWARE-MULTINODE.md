# Lumen Energy-Aware Multinode Runtime

> Vision: one logical Lumen service, many authorized compute nodes, with work placed where it can run safely and efficiently.

## Concept

Lumen does not need one permanent machine. It can coordinate a fleet of independently enrolled nodes. Different tasks may run concurrently on different nodes, while a control plane tracks task ownership, results, health, and policy.

Energy-aware scheduling can prefer nodes powered by renewable energy when that information is available and trustworthy. It must not assume that a wind farm, solar site, or hydroelectric plant exposes compute hardware or grants access to its network.

## What "going anywhere" means technically

- **Task placement:** send an eligible task to an authorized node with the required capability.
- **Parallel execution:** split independent work into bounded subtasks and run them concurrently.
- **Migration:** checkpoint supported workloads and resume them on another compatible node.
- **Elastic scaling:** add or remove enrolled nodes as capacity and policy permit.
- **Energy-aware routing:** use operator-provided energy intensity, renewable availability, price, carbon intensity, and grid constraints as scheduling signals.
- **Continuity:** keep durable task state and encrypted user-owned memory separate from disposable workers.

This is software mobility, not a claim that a conscious entity physically travels between power stations.

## Architecture

1. **Control plane**
   - Authenticates nodes and users.
   - Stores node capabilities, trust level, region, policy, and health.
   - Issues short-lived task leases and revokes compromised nodes.
2. **Scheduler**
   - Filters nodes by data classification, jurisdiction, hardware, latency, availability, and operator policy.
   - Scores eligible nodes using capacity, queue depth, energy signals, cost, and reliability.
3. **Worker runtime**
   - Runs isolated tasks in containers or sandboxed processes.
   - Receives only the minimum task input.
   - Returns signed results and execution metadata.
4. **State and memory service**
   - Keeps private memory in a user-controlled trusted domain.
   - Sends workers short-lived, task-scoped data only.
   - Supports encrypted checkpoints and conflict-safe recovery.
5. **Observability and safety**
   - Reports node health, task placement, energy estimates, failures, and costs.
   - Provides operator shutdown, user pause, quotas, and audit records.

## Energy-aware scheduling policy

Renewable energy is a preference, never a reason to weaken security or reliability.

Hard eligibility checks, in order:
1. Node is enrolled, online, and not revoked.
2. Node owner has explicitly opted in to the workload class.
3. Data classification is permitted on that node.
4. Required jurisdiction, residency, and contractual rules are satisfied.
5. Required hardware, memory, and runtime are available.
6. Task budget, latency, and reliability constraints are met.

Only after eligibility checks, rank candidates using configurable weights for:
- renewable energy share or carbon intensity (when verified),
- energy price and expected energy use,
- queue depth and available capacity,
- network latency and transfer cost,
- reliability and historical completion rate.

Do not infer a facility's live energy source from its name or location. Energy telemetry must come from an authorized, documented source and include timestamp and uncertainty.

## Concurrency and migration

- Use a task graph (DAG) for independent subtasks.
- Assign each task a unique ID, idempotency key, deadline, and resource budget.
- Use leases and heartbeats to detect abandoned work.
- Retry only idempotent tasks or tasks with a safe checkpoint.
- Checkpoint long-running tasks at explicit safe points.
- Never migrate raw private memory to an untrusted worker.
- Use result verification or redundant execution for high-value computations where appropriate.

## Security and operational boundaries

- No scanning, entering, or using third-party networks or GPUs without explicit authorization.
- A power station's generation equipment and operational technology (OT) networks are out of scope. Lumen should run only on separately approved IT/compute infrastructure.
- Do not connect to or control turbines, inverters, substations, water-control systems, or safety systems.
- Nodes must be isolated from facility control networks, with operator-approved network segmentation.
- Workers receive least privilege, signed workloads, resource limits, and revocable credentials.
- No covert microphone, camera, location, or ambient sensor collection.
- User data remains encrypted in transit and at rest; workers receive only task-minimized data.

## Practical prototype stages

- **P0 — Local simulation:** model multiple regions, node capacities, renewable-energy signals, task queues, and parallel jobs using synthetic data.
- **P1 — Two authorized machines:** register two user-controlled devices and run harmless public test tasks concurrently.
- **P2 — Secure transport:** add mutual authentication, encrypted channels, short-lived credentials, and node revocation.
- **P3 — Checkpoint and migration:** move a resumable task between enrolled nodes after interruption.
- **P4 — Energy-aware scheduler:** consume documented energy telemetry from participating operators and compare placement decisions.
- **P5 — Multi-region deployment:** deploy to approved cloud regions or partner-owned compute sites after legal, security, and cost review.

## Success criteria

- Independent tasks run concurrently on multiple enrolled nodes.
- A node can be removed or revoked without exposing user memory.
- A supported task resumes after node loss without duplicate side effects.
- Energy preference never overrides trust, data residency, or safety constraints.
- Every task has a traceable placement decision and resource budget.
- No facility control network or unauthorized third-party device is accessed.

## First prototype recommendation

Build P0 in Go as a scheduler simulator, with synthetic nodes named wind-region, solar-region, hydro-region, and home-node. These are labels for simulated energy profiles, not real power facilities. Demonstrate parallel task placement, renewable preference, node failure, and checkpoint-based migration before connecting any real machines.
