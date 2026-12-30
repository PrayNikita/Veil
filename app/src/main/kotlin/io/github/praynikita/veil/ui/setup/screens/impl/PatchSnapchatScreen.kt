package io.github.praynikita.veil.ui.setup.screens.impl

class PatchSnapchatScreen(
    flow: SetupInstallFlow = SetupInstallFlow.PATCH,
    allowInstalledTarget: Boolean = false
) : TargetAppInstallScreen(
    flow = flow,
    allowInstalledTarget = allowInstalledTarget
)
