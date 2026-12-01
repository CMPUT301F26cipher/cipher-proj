package com.example.cipherappproject.database.demoData

import com.example.cipherappproject.database.models.Campsite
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




    fun addDemoCampsite(
        campsite: Campsite,
        result: (Result<String>) -> Unit
    ) {
        RepositoryDatabase.campsiteRepository.addCampsite(
            ownerId = campsite.ownerId,
            campsiteName = campsite.campsiteName,
            mapLocation = campsite.mapLocation,
            description = campsite.description,
            amenities = campsite.amenities,
            maxGuests = campsite.maxGuests,
            pricePerNight = campsite.pricePerNight,
            imagePath = campsite.imagePath,
            tags = campsite.tags,
            qrCodeImagePath = campsite.qrCodeImagePath,
            status = campsite.status,
            rules = campsite.rules,
            policies = campsite.policies,
            result = result
        )
    }


    fun addDemoCampsites(
        campsites: List<Campsite>,
        index: Int = 0,
        campsiteIds: List<String> = emptyList(),
        result: (Result<List<String>>) -> Unit
    ) {
        if (index >= campsites.size) {
            result(Result.success(campsiteIds))
            return
        }

        addDemoCampsite(campsites[index]) { campsiteResult ->
            campsiteResult.onSuccess { campsiteId ->
                println("Campsite ${index + 1} added: $campsiteId")

                addDemoCampsites(
                    campsites = campsites,
                    index = index + 1,
                    campsiteIds = campsiteIds + campsiteId,
                    result = result
                )
            }.onFailure { exception ->
                result(Result.failure(exception))
            }
        }
    }

}