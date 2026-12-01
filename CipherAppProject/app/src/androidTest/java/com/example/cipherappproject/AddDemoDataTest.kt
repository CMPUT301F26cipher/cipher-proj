package com.example.cipherappproject

import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.cipherappproject.database.demoData.AddDatabase
import com.example.cipherappproject.database.demoData.AddDemoData
import com.example.cipherappproject.database.demoData.DemoData
import org.junit.Test
import org.junit.runner.RunWith
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicReference

@RunWith(AndroidJUnit4::class)
class AddDemoDataTest {

    @Test
    fun addProfilesToFirestore() {

        val result = awaitCallback<Result<Unit>> { callback ->
            AddDemoData().addProfiles(callback)
        }

        result.getOrThrow()
    }



    /*Taken and learn from OpenAI, ChatGPT on 06-11-2026, with the subject of: "How to make sure the test case wait for
   firebase CRUD operations and if takes too much time exit the test?" */
    // Helper function to wait for Firebase callbacks
    private fun <T> awaitCallback(
        register: ((T) -> Unit) -> Unit
    ): T {

        // start with count 1 and the test wait until it reaches 0
        val latch = CountDownLatch(1)

        // get the object or id of result --> T is a generic type
        val result = AtomicReference<T>()


        // register takes the callback
        register { value ->
            result.set(value) // store whatever  firebase returns
            latch.countDown() // decreases from 1 to 0
        }

        // wait until either: 1. countDown = 0 or 2. pass 15 seconds
        check(latch.await(100, TimeUnit.SECONDS)) {
            "Firebase callback timed out"
        }

        // get and return the value of result
        return result.get()
    }
}