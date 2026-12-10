package io.github.praynikita.veil.bridge.storage;

import io.github.praynikita.veil.bridge.storage.FileHandle;

interface FileHandleManager {
    @nullable FileHandle getFileHandle(String scope, String name);
}