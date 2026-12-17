# Lumen Android · Node Center Preview 0.6

Version 0.6.0 (versionCode 6); application ID: `com.lumen.mobile.v06`.

## Visible changes
- Introduces a multi-device node center.
- Allows the user to register and remove up to 20 named device entries locally.
- Each additional entry is explicitly marked **unpaired**; this release does not claim a real network connection.
- Retains the local device identity, HTTPS reachability test, signed local task workflow, and task history from 0.5.
- Uses a separate application ID so 0.3, 0.4, 0.5, and 0.6 can be installed side by side.

## Privacy and security
- Device entries are stored only in this app's private SharedPreferences.
- No contacts, location, camera, microphone, background listening, or new permissions are added.
- No discovery of nearby devices, remote commands, cloud sync, or real pairing in this preview.
- Real multi-device pairing will require a later authenticated handshake and backend or a mutually reachable local network path.

## Build
Requires Android SDK 35, JDK 17, Gradle 8.9 or compatible AGP 8.7.3. Run `gradle assembleDebug`. APK output: `app/build/outputs/apk/debug/app-debug.apk`.

## Phone test
1. Install alongside earlier versions.
2. Open the new **设备节点** section.
3. Register a tablet or computer by a display name.
4. Confirm it is shown as **未配对 · 仅本机登记**.
5. Delete the entry and confirm it disappears.
6. Verify identity check, HTTPS test, and local task center still work.

## Limitations
This is a local prototype. Registering a device name does not connect to that device. Real pairing, secure multi-device communication, AI services, and cross-device collaboration are future milestones and will be labeled as available only after implemented and tested.
