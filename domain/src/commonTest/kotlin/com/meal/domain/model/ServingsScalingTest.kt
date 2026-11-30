package com.meal.domain.model

import com.meal.domain.model.enums.MeasurementUnit
import kotlin.test.Test
import kotlin.test.assertEquals

class ServingsScalingTest {

    @Test
    fun factorIsTheRatioOfServings() {
        assertEquals(1.5, ServingsScaling.factor(recipeServings = 4, servings = 6))
        assertEquals(0.5, ServingsScaling.factor(recipeServings = 4, servings = 2))
    }

    @Test
    fun aRecipeWithNoServingsCountsAsOne() {
        assertEquals(3.0, ServingsScaling.factor(recipeServings = 0, servings = 3))
    }

    @Test
    fun aFactorOfOneKeepsTheAmountAsWritten() {
        assertEquals(0.33, ServingsScaling.scaleQuantity(0.33, MeasurementUnit.PIECE, 1.0))
    }

    @Test
    fun spoonsAndCupsRoundToQuarters() {
        assertEquals(1.75, ServingsScaling.scaleQuantity(1.0, MeasurementUnit.TABLESPOON, 1.75))
        assertEquals(0.75, ServingsScaling.scaleQuantity(1.0, MeasurementUnit.CUP, 2.0 / 3.0))
        assertEquals(0.25, ServingsScaling.scaleQuantity(0.25, MeasurementUnit.TEASPOON, 0.5))
    }

    @Test
    fun gramsAndMillilitresRoundToWholeNumbers() {
        assertEquals(167.0, ServingsScaling.scaleQuantity(250.0, MeasurementUnit.GRAMS, 2.0 / 3.0))
        assertEquals(1.0, ServingsScaling.scaleQuantity(1.0, MeasurementUnit.MILLILITER, 0.25))
    }

    @Test
    fun kilogramsKeepTwoDecimals() {
        assertEquals(0.33, ServingsScaling.scaleQuantity(0.5, MeasurementUnit.KILOGRAMS, 2.0 / 3.0))
    }

    @Test
    fun countedItemsRoundToWholeItemsAndNeverDropToZero() {
        assertEquals(2.0, ServingsScaling.scaleQuantity(3.0, MeasurementUnit.CLOVE, 2.0 / 3.0))
        assertEquals(2.0, ServingsScaling.scaleQuantity(1.0, MeasurementUnit.PIECE, 1.5))
        assertEquals(1.0, ServingsScaling.scaleQuantity(1.0, MeasurementUnit.CAN, 0.25))
    }

    @Test
    fun toTasteIsNotScaled() {
        assertEquals(1.0, ServingsScaling.scaleQuantity(1.0, MeasurementUnit.TO_TASTE, 3.0))
    }
}
