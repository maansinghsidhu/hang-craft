package com.northfield.hangcraft.data.local

import androidx.room.Dao
import androidx.room.Database
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.RoomDatabase
import kotlinx.coroutines.flow.Flow

@Dao
interface WallProjectDao {
    @Query("SELECT * FROM wall_projects ORDER BY updatedAtEpochMs DESC")
    fun observeAll(): Flow<List<WallProjectEntity>>

    @Query("SELECT * FROM wall_projects ORDER BY updatedAtEpochMs DESC")
    suspend fun getAll(): List<WallProjectEntity>

    @Query("SELECT * FROM wall_projects WHERE id = :id LIMIT 1")
    suspend fun getById(id: String): WallProjectEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(entity: WallProjectEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(entities: List<WallProjectEntity>)

    @Query("DELETE FROM wall_projects WHERE id = :id")
    suspend fun deleteById(id: String)

    @Query("SELECT COUNT(*) FROM wall_projects")
    suspend fun count(): Int
}

@Database(
    entities = [WallProjectEntity::class],
    version = 1,
    exportSchema = true,
)
abstract class HangCraftDatabase : RoomDatabase() {
    abstract fun wallProjectDao(): WallProjectDao
}
