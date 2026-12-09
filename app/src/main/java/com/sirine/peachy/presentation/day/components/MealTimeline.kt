package com.sirine.peachy.presentation.day.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.sirine.peachy.core.designsystem.PeachyTheme
import com.sirine.peachy.core.util.formatHoursMinutes
import com.sirine.peachy.core.util.formatShort
import com.sirine.peachy.domain.model.Meal
import com.sirine.peachy.domain.model.TimelineItem

/**
 * The day as a vertical rail: a dot per meal, and a dashed coral stretch where too much
 * time passed between two meals. Each row draws its own piece of the rail, so the pieces
 * line up into one continuous line.
 */
@Composable
fun MealTimeline(
    items: List<TimelineItem>,
    onMealClick: (Meal) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.fillMaxWidth()) {
        items.forEachIndexed { index, item ->
            val isFirst = index == 0
            val isLast = index == items.lastIndex
            when (item) {
                is TimelineItem.MealItem -> TimelineRow(
                    time = item.meal.time.formatShort(),
                    isFirst = isFirst,
                    isLast = isLast,
                    isGap = false,
                ) {
                    MealRow(meal = item.meal, onClick = { onMealClick(item.meal) }, showTime = false)
                }

                is TimelineItem.GapItem -> TimelineRow(time = null, isFirst = isFirst, isLast = isLast, isGap = true) {
                    GapPill(item)
                }
            }
        }
    }
}

private val DotCenterY = 31.dp

@Composable
private fun TimelineRow(
    time: String?,
    isFirst: Boolean,
    isLast: Boolean,
    isGap: Boolean,
    content: @Composable () -> Unit,
) {
    val colors = PeachyTheme.colors
    val railColor = if (isGap) colors.accent else colors.inkMuted.copy(alpha = 0.35f)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(IntrinsicSize.Min),
    ) {
        Text(
            text = time.orEmpty(),
            style = MaterialTheme.typography.labelMedium,
            color = colors.inkMuted,
            textAlign = TextAlign.End,
            maxLines = 1,
            modifier = Modifier
                .width(58.dp)
                .padding(top = 23.dp),
        )
        Box(
            modifier = Modifier
                .width(26.dp)
                .fillMaxHeight()
                .drawBehind {
                    val x = size.width / 2
                    val dotY = DotCenterY.toPx()
                    val top = if (isFirst && !isGap) dotY else 0f
                    val bottom = if (isLast && !isGap) dotY else size.height
                    drawLine(
                        color = railColor,
                        start = Offset(x, top),
                        end = Offset(x, bottom),
                        strokeWidth = 2.dp.toPx(),
                        cap = StrokeCap.Round,
                        pathEffect = if (isGap) PathEffect.dashPathEffect(floatArrayOf(6.dp.toPx(), 5.dp.toPx())) else null,
                    )
                    if (!isGap) {
                        drawCircle(color = colors.page, radius = 8.dp.toPx(), center = Offset(x, dotY))
                        drawCircle(color = colors.ink, radius = 5.dp.toPx(), center = Offset(x, dotY))
                    }
                },
        )
        Box(
            modifier = Modifier
                .weight(1f)
                .padding(vertical = 5.dp),
        ) {
            content()
        }
    }
}

@Composable
private fun GapPill(gap: TimelineItem.GapItem) {
    val colors = PeachyTheme.colors
    val text = if (gap.isOngoing) {
        "No meal for ${gap.length.formatHoursMinutes()} 🍑"
    } else {
        "${gap.length.formatHoursMinutes()} without food"
    }
    Box(
        modifier = Modifier
            .padding(vertical = 8.dp)
            .drawBehind {
                drawRoundRect(
                    color = colors.accent,
                    style = Stroke(
                        width = 1.5.dp.toPx(),
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(6.dp.toPx(), 4.dp.toPx())),
                    ),
                    cornerRadius = CornerRadius(14.dp.toPx()),
                )
            }
            .padding(horizontal = 14.dp, vertical = 8.dp),
    ) {
        Text(text, style = MaterialTheme.typography.labelLarge)
    }
}
