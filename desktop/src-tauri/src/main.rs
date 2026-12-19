#![cfg_attr(not(debug_assertions), windows_subsystem = "windows")]

use keyring::{Entry, Error as KeyringError};

// Windows Credential Manager stores password data as UTF-16 and has a 2560-byte
// credential-blob limit. Keep each chunk to 1000 UTF-16 code units (at most 2000
// bytes), leaving headroom for the platform backend. Supabase sessions can be larger.
const MAX_CHUNK_UTF16_UNITS: usize = 1000;

fn entry(key: &str) -> Result<Entry, String> {
    Entry::new("com.nexura.messenger.desktop", key).map_err(|error| error.to_string())
}

fn read_password(key: &str) -> Result<Option<String>, String> {
    match entry(key)?.get_password() {
        Ok(value) => Ok(Some(value)),
        Err(KeyringError::NoEntry) => Ok(None),
        Err(error) => Err(error.to_string()),
    }
}

fn delete_password(key: &str) -> Result<(), String> {
    match entry(key)?.delete_credential() {
        Ok(()) | Err(KeyringError::NoEntry) => Ok(()),
        Err(error) => Err(error.to_string()),
    }
}

fn split_utf8(value: &str) -> Vec<String> {
    let mut chunks = Vec::new();
    let mut current = String::new();
    let mut current_utf16_units = 0;

    for character in value.chars() {
        let units = character.len_utf16();
        if current_utf16_units + units > MAX_CHUNK_UTF16_UNITS && !current.is_empty() {
            chunks.push(std::mem::take(&mut current));
            current_utf16_units = 0;
        }
        current.push(character);
        current_utf16_units += units;
    }

    if !current.is_empty() {
        chunks.push(current);
    }
    chunks
}

#[tauri::command]
fn get_secure_item(key: String) -> Result<Option<String>, String> {
    let count_key = format!("{key}.__chunks");
    if let Some(count) = read_password(&count_key)? {
        let count: usize = count
            .parse()
            .map_err(|_| "Invalid secure-session chunk metadata".to_string())?;
        if count > 128 {
            return Err("Secure-session chunk count is invalid".to_string());
        }

        let mut value = String::new();
        for index in 0..count {
            let chunk_key = format!("{key}.__chunk_{index}");
            let chunk = read_password(&chunk_key)?
                .ok_or_else(|| format!("Secure-session data is incomplete (part {index})"))?;
            value.push_str(&chunk);
        }
        return Ok(Some(value));
    }

    // Backward compatibility: read sessions saved by earlier desktop builds.
    read_password(&key)
}

#[tauri::command]
fn set_secure_item(key: String, value: String) -> Result<(), String> {
    let chunks = split_utf8(&value);
    let count_key = format!("{key}.__chunks");
    let previous_count = read_password(&count_key)?
        .and_then(|count| count.parse::<usize>().ok())
        .unwrap_or(0);

    for (index, chunk) in chunks.iter().enumerate() {
        let chunk_key = format!("{key}.__chunk_{index}");
        if let Err(error) = entry(&chunk_key).and_then(|credential| {
            credential.set_password(chunk).map_err(|e| e.to_string())
        }) {
            for written in 0..index {
                let _ = delete_password(&format!("{key}.__chunk_{written}"));
            }
            return Err(error);
        }
    }

    if let Err(error) = entry(&count_key).and_then(|credential| {
        credential
            .set_password(&chunks.len().to_string())
            .map_err(|e| e.to_string())
    }) {
        for index in 0..chunks.len() {
            let _ = delete_password(&format!("{key}.__chunk_{index}"));
        }
        return Err(error);
    }

    for index in chunks.len()..previous_count {
        delete_password(&format!("{key}.__chunk_{index}"))?;
    }

    // Remove any legacy single-credential value after the chunked copy is committed.
    delete_password(&key)?;
    Ok(())
}

#[tauri::command]
fn delete_secure_item(key: String) -> Result<(), String> {
    let count_key = format!("{key}.__chunks");
    let count = read_password(&count_key)?
        .and_then(|value| value.parse::<usize>().ok())
        .unwrap_or(0)
        .min(128);

    for index in 0..count {
        delete_password(&format!("{key}.__chunk_{index}"))?;
    }
    delete_password(&count_key)?;
    delete_password(&key)
}

fn main() {
    tauri::Builder::default()
        .invoke_handler(tauri::generate_handler![
            get_secure_item,
            set_secure_item,
            delete_secure_item
        ])
        .run(tauri::generate_context!())
        .expect("failed to run Nexura Messenger");
}


#[cfg(test)]
mod tests {
    use super::{split_utf8, MAX_CHUNK_UTF16_UNITS};

    #[test]
    fn chunks_ascii_below_windows_utf16_limit() {
        let value = "a".repeat(12_345);
        let chunks = split_utf8(&value);
        assert!(chunks.len() > 1);
        assert!(chunks.iter().all(|chunk| chunk.encode_utf16().count() <= MAX_CHUNK_UTF16_UNITS));
        assert_eq!(chunks.concat(), value);
    }

    #[test]
    fn chunks_non_bmp_characters_without_splitting_surrogates() {
        let value = "🦊".repeat(3_001);
        let chunks = split_utf8(&value);
        assert!(chunks.len() > 1);
        assert!(chunks.iter().all(|chunk| chunk.encode_utf16().count() <= MAX_CHUNK_UTF16_UNITS));
        assert_eq!(chunks.concat(), value);
    }
}
