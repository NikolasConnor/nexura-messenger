# Nexura Messenger — delivery roadmap and quality gates

This roadmap is maintained against `design/v0.8.0-messenger-redesign`. A feature is not considered complete because its UI or API method exists; it must pass the acceptance checks below.

## Delivery phases

### Phase 0 — baseline and release safety
- Preserve the current stable/recovery branches and the v0.8.0 baseline.
- Keep Android, browser crypto, web, and Supabase checks visible in CI.
- Audit database RLS, grants, RPC functions, migrations, and client/server boundaries.
- Fix existing CI failures before adding dependent features.
- Do not merge this work into `main` or a release branch without explicit approval.

### Phase 1 — chat list and organization
- Server-backed per-user archive and pin state.
- Swipe left to archive; swipe right to pin/unpin; unarchive from the archive filter.
- Distinguish conversation pins from pinned messages.
- Then add sort modes, pull-to-refresh, presence dots, muted state, and media thumbnails.
- Keep unread counts sourced from the server and preserve account-specific state across devices.

### Phase 2 — message reliability and completeness
- Verify edit/delete, replies, forwarding, reactions, receipts, attachments, stickers and GIFs.
- Add retry/idempotency and authorization tests for all message mutations.
- Verify media previews without leaking plaintext or private storage URLs.

### Phase 3 — social features
- Story view tracking and replies, profile QR, contact discovery, verification workflow.
- Enforce privacy boundaries and rate limits on the server.

### Phase 4 — voice and video calls
- Validate incoming/outgoing call lifecycle, permissions, audio routing, reconnect and background behavior on physical devices.
- Keep transport encryption distinct from true end-to-end media encryption.

### Phase 5 — security and privacy
- Complete E2EE key publication/consumption, identity verification, device revocation, backup/restore and multi-device tests.
- Only enable secret-chat UX after protocol and recovery review.
- Add app lock, biometric unlock and MFA with secure lifecycle handling.

### Phase 6 — offline and synchronization
- Durable outbox, retry policy, conflict resolution, offline reads, multi-device sync and push delivery.
- Prove no message loss or duplication through restart/network fault tests.

### Phase 7 — polish and accessibility
- Light/dark/system themes, localization, text scaling, accessibility, startup/memory/performance profiling.

## Definition of Done

Every phase must satisfy all applicable checks:

1. Gradle debug build succeeds and the APK is inspectable.
2. Rust core/JNI/WASM checks pass when affected.
3. Unit and integration tests pass; UI tests cover primary and failure paths.
4. Supabase migrations apply cleanly and are represented in the repository.
5. RLS is enabled on exposed tables; policies enforce ownership and membership; no client embeds service-role secrets.
6. Realtime, offline, retry, duplicate-event and account-switch scenarios are tested where relevant.
7. Existing tests and unaffected flows remain green.
8. CI artifacts are generated; QA release is published only after successful build.
9. Physical-device acceptance is recorded for hardware-dependent features.
10. Known limitations are documented. No feature is described as production-ready without evidence.

## Current baseline findings (2026-12-18)

- Android v0.8.0 debug build passed on the redesign branch before the latest chat-list work.
- Browser crypto CI had a reproducible failure because `crypto-wasm/Cargo.toml` pinned yanked `serde = 1.0.229`; updated to the already-used `1.0.230` and enabled this branch in that workflow. The follow-up CI run must pass before the issue is closed.
- Supabase project is active on PostgreSQL 17.11. All inspected public tables have RLS enabled.
- Supabase advisors report 16 RLS init-plan performance warnings, one SECURITY DEFINER function warning, one multiple-permissive-policy warning, and leaked-password protection disabled. The SECURITY DEFINER RPC was inspected: it requires `auth.uid()`, serializes creation per user, and creates only the caller's Saved Messages conversation. Do not weaken it or remove its intended authenticated access without a reviewed replacement.
- Added `conversation_user_settings` with per-user RLS policies for archive/pin state; authenticated-user insert smoke test passed in a rolled-back transaction.
- E2EE source documentation explicitly identifies the current crypto core as a proof of concept and says it is not yet a production-ready end-to-end integration. Keep that limitation until full Android/web interoperability, key-directory, identity-verification, backup/recovery and security review tests pass.
- LiveKit integration exists, but README requires two-device, cross-network acceptance before calling voice/video calls complete.

## Release discipline

Work stays on `design/v0.8.0-messenger-redesign`. Do not merge into `main`, `release/android-text-v0.8.0`, or another release branch without the user's explicit approval. Preserve the current baseline and publish only clearly marked QA builds.
