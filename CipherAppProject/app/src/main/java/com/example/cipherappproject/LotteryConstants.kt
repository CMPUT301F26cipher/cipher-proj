package com.example.cipherappproject

/*
--------------------------------------------------------------------------------------
Program Name: LotteryConstants.kt
Date Written: 2026-11-04
Author: Nethmini Mackenzy
Purpose: Lottery constants not covered by the database enums
--------------------------------------------------------------------------------------
Modification History:
--------------------------------------------------------------------------------------
Date        Person     CSR#     Description
2026-11-04  Nethmini  1.01     Built
2026-11-21  Justin  1.02     Updated
--------------------------------------------------------------------------------------
Future Enhancements
NA
 */

/*
 * Used Anthropic Claude Opus 5.5 to update this file to work with the new database API (commit 14d75c2), 2026-11-19
 */

/**
 * Lottery-screen constants that are not already covered by the database enums.
 *
 * Statuses are NOT defined here any more: use the enums in database/enums
 * (LotteryStatus, LotteryEntryStatus, CampsiteAvailabilityStatus, ReservationStatus)
 * and store them with `.name`, as described in Database_Documentation.md.
 */
object LotteryConstants {
    /** Lottery.maxParticipants value meaning "no waitlist limit". */
    const val UNLIMITED_PARTICIPANTS = 0

}
