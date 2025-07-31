//Save Mini App Use Case

package com.example.expansionapp.domain.usecases

import com.example.expansionapp.domain.models.MiniApp
import com.example.expansionapp.domain.repositories.MiniAppRepository
import javax.inject.Inject

class SaveMAUC @Inject constructor(
    private val miniAppRepository: MiniAppRepository
) {
    suspend operator fun invoke(miniApp: MiniApp): Result<Boolean> {
        return try {
            val success = miniAppRepository.saveMiniApp(miniApp)
            if (success) {
                Result.success(true)
            } else {
                Result.failure(Exception("Failed to save mini app"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}