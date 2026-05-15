package com.sukajee.blindly.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sukajee.blindly.core.measurement.MeasurementValidator
import com.sukajee.blindly.core.measurement.WindowMeasurement
import com.sukajee.blindly.core.model.BlindWindow
import com.sukajee.blindly.core.model.Floor
import com.sukajee.blindly.core.model.Project
import com.sukajee.blindly.core.model.Room
import com.sukajee.blindly.core.model.WindowStatus
import com.sukajee.blindly.data.repository.BlindlyRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class BlindlyUiState(
    val project: Project = Project(
        id = "default-project",
        name = "My Home"
    ),
    val floors: List<Floor> = emptyList(),
    val rooms: List<Room> = emptyList(),
    val windows: List<BlindWindow> = emptyList()
)

class BlindlyViewModel(
    private val repository: BlindlyRepository
) : ViewModel() {

    val uiState: StateFlow<BlindlyUiState> = repository.state
        .map { databaseState ->
            BlindlyUiState(
                floors = databaseState.floors,
                rooms = databaseState.rooms,
                windows = databaseState.windows
            )
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = BlindlyUiState()
        )

    init {
        viewModelScope.launch {
            repository.seedDefaultsIfNeeded()
        }
    }

    fun addFloor(name: String) {
        viewModelScope.launch {
            repository.addFloor(
                name = name,
                currentFloorCount = uiState.value.floors.size
            )
        }
    }

    fun addRoom(floorId: String, name: String) {
        viewModelScope.launch {
            val roomCountForFloor = uiState.value.rooms.count { it.floorId == floorId }

            repository.addRoom(
                floorId = floorId,
                name = name,
                currentRoomCountForFloor = roomCountForFloor
            )
        }
    }

    fun addStandardWindow(roomId: String) {
        viewModelScope.launch {
            val count = uiState.value.windows.count {
                it.roomId == roomId && it.parentWindowId == null
            } + 1

            repository.addStandardWindow(
                roomId = roomId,
                label = "Window $count",
                sortOrder = count
            )
        }
    }

    fun addBayWindow(
        roomId: String,
        panelCount: Int
    ) {
        viewModelScope.launch {
            val count = uiState.value.windows.count {
                it.roomId == roomId && it.parentWindowId == null
            } + 1

            repository.addBayWindow(
                roomId = roomId,
                label = "Bay Window $count",
                sortOrder = count,
                panelCount = panelCount
            )
        }
    }

    fun saveMeasurement(
        window: BlindWindow,
        measurement: WindowMeasurement
    ) {
        viewModelScope.launch {
            val warnings = MeasurementValidator.validateInsideMount(measurement)

            val status = if (warnings.isEmpty()) {
                WindowStatus.READY_TO_ORDER
            } else {
                WindowStatus.NEEDS_REVIEW
            }

            repository.saveMeasurement(
                window = window,
                measurement = measurement,
                status = status
            )
        }
    }

    fun renameFloor(floorId: String, name: String) {
        viewModelScope.launch {
            repository.renameFloor(
                floorId = floorId,
                name = name
            )
        }
    }

    fun deleteFloor(floorId: String) {
        viewModelScope.launch {
            repository.deleteFloor(floorId)
        }
    }

    fun renameRoom(roomId: String, name: String) {
        viewModelScope.launch {
            repository.renameRoom(
                roomId = roomId,
                name = name
            )
        }
    }

    fun deleteRoom(roomId: String) {
        viewModelScope.launch {
            repository.deleteRoom(roomId)
        }
    }

    fun renameWindow(windowId: String, label: String) {
        viewModelScope.launch {
            repository.renameWindow(
                windowId = windowId,
                label = label
            )
        }
    }

    fun deleteWindow(windowId: String) {
        viewModelScope.launch {
            repository.deleteWindow(windowId)
        }
    }

    fun clearMeasurement(windowId: String) {
        viewModelScope.launch {
            repository.clearMeasurement(windowId)
        }
    }
}