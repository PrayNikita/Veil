package io.github.praynikita.veil.ui.setup.screens.impl

import io.github.praynikita.veil.common.TargetApp

class PatchSnapchatScreen(
    selectedAppsProvider: () -> Set<TargetApp> = { setOf(TargetApp.SNAPCHAT) },
    flow: SetupInstallFlow = SetupInstallFlow.PATCH,
    allowInstalledTarget: Boolean = false
) : TargetAppInstallScreen(
    selectedAppsProvider = selectedAppsProvider,
    flow = flow,
    allowInstalledTarget = allowInstalledTarget
)
