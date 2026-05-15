package com.sukajee.blindly.ui.navigation

import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.ui.NavDisplay
import com.sukajee.blindly.core.model.WindowType
import com.sukajee.blindly.ui.MeasurementScreen
import com.sukajee.blindly.ui.ProjectDetailsScreen
import com.sukajee.blindly.ui.ProjectHomeScreen
import com.sukajee.blindly.ui.ReviewScreen
import com.sukajee.blindly.ui.RoomListScreen
import com.sukajee.blindly.ui.WindowListScreen
import com.sukajee.blindly.ui.viewmodel.BlindlyViewModel

@Composable
fun BlindlyNavigation(
    viewModel: BlindlyViewModel
) {
    val state by viewModel.uiState.collectAsState()

    val backStack = rememberNavBackStack(BlindlyNavKey.ProjectHomeKey)

    NavDisplay(
        backStack = backStack,
        onBack = {
            if (backStack.size > 1) {
                backStack.removeLastOrNull()
            }
        },
        transitionSpec = {
            fadeIn(tween(300)) togetherWith fadeOut(tween(300))
        },
        entryProvider = entryProvider {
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
                    onOpenProjectDetails = {
                        backStack.add(BlindlyNavKey.ProjectDetailsKey)
                    }
                )
            }

            entry<BlindlyNavKey.ReviewKey> {
                ReviewScreen(
                    state = state,
                    onBack = {
                        backStack.removeLastOrNull()
                    },
                    onOpenWindow = { window ->
                        backStack.add(BlindlyNavKey.MeasurementKey(window.id))
                    }
                )
            }

            entry<BlindlyNavKey.ProjectDetailsKey> {
                ProjectDetailsScreen(
                    state = state,
                    onBack = {
                        backStack.removeLastOrNull()
                    },
                    onOpenWindow = { window ->
                        backStack.add(BlindlyNavKey.MeasurementKey(window.id))
                    },
                    onExportPdf = {
                        // PDF export comes later.
                    }
                )
            }

            entry<BlindlyNavKey.RoomsKey> { key ->
                val floor = state.floors.firstOrNull { it.id == key.floorId }

                if (floor == null) {
                    MissingDestinationScreen(
                        title = "Floor not found",
                        onBack = {
                            backStack.removeLastOrNull()
                        }
                    )
                } else {
                    RoomListScreen(
                        floor = floor,
                        rooms = state.rooms.filter { it.floorId == floor.id },
                        windows = state.windows,
                        onBack = {
                            backStack.removeLastOrNull()
                        },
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
                        onBack = {
                            backStack.removeLastOrNull()
                        }
                    )
                } else {
                    WindowListScreen(
                        floor = floor,
                        room = room,
                        windows = state.windows.filter { it.roomId == room.id },
                        onBack = {
                            backStack.removeLastOrNull()
                        },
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
                        onBack = {
                            backStack.removeLastOrNull()
                        }
                    )
                } else {
                    MeasurementScreen(
                        window = window,
                        room = room,
                        onBack = {
                            backStack.removeLastOrNull()
                        },
                        onSaveMeasurement = { measurement ->
                            viewModel.saveMeasurement(
                                window = window,
                                measurement = measurement
                            )
                            backStack.removeLastOrNull()
                        },
                        onClearMeasurement = {
                            viewModel.clearMeasurement(window.id)
                            backStack.removeLastOrNull()
                        }
                    )
                }
            }
        }
    )
}