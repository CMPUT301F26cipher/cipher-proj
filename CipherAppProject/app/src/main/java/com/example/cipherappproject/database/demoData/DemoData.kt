package com.example.cipherappproject.database.demoData

import com.example.cipherappproject.database.enums.CampsiteStatus
import com.example.cipherappproject.database.enums.ProfileRole
import com.example.cipherappproject.database.enums.ProfileStatus
import com.example.cipherappproject.database.models.Campsite
import com.example.cipherappproject.database.models.Profile

object DemoData {

    val profiles = listOf(
        Profile(
            name = "Alex Morgan",
            email = "alex.morgan@example.com",
            role = listOf(ProfileRole.ENTRANT.name),
            deviceId = "demo_device_entrant_1",
            status = ProfileStatus.ACTIVE.name,
            phoneNumber = "7805550101"
        ),
        Profile(
            name = "Jamie Chen",
            email = "jamie.chen@example.com",
            role = listOf(ProfileRole.ENTRANT.name),
            deviceId = "demo_device_entrant_2",
            status = ProfileStatus.ACTIVE.name,
            phoneNumber = "7805550102"
        ),
        Profile(
            name = "Taylor Brooks",
            email = "taylor.brooks@example.com",
            role = listOf(ProfileRole.ENTRANT.name),
            deviceId = "demo_device_entrant_3",
            status = ProfileStatus.ACTIVE.name,
            phoneNumber = "7805550103"
        ),
        Profile(
            name = "Jordan Lee",
            email = "jordan.lee@example.com",
            role = listOf(ProfileRole.OWNER.name),
            deviceId = "demo_device_owner_1",
            status = ProfileStatus.ACTIVE.name,
            phoneNumber = "7805550104"
        ),
        Profile(
            name = "Sam Rivera",
            email = "sam.rivera@example.com",
            role = listOf(ProfileRole.OWNER.name),
            deviceId = "demo_device_owner_2",
            status = ProfileStatus.ACTIVE.name,
            phoneNumber = "7805550105"
        ),
        Profile(
            name = "Casey Patel",
            email = "casey.patel@example.com",
            role = listOf(ProfileRole.OWNER.name),
            deviceId = "demo_device_owner_3",
            status = ProfileStatus.ACTIVE.name,
            phoneNumber = "7805550106"
        ),
        Profile(
            name = "Cipher Admin",
            email = "admin@example.com",
            role = listOf(ProfileRole.ADMIN.name),
            deviceId = "demo_device_admin",
            status = ProfileStatus.ACTIVE.name,
            phoneNumber = "7805550107"
        )
    )


    val campsites = listOf(

        // Jordan Lee - 1 campsite
        Campsite(
            campsiteName = "Pinewood Retreat",
            mapLocation = listOf("53.5461", "-113.4938", "Edmonton, Alberta"),
            description = "A peaceful campsite surrounded by pine trees, perfect for a quiet weekend getaway.",
            amenities = mutableListOf("Fire Pit", "Picnic Table", "Parking"),
            maxGuests = 4,
            pricePerNight = 65.0,
            status = CampsiteStatus.ACTIVE.name,
            tags = mutableListOf("Forest", "Quiet", "Family Friendly"),
            rules = mutableListOf("No loud music", "No littering"),
            policies = mutableListOf("Pets Allowed", "No Smoking")
        ),

        // Sam Rivera - 2 campsites
        Campsite(
            campsiteName = "Lakeside Haven",
            mapLocation = listOf("53.5500", "-113.5000", "Edmonton, Alberta"),
            description = "A scenic campsite near the water, ideal for fishing and relaxing outdoors.",
            amenities = mutableListOf("Lake Access", "Fire Pit", "Fishing Area"),
            maxGuests = 6,
            pricePerNight = 90.0,
            status = CampsiteStatus.ACTIVE.name,
            tags = mutableListOf("Lake", "Fishing", "Nature"),
            rules = mutableListOf("No littering", "Respect quiet hours"),
            policies = mutableListOf("Pets Allowed", "No Smoking")
        ),

        Campsite(
            campsiteName = "Mountain View Camp",
            mapLocation = listOf("53.5600", "-113.5100", "Sherwood Park, Alberta"),
            description = "An open campsite with beautiful views and plenty of space for outdoor activities.",
            amenities = mutableListOf("Parking", "Picnic Table", "Washroom"),
            maxGuests = 8,
            pricePerNight = 110.0,
            status = CampsiteStatus.ACTIVE.name,
            tags = mutableListOf("Mountain", "Adventure", "Groups"),
            rules = mutableListOf("No loud music", "Keep the campsite clean"),
            policies = mutableListOf("No Smoking", "No Open Fires")
        ),

        // Casey Patel - 3 campsites
        Campsite(
            campsiteName = "Cedar Grove",
            mapLocation = listOf("53.5700", "-113.5200", "St. Albert, Alberta"),
            description = "A cozy woodland campsite surrounded by cedar trees and natural scenery.",
            amenities = mutableListOf("Fire Pit", "Picnic Table"),
            maxGuests = 3,
            pricePerNight = 55.0,
            status = CampsiteStatus.ACTIVE.name,
            tags = mutableListOf("Forest", "Cozy", "Nature"),
            rules = mutableListOf("No littering", "No loud music"),
            policies = mutableListOf("Pets Allowed")
        ),

        Campsite(
            campsiteName = "Sunset Meadows",
            mapLocation = listOf("53.5800", "-113.5300", "Fort Saskatchewan, Alberta"),
            description = "A spacious open campsite with beautiful sunset views and room for families.",
            amenities = mutableListOf("Parking", "Fire Pit", "Washroom"),
            maxGuests = 10,
            pricePerNight = 125.0,
            status = CampsiteStatus.ACTIVE.name,
            tags = mutableListOf("Open Space", "Family Friendly", "Sunset"),
            rules = mutableListOf("Respect quiet hours", "Keep the area clean"),
            policies = mutableListOf("Pets Allowed", "No Smoking")
        ),

        Campsite(
            campsiteName = "Riverside Escape",
            mapLocation = listOf("53.5900", "-113.5400", "Devon, Alberta"),
            description = "A relaxing riverside location for campers who enjoy peaceful outdoor experiences.",
            amenities = mutableListOf("River Access", "Picnic Table", "Parking"),
            maxGuests = 5,
            pricePerNight = 75.0,
            status = CampsiteStatus.ACTIVE.name,
            tags = mutableListOf("River", "Quiet", "Nature"),
            rules = mutableListOf("No littering", "No swimming after dark"),
            policies = mutableListOf("No Open Fires", "Pets Allowed")
        )
    )
}