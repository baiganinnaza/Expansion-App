package com.example.expansionapp.domain.repositories

import com.example.expansionapp.domain.models.MiniApp
import kotlinx.coroutines.flow.Flow
import java.io.File

interface MiniAppRepository {
    fun getAllMiniApps(): Flow<List<MiniApp>>
    suspend fun getMiniAppById(id: String): MiniApp?
    suspend fun saveMiniApp(miniApp: MiniApp): Boolean
    suspend fun updateMiniApp(miniApp: MiniApp): Boolean
    suspend fun deleteMiniApp(id: String): Boolean
    suspend fun exportMiniApp(id: String, outputPath: String): File?
    suspend fun importMiniApp(file: File): MiniApp?
    fun searchMiniApps(query: String): Flow<List<MiniApp>>
    suspend fun getMiniAppsByType(type: String): List<MiniApp>
}