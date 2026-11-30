package com.example.cipherappproject
/*
--------------------------------------------------------------------------------------
Program Name: CampsiteApp.kt
Date Written: Nov 2 2026
Author: Bailey Parrish
Purpose: Origin of all navigation, handles persistence of nav-bar and title bar
The user's role (entrant/owner) comes from their Profile, loaded by device ID on startup.
Devices without a profile are sent to registration first.
--------------------------------------------------------------------------------------
Modification History:
--------------------------------------------------------------------------------------
Date        Person     CSR#     Description
2026-11-02  Bailey      1.01     Built
2026-11-6   Madison     1.02     Integrated registration
2026-11-19  Justin      1.03     Added owner Notifications route
2026-11-21  Nethmini    1.04     Re-tapping the current tab returns to its first screen
2026-11-24  Justin      1.05     Meeting rest of US 02.05.01, auto draw waits for profiles/campsites. Owner Received/Sent notification tabs.
2026-11-27  Madison     1.06     integrated Admin
2026-11-27  Madison     1.07    name in profile header, deletion and editing for profiles
2026-11-29  Nethmini    1.08    Admin images route, profile image in profile header
2026-11-29  Nethmini    1.09    QR scanner opens the scanned campsite
2026-11-29  Nethmini    1.10     Added admin Ratings & Reviews route
2026-11-29  Sofia       1.11     added messages navegation for admin, entrant, owner. Modified top and bar UI so that messages UI can use its own template rather than the one from all app by default.
2026-11-29  Nethmini    1.11     Fixed tab highlight, back and notification navigation
--------------------------------------------------------------------------------------
Future Enhancements
NA
 */

/*
 * Used Anthropic Claude Opus 5.5 to update this file to work with the new database API (commit aeaa669), 2026-11-19
 */

import com.example.cipherappproject.ui.components.SegmentedTabs
import com.example.cipherappproject.ui.components.EmptyState
import com.example.cipherappproject.ui.components.StarlitBottomBar
import com.example.cipherappproject.ui.components.StarlitSpinner
import com.example.cipherappproject.ui.components.StarlitTopBar
import com.example.cipherappproject.ui.components.starlitNavItemColors
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.ui.unit.dp
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import kotlinx.coroutines.delay
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.navigation.NavController
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.cipherappproject.database.enums.ProfileRole
import com.example.cipherappproject.reservations.OwnerOverview
import com.example.cipherappproject.ratings.RatingRoutes
import com.example.cipherappproject.ratings.ratingScreens
import com.example.cipherappproject.ui.campsite.EntrantCampsiteView
import com.example.cipherappproject.ui.campsite.CampsiteRoutes
import com.example.cipherappproject.ui.campsite.ownerCampsiteScreens
import com.example.cipherappproject.ui.lottery.EntrantLotteriesView
import com.example.cipherappproject.ui.lottery.OwnerLotteriesView
import com.example.cipherappproject.ui.lottery.lotteryScreens
import com.example.cipherappproject.reservations.ReservationScreen
import com.example.cipherappproject.ui.qrcodes.QRCodeView
import com.example.cipherappproject.ui.registration.AccountErrorView
import com.example.cipherappproject.ui.registration.Registration
import com.example.cipherappproject.database.provider.RepositoryDatabase
import androidx.navigation.NavType
import androidx.navigation.navArgument
import com.example.cipherappproject.ui.admin.AdminCampsiteDetailView
import com.example.cipherappproject.ui.admin.AdminCampsiteListView
import com.example.cipherappproject.ui.admin.AdminHomeView
import com.example.cipherappproject.ui.admin.AdminImageListView
import com.example.cipherappproject.ui.admin.AdminNotificationLogView
import com.example.cipherappproject.ui.admin.AdminProfileListView
import com.example.cipherappproject.ui.admin.AdminNotificationsView
import com.example.cipherappproject.ui.admin.AdminProfileView
import com.example.cipherappproject.ui.admin.AdminRatingListView
import com.example.cipherappproject.ui.conversation.ConversationScreen
import com.example.cipherappproject.ui.conversation.ConversationView
import com.example.cipherappproject.ui.conversation.ReservationSelectionView
import com.example.cipherappproject.ui.conversation.admin.AdminConversationChatScreen
import com.example.cipherappproject.ui.conversation.admin.AdminMessageLogsView
import com.example.cipherappproject.ui.conversation.components.LoadingScreen
import com.example.cipherappproject.ui.conversation.navegation.ConversationRoutes

/**
 * Root of the app: loads the signed-in account, then shows registration, an error, or the
 * top bar, bottom bar and navigation graph for the user's role.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CampsiteApp(){


    val accountController = remember { AccountController() }

    var deviceId by rememberSaveable { mutableStateOf<String?>(null) }
    var deviceError by remember { mutableStateOf(false) }
    var registrationError by remember { mutableStateOf<String?>(null) }
    var loadTimedOut by remember { mutableStateOf(false) }
    var adminViewAs by rememberSaveable { mutableStateOf<UserRole?>(null) }

    LaunchedEffect(Unit) {
        accountController.getAccountId { id ->
            if (id != null) deviceId = id else deviceError = true
        }
    }

    // If the device id or the profiles never arrive (no network, Firestore rules, ...)
    // show a message instead of spinning forever.
    LaunchedEffect(Unit) {
        delay(10_000)
        loadTimedOut = true
    }


    // It should draw any lottery whose registration period has ended, and also
    // once lotteries and entries have loaded from Firestore

    val drawController = remember { LotteryDrawController() }
    val lotteriesLoaded = RepositoryDatabase.lotteryRepository.isLotteriesLoaded.value
    val entriesLoaded = RepositoryDatabase.lotteryEntryRepository.isLotteriesEntriesLoaded.value

    // Profiles are needed for the opt-out check, and campsite for the names in the message
    val profilesReady = RepositoryDatabase.profileRepository.isProfilesLoaded.value
    val campsitesReady = RepositoryDatabase.campsiteRepository.isCampsitesLoaded.value

    // US 02.05.01: draws every lottery whose registration period has ended.
    // Runs once all four lists are loaded: lotteries and entries for the draw,
    // profiles for the notification opt-out check, campsites for the names in the messages.
    // Note: only runs when the app is opened, so a draw happens the first time any
    // user opens the app after the end date.
    LaunchedEffect(lotteriesLoaded, entriesLoaded, profilesReady, campsitesReady) {
        if (lotteriesLoaded && entriesLoaded && profilesReady && campsitesReady) {
            drawController.drawExpiredLotteries()
        }
    }

    // profileRepository.profiles is Compose State: once a profile is created below, the
    // snapshot listener adds it to the list and this recomposes into the main app.
    val profilesLoaded = accountController.isProfilesLoaded()
    val profile = deviceId?.takeIf { profilesLoaded }?.let { accountController.findProfile(it) }
    val currentUserId = profile?.profileId ?: ""
    val role = if (profile?.role?.contains(ProfileRole.OWNER.name) == true) UserRole.OWNER else UserRole.ENTRANT
    // Admins are added to Firestore by hand and skip registration
    val isAdmin = profile?.role?.contains(ProfileRole.ADMIN.name) == true
    // An admin who switched views gets exactly that role's screens
    val activeRole = if (isAdmin) (adminViewAs ?: UserRole.ADMIN) else role
    val switchView: (UserRole) -> Unit = { target ->
        adminViewAs = if (target == UserRole.ADMIN) null else target
    }
    val needsRegistration = deviceId != null && profilesLoaded && profile == null

    when {

        deviceError -> {
            AccountErrorView()
        }

        needsRegistration -> {
          Column {
            registrationError?.let {
                Text(
                    it,
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier.statusBarsPadding().padding(horizontal = 16.dp)
                )
            }
            Registration(

                onEntrantRegistration = { entrantDetails ->
                    accountController.createEntrantAccount(
                        entrantDetails = entrantDetails,
                        deviceId = deviceId!!
                    ) { createResult ->
                        createResult.onFailure {
                            registrationError = it.message ?: "Could not create your account."
                        }
                    }
                },

                onOwnerRegistration = { ownerDetails ->
                    accountController.createOwnerAccount(
                        ownerDetails = ownerDetails,
                        deviceId = deviceId!!
                    ) { createResult ->
                        createResult.onFailure {
                            registrationError = it.message ?: "Could not create your account."
                        }
                    }
                }
            )
          }
        }

        currentUserId.isNotBlank() -> {

            key(activeRole) {
                val navController = rememberNavController()
                val tabs = BottomBarDestinations.tabsFor(activeRole)
                // First tab of the role, so owners do not start on the entrant-only Search screen
                val startDestination = tabs.first()
                val backStackEntry by navController.currentBackStackEntryAsState()
                val currentRoute = backStackEntry?.destination?.route
                val showBackArrow = currentRoute != null && tabs.none { it.route == currentRoute }
                val tabRoutes = tabs.map { it.route }
                // the tab the current screen was opened from
                val stack by navController.currentBackStack.collectAsState()
                val currentTab = stack.lastOrNull { it.destination.route in tabRoutes }?.destination?.route

                /* leave the UI to messsages screen if is messages related else keep the same UI for all the app */
                val isMessagingScreen =
                    currentRoute == AppRoutes.MESSAGES ||
                            currentRoute == ConversationRoutes.RESERVATION_SELECTION ||
                            currentRoute?.startsWith("messages/conversation/") == true ||
                            currentRoute == ConversationRoutes.ADMIN_MESSAGES ||
                            currentRoute?.startsWith("admin/messages/conversation/") == true

                Scaffold(

                    topBar = {
                        /*Allow the UI messages have their own UI*/
                        if (!isMessagingScreen) {
                            StarlitTopBar(
                                title = "Starlit",
                                navigationIcon = {
                                    if (showBackArrow) {
                                        IconButton(onClick = { navController.navigateUp() }) {
                                            Icon(
                                                Icons.AutoMirrored.Filled.ArrowBack,
                                                contentDescription = "Back"
                                            )
                                        }
                                    }
                                },
                                actions = {
                                    // Entrant: received notifications, Owner: sent notifications
                                    // Admin: no bell, notifications are opened from the admin profile
                                    if (activeRole != UserRole.ADMIN) {
                                        IconButton(
                                            onClick = {
                                                navController.navigate(AppRoutes.notificationsFor(activeRole)) {
                                                    launchSingleTop = true
                                                }
                                            },
                                            modifier = Modifier.testTag("notificationsButton")
                                        ) {
                                            Icon(
                                                Icons.Outlined.Notifications,
                                                contentDescription = "Notifications"
                                            )
                                        }
                                    }
                                }
                            )
                        }

                    },
                    bottomBar = {
                        /*Allow the UI messages have their own UI*/
                        if (!isMessagingScreen) {
                            StarlitBottomBar {
                                tabs.forEach { destination ->
                                    NavigationBarItem(
                                        // startsWith so e.g. "owner/lotteries/create" still highlights Lotteries
                                        selected = currentRoute?.startsWith(destination.route) == true,
                                        onClick = { navigateToTab(navController, destination.route, tabs.map { it.route }) },
                                        icon = {
                                            Icon(
                                                destination.icon,
                                                contentDescription = destination.contentDescription
                                            )
                                        },
                                        label = { Text(destination.label, maxLines = 1) },
                                        colors = starlitNavItemColors(),
                                        modifier = Modifier.testTag(destination.route)
                                    )
                                }
                            }
                        }

                    }
                ) { innerPadding ->
                    NavHost(
                        navController = navController,
                        startDestination = startDestination.route,
                        modifier = Modifier.padding(innerPadding)
                    ) {
                        // Entrant
                        composable(AppRoutes.SEARCH) {
                            CampsiteSearch(
                                onNavigateToCampsite = {
                                    navController.navigate(AppRoutes.campsite(it.campsiteId))
                                }
                            )
                        }
                        composable(AppRoutes.CAMPSITE) { backStackEntry ->
                            val campsiteId = backStackEntry.arguments?.getString("campsiteId") ?: ""
                            EntrantCampsiteView(campsiteId, currentUserId)
                        }
                        composable(AppRoutes.ENTRANT_RESERVATIONS) {
                            ReservationScreen(
                                userID = currentUserId,
                                isOwner = false,
                                onRateClick = { navController.navigate(RatingRoutes.rate(it.reservationId)) }
                            )
                        }
                        composable(AppRoutes.ENTRANT_LOTTERIES) {
                            EntrantLotteriesView(navController, currentUserId)
                        }
                        composable(AppRoutes.MESSAGES) {
                            ConversationView(
                                navController = navController,
                                currentUserId = currentUserId,
                                role = activeRole
                            )
                        }
                        composable(ConversationRoutes.RESERVATION_SELECTION) {
                            ReservationSelectionView(
                                navController = navController,
                                currentUserId = currentUserId,
                                role =activeRole
                            )
                        }
                        /*Learned and taken from OpenAI, ChatGPT on 2026-11-29
                        on "how can I use arguments for navegation?"*/
                        composable(
                            route = ConversationRoutes.CONVERSATION, // "messages/conversation/{conversationId}"
                            arguments = listOf(
                                navArgument("conversationId") {
                                    type = NavType.StringType // specify that conversationId is type string
                                }
                            )
                        )
                        { entry -> // conversationId

                            // get conversation id
                            val conversationId = entry.arguments?.getString("conversationId")

                            // load profile repository
                            val databaseProfileRepository = RepositoryDatabase.profileRepository

                            if (!databaseProfileRepository.isProfilesLoaded.value) {
                                LoadingScreen()
                            } else {
                                // get current user profile
                                val currentUserProfile =
                                    databaseProfileRepository.getProfileFromListById(currentUserId)

                                // display ConversationScreen
                                if (conversationId != null) {
                                    ConversationScreen(
                                        currentUserId = currentUserId,
                                        currentUserProfile = currentUserProfile,
                                        conversationId = conversationId,
                                        onBackClick = {
                                            navController.popBackStack()
                                        }
                                    )
                                }
                            }
                        }
                        composable(AppRoutes.ENTRANT_NOTIFICATIONS) {
                            NotificationView(
                                currentUserId,
                                onViewReservations = {
                                    // close notifications first, or its tab would reopen on it
                                    navController.popBackStack()
                                    navigateToTab(navController, AppRoutes.ENTRANT_RESERVATIONS, tabRoutes)
                                    navController.popBackStack(AppRoutes.ENTRANT_RESERVATIONS, inclusive = false)
                                },
                                onViewLotteries = {
                                    navController.popBackStack()
                                    navController.navigate(AppRoutes.ENTRANT_LOTTERIES) { launchSingleTop = true }
                                }
                            )
                        }
                        composable(AppRoutes.SCAN_QR) {
                            QRCodeView(
                                onCampsiteFound = {
                                    navController.navigate(AppRoutes.campsite(it)) { launchSingleTop = true }
                                }
                            )
                        }

                        // Owner
                        composable(AppRoutes.MESSAGES) {
                            ConversationView(
                                navController = navController,
                                currentUserId = currentUserId,
                                role = activeRole
                            )
                        }
                        composable(ConversationRoutes.RESERVATION_SELECTION) {
                            ReservationSelectionView(
                                navController = navController,
                                currentUserId = currentUserId,
                                role = activeRole
                            )
                        }
                        /*Learned and taken from OpenAI, ChatGPT on 2026-11-29
                        on "how can I use arguments for navegation?"*/
                        composable(
                            route = ConversationRoutes.CONVERSATION, // "messages/conversation/{conversationId}"
                            arguments = listOf(
                                navArgument("conversationId") {
                                    type = NavType.StringType // specify that conversationId is type string
                                }
                            )
                        )
                        { entry -> // conversationId

                            // get conversation id
                            val conversationId = entry.arguments?.getString("conversationId")

                            // load profile repository
                            val databaseProfileRepository = RepositoryDatabase.profileRepository

                            if (!databaseProfileRepository.isProfilesLoaded.value) {
                                LoadingScreen()
                            } else {
                                // get current user profile
                                val currentUserProfile =
                                    databaseProfileRepository.getProfileFromListById(currentUserId)

                                // display ConversationScreen
                                if (conversationId != null) {
                                    ConversationScreen(
                                        currentUserId = currentUserId,
                                        currentUserProfile = currentUserProfile,
                                        conversationId = conversationId,
                                        onBackClick = {
                                            navController.popBackStack()
                                        }
                                    )
                                }
                            }
                        }
                        composable(AppRoutes.OWNER_CAMPSITES) {
                            OwnerOverview(
                                ownerId = currentUserId,
                                onRegisterClick = { navController.navigate(CampsiteRoutes.REGISTER) },
                                onCampsiteClick = { navController.navigate(CampsiteRoutes.detail(it.campsiteId)) }
                            )
                        }
                        composable(AppRoutes.OWNER_LOTTERIES) {
                            OwnerLotteriesView(navController, currentUserId)
                        }
                        composable(AppRoutes.OWNER_RESERVATIONS) {
                            ReservationScreen(userID = currentUserId, isOwner = true)
                        }

                        // Owner notifications (US 02.05.01, 02.10.02):
                        // "Received" shows what was sent to the owner, e.g. "Lottery Drawn" results.
                        // "Sent" shows the waitlist messages this owner has broadcast.
                        composable(AppRoutes.OWNER_NOTIFICATIONS) { entry ->
                            // Now, owners should receive draw results and cancellations. And also see what they send
                            var showSent by rememberSaveable {
                                mutableStateOf(entry.savedStateHandle.get<Boolean>("sent") == true)
                            }
                            Column {
                                SegmentedTabs(
                                    options = listOf(false, true),
                                    selected = showSent,
                                    onSelected = { showSent = it },
                                    label = { if (it) "Sent" else "Received" },
                                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                                )
                                if (showSent) SentNotificationView(currentUserId)
                                else NotificationView(currentUserId)
                            }
                        }
                        composable(AppRoutes.PROFILE_SETTINGS) { // profile settings, including the notifications on/off switch
                            ProfileSettingsView(currentUserId, canDelete = !isAdmin)
                        }

                        // Shared
                        composable(AppRoutes.PROFILE) {
                            ProfileMenuView(
                                role = activeRole,
                                onOpen = { route ->
                                    if (tabs.any { it.route == route }) {
                                        navigateToTab(navController, route, tabs.map { it.route })
                                    } else {
                                        navController.navigate(route) { launchSingleTop = true }
                                        // "Sent Notifications" opens on the Sent tab
                                        if (route == AppRoutes.OWNER_NOTIFICATIONS) {
                                            navController.currentBackStackEntry?.savedStateHandle?.set("sent", true)
                                        }
                                    }
                                },
                                onSwitchView = if (isAdmin) switchView else null,
                                userName = profile?.name.orEmpty(),
                                imagePath = profile?.imageProfilePath.orEmpty()
                            )
                        }
                        composable(AppRoutes.POLICY) {
                            PolicyView()
                        }

                        // FEATURE SUB SCREENS ADD UNDER HERE

                        lotteryScreens(navController = navController, currentUserId = currentUserId)
                        ownerCampsiteScreens(navController = navController, currentUserId = currentUserId)
                        ratingScreens(navController = navController, currentUserId = currentUserId)

                        // Admin
                        composable(AppRoutes.ADMIN_HOME) {
                            AdminHomeView(onOpen = { route -> navController.navigate(route) })
                        }
                        composable(AppRoutes.ADMIN_CAMPSITES) {
                            AdminCampsiteListView(
                                onCampsiteClick = { navController.navigate(AppRoutes.adminCampsite(it)) }
                            )
                        }
                        composable(AppRoutes.ADMIN_CAMPSITE) { backStackEntry ->
                            val campsiteId = backStackEntry.arguments?.getString("campsiteId") ?: ""
                            AdminCampsiteDetailView(
                                campsiteId = campsiteId,
                                onDeleted = { navController.popFrom(backStackEntry) }
                            )
                        }
                        composable(AppRoutes.ADMIN_NOTIFICATION_LOG) {
                            AdminNotificationLogView()
                        }
                        composable(AppRoutes.ADMIN_PROFILES) {
                            AdminProfileListView()
                        }
                        composable(AppRoutes.ADMIN_IMAGES) {
                            AdminImageListView()
                        }
                        composable(AppRoutes.ADMIN_RATINGS) {
                            AdminRatingListView()
                        }
                        composable(AppRoutes.ADMIN_PROFILE) {
                            AdminProfileView(
                                onOpen = { route -> navController.navigate(route) },
                                onSwitchTo = switchView
                            )
                        }
                        composable(AppRoutes.ADMIN_PROFILE_SETTINGS) {
                            // same profile as the owner/entrant views; admins can't delete themselves
                            ProfileSettingsView(currentUserId, canDelete = false)
                        }
                        composable(AppRoutes.ADMIN_NOTIFICATIONS) {
                            AdminNotificationsView(currentUserId)
                        }

                        // for messages
                        composable(ConversationRoutes.ADMIN_MESSAGES) {
                            AdminMessageLogsView(
                                navController = navController,
                                currentUserId = currentUserId
                            )
                        }
                        composable(
                            route = ConversationRoutes.ADMIN_CONVERSATION,
                            arguments = listOf(
                                navArgument("conversationId") {
                                    type = NavType.StringType
                                }
                            )
                        ) { entry ->

                            val conversationId = entry.arguments?.getString("conversationId")

                            if (conversationId != null) {
                                AdminConversationChatScreen(
                                    conversationId = conversationId,
                                    onBackClick = {
                                        navController.popBackStack()
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }

        // Still looking up the device's profile
        else -> {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                if (loadTimedOut) {
                    EmptyState(
                        "Could not load your account. Check your internet connection and the database permissions, then restart the app."
                    )
                } else {
                    StarlitSpinner()
                }
            }
        }
    }
}

private fun navigateToTab(navController: NavController, route: String, tabRoutes: List<String> = emptyList()) {
    // Tapping the tab you are already in, from a screen opened inside it (e.g. a campsite's
    // waitlist), goes back to the tab's first screen. Navigating again would restore the tab's
    // saved stack and leave you on the inner screen.
    val currentTab = navController.currentBackStack.value
        .lastOrNull { it.destination.route in tabRoutes }?.destination?.route
    if (currentTab == route) {
        if (navController.currentDestination?.route != route) {
            navController.popBackStack(route, inclusive = false)
        }
        return
    }
    navController.navigate(route) {
        popUpTo(navController.graph.findStartDestination().id) {
            saveState = true
        }
        launchSingleTop = true
        restoreState = true
    }
}
