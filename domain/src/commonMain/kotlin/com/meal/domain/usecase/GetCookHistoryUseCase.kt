package com.meal.domain.usecase

import com.meal.domain.model.CookHistory
import com.meal.domain.repository.CookLogRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid

@OptIn(ExperimentalUuidApi::class)
class GetCookHistoryUseCase(
    private val repository: CookLogRepository
) {
    fun execute(recipeId: Uuid): Flow<CookHistory> = repository.entries(recipeId).map { CookHistory(it) }
}
