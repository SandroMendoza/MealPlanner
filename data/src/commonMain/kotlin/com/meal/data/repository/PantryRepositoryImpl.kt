package com.meal.data.repository

import com.meal.data.datasource.PantryLocalDataSource
import com.meal.domain.model.PantryItem
import com.meal.domain.repository.PantryRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.datetime.LocalDate
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid

@OptIn(ExperimentalUuidApi::class)
class PantryRepositoryImpl(private val localDataSource: PantryLocalDataSource) : PantryRepository {

    override fun getPantryItems(): Flow<List<PantryItem>> = localDataSource.items

    override suspend fun addItems(names: Collection<String>, addedOn: LocalDate): Int =
        localDataSource.addItems(names, addedOn)

    override suspend fun removeItem(ingredientId: Uuid) = localDataSource.removeItem(ingredientId)

    override suspend fun setExpiry(ingredientId: Uuid, expiresOn: LocalDate?) = localDataSource.setExpiry(ingredientId, expiresOn)
}
