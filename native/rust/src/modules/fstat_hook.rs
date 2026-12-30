
use std::fs;

use nix::libc;

use crate::{config::{self, native_config}, def_hook, dobby_hook_sym};

const ANALYTICS_QUEUES: &[&str] = &[
    "q0",
    "q1",
    "q2",
    "q3",
    "q12",
    "shadow",
    "gce_best_effort",
    "tte",
];

fn is_analytics_queue(link_str: &str) -> bool {
    const QUEUES_MARKER: &str = "files/blizzardv2/queues";
    let Some(index) = link_str.find(QUEUES_MARKER) else {
        return false;
    };
    let rest = &link_str[index + QUEUES_MARKER.len()..];
    let segment = rest.trim_start_matches('/').split('/').next().unwrap_or("");
    ANALYTICS_QUEUES.iter().any(|queue| {
        segment == *queue
            || segment.starts_with(&format!("{}.", queue))
            || segment.starts_with(&format!("{}-", queue))
            || segment.starts_with(&format!("{}_", queue))
    })
}

def_hook!(
    fstat_hook,
    i32, 
    |fd: i32, statbuf: *mut libc::stat| {
        if let Ok(link) = fs::read_link("/proc/self/fd/".to_owned() + &fd.to_string()) {
            let link_str = link.to_string_lossy();
            let config = native_config();
            if config.disable_metrics && is_analytics_queue(&link_str) {
                if libc::ftruncate(fd, 0) == -1 {
                    warn!("Failed to truncate analytics queue {}", link_str);
                }
            }
    
            if config.disable_bitmoji {
                if link_str.contains("com.snap.file_manager_4_SCContent") {
                    return -1;
                }
                if link_str.contains("/files/file_manager/") {
                    let lower = link_str.to_lowercase();
                    if lower.contains("bitmoji") {
                        return -1;
                    }
                }
            }
        }

        fstat_hook_original.unwrap()(fd, statbuf)
    }
);

pub fn init() {
    let config = config::native_config();
    if config.disable_metrics || config.disable_bitmoji {
        dobby_hook_sym!("libc.so", "fstat", fstat_hook);
    }
}