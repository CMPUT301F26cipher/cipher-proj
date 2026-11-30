package com.example.cipherappproject.database.models

import com.google.firebase.Timestamp

/*
--------------------------------------------------------------------------------------
Program Name: Lottery.kt
Date Written: October 27, 2026
Author: Sofia Arturo Gomez
Purpose: Manage database for the object as Lottery
--------------------------------------------------------------------------------------
Modification History:
--------------------------------------------------------------------------------------
Date        Person     CSR#     Description
2026-10-27  Sofia      1.01     added skeleton
2026-11-03  Sofia      1.02     fixed getters and setters
2026-11-03  Sofia      1.03     fixed getters, getters, and default values
2026-11-11   Sofia     1.05     changed created at as timestamp
--------------------------------------------------------------------------------------
Future Enhancements
NA
 */

/**
 * Represents a Lottery main attributes and status in relation with the Firebase database.
 *
 * A Lottery is meant to specify to which owner the lottery was created/managed
 * and to which campsite can be applicable to reserve for the winners.
 * It also specifies the number of winners, the start and end date, maximum of participants (optional),
 * the status of the lottery, and when it was created for log proposes mainly.
 *
 * @property lotteryId use to uniquely identify each lottery within the database
 * @property ownerId use to identify to which owner is related to
 * @property campsiteIds use to identify to which campsite or campsites is related to
 * @property numWinners use to uniquely identify each profile within the database
 * @property startDate the opening date of the lottery
 * @property endDate the close date of the lottery
 * @property maxParticipants if owner decides a maximum number of participants
 * @property status use to help determine if the lottery is open, drawn, finished --> check enum class
 * @property createdAt when lottery was created --> changed to timestamp IT IS AUTOMATIC DO NOT ADD IT!
 * @property coOwnerIds profile ids of other owners who share this lottery (US 02.04.08)
 *
 */
data class Lottery (
    val lotteryId: String = "",
    val ownerId: String = "",
    val coOwnerIds: MutableList<String> = mutableListOf(),
    // one lottery can be applicable to many lotteries
    val campsiteIds: MutableList<String> = mutableListOf(),
    var numWinners: Int = 0,
    var startDate: String = "", // Format can be yyyy-mm-dd or even shorter
    var endDate: String = "",
    var maxParticipants: Int? = null, // is optional for the owner
    var status: String = "",
    val createdAt: Timestamp = Timestamp.now()
) {

    /**
     * Adds a campsite to the lottery.
     *
     * @param campsiteId the ID of the campsite to add
     */
    fun addCampsiteIds(campsiteId: String) {
        campsiteIds.add(campsiteId)
    }

    /**
     * Removes a campsite from the lottery.
     *
     * @param campsiteId the ID of the campsite to remove
     */
    fun removeCampsiteIds(campsiteId: String) {
        campsiteIds.remove(campsiteId)
    }

}