package io.github.praynikita.veil.common.bridge

import io.github.praynikita.veil.bridge.storage.FileHandleManager
import io.github.praynikita.veil.common.util.LazyBridgeValue
import io.github.praynikita.veil.common.util.lazyBridge

open class InternalFileWrapper(
    fileHandleManager: LazyBridgeValue<FileHandleManager>,
    private val fileType: InternalFileHandleType,
    val defaultValue: String? = null
): FileHandleWrapper(lazyBridge { fileHandleManager.value.getFileHandle(FileHandleScope.INTERNAL.key, fileType.key)!! }) {
    override fun readBytes(): ByteArray {
        if (!exists()) {
            defaultValue?.toByteArray(Charsets.UTF_8)?.let {
                writeBytes(it)
                return it
            }
        }
        return super.readBytes()
    }
}