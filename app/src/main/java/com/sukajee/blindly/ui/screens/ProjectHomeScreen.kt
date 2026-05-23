package com.sukajee.blindly.ui.screens
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.sukajee.blindly.core.model.Floor
import com.sukajee.blindly.core.model.WindowStatus
import com.sukajee.blindly.core.model.WindowType
import com.sukajee.blindly.ui.components.AppScaffold
import com.sukajee.blindly.ui.components.ConfirmDeleteDialog
import com.sukajee.blindly.ui.components.EditDeleteRow
import com.sukajee.blindly.ui.components.NameInputDialog
import com.sukajee.blindly.ui.components.SectionTitle
import com.sukajee.blindly.ui.viewmodel.BlindlyUiState

@Composable
fun ProjectHomeScreen(
    state: BlindlyUiState,
    onAddFloor: (String) -> Unit,
    onRenameFloor: (String, String) -> Unit,
    onDeleteFloor: (String) -> Unit,
    onOpenFloor: (Floor) -> Unit,
    onOpenReview: () -> Unit,
    onSwitchProject: () -> Unit,
) {
    var showAddDialog by remember { mutableStateOf(false) }

    val totalRooms = state.rooms.size
    val totalWindows = state.windows.count { it.windowType != WindowType.BAY }
    val readyCount = state.windows.count { it.status == WindowStatus.READY_TO_ORDER }
    val reviewCount = state.windows.count { it.status == WindowStatus.NEEDS_REVIEW }

    AppScaffold(
        title = "Blindly",
        subtitle = state.project.name
    ) {
        SummaryCard(
            totalRooms = totalRooms,
            totalWindows = totalWindows,
            readyCount = readyCount,
            reviewCount = reviewCount
        )

        OutlinedButton(
            modifier = Modifier.fillMaxWidth(),
            onClick = onOpenReview
        ) {
            Text("Review Measurements")
        }

        OutlinedButton(
            modifier = Modifier.fillMaxWidth(),
            onClick = onSwitchProject
        ) {
            Text("Switch Project")
        }

        SectionTitle("Floors")

        state.floors.forEach { floor ->
            val roomCount = state.rooms.count { it.floorId == floor.id }
            val floorWindowCount = state.windows.count { window ->
                val room = state.rooms.firstOrNull { it.id == window.roomId }
                room?.floorId == floor.id && window.windowType != WindowType.BAY
            }

            FloorCard(
                floor = floor,
                roomCount = roomCount,
                windowCount = floorWindowCount,
                onOpen = { onOpenFloor(floor) },
                onRename = { newName ->
                    onRenameFloor(floor.id, newName)
                },
                onDelete = {
                    onDeleteFloor(floor.id)
                }
            )
        }

        Button(
            modifier = Modifier.fillMaxWidth(),
            onClick = { showAddDialog = true }
        ) {
            Text("Add Floor")
        }
    }

    if (showAddDialog) {
        NameInputDialog(
            title = "Add Floor",
            label = "Floor name",
            initialValue = "",
            confirmText = "Add",
            onDismiss = { showAddDialog = false },
            onConfirm = { name ->
                onAddFloor(name)
                showAddDialog = false
            }
        )
    }
}

@Composable
private fun FloorCard(
    floor: Floor,
    roomCount: Int,
    windowCount: Int,
    onOpen: () -> Unit,
    onRename: (String) -> Unit,
    onDelete: () -> Unit
) {
    var showRenameDialog by remember { mutableStateOf(false) }
    var showDeleteDialog by remember { mutableStateOf(false) }

    ElevatedCard(
        modifier = Modifier.fillMaxWidth(),
        onClick = onOpen
    ) {
        Column(
            modifier = Modifier
                .background(color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f))
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = floor.name,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.SemiBold
            )

            Text(
                text = "$roomCount rooms • $windowCount windows",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            EditDeleteRow(
                onRename = { showRenameDialog = true },
                onDelete = { showDeleteDialog = true }
            )
        }
    }

    if (showRenameDialog) {
        NameInputDialog(
            title = "Rename Floor",
            label = "Floor name",
            initialValue = floor.name,
            confirmText = "Save",
            onDismiss = { showRenameDialog = false },
            onConfirm = { newName ->
                onRename(newName)
                showRenameDialog = false
            }
        )
    }

    if (showDeleteDialog) {
        ConfirmDeleteDialog(
            title = "Delete Floor?",
            message = "This will delete ${floor.name}, including its rooms and windows.",
            onDismiss = { showDeleteDialog = false },
            onConfirm = {
                onDelete()
                showDeleteDialog = false
            }
        )
    }
}

@Composable
private fun SummaryCard(
    totalRooms: Int,
    totalWindows: Int,
    readyCount: Int,
    reviewCount: Int
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = "Project Summary",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.SemiBold
            )

            Text("Rooms: $totalRooms")
            Text("Windows / Panels: $totalWindows")
            Text("Ready: $readyCount")
            Text("Needs Review: $reviewCount")
        }
    }
}
