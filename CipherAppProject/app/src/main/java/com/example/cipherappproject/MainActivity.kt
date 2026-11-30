package com.example.cipherappproject

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.cipherappproject.database.provider.RepositoryDatabase
import com.example.cipherappproject.ui.theme.CipherAppProjectTheme

/*
 * Built by Bailey
 * Nov 2 2026
 * Updates:
 *
 */
/** The app's single activity. Initialises image uploads and hosts the Compose UI. */
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        // cloudinary
        RepositoryDatabase.imageRepository.initialize(this)
        setContent {
            CipherAppProjectTheme {
                CampsiteApp()
            }
        }
    }
}
