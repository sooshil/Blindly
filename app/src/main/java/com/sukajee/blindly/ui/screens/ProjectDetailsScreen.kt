package com.sukajee.blindly.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.sukajee.blindly.core.measurement.InsideMountCalculator
import com.sukajee.blindly.core.measurement.MeasurementValidator
import com.sukajee.blindly.core.measurement.MeasurementValue
import com.sukajee.blindly.core.measurement.WindowMeasurement
import com.sukajee.blindly.core.model.BlindWindow
import com.sukajee.blindly.core.model.Floor
import com.sukajee.blindly.core.model.Room
import com.sukajee.blindly.core.model.WindowStatus
import com.sukajee.blindly.core.model.WindowType
import com.sukajee.blindly.ui.components.AppScaffold
import com.sukajee.blindly.ui.components.EmptyState
import com.sukajee.blindly.ui.components.SectionTitle
import com.sukajee.blindly.ui.components.displayName
import com.sukajee.blindly.ui.viewmodel.BlindlyUiState

@Composable
fun ProjectDetailsScreen(
    state: BlindlyUiState,
    onBack: () -> Unit,
    onOpenWindow: (BlindWindow) -> Unit,
    onExportPdf: () -> Unit,
    onPrintReport: () -> Unit
) {
    val measurableWindows = state.windows.filter {
        it.windowType != WindowType.BAY
    }

    val readyCount = measurableWindows.count {
        it.status == WindowStatus.READY_TO_ORDER
    }

    val needsReviewCount = measurableWindows.count {
        it.status == WindowStatus.NEEDS_REVIEW
    }

    val notStartedCount = measurableWindows.count {
        it.status == WindowStatus.NOT_STARTED || it.status == WindowStatus.IN_PROGRESS
    }

    AppScaffold(
        title = "Measurement Report",
        subtitle = state.project.name,
        onBack = onBack
    ) {
        ReportHeaderCard(
            roomCount = state.rooms.size,
            windowCount = measurableWindows.size,
            readyCount = readyCount,
            needsReviewCount = needsReviewCount,
            notStartedCount = notStartedCount
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Button(
                modifier = Modifier.weight(1f),
                onClick = onExportPdf
            ) {
                Text("Export PDF")
            }

            Button(
                modifier = Modifier.weight(1f),
                onClick = onPrintReport
            ) {
                Text("Print")
            }
        }

        if (state.floors.isEmpty()) {
            EmptyState(
                title = "No floors yet",
                message = "Add floors, rooms, and windows to build your measurement report."
            )
        }

        state.floors
            .sortedBy { it.sortOrder }
            .forEach { floor ->
                ReportFloorSection(
                    floor = floor,
                    state = state,
                    onOpenWindow = onOpenWindow
                )
            }
    }
}

@Composable
private fun ReportHeaderCard(
    roomCount: Int,
    windowCount: Int,
    readyCount: Int,
    needsReviewCount: Int,
    notStartedCount: Int
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "Project Snapshot",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.SemiBold
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                ReportStatTile(
                    modifier = Modifier.weight(1f),
                    label = "Rooms",
                    value = roomCount.toString()
                )

                ReportStatTile(
                    modifier = Modifier.weight(1f),
                    label = "Windows",
                    value = windowCount.toString()
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                ReportStatTile(
                    modifier = Modifier.weight(1f),
                    label = "Ready",
                    value = readyCount.toString()
                )

                ReportStatTile(
                    modifier = Modifier.weight(1f),
                    label = "Review",
                    value = needsReviewCount.toString()
                )

                ReportStatTile(
                    modifier = Modifier.weight(1f),
                    label = "Open",
                    value = notStartedCount.toString()
                )
            }
        }
    }
}

@Composable
private fun ReportStatTile(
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
                style = MaterialTheme.typography.headlineSmall,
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
private fun ReportFloorSection(
    floor: Floor,
    state: BlindlyUiState,
    onOpenWindow: (BlindWindow) -> Unit
) {
    val roomsForFloor = state.rooms
        .filter { it.floorId == floor.id }
        .sortedBy { it.sortOrder }

    SectionTitle(floor.name)

    if (roomsForFloor.isEmpty()) {
        EmptyState(
            title = "No rooms",
            message = "No rooms added under ${floor.name}."
        )
    }

    roomsForFloor.forEach { room ->
        ReportRoomTable(
            room = room,
            state = state,
            onOpenWindow = onOpenWindow
        )
    }
}

@Composable
private fun ReportRoomTable(
    room: Room,
    state: BlindlyUiState,
    onOpenWindow: (BlindWindow) -> Unit
) {
    val parentWindows = state.windows
        .filter { it.roomId == room.id && it.parentWindowId == null }
        .sortedBy { it.sortOrder }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        )
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = room.name,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )

            ReportTableHeader()

            if (parentWindows.isEmpty()) {
                Text(
                    text = "No windows added.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            parentWindows.forEach { window ->
                if (window.windowType == WindowType.BAY) {
                    ReportBayGroup(
                        bayWindow = window,
                        panels = state.windows
                            .filter { it.parentWindowId == window.id }
                            .sortedBy { it.sortOrder },
                        onOpenWindow = onOpenWindow
                    )
                } else {
                    ReportWindowRow(
                        window = window,
                        onOpenWindow = onOpenWindow
                    )
                }
            }
        }
    }
}

@Composable
private fun ReportTableHeader() {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        TableHeaderText(
            modifier = Modifier.weight(1.25f),
            text = "Window"
        )

        TableHeaderText(
            modifier = Modifier.weight(1f),
            text = "Size"
        )

        TableHeaderText(
            modifier = Modifier.weight(0.85f),
            text = "Status"
        )
    }
}

@Composable
private fun TableHeaderText(
    modifier: Modifier = Modifier,
    text: String
) {
    Text(
        modifier = modifier,
        text = text,
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        fontWeight = FontWeight.SemiBold
    )
}

@Composable
private fun ReportBayGroup(
    bayWindow: BlindWindow,
    panels: List<BlindWindow>,
    onOpenWindow: (BlindWindow) -> Unit
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = "${bayWindow.label} • ${panels.size} panels",
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.primary,
            fontWeight = FontWeight.SemiBold
        )

        panels.forEach { panel ->
            ReportWindowRow(
                window = panel,
                onOpenWindow = onOpenWindow
            )
        }
    }
}

@Composable
private fun ReportWindowRow(
    window: BlindWindow,
    onOpenWindow: (BlindWindow) -> Unit
) {
    val suggestion = InsideMountCalculator.calculate(window.measurement)
    val warnings = MeasurementValidator.validateInsideMount(window.measurement)

    Card(
        modifier = Modifier.fillMaxWidth(),
        onClick = {
            onOpenWindow(window)
        },
        colors = CardDefaults.cardColors(
            containerColor = when (window.status) {
                WindowStatus.READY_TO_ORDER -> MaterialTheme.colorScheme.secondaryContainer
                WindowStatus.NEEDS_REVIEW -> MaterialTheme.colorScheme.errorContainer
                else -> MaterialTheme.colorScheme.surfaceVariant
            }
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(10.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Column(
                modifier = Modifier.weight(1.25f),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = window.label,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold
                )

                Text(
                    text = window.windowType.displayName(),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = suggestedSizeText(
                        width = suggestion.suggestedWidth,
                        height = suggestion.suggestedHeight
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.SemiBold
                )

                Text(
                    text = depthText(window.measurement),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Column(
                modifier = Modifier.weight(0.85f),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = window.status.displayName(),
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.SemiBold
                )

                Text(
                    text = if (warnings.isEmpty()) "No warnings" else "${warnings.size} warning(s)",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

private fun suggestedSizeText(
    width: MeasurementValue?,
    height: MeasurementValue?
): String {
    return "${width?.displayText() ?: "-"} × ${height?.displayText() ?: "-"}"
}

private fun depthText(measurement: WindowMeasurement): String {
    return "Depth ${measurement.depth?.displayText() ?: "-"}"
}
