package com.sukajee.blindly.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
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
import com.sukajee.blindly.core.model.BlindWindow
import com.sukajee.blindly.core.model.WindowStatus
import com.sukajee.blindly.core.model.WindowType
import com.sukajee.blindly.ui.components.AppScaffold
import com.sukajee.blindly.ui.components.EmptyState
import com.sukajee.blindly.ui.components.SectionTitle
import com.sukajee.blindly.ui.components.displayName
import com.sukajee.blindly.ui.viewmodel.BlindlyUiState

@Composable
fun ReviewScreen(
    state: BlindlyUiState,
    onBack: () -> Unit,
    onOpenWindow: (BlindWindow) -> Unit
) {
    val measurableWindows = state.windows
        .filter { it.windowType != WindowType.BAY }
        .sortedWith(
            compareBy<BlindWindow> { window ->
                val room = state.rooms.firstOrNull { it.id == window.roomId }
                val floor = room?.let { r -> state.floors.firstOrNull { it.id == r.floorId } }
                floor?.sortOrder ?: Int.MAX_VALUE
            }.thenBy { window ->
                val room = state.rooms.firstOrNull { it.id == window.roomId }
                room?.sortOrder ?: Int.MAX_VALUE
            }.thenBy { it.sortOrder }
        )

    val readyWindows = measurableWindows.filter {
        it.status == WindowStatus.READY_TO_ORDER
    }

    val needsReviewWindows = measurableWindows.filter {
        it.status == WindowStatus.NEEDS_REVIEW
    }

    val notStartedWindows = measurableWindows.filter {
        it.status == WindowStatus.NOT_STARTED || it.status == WindowStatus.IN_PROGRESS
    }

    AppScaffold(
        title = "Review Measurements",
        subtitle = "Whole-house checklist",
        onBack = onBack
    ) {
        ReviewSummaryCard(
            total = measurableWindows.size,
            ready = readyWindows.size,
            needsReview = needsReviewWindows.size,
            notStarted = notStartedWindows.size
        )

        ReviewSection(
            title = "Needs Review",
            windows = needsReviewWindows,
            state = state,
            emptyMessage = "No windows need review.",
            onOpenWindow = onOpenWindow
        )

        ReviewSection(
            title = "Not Started / Incomplete",
            windows = notStartedWindows,
            state = state,
            emptyMessage = "No incomplete windows.",
            onOpenWindow = onOpenWindow
        )

        ReviewSection(
            title = "Ready to Order",
            windows = readyWindows,
            state = state,
            emptyMessage = "No windows are ready yet.",
            onOpenWindow = onOpenWindow
        )
    }
}

@Composable
private fun ReviewSummaryCard(
    total: Int,
    ready: Int,
    needsReview: Int,
    notStarted: Int
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer
        )
    ) {
        Column(
            modifier = Modifier
                .background(color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f))
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = "Checklist Summary",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.SemiBold
            )

            Text("Total windows / panels: $total")
            Text("Ready to order: $ready")
            Text("Needs review: $needsReview")
            Text("Not started / incomplete: $notStarted")
        }
    }
}

@Composable
private fun ReviewSection(
    title: String,
    windows: List<BlindWindow>,
    state: BlindlyUiState,
    emptyMessage: String,
    onOpenWindow: (BlindWindow) -> Unit
) {
    SectionTitle(title)

    if (windows.isEmpty()) {
        EmptyState(
            title = "Empty",
            message = emptyMessage
        )
    } else {
        windows.forEach { window ->
            ReviewWindowCard(
                window = window,
                state = state,
                onClick = {
                    onOpenWindow(window)
                }
            )
        }
    }
}

@Composable
private fun ReviewWindowCard(
    window: BlindWindow,
    state: BlindlyUiState,
    onClick: () -> Unit
) {
    val room = state.rooms.firstOrNull { it.id == window.roomId }
    val floor = room?.let { r ->
        state.floors.firstOrNull { it.id == r.floorId }
    }

    val warnings = MeasurementValidator.validateInsideMount(window.measurement)
    val suggestion = InsideMountCalculator.calculate(window.measurement)

    Card(
        modifier = Modifier.fillMaxWidth(),
        onClick = onClick,
        colors = CardDefaults.cardColors(
            containerColor = when (window.status) {
                WindowStatus.READY_TO_ORDER -> MaterialTheme.colorScheme.secondaryContainer
                WindowStatus.NEEDS_REVIEW -> MaterialTheme.colorScheme.errorContainer
                else -> MaterialTheme.colorScheme.surfaceVariant
            }
        )
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = window.label,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )

            Text(
                text = listOfNotNull(
                    floor?.name,
                    room?.name,
                    window.windowType.displayName()
                ).joinToString(" • "),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Text(
                text = "Status: ${window.status.displayName()}",
                style = MaterialTheme.typography.bodySmall
            )

            Text(
                text = "Suggested: ${suggestion.suggestedWidth?.displayText() ?: "-"} × ${suggestion.suggestedHeight?.displayText() ?: "-"}",
                style = MaterialTheme.typography.bodySmall,
                fontWeight = FontWeight.SemiBold
            )

            if (warnings.isNotEmpty()) {
                Text(
                    text = warnings.take(2).joinToString(separator = "\n") { "• $it" },
                    style = MaterialTheme.typography.bodySmall
                )

                if (warnings.size > 2) {
                    Text(
                        text = "+${warnings.size - 2} more warning(s)",
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    }
}
