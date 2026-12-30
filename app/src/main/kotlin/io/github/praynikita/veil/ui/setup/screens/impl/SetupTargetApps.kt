package io.github.praynikita.veil.ui.setup.screens.impl

import io.github.praynikita.veil.common.Constants
import io.github.praynikita.veil.common.TargetApp

internal data class SetupInstallTarget(
    val targetApp: TargetApp,
    val displayName: String,
    val packageName: String,
    val alternatePackageNames: Set<String> = emptySet()
) {
    val packageNames: Set<String>
        get() = linkedSetOf(packageName).apply { addAll(alternatePackageNames) }
}

internal val setupTargetOrder = listOf(TargetApp.SNAPCHAT)

internal fun TargetApp.toSetupInstallTarget(): SetupInstallTarget {
    return SetupInstallTarget(
        targetApp = TargetApp.SNAPCHAT,
        displayName = "Snapchat",
        packageName = Constants.SNAPCHAT_PACKAGE_NAME
    )
}

internal fun setupInstallTargets(selectedApps: Set<TargetApp>): List<SetupInstallTarget> {
    return listOf(TargetApp.SNAPCHAT.toSetupInstallTarget())
}

internal fun parseSetupTargetApps(value: String?, fallback: Set<TargetApp> = emptySet()): Set<TargetApp> {
    val parsed = value.orEmpty()
        .split(',')
        .mapNotNull { key ->
            TargetApp.entries.firstOrNull { it.key == key.trim() }
        }
        .toSet()
    return parsed.ifEmpty { fallback }
}

internal fun Set<TargetApp>.toSetupTargetPrefsValue(): String {
    return setupTargetOrder
        .filter { it in this }
        .joinToString(",") { it.key }
}
