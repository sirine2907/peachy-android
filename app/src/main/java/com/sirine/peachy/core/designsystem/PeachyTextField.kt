package com.sirine.peachy.core.designsystem

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle

/** A text field that sits inside a coloured tile: white fill, no border until focused. */
@Composable
fun PeachyTextField(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    placeholder: String? = null,
    suffix: String? = null,
    errorText: String? = null,
    textStyle: TextStyle = MaterialTheme.typography.bodyLarge,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    singleLine: Boolean = true,
    minLines: Int = 1,
) {
    val colors = PeachyTheme.colors
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier.fillMaxWidth(),
        textStyle = textStyle,
        placeholder = placeholder?.let { { Text(it, style = textStyle) } },
        suffix = suffix?.let { { Text(it, style = MaterialTheme.typography.bodyMedium) } },
        supportingText = errorText?.let { { Text(it) } },
        isError = errorText != null,
        singleLine = singleLine,
        minLines = minLines,
        keyboardOptions = keyboardOptions,
        shape = MaterialTheme.shapes.medium,
        colors = OutlinedTextFieldDefaults.colors(
            focusedContainerColor = colors.tilePlain,
            unfocusedContainerColor = colors.tilePlain.copy(alpha = 0.75f),
            errorContainerColor = colors.tilePlain,
            focusedBorderColor = colors.ink,
            unfocusedBorderColor = Color.Transparent,
            cursorColor = colors.ink,
            focusedTextColor = colors.ink,
            unfocusedTextColor = colors.ink,
            unfocusedPlaceholderColor = colors.inkMuted,
            focusedPlaceholderColor = colors.inkMuted,
        ),
    )
}
