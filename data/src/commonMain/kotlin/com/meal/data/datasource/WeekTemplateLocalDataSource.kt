package com.meal.data.datasource

import app.cash.sqldelight.coroutines.asFlow
import app.cash.sqldelight.coroutines.mapToList
import com.meal.data.db.MealPlannerDatabase
import com.meal.domain.model.WeekTemplate
import com.meal.domain.model.WeekTemplateMeal
import com.meal.domain.model.enums.MealType
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid

@OptIn(ExperimentalUuidApi::class)
class WeekTemplateLocalDataSource(
    private val database: MealPlannerDatabase,
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO
) {
    private val queries = database.weekTemplateQueries

    // One row per template meal, plus one row with null meal columns for a template without meals.
    val templates: Flow<List<WeekTemplate>> =
        queries.selectTemplatesWithMeals()
            .asFlow()
            .mapToList(ioDispatcher)
            .map { rows ->
                rows.groupBy { it.id }.map { (id, templateRows) ->
                    WeekTemplate(
                        id = Uuid.parse(id),
                        name = templateRows.first().name,
                        meals = templateRows.mapNotNull { row ->
                            val dayOffset = row.dayOffset ?: return@mapNotNull null
                            val mealType = MealType.entries.firstOrNull { it.name == row.mealType } ?: return@mapNotNull null
                            val recipeId = row.recipeId ?: return@mapNotNull null
                            WeekTemplateMeal(dayOffset.toInt(), mealType, Uuid.parse(recipeId), row.servings?.toInt())
                        }
                    )
                }
            }

    suspend fun add(template: WeekTemplate) = withContext(ioDispatcher) {
        database.transaction {
            val id = template.id.toString()
            queries.insertTemplate(id, template.name)
            template.meals.forEach { meal ->
                queries.insertTemplateMeal(
                    id,
                    meal.dayOffset.toLong(),
                    meal.mealType.name,
                    meal.recipeId.toString(),
                    meal.servings?.toLong()
                )
            }
        }
    }

    suspend fun rename(id: Uuid, name: String) = withContext(ioDispatcher) {
        queries.renameTemplate(name = name, id = id.toString())
    }

    suspend fun delete(id: Uuid) = withContext(ioDispatcher) {
        database.transaction {
            queries.deleteTemplateMeals(id.toString())
            queries.deleteTemplate(id.toString())
        }
    }
}
