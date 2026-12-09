package com.sirine.peachy.presentation.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.sirine.peachy.core.designsystem.BentoTile
import com.sirine.peachy.core.designsystem.PeachyTextField
import com.sirine.peachy.core.designsystem.PeachyTheme
import com.sirine.peachy.core.designsystem.SectionLabel
import com.sirine.peachy.domain.usecase.settings.SetGapAlertHoursUseCase

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    onBack: () -> Unit,
    viewModel: SettingsViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val colors = PeachyTheme.colors

    LaunchedEffect(state.targetsSaved) {
        if (state.targetsSaved) {
            snackbarHostState.showSnackbar("Targets saved 🍑")
            viewModel.onSavedMessageShown()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Settings") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = colors.page),
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            SectionLabel("Daily targets")
            if (!state.isLoading) {
                TargetsTile(state = state, onTargetChange = viewModel::onTargetChange, onSave = viewModel::saveTargets)
                SectionLabel("Gap alerts", modifier = Modifier.padding(top = 12.dp))
                GapAlertTile(hours = state.gapAlertHours, onChange = viewModel::changeGapAlertHours)
            }
        }
    }
}

@Composable
private fun TargetsTile(
    state: SettingsUiState,
    onTargetChange: (TargetField, String) -> Unit,
    onSave: () -> Unit,
) {
    val colors = PeachyTheme.colors
    val decimal = KeyboardOptions(keyboardType = KeyboardType.Decimal)
    BentoTile(color = colors.tilePeach, modifier = Modifier.fillMaxWidth()) {
        Text("ENERGY", style = MaterialTheme.typography.labelMedium, color = colors.inkMuted)
        Spacer(Modifier.height(6.dp))
        PeachyTextField(
            value = state.kcal,
            onValueChange = { onTargetChange(TargetField.Kcal, it) },
            suffix = "kcal",
            textStyle = MaterialTheme.typography.headlineSmall,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        )
        Spacer(Modifier.height(10.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            TargetField("Protein", state.protein, { onTargetChange(TargetField.Protein, it) }, decimal, Modifier.weight(1f))
            TargetField("Carbs", state.carbs, { onTargetChange(TargetField.Carbs, it) }, decimal, Modifier.weight(1f))
            TargetField("Fat", state.fat, { onTargetChange(TargetField.Fat, it) }, decimal, Modifier.weight(1f))
        }
        if (state.targetsError) {
            Text(
                text = "Energy must be 1000–8000 kcal and each macro 1–1000 g.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.error,
                modifier = Modifier.padding(top = 8.dp),
            )
        }
        Spacer(Modifier.height(12.dp))
        Button(
            onClick = onSave,
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(containerColor = colors.ink, contentColor = colors.page),
        ) {
            Text("Save targets")
        }
    }
}

@Composable
private fun TargetField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    keyboardOptions: KeyboardOptions,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier) {
        Text(label.uppercase(), style = MaterialTheme.typography.labelMedium, color = PeachyTheme.colors.inkMuted)
        Spacer(Modifier.height(6.dp))
        PeachyTextField(value = value, onValueChange = onValueChange, suffix = "g", keyboardOptions = keyboardOptions)
    }
}

@Composable
private fun GapAlertTile(hours: Int, onChange: (Int) -> Unit) {
    val colors = PeachyTheme.colors
    BentoTile(color = colors.tilePink, modifier = Modifier.fillMaxWidth()) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f)) {
                Text("ALERT ME AFTER", style = MaterialTheme.typography.labelMedium, color = colors.inkMuted)
                Text("$hours hours without food", style = MaterialTheme.typography.titleMedium)
            }
            StepperButton(symbol = "−", enabled = hours > SetGapAlertHoursUseCase.RANGE.first, onClick = { onChange(-1) })
            Spacer(Modifier.size(8.dp))
            StepperButton(symbol = "+", enabled = hours < SetGapAlertHoursUseCase.RANGE.last, onClick = { onChange(+1) })
        }
    }
}

@Composable
private fun StepperButton(symbol: String, enabled: Boolean, onClick: () -> Unit) {
    val colors = PeachyTheme.colors
    Box(
        modifier = Modifier
            .size(44.dp)
            .clip(CircleShape)
            .background(if (enabled) colors.ink else colors.track)
            .clickable(enabled = enabled, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Text(symbol, style = MaterialTheme.typography.titleLarge, color = if (enabled) colors.page else colors.inkMuted)
    }
}
