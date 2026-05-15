package com.sukajee.blindly.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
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
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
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
    var topWidthSixteenths by rememberSaveable(window.id) {
        mutableStateOf(window.measurement.topWidth?.totalSixteenths)
    }
    var middleWidthSixteenths by rememberSaveable(window.id) {
        mutableStateOf(window.measurement.middleWidth?.totalSixteenths)
    }
    var bottomWidthSixteenths by rememberSaveable(window.id) {
        mutableStateOf(window.measurement.bottomWidth?.totalSixteenths)
    }

    var leftHeightSixteenths by rememberSaveable(window.id) {
        mutableStateOf(window.measurement.leftHeight?.totalSixteenths)
    }
    var centerHeightSixteenths by rememberSaveable(window.id) {
        mutableStateOf(window.measurement.centerHeight?.totalSixteenths)
    }
    var rightHeightSixteenths by rememberSaveable(window.id) {
        mutableStateOf(window.measurement.rightHeight?.totalSixteenths)
    }

    var showClearConfirmDialog by rememberSaveable(window.id) { mutableStateOf(false) }

    var depthSixteenths by rememberSaveable(window.id) {
        mutableStateOf(window.measurement.depth?.totalSixteenths)
    }

    val topWidth = topWidthSixteenths?.let(::MeasurementValue)
    val middleWidth = middleWidthSixteenths?.let(::MeasurementValue)
    val bottomWidth = bottomWidthSixteenths?.let(::MeasurementValue)
    val leftHeight = leftHeightSixteenths?.let(::MeasurementValue)
    val centerHeight = centerHeightSixteenths?.let(::MeasurementValue)
    val rightHeight = rightHeightSixteenths?.let(::MeasurementValue)
    val depth = depthSixteenths?.let(::MeasurementValue)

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
    val hasCurrentMeasurement = measurement != WindowMeasurement()
    val hasSavedMeasurement = window.measurement != WindowMeasurement()

    fun clearDraftMeasurement() {
        topWidthSixteenths = null
        middleWidthSixteenths = null
        bottomWidthSixteenths = null
        leftHeightSixteenths = null
        centerHeightSixteenths = null
        rightHeightSixteenths = null
        depthSixteenths = null
    }

    AppScaffold(
        title = window.label,
        subtitle = "${room.name} • Inside Mount",
        onBack = onBack
    ) {
        MeasurementOverviewCard(
            suggestedWidth = suggestion.suggestedWidth,
            suggestedHeight = suggestion.suggestedHeight,
            warnings = warnings,
            hasCurrentMeasurement = hasCurrentMeasurement
        )

        MeasurementGroupCard(title = "Width") {
            MeasurementInput(
                label = "Top Width",
                value = topWidth,
                onValueChange = { topWidthSixteenths = it?.totalSixteenths }
            )

            MeasurementInput(
                label = "Middle Width",
                value = middleWidth,
                onValueChange = { middleWidthSixteenths = it?.totalSixteenths }
            )

            MeasurementInput(
                label = "Bottom Width",
                value = bottomWidth,
                onValueChange = { bottomWidthSixteenths = it?.totalSixteenths }
            )
        }

        MeasurementGroupCard(title = "Height") {
            MeasurementInput(
                label = "Left Height",
                value = leftHeight,
                onValueChange = { leftHeightSixteenths = it?.totalSixteenths }
            )

            MeasurementInput(
                label = "Center Height",
                value = centerHeight,
                onValueChange = { centerHeightSixteenths = it?.totalSixteenths }
            )

            MeasurementInput(
                label = "Right Height",
                value = rightHeight,
                onValueChange = { rightHeightSixteenths = it?.totalSixteenths }
            )
        }

        MeasurementGroupCard(title = "Depth") {
            MeasurementInput(
                label = "Window Depth",
                value = depth,
                onValueChange = { depthSixteenths = it?.totalSixteenths }
            )
        }

        WarningCard(
            warnings = warnings,
            hasCurrentMeasurement = hasCurrentMeasurement
        )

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
            enabled = hasCurrentMeasurement,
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
            message = "This will remove the current measurements for ${window.label}.",
            confirmText = "Clear",
            onDismiss = {
                showClearConfirmDialog = false
            },
            onConfirm = {
                showClearConfirmDialog = false
                clearDraftMeasurement()

                if (hasSavedMeasurement) {
                    onClearMeasurement()
                }
            }
        )
    }
}

@Composable
private fun MeasurementGroupCard(
    title: String,
    content: @Composable ColumnScope.() -> Unit
) {
    ElevatedCard(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.elevatedCardColors(
            containerColor = MaterialTheme.colorScheme.surface
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )

                Text(
                    text = "inches",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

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

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(
            modifier = Modifier.weight(0.95f),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge
            )

            Text(
                text = value?.displayText() ?: "Not entered",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        OutlinedTextField(
            modifier = Modifier
                .weight(0.95f)
                .defaultMinSize(minWidth = 0.dp),
            value = wholeText,
            onValueChange = { newValue ->
                val filtered = newValue.filter { it.isDigit() }
                wholeText = filtered
                updateValue(newWholeText = filtered)
            },
            label = { Text("Whole") },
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
}

@Composable
private fun MeasurementOverviewCard(
    suggestedWidth: MeasurementValue?,
    suggestedHeight: MeasurementValue?,
    warnings: List<String>,
    hasCurrentMeasurement: Boolean
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = if (!hasCurrentMeasurement) {
                MaterialTheme.colorScheme.surfaceVariant
            } else if (warnings.isEmpty()) {
                MaterialTheme.colorScheme.primaryContainer
            } else {
                MaterialTheme.colorScheme.tertiaryContainer
            }
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = "Inside-Mount Suggestion",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                MeasurementStat(
                    modifier = Modifier.weight(1f),
                    label = "Width",
                    value = suggestedWidth?.displayText() ?: "-"
                )

                MeasurementStat(
                    modifier = Modifier.weight(1f),
                    label = "Height",
                    value = suggestedHeight?.displayText() ?: "-"
                )
            }

            Text(
                text = if (!hasCurrentMeasurement) {
                    "Enter width, height, and depth to build the suggested order size."
                } else if (warnings.isEmpty()) {
                    "No warnings yet. Confirm vendor deduction rules before ordering."
                } else {
                    "${warnings.size} item(s) need attention before ordering."
                },
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun MeasurementStat(
    modifier: Modifier = Modifier,
    label: String,
    value: String
) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        )
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )

            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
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
        OutlinedButton(
            modifier = Modifier.height(56.dp),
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
private fun WarningCard(
    warnings: List<String>,
    hasCurrentMeasurement: Boolean
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = if (!hasCurrentMeasurement || warnings.isEmpty()) {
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
                text = if (!hasCurrentMeasurement) {
                    "Ready When You Are"
                } else if (warnings.isEmpty()) {
                    "Looks Good"
                } else {
                    "Warnings"
                },
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.SemiBold
            )

            if (!hasCurrentMeasurement) {
                Text(
                    text = "Measurements are empty.",
                    style = MaterialTheme.typography.bodyMedium
                )
            } else if (warnings.isEmpty()) {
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
