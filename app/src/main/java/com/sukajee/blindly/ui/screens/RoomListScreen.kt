package com.sukajee.blindly.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.sukajee.blindly.core.model.BlindWindow
import com.sukajee.blindly.core.model.Floor
import com.sukajee.blindly.core.model.Room
import com.sukajee.blindly.core.model.WindowStatus
import com.sukajee.blindly.core.model.WindowType
import com.sukajee.blindly.ui.components.AppScaffold
import com.sukajee.blindly.ui.components.ConfirmDeleteDialog
import com.sukajee.blindly.ui.components.EditDeleteRow
import com.sukajee.blindly.ui.components.EmptyState
import com.sukajee.blindly.ui.components.NameInputDialog

@Composable
fun RoomListScreen(
    floor: Floor,
    rooms: List<Room>,
    windows: List<BlindWindow>,
    onBack: () -> Unit,
    onAddRoom: (String) -> Unit,
    onRenameRoom: (String, String) -> Unit,
    onDeleteRoom: (String) -> Unit,
    onOpenRoom: (Room) -> Unit
) {
    var showAddDialog by remember { mutableStateOf(false) }

    AppScaffold(
        title = floor.name,
        subtitle = "Rooms",
        onBack = onBack
    ) {
        if (rooms.isEmpty()) {
            EmptyState(
                title = "No rooms yet",
                message = "Add rooms such as Living Room, Kitchen, Bedroom, or Office."
            )
        }

        rooms.forEach { room ->
            val roomWindows = windows.filter {
                it.roomId == room.id && it.windowType != WindowType.BAY
            }

            val readyCount = roomWindows.count {
                it.status == WindowStatus.READY_TO_ORDER
            }

            RoomCard(
                room = room,
                windowCount = roomWindows.size,
                readyCount = readyCount,
                onOpen = { onOpenRoom(room) },
                onRename = { newName ->
                    onRenameRoom(room.id, newName)
                },
                onDelete = {
                    onDeleteRoom(room.id)
                }
            )
        }

        Button(
            modifier = Modifier.fillMaxWidth(),
            onClick = { showAddDialog = true }
        ) {
            Text("Add Room")
        }
    }

    if (showAddDialog) {
        NameInputDialog(
            title = "Add Room",
            label = "Room name",
            initialValue = "",
            confirmText = "Add",
            onDismiss = { showAddDialog = false },
            onConfirm = { name ->
                onAddRoom(name)
                showAddDialog = false
            }
        )
    }
}

@Composable
private fun RoomCard(
    room: Room,
    windowCount: Int,
    readyCount: Int,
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
                text = room.name,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.SemiBold
            )

            Text(
                text = "$windowCount windows • $readyCount ready",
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
            title = "Rename Room",
            label = "Room name",
            initialValue = room.name,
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
            title = "Delete Room?",
            message = "This will delete ${room.name} and all windows inside it.",
            onDismiss = { showDeleteDialog = false },
            onConfirm = {
                onDelete()
                showDeleteDialog = false
            }
        )
    }
}
