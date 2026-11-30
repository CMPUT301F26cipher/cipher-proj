package com.example.cipherappproject.ui.registration

/*
TODO:
- Use kotlin patterns to validate user input for email and phone number. Try implementing isError from OutlinedTextField?
- Allow user to import profile images, have a default image
- Update UI to match the rest of the app
 */

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import com.example.cipherappproject.ui.components.StarlitButton
import com.example.cipherappproject.ui.components.StarlitTextField
import com.example.cipherappproject.ui.components.StarlitTopBar
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import android.util.Patterns

// Stores campsite owner registration information
/**
 * The details a campsite owner enters when registering.
 *
 * @property fullName the owner's full name
 * @property emailAddress the owner's email address
 * @property phoneNumber the owner's phone number
 */
data class OwnerDetails(
    val fullName: String,
    val emailAddress: String,
    val phoneNumber: String
)

/**
 * Registration form for a campsite owner.
 *
 * @param modifier modifier applied to the form
 * @param onConfirmRegistration called with the entered details when the owner confirms
 */
@Composable
fun ownerProfileView(
    modifier: Modifier = Modifier,
    onConfirmRegistration: (OwnerDetails) -> Unit = {}
) {

    // Variables to store user input
    var fullName by remember { mutableStateOf("") }
    var emailAddress by remember { mutableStateOf("") }
    var phoneNumber by remember { mutableStateOf("") }

    var showError by remember { mutableStateOf(false) }

    Column(
        modifier = modifier.fillMaxSize()
    ) {

        // Starlit top bar
        StarlitTopBar("Starlit")

        // Main screen content
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp, vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            // Screen heading
            Text(
                text = "CAMPSITE OWNER REGISTRATION",
                style = MaterialTheme.typography.headlineMedium,
                                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Enter Full Name
            Column(
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "Full Name",
                    style = MaterialTheme.typography.labelLarge
                )

                Spacer(modifier = Modifier.height(6.dp))

                StarlitTextField(
                    value = fullName,
                    onValueChange = {
                        fullName = it
                        showError = false
                    },
                    label = {
                        Text("Enter your full name")
                    },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Email Address
            Column(
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "Email Address",
                    style = MaterialTheme.typography.labelLarge
                )

                Spacer(modifier = Modifier.height(6.dp))

                StarlitTextField(
                    value = emailAddress,
                    onValueChange = {
                        emailAddress = it
                        showError = false
                    },
                    label = {
                        Text("Enter your email address")
                    },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Phone Number
            Column(
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "Phone Number",
                    style = MaterialTheme.typography.labelLarge
                )

                Spacer(modifier = Modifier.height(6.dp))

                StarlitTextField(
                    value = phoneNumber,
                    onValueChange = {
                        phoneNumber = it
                        showError = false
                    },
                    label = {
                        Text("Enter your phone number")
                    },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
            }

            // Error message
            if (showError) {
                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = "Please enter a valid name, email address, and phone number.",
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.labelLarge,
                    textAlign = TextAlign.Center
                )
            }

            // Push button towards bottom
            Spacer(modifier = Modifier.weight(1f))

            // Confirm Registration
            StarlitButton(
                onClick = {

                    // Check that the name is not empty
                    val validName = fullName.isNotBlank()

                    // Check that the email is not empty
                    val validEmail = emailAddress.isNotBlank()

                    // Check that the phone number is not empty
                    val validPhone = phoneNumber.isNotBlank()

                    if (validName && validEmail && validPhone) {

                        showError = false

                        // Collect campsite owner information
                        val campsiteOwner = OwnerDetails(
                            fullName = fullName.trim(),
                            emailAddress = emailAddress.trim(),
                            phoneNumber = phoneNumber.trim()
                        )

                        onConfirmRegistration(campsiteOwner)

                    } else {
                        showError = true
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(55.dp)
            ) {
                Text(
                    text = "CONFIRM REGISTRATION",
                    style = MaterialTheme.typography.labelLarge
                )
            }

            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}
