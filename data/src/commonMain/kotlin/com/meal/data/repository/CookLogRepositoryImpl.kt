package com.meal.data.repository

import com.meal.data.datasource.CookLogLocalDataSource
import com.meal.domain.model.CookLogEntry
import com.meal.domain.repository.CookLogRepository
import kotlinx.coroutines.flow.Flow
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid

@OptIn(ExperimentalUuidApi::class)
class CookLogRepositoryImpl(
    private val localDataSource: CookLogLocalDataSource
) : CookLogRepository {

    override fun entries(recipeId: Uuid): Flow<List<CookLogEntry>> = localDataSource.entries(recipeId)

    override suspend fun save(entry: CookLogEntry) {
        localDataSource.save(entry)
    }

    override suspend fun delete(id: Uuid) {
        localDataSource.delete(id)
    }
}
