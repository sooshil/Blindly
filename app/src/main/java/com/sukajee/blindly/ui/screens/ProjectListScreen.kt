package com.sukajee.blindly.ui.screens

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
import com.sukajee.blindly.core.model.Project
import com.sukajee.blindly.ui.components.AppScaffold
import com.sukajee.blindly.ui.components.ConfirmDeleteDialog
import com.sukajee.blindly.ui.components.EditDeleteRow
import com.sukajee.blindly.ui.components.EmptyState
import com.sukajee.blindly.ui.components.NameInputDialog

@Composable
fun ProjectListScreen(
    projects: List<Project>,
    selectedProjectId: String?,
    onAddProject: (String) -> Unit,
    onRenameProject: (String, String) -> Unit,
    onDeleteProject: (String) -> Unit,
    onOpenProject: (Project) -> Unit
) {
    var showAddDialog by remember { mutableStateOf(false) }

    AppScaffold(
        title = "Projects",
        subtitle = "Homes and jobs"
    ) {
        if (projects.isEmpty()) {
            EmptyState(
                title = "No projects yet",
                message = "Create a home or job to start measuring windows."
            )
        }

        projects.forEach { project ->
            ProjectCard(
                project = project,
                isSelected = project.id == selectedProjectId,
                canDelete = projects.size > 1,
                onOpen = { onOpenProject(project) },
                onRename = { newName ->
                    onRenameProject(project.id, newName)
                },
                onDelete = {
                    onDeleteProject(project.id)
                }
            )
        }

        Button(
            modifier = Modifier.fillMaxWidth(),
            onClick = { showAddDialog = true }
        ) {
            Text("Create Project")
        }
    }

    if (showAddDialog) {
        NameInputDialog(
            title = "Create Project",
            label = "Project name",
            initialValue = "",
            confirmText = "Create",
            onDismiss = { showAddDialog = false },
            onConfirm = { name ->
                onAddProject(name)
                showAddDialog = false
            }
        )
    }
}

@Composable
private fun ProjectCard(
    project: Project,
    isSelected: Boolean,
    canDelete: Boolean,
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
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = project.name,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.SemiBold
            )

            Text(
                text = if (isSelected) "Current project" else "Tap to open",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            if (canDelete) {
                EditDeleteRow(
                    onRename = { showRenameDialog = true },
                    onDelete = { showDeleteDialog = true }
                )
            } else {
                Button(
                    modifier = Modifier.fillMaxWidth(),
                    onClick = { showRenameDialog = true }
                ) {
                    Text("Rename")
                }
            }
        }
    }

    if (showRenameDialog) {
        NameInputDialog(
            title = "Rename Project",
            label = "Project name",
            initialValue = project.name,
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
            title = "Delete Project?",
            message = "This will delete ${project.name}, including all floors, rooms, windows, and measurements.",
            onDismiss = { showDeleteDialog = false },
            onConfirm = {
                onDelete()
                showDeleteDialog = false
            }
        )
    }
}
