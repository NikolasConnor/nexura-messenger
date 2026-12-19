#![cfg_attr(not(debug_assertions), windows_subsystem = "windows")]

#[tauri::command]
fn get_secure_item(key: String) -> Result<Option<String>, String> {
    let entry = keyring::Entry::new("com.nexura.messenger.desktop", &key)
        .map_err(|error| error.to_string())?;
    match entry.get_password() {
        Ok(value) => Ok(Some(value)),
        Err(keyring::Error::NoEntry) => Ok(None),
        Err(error) => Err(error.to_string()),
    }
}

#[tauri::command]
fn set_secure_item(key: String, value: String) -> Result<(), String> {
    let entry = keyring::Entry::new("com.nexura.messenger.desktop", &key)
        .map_err(|error| error.to_string())?;
    entry.set_password(&value).map_err(|error| error.to_string())
}

#[tauri::command]
fn delete_secure_item(key: String) -> Result<(), String> {
    let entry = keyring::Entry::new("com.nexura.messenger.desktop", &key)
        .map_err(|error| error.to_string())?;
    match entry.delete_credential() {
        Ok(()) | Err(keyring::Error::NoEntry) => Ok(()),
        Err(error) => Err(error.to_string()),
    }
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