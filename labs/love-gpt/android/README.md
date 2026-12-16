# Lumen Android · Phone Node 0.1

This is the first native Android app prototype for the Lumen phone node.

## Current scope

- Creates an EC P-256 device key pair in Android Keystore.
- Keeps the private key non-exportable through the platform keystore API.
- Signs a fresh random challenge and verifies it locally using the public key.
- Displays a short public-key fingerprint.
- Requests no network, microphone, camera, contacts, or location permissions.
- Stores no conversation or personal memory yet.

## Build

Requirements:
- Android Studio with Android SDK 35.
- JDK 17.
- Gradle 8.9 or compatible with Android Gradle Plugin 8.7.3.

Open this directory as an Android project and run the app on an Android 8.0+ device or emulator.

Command line:
```bash
gradle assembleDebug
```

The debug APK is generated at:
`app/build/outputs/apk/debug/app-debug.apk`

## Important limitations

This is a local identity-key demonstration, not yet a complete identity or authentication system. It does not recognize a person's voice or face, connect to other nodes, synchronize memory, or run background services. The key is associated with this app installation; uninstalling the app or resetting device security may make the key unavailable.

The app deliberately has no network or sensor permissions in this first stage. Do not treat a successful local signature test as proof of a human user's identity. Later enrollment must bind this device key to a user-approved account or trusted device through a secure first-time process.
