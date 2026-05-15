package com.sukajee.blindly.data.repository

import com.sukajee.blindly.core.measurement.MeasurementValue
import com.sukajee.blindly.core.measurement.WindowMeasurement
import com.sukajee.blindly.core.model.BlindType
import com.sukajee.blindly.core.model.BlindWindow
import com.sukajee.blindly.core.model.Floor
import com.sukajee.blindly.core.model.MountType
import com.sukajee.blindly.core.model.Room
import com.sukajee.blindly.core.model.RoomType
import com.sukajee.blindly.core.model.WindowStatus
import com.sukajee.blindly.core.model.WindowType
import com.sukajee.blindly.data.local.dao.BlindlyDao
import com.sukajee.blindly.data.local.entity.FloorEntity
import com.sukajee.blindly.data.local.entity.RoomEntity
import com.sukajee.blindly.data.local.entity.WindowEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import java.util.UUID

data class BlindlyDatabaseState(
    val floors: List<Floor> = emptyList(),
    val rooms: List<Room> = emptyList(),
    val windows: List<BlindWindow> = emptyList()
)

class BlindlyRepository(
    private val dao: BlindlyDao
) {
    val state: Flow<BlindlyDatabaseState> = combine(
        dao.observeFloors().map { floors -> floors.map { it.toDomain() } },
        dao.observeRooms().map { rooms -> rooms.map { it.toDomain() } },
        dao.observeWindows().map { windows -> windows.map { it.toDomain() } }
    ) { floors, rooms, windows ->
        BlindlyDatabaseState(
            floors = floors,
            rooms = rooms,
            windows = windows
        )
    }

    suspend fun seedDefaultsIfNeeded() {
        if (dao.getFloorCount() == 0) {
            dao.insertFloor(
                FloorEntity(
                    id = newId(),
                    name = "First Floor",
                    sortOrder = 0
                )
            )

            dao.insertFloor(
                FloorEntity(
                    id = newId(),
                    name = "Second Floor",
                    sortOrder = 1
                )
            )
        }
    }

    suspend fun addFloor(name: String, currentFloorCount: Int) {
        dao.insertFloor(
            FloorEntity(
                id = newId(),
                name = name,
                sortOrder = currentFloorCount
            )
        )
    }

    suspend fun addRoom(
        floorId: String,
        name: String,
        currentRoomCountForFloor: Int
    ) {
        dao.insertRoom(
            RoomEntity(
                id = newId(),
                floorId = floorId,
                name = name,
                roomType = RoomType.OTHER.name,
                sortOrder = currentRoomCountForFloor
            )
        )
    }

    suspend fun addStandardWindow(
        roomId: String,
        label: String,
        sortOrder: Int
    ) {
        dao.insertWindow(
            WindowEntity(
                id = newId(),
                roomId = roomId,
                parentWindowId = null,
                label = label,
                windowType = WindowType.STANDARD.name,
                mountType = MountType.INSIDE.name,
                blindType = BlindType.UNDECIDED.name,
                status = WindowStatus.NOT_STARTED.name,
                sortOrder = sortOrder,
                topWidthSixteenths = null,
                middleWidthSixteenths = null,
                bottomWidthSixteenths = null,
                leftHeightSixteenths = null,
                centerHeightSixteenths = null,
                rightHeightSixteenths = null,
                depthSixteenths = null
            )
        )
    }

    suspend fun addBayWindow(
        roomId: String,
        label: String,
        sortOrder: Int,
        panelCount: Int
    ) {
        val safePanelCount = panelCount.coerceIn(2, 10)
        val bayWindowId = newId()

        val bayParent = WindowEntity(
            id = bayWindowId,
            roomId = roomId,
            parentWindowId = null,
            label = label,
            windowType = WindowType.BAY.name,
            mountType = MountType.INSIDE.name,
            blindType = BlindType.UNDECIDED.name,
            status = WindowStatus.NOT_STARTED.name,
            sortOrder = sortOrder,
            topWidthSixteenths = null,
            middleWidthSixteenths = null,
            bottomWidthSixteenths = null,
            leftHeightSixteenths = null,
            centerHeightSixteenths = null,
            rightHeightSixteenths = null,
            depthSixteenths = null
        )

        val panels = buildBayPanelLabels(safePanelCount)
            .mapIndexed { index, panelLabel ->
                WindowEntity(
                    id = newId(),
                    roomId = roomId,
                    parentWindowId = bayWindowId,
                    label = panelLabel,
                    windowType = WindowType.BAY_PANEL.name,
                    mountType = MountType.INSIDE.name,
                    blindType = BlindType.UNDECIDED.name,
                    status = WindowStatus.NOT_STARTED.name,
                    sortOrder = index,
                    topWidthSixteenths = null,
                    middleWidthSixteenths = null,
                    bottomWidthSixteenths = null,
                    leftHeightSixteenths = null,
                    centerHeightSixteenths = null,
                    rightHeightSixteenths = null,
                    depthSixteenths = null
                )
            }

        dao.insertWindows(listOf(bayParent) + panels)
    }

    private fun buildBayPanelLabels(panelCount: Int): List<String> {
        return when (panelCount) {
            2 -> listOf("Left Panel", "Right Panel")
            3 -> listOf("Left Panel", "Center Panel", "Right Panel")
            4 -> listOf("Left Panel", "Left Center Panel", "Right Center Panel", "Right Panel")
            5 -> listOf("Left Panel", "Left Center Panel", "Center Panel", "Right Center Panel", "Right Panel")
            else -> (1..panelCount).map { index -> "Panel $index" }
        }
    }

    suspend fun renameFloor(floorId: String, name: String) {
        dao.updateFloorName(
            floorId = floorId,
            name = name
        )
    }

    suspend fun deleteFloor(floorId: String) {
        val roomIds = dao.getRoomIdsForFloor(floorId)

        if (roomIds.isNotEmpty()) {
            dao.deleteWindowsByRoomIds(roomIds)
        }

        dao.deleteRoomsByFloorId(floorId)
        dao.deleteFloor(floorId)
    }

    suspend fun renameRoom(roomId: String, name: String) {
        dao.updateRoomName(
            roomId = roomId,
            name = name
        )
    }

    suspend fun deleteRoom(roomId: String) {
        dao.deleteWindowsByRoomId(roomId)
        dao.deleteRoom(roomId)
    }

    suspend fun renameWindow(windowId: String, label: String) {
        dao.updateWindowLabel(
            windowId = windowId,
            label = label
        )
    }

    suspend fun deleteWindow(windowId: String) {
        dao.deleteWindowAndChildren(windowId)
    }

    suspend fun clearMeasurement(windowId: String) {
        dao.clearWindowMeasurement(
            windowId = windowId,
            status = WindowStatus.NOT_STARTED.name
        )
    }

    suspend fun saveMeasurement(
        window: BlindWindow,
        measurement: WindowMeasurement,
        status: WindowStatus
    ) {
        dao.insertWindow(
            WindowEntity(
                id = window.id,
                roomId = window.roomId,
                parentWindowId = window.parentWindowId,
                label = window.label,
                windowType = window.windowType.name,
                mountType = window.mountType.name,
                blindType = window.blindType.name,
                status = status.name,
                sortOrder = window.sortOrder,
                topWidthSixteenths = measurement.topWidth?.totalSixteenths,
                middleWidthSixteenths = measurement.middleWidth?.totalSixteenths,
                bottomWidthSixteenths = measurement.bottomWidth?.totalSixteenths,
                leftHeightSixteenths = measurement.leftHeight?.totalSixteenths,
                centerHeightSixteenths = measurement.centerHeight?.totalSixteenths,
                rightHeightSixteenths = measurement.rightHeight?.totalSixteenths,
                depthSixteenths = measurement.depth?.totalSixteenths
            )
        )
    }

    private fun FloorEntity.toDomain(): Floor {
        return Floor(
            id = id,
            projectId = "default-project",
            name = name,
            sortOrder = sortOrder
        )
    }

    private fun RoomEntity.toDomain(): Room {
        return Room(
            id = id,
            floorId = floorId,
            name = name,
            roomType = runCatching { RoomType.valueOf(roomType) }.getOrDefault(RoomType.OTHER),
            sortOrder = sortOrder
        )
    }

    private fun WindowEntity.toDomain(): BlindWindow {
        return BlindWindow(
            id = id,
            roomId = roomId,
            parentWindowId = parentWindowId,
            label = label,
            windowType = runCatching { WindowType.valueOf(windowType) }.getOrDefault(WindowType.OTHER),
            mountType = runCatching { MountType.valueOf(mountType) }.getOrDefault(MountType.INSIDE),
            blindType = runCatching { BlindType.valueOf(blindType) }.getOrDefault(BlindType.UNDECIDED),
            status = runCatching { WindowStatus.valueOf(status) }.getOrDefault(WindowStatus.NOT_STARTED),
            sortOrder = sortOrder,
            measurement = WindowMeasurement(
                topWidth = topWidthSixteenths?.let { MeasurementValue(it) },
                middleWidth = middleWidthSixteenths?.let { MeasurementValue(it) },
                bottomWidth = bottomWidthSixteenths?.let { MeasurementValue(it) },
                leftHeight = leftHeightSixteenths?.let { MeasurementValue(it) },
                centerHeight = centerHeightSixteenths?.let { MeasurementValue(it) },
                rightHeight = rightHeightSixteenths?.let { MeasurementValue(it) },
                depth = depthSixteenths?.let { MeasurementValue(it) }
            )
        )
    }

    private fun newId(): String {
        return UUID.randomUUID().toString()
    }
}