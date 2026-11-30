package com.example.cipherappproject

/*
--------------------------------------------------------------------------------------
Program Name: BottomBarDestinations.kt
Date Written: 2026-11-02
Author: Bailey Parrish, Nethmini Mackenzy
Purpose: Bottom bar destinations and the tabs shown to each role
--------------------------------------------------------------------------------------
Modification History:
--------------------------------------------------------------------------------------
Date        Person     CSR#     Description
2026-11-02  Bailey  1.01     Built
2026-11-28  Madison  1.02     Updated
--------------------------------------------------------------------------------------
Future Enhancements
NA
 */

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.DateRange
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Star
import androidx.compose.ui.graphics.vector.ImageVector

/**
 *
 *
 * Contains information necessary to build nav-bar
 */
/*
 * Adapted from https://github.com/android/snippets/blob/main/compose/snippets/src/main/java/com/example/compose/snippets/components/Navigation.kt
 * enum class Destination(...)
 *
 * Built by Bailey Nov 2 2026
 * Updates:
 *
 */
enum class BottomBarDestinations(
    val route: String,
    val label: String,
    val icon: ImageVector,
    val contentDescription: String,
) {
    SEARCH(
        AppRoutes.SEARCH,
        "Search",
        icon = Icons.Outlined.Search,
        "Search for a campsite"
    ),
    PROFILE(
        AppRoutes.PROFILE,
        "Profile",
        icon = Icons.Outlined.Person,
        "View profile"
    ),

    // Entrant
    ENTRANT_RESERVATIONS(
        AppRoutes.ENTRANT_RESERVATIONS,
        "Reservations",
        icon = Icons.Outlined.DateRange,
        "View my reservations"
    ),
    MESSAGES(
        AppRoutes.MESSAGES,
        "Messages",
        icon = Icons.Outlined.Email,
        "View messages"
    ),

    // Owner
    OWNER_CAMPSITES(
        AppRoutes.OWNER_CAMPSITES,
        "Campsites",
        icon = Icons.Outlined.Home,
        "View my campsites"
    ),
    OWNER_LOTTERIES(
        AppRoutes.OWNER_LOTTERIES,
        "Lotteries",
        icon = Icons.Outlined.Star,
        "View my lotteries"
    ),
    OWNER_RESERVATIONS(
        AppRoutes.OWNER_RESERVATIONS,
        "Reservations",
        icon = Icons.Outlined.DateRange,
        "View reservations for my campsites"
    ),

    // Admin
    ADMIN_HOME(
        AppRoutes.ADMIN_HOME,
        "Home",
        icon = Icons.Outlined.Home,
        "View admin home"
    ),
    ADMIN_PROFILE(
        AppRoutes.ADMIN_PROFILE,
        "Profile",
        icon = Icons.Outlined.Person,
        "View admin profile"
    );

    companion object {
        /** Entrant nav-bar: search | my reservations | messages | profile */
        val entrantTabs = listOf(SEARCH, ENTRANT_RESERVATIONS, MESSAGES, PROFILE)

        /** Owner nav-bar: my campsites | my lotteries | reservations | profile */
        val ownerTabs = listOf(OWNER_CAMPSITES, OWNER_LOTTERIES, OWNER_RESERVATIONS, PROFILE)

        /** Admin nav-bar: home | profile */
        val adminTabs = listOf(ADMIN_HOME, ADMIN_PROFILE)

        /** The nav-bar tabs for [role]. */
        fun tabsFor(role: UserRole): List<BottomBarDestinations> {
            return when (role) {
                UserRole.ENTRANT -> entrantTabs
                UserRole.OWNER -> ownerTabs
                UserRole.ADMIN -> adminTabs
            }
        }
    }
}