package com.meal.presentation.fakes

import com.meal.domain.model.CookLogEntry
import com.meal.domain.repository.CookLogRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid

@OptIn(ExperimentalUuidApi::class)
class FakeCookLogRepository : CookLogRepository {
    val entries = MutableStateFlow<List<CookLogEntry>>(emptyList())

    override fun entries(recipeId: Uuid): Flow<List<CookLogEntry>> =
        entries.map { all -> all.filter { it.recipeId == recipeId }.sortedByDescending { it.cookedOn } }

    override suspend fun save(entry: CookLogEntry) {
        entries.value = entries.value.filterNot { it.id == entry.id } + entry
    }

    override suspend fun delete(id: Uuid) {
        entries.value = entries.value.filterNot { it.id == id }
    }
}
