package com.expansion.domain.usecases

import com.example.expansionapp.ai.agent.SystemAgent
import com.expansion.domain.models.AIResponse
import com.expansion.domain.models.UserRequest
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class ProcessUserInputUseCase @Inject constructor(
    private val systemAgent: SystemAgent
) {
    suspend operator fun invoke(request: UserRequest): Flow<AIResponse> {
        return systemAgent.processUserRequest(request)
    }
}