package com.example.cipherappproject

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.hasScrollAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.cipherappproject.database.enums.ProfileRole
import com.example.cipherappproject.database.models.Profile
import com.example.cipherappproject.ui.admin.AdminCampsiteDetailView
import com.example.cipherappproject.ui.admin.AdminCampsiteListView
import com.example.cipherappproject.ui.admin.AdminHomeView
import com.example.cipherappproject.ui.admin.AdminImageListView
import com.example.cipherappproject.ui.admin.AdminNotificationLogView
import com.example.cipherappproject.ui.admin.AdminNotificationsView
import com.example.cipherappproject.ui.admin.AdminProfileListView
import com.example.cipherappproject.ui.admin.AdminProfileView
import com.example.cipherappproject.ui.admin.AdminRatingListView
import com.example.cipherappproject.ui.conversation.admin.AdminMessageLogsView
import com.example.cipherappproject.ui.conversation.navegation.ConversationRoutes
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Navigation tests for the admin view. Uses the admin nav-bar tabs and the same admin routes
 * and screens CampsiteApp wires up, inside a test NavHost (running MainActivity as admin would
 * mean changing this device's real profile).
 */
@RunWith(AndroidJUnit4::class)
class AdminNavigationFlowTest {

    @get:Rule
    val composeRule = createComposeRule()

    private lateinit var seeder: AdminTestSeeder
    private lateinit var admin: Profile
    private lateinit var navController: NavHostController
    private val switchedTo = mutableListOf<UserRole>()

    @Before
    fun setUp() {
        seeder = AdminTestSeeder(composeRule)
        admin = seeder.profile("Admin ${seeder.token}", ProfileRole.ADMIN)
    }

    @After
    fun cleanUp() = seeder.cleanUp()

    /** Admin nav-bar and NavHost, mirroring the admin part of CampsiteApp. */
    @Composable
    private fun AdminApp() {
        val nav = rememberNavController()
        navController = nav
        val currentRoute by nav.currentBackStackEntryAsState()
        Scaffold(
            bottomBar = {
                NavigationBar {
                    BottomBarDestinations.tabsFor(UserRole.ADMIN).forEach { destination ->
                        NavigationBarItem(
                            selected = currentRoute?.destination?.route?.startsWith(destination.route) == true,
                            onClick = {
                                nav.navigate(destination.route) {
                                    popUpTo(nav.graph.findStartDestination().id)
                                    launchSingleTop = true
                                }
                            },
                            icon = { Icon(destination.icon, contentDescription = destination.contentDescription) },
                            label = { Text(destination.label) },
                            modifier = Modifier.testTag(destination.route)
                        )
                    }
                }
            }
        ) { padding ->
            NavHost(nav, startDestination = AppRoutes.ADMIN_HOME, modifier = Modifier.padding(padding)) {
                composable(AppRoutes.ADMIN_HOME) { AdminHomeView(onOpen = { nav.navigate(it) }) }
                composable(AppRoutes.ADMIN_CAMPSITES) {
                    AdminCampsiteListView(onCampsiteClick = { nav.navigate(AppRoutes.adminCampsite(it)) })
                }
                composable(AppRoutes.ADMIN_CAMPSITE) { entry ->
                    AdminCampsiteDetailView(
                        campsiteId = entry.arguments?.getString("campsiteId") ?: "",
                        onDeleted = { nav.popBackStack() }
                    )
                }
                composable(AppRoutes.ADMIN_NOTIFICATION_LOG) { AdminNotificationLogView() }
                composable(AppRoutes.ADMIN_PROFILES) { AdminProfileListView() }
                composable(AppRoutes.ADMIN_IMAGES) { AdminImageListView() }
                composable(AppRoutes.ADMIN_RATINGS) { AdminRatingListView() }
                composable(ConversationRoutes.ADMIN_MESSAGES) {
                    AdminMessageLogsView(navController = nav, currentUserId = admin.profileId)
                }
                composable(AppRoutes.ADMIN_PROFILE) {
                    AdminProfileView(onOpen = { nav.navigate(it) }, onSwitchTo = { switchedTo.add(it) })
                }
                composable(AppRoutes.ADMIN_PROFILE_SETTINGS) { ProfileSettingsView(admin.profileId, canDelete = false) }
                composable(AppRoutes.ADMIN_NOTIFICATIONS) { AdminNotificationsView(admin.profileId) }
            }
        }
    }

    private fun currentRoute(): String? {
        var route: String? = null
        composeRule.runOnIdle { route = navController.currentDestination?.route }
        return route
    }

    private fun goBack() {
        composeRule.runOnUiThread { navController.popBackStack() }
        composeRule.waitForIdle()
    }

    /** The admin starts on Home and the nav-bar has Home and Profile only. */
    @Test
    fun startsOnHomeWithAdminTabs() {
        composeRule.setContent { AdminApp() }
        composeRule.onNodeWithTag("adminHome").assertExists()
        composeRule.onNodeWithTag(AppRoutes.ADMIN_HOME).assertExists()
        composeRule.onNodeWithTag(AppRoutes.ADMIN_PROFILE).assertExists()
        composeRule.onNodeWithTag(AppRoutes.SEARCH).assertDoesNotExist()
        composeRule.onNodeWithTag(AppRoutes.PROFILE).assertDoesNotExist()
        assertEquals(AppRoutes.ADMIN_HOME, currentRoute())
    }

    /** Home ↔ Profile through the nav-bar. */
    @Test
    fun navBarSwitchesBetweenHomeAndProfile() {
        composeRule.setContent { AdminApp() }
        composeRule.onNodeWithTag(AppRoutes.ADMIN_PROFILE).performClick()
        composeRule.onNodeWithTag("adminProfile").assertExists()
        composeRule.onNodeWithTag("adminHome").assertDoesNotExist()
        composeRule.onNodeWithTag(AppRoutes.ADMIN_HOME).performClick()
        composeRule.onNodeWithTag("adminHome").assertExists()
        composeRule.onNodeWithTag("adminProfile").assertDoesNotExist()
    }

    /** Home → Campsites → back to Home. */
    @Test
    fun homeToCampsitesAndBack() {
        composeRule.setContent { AdminApp() }
        composeRule.onNodeWithTag("adminHome:CAMPSITES").performClick()
        composeRule.onNodeWithTag("adminCampsiteList").assertExists()
        assertEquals(AppRoutes.ADMIN_CAMPSITES, currentRoute())
        goBack()
        composeRule.onNodeWithTag("adminHome").assertExists()
    }

    /** Home → Campsites → a campsite's admin detail page. */
    @Test
    fun campsiteListOpensAdminDetail() {
        val campsite = seeder.campsite("0000 Nav ${seeder.token}")
        composeRule.setContent { AdminApp() }
        composeRule.onNodeWithTag("adminHome:CAMPSITES").performClick()
        composeRule.onNode(hasScrollAction()).performScrollToNode(hasText(campsite.campsiteName))
        composeRule.onNodeWithText(campsite.campsiteName).performClick()
        composeRule.onNodeWithTag("adminCampsiteDetail").assertExists()
        composeRule.onNodeWithTag("adminDeleteCampsite").assertExists()
        assertEquals(AppRoutes.ADMIN_CAMPSITE, currentRoute())
    }

    /** Home → Notification Log. */
    @Test
    fun homeToNotificationLog() {
        composeRule.setContent { AdminApp() }
        composeRule.onNodeWithTag("adminHome:NOTIFICATIONS").performClick()
        composeRule.onNodeWithTag("adminNotificationLog").assertExists()
        composeRule.onNodeWithText("Notification Log").assertExists()
        assertEquals(AppRoutes.ADMIN_NOTIFICATION_LOG, currentRoute())
    }

    /** Home → Profiles. */
    @Test
    fun homeToProfiles() {
        composeRule.setContent { AdminApp() }
        composeRule.onNodeWithTag("adminHome:PROFILES").performClick()
        composeRule.onNodeWithTag("adminProfileList").assertExists()
        composeRule.onNodeWithTag("adminProfileTab:ENTRANT").assertExists()
        assertEquals(AppRoutes.ADMIN_PROFILES, currentRoute())
    }

    /** Home → Images. */
    @Test
    fun homeToImages() {
        composeRule.setContent { AdminApp() }
        composeRule.onNodeWithTag("adminHome:IMAGES").performClick()
        composeRule.onNodeWithTag("adminImageList").assertExists()
        assertEquals(AppRoutes.ADMIN_IMAGES, currentRoute())
    }

    /** Home → Ratings & Reviews → back to Home. */
    @Test
    fun homeToRatingsAndBack() {
        composeRule.setContent { AdminApp() }
        composeRule.onNodeWithTag("adminHome:RATINGS & REVIEWS").performClick()
        composeRule.onNodeWithTag("adminRatingList").assertExists()
        assertEquals(AppRoutes.ADMIN_RATINGS, currentRoute())
        goBack()
        composeRule.onNodeWithTag("adminHome").assertExists()
    }

    /** Home → Messages opens the admin message logs. */
    @Test
    fun messagesRowOpensMessageLogs() {
        composeRule.setContent { AdminApp() }
        composeRule.onNodeWithTag("adminHome:MESSAGES").performClick()
        assertEquals(ConversationRoutes.ADMIN_MESSAGES, currentRoute())
    }

    /** Profile → Profile Settings: the admin can edit but has no delete button. */
    @Test
    fun profileToSettingsWithoutDelete() {
        composeRule.setContent { AdminApp() }
        composeRule.onNodeWithTag(AppRoutes.ADMIN_PROFILE).performClick()
        composeRule.onNodeWithTag("adminProfile:${AppRoutes.ADMIN_PROFILE_SETTINGS}").performClick()
        composeRule.onNodeWithTag("profileSettingsView").assertExists()
        composeRule.waitUntil(15_000) { composeRule.onAllNodesWithTag("editProfileName").fetchSemanticsNodes().isNotEmpty() }
        composeRule.onNodeWithTag("notificationsSwitch").assertExists()
        composeRule.onNodeWithTag("deleteOwnProfileButton").assertDoesNotExist()
        assertEquals(AppRoutes.ADMIN_PROFILE_SETTINGS, currentRoute())
        goBack()
        composeRule.onNodeWithTag("adminProfile").assertExists()
    }

    /** Profile → Notifications. */
    @Test
    fun profileToNotifications() {
        composeRule.setContent { AdminApp() }
        composeRule.onNodeWithTag(AppRoutes.ADMIN_PROFILE).performClick()
        composeRule.onNodeWithTag("adminProfile:${AppRoutes.ADMIN_NOTIFICATIONS}").performClick()
        composeRule.onNodeWithTag("adminNotifications").assertExists()
        composeRule.onNodeWithTag("adminNotificationsTab:Received").assertExists()
        assertEquals(AppRoutes.ADMIN_NOTIFICATIONS, currentRoute())
    }

    /** The switch buttons on the admin profile ask for owner or entrant view. */
    @Test
    fun profileSwitchButtons() {
        composeRule.setContent { AdminApp() }
        composeRule.onNodeWithTag(AppRoutes.ADMIN_PROFILE).performClick()
        composeRule.onNodeWithTag("switchView:OWNER").performClick()
        composeRule.onNodeWithTag("switchView:ENTRANT").performClick()
        composeRule.runOnIdle { assertEquals(listOf(UserRole.OWNER, UserRole.ENTRANT), switchedTo) }
    }

    /** Switching tabs from a sub-screen goes back to that tab's root. */
    @Test
    fun tabFromSubScreenGoesToTabRoot() {
        composeRule.setContent { AdminApp() }
        composeRule.onNodeWithTag("adminHome:PROFILES").performClick()
        composeRule.onNodeWithTag(AppRoutes.ADMIN_PROFILE).performClick()
        composeRule.onNodeWithTag("adminProfile").assertExists()
        composeRule.onNodeWithTag(AppRoutes.ADMIN_HOME).performClick()
        composeRule.onNodeWithTag("adminHome").assertExists()
        assertEquals(AppRoutes.ADMIN_HOME, currentRoute())
    }
}
/**
 * Lines 1-253:
 * This code was generated by Claude Opus 5.5 based on the following requests:
 * Create tests for all admin related functionality, including navigation, etc. Additionally, create tests for profile deletion and profile editing. The existing code has already been created with testing in mind. Create tests for where all unused test tags exist related to profiles and admin.
 */
