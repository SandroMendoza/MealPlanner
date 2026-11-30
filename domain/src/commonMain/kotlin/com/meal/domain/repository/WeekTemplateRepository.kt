package com.meal.domain.repository

import com.meal.domain.model.WeekTemplate
import kotlinx.coroutines.flow.Flow
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid

@OptIn(ExperimentalUuidApi::class)
interface WeekTemplateRepository {
    /** Every saved template, sorted by name. */
    fun templates(): Flow<List<WeekTemplate>>
    suspend fun add(template: WeekTemplate)
    suspend fun rename(id: Uuid, name: String)
    suspend fun delete(id: Uuid)
}
