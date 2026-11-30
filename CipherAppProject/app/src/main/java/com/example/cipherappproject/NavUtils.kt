package com.example.cipherappproject

/*
--------------------------------------------------------------------------------------
Program Name: NavUtils.kt
Date Written: 2026-11-29
Author: Nethmini Mackenzy
Purpose: Shared navigation helpers
--------------------------------------------------------------------------------------
Modification History:
--------------------------------------------------------------------------------------
Date        Person     CSR#     Description
2026-11-29  Nethmini  1.01     Built
--------------------------------------------------------------------------------------
Future Enhancements
NA
 */

import androidx.navigation.NavBackStackEntry
import androidx.navigation.NavController

/**
 * Goes back only if [entry] is still the screen being shown. A save that finishes after the user
 * has left, or a double tap, would otherwise close a second screen and can leave the app blank.
 */
fun NavController.popFrom(entry: NavBackStackEntry) {
    if (currentBackStackEntry?.id == entry.id) popBackStack()
}
