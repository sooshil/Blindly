package com.sukajee.blindly.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.sukajee.blindly.core.measurement.InsideMountCalculator
import com.sukajee.blindly.core.measurement.MeasurementValidator
import com.sukajee.blindly.core.measurement.MeasurementValue
import com.sukajee.blindly.core.measurement.WindowMeasurement
import com.sukajee.blindly.core.model.BlindWindow
import com.sukajee.blindly.core.model.Room
import com.sukajee.blindly.ui.components.AppScaffold
import com.sukajee.blindly.ui.components.ConfirmDeleteDialog

@Composable
fun MeasurementScreen(
    window: BlindWindow,
    room: Room,
    onBack: () -> Unit,
    onSaveMeasurement: (WindowMeasurement) -> Unit,
    onClearMeasurement: () -> Unit
) {
    var topWidth by remember { mutableStateOf(window.measurement.topWidth) }
    var middleWidth by remember { mutableStateOf(window.measurement.middleWidth) }
    var bottomWidth by remember { mutableStateOf(window.measurement.bottomWidth) }

    var leftHeight by remember { mutableStateOf(window.measurement.leftHeight) }
    var centerHeight by remember { mutableStateOf(window.measurement.centerHeight) }
    var rightHeight by remember { mutableStateOf(window.measurement.rightHeight) }

    var showClearConfirmDialog by remember { mutableStateOf(false) }

    var depth by remember { mutableStateOf(window.measurement.depth) }

    val measurement = WindowMeasurement(
        topWidth = topWidth,
        middleWidth = middleWidth,
        bottomWidth = bottomWidth,
        leftHeight = leftHeight,
        centerHeight = centerHeight,
        rightHeight = rightHeight,
        depth = depth
    )

    val suggestion = InsideMountCalculator.calculate(measurement)
    val warnings = MeasurementValidator.validateInsideMount(measurement)

    AppScaffold(
        title = window.label,
        subtitle = "${room.name} • Inside Mount",
        onBack = onBack
    ) {
        MeasurementGroupCard(title = "Width") {
            MeasurementInput(
                label = "Top Width",
                value = topWidth,
                onValueChange = { topWidth = it }
            )

            MeasurementInput(
                label = "Middle Width",
                value = middleWidth,
                onValueChange = { middleWidth = it }
            )

            MeasurementInput(
                label = "Bottom Width",
                value = bottomWidth,
                onValueChange = { bottomWidth = it }
            )
        }

        MeasurementGroupCard(title = "Height") {
            MeasurementInput(
                label = "Left Height",
                value = leftHeight,
                onValueChange = { leftHeight = it }
            )

            MeasurementInput(
                label = "Center Height",
                value = centerHeight,
                onValueChange = { centerHeight = it }
            )

            MeasurementInput(
                label = "Right Height",
                value = rightHeight,
                onValueChange = { rightHeight = it }
            )
        }

        MeasurementGroupCard(title = "Depth") {
            MeasurementInput(
                label = "Window Depth",
                value = depth,
                onValueChange = { depth = it }
            )
        }

        SuggestionCard(
            suggestedWidth = suggestion.suggestedWidth,
            suggestedHeight = suggestion.suggestedHeight
        )

        WarningCard(warnings = warnings)

        Button(
            modifier = Modifier.fillMaxWidth(),
            onClick = {
                onSaveMeasurement(measurement)
            }
        ) {
            Text("Save Measurement")
        }

        OutlinedButton(
            modifier = Modifier.fillMaxWidth(),
            enabled = window.measurement != WindowMeasurement(),
            onClick = {
                showClearConfirmDialog = true
            }
        ) {
            Text("Clear Measurement")
        }

        Spacer(modifier = Modifier.height(24.dp))
    }

    if (showClearConfirmDialog) {
        ConfirmDeleteDialog(
            title = "Clear Measurement?",
            message = "This will remove all saved measurements for ${window.label}. This cannot be undone.",
            onDismiss = {
                showClearConfirmDialog = false
            },
            onConfirm = {
                showClearConfirmDialog = false
                onClearMeasurement()
            }
        )
    }
}

@Composable
private fun MeasurementGroupCard(
    title: String,
    content: @Composable ColumnScope.() -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.SemiBold
            )

            content()
        }
    }
}

@Composable
private fun MeasurementInput(
    label: String,
    value: MeasurementValue?,
    onValueChange: (MeasurementValue?) -> Unit
) {
    var wholeText by remember(value) {
        mutableStateOf(value?.wholeInches?.toString().orEmpty())
    }

    var selectedFraction by remember(value) {
        mutableIntStateOf(value?.fractionSixteenths ?: 0)
    }

    fun updateValue(newWholeText: String = wholeText, newFraction: Int = selectedFraction) {
        val whole = newWholeText.toIntOrNull()

        if (whole == null && newFraction == 0) {
            onValueChange(null)
            return
        }

        onValueChange(
            MeasurementValue.fromWholeAndFraction(
                wholeInches = whole ?: 0,
                fractionSixteenths = newFraction
            )
        )
    }

    Column(
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                modifier = Modifier.weight(1f),
                value = wholeText,
                onValueChange = { newValue ->
                    val filtered = newValue.filter { it.isDigit() }
                    wholeText = filtered
                    updateValue(newWholeText = filtered)
                },
                label = { Text("Inches") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Number
                )
            )

            FractionDropdown(
                selectedFraction = selectedFraction,
                onFractionSelected = { fraction ->
                    selectedFraction = fraction
                    updateValue(newFraction = fraction)
                }
            )
        }

        if (value != null) {
            Text(
                text = "Value: ${value.displayText()}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun FractionDropdown(
    selectedFraction: Int,
    onFractionSelected: (Int) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }

    val fractions = listOf(
        0, 1, 2, 3, 4, 5, 6, 7,
        8, 9, 10, 11, 12, 13, 14, 15
    )

    val selectedLabel = MeasurementValue.formatFraction(selectedFraction) ?: "0"

    Box {
        Button(
            onClick = { expanded = true }
        ) {
            Text(selectedLabel)
        }

        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {
            fractions.forEach { fraction ->
                val label = MeasurementValue.formatFraction(fraction) ?: "0"

                DropdownMenuItem(
                    text = { Text(label) },
                    onClick = {
                        onFractionSelected(fraction)
                        expanded = false
                    }
                )
            }
        }
    }
}

@Composable
private fun SuggestionCard(
    suggestedWidth: MeasurementValue?,
    suggestedHeight: MeasurementValue?
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = "Suggested Inside-Mount Size",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.SemiBold
            )

            Text(
                text = "Width: ${suggestedWidth?.displayText() ?: "Not enough data"}"
            )

            Text(
                text = "Height: ${suggestedHeight?.displayText() ?: "Not enough data"}"
            )

            Text(
                text = "Some vendors ask for exact opening size and make their own deductions. Confirm before ordering.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun WarningCard(
    warnings: List<String>
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = if (warnings.isEmpty()) {
                MaterialTheme.colorScheme.secondaryContainer
            } else {
                MaterialTheme.colorScheme.errorContainer
            }
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = if (warnings.isEmpty()) "Looks Good" else "Warnings",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.SemiBold
            )

            if (warnings.isEmpty()) {
                AssistChip(
                    onClick = {},
                    label = { Text("Ready for review") }
                )
            } else {
                warnings.forEach { warning ->
                    Text(text = "• $warning")
                }
            }
        }
    }
}
