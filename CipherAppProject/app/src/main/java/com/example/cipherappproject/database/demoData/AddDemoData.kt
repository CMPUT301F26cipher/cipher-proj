package com.example.cipherappproject.database.demoData

import com.example.cipherappproject.database.models.Campsite

class AddDemoData {

    fun addProfiles(
        result: (Result<Unit>) -> Unit
    ) {
        AddDatabase().addDemoProfiles(
            profiles = DemoData.profiles,
            result = result
        )
    }

    fun addCampsites(
        campsites: List<Campsite>,
        result: (Result<List<String>>) -> Unit
    ) {
        AddDatabase().addDemoCampsites(
            campsites = campsites,
            result = result
        )
    }
}