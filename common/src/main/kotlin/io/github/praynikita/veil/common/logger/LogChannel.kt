package io.github.praynikita.veil.common.logger

enum class LogChannel(
    val channel: String,
    val shortName: String
) {
    CORE("VeilCore", "core"),
    COMMON("VeilCommon", "common"),
    SCRIPTING("Scripting", "scripting"),
    NATIVE("VeilNative", "native"),
    MANAGER("VeilManager", "manager"),
    XPOSED("LSPosed-Bridge", "xposed");

    companion object {
        fun fromChannel(channel: String): LogChannel? {
            return entries.find { it.channel == channel }
        }
    }
}