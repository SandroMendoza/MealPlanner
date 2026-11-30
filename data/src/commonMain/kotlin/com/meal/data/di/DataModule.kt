package com.meal.data.di

import app.cash.sqldelight.db.SqlDriver
import com.meal.data.datasource.CookLogLocalDataSource
import com.meal.data.datasource.DatabaseBackupDataSource
import com.meal.data.datasource.IngredientLocalDataSource
import com.meal.data.datasource.MealReminderLocalDataSource
import com.meal.data.datasource.MealSlotLocalDataSource
import com.meal.data.datasource.OnboardingLocalDataSource
import com.meal.data.datasource.PantryLocalDataSource
import com.meal.data.datasource.DailyReminderLocalDataSource
import com.meal.data.repository.DailyReminderRepositoryImpl
import com.meal.domain.repository.DailyReminderRepository
import com.meal.data.datasource.RecipeLocalDataSource
import com.meal.data.datasource.SettingsLocalDataSource
import com.meal.data.datasource.ShoppingGroupLocalDataSource
import com.meal.data.datasource.ShoppingListLocalDataSource
import com.meal.data.datasource.UserProfileLocalDataSource
import com.meal.data.datasource.WeekNoteLocalDataSource
import com.meal.data.datasource.WeekTemplateLocalDataSource
import com.meal.data.db.DatabaseDriverFactory
import com.meal.data.db.MealPlannerDatabase
import com.meal.data.repository.CookLogRepositoryImpl
import com.meal.data.repository.IngredientRepositoryImpl
import com.meal.data.repository.MealPlanRepositoryImpl
import com.meal.data.repository.MealReminderRepositoryImpl
import com.meal.data.repository.OnboardingRepositoryImpl
import com.meal.data.repository.PantryRepositoryImpl
import com.meal.data.repository.RecipeRepositoryImpl
import com.meal.data.repository.SettingsRepositoryImpl
import com.meal.data.repository.ShoppingGroupRepositoryImpl
import com.meal.data.repository.ShoppingListRepositoryImpl
import com.meal.data.repository.UserProfileRepositoryImpl
import com.meal.data.repository.WeekNoteRepositoryImpl
import com.meal.data.repository.WeekTemplateRepositoryImpl
import com.meal.domain.repository.CookLogRepository
import com.meal.domain.repository.IngredientRepository
import com.meal.domain.repository.MealPlanRepository
import com.meal.domain.repository.MealReminderRepository
import com.meal.domain.repository.OnboardingRepository
import com.meal.domain.repository.PantryRepository
import com.meal.domain.repository.RecipeRepository
import com.meal.domain.repository.SettingsRepository
import com.meal.domain.repository.ShoppingGroupRepository
import com.meal.domain.repository.ShoppingListRepository
import com.meal.domain.repository.UserProfileRepository
import com.meal.domain.repository.WeekNoteRepository
import com.meal.domain.repository.WeekTemplateRepository
import org.koin.dsl.module

val dataModule = module {
    single<SqlDriver> { get<DatabaseDriverFactory>().createDriver() }
    single { MealPlannerDatabase(get()) }
    single { DatabaseBackupDataSource(get(), get()) }
    single { RecipeLocalDataSource(get()) }
    single { MealSlotLocalDataSource(get()) }
    single { ShoppingGroupLocalDataSource(get()) }
    single { ShoppingListLocalDataSource(get(), get()) }
    single { IngredientLocalDataSource(get()) }
    single { UserProfileLocalDataSource(get()) }
    single { SettingsLocalDataSource(get()) }
    single { MealReminderLocalDataSource(get()) }
    single { WeekNoteLocalDataSource(get()) }
    single { OnboardingLocalDataSource(get()) }
    single { PantryLocalDataSource(get()) }
    single { DailyReminderLocalDataSource(get()) }
    single { CookLogLocalDataSource(get()) }
    single { WeekTemplateLocalDataSource(get()) }

    single <RecipeRepository> {
        RecipeRepositoryImpl(
            get()
        )
    }
    single <MealPlanRepository> { MealPlanRepositoryImpl(get()) }
    single <ShoppingListRepository> { ShoppingListRepositoryImpl(get()) }
    single <ShoppingGroupRepository> { ShoppingGroupRepositoryImpl(get()) }
    single <IngredientRepository> { IngredientRepositoryImpl(get()) }
    single <UserProfileRepository> { UserProfileRepositoryImpl(get()) }
    single <SettingsRepository> { SettingsRepositoryImpl(get()) }
    single <MealReminderRepository> { MealReminderRepositoryImpl(get()) }
    single <WeekNoteRepository> { WeekNoteRepositoryImpl(get()) }
    single <OnboardingRepository> { OnboardingRepositoryImpl(get()) }
    single <PantryRepository> { PantryRepositoryImpl(get()) }
    single <DailyReminderRepository> { DailyReminderRepositoryImpl(get()) }
    single <CookLogRepository> { CookLogRepositoryImpl(get()) }
    single <WeekTemplateRepository> { WeekTemplateRepositoryImpl(get()) }
}
