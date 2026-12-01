package com.example.cipherappproject

import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.cipherappproject.database.demoData.AddDatabase
import com.example.cipherappproject.database.demoData.AddDemoData
import com.example.cipherappproject.database.demoData.DemoData
import com.example.cipherappproject.database.enums.ProfileRole
import com.example.cipherappproject.database.models.Profile
import com.example.cipherappproject.database.provider.RepositoryDatabase
import junit.framework.TestCase.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicReference

@RunWith(AndroidJUnit4::class)
class AddDemoDataTest {

    /*
    @Test
    fun addProfilesToFirestore() {

        val result = awaitCallback<Result<Unit>> { callback ->
            AddDemoData().addProfiles(callback)
        }

        result.getOrThrow()
    }

     */



    @Test
    fun addDemoCampsitesTest() {

        // Retrieve the existing owners
        val owners = waitForOwners()

        // Create a map using owner emails
        val ownersByEmail = owners.associateBy { it.email }

        // Assign an owner to each campsite
        val ownerEmails = listOf(
            "jordan.lee@example.com",
            "sam.rivera@example.com",
            "sam.rivera@example.com",
            "casey.patel@example.com",
            "casey.patel@example.com",
            "casey.patel@example.com"
        )

        val assignedCampsites = DemoData.campsites.mapIndexed { index, campsite ->

            val owner = ownersByEmail[ownerEmails[index]]
                ?: throw IllegalStateException(
                    "Owner not found: ${ownerEmails[index]}"
                )

            campsite.copy(ownerId = owner.profileId)
        }

        // Insert the campsites and wait for Firebase
        val campsiteResult = awaitCallback<Result<List<String>>> { callback ->

            AddDemoData().addCampsites(
                campsites = assignedCampsites,
                result = callback
            )
        }

        // Verify the result
        val campsiteIds = campsiteResult.getOrThrow()

        assertEquals(6, campsiteIds.size)
    }

    private fun waitForOwners(): List<Profile> {

        val profileRepository = RepositoryDatabase.profileRepository
        val timeout = System.currentTimeMillis() + 15_000

        while (
            !profileRepository.isProfilesLoaded.value ||
            profileRepository.getProfilesFromListByRole(
                ProfileRole.OWNER.name
            ).size < 3
        ) {
            check(System.currentTimeMillis() < timeout) {
                "Timed out waiting for the three owners"
            }

            Thread.sleep(100)
        }

        return profileRepository.getProfilesFromListByRole(
            ProfileRole.OWNER.name
        )
    }

    /*Taken and learn from OpenAI, ChatGPT on 06-11-2026, with the subject of: "How to make sure the test case wait for
   firebase CRUD operations and if takes too much time exit the test?" */
    // Helper function to wait for Firebase callbacks
    private fun <T> awaitCallback(
        register: ((T) -> Unit) -> Unit
    ): T {

        // start with count 1 and the test wait until it reaches 0
        val latch = CountDownLatch(1)

        // get the object or id of result --> T is a generic type
        val result = AtomicReference<T>()


        // register takes the callback
        register { value ->
            result.set(value) // store whatever  firebase returns
            latch.countDown() // decreases from 1 to 0
        }

        // wait until either: 1. countDown = 0 or 2. pass 15 seconds
        check(latch.await(100, TimeUnit.SECONDS)) {
            "Firebase callback timed out"
        }

        // get and return the value of result
        return result.get()
    }
}