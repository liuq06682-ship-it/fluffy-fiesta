# Lumen Android · 1.2.0 Voice Assistant Preview

Version 1.2.0 (versionCode 12); application ID: `com.lumen.mobile.v12`.

## Included milestones

- **0.8 · Module center:** dashboard groups device nodes, local tasks, data vault and communication capabilities.
- **0.9 · Privacy and permissions:** microphone permission is requested only after the user taps voice input. No background recording or wake-word listener.
- **1.0 · Stability baseline:** existing device identity, signed local task execution and backup/restore remain available.
- **1.1 · AI service connection:** user can enter an HTTPS Chat Completions-compatible endpoint, model and API key for a direct request.
- **1.2 · Voice interaction:** Android system speech recognition converts speech to editable text; Android TextToSpeech reads text and AI replies aloud. AI prompt requests natural bilingual translation that preserves tone, emotion and politeness.

## Voice and AI setup

1. Install the APK and tap **开始语音输入**. Grant microphone permission when Android asks.
2. Choose Chinese or English before starting recognition. The system speech recognition activity returns text to the input box. Review or edit it before sending. Speech output selects Chinese or English voice based on the response text; availability depends on installed TTS language data.
3. Tap **配置 AI 服务并发送**, enter an HTTPS Chat Completions endpoint, model name and API key.
4. Lumen sends the current text to that endpoint and reads a successful response aloud.

The API key is held only in memory for the current request; it is not saved to SharedPreferences, source code or the repository. You will need to enter it again for another request. Use only an AI provider you trust. The provider receives the text you submit.

## Existing local features

- Android Keystore EC identity key and challenge signature check.
- Local allow-listed signed demo task queue with signature verification.
- Up to 20 locally registered device-node labels (not real pairing).
- JSON backup and restore for device-node entries and task history.
- Cross-device restores reject pending tasks whose original signatures cannot be verified.

## Permissions and privacy

- INTERNET and ACCESS_NETWORK_STATE for connectivity and user-triggered AI requests.
- RECORD_AUDIO for explicit voice input only.
- No contacts, location or camera permission.
- No always-on microphone, background recording, wake-word service, cloud backup, automatic device discovery or remote device control.
- Speech recognition availability and accuracy depend on the Android device's installed recognition service and network/provider support.
- Speech output depends on an installed Android TTS engine and language data.

## Build

Requires Android SDK 35, JDK 17, Gradle 8.9 or compatible AGP 8.7.3. Run `gradle assembleDebug` from this directory. APK output: `app/build/outputs/apk/debug/app-debug.apk`.

## Phone test checklist

1. Install Lumen 1.2 alongside older builds (application ID is version-specific).
2. Tap voice input and grant microphone permission.
3. Speak a short Chinese sentence; confirm recognized text appears and can be edited.
4. Tap **朗读输入内容** and confirm system speech output works.
5. Configure a trusted HTTPS AI endpoint and API key; send a simple prompt and confirm a reply.
6. Try a bilingual sentence and assess whether its tone is preserved.
7. Confirm denying microphone permission does not break text entry or existing local features.
8. Re-test device identity, local task signature verification, backup export and restore.

## Known limitations

This release adds voice input/output and a configurable one-turn AI request. It is not a full duplex live voice conversation, does not keep a persistent multi-turn chat history, and does not implement always-on wake words. Real cross-device pairing, encrypted cloud synchronization and remote control still require a separately deployed secure backend and explicit device authorization. The app has not yet been tested on the user's physical phone.
