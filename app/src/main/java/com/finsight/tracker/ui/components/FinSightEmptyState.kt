package com.finsight.tracker.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.finsight.tracker.ui.theme.Dimensions
import com.finsight.tracker.ui.theme.Spacing

/**
 * The app's empty state: a rounded tonal badge, headline, one line of explanation,
 * and an optional primary action.
 *
 * Spacing here is deliberately uneven rather than a single uniform gap — the
 * headline belongs to the icon above it, and the description belongs to the
 * headline, so the icon→headline gap is larger than the headline→description
 * gap.
 *
 * The description is capped at ~40 characters per line ([DESCRIPTION_MAX_WIDTH])
 * because centred text set to the full width of a phone wraps into a shape
 * that's hard to read.
 *
 * A [mascot] takes the icon badge's place; [icon] is then unused. Screens that
 * don't pass one keep the badge.
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun FinSightEmptyState(
    icon: ImageVector,
    headline: String,
    description: String,
    modifier: Modifier = Modifier,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
    ghostContent: @Composable (() -> Unit)? = null,
    mascot: (@Composable () -> Unit)? = null
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(Dimensions.Padding.empty),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        if (mascot != null) {
            Box { mascot() }
        } else {
            val badgeShape = RoundedCornerShape(22.dp)
            Box(
                modifier = Modifier
                    .size(Dimensions.Icon.emptyStateContainer)
                    .clip(badgeShape)
                    .background(MaterialTheme.colorScheme.secondaryContainer)
                    .border(
                        width = Dimensions.Component.hairline,
                        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f),
                        shape = badgeShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    modifier = Modifier.size(Dimensions.Icon.emptyStateGlyph),
                    tint = MaterialTheme.colorScheme.onSecondaryContainer
                )
            }
        }

        Text(
            text = headline,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(top = Spacing.md)
        )

        Text(
            text = description,
            style = MaterialTheme.typography.bodyMedium,
            // No extra alpha: onSurfaceVariant is already the muted role, and
            // dimming it further pushed this below the AA contrast floor.
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            modifier = Modifier
                .padding(top = Spacing.xs)
                .widthIn(max = DESCRIPTION_MAX_WIDTH)
        )

        if (actionLabel != null && onAction != null) {
            FilledTonalButton(
                onClick = onAction,
                modifier = Modifier.padding(top = Spacing.md),
                shapes = ButtonDefaults.shapes()
            ) {
                Text(actionLabel)
            }
        }

        if (ghostContent != null) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = Spacing.lg)
                    .alpha(Dimensions.Alpha.ghost)
            ) {
                ghostContent()
            }
        }
    }
}

private val DESCRIPTION_MAX_WIDTH = 280.dp
