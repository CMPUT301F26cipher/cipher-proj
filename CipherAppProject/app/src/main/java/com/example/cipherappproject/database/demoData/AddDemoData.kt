package com.example.cipherappproject.database.demoData

class AddDemoData {

    fun addProfiles(
        result: (Result<Unit>) -> Unit
    ) {
        AddDatabase().addDemoProfiles(
            profiles = DemoData.profiles,
            result = result
        )
    }
}