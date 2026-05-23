package com.sukajee.blindly.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.sukajee.blindly.data.local.entity.FloorEntity
import com.sukajee.blindly.data.local.entity.ProjectEntity
import com.sukajee.blindly.data.local.entity.RoomEntity
import com.sukajee.blindly.data.local.entity.WindowEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface BlindlyDao {

    @Query("SELECT * FROM projects ORDER BY sortOrder ASC")
    fun observeProjects(): Flow<List<ProjectEntity>>

    @Query("SELECT * FROM floors ORDER BY sortOrder ASC")
    fun observeFloors(): Flow<List<FloorEntity>>

    @Query("SELECT * FROM rooms ORDER BY sortOrder ASC")
    fun observeRooms(): Flow<List<RoomEntity>>

    @Query("SELECT * FROM windows ORDER BY sortOrder ASC")
    fun observeWindows(): Flow<List<WindowEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProject(project: ProjectEntity)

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

    @Query("SELECT COUNT(*) FROM projects")
    suspend fun getProjectCount(): Int

    @Query("SELECT COUNT(*) FROM floors WHERE projectId = :projectId")
    suspend fun getFloorCountForProject(projectId: String): Int

    @Query("UPDATE projects SET name = :name WHERE id = :projectId")
    suspend fun updateProjectName(projectId: String, name: String)

    @Query("DELETE FROM projects WHERE id = :projectId")
    suspend fun deleteProject(projectId: String)

    @Query("SELECT id FROM floors WHERE projectId = :projectId")
    suspend fun getFloorIdsForProject(projectId: String): List<String>

    @Query("DELETE FROM floors WHERE projectId = :projectId")
    suspend fun deleteFloorsByProjectId(projectId: String)

    @Query("UPDATE floors SET name = :name WHERE id = :floorId")
    suspend fun updateFloorName(floorId: String, name: String)

    @Query("DELETE FROM floors WHERE id = :floorId")
    suspend fun deleteFloor(floorId: String)

    @Query("SELECT id FROM rooms WHERE floorId = :floorId")
    suspend fun getRoomIdsForFloor(floorId: String): List<String>

    @Query("SELECT id FROM rooms WHERE floorId IN (:floorIds)")
    suspend fun getRoomIdsForFloors(floorIds: List<String>): List<String>

    @Query("DELETE FROM rooms WHERE floorId = :floorId")
    suspend fun deleteRoomsByFloorId(floorId: String)

    @Query("UPDATE rooms SET name = :name WHERE id = :roomId")
    suspend fun updateRoomName(roomId: String, name: String)

    @Query("DELETE FROM rooms WHERE id = :roomId")
    suspend fun deleteRoom(roomId: String)

    @Query("DELETE FROM windows WHERE roomId IN (:roomIds)")
    suspend fun deleteWindowsByRoomIds(roomIds: List<String>)

    @Query("DELETE FROM windows WHERE roomId = :roomId")
    suspend fun deleteWindowsByRoomId(roomId: String)

    @Query("UPDATE windows SET label = :label WHERE id = :windowId")
    suspend fun updateWindowLabel(windowId: String, label: String)

    @Query("DELETE FROM windows WHERE id = :windowId OR parentWindowId = :windowId")
    suspend fun deleteWindowAndChildren(windowId: String)

    @Query("""
    UPDATE windows 
    SET 
        status = :status,
        topWidthSixteenths = NULL,
        middleWidthSixteenths = NULL,
        bottomWidthSixteenths = NULL,
        leftHeightSixteenths = NULL,
        centerHeightSixteenths = NULL,
        rightHeightSixteenths = NULL,
        depthSixteenths = NULL
    WHERE id = :windowId
""")
    suspend fun clearWindowMeasurement(
        windowId: String,
        status: String
    )
}
