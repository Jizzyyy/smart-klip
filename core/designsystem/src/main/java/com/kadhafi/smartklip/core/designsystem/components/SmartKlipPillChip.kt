package com.kadhafi.smartklip.core.designsystem.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import com.kadhafi.smartklip.core.designsystem.theme.SmartKlipShapes
import com.kadhafi.smartklip.core.designsystem.theme.SmartKlipTheme

/**
 * High-contrast black-and-white pill chip with font-scaling-safe minimum height.
 */
@Composable
fun SmartKlipPillChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = SmartKlipTheme.colors
    val backgroundColor by animateColorAsState(
        targetValue = if (selected) colors.accentPillBg else colors.inactivePillBg,
        label = "pillBg",
    )
    val textColor by animateColorAsState(
        targetValue = if (selected) colors.accentPillInk else colors.inactivePillInk,
        label = "pillInk",
    )

    Box(
        modifier =
            modifier
                .defaultMinSize(minHeight = 36.dp)
                .clip(SmartKlipShapes.Pill)
                .background(backgroundColor, SmartKlipShapes.Pill)
                .border(
                    width = if (selected) 0.dp else 0.5.dp,
                    color = colors.hairlineBorder,
                    shape = SmartKlipShapes.Pill,
                )
                .clickable(role = Role.Tab, onClick = onClick)
                .semantics { this.selected = selected }
                .padding(horizontal = 16.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            color = textColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@PreviewLightDark
@Composable
private fun SmartKlipPillChipPreview() {
    SmartKlipTheme {
        SmartKlipPillChip(label = "Design", selected = true, onClick = {})
    }
}
