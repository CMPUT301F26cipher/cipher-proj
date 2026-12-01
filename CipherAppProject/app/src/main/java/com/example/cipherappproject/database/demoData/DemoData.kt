package com.example.cipherappproject.database.demoData

import com.example.cipherappproject.database.enums.ProfileRole
import com.example.cipherappproject.database.enums.ProfileStatus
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
}