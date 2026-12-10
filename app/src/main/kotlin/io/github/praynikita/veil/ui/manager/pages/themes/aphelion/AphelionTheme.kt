package io.github.praynikita.veil.ui.manager.pages.themes.aphelion

import androidx.compose.runtime.Composable
import androidx.navigation.NavBackStackEntry
import io.github.praynikita.veil.ui.manager.ThemeContract
import io.github.praynikita.veil.ui.manager.pages.home.HomeRootSection
import io.github.praynikita.veil.ui.manager.pages.home.HomeSettings
import io.github.praynikita.veil.ui.manager.pages.home.HomeAbout
import io.github.praynikita.veil.ui.manager.pages.home.HomeLogs
import io.github.praynikita.veil.ui.manager.pages.TasksRootSection
import io.github.praynikita.veil.ui.manager.pages.features.FeaturesRootSection
import io.github.praynikita.veil.ui.manager.pages.social.SocialRootSection
import io.github.praynikita.veil.ui.manager.pages.scripting.ScriptingRootSection
import io.github.praynikita.veil.ui.manager.pages.tracker.FriendTrackerManagerRoot
import io.github.praynikita.veil.ui.manager.pages.social.themes.AphelionSocialContent
import io.github.praynikita.veil.ui.manager.pages.tasks.themes.AphelionTasksContent
import io.github.praynikita.veil.ui.manager.pages.features.themes.AphelionFeaturesContent
import io.github.praynikita.veil.ui.manager.pages.home.themes.AphelionSettingsContent
import io.github.praynikita.veil.ui.manager.pages.home.themes.AphelionAboutContent
import io.github.praynikita.veil.ui.manager.pages.home.themes.AphelionLogsContent
import io.github.praynikita.veil.ui.manager.pages.scripting.themes.AphelionScriptingContent
import io.github.praynikita.veil.ui.manager.pages.tracker.themes.AphelionFriendTrackerContent
import io.github.praynikita.veil.common.ui.theme.*

object AphelionTheme : ThemeContract {
    @Composable override fun HomeRootSection.HomeScreen(nav: NavBackStackEntry) = AphelionHomeView(nav, routes)
    @Composable override fun HomeSettings.SettingsScreen(nav: NavBackStackEntry) = AphelionSettingsContent(nav)
    @Composable override fun HomeAbout.AboutScreen(nav: NavBackStackEntry) = AphelionAboutContent(nav)
    @Composable override fun HomeLogs.LogsScreen(nav: NavBackStackEntry) = AphelionLogsContent(nav)
    @Composable override fun SocialRootSection.SocialScreen(nav: NavBackStackEntry) = AphelionSocialContent(nav)
    @Composable override fun TasksRootSection.TasksScreen(nav: NavBackStackEntry) = AphelionTasksContent(nav)
    @Composable override fun FeaturesRootSection.FeaturesScreen(nav: NavBackStackEntry) = AphelionFeaturesContent(nav)
    @Composable override fun ScriptingRootSection.ScriptingScreen(nav: NavBackStackEntry) = AphelionScriptingContent(nav)
    @Composable override fun FriendTrackerManagerRoot.FriendTrackerScreen(nav: NavBackStackEntry) = AphelionFriendTrackerContent(nav)
}
