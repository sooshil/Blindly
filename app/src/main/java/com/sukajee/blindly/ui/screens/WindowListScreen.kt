package com.sukajee.blindly.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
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
import com.sukajee.blindly.ui.components.displayName

@Composable
fun WindowListScreen(
    floor: Floor,
    room: Room,
    windows: List<BlindWindow>,
    onBack: () -> Unit,
    onAddStandardWindow: () -> Unit,
    onAddBayWindow: (Int) -> Unit,
    onRenameWindow: (String, String) -> Unit,
    onDeleteWindow: (String) -> Unit,
    onOpenWindow: (BlindWindow) -> Unit
) {
    var showBayDialog by remember { mutableStateOf(false) }
    AppScaffold(
        title = room.name,
        subtitle = floor.name,
        onBack = onBack
    ) {
        if (windows.isEmpty()) {
            EmptyState(
                title = "No windows yet",
                message = "Add a standard window or a 3-panel bay window."
            )
        }

        val parentWindows = windows
            .filter { it.parentWindowId == null }
            .sortedBy { it.sortOrder }

        parentWindows.forEach { window ->
            if (window.windowType == WindowType.BAY) {
                BayWindowCard(
                    bayWindow = window,
                    panels = windows
                        .filter { it.parentWindowId == window.id }
                        .sortedBy { it.sortOrder },
                    onOpenPanel = onOpenWindow,
                    onRenameWindow = onRenameWindow,
                    onDeleteWindow = onDeleteWindow
                )
            } else {
                WindowCard(
                    window = window,
                    onClick = { onOpenWindow(window) },
                    onRename = { newName ->
                        onRenameWindow(window.id, newName)
                    },
                    onDelete = {
                        onDeleteWindow(window.id)
                    }
                )
            }
        }

        Button(
            modifier = Modifier.fillMaxWidth(),
            onClick = onAddStandardWindow
        ) {
            Text("Add Standard Window")
        }

        OutlinedButton(
            modifier = Modifier.fillMaxWidth(),
            onClick = { showBayDialog = true }
        ) {
            Text("Add Bay Window")
        }

        if (showBayDialog) {
            AddBayWindowDialog(
                onDismiss = { showBayDialog = false },
                onConfirm = { panelCount ->
                    onAddBayWindow(panelCount)
                    showBayDialog = false
                }
            )
        }
    }
}

@Composable
private fun BayWindowCard(
    bayWindow: BlindWindow,
    panels: List<BlindWindow>,
    onOpenPanel: (BlindWindow) -> Unit,
    onRenameWindow: (String, String) -> Unit,
    onDeleteWindow: (String) -> Unit
) {
    var showRenameDialog by remember { mutableStateOf(false) }
    var showDeleteDialog by remember { mutableStateOf(false) }

    ElevatedCard(
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = bayWindow.label,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.SemiBold
            )

            Text(
                text = "Bay Window • ${panels.size} panels",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            EditDeleteRow(
                onRename = { showRenameDialog = true },
                onDelete = { showDeleteDialog = true }
            )

            panels.forEach { panel ->
                WindowCard(
                    window = panel,
                    onClick = { onOpenPanel(panel) },
                    onRename = { newName ->
                        onRenameWindow(panel.id, newName)
                    },
                    onDelete = {
                        onDeleteWindow(panel.id)
                    }
                )
            }
        }
    }

    if (showRenameDialog) {
        NameInputDialog(
            title = "Rename Bay Window",
            label = "Window name",
            initialValue = bayWindow.label,
            confirmText = "Save",
            onDismiss = { showRenameDialog = false },
            onConfirm = { newName ->
                onRenameWindow(bayWindow.id, newName)
                showRenameDialog = false
            }
        )
    }

    if (showDeleteDialog) {
        ConfirmDeleteDialog(
            title = "Delete Bay Window?",
            message = "This will delete ${bayWindow.label} and all of its panels.",
            onDismiss = { showDeleteDialog = false },
            onConfirm = {
                onDeleteWindow(bayWindow.id)
                showDeleteDialog = false
            }
        )
    }
}

@Composable
private fun WindowCard(
    window: BlindWindow,
    onClick: () -> Unit,
    onRename: (String) -> Unit,
    onDelete: () -> Unit
) {
    var showRenameDialog by remember { mutableStateOf(false) }
    var showDeleteDialog by remember { mutableStateOf(false) }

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
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = window.label,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )

            Text(
                text = "${window.windowType.displayName()} • ${window.status.displayName()}",
                style = MaterialTheme.typography.bodySmall
            )

            EditDeleteRow(
                onRename = { showRenameDialog = true },
                onDelete = { showDeleteDialog = true }
            )
        }
    }

    if (showRenameDialog) {
        NameInputDialog(
            title = "Rename Window",
            label = "Window name",
            initialValue = window.label,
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
            title = "Delete Window?",
            message = "This will delete ${window.label}.",
            onDismiss = { showDeleteDialog = false },
            onConfirm = {
                onDelete()
                showDeleteDialog = false
            }
        )
    }
}

@Composable
private fun AddBayWindowDialog(
    onDismiss: () -> Unit,
    onConfirm: (Int) -> Unit
) {
    var selectedPanelCount by remember { mutableIntStateOf(3) }
    var customPanelText by remember { mutableStateOf("") }

    val isCustom = selectedPanelCount == -1

    val finalPanelCount = if (isCustom) {
        customPanelText.toIntOrNull()
    } else {
        selectedPanelCount
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text("Add Bay Window")
        },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text("How many panels does this bay window have?")

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    BayPanelCountChip(
                        label = "3",
                        selected = selectedPanelCount == 3,
                        onClick = {
                            selectedPanelCount = 3
                            customPanelText = ""
                        }
                    )

                    BayPanelCountChip(
                        label = "4",
                        selected = selectedPanelCount == 4,
                        onClick = {
                            selectedPanelCount = 4
                            customPanelText = ""
                        }
                    )

                    BayPanelCountChip(
                        label = "5",
                        selected = selectedPanelCount == 5,
                        onClick = {
                            selectedPanelCount = 5
                            customPanelText = ""
                        }
                    )
                }

                BayPanelCountChip(
                    label = "Custom",
                    selected = isCustom,
                    onClick = {
                        selectedPanelCount = -1
                    }
                )

                if (isCustom) {
                    OutlinedTextField(
                        value = customPanelText,
                        onValueChange = { value ->
                            customPanelText = value.filter { it.isDigit() }
                        },
                        label = { Text("Panel count") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Number
                        )
                    )

                    Text(
                        text = "Allowed range: 2 to 10 panels",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        },
        confirmButton = {
            TextButton(
                enabled = finalPanelCount != null && finalPanelCount in 2..10,
                onClick = {
                    finalPanelCount?.let { onConfirm(it) }
                }
            ) {
                Text("Add")
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss
            ) {
                Text("Cancel")
            }
        }
    )
}

@Composable
private fun BayPanelCountChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    if (selected) {
        Button(
            onClick = onClick
        ) {
            Text(label)
        }
    } else {
        OutlinedButton(
            onClick = onClick
        ) {
            Text(label)
        }
    }
}
