# Lumen Android · Local Backup & Restore Preview 0.7

Version 0.7.0 (versionCode 7); application ID: `com.lumen.mobile.v07`.

## Visible changes
- Adds a Data Vault with user-triggered JSON backup export and restore through Android's system file picker.
- Backs up registered device-node entries and up to 50 local task records.
- Validates backup format, schema version, record counts, and required fields before offering restore.
- Requires explicit confirmation before replacing the app's local node list and task history.
- Preserves the Android Keystore identity key; private keys are never exported.

## Cross-device safety
- Backup files include a fingerprint of the source device identity key.
- On the same device, pending task signatures remain verifiable because the original Keystore key remains in place.
- On a different device, pending/running tasks are changed to REJECTED because their original signatures cannot be verified with the destination device's key.
- Restore only replaces the two documented app data sets; it does not restore credentials, private keys, or arbitrary app files.

## Privacy
- Backup export is initiated by the user and saved to a location selected in Android's file picker.
- Lumen does not upload backups or scan storage.
- The user is responsible for protecting exported JSON files; they may contain task history and device names.
- Existing permissions remain INTERNET and ACCESS_NETWORK_STATE only.

## Build
Requires Android SDK 35, JDK 17, Gradle 8.9 or compatible AGP 8.7.3. Run `gradle assembleDebug`. APK output: `app/build/outputs/apk/debug/app-debug.apk`.

## Phone test
1. Install Lumen 0.7 alongside previous versions.
2. Register one or more device nodes and add a local demo task.
3. Export a JSON backup to Downloads.
4. Remove a node and clear task history.
5. Restore the saved JSON file and confirm the previous nodes and tasks return.
6. Confirm identity check still works and the identity fingerprint is unchanged.
7. Test restore from another device/build: pending tasks should be marked REJECTED rather than executed.

## Limitations
This is local file backup and restore, not cloud sync. It does not transfer the Android Keystore private key, pair devices, or enable remote control. Keep a copy of exported backup files somewhere safe.
