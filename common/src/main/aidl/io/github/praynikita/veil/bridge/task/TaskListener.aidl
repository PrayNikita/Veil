package io.github.praynikita.veil.bridge.task;

interface TaskListener {
    oneway void onProgress(String label, int progress);
    oneway void onStateChange(String status);
    oneway void onSuccess();
    oneway void onCancel();
}

