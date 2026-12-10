package io.github.praynikita.veil.bridge;

oneway interface DownloadCallback {
    void onSuccess(String outputPath);
    void onProgress(String message);
    void onFailure(String message, @nullable String throwable);
}
