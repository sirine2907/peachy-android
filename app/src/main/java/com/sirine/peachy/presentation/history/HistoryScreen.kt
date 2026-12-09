package com.sirine.peachy.presentation.history

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.sirine.peachy.core.designsystem.BentoTile
import com.sirine.peachy.core.designsystem.PeachProgressBar
import com.sirine.peachy.core.designsystem.PeachyTheme
import com.sirine.peachy.core.designsystem.SectionLabel
import com.sirine.peachy.core.util.formatGrams
import com.sirine.peachy.core.util.formatKcal
import com.sirine.peachy.domain.model.DaySummary
import com.sirine.peachy.domain.model.HistoryDay
import com.sirine.peachy.domain.model.HistoryOverview
import com.sirine.peachy.domain.model.Macros
import com.sirine.peachy.domain.model.UserSettings
import java.time.LocalDate
import java.time.format.DateTimeFormatter

@Composable
fun HistoryScreen(
    onOpenDay: (LocalDate) -> Unit,
    viewModel: HistoryViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    HistoryContent(state = state, onOpenDay = onOpenDay)
}

@Composable
private fun HistoryContent(state: HistoryUiState, onOpenDay: (LocalDate) -> Unit) {
    val overview = state.overview
    Scaffold { innerPadding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(
                start = 16.dp,
                end = 16.dp,
                top = innerPadding.calculateTopPadding() + 8.dp,
                bottom = innerPadding.calculateBottomPadding() + 24.dp,
            ),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            item {
                Column(modifier = Modifier.padding(start = 4.dp, top = 4.dp, bottom = 4.dp)) {
                    Text("History", style = MaterialTheme.typography.headlineMedium)
                    Text(
                        text = "Every day you logged",
                        style = MaterialTheme.typography.bodyMedium,
                        color = PeachyTheme.colors.inkMuted,
                    )
                }
            }
            if (overview != null) {
                item { WeekTiles(overview) }
                item { SectionLabel("Days", modifier = Modifier.padding(top = 12.dp)) }
                if (overview.days.isEmpty()) {
                    item { EmptyHistoryTile() }
                } else {
                    items(overview.days, key = { it.summary.date.toEpochDay() }) { day ->
                        HistoryDayRow(day = day, onClick = { onOpenDay(day.summary.date) })
                    }
                }
            }
        }
    }
}

@Composable
private fun WeekTiles(overview: HistoryOverview) {
    val colors = PeachyTheme.colors
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(IntrinsicSize.Min),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        BentoTile(
            color = colors.tilePeach,
            modifier = Modifier
                .weight(1.3f)
                .fillMaxHeight(),
        ) {
            Text("7-DAY AVERAGE", style = MaterialTheme.typography.labelMedium, color = colors.inkMuted)
            Text(overview.weekAverageKcal.formatKcal(), style = MaterialTheme.typography.displaySmall)
            Text(
                text = "kcal over ${overview.loggedDaysThisWeek} logged ${if (overview.loggedDaysThisWeek == 1) "day" else "days"}",
                style = MaterialTheme.typography.bodySmall,
                color = colors.inkMuted,
            )
        }
        BentoTile(
            color = colors.tileMint,
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight(),
        ) {
            Text("ON TARGET", style = MaterialTheme.typography.labelMedium, color = colors.inkMuted)
            Text("${overview.daysOnTargetThisWeek} / 7", style = MaterialTheme.typography.displaySmall)
            Text("days this week", style = MaterialTheme.typography.bodySmall, color = colors.inkMuted)
        }
    }
}

private val weekdayShort = DateTimeFormatter.ofPattern("EEE")
private val monthShort = DateTimeFormatter.ofPattern("MMM")

@Composable
private fun HistoryDayRow(day: HistoryDay, onClick: () -> Unit) {
    val colors = PeachyTheme.colors
    val summary = day.summary
    val totals = summary.totals
    BentoTile(
        color = colors.tilePlain,
        modifier = Modifier.fillMaxWidth(),
        onClick = onClick,
        contentPadding = PaddingValues(12.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            // A little calendar chip: mint when the target was reached.
            Column(
                modifier = Modifier
                    .size(width = 58.dp, height = 64.dp)
                    .clip(MaterialTheme.shapes.medium)
                    .background(if (day.reachedTarget) colors.tileMint else colors.tilePeach),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {
                Text(summary.date.format(weekdayShort).uppercase(), style = MaterialTheme.typography.labelSmall)
                Text(summary.date.dayOfMonth.toString(), style = MaterialTheme.typography.titleLarge)
                Text(summary.date.format(monthShort), style = MaterialTheme.typography.labelSmall, color = colors.inkMuted)
            }
            Spacer(Modifier.size(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.Bottom) {
                    Text(totals.kcal.formatKcal(), style = MaterialTheme.typography.titleMedium)
                    Text(
                        text = " / ${day.targets.kcal.formatKcal()} kcal",
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.inkMuted,
                        modifier = Modifier.padding(bottom = 2.dp),
                    )
                    Spacer(Modifier.weight(1f))
                    if (day.reachedTarget) Text("🍑", style = MaterialTheme.typography.titleMedium)
                }
                PeachProgressBar(
                    progress = day.progress,
                    height = 6.dp,
                    color = if (day.reachedTarget) colors.ink else colors.accent,
                    modifier = Modifier.padding(vertical = 6.dp),
                )
                Text(
                    text = "${summary.mealCount} ${if (summary.mealCount == 1) "meal" else "meals"} · " +
                        "P ${totals.proteinG.formatGrams()} · C ${totals.carbsG.formatGrams()} · F ${totals.fatG.formatGrams()}",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.inkMuted,
                )
            }
        }
    }
}

@Composable
private fun EmptyHistoryTile() {
    BentoTile(color = PeachyTheme.colors.tilePlain, modifier = Modifier.fillMaxWidth()) {
        Text("No days yet", style = MaterialTheme.typography.titleMedium)
        Box(Modifier.padding(top = 2.dp)) {
            Text(
                text = "Log a meal and the day shows up here.",
                style = MaterialTheme.typography.bodyMedium,
                color = PeachyTheme.colors.inkMuted,
            )
        }
    }
}

@Preview(showBackground = true, heightDp = 760)
@Composable
private fun HistoryPreview() {
    val today = LocalDate.of(2026, 12, 9)
    val targets = UserSettings.DefaultTargets
    val days = listOf(
        HistoryDay(DaySummary(today, Macros(1840, 92.0, 210.0, 61.0), 3), targets),
        HistoryDay(DaySummary(today.minusDays(1), Macros(2910, 131.0, 340.0, 99.0), 5), targets),
        HistoryDay(DaySummary(today.minusDays(2), Macros(2420, 101.0, 300.0, 80.0), 4), targets),
    )
    PeachyTheme {
        HistoryContent(
            state = HistoryUiState(
                isLoading = false,
                overview = HistoryOverview(days, weekAverageKcal = 2390, loggedDaysThisWeek = 3, daysOnTargetThisWeek = 1),
            ),
            onOpenDay = {},
        )
    }
}
