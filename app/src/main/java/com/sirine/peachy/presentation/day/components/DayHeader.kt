package com.sirine.peachy.presentation.day.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.sirine.peachy.R
import com.sirine.peachy.core.designsystem.PeachyTheme
import com.sirine.peachy.core.util.formatDayMonth
import com.sirine.peachy.core.util.formatDayMonthYear
import com.sirine.peachy.core.util.formatWeekday
import java.time.LocalDate

@Composable
fun DayHeader(
    date: LocalDate,
    isToday: Boolean,
    onBack: (() -> Unit)?,
    onOpenSettings: (() -> Unit)?,
    modifier: Modifier = Modifier,
) {
    Row(modifier = modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        if (onBack != null) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
            }
        } else {
            Image(
                painter = painterResource(R.drawable.ic_peach),
                contentDescription = null,
                modifier = Modifier.size(36.dp),
            )
        }
        Spacer(Modifier.size(10.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = if (isToday) "Today" else date.formatWeekday(),
                style = MaterialTheme.typography.headlineMedium,
            )
            Text(
                text = if (isToday) "${date.formatWeekday()} ${date.formatDayMonth()}" else date.formatDayMonthYear(),
                style = MaterialTheme.typography.bodyMedium,
                color = PeachyTheme.colors.inkMuted,
            )
        }
        if (onOpenSettings != null) {
            IconButton(onClick = onOpenSettings) {
                Icon(Icons.Rounded.Settings, contentDescription = "Settings")
            }
        }
    }
}
