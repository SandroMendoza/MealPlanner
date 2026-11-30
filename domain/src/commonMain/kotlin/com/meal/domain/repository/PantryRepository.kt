package com.meal.domain.repository

import com.meal.domain.model.PantryItem
import kotlinx.coroutines.flow.Flow
import kotlinx.datetime.LocalDate
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid

@OptIn(ExperimentalUuidApi::class)
interface PantryRepository {
    fun getPantryItems(): Flow<List<PantryItem>>

    /**
     * Puts the ingredient with each name in the pantry, creating ingredients for names that
     * don't exist yet. Items already in the pantry are left as they are. Returns how many were added.
     */
    suspend fun addItems(names: Collection<String>, addedOn: LocalDate): Int

    suspend fun removeItem(ingredientId: Uuid)

    /** Sets when the item expires; null clears it. */
    suspend fun setExpiry(ingredientId: Uuid, expiresOn: LocalDate?)
}
