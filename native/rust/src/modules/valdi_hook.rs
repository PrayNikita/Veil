#![allow(dead_code, unused_imports)]

use super::util::valdi_utils::{ValdiModule, ModuleTag};
use std::{
    collections::{HashMap, HashSet},
    ffi::c_void,
    sync::{Mutex, MutexGuard},
};
use jni::{objects::JString, JNIEnv};
use once_cell::sync::Lazy;
use crate::{common, config, def_hook, dobby_hook, dobby_hook_sym, util::get_jni_string};

static AASSET_MAP: Lazy<Mutex<HashMap<usize, Vec<u8>>>> = Lazy::new(|| Mutex::new(HashMap::new()));
static LOADER_DATA: Mutex<Option<String>> = Mutex::new(None);
static MISSING_TARGET_WARNED: Lazy<Mutex<HashSet<String>>> = Lazy::new(|| Mutex::new(HashSet::new()));

fn asset_map() -> MutexGuard<'static, HashMap<usize, Vec<u8>>> {
    AASSET_MAP.lock().unwrap_or_else(|poisoned| poisoned.into_inner())
}

fn loader_data() -> Option<String> {
    LOADER_DATA.lock().unwrap_or_else(|poisoned| poisoned.into_inner()).clone()
}

def_hook!(
    aasset_get_length,
    i32,
    |arg0: *mut c_void| {
        let map = asset_map();
        if let Some(buffer) = map.get(&(arg0 as usize)) {
            return buffer.len() as i32;
        }
        drop(map);
        if let Some(original) = aasset_get_length_original {
            return original(arg0);
        }
        0
    }
);

def_hook!(
    aasset_get_buffer,
    *const c_void,
    |arg0: *mut c_void| {
        let map = asset_map();
        if let Some(buffer) = map.get(&(arg0 as usize)) {
            return buffer.as_ptr() as *const c_void;
        }
        drop(map);
        if let Some(original) = aasset_get_buffer_original {
            return original(arg0);
        }
        std::ptr::null()
    }
);

def_hook!(
    aasset_manager_open,
    *mut c_void,
    |arg0: *mut c_void, arg1: *const u8, arg2: i32| {
        let original_fn = match aasset_manager_open_original {
            Some(f) => f,
            None => return std::ptr::null_mut(),
        };

        let handle = original_fn(arg0, arg1, arg2);
        if handle.is_null() || arg1.is_null() {
            return handle;
        }

        let path_cstr = unsafe { std::ffi::CStr::from_ptr(arg1 as *const std::os::raw::c_char) };
        let path = match path_cstr.to_str() {
            Ok(path) => path,
            Err(_) => return handle,
        };

        // Only target compressed Valdi bridge observables
        if !(path.ends_with(".zst") && path.contains("bridge_observables")) {
            return handle;
        }

        let get_buffer_fn = match aasset_get_buffer_original {
            Some(f) => f,
            None => return handle,
        };
        let get_length_fn = match aasset_get_length_original {
            Some(f) => f,
            None => return handle,
        };

        let asset_buffer = get_buffer_fn(handle);
        let asset_length = get_length_fn(handle);

        if asset_buffer.is_null() || asset_length <= 0 {
            return handle;
        }

        let loader_data = match loader_data() {
            Some(data) => data,
            None => {
                warn!("Valdi loader data not yet initialized for {}", path);
                return handle;
            }
        };

        let archive_buffer: Vec<u8> = unsafe {
            std::slice::from_raw_parts(asset_buffer as *const u8, asset_length as usize).to_vec()
        };

        let decompressed = match zstd::stream::decode_all(&archive_buffer[..]) {
            Ok(data) => data,
            Err(e) => {
                error!("Failed to decompress Valdi archive {}: {}", path, e);
                return handle;
            }
        };

        let valdi_module = match ValdiModule::parse(decompressed) {
            Ok(module) => module,
            Err(e) => {
                error!("Failed to parse Valdi module {}: {}", path, e);
                return handle;
            }
        };

        let mut tags = valdi_module.get_tags();
        let mut found = false;

        const TARGET_PATTERNS: &[&str] = &[
            "src/utils/converter.js",
            "utils/converter.js",
            "/converter.js",
            "converter.js",
            "src/utils/index.js",
            "utils/index.js",
        ];

        let mut target_index: Option<usize> = None;
        for pattern in TARGET_PATTERNS {
            if let Some(index) = tags.iter().position(|(tag, _)| {
                tag.to_string()
                    .map(|name| name.ends_with(pattern))
                    .unwrap_or(false)
            }) {
                target_index = Some(index);
                break;
            }
        }

        if let Some(index) = target_index {
            let (tag1, tag2) = &mut tags[index];
            let name = tag1.to_string().unwrap_or_default();
            let mut hooked_content = loader_data.as_bytes().to_vec();
            hooked_content.extend_from_slice(tag2.get_buffer());
            *tag2 = ModuleTag::new(true, hooked_content);
            found = true;
            debug!("Valdi loader prepended to {} in {}", name, path);
        }

        if !found {
            let mut warned = MISSING_TARGET_WARNED.lock().unwrap_or_else(|poisoned| poisoned.into_inner());
            if warned.insert(path.to_string()) {
                warn!(
                    "Valdi loader target (converter.js) not found in {} ({} tags); loader not injected",
                    path,
                    tags.len()
                );
            }
            return handle;
        }

        let compressed = valdi_module.to_bytes();
        match zstd::stream::encode_all(&compressed[..], 3) {
            Ok(compressed_data) => {
                asset_map().insert(handle as usize, compressed_data);
            }
            Err(e) => error!("Failed to re-compress Valdi module: {}", e),
        }
        handle
    }
);

def_hook!(
    aasset_close,
    (),
    |handle: *mut c_void| {
        asset_map().remove(&(handle as usize));
        if let Some(original) = aasset_close_original {
            original(handle);
        }
    }
);

pub extern "system" fn set_valdi_loader(mut env: JNIEnv, _: *mut c_void, code: JString) {
    if let Ok(new_code) = get_jni_string(&mut env, code) {
        LOADER_DATA.lock().unwrap_or_else(|poisoned| poisoned.into_inner()).replace(new_code);
    }
}

pub fn init() {
    if !config::native_config().valdi_hooks {
        return
    }

    dobby_hook_sym!("libandroid.so", "AAsset_getBuffer", aasset_get_buffer);
    dobby_hook_sym!("libandroid.so", "AAsset_getLength", aasset_get_length);
    dobby_hook_sym!("libandroid.so", "AAsset_close", aasset_close);
    dobby_hook_sym!("libandroid.so", "AAssetManager_open", aasset_manager_open);
}
