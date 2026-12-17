# Lumen 2.0 · Hybrid Cloud + Offline AI Architecture

**Status:** architecture and implementation plan. This document does not claim that a cloud service or on-device model is deployed.

## Product decision

- Online: use a Lumen-operated cloud gateway for hosted models and explicitly enabled web retrieval.
- Offline: use an on-device language model for local conversation and translation.
- Network recovery: prefer cloud when healthy and allowed; fall back to local inference on connection failure. Never silently upload offline conversation history when connectivity returns.
- The Android app never asks the user to paste an API key and never embeds provider credentials.

## Trust boundaries

1. Android client: device identity, voice UI, local conversation store, local model runtime, user consent.
2. Lumen gateway: authenticates enrolled devices, applies quotas/rate limits, routes model requests, filters errors, and keeps provider secrets server-side.
3. Model providers: receive only the prompt/context required for a request routed to them.
4. Optional web retrieval: separate capability with clear indication and source links.

A public APK must not contain a shared provider key. A static unauthenticated proxy is prohibited because it can be abused and incur unlimited costs.

## Authentication without user-managed API keys

- First run creates a device key pair in Android Keystore.
- Enrollment uses a short-lived, single-use pairing token or account sign-in approved by the service operator.
- Gateway issues a revocable device credential bound to the public key.
- Requests are signed, rate-limited, and associated with per-device quotas.
- The user does not manually configure an OpenAI key. The service operator still funds hosted inference.

## Online/offline routing

States: ONLINE_READY, OFFLINE_READY, CONNECTING, LOCAL_MODEL_MISSING, AUTH_REQUIRED, QUOTA_LIMITED, SERVICE_UNAVAILABLE.

1. If cloud mode is enabled and gateway health/auth/quota checks pass, send the current turn to cloud.
2. If cloud is unavailable, route to local inference only if a compatible local model is installed and ready.
3. If neither engine is ready, explain the specific state and preserve the unsent draft.
4. Never queue private prompts for automatic later upload.
5. Make engine choice visible per response and allow user override.

## Offline model

Package a model runtime adapter, not model binaries or unlicensed weights in the source repository. Select a quantized model based on measured target-device RAM, storage, thermal limits, language quality, and license. Download weights only from a verified source with checksum/signature validation and a clear storage estimate. Permit model deletion and replacement. Gracefully handle unsupported devices.

Android speech recognition and TextToSpeech may depend on installed platform language packs; offline availability must be checked rather than assumed.

## Privacy and safety requirements

- TLS for all cloud traffic; certificate validation remains enabled.
- No provider secret in APK, Git history, logs, crash reports, or client preferences.
- No background microphone or wake-word by default.
- Explicit consent before sending each conversation turn to cloud; show cloud/local status.
- Minimize server logs; redact prompts and credentials; define retention/deletion.
- Enforce request size, rate, per-device quota, budget alerts, and abuse detection.
- Device revocation and credential rotation.
- Do not expose unrestricted shell, arbitrary URL fetch, or remote device control through the model.
- Keep high-impact actions behind user confirmation.

## Delivery milestones

### 2.0.0 — client and protocol foundation
- Remove API-key dialog and direct provider calls from Android.
- Add engine status model, cloud gateway client interface, local model interface, explicit routing policy, and graceful offline state.
- Keep local voice input/output and existing device identity/data-vault features.
- Add tests for routing, fallback, no silent upload, and error states.
- Do not label cloud chat as working until a real gateway is deployed and integration-tested.

### 2.1 — secured gateway
- Deploy an authenticated gateway with provider credentials stored in server-side secret management.
- Enroll/revoke devices, signed requests, quotas, budget caps, health checks.
- Configure provider/model server-side; no user API-key setup.
- Integration tests and operational monitoring.

### 2.2 — on-device inference
- Integrate a maintained Android-compatible inference runtime.
- Benchmark and select a licensed quantized model for supported device classes.
- Verify airplane-mode chat and translation on actual hardware.
- Add model download integrity checks, storage management, and thermal/memory safeguards.

### 2.3 — resilient hybrid experience
- Automatic cloud-to-local fallback and recovery.
- Per-turn engine indicator and manual engine selection.
- Explicit cloud consent, no automatic deferred upload.
- End-to-end privacy, security, cost, and usability review.

## Acceptance criteria

- No API-key field or provider authorization header in Android client code.
- APK contains no provider credentials.
- Offline mode works in airplane mode after model installation, proven on a real device.
- Cloud mode only reports connected after a real authenticated gateway health check.
- Cloud requests fail safely on revoked identity, quota exhaustion, timeout, or provider outage.
- Network restoration never silently transmits queued private prompts.
- README clearly identifies what is implemented, deployed, and still pending.
