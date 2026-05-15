package com.sukajee.blindly.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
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
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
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
import com.sukajee.blindly.core.model.Floor
import com.sukajee.blindly.core.model.Room
import com.sukajee.blindly.core.model.WindowStatus
import com.sukajee.blindly.core.model.WindowType
import com.sukajee.blindly.ui.viewmodel.BlindlyUiState
import com.sukajee.blindly.ui.viewmodel.BlindlyViewModel

@Composable
fun BlindlyApp(
    viewModel: BlindlyViewModel
) {
    MaterialTheme(
        colorScheme = lightColorScheme()
    ) {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background
        ) {
            Scaffold(
                modifier = Modifier.fillMaxSize(),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(it)
                ) {
                    BlindlyRoot(viewModel = viewModel)
                }
            }
        }
    }
}

private sealed interface Screen {
    data object ProjectHome : Screen
    data object Review : Screen
    data object ProjectDetails : Screen
    data class Rooms(val floorId: String) : Screen
    data class Windows(val roomId: String) : Screen
    data class Measurement(val windowId: String) : Screen
}

@Composable
private fun BlindlyRoot(
    viewModel: BlindlyViewModel
) {
    val state by viewModel.uiState.collectAsState()

    var screen by remember {
        mutableStateOf<Screen>(Screen.ProjectHome)
    }

    when (val current = screen) {
        Screen.ProjectHome -> ProjectHomeScreen(
            state = state,
            onAddFloor = viewModel::addFloor,
            onRenameFloor = viewModel::renameFloor,
            onDeleteFloor = viewModel::deleteFloor,
            onOpenFloor = { floor ->
                screen = Screen.Rooms(floor.id)
            },
            onOpenReview = {
                screen = Screen.Review
            },
            onOpenProjectDetails = {
                screen = Screen.ProjectDetails
            }
        )

        Screen.Review -> ReviewScreen(
            state = state,
            onBack = {
                screen = Screen.ProjectHome
            },
            onOpenWindow = { window ->
                screen = Screen.Measurement(window.id)
            }
        )

        Screen.ProjectDetails -> ProjectDetailsScreen(
            state = state,
            onBack = {
                screen = Screen.ProjectHome
            },
            onOpenWindow = { window ->
                screen = Screen.Measurement(window.id)
            },
            onExportPdf = {
                // PDF export comes next.
                // For now, this button exists so the screen layout is ready.
            }
        )

        is Screen.Rooms -> {
            val floor = state.floors.firstOrNull { it.id == current.floorId }

            if (floor == null) {
                screen = Screen.ProjectHome
            } else {
                RoomListScreen(
                    floor = floor,
                    rooms = state.rooms.filter { it.floorId == floor.id },
                    windows = state.windows,
                    onBack = { screen = Screen.ProjectHome },
                    onAddRoom = { roomName ->
                        viewModel.addRoom(
                            floorId = floor.id,
                            name = roomName
                        )
                    },
                    onRenameRoom = viewModel::renameRoom,
                    onDeleteRoom = viewModel::deleteRoom,
                    onOpenRoom = { room ->
                        screen = Screen.Windows(room.id)
                    }
                )
            }
        }

        is Screen.Windows -> {
            val room = state.rooms.firstOrNull { it.id == current.roomId }
            val floor = room?.let { r -> state.floors.firstOrNull { it.id == r.floorId } }

            if (room == null || floor == null) {
                screen = Screen.ProjectHome
            } else {
                WindowListScreen(
                    floor = floor,
                    room = room,
                    windows = state.windows.filter { it.roomId == room.id },
                    onBack = { screen = Screen.Rooms(room.floorId) },
                    onAddStandardWindow = {
                        viewModel.addStandardWindow(room.id)
                    },
                    onAddBayWindow = { panelCount ->
                        viewModel.addBayWindow(
                            roomId = room.id,
                            panelCount = panelCount
                        )
                    },
                    onRenameWindow = viewModel::renameWindow,
                    onDeleteWindow = viewModel::deleteWindow,
                    onOpenWindow = { window ->
                        screen = Screen.Measurement(window.id)
                    }
                )
            }
        }

        is Screen.Measurement -> {
            val window = state.windows.firstOrNull { it.id == current.windowId }
            val room = window?.let { w -> state.rooms.firstOrNull { it.id == w.roomId } }

            if (window == null || room == null) {
                screen = Screen.ProjectHome
            } else {
                MeasurementScreen(
                    window = window,
                    room = room,
                    onBack = { screen = Screen.Windows(room.id) },
                    onSaveMeasurement = { measurement ->
                        viewModel.saveMeasurement(
                            window = window,
                            measurement = measurement
                        )

                        screen = Screen.Windows(room.id)
                    },
                    onClearMeasurement = {
                        viewModel.clearMeasurement(window.id)
                        screen = Screen.Windows(room.id)
                    }
                )
            }
        }
    }
}

@Composable
private fun ProjectHomeScreen(
    state: BlindlyUiState,
    onAddFloor: (String) -> Unit,
    onRenameFloor: (String, String) -> Unit,
    onDeleteFloor: (String) -> Unit,
    onOpenFloor: (Floor) -> Unit,
    onOpenReview: () -> Unit,
    onOpenProjectDetails: () -> Unit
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

        Button(
            modifier = Modifier.fillMaxWidth(),
            onClick = onOpenProjectDetails
        ) {
            Text("View Measurement Report")
        }

        OutlinedButton(
            modifier = Modifier.fillMaxWidth(),
            onClick = onOpenReview
        ) {
            Text("Review Measurements")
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
            modifier = Modifier.padding(16.dp),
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
private fun RoomListScreen(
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
private fun WindowListScreen(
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
            modifier = Modifier.padding(16.dp),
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

@Composable
private fun ProjectDetailsScreen(
    state: BlindlyUiState,
    onBack: () -> Unit,
    onOpenWindow: (BlindWindow) -> Unit,
    onExportPdf: () -> Unit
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
        ProjectReportSummaryCard(
            roomCount = state.rooms.size,
            windowCount = measurableWindows.size,
            readyCount = readyCount,
            needsReviewCount = needsReviewCount,
            notStartedCount = notStartedCount
        )

        Button(
            modifier = Modifier.fillMaxWidth(),
            onClick = onExportPdf
        ) {
            Text("Export PDF")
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
                ProjectReportFloorSection(
                    floor = floor,
                    state = state,
                    onOpenWindow = onOpenWindow
                )
            }
    }
}

@Composable
private fun ProjectReportSummaryCard(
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
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = "Project Summary",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.SemiBold
            )

            Text("Rooms: $roomCount")
            Text("Windows / Panels: $windowCount")
            Text("Ready to order: $readyCount")
            Text("Needs review: $needsReviewCount")
            Text("Not started / incomplete: $notStartedCount")
        }
    }
}

@Composable
private fun ProjectReportFloorSection(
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
        ProjectReportRoomSection(
            room = room,
            state = state,
            onOpenWindow = onOpenWindow
        )
    }
}

@Composable
private fun ProjectReportRoomSection(
    room: Room,
    state: BlindlyUiState,
    onOpenWindow: (BlindWindow) -> Unit
) {
    val windowsForRoom = state.windows
        .filter { it.roomId == room.id && it.parentWindowId == null }
        .sortedBy { it.sortOrder }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        )
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = room.name,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.SemiBold
            )

            if (windowsForRoom.isEmpty()) {
                Text(
                    text = "No windows added.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            windowsForRoom.forEach { window ->
                if (window.windowType == WindowType.BAY) {
                    ProjectReportBayWindowCard(
                        bayWindow = window,
                        panels = state.windows
                            .filter { it.parentWindowId == window.id }
                            .sortedBy { it.sortOrder },
                        onOpenWindow = onOpenWindow
                    )
                } else {
                    ProjectReportWindowCard(
                        window = window,
                        onOpenWindow = onOpenWindow
                    )
                }
            }
        }
    }
}

@Composable
private fun ProjectReportBayWindowCard(
    bayWindow: BlindWindow,
    panels: List<BlindWindow>,
    onOpenWindow: (BlindWindow) -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.background
        )
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = bayWindow.label,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )

            Text(
                text = "Bay Window • ${panels.size} panels",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            panels.forEach { panel ->
                ProjectReportWindowCard(
                    window = panel,
                    onOpenWindow = onOpenWindow
                )
            }
        }
    }
}

@Composable
private fun ProjectReportWindowCard(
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
                else -> MaterialTheme.colorScheme.surface
            }
        )
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = window.label,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )

            Text(
                text = "${window.windowType.displayName()} • ${window.status.displayName()} • Inside Mount",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            MeasurementDetailsBlock(
                measurement = window.measurement,
                suggestedWidth = suggestion.suggestedWidth,
                suggestedHeight = suggestion.suggestedHeight,
                warnings = warnings
            )
        }
    }
}

@Composable
private fun MeasurementDetailsBlock(
    measurement: WindowMeasurement,
    suggestedWidth: MeasurementValue?,
    suggestedHeight: MeasurementValue?,
    warnings: List<String>
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Text(
            text = "Widths",
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.SemiBold
        )

        MeasurementLine("Top", measurement.topWidth)
        MeasurementLine("Middle", measurement.middleWidth)
        MeasurementLine("Bottom", measurement.bottomWidth)

        Spacer(modifier = Modifier.height(4.dp))

        Text(
            text = "Heights",
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.SemiBold
        )

        MeasurementLine("Left", measurement.leftHeight)
        MeasurementLine("Center", measurement.centerHeight)
        MeasurementLine("Right", measurement.rightHeight)

        Spacer(modifier = Modifier.height(4.dp))

        MeasurementLine("Depth", measurement.depth)

        Spacer(modifier = Modifier.height(4.dp))

        Text(
            text = "Suggested: ${suggestedWidth?.displayText() ?: "-"} × ${suggestedHeight?.displayText() ?: "-"}",
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.SemiBold
        )

        if (warnings.isEmpty()) {
            Text(
                text = "Warnings: None",
                style = MaterialTheme.typography.bodySmall
            )
        } else {
            Text(
                text = "Warnings:",
                style = MaterialTheme.typography.bodySmall,
                fontWeight = FontWeight.SemiBold
            )

            warnings.forEach { warning ->
                Text(
                    text = "• $warning",
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }
    }
}

@Composable
private fun MeasurementLine(
    label: String,
    value: MeasurementValue?
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall
        )

        Text(
            text = value?.displayText() ?: "-",
            style = MaterialTheme.typography.bodySmall,
            fontWeight = FontWeight.SemiBold
        )
    }
}

@Composable
private fun MeasurementScreen(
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

@Composable
private fun ReviewScreen(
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
            modifier = Modifier.padding(16.dp),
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

@Composable
private fun AppScaffold(
    title: String,
    subtitle: String? = null,
    onBack: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        if (onBack != null) {
            TextButton(
                onClick = onBack
            ) {
                Text("← Back")
            }
        }

        Column(
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.headlineLarge,
                fontWeight = FontWeight.Bold
            )

            if (subtitle != null) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        content()
    }
}

@Composable
private fun SectionTitle(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.titleLarge,
        fontWeight = FontWeight.SemiBold
    )
}

@Composable
private fun EmptyState(
    title: String,
    message: String
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        )
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )

            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium
            )
        }
    }
}

@Composable
private fun ConfirmDeleteDialog(
    title: String,
    message: String,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(title)
        },
        text = {
            Text(message)
        },
        confirmButton = {
            TextButton(
                onClick = onConfirm
            ) {
                Text("Delete")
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
private fun NameInputDialog(
    title: String,
    label: String,
    initialValue: String,
    confirmText: String,
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit
) {
    var text by remember {
        mutableStateOf(initialValue)
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(title)
        },
        text = {
            OutlinedTextField(
                value = text,
                onValueChange = { text = it },
                label = { Text(label) },
                singleLine = true
            )
        },
        confirmButton = {
            TextButton(
                enabled = text.isNotBlank(),
                onClick = {
                    onConfirm(text.trim())
                }
            ) {
                Text(confirmText)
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
private fun EditDeleteRow(
    onRename: () -> Unit,
    onDelete: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        OutlinedButton(
            modifier = Modifier.weight(1f),
            onClick = onRename
        ) {
            Text("Rename")
        }

        OutlinedButton(
            modifier = Modifier.weight(1f),
            onClick = onDelete
        ) {
            Text("Delete")
        }
    }
}

private fun WindowType.displayName(): String {
    return when (this) {
        WindowType.STANDARD -> "Standard Window"
        WindowType.BAY -> "Bay Window"
        WindowType.BAY_PANEL -> "Bay Panel"
        WindowType.PATIO_DOOR -> "Patio Door"
        WindowType.OTHER -> "Other"
    }
}

private fun WindowStatus.displayName(): String {
    return when (this) {
        WindowStatus.NOT_STARTED -> "Not Started"
        WindowStatus.IN_PROGRESS -> "In Progress"
        WindowStatus.MEASURED -> "Measured"
        WindowStatus.NEEDS_REVIEW -> "Needs Review"
        WindowStatus.READY_TO_ORDER -> "Ready"
        WindowStatus.ORDERED -> "Ordered"
        WindowStatus.INSTALLED -> "Installed"
    }
}