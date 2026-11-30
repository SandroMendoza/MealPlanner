package com.meal.domain.repository

import com.meal.domain.model.CookLogEntry
import kotlinx.coroutines.flow.Flow
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid

@OptIn(ExperimentalUuidApi::class)
interface CookLogRepository {
    /** The times [recipeId] was cooked, newest first. */
    fun entries(recipeId: Uuid): Flow<List<CookLogEntry>>

    /** Adds [entry], or replaces the entry with the same id. */
    suspend fun save(entry: CookLogEntry)

    suspend fun delete(id: Uuid)
}
