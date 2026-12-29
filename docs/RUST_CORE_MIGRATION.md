# Nexura Messenger — Rust Core migration plan

## Decision and invariants

- Migration scope: Rust Core only. Keep the existing Android application, Jetpack Compose UI, navigation, screens, and user-facing behavior in Kotlin.
- Keep the existing Supabase project and contracts. Do not change database schema, RLS policies, Edge Functions, authentication, Realtime channels, or Storage behavior as part of the initial migration.
- This is an additive migration. The existing Kotlin implementation remains the fallback until each Rust capability passes parity tests.
- Do not merge this branch into `main` or release branches without explicit approval.
- Do not claim production E2EE: the current cryptographic implementation must be audited independently before any security migration.

## Target architecture

```
Jetpack Compose UI (Kotlin; unchanged)
          |
          v
Kotlin repositories / use cases
          |
          v
NexuraCore interface (Kotlin facade)
          |
      UniFFI/JNI boundary
          |
          v
Rust core (pure domain logic + local persistence adapters)
          |
          +-- message validation and normalization
          +-- outgoing queue and retry policy
          +-- local message state transitions
          +-- attachment metadata validation
          +-- cryptographic primitives (later, after audit)
          |
          v
Existing Supabase Kotlin/network adapter
(Auth, Postgres, Realtime, Storage remain authoritative)
```

Rust must not make direct assumptions about Supabase credentials or bypass existing Kotlin auth/session handling. Network transport stays in the current Kotlin layer initially; Rust receives typed data and returns typed decisions.

## Migration phases

### Phase 0 — Baseline and safety (current)
- Pin the migration branch to the current Android feature-branch commit.
- Record the current Gradle/Kotlin/Android toolchain and Supabase boundary.
- Add an isolated Rust crate and migration contract.
- No changes to Android UI, database, auth, or release workflow.

### Phase 1 — Rust crate and Kotlin boundary
- Build a Rust library for Android ABIs (arm64-v8a first; add armeabi-v7a and x86_64 only if required).
- Use UniFFI-generated Kotlin bindings; keep generated code out of hand-maintained source.
- Add a thin Kotlin `NexuraCore` facade and dependency injection seam.
- Add CI for `cargo fmt --check`, `cargo clippy -- -D warnings`, `cargo test`, and Android debug assembly.
- Verify ABI packaging and app startup on a physical device/emulator.

### Phase 2 — First production-safe domain slice
- Move pure message validation/normalization and delivery-state transitions to Rust.
- Keep Supabase calls, realtime subscription lifecycle, and UI state in Kotlin.
- Run parity tests against existing Kotlin behavior for empty text, whitespace, length limits, attachments, and state transitions.
- Feature-gate Rust implementation with a Kotlin fallback.

### Phase 3 — Outgoing queue and local persistence
- Define durable queue semantics: idempotency key, enqueue, retry, delivered/failed states, cancellation, and process-death recovery.
- Choose and benchmark a persistence format before committing to SQLite/SQLCipher or another store.
- Ensure queue replay cannot duplicate messages; reconcile with server IDs and existing Supabase records.
- Add offline/online, process-kill, and clock-skew tests.

### Phase 4 — Media and synchronization support
- Move CPU-heavy metadata parsing, hashing, and bounded transformations to Rust only where benchmarks justify it.
- Keep uploads/downloads and Supabase Storage authorization in Kotlin.
- Preserve current media URL and permission behavior.

### Phase 5 — Cryptography (separate security review)
- Inventory current E2EE protocol, key lifecycle, identity verification, backup/recovery, and compatibility.
- Select audited primitives and a documented protocol; do not invent a custom protocol.
- Add known-answer, fuzz, tamper, downgrade, and cross-version interoperability tests.
- Do not label messages E2EE or switch production traffic until independent review and migration compatibility are complete.

### Phase 6 — Gradual rollout
- Enable one capability at a time behind a remote/local feature flag.
- Compare Rust and Kotlin outputs in tests/shadow mode before switching.
- Track crashes, latency, queue depth, duplicate-send rate, and sync failures.
- Retain a rollback path until multiple stable releases have shipped.

## Non-goals for this migration
- Rewriting Compose screens or navigation.
- Replacing Supabase or moving user data.
- Changing database schema or security policies.
- Replacing the current networking stack before parity is proven.
- Releasing an APK from this initial scaffold.

## Acceptance gates
1. Existing Android debug build remains green with the migration scaffold present.
2. Rust unit tests, formatting, and clippy pass.
3. Generated Kotlin bindings compile and package for the supported Android ABI.
4. Kotlin/Rust parity tests pass for each migrated capability.
5. Offline/retry/process-death tests pass before the queue becomes authoritative.
6. Security review passes before any cryptographic cutover.
7. No production rollout until explicit approval.
