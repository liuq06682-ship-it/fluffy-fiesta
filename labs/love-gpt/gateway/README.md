# Lumen Gateway (development scaffold)

This is the first server-side implementation step for the Lumen 3.0 no-user-API-key architecture.

## What it does

- Exposes `GET /health` and authenticated `POST /v1/chat`.
- Keeps the model-provider API key on the server in `OPENAI_API_KEY`.
- Requires a separate Lumen device bearer token. This is **not** the provider API key and must be provisioned by a future device-enrollment flow.
- Limits request bodies and upstream response size, applies timeouts, disables response caching, and does not log prompts or credentials.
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

## Current limitations

This is not a production deployment. Device tokens are currently loaded from an environment variable; there is no enrollment, rotation, revocation database, per-device quota, billing control, abuse monitoring, TLS termination, or persistent audit trail. Deploy only behind HTTPS and a managed secret store. Do not distribute a shared device token in a public APK. The Android client is not connected to this gateway yet; that requires a secure device credential issuance flow first.
