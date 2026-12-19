# Lumen Gateway (development scaffold)

This is a server-side foundation for the Lumen 3.0 no-user-provider-API-key architecture. It is not yet deployed and is not connected to the Android client.

## What it currently does

- Exposes `GET /health` and authenticated `POST /v1/chat`.
- Keeps the model-provider API key on the server in `OPENAI_API_KEY`.
- Requires a separate Lumen device bearer token. This is **not** the provider API key and must be provisioned by an operator.
- Uses constant-time comparison for registered bearer tokens.
- Limits chat requests to 30 per device per minute in the current process.
- Limits request bodies to 64 KiB, message count to 40, and each message to 16 KiB.
- Accepts only JSON messages with system, user, or assistant roles.
- Restricts the upstream URL to HTTPS on `api.openai.com`; redirects are not followed.
- Limits upstream response size, applies timeouts, disables response caching, and does not log prompts or credentials.
- Returns sanitized provider errors instead of forwarding upstream error bodies.

## Run locally

Requires Go 1.22+.

```sh
export OPENAI_API_KEY='server-side-secret'
export LUMEN_DEVICE_TOKENS='replace-with-at-least-32-random-characters'
go test ./...
go run ./cmd/lumen-gateway
```

The gateway listens on `:8080` by default. Never commit real values to Git.

## Current limitations — not production ready

- Device tokens are currently loaded from an environment variable. There is no secure enrollment, public-key challenge verification, credential rotation, or persistent revocation store.
- Rate-limit counters are in memory and reset when the process restarts. They are not shared across replicas.
- There is no per-account quota, billing control, abuse monitoring, durable audit trail, or operational alerting.
- TLS must be terminated by a correctly configured HTTPS reverse proxy or hosting platform. Do not expose the plain HTTP listener directly to the public internet.
- The Android client is not connected to this gateway. The existing Android alpha still contains the older direct endpoint/API-key dialog; it must not be described as using the no-manual-key flow yet.
- Do not distribute a shared device token in a public APK.

## Next security milestones

1. Implement one-time device enrollment bound to the Android Keystore public key.
2. Verify signed, fresh challenges on the server and persist nonce consumption.
3. Issue short-lived device credentials with server-side revocation and rotation.
4. Add persistent per-device/account quotas, budget caps, monitoring, and audit events.
5. Connect Android only after the enrollment and credential-storage flow is implemented and tested.
6. Deploy behind HTTPS and complete an end-to-end integration test before showing a connected state in the app.
