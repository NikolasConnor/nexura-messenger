//! Platform-independent domain primitives for Nexura Messenger.
//!
//! Keep network transport, Supabase credentials, Android UI, and session
//! ownership in Kotlin. This crate starts with deterministic, side-effect-free
//! operations so Kotlin and Rust behavior can be compared safely.

uniffi::setup_scaffolding!();

/// Maximum UTF-8 byte length accepted by the initial text-message contract.
/// This is intentionally conservative and must be reconciled with the server
/// contract before the Rust implementation is enabled in production.
pub const DEFAULT_MAX_TEXT_BYTES: usize = 16 * 1024;

/// Minimal text-message input crossing the Kotlin/Rust boundary.
#[derive(Debug, Clone, uniffi::Record)]
pub struct MessageDraft {
    pub text: String,
}

/// Stable delivery states shared with the Kotlin facade.
#[derive(Debug, Clone, Copy, PartialEq, Eq, uniffi::Enum)]
pub enum DeliveryState {
    Queued,
    Sending,
    Sent,
    Failed,
}

/// Validates a text draft without mutating it or performing network I/O.
///
/// The Kotlin implementation remains authoritative until parity tests verify
/// that these rules match the existing server/client contract.
#[uniffi::export]
pub fn validate_text_draft(draft: MessageDraft) -> bool {
    let normalized = draft.text.trim();
    !normalized.is_empty() && draft.text.len() <= DEFAULT_MAX_TEXT_BYTES
}

/// Computes a bounded exponential retry delay in milliseconds.
///
/// Attempts are one-based. The result is capped to avoid unbounded backoff.
/// Jitter is deliberately left to the caller so it can be injected and tested.
#[uniffi::export]
pub fn retry_delay_ms(attempt: u32) -> u64 {
    const BASE_MS: u64 = 1_000;
    const MAX_MS: u64 = 5 * 60 * 1_000;

    if attempt == 0 {
        return 0;
    }

    let shift = attempt.saturating_sub(1).min(18);
    BASE_MS.saturating_mul(1_u64 << shift).min(MAX_MS)
}

/// Applies the allowed delivery-state transition rules.
#[uniffi::export]
pub fn can_transition_delivery_state(from: DeliveryState, to: DeliveryState) -> bool {
    use DeliveryState::{Failed, Queued, Sending, Sent};

    matches!(
        (from, to),
        (Queued, Sending)
            | (Sending, Sent)
            | (Sending, Failed)
            | (Failed, Queued)
            | (Failed, Sending)
    )
}

#[cfg(test)]
mod tests {
    use super::*;

    #[test]
    fn rejects_empty_or_whitespace_only_text() {
        assert!(!validate_text_draft(MessageDraft { text: String::new() }));
        assert!(!validate_text_draft(MessageDraft {
            text: "  \n\t ".to_owned()
        }));
    }

    #[test]
    fn accepts_non_empty_text_within_limit() {
        assert!(validate_text_draft(MessageDraft {
            text: "Привет, Nexura!".to_owned()
        }));
    }

    #[test]
    fn rejects_text_over_limit() {
        assert!(!validate_text_draft(MessageDraft {
            text: "x".repeat(DEFAULT_MAX_TEXT_BYTES + 1)
        }));
    }

    #[test]
    fn retry_delay_is_bounded_and_zero_for_zero_attempt() {
        assert_eq!(retry_delay_ms(0), 0);
        assert_eq!(retry_delay_ms(1), 1_000);
        assert_eq!(retry_delay_ms(2), 2_000);
        assert_eq!(retry_delay_ms(3), 4_000);
        assert_eq!(retry_delay_ms(100), 300_000);
    }

    #[test]
    fn delivery_transitions_are_explicit() {
        assert!(can_transition_delivery_state(
            DeliveryState::Queued,
            DeliveryState::Sending
        ));
        assert!(can_transition_delivery_state(
            DeliveryState::Sending,
            DeliveryState::Sent
        ));
        assert!(!can_transition_delivery_state(
            DeliveryState::Sent,
            DeliveryState::Queued
        ));
        assert!(!can_transition_delivery_state(
            DeliveryState::Queued,
            DeliveryState::Sent
        ));
    }
}
