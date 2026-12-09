package com.sirine.peachy.presentation.meal

import android.text.format.DateFormat
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.sirine.peachy.core.designsystem.BentoTile
import com.sirine.peachy.core.designsystem.PeachyTextField
import com.sirine.peachy.core.designsystem.PeachyTheme
import com.sirine.peachy.core.util.formatShort
import java.time.LocalDate
import java.time.LocalTime

@Composable
fun MealEditorScreen(
    onClose: () -> Unit,
    viewModel: MealEditorViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    // Navigation is a one-off effect driven by state, the way a BlocListener reacts to a status.
    LaunchedEffect(state.isFinished) {
        if (state.isFinished) onClose()
    }

    MealEditorContent(
        state = state,
        onFieldChange = viewModel::onFieldChange,
        onModeChange = viewModel::onModeChange,
        onPasteTextChange = viewModel::onPasteTextChange,
        onReadPaste = viewModel::readPastedText,
        onTimeChange = viewModel::onTimeChange,
        onSave = viewModel::save,
        onDelete = viewModel::delete,
        onBack = onClose,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun MealEditorContent(
    state: MealEditorUiState,
    onFieldChange: (MealField, String) -> Unit,
    onModeChange: (EditorMode) -> Unit,
    onPasteTextChange: (String) -> Unit,
    onReadPaste: () -> Unit,
    onTimeChange: (LocalTime) -> Unit,
    onSave: () -> Unit,
    onDelete: () -> Unit,
    onBack: () -> Unit,
) {
    val colors = PeachyTheme.colors
    // UI-only state lives in the composable; rememberSaveable keeps it across rotation.
    var showTimePicker by rememberSaveable { mutableStateOf(false) }
    var showDeleteDialog by rememberSaveable { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (state.isEditing) "Edit meal" else "New meal") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    if (state.isEditing) {
                        IconButton(onClick = { showDeleteDialog = true }) {
                            Icon(Icons.Rounded.Delete, contentDescription = "Delete meal")
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = colors.page),
            )
        },
        bottomBar = {
            val isPasting = state.mode == EditorMode.Paste
            Button(
                onClick = if (isPasting) onReadPaste else onSave,
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .imePadding()
                    .padding(16.dp)
                    .height(56.dp),
                colors = ButtonDefaults.buttonColors(containerColor = colors.ink, contentColor = colors.page),
            ) {
                Text(if (isPasting) "Read the numbers" else "Save meal")
            }
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            if (!state.isEditing) {
                ModeSwitch(mode = state.mode, onModeChange = onModeChange)
            }
            if (state.mode == EditorMode.Paste) {
                PasteTile(text = state.pasteText, result = state.pasteResult, onTextChange = onPasteTextChange)
            } else {
                if (state.pasteResult == PasteResult.Filled) {
                    FilledFromPasteHint()
                }
                MealFields(state = state, onFieldChange = onFieldChange)

                BentoTile(
                    color = colors.tileLilac,
                    modifier = Modifier.fillMaxWidth(),
                    onClick = { showTimePicker = true },
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("TIME", style = MaterialTheme.typography.labelMedium, color = colors.inkMuted)
                            Text(state.time.formatShort(), style = MaterialTheme.typography.titleLarge)
                        }
                        Text(state.date.formatShort(), style = MaterialTheme.typography.bodyMedium, color = colors.inkMuted)
                    }
                }
            }
        }
    }

    if (showTimePicker) {
        MealTimePickerDialog(
            initialTime = state.time,
            onConfirm = { time ->
                onTimeChange(time)
                showTimePicker = false
            },
            onDismiss = { showTimePicker = false },
        )
    }

    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text("Delete this meal?") },
            text = { Text("It will disappear from the day and its totals.") },
            confirmButton = {
                TextButton(onClick = {
                    showDeleteDialog = false
                    onDelete()
                }) { Text("Delete") }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) { Text("Keep it") }
            },
        )
    }
}

/** Name + kcal in the big peach tile, then one small tile per macro. */
@Composable
internal fun MealFields(
    state: MealEditorUiState,
    onFieldChange: (MealField, String) -> Unit,
) {
    val colors = PeachyTheme.colors
    val numberKeyboard = KeyboardOptions(keyboardType = KeyboardType.Number)

    BentoTile(color = colors.tilePeach, modifier = Modifier.fillMaxWidth()) {
        Text("WHAT DID YOU EAT?", style = MaterialTheme.typography.labelMedium, color = colors.inkMuted)
        Spacer(Modifier.height(6.dp))
        PeachyTextField(
            value = state.name,
            onValueChange = { onFieldChange(MealField.Name, it) },
            placeholder = "Oats bowl",
            errorText = if (MealField.Name in state.errors) "Give it a name" else null,
            keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
        )
        Spacer(Modifier.height(10.dp))
        Text("ENERGY", style = MaterialTheme.typography.labelMedium, color = colors.inkMuted)
        Spacer(Modifier.height(6.dp))
        PeachyTextField(
            value = state.kcal,
            onValueChange = { onFieldChange(MealField.Kcal, it) },
            placeholder = "0",
            suffix = "kcal",
            textStyle = MaterialTheme.typography.headlineSmall,
            errorText = if (MealField.Kcal in state.errors) "A number from 1 to 5000" else null,
            keyboardOptions = numberKeyboard,
        )
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(IntrinsicSize.Min),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        MacroField("Protein", state.protein, MealField.Protein, colors.tilePink, state.errors, onFieldChange, Modifier.weight(1f))
        MacroField("Carbs", state.carbs, MealField.Carbs, colors.tileButter, state.errors, onFieldChange, Modifier.weight(1f))
        MacroField("Fat", state.fat, MealField.Fat, colors.tileMint, state.errors, onFieldChange, Modifier.weight(1f))
    }
}

@Composable
private fun MacroField(
    label: String,
    value: String,
    field: MealField,
    color: Color,
    errors: Set<MealField>,
    onFieldChange: (MealField, String) -> Unit,
    modifier: Modifier = Modifier,
) {
    BentoTile(color = color, modifier = modifier.fillMaxHeight(), contentPadding = PaddingValues(12.dp)) {
        Text(label.uppercase(), style = MaterialTheme.typography.labelMedium, color = PeachyTheme.colors.inkMuted)
        Spacer(Modifier.height(6.dp))
        PeachyTextField(
            value = value,
            onValueChange = { onFieldChange(field, it) },
            placeholder = "0",
            suffix = "g",
            errorText = if (field in errors) "0–500" else null,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ModeSwitch(mode: EditorMode, onModeChange: (EditorMode) -> Unit) {
    val colors = PeachyTheme.colors
    val options = listOf(EditorMode.Type to "Type it", EditorMode.Paste to "Paste")
    SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
        options.forEachIndexed { index, (option, label) ->
            SegmentedButton(
                selected = mode == option,
                onClick = { onModeChange(option) },
                shape = SegmentedButtonDefaults.itemShape(index = index, count = options.size),
                colors = SegmentedButtonDefaults.colors(
                    activeContainerColor = colors.ink,
                    activeContentColor = colors.page,
                    activeBorderColor = colors.ink,
                    inactiveContainerColor = colors.tilePlain,
                    inactiveContentColor = colors.ink,
                    inactiveBorderColor = colors.track,
                ),
            ) {
                Text(label)
            }
        }
    }
}

@Composable
private fun PasteTile(text: String, result: PasteResult?, onTextChange: (String) -> Unit) {
    val colors = PeachyTheme.colors
    BentoTile(color = colors.tileButter, modifier = Modifier.fillMaxWidth()) {
        Text("PASTE AN ESTIMATE", style = MaterialTheme.typography.labelMedium, color = colors.inkMuted)
        Text(
            text = "From Claude, a note or a label. Peachy picks out the kcal, protein, carbs and fat.",
            style = MaterialTheme.typography.bodyMedium,
            color = colors.inkMuted,
            modifier = Modifier.padding(top = 4.dp, bottom = 10.dp),
        )
        PeachyTextField(
            value = text,
            onValueChange = onTextChange,
            placeholder = "Oats bowl: 650 kcal, 25g protein, 90g carbs, 18g fat",
            singleLine = false,
            minLines = 6,
            errorText = if (result == PasteResult.NothingFound) {
                "No numbers found. Try something like “650 kcal, 25g protein”."
            } else {
                null
            },
        )
    }
}

@Composable
private fun FilledFromPasteHint() {
    BentoTile(
        color = PeachyTheme.colors.tileMint,
        modifier = Modifier.fillMaxWidth(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
    ) {
        Text(
            text = "✨ Filled in from your paste. Check the numbers, then save.",
            style = MaterialTheme.typography.labelLarge,
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun MealTimePickerDialog(
    initialTime: LocalTime,
    onConfirm: (LocalTime) -> Unit,
    onDismiss: () -> Unit,
) {
    val context = LocalContext.current
    val pickerState = rememberTimePickerState(
        initialHour = initialTime.hour,
        initialMinute = initialTime.minute,
        is24Hour = remember { DateFormat.is24HourFormat(context) },
    )
    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            TextButton(onClick = { onConfirm(LocalTime.of(pickerState.hour, pickerState.minute)) }) { Text("OK") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        },
        text = { TimePicker(state = pickerState) },
    )
}

@Preview(showBackground = true)
@Composable
private fun MealEditorPreview() {
    PeachyTheme {
        MealEditorContent(
            state = MealEditorUiState(
                name = "Oats bowl",
                kcal = "650",
                protein = "25",
                carbs = "90",
                fat = "18",
                date = LocalDate.of(2026, 12, 9),
                time = LocalTime.of(8, 10),
                errors = setOf(MealField.Fat),
            ),
            onFieldChange = { _, _ -> },
            onModeChange = {},
            onPasteTextChange = {},
            onReadPaste = {},
            onTimeChange = {},
            onSave = {},
            onDelete = {},
            onBack = {},
        )
    }
}
