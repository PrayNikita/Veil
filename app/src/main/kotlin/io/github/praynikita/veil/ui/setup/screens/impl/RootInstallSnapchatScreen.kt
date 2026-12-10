package io.github.praynikita.veil.ui.setup.screens.impl

import io.github.praynikita.veil.common.TargetApp

class RootInstallSnapchatScreen(
    selectedAppsProvider: () -> Set<TargetApp> = { setOf(TargetApp.SNAPCHAT) },
    allowInstalledTarget: Boolean = false
) : TargetAppInstallScreen(
    selectedAppsProvider = selectedAppsProvider,
    flow = SetupInstallFlow.ROOT,
    allowInstalledTarget = allowInstalledTarget
)
