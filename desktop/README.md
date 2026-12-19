# Nexura Messenger Desktop

Windows client built with Tauri 2, React and TypeScript. The Windows installer is generated as an NSIS .exe.

## Local build (Windows 10/11)

Prerequisites: Node.js 22+, Rust stable with MSVC, Microsoft C++ Build Tools and WebView2 Runtime.

~~~powershell
cd desktop
npm install
powershell -ExecutionPolicy Bypass -File .\scripts\generate-icon.ps1
npm run tauri -- build
~~~

Installer output: src-tauri/target/release/bundle/nsis/

Optional environment overrides: VITE_SUPABASE_URL and VITE_SUPABASE_PUBLISHABLE_KEY. Only the public/publishable Supabase key is used. Never put a service-role key, LiveKit API secret or other server secret in the desktop app.

## Desktop alpha scope

Implemented:
- Supabase email/password sign-in and registration.
- Conversation list using existing membership, settings, unread and presence APIs.
- Realtime message refresh.
- Cloud-history message decryption and encrypted cloud-message sending in cloud-mode chats.
- Per-user archive and pin settings.
- Desktop three-pane layout, chat search, unread/archive filters and sign-out.

Not yet ported or accepted for Windows:
- Nexura Olm E2EE device/key lifecycle and secret-chat send/decrypt. Secret chats are read-only in this alpha; ciphertext is never shown as plaintext and sending is blocked.
- Attachments, media encryption, audio playback/recording, stickers, reactions, replies, edit/delete, scheduled messages, contacts import/discovery, stories, tray/background notifications, profile editing and settings.
- LiveKit audio/video calling and TURN fallback.
- Full accessibility, offline outbox, multi-device recovery and Windows installer signing/auto-update.

This is an alpha foundation, not a feature-complete replacement for Android. Do not treat the Android E2EE proof-of-concept as production-ready. Windows E2EE must reuse the reviewed Nexura crypto implementation and pass cross-platform interoperability tests before secret chats are enabled.

## CI

Pushing changes under desktop/ to desktop/windows-client-alpha starts the Windows build workflow. It uploads the NSIS installer as a GitHub Actions artifact for testing, not as a signed public release.