use std::ffi::{c_void, CStr};

use jni::{objects::{JByteArray, JMethodID, JValue}, signature::ReturnType};
use nix::libc;
use once_cell::sync::OnceCell;

use crate::{common::{self}, def_hook, dobby_hook, sig};

#[repr(C)]
#[derive(Copy, Clone)]
struct RefCountedSliceByteBuffer {
    ref_counter: *mut c_void,
    length: usize,
    data: *mut u8
}

#[repr(C)]
struct GrpcByteBuffer {
    reserved: *mut c_void,
    type_: *mut c_void,
    compression: *mut c_void,
    slice_buffer: *mut RefCountedSliceByteBuffer
}

static NATIVE_LIB_ON_UNARY_CALL_METHOD: OnceCell<JMethodID> = OnceCell::new();
const MAX_REF_COUNTER_HEADER_SIZE: usize = 4096;

def_hook!(
    unary_call,
    *mut c_void,
    |unk1: *mut c_void, uri: *const u8, grpc_byte_buffer: *mut *mut GrpcByteBuffer, unk4: *mut c_void, unk5: *mut c_void, unk6: *mut c_void| {
        let call_original = || -> *mut c_void {
            match unary_call_original {
                Some(original) => original(unk1, uri, grpc_byte_buffer, unk4, unk5, unk6),
                None => std::ptr::null_mut(),
            }
        };

        if uri.is_null() || grpc_byte_buffer.is_null() {
            return call_original();
        }

        let byte_buffer = *grpc_byte_buffer;
        if byte_buffer.is_null() || (*byte_buffer).slice_buffer.is_null() {
            return call_original();
        }

        let mut slice_buffer = *(*byte_buffer).slice_buffer;

        if slice_buffer.ref_counter.is_null() || slice_buffer.data.is_null() {
            return call_original();
        }

        let method_id = match NATIVE_LIB_ON_UNARY_CALL_METHOD.get() {
            Some(method_id) => method_id,
            None => return call_original(),
        };

        let java_vm = common::java_vm();
        let mut env = match java_vm.get_env() {
            Ok(env) => env,
            Err(_) => return call_original(),
        };

        let slice_buffer_length = slice_buffer.length;
        if slice_buffer_length > i32::MAX as usize {
            return call_original();
        }

        let jni_buffer = match env.new_byte_array(slice_buffer_length as i32) {
            Ok(buffer) => buffer,
            Err(_) => return call_original(),
        };
        let slice_data = unsafe { std::slice::from_raw_parts(slice_buffer.data as *const i8, slice_buffer_length) };
        if env.set_byte_array_region(&jni_buffer, 0, slice_data).is_err() {
            return call_original();
        }

        let uri_str = match unsafe { CStr::from_ptr(uri as *const std::os::raw::c_char) }.to_str() {
            Ok(uri_str) => uri_str,
            Err(_) => return call_original(),
        };

        let uri_string = match env.new_string(uri_str) {
            Ok(uri_string) => uri_string,
            Err(_) => return call_original(),
        };

        let native_request_data_object = match env.call_method_unchecked(
            common::native_lib_instance(),
            method_id,
            ReturnType::Object,
            &[
                JValue::from(&uri_string).as_jni(),
                JValue::from(&jni_buffer).as_jni()
            ]
        ) {
            Ok(result) => match result.l() {
                Ok(object) => object,
                Err(_) => return call_original(),
            },
            Err(_) => return call_original(),
        };

        if native_request_data_object.is_null() {
            return call_original();
        }

        let is_canceled = match env
            .get_field(&native_request_data_object, "canceled", "Z")
            .and_then(|value| value.z())
        {
            Ok(is_canceled) => is_canceled,
            Err(_) => return call_original(),
        };

        if is_canceled {
            info!("canceled request for {}", uri_str);
            return std::ptr::null_mut();
        }

        let new_buffer: JByteArray = match env
            .get_field(&native_request_data_object, "buffer", "[B")
            .and_then(|value| value.l())
        {
            Ok(buffer) if !buffer.is_null() => buffer.into(),
            _ => return call_original(),
        };
        let new_buffer_length = match env.get_array_length(&new_buffer) {
            Ok(length) if length >= 0 => length as usize,
            _ => return call_original(),
        };

        let mut new_buffer_data = vec![0i8; new_buffer_length];
        if env.get_byte_array_region(&new_buffer, 0, new_buffer_data.as_mut_slice()).is_err() {
            return call_original();
        }

        let ref_counter_addr = slice_buffer.ref_counter as usize;
        let data_addr = slice_buffer.data as usize;
        let ref_counter_struct_size = match data_addr.checked_sub(ref_counter_addr) {
            Some(size) if size <= MAX_REF_COUNTER_HEADER_SIZE => size,
            _ => return call_original(),
        };
        let allocation_size = match ref_counter_struct_size.checked_add(new_buffer_length) {
            Some(size) if size > 0 => size,
            _ => return call_original(),
        };

        let new_ref = unsafe { libc::malloc(allocation_size) as *mut c_void };
        if new_ref.is_null() {
            return call_original();
        }

        unsafe {
            libc::memcpy(new_ref, slice_buffer.ref_counter, ref_counter_struct_size);
            if new_buffer_length > 0 {
                libc::memcpy(
                    new_ref.offset(ref_counter_struct_size as isize),
                    new_buffer_data.as_ptr() as *const c_void,
                    new_buffer_length
                );
            }
        }

        slice_buffer.ref_counter = new_ref;
        slice_buffer.length = new_buffer_length;
        slice_buffer.data = new_ref.offset(ref_counter_struct_size as isize) as *mut u8;

        // update the grpc byte buffer
        *(*byte_buffer).slice_buffer = slice_buffer;

        debug!("unary_call {}", uri_str);

        match unary_call_original {
            Some(original) => original(unk1, uri, grpc_byte_buffer, unk4, unk5, unk6),
            None => std::ptr::null_mut(),
        }
    }
);

pub fn init() {
    if let Some(signature) = sig::find_signature(
        &common::CLIENT_MODULE, 
        "A8 03 1F F8 ?? ?? 00 94 ?? ?? ?? 91 ?? ?? ?? A9", -0x48,
        "0A 90 00 F0 3F F9", -0x37
    ) {
        dobby_hook!(signature as *mut c_void, unary_call);
        common::attach_jni_env(|env| {
            NATIVE_LIB_ON_UNARY_CALL_METHOD.set(
                env.get_method_id(
                    env.get_object_class(common::native_lib_instance()).unwrap(),
                        "onNativeUnaryCall", 
                        "(Ljava/lang/String;[B)Lio/github/praynikita/veil/nativelib/NativeRequestData;"
                ).expect("Failed to get onNativeUnaryCall method id")
            ).expect("unary call method already set");
        });
    } else {
        error!("Can't find unaryCall signature");
    }
}
