package com.kichikan.ak1.ui.theme

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CardColors
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CardElevation
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ProvideTextStyle
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp

/**
 * Primary action: solid theme accent with a restrained surface treatment.
 * The former multi-colour glow is intentionally removed from the default button.
 */
@Composable
fun Button(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    shape: Shape = RoundedCornerShape(AK1Shapes.pill),
    contentPadding: PaddingValues = PaddingValues(horizontal = 24.dp, vertical = 12.dp),
    content: @Composable RowScope.() -> Unit
) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val pressScale by animateFloatAsState(
        targetValue = if (pressed && enabled) 0.98f else 1f,
        animationSpec = Motion.Press,
        label = "button-press"
    )
    val accent = MaterialTheme.colorScheme.primary
    val contentColor = MaterialTheme.colorScheme.onPrimary
    Surface(
        onClick = onClick,
        modifier = modifier
            .graphicsLayer {
                scaleX = pressScale
                scaleY = pressScale
            }
            .then(if (enabled) Modifier.shadow(3.dp, shape) else Modifier),
        enabled = enabled,
        shape = shape,
        color = if (enabled) accent else MaterialTheme.colorScheme.surfaceVariant,
        contentColor = if (enabled) contentColor else MaterialTheme.colorScheme.onSurfaceVariant,
        interactionSource = interaction
    ) {
        Box(
            Modifier
                .defaultMinSize(minHeight = 48.dp)
                .padding(contentPadding),
            contentAlignment = Alignment.Center
        ) {
            ProvideTextStyle(MaterialTheme.typography.labelLarge) {
                Row(
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically,
                    content = content
                )
            }
        }
    }
}

/**
 * Legacy fallback constant retained for source compatibility.
 * New cards resolve their fill from MaterialTheme at composition time.
 */
@Deprecated("Use AK1ColorTokens.surface or MaterialTheme.colorScheme.surfaceContainer")
val CardSurfaceFill: Color = Color(0xF21A102B)

private val LegacyCardSurfaceBorder = BorderStroke(1.dp, Color(0xFF3A2B55))

/** Shared theme-aware card matching the dark Settings surface across all four themes. */
@Composable
fun Card(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(AK1Shapes.card),
    colors: CardColors? = null,
    elevation: CardElevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
    border: BorderStroke? = null,
    accent: Color? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val resolvedColors = colors ?: CardDefaults.cardColors(
        containerColor = MaterialTheme.colorScheme.surfaceContainer
    )
    val resolvedBorder = border ?: BorderStroke(
        1.dp,
        (accent ?: MaterialTheme.colorScheme.outlineVariant).copy(alpha = 0.72f)
    )
    androidx.compose.material3.Card(
        modifier = modifier,
        shape = shape,
        colors = resolvedColors,
        elevation = elevation,
        border = resolvedBorder,
        content = content
    )
}

/** Clickable theme-aware card with consistent press feedback and no layout shift. */
@Composable
fun Card(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(AK1Shapes.card),
    colors: CardColors? = null,
    elevation: CardElevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
    border: BorderStroke? = null,
    accent: Color? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val pressScale by animateFloatAsState(
        targetValue = if (pressed) 0.98f else 1f,
        animationSpec = Motion.Press,
        label = "card-press"
    )
    val resolvedColors = colors ?: CardDefaults.cardColors(
        containerColor = MaterialTheme.colorScheme.surfaceContainer
    )
    val resolvedBorder = border ?: BorderStroke(
        1.dp,
        (accent ?: MaterialTheme.colorScheme.outlineVariant).copy(alpha = 0.72f)
    )
    androidx.compose.material3.Card(
        onClick = onClick,
        modifier = modifier.graphicsLayer {
            scaleX = pressScale
            scaleY = pressScale
        },
        shape = shape,
        colors = resolvedColors,
        elevation = elevation,
        border = resolvedBorder,
        interactionSource = interaction,
        content = content
    )
}
