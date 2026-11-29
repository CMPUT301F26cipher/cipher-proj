package com.example.cipherappproject

import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertIsOff
import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextClearance
import androidx.compose.ui.test.performTextInput
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.cipherappproject.database.enums.ProfileRole
import com.example.cipherappproject.database.models.Profile
import com.example.cipherappproject.database.provider.RepositoryDatabase
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * UI tests for editing a profile in Profile Settings: pre-filled fields, validation,
 * saving, the notifications switch, and who sees the delete button.
 */
@RunWith(AndroidJUnit4::class)
class ProfileSettingsEditTest {

    @get:Rule
    val composeRule = createComposeRule()

    private lateinit var seeder: AdminTestSeeder
    private lateinit var profile: Profile

    @Before
    fun setUp() {
        seeder = AdminTestSeeder(composeRule)
        profile = seeder.profile(
            "Edit ${seeder.token}", ProfileRole.ENTRANT,
            email = "edit.${seeder.token}@example.com", phone = "780-555-0199"
        )
    }

    @After
    fun cleanUp() = seeder.cleanUp()

    private fun saved() = RepositoryDatabase.profileRepository.getProfileFromListById(profile.profileId)

    private fun replace(tag: String, text: String) {
        composeRule.onNodeWithTag(tag).performTextClearance()
        if (text.isNotEmpty()) composeRule.onNodeWithTag(tag).performTextInput(text)
    }

    /** Fields start from the saved profile and Save is off until something changes. */
    @Test
    fun fieldsPrefilledAndSaveDisabled() {
        composeRule.setContent { ProfileSettingsView(profile.profileId) }
        composeRule.onNodeWithTag("profileSettingsView").assertExists()
        composeRule.onNodeWithTag("editProfileName").assertTextContains(profile.name)
        composeRule.onNodeWithTag("editProfileEmail").assertTextContains(profile.email)
        composeRule.onNodeWithTag("editProfilePhone").assertTextContains(profile.phoneNumber)
        composeRule.onNodeWithTag("saveProfileButton").assertIsNotEnabled()
    }

    /** Typing a change turns Save on. */
    @Test
    fun changeEnablesSave() {
        composeRule.setContent { ProfileSettingsView(profile.profileId) }
        composeRule.onNodeWithTag("editProfileName").performTextInput("x")
        composeRule.onNodeWithTag("saveProfileButton").assertIsEnabled()
    }

    /** A blank name is not saved. */
    @Test
    fun blankNameShowsError() {
        composeRule.setContent { ProfileSettingsView(profile.profileId) }
        replace("editProfileName", "")
        composeRule.onNodeWithTag("saveProfileButton").performClick()
        composeRule.onNodeWithText("Name cannot be empty.").assertExists()
        assertEquals(profile.name, saved()?.name)
    }

    /** A blank email is not saved. */
    @Test
    fun blankEmailShowsError() {
        composeRule.setContent { ProfileSettingsView(profile.profileId) }
        replace("editProfileEmail", "   ")
        composeRule.onNodeWithTag("saveProfileButton").performClick()
        composeRule.onNodeWithText("Email cannot be empty.").assertExists()
        assertEquals(profile.email, saved()?.email)
    }

    /** A blank phone number is not saved. */
    @Test
    fun blankPhoneShowsError() {
        composeRule.setContent { ProfileSettingsView(profile.profileId) }
        replace("editProfilePhone", "")
        composeRule.onNodeWithTag("saveProfileButton").performClick()
        composeRule.onNodeWithText("Phone number cannot be empty.").assertExists()
        assertEquals(profile.phoneNumber, saved()?.phoneNumber)
    }

    /** Editing the error away clears the message. */
    @Test
    fun typingClearsError() {
        composeRule.setContent { ProfileSettingsView(profile.profileId) }
        replace("editProfileName", "")
        composeRule.onNodeWithTag("saveProfileButton").performClick()
        composeRule.onNodeWithText("Name cannot be empty.").assertExists()
        composeRule.onNodeWithTag("editProfileName").performTextInput("A")
        composeRule.onNodeWithText("Name cannot be empty.").assertDoesNotExist()
    }

    /** Valid edits are saved trimmed, and the role, status and device are unchanged. */
    @Test
    fun validEditsAreSaved() {
        val newName = "Renamed ${seeder.token}"
        val newEmail = "renamed.${seeder.token}@example.com"
        composeRule.setContent { ProfileSettingsView(profile.profileId) }
        replace("editProfileName", "  $newName  ")
        replace("editProfileEmail", newEmail)
        replace("editProfilePhone", " 587-555-0123 ")
        composeRule.onNodeWithTag("saveProfileButton").performClick()

        composeRule.waitUntil(15_000) { saved()?.name == newName }
        val after = saved()!!
        assertEquals(newEmail, after.email)
        assertEquals("587-555-0123", after.phoneNumber)
        assertEquals(profile.role, after.role)
        assertEquals(profile.status, after.status)
        assertEquals(profile.deviceId, after.deviceId)
        // nothing left to save
        composeRule.onNodeWithTag("saveProfileButton").assertIsNotEnabled()
    }

    /** The notifications switch saves the setting both ways. */
    @Test
    fun notificationsSwitchSaves() {
        composeRule.setContent { ProfileSettingsView(profile.profileId) }
        composeRule.onNodeWithTag("notificationsSwitch").assertIsOn()
        composeRule.onNodeWithTag("notificationsSwitch").performClick()
        composeRule.waitUntil(15_000) { saved()?.notificationsEnabled == false }
        composeRule.onNodeWithTag("notificationsSwitch").assertIsOff()
        composeRule.onNodeWithTag("notificationsSwitch").performClick()
        composeRule.waitUntil(15_000) { saved()?.notificationsEnabled == true }
        composeRule.onNodeWithTag("notificationsSwitch").assertIsOn()
    }

    /** Entrants and owners see the delete button. */
    @Test
    fun deleteButtonShownByDefault() {
        composeRule.setContent { ProfileSettingsView(profile.profileId) }
        composeRule.onNodeWithTag("deleteOwnProfileButton").assertExists()
    }

    /** Admins (canDelete = false) can edit but not delete. */
    @Test
    fun deleteButtonHiddenWhenCannotDelete() {
        composeRule.setContent { ProfileSettingsView(profile.profileId, canDelete = false) }
        composeRule.onNodeWithTag("editProfileName").assertExists()
        composeRule.onNodeWithTag("deleteOwnProfileButton").assertDoesNotExist()
    }

    /** An unknown profile shows the loading text and no fields. */
    @Test
    fun unknownProfileShowsLoading() {
        composeRule.setContent { ProfileSettingsView("test-no-such-profile") }
        composeRule.onNodeWithText("Loading profile...").assertExists()
        composeRule.onNodeWithTag("editProfileName").assertDoesNotExist()
    }
}
/**
 * Lines 1-174:
 * This code was generated by Claude Opus 5.5 based on the following requests:
 * Create tests for all admin related functionality, including navigation, etc. Additionally, create tests for profile deletion and profile editing. The existing code has already been created with testing in mind. Create tests for where all unused test tags exist related to profiles and admin.
 */
