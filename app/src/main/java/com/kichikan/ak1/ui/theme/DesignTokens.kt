package com.kichikan.ak1.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

/**
 * Semantic design tokens for the AK1 v1.40 visual system.
 * Resolve colors from MaterialTheme so every component follows the selected theme.
 */
object AK1ColorTokens {
    val canvas: Color @Composable get() = MaterialTheme.colorScheme.background
    val surface: Color @Composable get() = MaterialTheme.colorScheme.surface
    val surfaceRaised: Color @Composable get() = MaterialTheme.colorScheme.surfaceContainerHigh
    val surfaceInset: Color @Composable get() = MaterialTheme.colorScheme.surfaceContainerLow
    val surfaceHero: Color @Composable get() = MaterialTheme.colorScheme.primaryContainer
    val textPrimary: Color @Composable get() = MaterialTheme.colorScheme.onSurface
    val textSecondary: Color @Composable get() = MaterialTheme.colorScheme.onSurfaceVariant
    val textMuted: Color @Composable get() = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.72f)
    val accentPrimary: Color @Composable get() = MaterialTheme.colorScheme.primary
    val accentSecondary: Color @Composable get() = MaterialTheme.colorScheme.secondary
    val accentReward: Color @Composable get() = MaterialTheme.colorScheme.tertiary
    val success: Color @Composable get() = Color(0xFF55C98A)
    val warning: Color @Composable get() = Color(0xFFFFC45C)
    val danger: Color @Composable get() = MaterialTheme.colorScheme.error
    val outline: Color @Composable get() = MaterialTheme.colorScheme.outlineVariant
    val outlineFocus: Color @Composable get() = MaterialTheme.colorScheme.primary
}

object AK1Spacing {
    val x1 = 4.dp
    val x2 = 8.dp
    val x3 = 12.dp
    val x4 = 16.dp
    val x5 = 20.dp
    val x6 = 24.dp
    val x8 = 32.dp
}

object AK1Shapes {
    val compact = 14.dp
    val card = 20.dp
    val hero = 26.dp
    val pill = 50.dp
}

object AK1Motion {
    const val pressMillis = 140
    const val stateMillis = 200
    const val navigationMillis = 280
}
