package com.sukajee.blindly.data.local.database

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.sukajee.blindly.data.local.dao.BlindlyDao
import com.sukajee.blindly.data.local.entity.FloorEntity
import com.sukajee.blindly.data.local.entity.ProjectEntity
import com.sukajee.blindly.data.local.entity.RoomEntity
import com.sukajee.blindly.data.local.entity.WindowEntity

@Database(
    entities = [
        ProjectEntity::class,
        FloorEntity::class,
        RoomEntity::class,
        WindowEntity::class
    ],
    version = 2,
    exportSchema = true
)
abstract class BlindlyDatabase : RoomDatabase() {
    abstract fun blindlyDao(): BlindlyDao

    companion object {
        const val DEFAULT_PROJECT_ID = "default-project"

        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS projects (
                        id TEXT NOT NULL PRIMARY KEY,
                        name TEXT NOT NULL,
                        sortOrder INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    INSERT OR IGNORE INTO projects (id, name, sortOrder)
                    VALUES ('$DEFAULT_PROJECT_ID', 'My Home', 0)
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    ALTER TABLE floors
                    ADD COLUMN projectId TEXT NOT NULL DEFAULT '$DEFAULT_PROJECT_ID'
                    """.trimIndent()
                )
            }
        }
    }
}
