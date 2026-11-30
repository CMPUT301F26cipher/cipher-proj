package com.example.cipherappproject

/*
--------------------------------------------------------------------------------------
Program Name: ReservationRefundTest.kt
Date Written: 2026-11-21
Author: Hye-Sung Lee, Nethmini Mackenzy
Purpose: Unit tests for reservation refunds
--------------------------------------------------------------------------------------
Modification History:
--------------------------------------------------------------------------------------
Date        Person     CSR#     Description
2026-11-21  Hye-Sung  1.01     Built
2026-11-21  Nethmini  1.02     Updated
--------------------------------------------------------------------------------------
Future Enhancements
NA
 */

import com.example.cipherappproject.database.models.Reservation
import com.example.cipherappproject.reservations.ReservationController
import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Test

class ReservationRefundTest {
    private val today = LocalDate.of(2026, 11, 21)
    private val r = Reservation(bookStartDate = "2026-12-01", bookEndDate = "2026-12-03", totalPrice = 150.0)

    @Test fun fullRefundWhenWellBeforeStay() {
        assertEquals(150.0, ReservationController.refundFor(r, emptyList(), today), 0.0)
    }

    @Test fun noRefundWhenTooCloseToStay() {
        assertEquals(0.0, ReservationController.refundFor(r, emptyList(), LocalDate.of(2026, 11, 28)), 0.0)
    }

    @Test fun fullRefundExactlySevenDaysBefore() {
        assertEquals(150.0, ReservationController.refundFor(r, emptyList(), LocalDate.of(2026, 11, 24)), 0.0)
    }

    @Test fun noRefundPolicyWins() {
        assertEquals(0.0, ReservationController.refundFor(r, listOf("No refunds"), today), 0.0)
    }

    @Test fun noRefundsAfterCheckIn_stillRefundsWellBeforeStay() {
        assertEquals(150.0, ReservationController.refundFor(r, listOf("No refunds after check-in"), today), 0.0)
    }

    @Test fun noRefundsAfterCheckIn_givesNothingOnceStayIsClose() {
        assertEquals(0.0, ReservationController.refundFor(r, listOf("No refunds after check-in"), LocalDate.of(2026, 12, 2)), 0.0)
    }

    @Test fun forbidsRefunds_onlyForBlanketPolicies() {
        assertEquals(true, ReservationController.forbidsRefunds("No refunds."))
        assertEquals(true, ReservationController.forbidsRefunds("NO REFUND on deposits"))
        assertEquals(false, ReservationController.forbidsRefunds("No refunds after check-in"))
        assertEquals(false, ReservationController.forbidsRefunds("No refunds within 48 hours of arrival"))
        assertEquals(false, ReservationController.forbidsRefunds("Quiet hours after 10pm"))
    }
}
