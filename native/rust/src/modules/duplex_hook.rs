use std::ffi::{c_void, CStr, CString};
use std::sync::atomic::{AtomicPtr, Ordering};

use jni::objects::{JObject, JValue};
use jni::sys::{jboolean, jobject};
use jni::JNIEnv;

use crate::{common, dobby_hook};

#[allow(non_upper_case_globals)]
static mut is_same_object_original: Option<extern "C" fn(JNIEnv, JObject, JObject) -> jboolean> = None;

static MESSAGE_HANDLER_CLASS: AtomicPtr<c_void> = AtomicPtr::new(std::ptr::null_mut());

fn call_original(env: &JNIEnv, obj1: &JObject, obj2: &JObject) -> jboolean {
    match unsafe { is_same_object_original } {
        Some(original) => match unsafe { JNIEnv::from_raw(env.get_raw()) } {
            Ok(owned_env) => {
                let owned1 = unsafe { JObject::from_raw(obj1.as_raw()) };
                let owned2 = unsafe { JObject::from_raw(obj2.as_raw()) };
                original(owned_env, owned1, owned2)
            }
            Err(_) => 0,
        },
        None => 0,
    }
}

fn is_same_object(env: JNIEnv, obj1: JObject, obj2: JObject) -> jboolean {
    if obj1.is_null() || obj2.is_null() {
        return call_original(&env, &obj1, &obj2);
    }

    let cached = MESSAGE_HANDLER_CLASS.load(Ordering::Acquire);
    if !cached.is_null() {
        let message_handler_class = unsafe { JObject::from_raw(cached as jobject) };
        if call_original(&env, &obj1, &message_handler_class) != 0 {
            debug!("is_same_object hook: MessageHandler");
            return 0;
        }
    }

    call_original(&env, &obj1, &obj2)
}

pub fn cache_message_handler_class(env: &mut JNIEnv, class_loader: &JObject) -> bool {
    let result = (|| -> Result<(), &'static str> {
        let name = env
            .new_string("com.snapchat.client.duplex.MessageHandler")
            .map_err(|_| "new_string")?;
        let class = env
            .call_method(
                class_loader,
                "loadClass",
                "(Ljava/lang/String;)Ljava/lang/Class;",
                &[JValue::from(&name)],
            )
            .map_err(|_| "loadClass")?
            .l()
            .map_err(|_| "loadClass_result")?;
        let global = env.new_global_ref(&class).map_err(|_| "new_global_ref")?;
        let raw = global.as_raw() as *mut c_void;
        std::mem::forget(global);
        MESSAGE_HANDLER_CLASS.store(raw, Ordering::Release);
        Ok(())
    })();

    match result {
        Ok(()) => true,
        Err(step) => {
            warn!("duplex_hook: failed to resolve MessageHandler at {}", step);
            let _ = env.exception_clear();
            false
        }
    }
}

pub fn native_bridge_active() -> bool {
    extern "C" {
        fn __system_property_get(
            name: *const std::os::raw::c_char,
            value: *mut std::os::raw::c_char,
        ) -> std::os::raw::c_int;
    }
    let key = match CString::new("ro.dalvik.vm.native.bridge") {
        Ok(key) => key,
        Err(_) => return false,
    };
    let mut buf = [0 as std::os::raw::c_char; 92];
    let len = unsafe { __system_property_get(key.as_ptr(), buf.as_mut_ptr()) };
    if len <= 0 {
        return false;
    }
    let value = unsafe { CStr::from_ptr(buf.as_ptr()) }
        .to_string_lossy()
        .to_string();
    !value.is_empty() && value != "0"
}

pub fn init() {
    common::attach_jni_env(|env| {
        dobby_hook!((**env.get_native_interface()).IsSameObject.unwrap() as *mut c_void, is_same_object);
    });
}
