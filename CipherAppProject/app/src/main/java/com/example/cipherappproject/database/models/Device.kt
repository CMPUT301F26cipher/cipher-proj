package com.example.cipherappproject.database.models

import android.util.Log
import com.google.firebase.installations.FirebaseInstallations

/** Identifies the device the app is running on. */
class Device {

    /**
     * Looks up this installation's Firebase ID.
     *
     * @param result called with the ID, or null if it could not be found
     */
    fun getDeviceId(result: (String?) -> Unit) {

        FirebaseInstallations.getInstance().id.addOnCompleteListener { task ->

            if (task.isSuccessful) {
                Log.d("Installations", "Installation ID: " + task.result)
                result(task.result)
            } else {
                Log.e("Installations", "Unable to get Installation ID")
                result(null)
            }
        }
    }
}