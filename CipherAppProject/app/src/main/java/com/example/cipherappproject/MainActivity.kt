package com.example.cipherappproject

/*
 * Used Anthropic Claude Opus 5.5 to update this file to work with the new database API (commit aeaa669), 2026-11-19
 */

import android.graphics.Color
import android.os.Bundle
import androidx.activity.SystemBarStyle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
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
        val bars = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
        enableEdgeToEdge(statusBarStyle = bars, navigationBarStyle = bars)
        // cloudinary
        RepositoryDatabase.imageRepository.initialize(this)
        setContent {
            CipherAppProjectTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    CampsiteApp()
                }
            }
        }
    }
}
