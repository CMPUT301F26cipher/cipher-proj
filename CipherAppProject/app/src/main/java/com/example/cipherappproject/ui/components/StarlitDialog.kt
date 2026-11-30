package com.example.cipherappproject.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PriorityHigh
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.ProvideTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.cipherappproject.ui.theme.StarlitShapes

@Composable
fun StarlitDialog(
    onDismissRequest: () -> Unit,
    title: String,
    confirmText: String,
    onConfirm: () -> Unit,
    dismissText: String,
    modifier: Modifier = Modifier,
    onDismiss: () -> Unit = onDismissRequest,
    confirmModifier: Modifier = Modifier,
    dismissModifier: Modifier = Modifier,
    destructive: Boolean = false,
    text: (@Composable () -> Unit)? = null,
) {
    val scheme = MaterialTheme.colorScheme
    val confirm: @Composable (Modifier) -> Unit = { base ->
        StarlitButton(
            onClick = onConfirm,
            destructive = destructive,
            modifier = base.then(confirmModifier)
        ) { Text(confirmText) }
    }
    val dismiss: @Composable (Modifier) -> Unit = { base ->
        StarlitTextButton(onClick = onDismiss, modifier = base.then(dismissModifier)) { Text(dismissText) }
    }
    AlertDialog(
        onDismissRequest = onDismissRequest,
        modifier = modifier,
        containerColor = scheme.surfaceContainer,
        shape = MaterialTheme.shapes.extraLarge,
        icon = if (destructive) {
            {
                Box(
                    Modifier.size(56.dp).background(scheme.errorContainer, StarlitShapes.pill),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.PriorityHigh, contentDescription = null, tint = scheme.onErrorContainer)
                }
            }
        } else null,
        title = {
            Text(
                title,
                style = MaterialTheme.typography.headlineSmall,
                textAlign = if (destructive) TextAlign.Center else null,
                modifier = if (destructive) Modifier.fillMaxWidth() else Modifier
            )
        },
        text = if (destructive && text != null) {
            {
                ProvideTextStyle(LocalTextStyle.current.copy(textAlign = TextAlign.Center)) {
                    Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) { text() }
                }
            }
        } else text,
        confirmButton = {
            if (destructive) {
                Column(
                    Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    confirm(Modifier.fillMaxWidth())
                    dismiss(Modifier.fillMaxWidth())
                }
            } else confirm(Modifier)
        },
        dismissButton = if (destructive) null else {
            { dismiss(Modifier) }
        }
    )
}
