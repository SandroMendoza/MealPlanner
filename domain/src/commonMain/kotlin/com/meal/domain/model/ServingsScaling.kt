package com.meal.domain.model

import com.meal.domain.model.enums.MeasurementUnit
import kotlin.math.roundToLong

/**
 * Scales ingredient amounts when a recipe is cooked for a different number of people than it
 * was written for.
 */
object ServingsScaling {
    const val MIN_SERVINGS = 1
    const val MAX_SERVINGS = 50

    private val spoonAndCupUnits = setOf(
        MeasurementUnit.TEASPOON,
        MeasurementUnit.TABLESPOON,
        MeasurementUnit.CUP,
        MeasurementUnit.FLUID_OUNCE,
        MeasurementUnit.PINT,
        MeasurementUnit.QUART
    )

    private val smallMetricUnits = setOf(MeasurementUnit.GRAMS, MeasurementUnit.MILLILITER)

    /** Units measured on a scale or a ruler, where a decimal amount is normal ("1.25 kg"). */
    private val decimalUnits = setOf(
        MeasurementUnit.KILOGRAMS,
        MeasurementUnit.LITER,
        MeasurementUnit.OUNCE,
        MeasurementUnit.POUND,
        MeasurementUnit.GALLON,
        MeasurementUnit.CENTIMETER,
        MeasurementUnit.INCH
    )

    fun factor(recipeServings: Int, servings: Int): Double =
        servings.toDouble() / recipeServings.coerceAtLeast(1)

    /**
     * [quantity] multiplied by [factor] and rounded to an amount someone can measure: quarters
     * for spoons and cups, whole grams and millilitres, two decimals for other weights and
     * lengths, and whole items for everything counted (pieces, cloves, cans), never less than one.
     * With a factor of 1 the amount is returned as written.
     */
    fun scaleQuantity(quantity: Double, unit: MeasurementUnit, factor: Double): Double {
        if (factor == 1.0 || unit == MeasurementUnit.TO_TASTE || quantity <= 0.0) return quantity
        val scaled = quantity * factor
        return when (unit) {
            in spoonAndCupUnits -> roundToStep(scaled, 0.25)
            in smallMetricUnits -> roundToStep(scaled, 1.0)
            in decimalUnits -> roundToStep(scaled, 0.01)
            else -> roundToStep(scaled, 1.0)
        }
    }

    /** Nearest multiple of [step], rounding halves up and never going below one [step]. */
    private fun roundToStep(value: Double, step: Double): Double {
        val steps = (value / step).roundToLong().coerceAtLeast(1)
        return steps * step
    }
}
