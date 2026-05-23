package com.sukajee.blindly.ui.navigation

import android.widget.Toast
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.ui.NavDisplay
import com.sukajee.blindly.core.model.WindowType
import com.sukajee.blindly.export.ReportPdfExporter
import com.sukajee.blindly.ui.screens.MeasurementScreen
import com.sukajee.blindly.ui.screens.ProjectDetailsScreen
import com.sukajee.blindly.ui.screens.ProjectHomeScreen
import com.sukajee.blindly.ui.screens.ProjectListScreen
import com.sukajee.blindly.ui.screens.ReviewScreen
import com.sukajee.blindly.ui.screens.RoomListScreen
import com.sukajee.blindly.ui.screens.SettingsScreen
import com.sukajee.blindly.ui.screens.WindowListScreen
import com.sukajee.blindly.ui.viewmodel.BlindlyUiState
import com.sukajee.blindly.ui.viewmodel.BlindlyViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BlindlyNavigation(
    viewModel: BlindlyViewModel
) {
    val state by viewModel.uiState.collectAsState()
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()

    val backStack = rememberNavBackStack(BlindlyNavKey.ProjectListKey)
    val currentKey = (backStack.lastOrNull() as? BlindlyNavKey) ?: BlindlyNavKey.ProjectHomeKey
    val chrome = currentKey.screenChrome(state)
    val showBottomBar = currentKey.isTopLevelDestination()

    fun navigateBack() {
        if (backStack.size > 1) {
            backStack.removeLastOrNull()
        }
    }

    fun navigateToTopLevel(destination: BlindlyNavKey) {
        while (backStack.size > 1) {
            backStack.removeLastOrNull()
        }

        if (backStack.isEmpty()) {
            backStack.add(destination)
        } else {
            backStack[0] = destination
        }
    }

    fun navigateToProjectList() {
        while (backStack.size > 1) {
            backStack.removeLastOrNull()
        }

        if (backStack.isEmpty()) {
            backStack.add(BlindlyNavKey.ProjectListKey)
        } else {
            backStack[0] = BlindlyNavKey.ProjectListKey
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary,
                    navigationIconContentColor = MaterialTheme.colorScheme.onPrimary
                ),
                title = {
                    AnimatedContent(
                        targetState = chrome,
                        transitionSpec = {
                            (
                                slideInVertically(
                                    animationSpec = tween(
                                        durationMillis = 180,
                                        easing = FastOutSlowInEasing
                                    )
                                ) { height -> height / 2 } + fadeIn(
                                    animationSpec = tween(durationMillis = 180)
                                )
                                ) togetherWith (
                                slideOutVertically(
                                    animationSpec = tween(
                                        durationMillis = 120,
                                        easing = FastOutSlowInEasing
                                    )
                                ) { height -> -height / 2 } + fadeOut(
                                    animationSpec = tween(durationMillis = 120)
                                )
                                )
                        },
                        label = "Top app bar title"
                    ) { appBarChrome ->
                        Column {
                            Text(text = appBarChrome.title)

                            appBarChrome.subtitle?.let { subtitle ->
                                Text(
                                    text = subtitle,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.78f)
                                )
                            }
                        }
                    }
                },
                navigationIcon = {
                    AnimatedVisibility(
                        visible = chrome.canNavigateBack,
                        enter = fadeIn(
                            animationSpec = tween(durationMillis = 140)
                        ) + scaleIn(
                            initialScale = 0.88f,
                            animationSpec = tween(
                                durationMillis = 180,
                                easing = FastOutSlowInEasing
                            )
                        ),
                        exit = fadeOut(
                            animationSpec = tween(durationMillis = 90)
                        ) + scaleOut(
                            targetScale = 0.88f,
                            animationSpec = tween(durationMillis = 90)
                        )
                    ) {
                        IconButton(onClick = ::navigateBack) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Back"
                            )
                        }
                    }
                }
            )
        },
        bottomBar = {
            if (showBottomBar) {
                BlindlyBottomBar(
                    selectedKey = currentKey,
                    onDestinationSelected = ::navigateToTopLevel
                )
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            NavDisplay(
                backStack = backStack,
                onBack = ::navigateBack,
                transitionSpec = {
                    (
                        slideInHorizontally(
                            animationSpec = tween(
                                durationMillis = 320,
                                easing = FastOutSlowInEasing
                            )
                        ) { width -> width / 4 } + fadeIn(
                            animationSpec = tween(durationMillis = 220)
                        ) + scaleIn(
                            initialScale = 0.98f,
                            animationSpec = tween(
                                durationMillis = 320,
                                easing = FastOutSlowInEasing
                            )
                        )
                        ) togetherWith (
                        slideOutHorizontally(
                            animationSpec = tween(
                                durationMillis = 220,
                                easing = FastOutSlowInEasing
                            )
                        ) { width -> -width / 8 } + fadeOut(
                            animationSpec = tween(durationMillis = 160)
                        ) + scaleOut(
                            targetScale = 1.02f,
                            animationSpec = tween(
                                durationMillis = 220,
                                easing = FastOutSlowInEasing
                            )
                        )
                        )
                },
                popTransitionSpec = {
                    (
                            slideInHorizontally(
                                animationSpec = tween(
                                    durationMillis = 320,
                                    easing = FastOutSlowInEasing
                                )
                            ) { width -> -width / 8 } +
                                    fadeIn(animationSpec = tween(durationMillis = 220)) +
                                    scaleIn(
                                        initialScale = 1.02f,
                                        animationSpec = tween(
                                            durationMillis = 320,
                                            easing = FastOutSlowInEasing
                                        )
                                    )
                            ) togetherWith (
                            slideOutHorizontally(
                                animationSpec = tween(
                                    durationMillis = 220,
                                    easing = FastOutSlowInEasing
                                )
                            ) { width -> width / 4 } +
                                    fadeOut(animationSpec = tween(durationMillis = 160)) +
                                    scaleOut(
                                        targetScale = 0.98f,
                                        animationSpec = tween(
                                            durationMillis = 220,
                                            easing = FastOutSlowInEasing
                                        )
                                    )
                            )
                },
                predictivePopTransitionSpec = {
                    (
                            slideInHorizontally(
                                animationSpec = tween(
                                    durationMillis = 320,
                                    easing = FastOutSlowInEasing
                                )
                            ) { width -> -width / 8 } +
                                    fadeIn(animationSpec = tween(durationMillis = 220)) +
                                    scaleIn(
                                        initialScale = 1.02f,
                                        animationSpec = tween(
                                            durationMillis = 320,
                                            easing = FastOutSlowInEasing
                                        )
                                    )
                            ) togetherWith (
                            slideOutHorizontally(
                                animationSpec = tween(
                                    durationMillis = 220,
                                    easing = FastOutSlowInEasing
                                )
                            ) { width -> width / 4 } +
                                    fadeOut(animationSpec = tween(durationMillis = 160)) +
                                    scaleOut(
                                        targetScale = 0.98f,
                                        animationSpec = tween(
                                            durationMillis = 220,
                                            easing = FastOutSlowInEasing
                                        )
                                    )
                            )
                },
                entryProvider = entryProvider {
                    entry<BlindlyNavKey.ProjectListKey> {
                        ProjectListScreen(
                            projects = state.projects,
                            selectedProjectId = state.selectedProjectId,
                            onAddProject = viewModel::addProject,
                            onRenameProject = viewModel::renameProject,
                            onDeleteProject = viewModel::deleteProject,
                            onOpenProject = { project ->
                                viewModel.selectProject(project.id)
                                navigateToTopLevel(BlindlyNavKey.ProjectHomeKey)
                            }
                        )
                    }

                    entry<BlindlyNavKey.ProjectHomeKey> {
                        ProjectHomeScreen(
                            state = state,
                            onAddFloor = viewModel::addFloor,
                            onRenameFloor = viewModel::renameFloor,
                            onDeleteFloor = viewModel::deleteFloor,
                            onOpenFloor = { floor ->
                                backStack.add(BlindlyNavKey.RoomsKey(floor.id))
                            },
                            onOpenReview = {
                                backStack.add(BlindlyNavKey.ReviewKey)
                            },
                            onSwitchProject = {
                                navigateToProjectList()
                            }
                        )
                    }

                    entry<BlindlyNavKey.ReviewKey> {
                        ReviewScreen(
                            state = state,
                            onBack = ::navigateBack,
                            onOpenWindow = { window ->
                                backStack.add(BlindlyNavKey.MeasurementKey(window.id))
                            }
                        )
                    }

                    entry<BlindlyNavKey.ProjectDetailsKey> {
                        ProjectDetailsScreen(
                            state = state,
                            onBack = ::navigateBack,
                            onOpenWindow = { window ->
                                backStack.add(BlindlyNavKey.MeasurementKey(window.id))
                            },
                            onExportPdf = {
                                coroutineScope.launch {
                                    val result = withContext(Dispatchers.IO) {
                                        ReportPdfExporter.saveToDownloads(
                                            context = context,
                                            state = state
                                        )
                                    }

                                    val message = result.fold(
                                        onSuccess = { "Saved PDF to Downloads/Blindly." },
                                        onFailure = { error ->
                                            error.message ?: "Unable to export PDF."
                                        }
                                    )
                                    Toast.makeText(context, message, Toast.LENGTH_LONG).show()
                                }
                            },
                            onPrintReport = {
                                ReportPdfExporter.print(
                                    context = context,
                                    state = state
                                )
                            }
                        )
                    }

                    entry<BlindlyNavKey.SettingsKey> {
                        SettingsScreen()
                    }

                    entry<BlindlyNavKey.RoomsKey> { key ->
                        val floor = state.floors.firstOrNull { it.id == key.floorId }

                        if (floor == null) {
                            MissingDestinationScreen(
                                title = "Floor not found",
                                onBack = ::navigateBack
                            )
                        } else {
                            RoomListScreen(
                                floor = floor,
                                rooms = state.rooms.filter { it.floorId == floor.id },
                                windows = state.windows,
                                onBack = ::navigateBack,
                                onAddRoom = { roomName ->
                                    viewModel.addRoom(
                                        floorId = floor.id,
                                        name = roomName
                                    )
                                },
                                onRenameRoom = viewModel::renameRoom,
                                onDeleteRoom = viewModel::deleteRoom,
                                onOpenRoom = { room ->
                                    backStack.add(BlindlyNavKey.WindowsKey(room.id))
                                }
                            )
                        }
                    }

                    entry<BlindlyNavKey.WindowsKey> { key ->
                        val room = state.rooms.firstOrNull { it.id == key.roomId }
                        val floor = room?.let { r ->
                            state.floors.firstOrNull { it.id == r.floorId }
                        }

                        if (room == null || floor == null) {
                            MissingDestinationScreen(
                                title = "Room not found",
                                onBack = ::navigateBack
                            )
                        } else {
                            WindowListScreen(
                                floor = floor,
                                room = room,
                                windows = state.windows.filter { it.roomId == room.id },
                                onBack = ::navigateBack,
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
                                    if (window.windowType != WindowType.BAY) {
                                        backStack.add(BlindlyNavKey.MeasurementKey(window.id))
                                    }
                                }
                            )
                        }
                    }

                    entry<BlindlyNavKey.MeasurementKey> { key ->
                        val window = state.windows.firstOrNull { it.id == key.windowId }
                        val room = window?.let { w ->
                            state.rooms.firstOrNull { it.id == w.roomId }
                        }

                        if (window == null || room == null) {
                            MissingDestinationScreen(
                                title = "Window not found",
                                onBack = ::navigateBack
                            )
                        } else {
                            MeasurementScreen(
                                window = window,
                                room = room,
                                onBack = ::navigateBack,
                                onSaveMeasurement = { measurement ->
                                    viewModel.saveMeasurement(
                                        window = window,
                                        measurement = measurement
                                    )
                                    navigateBack()
                                },
                                onClearMeasurement = {
                                    viewModel.clearMeasurement(window.id)
                                    navigateBack()
                                }
                            )
                        }
                    }
                }
            )
        }
    }
}

@Composable
private fun BlindlyBottomBar(
    selectedKey: BlindlyNavKey,
    onDestinationSelected: (BlindlyNavKey) -> Unit
) {
    NavigationBar(
        modifier = Modifier.fillMaxWidth(),
        containerColor = MaterialTheme.colorScheme.primaryContainer,
        contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
        tonalElevation = 0.dp
    ) {
        CompactNavigationBarItem(
            selected = selectedKey == BlindlyNavKey.ProjectHomeKey,
            onClick = { onDestinationSelected(BlindlyNavKey.ProjectHomeKey) },
            imageVector = Icons.Filled.Home,
            contentDescription = "Home"
        )

        CompactNavigationBarItem(
            selected = selectedKey == BlindlyNavKey.ProjectDetailsKey,
            onClick = { onDestinationSelected(BlindlyNavKey.ProjectDetailsKey) },
            imageVector = ClipboardReportIcon,
            contentDescription = "Report"
        )

        CompactNavigationBarItem(
            selected = selectedKey == BlindlyNavKey.SettingsKey,
            onClick = { onDestinationSelected(BlindlyNavKey.SettingsKey) },
            imageVector = Icons.Filled.Settings,
            contentDescription = "Settings"
        )
    }
}

@Composable
private fun RowScope.CompactNavigationBarItem(
    selected: Boolean,
    onClick: () -> Unit,
    imageVector: ImageVector,
    contentDescription: String
) {
    NavigationBarItem(
        selected = selected,
        onClick = onClick,
        icon = { Icon(imageVector, contentDescription) },
        label = { Text(contentDescription) },
        alwaysShowLabel = false,
        colors = NavigationBarItemDefaults.colors(
            selectedIconColor = MaterialTheme.colorScheme.onPrimary,
            selectedTextColor = MaterialTheme.colorScheme.primary,
            indicatorColor = MaterialTheme.colorScheme.primary,
            unselectedIconColor = MaterialTheme.colorScheme.onPrimaryContainer,
            unselectedTextColor = MaterialTheme.colorScheme.onPrimaryContainer
        )
    )
}

private val ClipboardReportIcon: ImageVector
    get() {
        if (_clipboardReportIcon != null) {
            return _clipboardReportIcon!!
        }

        _clipboardReportIcon = ImageVector.Builder(
            name = "ClipboardReport",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).apply {
            path(fill = SolidColor(Color.Black)) {
                moveTo(9f, 2f)
                horizontalLineTo(15f)
                curveTo(15.55f, 2f, 16f, 2.45f, 16f, 3f)
                verticalLineTo(4f)
                horizontalLineTo(18f)
                curveTo(19.1f, 4f, 20f, 4.9f, 20f, 6f)
                verticalLineTo(20f)
                curveTo(20f, 21.1f, 19.1f, 22f, 18f, 22f)
                horizontalLineTo(6f)
                curveTo(4.9f, 22f, 4f, 21.1f, 4f, 20f)
                verticalLineTo(6f)
                curveTo(4f, 4.9f, 4.9f, 4f, 6f, 4f)
                horizontalLineTo(8f)
                verticalLineTo(3f)
                curveTo(8f, 2.45f, 8.45f, 2f, 9f, 2f)
                close()
                moveTo(10f, 4f)
                verticalLineTo(6f)
                horizontalLineTo(14f)
                verticalLineTo(4f)
                horizontalLineTo(10f)
                close()
                moveTo(6f, 6f)
                verticalLineTo(20f)
                horizontalLineTo(18f)
                verticalLineTo(6f)
                horizontalLineTo(16f)
                verticalLineTo(8f)
                horizontalLineTo(8f)
                verticalLineTo(6f)
                horizontalLineTo(6f)
                close()
                moveTo(8f, 11f)
                horizontalLineTo(16f)
                verticalLineTo(13f)
                horizontalLineTo(8f)
                verticalLineTo(11f)
                close()
                moveTo(8f, 15f)
                horizontalLineTo(14f)
                verticalLineTo(17f)
                horizontalLineTo(8f)
                verticalLineTo(15f)
                close()
            }
        }.build()

        return _clipboardReportIcon!!
    }

private var _clipboardReportIcon: ImageVector? = null

private data class ScreenChrome(
    val title: String,
    val subtitle: String? = null,
    val canNavigateBack: Boolean
)

private fun BlindlyNavKey.isTopLevelDestination(): Boolean {
    return this == BlindlyNavKey.ProjectHomeKey ||
        this == BlindlyNavKey.ProjectDetailsKey ||
        this == BlindlyNavKey.SettingsKey
}

private fun BlindlyNavKey.screenChrome(state: BlindlyUiState): ScreenChrome {
    return when (this) {
        BlindlyNavKey.ProjectListKey -> ScreenChrome(
            title = "Projects",
            subtitle = "Homes and jobs",
            canNavigateBack = false
        )

        BlindlyNavKey.ProjectHomeKey -> ScreenChrome(
            title = "Blindly",
            subtitle = state.project.name,
            canNavigateBack = false
        )

        BlindlyNavKey.ProjectDetailsKey -> ScreenChrome(
            title = "Measurement Report",
            subtitle = state.project.name,
            canNavigateBack = false
        )

        BlindlyNavKey.SettingsKey -> ScreenChrome(
            title = "Settings",
            subtitle = "App preferences",
            canNavigateBack = false
        )

        BlindlyNavKey.ReviewKey -> ScreenChrome(
            title = "Review Measurements",
            subtitle = "Whole-house checklist",
            canNavigateBack = true
        )

        is BlindlyNavKey.RoomsKey -> {
            val floor = state.floors.firstOrNull { it.id == floorId }
            ScreenChrome(
                title = floor?.name ?: "Rooms",
                subtitle = "Rooms",
                canNavigateBack = true
            )
        }

        is BlindlyNavKey.WindowsKey -> {
            val room = state.rooms.firstOrNull { it.id == roomId }
            val floor = room?.let { currentRoom ->
                state.floors.firstOrNull { it.id == currentRoom.floorId }
            }

            ScreenChrome(
                title = room?.name ?: "Windows",
                subtitle = floor?.name,
                canNavigateBack = true
            )
        }

        is BlindlyNavKey.MeasurementKey -> {
            val window = state.windows.firstOrNull { it.id == windowId }
            val room = window?.let { currentWindow ->
                state.rooms.firstOrNull { it.id == currentWindow.roomId }
            }

            ScreenChrome(
                title = window?.label ?: "Measurement",
                subtitle = room?.name?.let { "$it • Inside Mount" } ?: "Inside Mount",
                canNavigateBack = true
            )
        }
    }
}
