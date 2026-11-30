package com.meal.data.repository

import com.meal.data.datasource.WeekTemplateLocalDataSource
import com.meal.domain.model.WeekTemplate
import com.meal.domain.repository.WeekTemplateRepository
import kotlinx.coroutines.flow.Flow
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid

@OptIn(ExperimentalUuidApi::class)
class WeekTemplateRepositoryImpl(
    private val localDataSource: WeekTemplateLocalDataSource
) : WeekTemplateRepository {

    override fun templates(): Flow<List<WeekTemplate>> = localDataSource.templates

    override suspend fun add(template: WeekTemplate) {
        localDataSource.add(template)
    }

    override suspend fun rename(id: Uuid, name: String) {
        localDataSource.rename(id, name)
    }

    override suspend fun delete(id: Uuid) {
        localDataSource.delete(id)
    }
}
