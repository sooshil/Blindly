package com.sukajee.blindly.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.sukajee.blindly.data.local.entity.FloorEntity
import com.sukajee.blindly.data.local.entity.RoomEntity
import com.sukajee.blindly.data.local.entity.WindowEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface BlindlyDao {

    @Query("SELECT * FROM floors ORDER BY sortOrder ASC")
    fun observeFloors(): Flow<List<FloorEntity>>

    @Query("SELECT * FROM rooms ORDER BY sortOrder ASC")
    fun observeRooms(): Flow<List<RoomEntity>>

    @Query("SELECT * FROM windows ORDER BY sortOrder ASC")
    fun observeWindows(): Flow<List<WindowEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFloor(floor: FloorEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRoom(room: RoomEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWindow(window: WindowEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWindows(windows: List<WindowEntity>)

    @Update
    suspend fun updateWindow(window: WindowEntity)

    @Query("SELECT COUNT(*) FROM floors")
    suspend fun getFloorCount(): Int
}