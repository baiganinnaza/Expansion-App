// Load Mini App Use Case

package com.example.expansionapp.domain.usecases

import com.example.expansionapp.domain.models.MiniApp
import com.example.expansionapp.domain.repositories.MiniAppRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class LoadMAUC @Inject constructor(
    private val miniAppRepository: MiniAppRepository
) {
    fun getAllMiniApps(): Flow<List<MiniApp>> {
        return miniAppRepository.getAllMiniApps()
    }

    suspend fun getMiniAppById(id: String): MiniApp? {
        return miniAppRepository.getMiniAppById(id)
    }

    fun searchMiniApps(query: String): Flow<List<MiniApp>> {
        return miniAppRepository.searchMiniApps(query)
    }

    suspend fun getMiniAppsByType(type: String): List<MiniApp> {
        return miniAppRepository.getMiniAppsByType(type)
    }
}