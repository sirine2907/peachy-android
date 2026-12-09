package com.sirine.peachy.presentation.day.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.sirine.peachy.core.designsystem.BentoTile
import com.sirine.peachy.core.designsystem.PeachyTheme
import com.sirine.peachy.core.util.formatGrams
import com.sirine.peachy.core.util.formatKcal
import com.sirine.peachy.core.util.formatShort
import com.sirine.peachy.domain.model.Meal

@Composable
fun MealRow(meal: Meal, onClick: () -> Unit, modifier: Modifier = Modifier, showTime: Boolean = true) {
    val colors = PeachyTheme.colors
    BentoTile(
        color = colors.tilePlain,
        modifier = modifier.fillMaxWidth(),
        onClick = onClick,
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (showTime) {
                Text(
                    text = meal.time.formatShort(),
                    style = MaterialTheme.typography.labelLarge,
                    color = colors.inkMuted,
                    modifier = Modifier.padding(end = 12.dp),
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(meal.name, style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(
                    text = "P ${meal.macros.proteinG.formatGrams()} · C ${meal.macros.carbsG.formatGrams()} · F ${meal.macros.fatG.formatGrams()}",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.inkMuted,
                )
            }
            Text(
                text = "${meal.macros.kcal.formatKcal()} kcal",
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.padding(start = 8.dp),
            )
        }
    }
}
