package com.sirine.peachy.core.designsystem

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

/**
 * Peachy's own palette. Material's ColorScheme has no slot for "the mint tile",
 * so the bento colours live here and are handed down the tree with a CompositionLocal
 * (the Compose version of an InheritedWidget / Theme.of(context).extension<T>()).
 */
@Immutable
data class PeachyColors(
    val page: Color,
    val ink: Color,
    val inkMuted: Color,
    val tilePeach: Color,
    val tilePink: Color,
    val tileButter: Color,
    val tileMint: Color,
    val tileLilac: Color,
    val tilePlain: Color,
    val accent: Color,
    val track: Color,
    val isDark: Boolean,
)

val LightPeachyColors = PeachyColors(
    page = Color(0xFFFFF7F2),
    ink = Color(0xFF2E1F24),
    inkMuted = Color(0xFF7A6168),
    tilePeach = Color(0xFFFFDCC8),
    tilePink = Color(0xFFFCD5E0),
    tileButter = Color(0xFFFFEFC1),
    tileMint = Color(0xFFD6EFE0),
    tileLilac = Color(0xFFE7DEF8),
    tilePlain = Color(0xFFFFFFFF),
    accent = Color(0xFFF0745A),
    track = Color(0x1A2E1F24),
    isDark = false,
)

val LocalPeachyColors = staticCompositionLocalOf { LightPeachyColors }
