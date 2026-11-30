package com.example.cipherappproject.ui.registration

import androidx.activity.compose.BackHandler
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier

/** The screens of the registration flow. */
enum class RegistrationStep {
    USER_SELECTION,
    ENTRANT_PROFILE,
    OWNER_PROFILE
}

/**
 * Registration flow: choose a role, then fill in the matching profile form.
 *
 * @param onEntrantRegistration called with the details of a new entrant
 * @param onOwnerRegistration called with the details of a new owner
 * @param modifier modifier applied to the flow
 */
@Composable
fun Registration(
    onEntrantRegistration: (EntrantDetails) -> Unit,
    onOwnerRegistration: (OwnerDetails) -> Unit,
    modifier: Modifier = Modifier
) {
    var currentScreen by rememberSaveable {
        mutableStateOf(RegistrationStep.USER_SELECTION)
    }

    // system back returns to the role choice instead of closing the app
    BackHandler(enabled = currentScreen != RegistrationStep.USER_SELECTION) {
        currentScreen = RegistrationStep.USER_SELECTION
    }

    when (currentScreen) {

        RegistrationStep.USER_SELECTION -> {
            userSelectionView(
                onEntrantClick = {
                    currentScreen = RegistrationStep.ENTRANT_PROFILE
                },
                onCampsiteOwnerClick = {
                    currentScreen = RegistrationStep.OWNER_PROFILE
                },
                modifier = modifier
            )
        }

        RegistrationStep.ENTRANT_PROFILE -> {
            entrantProfileView(
                onConfirmRegistration = { entrantDetails ->
                    onEntrantRegistration(entrantDetails)
                },
                modifier = modifier
            )
        }

        RegistrationStep.OWNER_PROFILE -> {
            ownerProfileView(
                onConfirmRegistration = { ownerDetails ->
                    onOwnerRegistration(ownerDetails)
                },
                modifier = modifier
            )
        }
    }
}