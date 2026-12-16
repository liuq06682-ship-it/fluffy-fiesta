# Lumen Android · Phone Node 0.2

This is the second native Android prototype for the Lumen phone node.

## Included in 0.2

- Creates or reuses an EC P-256 device key pair in Android Keystore.
- Keeps the private key non-exportable through the platform keystore API.
- Signs a fresh random challenge and verifies it locally.
- Shows a short public-key fingerprint.
- Adds a local task queue with a strict allow-list of task types.
- Signs each demo task envelope with the device key.
- Executes the local status task on a single background worker.
- Stores up to 50 task records locally in app-private SharedPreferences.
- Requests no network, microphone, camera, contacts, or location permissions.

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

## Try it on your phone

1. Open Lumen and tap **检查本机身份与签名**.
2. Tap **添加一个本地演示任务**.
3. Tap **执行待处理任务**.
4. Confirm that the task appears as DONE and reports that it ran locally.

## Important limitations

This is still a local prototype, not a global network client. It does not connect to other devices, synchronize memory, call an AI model, listen in the background, or run a persistent background service. The task runner only accepts the built-in `LOCAL_STATUS` task; it does not execute arbitrary code or remote commands.

Task records are stored in app-private preferences but are not encrypted in this version. Do not store passwords, verification codes, financial data, or sensitive personal content here. The task signature demonstrates that this app installation can use its device key; it does not prove a human user's identity. First-time enrollment with a trusted service and explicit device-owner approval will be required before network access is added.

The key is associated with this app installation; uninstalling the app or resetting device security may make the key unavailable. This prototype has not yet undergone an independent security audit.
