import { createClient } from "@supabase/supabase-js";
import { invoke, isTauri } from "@tauri-apps/api/core";

const url = import.meta.env.VITE_SUPABASE_URL || "https://lyhzawblxcvpgpjrkspc.supabase.co";
const key = import.meta.env.VITE_SUPABASE_PUBLISHABLE_KEY || "sb_publishable_G-EJKck-KO2cgoxaMlg9ag_CQZvDUEY";

// In the packaged Windows app, Supabase refresh/access tokens live in Windows
// Credential Manager. localStorage is used only for browser-based local dev.
const secureStorage = {
  async getItem(name: string): Promise<string | null> {
    if (isTauri()) return await invoke<string | null>("get_secure_item", { key: name });
    return window.localStorage.getItem(name);
  },
  async setItem(name: string, value: string): Promise<void> {
    if (isTauri()) await invoke("set_secure_item", { key: name, value });
    else window.localStorage.setItem(name, value);
  },
  async removeItem(name: string): Promise<void> {
    if (isTauri()) await invoke("delete_secure_item", { key: name });
    else window.localStorage.removeItem(name);
  }
};

export const supabase = createClient(url, key, {
  auth: {
    persistSession: true,
    autoRefreshToken: true,
    detectSessionInUrl: false,
    storage: secureStorage
  },
  realtime: { params: { eventsPerSecond: 10 } }
});