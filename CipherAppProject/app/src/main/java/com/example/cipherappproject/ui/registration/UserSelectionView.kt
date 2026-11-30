package com.example.cipherappproject.ui.registration

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.MaterialTheme
import com.example.cipherappproject.ui.components.Hills
import com.example.cipherappproject.ui.components.NightSky
import com.example.cipherappproject.ui.components.StarlitButton
import com.example.cipherappproject.ui.components.StarlitOutlinedButton
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp

/**
 * Lets a new user choose whether to register as a campsite owner or an entrant.
 *
 * @param onCampsiteOwnerClick called when the owner option is chosen
 * @param onEntrantClick called when the entrant option is chosen
 * @param modifier modifier applied to the screen
 */
@Composable
fun userSelectionView(
    onCampsiteOwnerClick: () -> Unit = {},
    onEntrantClick: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val scheme = MaterialTheme.colorScheme
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(scheme.primaryContainer),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .statusBarsPadding()
                .padding(horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {

            NightSky()

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = "WELCOME TO",
                style = MaterialTheme.typography.titleMedium,
                color = scheme.onPrimaryContainer,
                textAlign = TextAlign.Center
            )

            Text(
                text = "Starlit",
                style = MaterialTheme.typography.displayLarge,
                color = scheme.primary,
                textAlign = TextAlign.Center
            )
        }

        Hills(Modifier.fillMaxWidth().height(120.dp))

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(scheme.background)
                .navigationBarsPadding()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {

            Text(
                text = "Please select your desired role to register:",
                style = MaterialTheme.typography.titleSmall,
                color = scheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )

            // Entrant button
            StarlitButton(
                onClick = onEntrantClick,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(55.dp)
            ) {
                Text(text = "ENTRANT")
            }

            // Campsite Owner button
            StarlitOutlinedButton(
                onClick = onCampsiteOwnerClick,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(55.dp)
            ) {
                Text(text = "CAMPSITE OWNER")
            }
        }
    }
}
