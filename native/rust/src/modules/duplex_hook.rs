use std::ffi::c_void;

use jni::{objects::JObject, sys::jboolean, JNIEnv};

use crate::{common, dobby_hook, util::get_jni_string};

#[allow(non_upper_case_globals)]
static mut is_same_object_original: Option<extern "C" fn(JNIEnv, JObject, JObject) -> jboolean> = None;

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

fn is_same_object_impl(env: &mut JNIEnv, obj1: &JObject, obj2: &JObject) -> jboolean {
    if obj1.is_null() || obj2.is_null() {
        return call_original(env, obj1, obj2);
    }

    let class = match env.find_class("java/lang/Class") {
        Ok(class) => class,
        Err(_) => return call_original(env, obj1, obj2),
    };

    match env.is_instance_of(obj1, class) {
        Ok(true) => {}
        _ => return call_original(env, obj1, obj2),
    }

    let class_name = env
        .call_method(obj1, "getName", "()Ljava/lang/String;", &[])
        .ok()
        .and_then(|value| value.l().ok())
        .and_then(|name| get_jni_string(env, name.into()).ok())
        .unwrap_or_default();

    if class_name.contains("com.snapchat.client.duplex.MessageHandler") {
        debug!("is_same_object hook: MessageHandler");
        return 0;
    }

    call_original(env, obj1, obj2)
}

fn is_same_object(env: JNIEnv, obj1: JObject, obj2: JObject) -> jboolean {
    let mut env = env;
    let result = std::panic::catch_unwind(std::panic::AssertUnwindSafe(|| {
        is_same_object_impl(&mut env, &obj1, &obj2)
    }));
    match result {
        Ok(value) => value,
        Err(_) => {
            error!("native hook 'is_same_object' panicked; falling back to original");
            call_original(&env, &obj1, &obj2)
        }
    }
}

pub fn init() {
    common::attach_jni_env(|env| {
        dobby_hook!((**env.get_native_interface()).IsSameObject.unwrap() as *mut c_void, is_same_object);
    });
}
