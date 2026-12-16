# Lumen Android · Phone Node 0.4

This is the fourth native Android prototype for the Lumen phone node. Android versionCode is 4 and versionName is 0.4.0. The package ID is `com.lumen.mobile.v03`, retained so this preview can be installed alongside earlier preview packages without replacing them.

## Included in 0.4

- Retains the EC P-256 device key pair in Android Keystore; the private key is non-exportable through the platform API.
- Signs a fresh random challenge and verifies it locally.
- Shows a short public-key fingerprint.
- Adds a local task queue with a strict allow-list of task types.
- Signs each demo task envelope with the device key.
- **Verifies each pending task's signature against the device public key immediately before execution.**
- Rejects tasks with missing, malformed, invalid signatures or unsupported task types rather than running them.
- Executes only the built-in `LOCAL_STATUS` task on a single background worker; no arbitrary code or remote commands.
- Stores up to 50 task records locally in app-private SharedPreferences.
- Performs a manual HTTPS GET to a public connectivity endpoint only after the user taps the connectivity button.

## Build

Requirements: Android SDK 35, JDK 17, and Gradle 8.9 or a compatible Android Gradle Plugin 8.7.3 toolchain.

Run `gradle assembleDebug` from this directory. The debug APK is generated at `app/build/outputs/apk/debug/app-debug.apk`.

## Phone test checklist

1. Open Lumen and tap **检查本机身份与签名**; confirm the local challenge succeeds.
2. Tap **添加一个本地演示任务**.
3. Tap **执行待处理任务**; confirm the result reports signature verification succeeded.
4. Repeat after closing and reopening the app; confirm saved task history remains.
5. Optionally tap **测试互联网 HTTPS 连接** to test the public connectivity endpoint.

## Permissions and privacy

The app requests only INTERNET and ACCESS_NETWORK_STATE. It does not request microphone, camera, contacts, or location permissions. The HTTPS check is user-triggered and does not send local tasks, private keys, or task history. Task records are stored in app-private preferences but are not encrypted in this prototype. Do not store passwords, verification codes, financial data, or sensitive personal content here.

## Limitations

This is a local-device prototype, not a production backend or global network client. It does not synchronize devices or memory, call an AI model, listen in the background, run a persistent background service, or access public cameras or third-party devices. The HTTPS check only verifies access to a public connectivity endpoint. Task signatures prove integrity relative to this installation's public key; they do not prove a human identity. Trusted enrollment, explicit device-owner approval, a stable release signing key, encrypted local storage, and independent security review are still required before production use.

The debug APK is a preview build, not a Play Store release. The package ID remains unchanged from the 0.3 preview so Android can treat it as an update only if the signing certificate also matches. GitHub Actions debug signing keys may be ephemeral; if Android reports a signature conflict, keep the old app installed and install this build side-by-side only after assigning a new package ID. Never uninstall an app whose local data or Keystore key you need to preserve.
