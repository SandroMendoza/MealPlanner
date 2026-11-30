package com.meal.domain.usecase

import com.meal.domain.repository.CookLogRepository
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid

@OptIn(ExperimentalUuidApi::class)
class DeleteCookLogEntryUseCase(
    private val repository: CookLogRepository
) {
    suspend fun execute(id: Uuid) = repository.delete(id)
}
