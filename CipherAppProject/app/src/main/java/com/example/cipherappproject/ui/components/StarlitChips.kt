package com.example.cipherappproject.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.cipherappproject.ui.theme.StarlitColors
import com.example.cipherappproject.ui.theme.StarlitShapes

enum class BadgeTone { SUCCESS, PENDING, ERROR, NEUTRAL }

@Composable
fun StatusBadge(text: String, tone: BadgeTone, modifier: Modifier = Modifier) {
    val scheme = MaterialTheme.colorScheme
    val (container, content) = when (tone) {
        BadgeTone.SUCCESS -> StarlitColors.successContainer to StarlitColors.onSuccess
        BadgeTone.PENDING -> StarlitColors.pendingContainer to StarlitColors.onPending
        BadgeTone.ERROR -> scheme.errorContainer to scheme.onErrorContainer
        BadgeTone.NEUTRAL -> scheme.secondaryContainer to scheme.onSecondaryContainer
    }
    Text(
        text,
        color = content,
        style = MaterialTheme.typography.labelMedium,
        modifier = modifier
            .background(container, StarlitShapes.pill)
            .padding(horizontal = 12.dp, vertical = 4.dp)
    )
}

@Composable
fun StarlitChip(
    selected: Boolean,
    onClick: () -> Unit,
    label: @Composable () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    val scheme = MaterialTheme.colorScheme
    FilterChip(
        selected = selected,
        onClick = onClick,
        label = label,
        modifier = modifier,
        enabled = enabled,
        shape = StarlitShapes.pill,
        colors = FilterChipDefaults.filterChipColors(
            containerColor = scheme.surfaceContainer,
            labelColor = scheme.onSurface,
            selectedContainerColor = scheme.primaryContainer,
            selectedLabelColor = scheme.onPrimaryContainer,
        ),
        border = FilterChipDefaults.filterChipBorder(
            enabled = enabled,
            selected = selected,
            borderColor = StarlitColors.cardBorder,
            borderWidth = 1.5.dp,
        )
    )
}

@Composable
fun <T> SegmentedTabs(
    options: List<T>,
    selected: T,
    onSelected: (T) -> Unit,
    label: (T) -> String,
    modifier: Modifier = Modifier,
    fill: Boolean = true,
    optionModifier: (T) -> Modifier = { Modifier },
) {
    val scheme = MaterialTheme.colorScheme
    Row(
        modifier = modifier
            .then(if (fill) Modifier.fillMaxWidth() else Modifier)
            .background(scheme.secondaryContainer, StarlitShapes.pill)
            .padding(4.dp)
            .selectableGroup(),
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        options.forEach { option ->
            val isSelected = option == selected
            Box(
                modifier = optionModifier(option)
                    .then(if (fill) Modifier.weight(1f) else Modifier)
                    .heightIn(min = 40.dp)
                    .clip(StarlitShapes.pill)
                    .background(if (isSelected) scheme.primary else Color.Transparent)
                    .selectable(selected = isSelected, role = Role.Tab) { onSelected(option) }
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    label(option),
                    color = if (isSelected) scheme.onPrimary else scheme.onSecondaryContainer,
                    style = MaterialTheme.typography.labelLarge,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}
