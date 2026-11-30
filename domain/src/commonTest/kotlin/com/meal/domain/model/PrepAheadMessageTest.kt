package com.meal.domain.model

import com.meal.domain.fakes.recipe
import com.meal.domain.model.enums.MealType
import com.meal.domain.strings.englishStrings
import kotlinx.datetime.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid

@OptIn(ExperimentalUuidApi::class)
class PrepAheadMessageTest {

    private val tomorrow = LocalDate(2026, 12, 1)

    private fun entry(mealType: MealType, name: String, prepAhead: String?) =
        MealPlanEntry(Uuid.random(), tomorrow, mealType, recipe(name).copy(prepAhead = prepAhead))

    @Test
    fun listsTomorrowsMealsWithANoteInMealOrder() {
        val message = prepAheadMessage(
            englishStrings,
            listOf(
                entry(MealType.DINNER, "Bulgogi", "Marinate the beef the night before."),
                entry(MealType.LUNCH, "Pancit", null),
                entry(MealType.BREAKFAST, "Champorado", "  Soak the rice.  ")
            )
        )

        assertEquals("Prep for tomorrow", message?.title)
        assertEquals("Breakfast, Champorado: Soak the rice.\nDinner, Bulgogi: Marinate the beef the night before.", message?.body)
    }

    @Test
    fun staysSilentWhenNoMealHasANote() {
        assertNull(prepAheadMessage(englishStrings, listOf(entry(MealType.DINNER, "Pancit", " "))))
        assertNull(prepAheadMessage(englishStrings, emptyList()))
    }

    @Test
    fun thePrepReminderStartsOnAtEightInTheEvening() {
        val reminder = DailyReminderKind.PREP_AHEAD.defaultReminder()
        assertEquals(true, reminder.enabled)
        assertEquals(20, reminder.time.hour)
    }
}
