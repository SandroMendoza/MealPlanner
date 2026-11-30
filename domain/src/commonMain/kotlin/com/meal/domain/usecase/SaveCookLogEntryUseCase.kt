package com.meal.domain.usecase

import com.meal.domain.model.CookLogEntry
import com.meal.domain.repository.CookLogRepository
import kotlin.uuid.ExperimentalUuidApi

/** Records a cooked recipe, or changes an existing entry. A blank note is stored as none. */
@OptIn(ExperimentalUuidApi::class)
class SaveCookLogEntryUseCase(
    private val repository: CookLogRepository
) {
    suspend fun execute(entry: CookLogEntry) {
        repository.save(
            entry.copy(
                rating = entry.rating?.coerceIn(CookLogEntry.MIN_RATING, CookLogEntry.MAX_RATING),
                note = entry.note?.trim()?.takeIf { it.isNotEmpty() }
            )
        )
    }
}
