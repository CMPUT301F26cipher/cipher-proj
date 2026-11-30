package com.example.cipherappproject

/*
--------------------------------------------------------------------------------------
Program Name: AppRoutes.kt
Date Written: 2026-11-05
Author: Nethmini Mackenzy
Purpose: Route names and user roles used by the app navigation
--------------------------------------------------------------------------------------
Modification History:
--------------------------------------------------------------------------------------
Date        Person     CSR#     Description
2026-11-05  Nethmini  1.01     Built
2026-11-29  Nethmini  1.02     Updated
--------------------------------------------------------------------------------------
Future Enhancements
NA
 */

/*
 * Nov 5 2026
 * Route names and user roles used by CampsiteApp's navigation.
 * Lottery routes are kept separately in ui/lottery/LotteryNavigation.kt (LotteryRoutes).
 */

/**
 * Which nav-bar and profile menu the app shows.
 * Set in CampsiteApp from the current user's Profile.role.
 */
enum class UserRole {
    ENTRANT,
    OWNER,
    ADMIN
}

/**
 * Routes for the main screens (the ones the nav-bar, bell and profile menu open).
 *
 * Screens reached from inside a main screen keep their routes in their own feature's file,
 * e.g. create/edit lottery and lottery results are in LotteryRoutes (ui/lottery/LotteryNavigation.kt).
 */
object AppRoutes {
    // Entrant
    const val SEARCH = "search"
    const val ENTRANT_RESERVATIONS = "entrant/reservations"
    const val ENTRANT_LOTTERIES = "entrant/lotteries"
    const val MESSAGES = "entrant/messages"
    const val ENTRANT_NOTIFICATIONS = "entrant/notifications"
    const val SCAN_QR = "entrant/scan"

    // Campsite page opened from search (CampsiteSearch takes a callback, so it's wired here)
    const val CAMPSITE = "campsite/{campsiteId}"
    /** Route to one campsite's page. */
    fun campsite(campsiteId: String) = "campsite/$campsiteId"

    // Owner
    const val OWNER_CAMPSITES = "owner/campsites"
    const val OWNER_REGISTER_CAMPSITE = "owner/campsites/register"
    const val OWNER_LOTTERIES = "owner/lotteries"
    const val OWNER_RESERVATIONS = "owner/reservations"
    const val OWNER_NOTIFICATIONS = "owner/notifications"

    // Admin
    const val ADMIN_HOME = "admin/home"
    const val ADMIN_PROFILE = "admin/profile"
    const val ADMIN_NOTIFICATIONS = "admin/profile/notifications"
    const val ADMIN_PROFILE_SETTINGS = "admin/profile/settings"
    const val ADMIN_CAMPSITES = "admin/home/campsites"
    const val ADMIN_CAMPSITE = "admin/home/campsites/{campsiteId}"
    /** Route to the admin view of one campsite. */
    fun adminCampsite(campsiteId: String) = "admin/home/campsites/$campsiteId"
    const val ADMIN_NOTIFICATION_LOG = "admin/home/notifications"
    const val ADMIN_PROFILES = "admin/home/profiles"
    const val ADMIN_IMAGES = "admin/home/images"
    const val ADMIN_RATINGS = "admin/home/ratings"

    // Shared
    const val PROFILE = "profile"
    const val PROFILE_SETTINGS = "profile/settings"
    const val POLICY = "profile/policy"

    /** The bell in the top right: received notifications for entrants, sent ones for owners. */
    fun notificationsFor(role: UserRole): String {
        return when (role) {
            UserRole.ENTRANT -> ENTRANT_NOTIFICATIONS
            UserRole.OWNER -> OWNER_NOTIFICATIONS
            // Admin opens notifications from the admin profile. the bell is hidden in admin view
            UserRole.ADMIN -> ADMIN_NOTIFICATIONS
        }
    }
}
