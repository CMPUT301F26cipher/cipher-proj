package com.example.cipherappproject.database.demoData

import com.example.cipherappproject.database.models.Profile
import com.example.cipherappproject.database.provider.RepositoryDatabase



class AddDatabase {

    fun addDemoProfile(
        profile: Profile,
        result: (Result<String>) -> Unit
    ) {
        RepositoryDatabase.profileRepository.addProfile(
            name = profile.name,
            email = profile.email,
            role = profile.role,
            imageProfilePath = profile.imageProfilePath,
            deviceId = profile.deviceId,
            status = profile.status,
            phoneNumber = profile.phoneNumber,
            notificationsEnabled = profile.notificationsEnabled,
            result = result
        )
    }


    fun addDemoProfiles(
        profiles: List<Profile>,
        index: Int = 0,
        result: (Result<Unit>) -> Unit
    ) {
        if (index >= profiles.size) {
            result(Result.success(Unit))
            return
        }

        addDemoProfile(profiles[index]) { profileResult ->

            profileResult.onSuccess { profileId ->
                println("Profile ${index + 1} added: $profileId")

                addDemoProfiles(profiles, index + 1, result)
            }.onFailure { exception ->
                result(Result.failure(exception))
            }
        }
    }
}