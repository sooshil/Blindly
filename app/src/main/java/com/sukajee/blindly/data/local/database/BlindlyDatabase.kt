package com.sukajee.blindly.data.local.database

import androidx.room.Database
import androidx.room.RoomDatabase
import com.sukajee.blindly.data.local.dao.BlindlyDao
import com.sukajee.blindly.data.local.entity.FloorEntity
import com.sukajee.blindly.data.local.entity.RoomEntity
import com.sukajee.blindly.data.local.entity.WindowEntity

@Database(
    entities = [
        FloorEntity::class,
        RoomEntity::class,
        WindowEntity::class
    ],
    version = 1,
    exportSchema = true
)
abstract class BlindlyDatabase : RoomDatabase() {
    abstract fun blindlyDao(): BlindlyDao
}