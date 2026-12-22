use std::sync::Mutex;

pub static MUTEX: Mutex<()> = Mutex::new(());

pub trait HookFallback {
    fn hook_fallback() -> Self;
}

impl HookFallback for () {
    fn hook_fallback() -> Self {}
}

impl HookFallback for i32 {
    fn hook_fallback() -> Self {
        0
    }
}

impl HookFallback for u32 {
    fn hook_fallback() -> Self {
        0
    }
}

impl HookFallback for u8 {
    fn hook_fallback() -> Self {
        0
    }
}

impl HookFallback for i64 {
    fn hook_fallback() -> Self {
        0
    }
}

impl<T> HookFallback for *const T {
    fn hook_fallback() -> Self {
        std::ptr::null()
    }
}

impl<T> HookFallback for *mut T {
    fn hook_fallback() -> Self {
        std::ptr::null_mut()
    }
}

#[macro_export]
macro_rules! def_hook {
    ($func:ident, $ret:ty, | $($arg:ident : $arg_type:ty),* | $body:block) => {
        paste::item! {
            #[allow(non_upper_case_globals)]
            static mut [<$func _original>]: std::option::Option<extern "C" fn($($arg_type),*) -> $ret> = None;

            #[allow(unused_unsafe)]
            fn $func($($arg: $arg_type),*) -> $ret {
                let result = std::panic::catch_unwind(std::panic::AssertUnwindSafe(move || -> $ret {
                    #[allow(unused_unsafe)]
                    unsafe {
                        $body
                    }
                }));
                match result {
                    Ok(value) => value,
                    Err(_) => {
                        error!("native hook '{}' panicked; falling back to original", stringify!($func));
                        #[allow(unused_unsafe)]
                        unsafe {
                            match [<$func _original>] {
                                Some(original) => original($($arg),*),
                                None => <$ret as crate::hook::HookFallback>::hook_fallback(),
                            }
                        }
                    }
                }
            }
        }
    };
}

#[macro_export]
macro_rules! dobby_hook {
    ($sym:expr, $hook:expr) => {
        paste::item! {
            unsafe {
                if let Ok(_) = crate::hook::MUTEX.lock() {
                    if let Some(ptr) = dobby_rs::hook($sym, $hook as *mut std::ffi::c_void).ok().map(|x| x as *mut std::ffi::c_void) {
                        [<$hook _original>] = std::mem::transmute(ptr);
                    }
                }
            }
        }
    };
}

#[macro_export]
macro_rules! dobby_hook_sym {
    ($lib:expr, $sym:expr, $hook:expr) => {
        if let Some(hook_symbol) = dobby_rs::resolve_symbol($lib, $sym) {
            crate::dobby_hook!(hook_symbol, $hook);
            debug!("hooked symbol: {}", $sym);
        } else {
            error!("Failed to resolve symbol: {}", $sym);
        }
    };
}

