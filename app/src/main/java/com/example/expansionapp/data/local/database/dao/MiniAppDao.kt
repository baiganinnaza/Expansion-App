package com.example.expansionapp.data.local.database.dao

import androidx.room.*
import com.example.expansionapp.data.local.database.entities.MiniAppEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface MiniAppDao {

    @Query("SELECT * FROM mini_apps ORDER BY lastModified DESC")
    fun getAllMiniApps(): Flow<List<MiniAppEntity>>

    @Query("SELECT * FROM mini_apps WHERE id = :id")
    suspend fun getMiniAppById(id: String): MiniAppEntity?

    @Query("SELECT * FROM mini_apps WHERE type = :type ORDER BY lastModified DESC")
    suspend fun getMiniAppsByType(type: String): List<MiniAppEntity>

    @Query("""
        SELECT * FROM mini_apps 
        WHERE name LIKE '%' || :query || '%' 
        OR description LIKE '%' || :query || '%'
        ORDER BY lastModified DESC
    """)
    fun searchMiniApps(query: String): Flow<List<MiniAppEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMiniApp(miniApp: MiniAppEntity)

    @Update
    suspend fun updateMiniApp(miniApp: MiniAppEntity)

    @Query("DELETE FROM mini_apps WHERE id = :id")
    suspend fun deleteMiniApp(id: String)

    @Query("DELETE FROM mini_apps")
    suspend fun deleteAllMiniApps()

    @Query("SELECT COUNT(*) FROM mini_apps")
    suspend fun getMiniAppCount(): Int

    @Query("SELECT * FROM mini_apps ORDER BY createdAt DESC LIMIT :limit")
    suspend fun getRecentMiniApps(limit: Int): List<MiniAppEntity>
}