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
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class BlindlyUiState(
    val projects: List<Project> = emptyList(),
    val selectedProjectId: String? = null,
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

    private val selectedProjectId = MutableStateFlow<String?>(null)

    val uiState: StateFlow<BlindlyUiState> = combine(
        repository.state,
        selectedProjectId
    ) { databaseState, selectedId ->
        val selectedProject = databaseState.projects.firstOrNull { it.id == selectedId }
            ?: databaseState.projects.firstOrNull()
            ?: BlindlyUiState().project

        val projectFloors = databaseState.floors
            .filter { it.projectId == selectedProject.id }
            .sortedBy { it.sortOrder }
        val floorIds = projectFloors.map { it.id }.toSet()
        val projectRooms = databaseState.rooms
            .filter { it.floorId in floorIds }
            .sortedBy { it.sortOrder }
        val roomIds = projectRooms.map { it.id }.toSet()
        val projectWindows = databaseState.windows
            .filter { it.roomId in roomIds }
            .sortedBy { it.sortOrder }

        BlindlyUiState(
            projects = databaseState.projects,
            selectedProjectId = selectedProject.id.takeIf { databaseState.projects.isNotEmpty() },
            project = selectedProject,
            floors = projectFloors,
            rooms = projectRooms,
            windows = projectWindows
        )
    }
        .map { uiState ->
            if (selectedProjectId.value == null && uiState.selectedProjectId != null) {
                selectedProjectId.value = uiState.selectedProjectId
            }

            uiState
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

    fun selectProject(projectId: String) {
        selectedProjectId.value = projectId
    }

    fun addProject(name: String) {
        viewModelScope.launch {
            val projectId = repository.addProject(
                name = name,
                currentProjectCount = uiState.value.projects.size
            )
            selectedProjectId.value = projectId
        }
    }

    fun renameProject(projectId: String, name: String) {
        viewModelScope.launch {
            repository.renameProject(
                projectId = projectId,
                name = name
            )
        }
    }

    fun deleteProject(projectId: String) {
        viewModelScope.launch {
            repository.deleteProject(projectId)
            selectedProjectId.update { currentId ->
                if (currentId == projectId) null else currentId
            }
        }
    }

    fun addFloor(name: String) {
        viewModelScope.launch {
            repository.addFloor(
                projectId = uiState.value.project.id,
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
