package com.sukajee.blindly.core.model

import com.sukajee.blindly.core.measurement.WindowMeasurement

data class Project(
    val id: String,
    val name: String
)

data class Floor(
    val id: String,
    val projectId: String,
    val name: String,
    val sortOrder: Int
)

data class Room(
    val id: String,
    val floorId: String,
    val name: String,
    val roomType: RoomType = RoomType.OTHER,
    val sortOrder: Int
)

data class BlindWindow(
    val id: String,
    val roomId: String,
    val parentWindowId: String? = null,
    val label: String,
    val windowType: WindowType,
    val mountType: MountType = MountType.INSIDE,
    val blindType: BlindType = BlindType.UNDECIDED,
    val status: WindowStatus = WindowStatus.NOT_STARTED,
    val sortOrder: Int,
    val measurement: WindowMeasurement = WindowMeasurement()
)

enum class RoomType {
    LIVING_ROOM,
    KITCHEN,
    DINING_ROOM,
    PRIMARY_BEDROOM,
    BEDROOM,
    BATHROOM,
    OFFICE,
    LAUNDRY,
    GAME_ROOM,
    GARAGE,
    OTHER
}

enum class WindowType {
    STANDARD,
    BAY,
    BAY_PANEL,
    PATIO_DOOR,
    OTHER
}

enum class MountType {
    INSIDE,
    OUTSIDE,
    UNDECIDED
}

enum class BlindType {
    FAUX_WOOD,
    WOOD,
    CELLULAR_SHADE,
    ROLLER_SHADE,
    ROMAN_SHADE,
    MINI_BLIND,
    VERTICAL_BLIND,
    UNDECIDED
}

enum class WindowStatus {
    NOT_STARTED,
    IN_PROGRESS,
    MEASURED,
    NEEDS_REVIEW,
    READY_TO_ORDER,
    ORDERED,
    INSTALLED
}