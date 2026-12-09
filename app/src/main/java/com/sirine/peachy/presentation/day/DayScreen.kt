package com.sirine.peachy.presentation.day

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.sirine.peachy.core.designsystem.BentoTile
import com.sirine.peachy.core.designsystem.PeachyTheme
import com.sirine.peachy.core.designsystem.SectionLabel
import com.sirine.peachy.domain.model.DayOverview
import com.sirine.peachy.domain.model.Macros
import com.sirine.peachy.domain.model.Meal
import com.sirine.peachy.domain.model.UserSettings
import com.sirine.peachy.domain.usecase.meal.BuildTimelineUseCase
import com.sirine.peachy.presentation.day.components.CelebrationDialog
import com.sirine.peachy.presentation.day.components.DayHeader
import com.sirine.peachy.presentation.day.components.GapAlertBanner
import com.sirine.peachy.presentation.day.components.MealTimeline
import com.sirine.peachy.presentation.day.components.SummaryGrid
import java.time.LocalDate
import java.time.LocalTime

/**
 * Stateful wrapper: gets the ViewModel from Hilt and collects its state.
 * `collectAsStateWithLifecycle` is the BlocBuilder here: it recomposes on every new state
 * and stops collecting while the app is in the background.
 */
@Composable
fun DayScreen(
    onAddMeal: (LocalDate) -> Unit,
    onEditMeal: (Meal) -> Unit,
    onOpenSettings: (() -> Unit)? = null,
    onBack: (() -> Unit)? = null,
    viewModel: DayViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    DayContent(
        state = state,
        onAddMeal = onAddMeal,
        onEditMeal = onEditMeal,
        onOpenSettings = onOpenSettings,
        onBack = onBack,
        onCelebrationShown = viewModel::onCelebrationShown,
    )
}

/** Stateless: everything comes in as parameters, which is what makes it previewable. */
@Composable
private fun DayContent(
    state: DayUiState,
    onAddMeal: (LocalDate) -> Unit,
    onEditMeal: (Meal) -> Unit,
    onOpenSettings: (() -> Unit)?,
    onBack: (() -> Unit)?,
    onCelebrationShown: () -> Unit,
) {
    val overview = state.overview
    if (overview != null && state.showCelebration) {
        CelebrationDialog(kcal = overview.totals.kcal, onDismiss = onCelebrationShown)
    }
    val colors = PeachyTheme.colors
    Scaffold(
        floatingActionButton = {
            if (overview != null) {
                ExtendedFloatingActionButton(
                    onClick = { onAddMeal(overview.date) },
                    icon = { Icon(Icons.Rounded.Add, contentDescription = null) },
                    text = { Text("Add meal") },
                    containerColor = colors.ink,
                    contentColor = colors.page,
                    shape = RoundedCornerShape(20.dp),
                )
            }
        },
    ) { innerPadding ->
        if (overview == null) {
            Box(Modifier.fillMaxSize())
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(
                    start = 16.dp,
                    end = 16.dp,
                    top = innerPadding.calculateTopPadding() + 8.dp,
                    bottom = innerPadding.calculateBottomPadding() + 96.dp,
                ),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                item {
                    DayHeader(
                        date = overview.date,
                        isToday = state.isToday,
                        onBack = onBack,
                        onOpenSettings = onOpenSettings,
                    )
                }
                state.ongoingGap?.let { gap ->
                    item { GapAlertBanner(gap) }
                }
                item { SummaryGrid(overview) }
                item { SectionLabel("Timeline", modifier = Modifier.padding(top = 12.dp)) }
                if (overview.meals.isEmpty()) {
                    item { EmptyMealsTile() }
                } else {
                    item { MealTimeline(items = state.timeline, onMealClick = onEditMeal) }
                }
            }
        }
    }
}

@Composable
private fun EmptyMealsTile() {
    BentoTile(color = PeachyTheme.colors.tilePlain, modifier = Modifier.fillMaxWidth()) {
        Text("Nothing logged yet", style = MaterialTheme.typography.titleMedium)
        Text(
            text = "Tap “Add meal” to log what you ate.",
            style = MaterialTheme.typography.bodyMedium,
            color = PeachyTheme.colors.inkMuted,
        )
    }
}

@Preview(showBackground = true, heightDp = 800)
@Composable
private fun DayContentPreview() {
    val today = LocalDate.of(2026, 12, 9)
    val meals = listOf(
        Meal(1, "Oats bowl", Macros(650, 25.0, 90.0, 18.0), today, LocalTime.of(8, 10)),
        Meal(2, "Rice & chicken", Macros(820, 48.0, 105.0, 20.0), today, LocalTime.of(12, 40)),
        Meal(3, "Banana shake", Macros(370, 19.0, 15.0, 23.0), today, LocalTime.of(16, 50)),
    )
    PeachyTheme {
        DayContent(
            state = DayUiState(
                isLoading = false,
                overview = DayOverview(today, meals, UserSettings.DefaultTargets),
                timeline = BuildTimelineUseCase()(meals, today, today.atTime(21, 30), gapAlertHours = 4),
            ),
            onAddMeal = {},
            onEditMeal = {},
            onOpenSettings = {},
            onBack = null,
            onCelebrationShown = {},
        )
    }
}
