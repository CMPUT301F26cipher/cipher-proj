package com.example.cipherappproject.ui.lottery

/*
--------------------------------------------------------------------------------------
Program Name: LotteryNavigation.kt
Date Written: 2026-11-04
Author: Nethmini Mackenzy
Purpose: Lottery routes and screens
--------------------------------------------------------------------------------------
Modification History:
--------------------------------------------------------------------------------------
Date        Person     CSR#     Description
2026-11-04  Nethmini  1.01     Built
2026-11-29  Nethmini  1.02     Updated
--------------------------------------------------------------------------------------
Future Enhancements
NA
 */

/*
 * Used Anthropic Claude Opus 5.5 to update this file to work with the new database API (commit 14d75c2), 2026-11-19
 */

import com.example.cipherappproject.popFrom
import com.example.cipherappproject.waitlist.WaitlistView
import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable

/**
 * All lottery routes in one place
 *
 * Routes:
 *  - owner/lotteries
 *  - owner/lotteries/create
 *  - owner/lotteries/{lotteryId}/edit
 *  - lottery/{lotteryId}/result
 *
 * [currentUserId] is the signed-in user's profile id (looked up by device in CampsiteApp).
 */
object LotteryRoutes {
    const val CREATE = "owner/lotteries/create"
    const val EDIT = "owner/lotteries/{lotteryId}/edit"
    const val RESULT = "lottery/{lotteryId}/result"
    const val WAITLIST = "owner/lotteries/{lotteryId}/waitlist"

    /** Route to edit one lottery. */
    fun edit(lotteryId: String) = "owner/lotteries/$lotteryId/edit"
    /** Route to an entrant's result for one lottery. */
    fun result(lotteryId: String) = "lottery/$lotteryId/result"
    /** Route to one lottery's waitlist. */
    fun waitlist(lotteryId: String) = "owner/lotteries/$lotteryId/waitlist"
}

/** Adds the lottery sub-screens to a NavHost. */
fun NavGraphBuilder.lotteryScreens(
    navController: NavController,
    currentUserId: String
) {
    composable(LotteryRoutes.CREATE) {
        CreateLotteryView(navController, currentUserId)
    }
    composable(LotteryRoutes.EDIT) { backStackEntry ->
        val lotteryId = backStackEntry.arguments?.getString("lotteryId") ?: ""
        EditLotteryView(navController, currentUserId, lotteryId)
    }
    composable(LotteryRoutes.WAITLIST) { backStackEntry ->
        val lotteryId = backStackEntry.arguments?.getString("lotteryId") ?: ""
        WaitlistView(lotteryId = lotteryId, onBackClick = { navController.popFrom(backStackEntry) })
    }
    composable(LotteryRoutes.RESULT) { backStackEntry ->
        val lotteryId = backStackEntry.arguments?.getString("lotteryId") ?: ""
        LotteryResultScreen(navController, lotteryId, currentUserId)
    }
}
