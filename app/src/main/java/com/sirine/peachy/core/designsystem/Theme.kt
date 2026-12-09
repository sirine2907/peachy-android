package com.sirine.peachy.core.designsystem

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.graphics.Color

@Composable
fun PeachyTheme(content: @Composable () -> Unit) {
    val colors = LightPeachyColors
    val colorScheme = lightColorScheme(
        primary = colors.ink,
        onPrimary = colors.page,
        primaryContainer = colors.tilePeach,
        onPrimaryContainer = colors.ink,
        secondary = colors.accent,
        onSecondary = Color.White,
        secondaryContainer = colors.tilePink,
        onSecondaryContainer = colors.ink,
        background = colors.page,
        onBackground = colors.ink,
        surface = colors.page,
        onSurface = colors.ink,
        surfaceVariant = colors.tilePlain,
        onSurfaceVariant = colors.inkMuted,
        surfaceContainerLowest = colors.tilePlain,
        surfaceContainerLow = colors.page,
        surfaceContainer = colors.page,
        surfaceContainerHigh = colors.tilePlain,
        surfaceContainerHighest = colors.tilePeach,
        outline = colors.inkMuted,
        outlineVariant = colors.track,
    )
    CompositionLocalProvider(LocalPeachyColors provides colors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = PeachyTypography,
            shapes = PeachyShapes,
            content = content,
        )
    }
}

/** Shortcut so screens can write `PeachyTheme.colors.tileMint`, like `MaterialTheme.colorScheme`. */
object PeachyTheme {
    val colors: PeachyColors
        @Composable
        @ReadOnlyComposable
        get() = LocalPeachyColors.current
}
