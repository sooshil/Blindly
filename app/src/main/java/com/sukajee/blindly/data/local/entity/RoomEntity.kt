package com.sukajee.blindly.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "rooms")
data class RoomEntity(
    @PrimaryKey val id: String,
    val floorId: String,
    val name: String,
    val roomType: String,
    val sortOrder: Int
)