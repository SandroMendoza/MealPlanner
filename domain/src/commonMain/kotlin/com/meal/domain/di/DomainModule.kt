package com.meal.domain.di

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
import com.meal.domain.service.BackupService
import com.meal.domain.service.ReminderScheduler
import com.meal.domain.usecase.AddRecipeToSlotUseCase
import com.meal.domain.usecase.DeleteCookLogEntryUseCase
import com.meal.domain.usecase.GetCookHistoryUseCase
import com.meal.domain.usecase.SaveCookLogEntryUseCase
import com.meal.domain.usecase.AddRecipeUseCase
import com.meal.domain.usecase.AddShoppingListItemUseCase
import com.meal.domain.usecase.AssignItemToGroupUseCase
import com.meal.domain.usecase.CreateShoppingGroupUseCase
import com.meal.domain.usecase.DeleteRecipeUseCase
import com.meal.domain.usecase.DeleteShoppingGroupUseCase
import com.meal.domain.usecase.GenerateShoppingListUseCase
import com.meal.domain.usecase.AddIngredientsUseCase
import com.meal.domain.usecase.AddToPantryUseCase
import com.meal.domain.usecase.GetPantryItemsUseCase
import com.meal.domain.usecase.RemoveFromPantryUseCase
import com.meal.domain.usecase.SuggestPantryRecipesUseCase
import com.meal.domain.usecase.SetPantryExpiryUseCase
import com.meal.domain.usecase.GetDailyRemindersUseCase
import com.meal.domain.usecase.UpdateDailyReminderUseCase
import com.meal.domain.repository.DailyReminderRepository
import com.meal.domain.service.DailyReminderScheduler
import com.meal.domain.usecase.GetAllIngredientsUseCase
import com.meal.domain.usecase.SetIngredientImageUseCase
import com.meal.domain.usecase.SetIngredientStapleUseCase
import com.meal.domain.usecase.GetAllRecipesUseCase
import com.meal.domain.usecase.GetMealRemindersUseCase
import com.meal.domain.usecase.GetRecipeByIdUseCase
import com.meal.domain.usecase.GetCollapsedShoppingSectionsUseCase
import com.meal.domain.usecase.GetShoppingGroupsUseCase
import com.meal.domain.usecase.GetSpendingReportUseCase
import com.meal.domain.usecase.GetWeeklyMealPlanUseCase
import com.meal.domain.usecase.RecordItemPriceUseCase
import com.meal.domain.usecase.RemoveMealSlotUseCase
import com.meal.domain.usecase.SetMealServingsUseCase
import com.meal.domain.usecase.RemoveShoppingListItemUseCase
import com.meal.domain.usecase.UpdateShoppingListItemAmountUseCase
import com.meal.domain.usecase.SetShoppingItemsAtHomeUseCase
import com.meal.domain.usecase.RenameShoppingGroupUseCase
import com.meal.domain.usecase.SetShoppingSectionCollapsedUseCase
import com.meal.domain.usecase.ReplaceRecipeInSlotUseCase
import com.meal.domain.usecase.ToggleFavoriteUseCase
import com.meal.domain.usecase.ToggleShoppingListItemUseCase
import com.meal.domain.usecase.UpdateRecipeUseCase
import com.meal.domain.usecase.GetSettingsUseCase
import com.meal.domain.usecase.GetUserProfileUseCase
import com.meal.domain.usecase.UpdateMealReminderUseCase
import com.meal.domain.usecase.UpdateSettingsUseCase
import com.meal.domain.usecase.ExportBackupUseCase
import com.meal.domain.usecase.ImportBackupUseCase
import com.meal.domain.usecase.UpdateUserProfileUseCase
import com.meal.domain.usecase.GetWeekNoteUseCase
import com.meal.domain.usecase.UpdateWeekNoteUseCase
import com.meal.domain.usecase.ApplyWeekTemplateUseCase
import com.meal.domain.usecase.DeleteWeekTemplateUseCase
import com.meal.domain.usecase.GetWeekTemplatesUseCase
import com.meal.domain.usecase.PlanWeekMealsUseCase
import com.meal.domain.usecase.RenameWeekTemplateUseCase
import com.meal.domain.usecase.RepeatLastWeekUseCase
import com.meal.domain.usecase.SaveWeekAsTemplateUseCase
import com.meal.domain.usecase.GetWalkthroughSeenUseCase
import com.meal.domain.usecase.MarkWalkthroughSeenUseCase
import org.koin.dsl.module

val domainModule = module {
    factory {
        GetAllRecipesUseCase(get<RecipeRepository>())
    }
    factory {
        GetRecipeByIdUseCase(get<RecipeRepository>())
    }
    factory {
        AddRecipeUseCase(get<RecipeRepository>())
    }
    factory {
        UpdateRecipeUseCase(get<RecipeRepository>())
    }
    factory {
        DeleteRecipeUseCase(get<RecipeRepository>(), get<MealPlanRepository>())
    }
    factory {
        GetWeeklyMealPlanUseCase(get<MealPlanRepository>(), get<RecipeRepository>())
    }
    factory {
        AddRecipeToSlotUseCase(get<MealPlanRepository>(), get<SettingsRepository>())
    }
    factory {
        ReplaceRecipeInSlotUseCase(get<MealPlanRepository>())
    }
    factory {
        RemoveMealSlotUseCase(get<MealPlanRepository>())
    }
    factory {
        SetMealServingsUseCase(get<MealPlanRepository>())
    }
    factory {
        GenerateShoppingListUseCase(get<GetWeeklyMealPlanUseCase>(), get<ShoppingListRepository>())
    }
    factory {
        ToggleShoppingListItemUseCase(get<ShoppingListRepository>())
    }
    factory {
        AddShoppingListItemUseCase(get<ShoppingListRepository>())
    }
    factory {
        RemoveShoppingListItemUseCase(get<ShoppingListRepository>())
    }
    factory {
        UpdateShoppingListItemAmountUseCase(get<ShoppingListRepository>())
    }
    factory {
        SetShoppingItemsAtHomeUseCase(get<ShoppingListRepository>())
    }
    factory {
        RecordItemPriceUseCase(get<ShoppingListRepository>())
    }
    factory {
        GetSpendingReportUseCase(get<ShoppingListRepository>())
    }
    factory {
        GetShoppingGroupsUseCase(get<ShoppingGroupRepository>())
    }
    factory {
        CreateShoppingGroupUseCase(get<ShoppingGroupRepository>())
    }
    factory {
        RenameShoppingGroupUseCase(get<ShoppingGroupRepository>())
    }
    factory {
        DeleteShoppingGroupUseCase(get<ShoppingGroupRepository>())
    }
    factory {
        AssignItemToGroupUseCase(get<ShoppingGroupRepository>())
    }
    factory {
        GetCollapsedShoppingSectionsUseCase(get<ShoppingGroupRepository>())
    }
    factory {
        SetShoppingSectionCollapsedUseCase(get<ShoppingGroupRepository>())
    }
    factory {
        ToggleFavoriteUseCase(get<RecipeRepository>())
    }
    factory {
        GetCookHistoryUseCase(get<CookLogRepository>())
    }
    factory {
        SaveCookLogEntryUseCase(get<CookLogRepository>())
    }
    factory {
        DeleteCookLogEntryUseCase(get<CookLogRepository>())
    }
    factory {
        GetAllIngredientsUseCase(get<IngredientRepository>())
    }
    factory {
        AddIngredientsUseCase(get<IngredientRepository>())
    }
    factory {
        SetIngredientImageUseCase(get<IngredientRepository>())
    }
    factory {
        SetIngredientStapleUseCase(get<IngredientRepository>())
    }
    factory {
        GetPantryItemsUseCase(get<PantryRepository>())
    }
    factory {
        AddToPantryUseCase(get<PantryRepository>())
    }
    factory {
        RemoveFromPantryUseCase(get<PantryRepository>())
    }
    factory {
        SuggestPantryRecipesUseCase(get<RecipeRepository>(), get<PantryRepository>())
    }
    factory {
        SetPantryExpiryUseCase(get<PantryRepository>())
    }
    factory {
        GetDailyRemindersUseCase(get<DailyReminderRepository>())
    }
    factory {
        UpdateDailyReminderUseCase(get<DailyReminderRepository>(), get<DailyReminderScheduler>())
    }
    factory {
        GetUserProfileUseCase(get<UserProfileRepository>())
    }
    factory {
        UpdateUserProfileUseCase(get<UserProfileRepository>())
    }
    factory {
        GetSettingsUseCase(get<SettingsRepository>())
    }
    factory {
        UpdateSettingsUseCase(get<SettingsRepository>())
    }
    factory {
        GetMealRemindersUseCase(get<MealReminderRepository>())
    }
    factory {
        UpdateMealReminderUseCase(get<MealReminderRepository>(), get<ReminderScheduler>())
    }
    factory {
        GetWeekNoteUseCase(get<WeekNoteRepository>())
    }
    factory {
        UpdateWeekNoteUseCase(get<WeekNoteRepository>())
    }
    factory {
        PlanWeekMealsUseCase(get<MealPlanRepository>(), get<RecipeRepository>(), get<SettingsRepository>())
    }
    factory {
        RepeatLastWeekUseCase(get<MealPlanRepository>(), get<PlanWeekMealsUseCase>())
    }
    factory {
        ApplyWeekTemplateUseCase(get<PlanWeekMealsUseCase>())
    }
    factory {
        SaveWeekAsTemplateUseCase(get<MealPlanRepository>(), get<WeekTemplateRepository>())
    }
    factory {
        GetWeekTemplatesUseCase(get<WeekTemplateRepository>())
    }
    factory {
        RenameWeekTemplateUseCase(get<WeekTemplateRepository>())
    }
    factory {
        DeleteWeekTemplateUseCase(get<WeekTemplateRepository>())
    }
    factory {
        GetWalkthroughSeenUseCase(get<OnboardingRepository>())
    }
    factory {
        MarkWalkthroughSeenUseCase(get<OnboardingRepository>())
    }
    factory {
        ExportBackupUseCase(get<BackupService>())
    }
    factory {
        ImportBackupUseCase(get<BackupService>())
    }
}
