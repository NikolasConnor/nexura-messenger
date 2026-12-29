# Nexura Core

Initial platform-independent Rust domain crate for Nexura Messenger.

## Current scope

This is an isolated scaffold, not yet connected to the Android application. It contains deterministic primitives for:

- validating a non-empty text draft against a provisional byte limit;
- calculating bounded exponential retry delays;
- validating explicit message-delivery state transitions.

The Kotlin implementation remains authoritative. The provisional text limit must be checked against the existing application and server contract before use.

## Local checks

From this directory:

```sh
cargo fmt --all -- --check
cargo clippy --all-targets --all-features -- -D warnings
cargo test --all-features
```

## Android integration status

Not integrated yet. The next step is to generate UniFFI Kotlin bindings, package the Rust library for Android ABIs, and introduce a Kotlin facade behind a feature flag. Do not enable this crate in production until parity tests pass.
