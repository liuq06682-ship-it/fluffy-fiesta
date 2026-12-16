# Lumen Android · Phone Node 0.3

This is the third native Android prototype for the Lumen phone node. Android versionCode is 3 and versionName is 0.3.0. The package ID remains `com.lumen.mobile.v03` so it can coexist with the original 0.1 app and the already-installed 0.2 preview. It uses the separate package ID `com.lumen.mobile.v03` so it can be installed alongside the original 0.1 app without uninstalling it.

## Included in 0.3

- Creates or reuses an EC P-256 device key pair in Android Keystore.
- Keeps the private key non-exportable through the platform keystore API.
- Signs a fresh random challenge and verifies it locally.
- Shows a short public-key fingerprint.
- Adds a local task queue with a strict allow-list of task types.
- Signs each demo task envelope with the device key.
- Executes the local status task on a single background worker.
- Stores up to 50 task records locally in app-private SharedPreferences.
- Requests INTERNET and ACCESS_NETWORK_STATE only for a user-triggered HTTPS connectivity check; does not request microphone, camera, contacts, or location permissions.
- Makes a manual HTTPS GET to Cloudflare's public trace endpoint after the user taps the connectivity button; it does not send local tasks, private keys, or memory.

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

This is still a connectivity-test prototype, not a Lumen backend or global network client. The HTTPS check only confirms access to a public connectivity endpoint. It does not connect to other devices, synchronize memory, call an AI model, listen in the background, or run a persistent background service. The task runner only accepts the built-in `LOCAL_STATUS` task; it does not execute arbitrary code or remote commands.

Task records are stored in app-private preferences but are not encrypted in this version. Do not store passwords, verification codes, financial data, or sensitive personal content here. The task signature demonstrates that this app installation can use its device key; it does not prove a human user's identity. First-time enrollment with a trusted Lumen service and explicit device-owner approval will be required before device-to-device or AI-backend communication is added.

The key is associated with this app installation; uninstalling the app or resetting device security may make the key unavailable. This prototype has not yet undergone an independent security audit.


## Important: installing beside 0.1

The original 0.1 APK was signed by a temporary GitHub Actions debug key. That signing private key was not retained, so a later build cannot be signed as an in-place update. The 0.3 preview uses the separate Android package ID `com.lumen.mobile.v03` and installs as **Lumen 0.3** beside earlier app installations. Its CI debug signing key is temporary, so this build is a side-by-side preview rather than a guaranteed in-place update. A stable signing key must be configured before future in-place upgrades. Keep 0.1 installed; its Android Keystore identity remains in that app installation. The 0.3 preview has its own separate Android Keystore identity. Do not uninstall 0.1 if you want to preserve its original key.

This is a preservation workaround, not a migration of the original private key. The two apps do not share their private keys or app-private data.
