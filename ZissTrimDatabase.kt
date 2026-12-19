package com.zisstrim.app.data.local

import android.content.Context
import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "projects")
data class ProjectEntity(
    @PrimaryKey val id: String,
    val title: String,
    val aspectRatio: String,
    val thumbnailPath: String?,
    val durationMs: Long,
    val documentJson: String,
    val isDraft: Boolean,
    val updatedAtEpochMs: Long
)

@Dao
interface ProjectDao {
    @Query("SELECT * FROM projects ORDER BY updatedAtEpochMs DESC")
    fun observeAll(): Flow<List<ProjectEntity>>

    @Query("SELECT * FROM projects WHERE id = :id LIMIT 1")
    suspend fun getById(id: String): ProjectEntity?

    @Upsert
    suspend fun upsert(project: ProjectEntity)

    @Query("UPDATE projects SET title = :newTitle, updatedAtEpochMs = :updatedAt WHERE id = :id")
    suspend fun rename(id: String, newTitle: String, updatedAt: Long = System.currentTimeMillis())

    @Query("DELETE FROM projects WHERE id = :id")
    suspend fun deleteById(id: String)
}

@Entity(tableName = "export_history")
data class ExportHistoryEntity(
    @PrimaryKey val id: String,
    val projectId: String,
    val fileName: String,
    val width: Int,
    val height: Int,
    val fps: Int,
    val codec: String,
    val sizeBytes: Long,
    val exportedAtEpochMs: Long
)

@Dao
interface ExportHistoryDao {
    @Query("SELECT * FROM export_history WHERE projectId = :projectId ORDER BY exportedAtEpochMs DESC")
    fun observeForProject(projectId: String): Flow<List<ExportHistoryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entry: ExportHistoryEntity)

    @Query("DELETE FROM export_history WHERE projectId = :projectId")
    suspend fun deleteForProject(projectId: String)
}

@Database(
    entities = [ProjectEntity::class, ExportHistoryEntity::class],
    version = 2,
    exportSchema = false
)
abstract class ZissTrimDatabase : RoomDatabase() {
    abstract fun projectDao(): ProjectDao
    abstract fun exportHistoryDao(): ExportHistoryDao

    companion object {
        @Volatile
        private var INSTANCE: ZissTrimDatabase? = null

        fun getInstance(context: Context): ZissTrimDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    ZissTrimDatabase::class.java,
                    "zisstrim.db"
                ).fallbackToDestructiveMigration().build().also { INSTANCE = it }
            }
        }
    }
}
