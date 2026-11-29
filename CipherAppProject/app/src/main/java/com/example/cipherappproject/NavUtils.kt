package com.example.cipherappproject

import androidx.navigation.NavBackStackEntry
import androidx.navigation.NavController

/**
 * Goes back only if [entry] is still the screen being shown. A save that finishes after the user
 * has left, or a double tap, would otherwise close a second screen and can leave the app blank.
 */
fun NavController.popFrom(entry: NavBackStackEntry) {
    if (currentBackStackEntry?.id == entry.id) popBackStack()
}
