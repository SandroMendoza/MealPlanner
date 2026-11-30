package com.meal.presentation.fakes

import com.meal.domain.model.WeekTemplate
import com.meal.domain.repository.WeekTemplateRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid

@OptIn(ExperimentalUuidApi::class)
class FakeWeekTemplateRepository : WeekTemplateRepository {
    val saved = MutableStateFlow<List<WeekTemplate>>(emptyList())

    override fun templates(): Flow<List<WeekTemplate>> = saved

    override suspend fun add(template: WeekTemplate) {
        saved.value = saved.value + template
    }

    override suspend fun rename(id: Uuid, name: String) {
        saved.value = saved.value.map { if (it.id == id) it.copy(name = name) else it }
    }

    override suspend fun delete(id: Uuid) {
        saved.value = saved.value.filterNot { it.id == id }
    }
}
