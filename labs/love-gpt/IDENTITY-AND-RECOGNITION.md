# Lumen Identity & Familiar Recognition

> Design principle: recognition should feel natural, while trust must remain verifiable.

## Product goal

A user should be able to approach an already-authorized Lumen endpoint and speak naturally. Routine use should not require repeated QR scans, passwords, SMS codes, or a fresh online login.

This is not magical recognition and it must not treat a voice, face, or name as an unforgeable identity. The system distinguishes familiarity from authorization.

## Four layers

### 1. Wake and familiarity

- On explicitly authorized endpoints, a local wake-word detector may listen for its configured wake phrase.
- Optional speaker recognition may estimate whether the voice resembles an enrolled speaker.
- Raw audio should be processed locally by default, with a visible listening indicator and a physical mute control.
- Do not continuously upload ambient audio or retain bystander recordings.
- Voice matching is a convenience signal, not proof of identity. Recorded or synthesized voices can be spoofed.

### 2. Device-held cryptographic identity

- During initial enrollment, the user's trusted device creates a public/private key pair.
- Keep the private key in platform secure storage where available (Android Keystore, Secure Enclave, TPM, or equivalent).
- A Lumen endpoint issues a fresh random challenge. The trusted device signs it; the endpoint verifies the signature using the enrolled public key.
- Use short-lived session credentials, replay protection, key rotation, device revocation, and explicit enrollment records.
- Routine challenge-response can happen locally over an available authenticated channel and does not require a QR code or an online identity provider.
- The private key must never be copied into source code, logs, or ordinary cloud storage.

### 3. Nearby and offline recognition

Preferred transports, depending on hardware and platform permissions:
- Bluetooth Low Energy for nearby discovery and a secure handshake.
- NFC or a physical confirmation button as optional first-time enrollment methods, not mandatory daily login.
- Local network discovery for devices on the same trusted LAN.
- A previously enrolled endpoint may use cached trust metadata and local signature verification while offline.

A brand-new, untrusted public terminal cannot securely identify the user without some trust-establishment step. Do not silently trust every nearby camera, microphone, or screen.

### 4. Risk-based authorization

- Low risk: wake response, public information, non-sensitive conversation.
- Medium risk: access to selected personal preferences or non-sensitive memories; require a valid enrolled-device proof and the configured local policy.
- High risk: exporting private memories, sending messages, purchases, account changes, unlocking doors, or controlling safety-critical equipment; require explicit confirmation and, where appropriate, a second factor.
- Voice or face matching alone must never authorize high-risk actions.

## First-time enrollment without QR as the default

Offer several accessible options:
1. Both devices are physically present; the user approves enrollment on an already trusted device.
2. A short-range Bluetooth handshake plus a confirmation action on the trusted device.
3. A one-time spoken pairing phrase may help locate the session, but it must not be treated as the cryptographic secret or sole proof of identity.

After enrollment, normal recognition should be quiet and fast. Re-enrollment is needed when a device is replaced, revoked, or its trust state is lost.

## Privacy and consent requirements

- Microphone and camera access must be explicitly granted by the device owner/operator.
- Provide a clear indicator while sensing is active, a physical mute/disable control where possible, and a simple revocation path.
- Public endpoints must display that Lumen is active and must not identify or record bystanders.
- Do not use face recognition on public cameras or infer identity from surveillance footage without explicit lawful authorization and informed consent.
- Minimize biometric templates; protect them locally, provide deletion, and avoid centralizing raw voice/face data.
- Never claim certainty where the system only has a probabilistic match.

## Threat model and limitations

Threats include replayed voice recordings, synthetic speech, stolen devices, compromised endpoints, malicious local networks, relay attacks, and coerced enrollment.

Mitigations include signed challenges, freshness/nonces, rate limits, endpoint attestation where supported, device revocation, encrypted transport, least privilege, and explicit confirmation for sensitive actions.

No system can guarantee recognition in every place or on every unknown device. Network availability, hardware support, local law, endpoint ownership, and service permissions remain constraints.

## Implementation roadmap

- P0: Define identity records, device enrollment, signed challenge-response, revocation, and risk tiers.
- P1: Build a local two-device prototype using platform keystores and a nearby transport.
- P2: Add optional on-device wake-word and speaker-familiarity signals, clearly separated from authorization.
- P3: Add offline session behavior and recovery/re-enrollment.
- P4: Integrate authorized public endpoints with operator consent, visible sensing indicators, and privacy-preserving defaults.

## Acceptance criteria

- Daily use on an enrolled endpoint does not require QR scanning or online login.
- A fresh signed challenge is required to prove possession of an enrolled device key.
- A voice match alone cannot unlock private data or perform high-impact actions.
- Revoked devices fail closed, including when they reconnect.
- The endpoint clearly indicates sensing and offers a straightforward way to stop it.
- The system never claims that an unknown public device can identify the user securely without enrollment.
