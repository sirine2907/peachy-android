package com.sirine.peachy.presentation.day.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.sirine.peachy.core.designsystem.BentoTile
import com.sirine.peachy.core.designsystem.PeachyTheme
import com.sirine.peachy.core.util.formatHoursMinutes
import com.sirine.peachy.core.util.formatShort
import com.sirine.peachy.domain.model.TimelineItem

/** The in-app gap alert at the top of Today. */
@Composable
fun GapAlertBanner(gap: TimelineItem.GapItem, modifier: Modifier = Modifier) {
    BentoTile(
        color = PeachyTheme.colors.tilePink,
        modifier = modifier.fillMaxWidth(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("🍑", style = MaterialTheme.typography.headlineMedium)
            Spacer(Modifier.size(12.dp))
            Column {
                Text("No meal for ${gap.length.formatHoursMinutes()}", style = MaterialTheme.typography.titleMedium)
                Text(
                    text = "Your last one was at ${gap.from.formatShort()}. Snack time?",
                    style = MaterialTheme.typography.bodySmall,
                    color = PeachyTheme.colors.inkMuted,
                )
            }
        }
    }
}
