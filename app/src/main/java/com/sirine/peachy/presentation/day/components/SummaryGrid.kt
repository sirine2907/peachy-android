package com.sirine.peachy.presentation.day.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.sirine.peachy.core.designsystem.BentoTile
import com.sirine.peachy.core.designsystem.PeachProgressBar
import com.sirine.peachy.core.designsystem.PeachyTheme
import com.sirine.peachy.core.util.formatGrams
import com.sirine.peachy.core.util.formatKcal
import com.sirine.peachy.core.util.formatShort
import com.sirine.peachy.domain.model.DayOverview
import com.sirine.peachy.domain.model.Meal

/**
 * The bento block at the top of a day:
 *
 *   ┌──────────┬───────┐
 *   │  kcal    │protein│
 *   │          ├───────┤
 *   │          │ carbs │
 *   ├──────────┼───────┤
 *   │   fat    │ meals │
 *   └──────────┴───────┘
 */
@Composable
fun SummaryGrid(overview: DayOverview, modifier: Modifier = Modifier) {
    val colors = PeachyTheme.colors
    val totals = overview.totals
    val targets = overview.targets
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(IntrinsicSize.Min),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            KcalTile(
                overview = overview,
                modifier = Modifier
                    .weight(1.25f)
                    .fillMaxHeight(),
            )
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight(),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                MacroTile("Protein", totals.proteinG, targets.proteinG, colors.tilePink, Modifier.weight(1f))
                MacroTile("Carbs", totals.carbsG, targets.carbsG, colors.tileButter, Modifier.weight(1f))
            }
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(IntrinsicSize.Min),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            MacroTile(
                "Fat",
                totals.fatG,
                targets.fatG,
                colors.tileMint,
                Modifier
                    .weight(1f)
                    .fillMaxHeight(),
            )
            MealCountTile(
                meals = overview.meals,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight(),
            )
        }
    }
}

@Composable
private fun KcalTile(overview: DayOverview, modifier: Modifier = Modifier) {
    val colors = PeachyTheme.colors
    val target = overview.targets.kcal
    BentoTile(color = colors.tilePeach, modifier = modifier, contentPadding = PaddingValues(18.dp)) {
        Text("EATEN", style = MaterialTheme.typography.labelMedium, color = colors.inkMuted)
        Text(
            text = overview.totals.kcal.formatKcal(),
            style = MaterialTheme.typography.displayMedium,
            maxLines = 1,
            modifier = Modifier.padding(top = 4.dp),
        )
        Text("of ${target.formatKcal()} kcal", style = MaterialTheme.typography.bodyMedium, color = colors.inkMuted)
        Spacer(Modifier.weight(1f))
        Spacer(Modifier.height(16.dp))
        PeachProgressBar(
            progress = if (target > 0) overview.totals.kcal.toFloat() / target else 0f,
            height = 10.dp,
        )
        Text(
            text = if (overview.targetReached) "Target reached ✨" else "${overview.remaining.kcal.formatKcal()} kcal to go 🍑",
            style = MaterialTheme.typography.labelLarge,
            modifier = Modifier.padding(top = 8.dp),
        )
    }
}

@Composable
private fun MacroTile(label: String, eaten: Double, target: Double, color: Color, modifier: Modifier = Modifier) {
    val colors = PeachyTheme.colors
    val left = (target - eaten).coerceAtLeast(0.0)
    BentoTile(color = color, modifier = modifier.fillMaxWidth(), contentPadding = PaddingValues(14.dp)) {
        Text(label.uppercase(), style = MaterialTheme.typography.labelMedium, color = colors.inkMuted)
        Row(verticalAlignment = Alignment.Bottom) {
            Text(eaten.formatGrams(), style = MaterialTheme.typography.titleLarge)
            Text(
                text = " / ${target.formatGrams()} g",
                style = MaterialTheme.typography.bodySmall,
                color = colors.inkMuted,
                modifier = Modifier.padding(bottom = 4.dp),
            )
        }
        Spacer(Modifier.weight(1f))
        PeachProgressBar(
            progress = if (target > 0) (eaten / target).toFloat() else 0f,
            height = 6.dp,
            modifier = Modifier.padding(top = 6.dp),
        )
        Text(
            text = if (left == 0.0) "done ✓" else "${left.formatGrams()} g to go",
            style = MaterialTheme.typography.bodySmall,
            color = colors.inkMuted,
            modifier = Modifier.padding(top = 4.dp),
        )
    }
}

@Composable
private fun MealCountTile(meals: List<Meal>, modifier: Modifier = Modifier) {
    val colors = PeachyTheme.colors
    BentoTile(color = colors.tileLilac, modifier = modifier, contentPadding = PaddingValues(14.dp)) {
        Text("MEALS", style = MaterialTheme.typography.labelMedium, color = colors.inkMuted)
        Text(meals.size.toString(), style = MaterialTheme.typography.headlineMedium)
        Spacer(Modifier.weight(1f))
        Text(
            text = meals.lastOrNull()?.let { "last at ${it.time.formatShort()}" } ?: "none yet",
            style = MaterialTheme.typography.bodySmall,
            color = colors.inkMuted,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}
