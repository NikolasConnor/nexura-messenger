#![cfg_attr(not(debug_assertions), windows_subsystem = "windows")]

use keyring::{Entry, Error as KeyringError};

// Windows Credential Manager limits a generic credential blob to 2560 bytes.
// Keep each piece comfortably below that limit; Supabase session JSON can be larger.
const MAX_CHUNK_BYTES: usize = 1800;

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
    let mut current_bytes = 0;

    for character in value.chars() {
        let size = character.len_utf8();
        if current_bytes + size > MAX_CHUNK_BYTES && !current.is_empty() {
            chunks.push(std::mem::take(&mut current));
            current_bytes = 0;
        }
        current.push(character);
        current_bytes += size;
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
