package com.example.expansionapp.domain.usecases

import com.example.expansionapp.ai.agent.SystemAgent
import com.example.expansionapp.domain.models.AIResponse
import com.example.expansionapp.domain.models.UserRequest
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class ProcessUserInputUseCase @Inject constructor(
    private val systemAgent: SystemAgent
) {
    suspend operator fun invoke(request: UserRequest): Flow<AIResponse> {
        return systemAgent.processUserRequest(request)
    }
}