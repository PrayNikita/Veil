use std::collections::HashMap;
use std::ffi::CStr;
use std::os::raw::{c_char, c_int};
use std::sync::Mutex;

use once_cell::sync::Lazy;

use crate::{def_hook, dobby_hook_sym};

const PROP_VALUE_MAX: usize = 92;

static SPOOFED_PROPERTIES: Lazy<Mutex<HashMap<String, String>>> = Lazy::new(|| Mutex::new(HashMap::new()));

pub fn set_properties(json: &str) -> bool {
    match serde_json::from_str::<HashMap<String, String>>(json) {
        Ok(map) => {
            let count = map.len();
            match SPOOFED_PROPERTIES.lock() {
                Ok(mut guard) => *guard = map,
                Err(_) => {
                    warn!("device_spoof_hook: property map lock poisoned");
                    return false;
                }
            }
            info!("device_spoof_hook: loaded {} spoofed properties", count);
            true
        }
        Err(error) => {
            warn!("device_spoof_hook: failed to parse spoofed properties: {}", error);
            false
        }
    }
}

def_hook!(
    system_property_get,
    c_int,
    |name: *const c_char, value: *mut c_char| {
        if !name.is_null() && !value.is_null() {
            if let Ok(name_str) = unsafe { CStr::from_ptr(name) }.to_str() {
                let spoofed = SPOOFED_PROPERTIES
                    .lock()
                    .ok()
                    .and_then(|guard| guard.get(name_str).cloned());
                if let Some(spoofed_value) = spoofed {
                    let bytes = spoofed_value.as_bytes();
                    let len = bytes.len().min(PROP_VALUE_MAX - 1);
                    unsafe {
                        std::ptr::copy_nonoverlapping(bytes.as_ptr(), value as *mut u8, len);
                        *value.add(len) = 0;
                    }
                    return len as c_int;
                }
            }
        }

        match system_property_get_original {
            Some(original) => original(name, value),
            None => 0,
        }
    }
);

pub fn init() {
    dobby_hook_sym!("libc.so", "__system_property_get", system_property_get);
}
