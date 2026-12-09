package com.sirine.peachy.core.designsystem

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

/**
 * The building block of every screen: a flat, rounded, coloured box. No shadows; the
 * colour does the separating. Size comes from the caller's modifier (weight, height...),
 * which is how tiles of different sizes make up the bento grid.
 */
@Composable
fun BentoTile(
    color: Color,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    contentPadding: PaddingValues = PaddingValues(16.dp),
    content: @Composable ColumnScope.() -> Unit,
) {
    var tileModifier = modifier
        .clip(MaterialTheme.shapes.large)
        .background(color)
    if (onClick != null) {
        tileModifier = tileModifier.clickable(onClick = onClick)
    }
    CompositionLocalProvider(LocalContentColor provides PeachyTheme.colors.ink) {
        Column(modifier = tileModifier.padding(contentPadding), content = content)
    }
}
