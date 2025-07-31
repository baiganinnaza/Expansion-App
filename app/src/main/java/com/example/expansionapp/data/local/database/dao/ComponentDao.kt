package com.example.expansionapp.data.local.database.dao

import androidx.room.*
import com.example.expansionapp.data.local.database.entities.ComponentEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ComponentDao {

    @Query("SELECT * FROM components WHERE appId = :appId")
    suspend fun getComponentsForApp(appId: String): List<ComponentEntity>

    @Query("SELECT * FROM components WHERE id = :componentId")
    suspend fun getComponentById(componentId: String): ComponentEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertComponent(component: ComponentEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertComponents(components: List<ComponentEntity>)

    @Update
    suspend fun updateComponent(component: ComponentEntity)

    @Query("DELETE FROM components WHERE id = :componentId")
    suspend fun deleteComponent(componentId: String)

    @Query("DELETE FROM components WHERE appId = :appId")
    suspend fun deleteComponentsForApp(appId: String)

    @Query("SELECT * FROM components WHERE appId = :appId AND type = :type")
    suspend fun getComponentsByType(appId: String, type: String): List<ComponentEntity>

    @Query("SELECT COUNT(*) FROM components WHERE appId = :appId")
    suspend fun getComponentCount(appId: String): Int
}