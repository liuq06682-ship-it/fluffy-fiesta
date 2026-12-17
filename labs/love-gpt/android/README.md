# Lumen Android · Dashboard Preview 0.5

Version 0.5.0 (versionCode 5); application ID: `com.lumen.mobile.v05`.

## Visible changes
- Redesigned dashboard with grouped cards and a clear 0.5.0 label.
- Device identity state and public-key fingerprint.
- Current Android network transport/status (Wi-Fi, mobile, Ethernet, or other).
- Manual HTTPS reachability test with a visible result.
- Task center with pending/completed/rejected counts and recent task records.
- Clear local task history with confirmation; the Android Keystore identity key is retained.
- Separate package ID allows 0.5 to be installed beside earlier previews.

## Security and privacy
- EC P-256 key remains in Android Keystore.
- Local demo tasks are signed and verified before execution.
- Only the built-in LOCAL_STATUS task is accepted; no arbitrary code or remote commands.
- Up to 50 task records are stored in app-private SharedPreferences.
- HTTPS checks run only after the user taps the button.
- Permissions remain INTERNET and ACCESS_NETWORK_STATE only.
- No microphone, camera, contacts, location, background listening, or persistent service.

## Build
Requires Android SDK 35, JDK 17, Gradle 8.9 or compatible AGP 8.7.3. Run `gradle assembleDebug` here. APK: `app/build/outputs/apk/debug/app-debug.apk`.

## Phone test
1. Install alongside 0.3/0.4; do not uninstall the older versions.
2. Confirm the new dashboard, cards, action buttons, and task center are visible.
3. Run identity check and confirm the fingerprint appears.
4. Confirm the network card reports the current transport.
5. Add and execute a task; confirm counts and history update.
6. Reopen the app to confirm history persists.
7. Clear history and confirm the identity key still works.
8. Optionally run the manual HTTPS check.

## Limitations
This is a local-device prototype, not a global assistant or production backend. It does not sync devices or memory, call an AI model, translate arbitrary text, listen in the background, access public cameras, or control third-party devices. The network card reports Android network capabilities; the HTTPS action tests reachability of one public endpoint. Task records are not encrypted in this preview. Do not store passwords, verification codes, financial data, or sensitive personal content here.

The debug APK is a preview build, not a Play Store release. Keep previous versions until 0.5 has been tested.
