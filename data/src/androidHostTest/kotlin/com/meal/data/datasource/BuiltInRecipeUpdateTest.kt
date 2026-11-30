package com.meal.data.datasource

import app.cash.sqldelight.driver.jdbc.sqlite.JdbcSqliteDriver
import com.meal.data.db.MealPlannerDatabase
import com.meal.data.inMemoryDatabase
import com.meal.data.model.RecipeDto
import com.meal.data.repository.RecipeRepositoryImpl
import com.meal.domain.model.Ingredient
import com.meal.domain.model.Instruction
import com.meal.domain.model.RecipeIngredient
import com.meal.domain.model.enums.Cuisine
import com.meal.domain.model.enums.FoodCategory
import com.meal.domain.model.enums.MealType
import com.meal.domain.model.enums.MeasurementUnit
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertTrue
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid

@OptIn(ExperimentalUuidApi::class)
class BuiltInRecipeUpdateTest {

    private var adoboMinutes = 60
    private var adoboSteps = listOf("Marinate", "Simmer")
    private var adoboPrepAhead: String? = null

    private fun builtIns(): List<RecipeDto> = listOf(
        builtIn("Chicken Adobo", "adobo", adoboMinutes, adoboSteps).copy(prepAhead = adoboPrepAhead),
        builtIn("Pancit Canton", "pancit", 30, listOf("Boil", "Fry")),
    )

    private val database = inMemoryDatabase()
    private val repository = RecipeRepositoryImpl(RecipeLocalDataSource(database, Dispatchers.Unconfined, ::builtIns))

    private fun builtIn(name: String, image: String, minutes: Int, steps: List<String>) = RecipeDto(
        id = Uuid.random(),
        name = name,
        description = "$name description",
        categories = setOf(FoodCategory.MAIN_DISH),
        preparationTimeMinutes = minutes,
        servings = 4,
        imageUrl = "seed:$image.webp",
        ingredients = listOf(RecipeIngredient(Uuid.random(), Ingredient(Uuid.random(), "Garlic"), 3.0, MeasurementUnit.CLOVE)),
        instructions = steps.mapIndexed { index, step -> Instruction(index + 1, step) },
        isUserCreated = false,
        cuisines = setOf(Cuisine.FILIPINO),
        mealTypes = setOf(MealType.DINNER)
    )

    private suspend fun recipeNamed(name: String) =
        assertNotNull(repository.getAllRecipes().first().firstOrNull { it.name == name })

    @Test
    fun uneditedBuiltInRecipeGetsTheNewBuiltInContentAndKeepsItsIdAndFavourite() = runTest {
        val before = recipeNamed("Chicken Adobo")
        repository.setFavorite(before.id, true)

        adoboMinutes = 75
        adoboSteps = listOf("Marinate", "Sear", "Simmer")
        val after = recipeNamed("Chicken Adobo")

        assertEquals(before.id, after.id)
        assertTrue(after.isFavorite)
        assertEquals(75, after.preparationTimeMinutes)
        assertEquals(listOf("Marinate", "Sear", "Simmer"), after.instructions.map { it.description })
        assertEquals(listOf("Garlic"), after.ingredients.map { it.ingredient.name })
    }

    @Test
    fun aPrepNoteAddedToABuiltInRecipeReachesTheStoredRecipe() = runTest {
        val before = recipeNamed("Chicken Adobo")
        assertEquals(null, before.prepAhead)

        adoboPrepAhead = "Marinate the chicken overnight."
        val after = recipeNamed("Chicken Adobo")

        assertEquals(before.id, after.id)
        assertEquals("Marinate the chicken overnight.", after.prepAhead)
    }

    @Test
    fun twoStoredCopiesOfABuiltInRecipeAreBothUpdated() = runTest {
        val original = recipeNamed("Chicken Adobo")
        // The copy has no photo, so it is a different row that still matches the built-in recipe
        // by name, and the duplicate merge leaves it alone.
        val copyId = Uuid.random().toString()
        database.recipeQueries.insertRecipe(
            copyId, original.name, null, "MAIN_DISH", 60, 4, null, 0, null,
            database.recipeQueries.selectRecipeById(original.id.toString()).executeAsOne().builtInFingerprint, null
        )

        adoboPrepAhead = "Marinate the chicken overnight."
        val copies = repository.getAllRecipes().first().filter { it.name == "Chicken Adobo" }

        assertEquals(2, copies.size)
        assertTrue(copies.all { it.prepAhead == "Marinate the chicken overnight." && it.ingredients.size == 1 })
    }

    @Test
    fun aRecipeWithoutAPrepNoteKeepsItsFingerprint() {
        val adobo = builtIn("Chicken Adobo", "adobo", 60, listOf("Marinate", "Simmer"))

        assertEquals(builtInFingerprint(adobo), builtInFingerprint(adobo.copy(prepAhead = null)))
        assertTrue(builtInFingerprint(adobo) != builtInFingerprint(adobo.copy(prepAhead = "Marinate overnight.")))
    }

    @Test
    fun aUsersOwnPrepNoteIsKeptAcrossBuiltInUpdates() = runTest {
        val seeded = recipeNamed("Chicken Adobo")
        repository.updateRecipe(seeded.copy(prepAhead = "Thaw the chicken in the fridge."))

        adoboPrepAhead = "Marinate the chicken overnight."

        assertEquals("Thaw the chicken in the fridge.", recipeNamed("Chicken Adobo").prepAhead)
    }

    @Test
    fun migration14AddsAnEmptyPrepNoteColumn() {
        val driver = JdbcSqliteDriver(JdbcSqliteDriver.IN_MEMORY)
        driver.execute(null, "CREATE TABLE RecipeEntity (id TEXT NOT NULL PRIMARY KEY, name TEXT NOT NULL, description TEXT, category TEXT NOT NULL, preparationTimeMinutes INTEGER NOT NULL, servings INTEGER NOT NULL, imageUrl TEXT, isDeleted INTEGER NOT NULL DEFAULT 0, isFavorite INTEGER NOT NULL DEFAULT 0, isUserCreated INTEGER NOT NULL DEFAULT 1, cuisine TEXT, builtInFingerprint TEXT)", 0)
        driver.execute(null, "INSERT INTO RecipeEntity(id, name, category, preparationTimeMinutes, servings) VALUES ('r', 'Adobo', 'MAIN_DISH', 60, 4)", 0)

        MealPlannerDatabase.Schema.migrate(driver, 14, 15)

        val row = MealPlannerDatabase(driver).recipeQueries.selectRecipeById("r").executeAsOne()
        assertEquals("Adobo", row.name)
        assertEquals(null, row.prepAhead)
    }

    @Test
    fun editedBuiltInRecipeIsLeftAlone() = runTest {
        val seeded = recipeNamed("Chicken Adobo")
        repository.updateRecipe(seeded.copy(servings = 8))

        adoboMinutes = 75
        val after = recipeNamed("Chicken Adobo")

        assertEquals(60, after.preparationTimeMinutes)
        assertEquals(8, after.servings)
    }

    @Test
    fun deletedBuiltInRecipeStaysDeletedAndUnchanged() = runTest {
        val seeded = recipeNamed("Chicken Adobo")
        repository.softDeleteRecipe(seeded.id)

        adoboMinutes = 75
        val names = repository.getAllRecipes().first().map { it.name }

        assertEquals(listOf("Pancit Canton"), names)
        assertEquals(60, assertNotNull(repository.getRecipeById(seeded.id).first()).preparationTimeMinutes)
    }

    @Test
    fun updatePassRunsOnlyWhenTheBuiltInRecipesChange() = runTest {
        repository.getAllRecipes().first()
        val stored = database.recipeQueries.selectBuiltInRecipesFingerprint().executeAsOne()

        repository.getAllRecipes().first()
        assertEquals(stored, database.recipeQueries.selectBuiltInRecipesFingerprint().executeAsOne())

        adoboMinutes = 75
        repository.getAllRecipes().first()
        assertTrue(stored != database.recipeQueries.selectBuiltInRecipesFingerprint().executeAsOne())
    }

    // Stores a second unedited copy of a seeded built-in recipe, as two syncs racing on first
    // launch did, and returns its id.
    private fun storeCopyOf(name: String): String {
        val original = database.recipeQueries.selectUneditedBuiltInRecipes().executeAsList().first { it.name == name }
        val copyId = Uuid.random().toString()
        database.recipeQueries.insertRecipe(
            id = copyId,
            name = original.name,
            description = null,
            category = FoodCategory.MAIN_DISH.name,
            preparationTimeMinutes = 60,
            servings = 4,
            imageUrl = original.imageUrl,
            isUserCreated = 0,
            cuisine = null,
            builtInFingerprint = original.builtInFingerprint,
            prepAhead = null
        )
        return copyId
    }

    @Test
    fun duplicateBuiltInRecipeIsMergedIntoTheFavouriteCopyWithItsMealPlanEntries() = runTest {
        val original = recipeNamed("Chicken Adobo")
        val copyId = storeCopyOf("Chicken Adobo")
        repository.setFavorite(Uuid.parse(copyId), true)
        database.mealSlotQueries.insertSlot("slot-1", "2026-12-01", MealType.DINNER.name, original.id.toString())

        val adobos = repository.getAllRecipes().first().filter { it.name == "Chicken Adobo" }

        assertEquals(listOf(copyId), adobos.map { it.id.toString() })
        assertTrue(adobos.single().isFavorite)
        val slot = database.mealSlotQueries.selectSlotsForWeek("2026-12-01", "2026-12-01").executeAsOne()
        assertEquals(copyId, slot.recipeId)
    }

    @Test
    fun editedCopyOfABuiltInRecipeIsNotMerged() = runTest {
        val original = recipeNamed("Chicken Adobo")
        val copyId = storeCopyOf("Chicken Adobo")
        repository.updateRecipe(original.copy(servings = 8))

        val adobos = repository.getAllRecipes().first().filter { it.name == "Chicken Adobo" }

        assertEquals(setOf(original.id.toString(), copyId), adobos.map { it.id.toString() }.toSet())
    }
}
