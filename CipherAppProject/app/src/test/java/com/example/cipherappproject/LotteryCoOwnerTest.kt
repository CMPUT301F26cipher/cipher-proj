package com.example.cipherappproject

import com.example.cipherappproject.database.enums.ProfileRole
import com.example.cipherappproject.database.models.Campsite
import com.example.cipherappproject.database.models.Profile
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test


/**
 * Unit tests for co-owned lotteries (US 02.04.08) in LotteryController.
 * Uses fake profile and campsite lists, so no Firestore is needed.
 */

/* Tests suggested by Anthropic Claude Opus 5.5, 2026-11-24
 */
class LotteryCoOwnerTest {
    private val controller = LotteryController()

    private val profiles = listOf(
        Profile(profileId = "o1", email = "me@x.com", role = listOf(ProfileRole.OWNER.name)),
        Profile(profileId = "o2", email = "friend@x.com", role = listOf(ProfileRole.OWNER.name)),
        Profile(profileId = "e1", email = "entrant@x.com", role = listOf(ProfileRole.ENTRANT.name))
    )
    private val findByEmail: (String) -> Profile? = { email -> profiles.find { it.email == email } }

    private val campsites = listOf(
        Campsite(campsiteId = "siteA", ownerId = "o1"),
        Campsite(campsiteId = "siteB", ownerId = "o2"),
        Campsite(campsiteId = "siteC", ownerId = "o2")
    )
    private val campsitesOf: (String) -> List<Campsite> = { id -> campsites.filter { it.ownerId == id } }
    private val ownerOf: (String) -> String? = { id -> campsites.find { it.campsiteId == id }?.ownerId }

    // ---------- addCoOwner ----------

    /**
     * An owner's email (with spaces) is added as a co-owner
     */
    @Test
    fun addCoOwnerByEmail() {
        val result = controller.addCoOwner(LotteryFormInput(), " friend@x.com ", "o1", findByEmail)
        assertEquals(setOf("o2"), result.getOrThrow().coOwnerIds)
    }

    /**
     * An email with no account is rejected
     */
    @Test
    fun unknownEmailIsRejected() {
        val result = controller.addCoOwner(LotteryFormInput(), "nobody@x.com", "o1", findByEmail)
        assertEquals("No account uses that email", result.exceptionOrNull()?.message)
    }

    /**
     * The lottery's owner can't add themselves.
     */
    @Test
    fun cannotAddYourself() {
        val result = controller.addCoOwner(LotteryFormInput(), "me@x.com", "o1", findByEmail)
        assertEquals("You already own this lottery", result.exceptionOrNull()?.message)
    }

    /**
     * An entrant can't be added as a co-owner
     */
    @Test
    fun cannotAddAnEntrant() {
        val result = controller.addCoOwner(LotteryFormInput(), "entrant@x.com", "o1", findByEmail)
        assertEquals("That user is not a campsite owner", result.exceptionOrNull()?.message)
    }

    /**
     * The same co-owner cannot be added twice.
     */
    @Test
    fun cannotAddSameCoOwnerTwice() {
        val input = LotteryFormInput(coOwnerIds = setOf("o2"))
        val result = controller.addCoOwner(input, "friend@x.com", "o1", findByEmail)
        assertEquals("That owner is already a co-owner", result.exceptionOrNull()?.message)
    }

    // ---------- removeCoOwner ----------
    /**
     * Removing a co-owner also unticks their campsites.
     * */
    @Test
    fun removingCoOwnerUnticksTheirCampsites() {
        val input = LotteryFormInput(campsiteIds = setOf("siteA", "siteB", "siteC"), coOwnerIds = setOf("o2"))
        val result = controller.removeCoOwner(input, "o2", campsitesOf)
        assertTrue(result.coOwnerIds.isEmpty())
        assertEquals(setOf("siteA"), result.campsiteIds)
    }

    // ---------- campsitesForOwners ----------

    /**
     * Campsites from the owner and every co-owner are listed
     */
    @Test
    fun campsitesFromAllOwnersAreListed() {
        val ids = controller.campsitesForOwners("o1", setOf("o2"), campsitesOf).map { it.campsiteId }
        assertEquals(listOf("siteA", "siteB", "siteC"), ids)
    }

    /**
     * With no co-owners, only the owner's campsites are listed.
     */
    @Test
    fun withoutCoOwnersOnlyOwnCampsites() {
        val ids = controller.campsitesForOwners("o1", emptySet(), campsitesOf).map { it.campsiteId }
        assertEquals(listOf("siteA"), ids)
    }

    // ---------- ownership ----------

    /**
     * A co-owner's campsite passes the ownership check
     */
    @Test
    fun coOwnersCampsiteIsAllowed() {
        assertTrue(controller.ownsAll("o1", listOf("siteA", "siteB"), listOf("o2"), ownerOf))
    }

    /**
     * A campste from someone who isn't a co-owner is rejected
     */
    @Test
    fun strangersCampsiteIsRejected() {
        assertFalse(controller.ownsAll("o1", listOf("siteA", "siteB"), emptyList(), ownerOf))
    }

    /**
     * A campsite no one owns can't be listed.
     * */
    @Test
    fun unknownCampsiteIsRejected() {
        assertFalse(controller.ownsAll("o1", listOf("missing"), listOf("o2"), ownerOf))
    }
}
