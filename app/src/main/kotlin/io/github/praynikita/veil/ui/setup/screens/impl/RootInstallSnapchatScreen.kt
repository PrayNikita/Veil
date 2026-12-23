package io.github.praynikita.veil.ui.setup.screens.impl

class RootInstallSnapchatScreen(
    allowInstalledTarget: Boolean = false
) : TargetAppInstallScreen(
    flow = SetupInstallFlow.ROOT,
    allowInstalledTarget = allowInstalledTarget
)
