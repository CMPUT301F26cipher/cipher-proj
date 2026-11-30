package com.example.cipherappproject.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.heightIn
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.cipherappproject.ui.theme.StarlitShapes

private val buttonPadding = PaddingValues(horizontal = 20.dp, vertical = 8.dp)

@Composable
fun StarlitButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    destructive: Boolean = false,
    content: @Composable RowScope.() -> Unit
) {
    val scheme = MaterialTheme.colorScheme
    Button(
        onClick = onClick,
        modifier = modifier.heightIn(min = 48.dp),
        enabled = enabled,
        shape = StarlitShapes.button,
        colors = ButtonDefaults.buttonColors(
            containerColor = if (destructive) scheme.error else scheme.primary,
            contentColor = if (destructive) scheme.onError else scheme.onPrimary,
            disabledContainerColor = scheme.outlineVariant,
            disabledContentColor = scheme.onSurfaceVariant,
        ),
        contentPadding = buttonPadding,
        content = content
    )
}

@Composable
fun StarlitTonalButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    content: @Composable RowScope.() -> Unit
) {
    val scheme = MaterialTheme.colorScheme
    Button(
        onClick = onClick,
        modifier = modifier.heightIn(min = 48.dp),
        enabled = enabled,
        shape = StarlitShapes.button,
        colors = ButtonDefaults.buttonColors(
            containerColor = scheme.primaryContainer,
            contentColor = scheme.onPrimaryContainer,
            disabledContainerColor = scheme.outlineVariant,
            disabledContentColor = scheme.onSurfaceVariant,
        ),
        contentPadding = buttonPadding,
        content = content
    )
}

@Composable
fun StarlitOutlinedButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    destructive: Boolean = false,
    content: @Composable RowScope.() -> Unit
) {
    val scheme = MaterialTheme.colorScheme
    val color = if (destructive) scheme.error else scheme.primary
    OutlinedButton(
        onClick = onClick,
        modifier = modifier.heightIn(min = 48.dp),
        enabled = enabled,
        shape = StarlitShapes.button,
        colors = ButtonDefaults.outlinedButtonColors(contentColor = color),
        border = BorderStroke(1.5.dp, if (enabled) color else scheme.outlineVariant),
        contentPadding = buttonPadding,
        content = content
    )
}

@Composable
fun StarlitTextButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    destructive: Boolean = false,
    content: @Composable RowScope.() -> Unit
) {
    val scheme = MaterialTheme.colorScheme
    TextButton(
        onClick = onClick,
        modifier = modifier.heightIn(min = 48.dp),
        enabled = enabled,
        shape = StarlitShapes.button,
        colors = ButtonDefaults.textButtonColors(
            contentColor = if (destructive) scheme.error else scheme.secondary
        ),
        content = content
    )
}
