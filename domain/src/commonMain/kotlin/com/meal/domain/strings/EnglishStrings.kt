package com.meal.domain.strings

import com.meal.domain.model.enums.Cuisine
import com.meal.domain.model.enums.DayPeriod
import com.meal.domain.model.enums.FoodCategory
import com.meal.domain.model.enums.IngredientCategory
import com.meal.domain.model.enums.MealType
import com.meal.domain.model.enums.MeasurementUnit
import kotlinx.datetime.DayOfWeek

private val ENGLISH_WEEKDAY_SHORT = mapOf(
    DayOfWeek.MONDAY to "Mon", DayOfWeek.TUESDAY to "Tue", DayOfWeek.WEDNESDAY to "Wed",
    DayOfWeek.THURSDAY to "Thu", DayOfWeek.FRIDAY to "Fri", DayOfWeek.SATURDAY to "Sat", DayOfWeek.SUNDAY to "Sun"
)

private val ENGLISH_WEEKDAY_INITIAL = mapOf(
    DayOfWeek.MONDAY to "M", DayOfWeek.TUESDAY to "T", DayOfWeek.WEDNESDAY to "W",
    DayOfWeek.THURSDAY to "T", DayOfWeek.FRIDAY to "F", DayOfWeek.SATURDAY to "S", DayOfWeek.SUNDAY to "S"
)

private val ENGLISH_MONTH_ABBREVIATIONS = listOf(
    "Jan", "Feb", "Mar", "Apr", "May", "Jun", "Jul", "Aug", "Sep", "Oct", "Nov", "Dec"
)

private fun englishGreeting(period: DayPeriod): String = when (period) {
    DayPeriod.MORNING -> "Good morning"
    DayPeriod.AFTERNOON -> "Good afternoon"
    DayPeriod.EVENING -> "Good evening"
}

private fun englishMealTypeName(mealType: MealType): String = when (mealType) {
    MealType.BREAKFAST -> "Breakfast"
    MealType.LUNCH -> "Lunch"
    MealType.DINNER -> "Dinner"
    MealType.SNACK -> "Snack"
}

private fun englishFoodCategoryName(category: FoodCategory): String = when (category) {
    FoodCategory.MAIN_DISH -> "Main Dish"
    FoodCategory.SIDE_DISH -> "Side Dish"
    FoodCategory.SOUP -> "Soup"
    FoodCategory.SALAD -> "Salad"
    FoodCategory.DESSERT -> "Dessert"
    FoodCategory.BEVERAGE -> "Beverage"
}

private fun englishCuisineName(cuisine: Cuisine): String = when (cuisine) {
    Cuisine.FILIPINO -> "Filipino"
    Cuisine.CHINESE -> "Chinese"
    Cuisine.JAPANESE -> "Japanese"
    Cuisine.KOREAN -> "Korean"
    Cuisine.THAI -> "Thai"
    Cuisine.VIETNAMESE -> "Vietnamese"
    Cuisine.INDIAN -> "Indian"
    Cuisine.ITALIAN -> "Italian"
    Cuisine.MEXICAN -> "Mexican"
    Cuisine.AMERICAN -> "American"
    Cuisine.OTHER -> "Other"
}

private fun englishMeasurementUnitName(unit: MeasurementUnit): String {
    val name = when (unit) {
        MeasurementUnit.GRAMS -> "Grams"
        MeasurementUnit.KILOGRAMS -> "Kilograms"
        MeasurementUnit.MILLILITER -> "Milliliter"
        MeasurementUnit.LITER -> "Liter"
        MeasurementUnit.TEASPOON -> "Teaspoon"
        MeasurementUnit.TABLESPOON -> "Tablespoon"
        MeasurementUnit.CUP -> "Cup"
        MeasurementUnit.PIECE -> "Piece"
        MeasurementUnit.OUNCE -> "Ounce"
        MeasurementUnit.POUND -> "Pound"
        MeasurementUnit.FLUID_OUNCE -> "Fluid ounce"
        MeasurementUnit.PINT -> "Pint"
        MeasurementUnit.QUART -> "Quart"
        MeasurementUnit.GALLON -> "Gallon"
        MeasurementUnit.PINCH -> "Pinch"
        MeasurementUnit.DASH -> "Dash"
        MeasurementUnit.DROP -> "Drop"
        MeasurementUnit.HANDFUL -> "Handful"
        MeasurementUnit.DOZEN -> "Dozen"
        MeasurementUnit.SLICE -> "Slice"
        MeasurementUnit.CUBE -> "Cube"
        MeasurementUnit.STICK -> "Stick"
        MeasurementUnit.FILLET -> "Fillet"
        MeasurementUnit.CLOVE -> "Clove"
        MeasurementUnit.HEAD -> "Head"
        MeasurementUnit.BUNCH -> "Bunch"
        MeasurementUnit.STALK -> "Stalk"
        MeasurementUnit.SPRIG -> "Sprig"
        MeasurementUnit.LEAF -> "Leaf"
        MeasurementUnit.PACK -> "Pack"
        MeasurementUnit.SACHET -> "Sachet"
        MeasurementUnit.CAN -> "Can"
        MeasurementUnit.BOTTLE -> "Bottle"
        MeasurementUnit.JAR -> "Jar"
        MeasurementUnit.BOX -> "Box"
        MeasurementUnit.BAG -> "Bag"
        MeasurementUnit.CARTON -> "Carton"
        MeasurementUnit.TRAY -> "Tray"
        MeasurementUnit.LOAF -> "Loaf"
        MeasurementUnit.CENTIMETER -> "Centimeter"
        MeasurementUnit.INCH -> "Inch"
        MeasurementUnit.TO_TASTE -> "To taste"
    }
    return if (unit == MeasurementUnit.TO_TASTE || name.equals(unit.unit, ignoreCase = true)) name else "$name (${unit.unit})"
}

/** Abbreviated units stay the same; word units take the plural for any amount other than 1. */
private fun englishMeasurementUnitLabel(unit: MeasurementUnit, quantity: Double): String {
    fun word(one: String, many: String = "${one}s") = if (quantity == 1.0) one else many
    return when (unit) {
        MeasurementUnit.CUP -> word("cup")
        MeasurementUnit.PINCH -> word("pinch", "pinches")
        MeasurementUnit.DASH -> word("dash", "dashes")
        MeasurementUnit.DROP -> word("drop")
        MeasurementUnit.HANDFUL -> word("handful")
        MeasurementUnit.PIECE -> word("piece")
        MeasurementUnit.SLICE -> word("slice")
        MeasurementUnit.CUBE -> word("cube")
        MeasurementUnit.STICK -> word("stick")
        MeasurementUnit.FILLET -> word("fillet")
        MeasurementUnit.CLOVE -> word("clove")
        MeasurementUnit.HEAD -> word("head")
        MeasurementUnit.BUNCH -> word("bunch", "bunches")
        MeasurementUnit.STALK -> word("stalk")
        MeasurementUnit.SPRIG -> word("sprig")
        MeasurementUnit.LEAF -> word("leaf", "leaves")
        MeasurementUnit.PACK -> word("pack")
        MeasurementUnit.SACHET -> word("sachet")
        MeasurementUnit.CAN -> word("can")
        MeasurementUnit.BOTTLE -> word("bottle")
        MeasurementUnit.JAR -> word("jar")
        MeasurementUnit.BOX -> word("box", "boxes")
        MeasurementUnit.BAG -> word("bag")
        MeasurementUnit.CARTON -> word("carton")
        MeasurementUnit.TRAY -> word("tray")
        MeasurementUnit.LOAF -> word("loaf", "loaves")
        else -> unit.unit
    }
}

private fun englishIngredientCategoryName(category: IngredientCategory): String = when (category) {
    IngredientCategory.MEAT -> "Meat"
    IngredientCategory.POULTRY -> "Poultry"
    IngredientCategory.SEAFOOD -> "Seafood"
    IngredientCategory.VEGETABLE -> "Vegetables"
    IngredientCategory.FRUIT -> "Fruit"
    IngredientCategory.GRAIN_AND_NOODLES -> "Grains and noodles"
    IngredientCategory.LEGUMES_AND_TOFU -> "Legumes and tofu"
    IngredientCategory.NUTS_AND_SEEDS -> "Nuts and seeds"
    IngredientCategory.DAIRY_AND_EGGS -> "Dairy and eggs"
    IngredientCategory.CONDIMENT_AND_SAUCE -> "Condiments and sauces"
    IngredientCategory.SPICE_AND_HERB -> "Spices and herbs"
    IngredientCategory.OILS_AND_FATS -> "Oils and fats"
    IngredientCategory.BAKING_AND_SWEETS -> "Baking and sweets"
    IngredientCategory.OTHER -> "Other"
}

val englishStrings = Strings(
    back = "Back",
    cancel = "Cancel",
    save = "Save",
    remove = "Remove",
    ok = "OK",
    add = "Add",
    name = "Name",
    qty = "Qty",
    unit = "Unit",
    moreUnits = "More units…",
    languageLabel = "Language",
    currencyLabel = "Currency",
    week = "Week",
    range = "Range",
    day = "Day",
    previousWeek = "Previous week",
    nextWeek = "Next week",
    previousDay = "Previous day",
    nextDay = "Next day",
    goToToday = "Go to today",
    goToCurrentWeek = "Go to current week",
    pickAWeek = "Pick a week",
    pickADate = "Pick a date",
    pickADateRange = "Pick a date range",
    searchRecipesPlaceholder = "Search recipes...",
    clearSearch = "Clear search",
    hideKeyboard = "Hide keyboard",
    choosePhoto = "Choose Photo",
    changePhoto = "Change Photo",
    takePhoto = "Take Photo",
    chooseFromGallery = "Choose from Gallery",
    category = "Category",
    cuisine = "Cuisine",
    mealType = "Meal type",
    ingredients = "Ingredients",
    instructions = "Instructions",
    totalSpent = "Total spent",
    all = "All",
    settings = "Settings",
    favorites = "Favorites",
    myRecipes = "My Recipes",
    spendingReports = "Spending Reports",
    minutesLabel = { minutes -> "$minutes min" },
    weekdayShort = { dayOfWeek -> ENGLISH_WEEKDAY_SHORT.getValue(dayOfWeek) },
    weekdayInitial = { dayOfWeek -> ENGLISH_WEEKDAY_INITIAL.getValue(dayOfWeek) },
    monthAbbreviation = { month -> ENGLISH_MONTH_ABBREVIATIONS[month - 1] },
    mealTypeName = ::englishMealTypeName,
    foodCategoryName = ::englishFoodCategoryName,
    cuisineName = ::englishCuisineName,
    measurementUnitName = ::englishMeasurementUnitName,
    measurementUnitLabel = ::englishMeasurementUnitLabel,

    navHome = "Home",
    navMealPlan = "Meal plan",
    navRecipes = "Recipes",
    navShopping = "Shopping",
    navProfile = "Profile",

    homeGreetingDefault = { period -> "${englishGreeting(period)}!" },
    homeGreetingWithName = { period, name -> "${englishGreeting(period)}, $name" },
    homeSubtitle = "Let's plan your meals.",
    homeNotificationsCd = "Notifications",
    homeTodaysPlan = "Today's plan",
    homeViewAll = "View all",
    homeNoMealsPlannedToday = "No meals planned for today.",
    homeQuickActions = "Quick actions",
    homeAddAMeal = "Add a meal",
    homeShoppingList = "Shopping list",
    homeReadAloudCd = "Read today's plan aloud",
    homeStopReadAloudCd = "Stop reading today's plan",

    calendarTitle = "Meal Plan",
    calendarAddMeal = "Add Meal",
    calendarNoMealsPlannedDay = "No meals planned for this day.",
    calendarNoMealsPlanned = "No meals planned",
    calendarRemoveMealTitle = "Remove meal?",
    calendarRemoveMealBody = { recipeName -> "Remove $recipeName from the meal plan?" },
    calendarMealOptionsCd = "Meal options",
    calendarViewRecipe = "View recipe",
    calendarChangeRecipe = "Change recipe",
    calendarWeekNotes = "Notes",
    calendarWeekNotesPlaceholder = "Write a note for this week...",
    calendarWeekNumber = { weekNumber -> "Week $weekNumber" },

    recipePickerTitle = "Pick a recipe",
    recipePickerAddRecipeNameTo = { recipeName -> "Add \"$recipeName\" to..." },
    recipePickerChange = "Change",
    recipePickerCreateRecipeCd = "Create new recipe",

    recipesAddCd = "Add recipe",
    recipesFilters = "Filters",
    recipesFiltersActiveCd = "Filters (active)",
    recipesShowAsListCd = "Show as list",
    recipesShowAsGridCd = "Show as grid",
    recipesFavoritesOnly = "Favorites only",
    recipesCreatedByMe = "Created by me",
    recipesPrepTimeRange = { start, end -> "Prep time: $start–$end min" },
    recipesPrepTimeRangeNoMax = { start, end -> "Prep time: $start–$end+ min" },
    recipesClearFilters = "Clear filters",
    recipesNoRecipesYet = "No recipes yet.",
    recipesNoFavoritesYet = "No favorites yet. Tap the heart on a recipe to add one.",
    recipesNoCreatedYet = "No recipes created yet. Tap + to add your own.",
    recipesNoMatchesFilters = "No recipes match your filters.",

    recipeDetailDeleteTitle = "Delete recipe?",
    recipeDetailDeleteBody = { count, dates ->
        "This recipe is scheduled on $count future date(s): $dates. Deleting it will remove it from those days."
    },
    recipeDetailDeleteUnplannedBody = { recipeName -> "\"$recipeName\" will be deleted. This can't be undone." },
    recipeDetailDelete = "Delete",
    recipeDetailNotFound = "Recipe not found.",
    recipeDetailEditCd = "Edit recipe",
    recipeDetailDeleteCd = "Delete recipe",
    recipeDetailRemoveFavoriteCd = "Remove from favorites",
    recipeDetailAddFavoriteCd = "Add to favorites",
    recipeDetailReadIngredientsCd = "Read ingredients aloud",
    recipeDetailStopIngredientsCd = "Stop reading ingredients",
    recipeDetailCookMode = "Cook mode",
    recipeDetailCookModePlayCd = "Play step",
    recipeDetailCookModePauseCd = "Pause step",
    recipeDetailCookModeNextCd = "Next step",
    recipeDetailCookModePreviousCd = "Previous step",
    recipeDetailCookModeStopCd = "Exit cook mode",
    servingsLabel = { count -> if (count == 1) "$count serving" else "$count servings" },
    recipeDetailAddToMealPlan = "Add to Meal Plan",

    recipeFormEditTitle = "Edit Recipe",
    recipeFormNewTitle = "New Recipe",
    recipeFormNameExists = "A recipe with this name already exists.",
    recipeFormDescription = "Description",
    recipeFormPrepMin = "Prep (min)",
    recipeFormServings = "Servings",
    recipeFormPhoto = "Photo",
    recipeFormAddIngredient = "+ Add ingredient",
    recipeFormAddInstruction = "+ Add instruction",
    recipeFormSaving = "Saving...",
    recipeFormSaveRecipe = "Save Recipe",
    recipeFormNoIngredients = "No ingredients yet.",
    recipeFormDiscardTitle = "Discard changes?",
    recipeFormDiscardBody = "What you entered on this recipe will be lost.",
    recipeFormKeepEditing = "Keep editing",
    recipeFormDiscard = "Discard",
    ingredientSearchPlaceholder = "Search ingredients",
    ingredientSearchHint = "Type a name to find an ingredient, or add your own.",
    ingredientAddCustom = { name -> "Add \"$name\"" },
    ingredientAddAndNext = "Add & next",
    ingredientDone = "Done",
    ingredientsScreen = IngredientsStrings(
        categoryName = ::englishIngredientCategoryName,
        title = "Ingredients",
        searchPlaceholder = "Search ingredients",
        filterAll = "All",
        mine = "My ingredients",
        noResults = "No ingredients found",
        add = "Add ingredients",
        addFieldLabel = "Ingredient name",
        addHint = "Press Enter after each name to add several at once.",
        alreadyExists = "Already in your ingredients",
        save = { count -> if (count == 1) "Save 1 ingredient" else "Save $count ingredients" },
        defaultPicture = "Use default picture",
        staple = "Pantry staple",
        stapleHint = "Starts in the Pantry staples section of the shopping list.",
        removeFromListCd = { name -> "Remove $name" }
    ),
    pantryScreen = PantryStrings(
        title = "Pantry",
        tabItems = "In my pantry",
        tabSuggestions = "Cook from it",
        empty = "Your pantry is empty. Add what you have at home, or put away what you bought from the shopping list.",
        add = "Add to pantry",
        addFieldLabel = "Ingredient",
        addHint = "Tap a match, or press Enter after each name to add several at once.",
        alreadyInPantry = "Already in your pantry",
        save = { count -> if (count == 1) "Add 1 item" else "Add $count items" },
        removeCd = { name -> "Remove $name from the pantry" },
        suggestionsHint = "Recipes you can make with what you have. Staples such as salt and oil count as at home.",
        noSuggestions = "No recipes match your pantry yet. Add more of what you have to see ideas.",
        missing = { names -> "Missing: $names" },
        haveEverything = "You have everything",
        putAwayCd = "Put checked items in the pantry",
        putAwayDone = { count ->
            when (count) {
                0 -> "Those items are already in your pantry"
                1 -> "1 item added to your pantry"
                else -> "$count items added to your pantry"
            }
        },
        useSoonSection = "Use soon",
        expiresToday = "Expires today",
        expiresTomorrow = "Expires tomorrow",
        expiresInDays = { days -> "Expires in $days days" },
        expiredDaysAgo = { days -> if (days == 1) "Expired yesterday" else "Expired $days days ago" },
        expiryDate = "Expiry date",
        inDays = { days -> "In $days days" },
        inWeeks = { weeks -> if (weeks == 1) "In 1 week" else "In $weeks weeks" },
        inOneMonth = "In 1 month",
        pickDate = "Pick a date",
        noExpiryDate = "No expiry date",
        usesSoon = { names -> "Uses soon: $names" },
        reminderTitle = { count -> if (count == 1) "1 pantry item expires soon" else "$count pantry items expire soon" },
        reminderBody = { names -> "Use $names by tomorrow." },
        reminderSetting = "Expiring pantry items"
    ),
    servings = ServingsStrings(
        fewerCd = "Fewer servings",
        moreCd = "More servings",
        scaledFrom = { count -> if (count == 1) "Amounts scaled from 1 serving" else "Amounts scaled from $count servings" },
        reset = "Reset",
        mealMenuItem = "Change servings",
        mealDialogTitle = "Servings for this meal",
        mealDialogBody = { count ->
            val recipe = if (count == 1) "1 serving" else "$count servings"
            "The recipe makes $recipe. The shopping list follows the number you pick."
        }
    ),
    cookLog = CookLogStrings(
        title = "Cooking history",
        markAsCooked = "Mark as cooked",
        addDialogTitle = "Mark as cooked",
        editDialogTitle = "Edit cooked entry",
        cookedOn = "Cooked on",
        rating = "Rating (optional)",
        rateCd = { stars -> if (stars == 1) "1 star" else "$stars stars" },
        clearRating = "No rating",
        note = "Note (optional)",
        noteHint = "What to change next time, such as less salt.",
        date = { date -> "${ENGLISH_MONTH_ABBREVIATIONS[date.month.ordinal]} ${date.day}, ${date.year}" },
        lastCooked = { date -> "Last cooked $date" },
        timesCooked = { count -> if (count == 1) "Cooked once" else "Cooked $count times" },
        averageRating = { rating -> "Average rating $rating" },
        latestNote = "Latest note",
        showHistory = "Show history",
        hideHistory = "Hide history",
        editCd = "Edit entry",
        deleteCd = "Delete entry",
        deleteTitle = "Delete this entry?",
        deleteBody = { date -> "The entry from $date is removed from this recipe's history." },
        delete = "Delete"
    ),
    weekTemplates = WeekTemplateStrings(
        menuCd = "Week actions",
        repeatLastWeek = "Repeat last week",
        saveAsTemplate = "Save week as template",
        applyTemplate = "Apply template",
        nameLabel = "Template name",
        noTemplates = "No templates yet. Save a week you like to plan it again in one tap.",
        mealCount = { count -> if (count == 1) "1 meal" else "$count meals" },
        renameCd = "Rename template",
        deleteCd = "Delete template",
        renameTitle = "Rename template",
        deleteTitle = "Delete template?",
        deleteBody = { name -> "\"$name\" is deleted. Meals already planned from it stay in the plan." },
        delete = "Delete",
        addToWeekTitle = "Add to this week?",
        addToWeekBody = "This week already has meals. The new meals are added next to them.",
        add = "Add",
        mealsAdded = { count -> if (count == 1) "1 meal added" else "$count meals added" },
        nothingAdded = "No meals to add",
        templateSaved = { name -> "Saved \"$name\"" }
    ),
    cookTimers = CookTimerStrings(
        startCd = { duration -> "Start a $duration timer" },
        stepLabel = { step, duration -> "Step $step · $duration" },
        title = "Timers",
        pauseCd = "Pause timer",
        resumeCd = "Resume timer",
        cancelCd = "Cancel timer",
        paused = "Paused",
        done = "Done",
        dismiss = "Dismiss",
        channelName = "Cooking timers",
        doneChannelName = "Finished cooking timers",
        runningTitle = { count -> if (count == 1) "1 timer" else "$count timers" },
        doneTitle = "Timer done"
    ),
    prepAhead = PrepAheadStrings(
        title = "Prep ahead",
        fieldLabel = "Prep ahead (optional)",
        fieldHint = "Something to do the day before, such as thawing meat or soaking beans.",
        reminderTitle = "Prep for tomorrow",
        reminderLine = { mealType, recipe, note -> "$mealType, $recipe: $note" },
        reminderSetting = "Prep the evening before"
    ),
    instructionsSteps = "Steps",
    instructionsWriteAll = "Write all",
    instructionsWriteAllHint = "One step per line",
    moveUp = "Move up",
    moveDown = "Move down",

    shoppingNoMealsPlannedPeriod = "No meals planned for this period.",
    shoppingAddItemButton = "Add Item",
    shoppingEditAmountCd = "Edit amount",
    shoppingSelectedCount = { count -> "$count selected" },
    shoppingCancelSelectionCd = "Cancel selection",
    shoppingSelectItemCd = "Select",
    shoppingAtHome = "Pantry staples",
    shoppingShowSectionCd = "Show items",
    shoppingHideSectionCd = "Hide items",
    shoppingGroupLabel = "Group",
    shoppingMoveToAtHomeCd = "Move to Pantry staples",
    shoppingMoveToListCd = "Move back to the list",
    shoppingRemoveSelectedTitle = "Remove items?",
    shoppingRemoveSelectedBody = { count -> if (count == 1) "Remove 1 item from this list?" else "Remove $count items from this list?" },
    shoppingRemoveItemTitle = "Remove item?",
    shoppingRemoveItemBody = { itemName -> "Remove $itemName from the shopping list?" },
    recordPriceTitle = { itemName -> "How much did $itemName cost?" },
    recordPricePriceLabel = { currencySymbol -> "Price ($currencySymbol)" },
    shoppingUngrouped = "Ungrouped",
    shoppingAssignGroupTitle = "Move to group",
    shoppingAssignGroupCd = "Assign to a group",
    shoppingNewGroupPlaceholder = "New group name",
    shoppingCreateGroup = "Create",
    shoppingManageGroupsCd = "Manage groups",
    shoppingReadAloudCd = "Read shopping list aloud",
    shoppingStopReadAloudCd = "Stop reading shopping list",
    shoppingManageGroupsTitle = "Manage groups",
    shoppingDeleteGroupTitle = "Delete group?",
    shoppingDeleteGroupBody = { groupName -> "Items in \"$groupName\" will move back to Ungrouped." },

    profileTitle = "Profile",
    profileEditProfile = "Edit profile",
    profileYourNamePlaceholder = "Your name",
    profileRecipesStat = "Recipes",
    profileCreatedStat = "Created",
    profileThisWeekStat = "This Week",
    editProfileBio = "Bio (optional)",

    settingsPreferences = "Preferences",
    settingsNotifications = "Notifications",
    settingsTheme = "Theme",
    themeSystem = "System",
    themeLight = "Light",
    themeDark = "Dark",
    settingsLockPastDates = "Lock past dates",
    settingsDefaultCalendarView = "Default meal plan view",
    settingsDefaultRecipeView = "Default recipe view",
    settingsLocalization = "Localization",
    settingsAbout = "About",
    settingsAboutMealPlanner = "About Meal Planner",
    settingsPrivacyPolicy = "Privacy Policy",
    settingsReadAloud = "Read aloud",
    settingsYourData = "Your data",
    settingsExportBackup = "Save a backup file",
    settingsImportBackup = "Restore from a backup file",
    backupImportConfirmTitle = "Restore from backup?",
    backupImportConfirmBody = "This replaces all recipes, meal plans, shopping lists, settings and photos on this device with the ones in the backup file. The app restarts when it is done.",
    backupImportConfirmAction = "Restore",
    backupWorking = "Working…",
    backupExported = "Backup saved",
    backupFailed = "That didn't work. Your data was not changed.",
    backupInvalidFile = "This file isn't a Meal Planner backup.",

    notificationSettingsTitle = "Notification Settings",
    notificationSettingsDescription = "Choose which meals you want to be reminded about, and when to hear about pantry items that are about to expire or prep to do for tomorrow.",
    settingsNotificationsPermissionDenied = "Enable notifications in system settings to receive meal reminders.",
    settingsNotificationsOpenSettings = "Open settings",
    mealReminderPlannedTitle = { mealType, recipes -> "${englishMealTypeName(mealType)}: $recipes" },
    mealReminderPlannedBody = "Time to start cooking.",
    mealReminderNothingPlannedTitle = { mealType -> "${englishMealTypeName(mealType)}: nothing planned" },
    mealReminderNothingPlannedBody = "Tap to plan a meal.",

    aboutAppName = "Meal Planner",
    aboutVersion = { version -> "Version $version" },
    aboutBody = "Meal Planner helps you plan weekly meals, organize recipes, build shopping " +
        "lists automatically from your meal plan, and keep track of what you spend on groceries.\n\n" +
        "Browse and save recipes, assign them to breakfast, lunch, dinner, or snack slots on your weekly calendar, " +
        "and let Meal Planner generate a shopping list for you. Mark recipes as favorites, track ingredient prices " +
        "over time, and review spending reports to see where your grocery budget goes.\n\n" +
        "Built with Kotlin Multiplatform and Jetpack Compose.",

    privacyPolicyParagraphs = listOf(
        "Last updated: 18 November 2026",
        "Meal Planner is a meal planning app that keeps your data on your device. It has no user accounts, no ads, and no analytics or crash reporting. The developer does not collect, receive or sell any personal data.",
        "Information stored on your device\nThe app stores your recipes, meal plans, shopping lists, spending entries, profile (name, bio and photo) and settings in its private storage on your device. When Android backup is turned on, Android includes this data, photos included, in your device's backup to your Google account, and copies it when you move to a new device. Google stores the backup under its own privacy policy, and the developer has no access to it. Uninstalling the app or clearing its data deletes it from your device. You can manage or delete backups in your device's backup settings.",
        "Photos\nWhen you add a recipe or profile photo, the app uses the Android photo picker, so it only sees the photos you select. The app saves a smaller copy of each photo, without its location or other metadata. Photos are never uploaded, except in your device's own backup described above.",
        "Meal reminders\nIf you turn on meal reminders, your device schedules and shows them. Nothing about them is sent anywhere.",
        "Sharing\nWhen you export a spending report, the app passes the file to the app you choose in the Android share menu. That app's own privacy policy covers what happens next. When you save a backup file under Settings, it holds your recipes, meal plans, shopping lists, settings and photos, and is saved only where you choose; the app does not send it anywhere.",
        "Read aloud\nThe read-aloud feature uses the text-to-speech service installed on your device. The text being read is handled by that service under its provider's privacy policy.",
        "Voice assistants\nOn supported Android versions, assistant apps on your device can read and update your shopping list, recipes, meal plan and spending report when you ask them to. The assistant handles that data under its own privacy policy.",
        "Children\nMeal Planner is not directed at children under 13 and does not knowingly collect data from anyone.",
        "Changes to this policy\nIf the app's data practices change, this policy is updated and the date above changes with it.",
        "Contact\nQuestions about this policy: sandragon.inc@gmail.com"
    ),

    spendingExportCd = "Export report as PDF",
    spendingNoPricedItems = "No priced items in this period.",
    spendingBreakdown = "Breakdown",
    spendingAvgPerPeriod = "Avg / period",
    spendingPdfTitle = "Spending Report",
    spendingPdfDateRange = { start, end -> "$start to $end" },
    spendingPdfTotalSpent = { amount -> "Total spent: $amount" },
    spendingShareChooserTitle = "Share spending report",

    // Walkthrough
    walkthrough = WalkthroughStrings(
        skip = "Skip",
        next = "Next",
        getStarted = "Get started",
        pageOf = { page, total -> "Page $page of $total" },
        addMeal = WalkthroughText("Plan a meal", "On the Meal plan tab, tap Add meal to put a recipe on any day."),
        pickMeal = WalkthroughText("Choose the meal and day", "Pick a recipe, then choose breakfast, lunch, dinner or a snack. Tap Change to pick another day."),
        removeMeal = WalkthroughText("Remove a meal", "Swipe a meal to the left to remove it. The app asks you to confirm first."),
        createRecipe = WalkthroughText("Create a recipe", "On the Recipes tab, tap + to add your own recipe with a photo, ingredients and steps."),
        filterRecipes = WalkthroughText("Find the right recipe", "Tap the filter button to show recipes by meal type, cuisine, category or prep time."),
        checkItem = WalkthroughText("Check off what you buy", "Your shopping list fills itself from your meal plan. Tap an item to check it off."),
        removeItem = WalkthroughText("Remove an item", "Swipe an item to the left to remove it from the list."),
        groupItem = WalkthroughText("Group your items", "Swipe an item to the right to put it in a group, such as a store or an aisle."),
        recordPrice = WalkthroughText("Note what you paid", "Tap the price on an item to record what you paid. Spending reports add it up."),
        pantryStaples = WalkthroughText("Pantry staples", "Salt, oil and other staples you likely have wait under Pantry staples. Tap the heading to show them. Group headings hide and show their items the same way."),
        selectItems = WalkthroughText("Select several items", "Press and hold an item to select it, then tap others. Move them all to a group or to Pantry staples, or remove them at once."),
        ingredients = WalkthroughText("Your ingredients", "On the Profile tab, open Ingredients to add your own, change their pictures and choose your pantry staples."),
        reminders = WalkthroughText("Get meal reminders", "On Home, tap the bell to turn on a daily reminder for each meal.")
    ),

    // Home-screen widgets
    widget = WidgetStrings(
        nextMeal = "Next meal",
        noUpcomingMeals = "No meals planned for the next 7 days.",
        today = "Today",
        tomorrow = "Tomorrow",
        mealNotes = "Meal Notes",
        noWeekNote = "No notes for this week.",
        shoppingListEmpty = "Nothing to buy this week.",
        recipeOfTheDay = "Recipe of the day",
        shuffleCd = "Show another recipe",
        quickAddTitle = "Add to shopping list",
        addedToShoppingList = { name -> "Added \"$name\" to the shopping list." },
        settingsTitle = "Widget settings",
        showWeekNote = "Show the week's notes"
    ),

    // Feature guide
    featureGuide = "How to use Meal Planner",
    featureGuideReplayWalkthrough = "Replay the walkthrough",
    featureGuideTrySaying = "Try saying",
    featureGuideSections = listOf(
        GuideSection(
            title = "Home",
            items = listOf(
                "See today's meals in meal order. Tap a meal to open its recipe, or View all to open the meal plan.",
                "Add a meal opens the meal plan, and Shopping list opens your shopping list.",
                "The bell opens meal reminder settings.",
                "With Read aloud on in Settings, the speaker button reads today's meals."
            )
        ),
        GuideSection(
            title = "Meal plan",
            items = listOf(
                "Switch between Day and Week at the top. Settings sets which one opens first.",
                "Use the arrows to change the week, the calendar button to jump to a date, and the today button to come back.",
                "Tap Add meal, or + on a day in Week view, pick a recipe, then choose the meal and the date.",
                "Swipe a meal to the left to remove it. The app asks you to confirm first.",
                "In Day view, a meal's ⋮ menu lets you view its recipe, change it to another recipe or remove it.",
                "Write notes for the week in the box at the bottom. They save as you type.",
                "Turn on Lock past dates in Settings so meals on earlier days can't be removed by accident."
            )
        ),
        GuideSection(
            title = "Recipes",
            items = listOf(
                "Search by name, description or ingredient.",
                "The filter button narrows the list by favorites, your own recipes, category, meal type, cuisine and prep time.",
                "Switch between grid and list with the button next to the filter.",
                "Tap + to create a recipe with a photo, ingredients, meal types and steps. Steps are optional.",
                "In the steps editor, Write all lets you type every step at once, one per line.",
                "On a recipe, tap the heart to add it to your favorites, or Add to meal plan to plan it.",
                "With Read aloud on, the speaker reads the ingredients and cook mode reads the steps one by one.",
                "Your favorites and the recipes you created are also on the Profile tab."
            )
        ),
        GuideSection(
            title = "Shopping list",
            items = listOf(
                "The list fills itself from the meals you planned and adds up the same ingredient across recipes.",
                "Choose Week, Day or Range at the top to pick the dates the list covers.",
                "Tap an item to check it off, and tap it again to uncheck it.",
                "Swipe an item to the left to remove it from the list.",
                "Swipe an item to the right to put it in a group, such as a store or an aisle. You can create a new group there.",
                "Tap the folder button to rename or delete groups.",
                "Tap a group's heading to hide or show its items.",
                "Tap Add item for things that aren't in a recipe. Leave the amount empty when it doesn't need one.",
                "When the item isn't one of your ingredients yet, turn on Pantry staple in Add item to put it straight under Pantry staples.",
                "Salt, oil and other staples you likely have sit under Pantry staples at the bottom of the list. Tap the heading to show or hide them.",
                "Press and hold an item to select it, then tap others. Move them to a group, to Pantry staples or back to the list, or remove them all at once.",
                "Tap the price on an item to note what you paid. The list shows the total spent."
            )
        ),
        GuideSection(
            title = "Ingredients",
            items = listOf(
                "Open Ingredients from the Profile tab.",
                "Search by name, or show only your pantry staples or the ingredients you added.",
                "Tap Add ingredients to add several at once. Press Enter after each name.",
                "Tap an ingredient to change its picture or go back to the default one.",
                "Tap the house on an ingredient to make it a pantry staple. Staples start under Pantry staples on the shopping list."
            )
        ),
        englishPantryGuideSection,
        englishPrepAheadGuideSection,
        GuideSection(
            title = "Spending",
            items = listOf(
                "Open Spending reports from the Profile tab.",
                "It adds up the prices you note on the shopping list.",
                "Pick Week, Day or Range to see the total, the average and a bar chart. Tap a bar to see its amount.",
                "Tap the share button to send the report as a PDF."
            )
        ),
        GuideSection(
            title = "Reminders",
            items = listOf(
                "Open Settings, then Notifications, or tap the bell on Home.",
                "Turn on a reminder for breakfast, lunch, dinner or a snack, and tap its time to change it.",
                "The first time, the app asks for permission to send notifications.",
                "Reminders go off every day at about the time you set."
            )
        ),
        GuideSection(
            title = "Backup and restore",
            items = listOf(
                "In Settings, Save a backup file keeps your recipes, meal plans, shopping lists, settings and photos in one .zip file.",
                "Restore from a backup file replaces everything in the app with the backup, then restarts the app.",
                "Keep the backup file somewhere safe, such as your cloud storage, to move your data to a new phone."
            )
        ),
        GuideSection(
            title = "Settings",
            items = listOf(
                "Theme: System, Light or Dark.",
                "Lock past dates, Read aloud, and the meal plan and recipe views that open first.",
                "Currency for prices on the shopping list and in spending reports.",
                "About Meal Planner and the privacy policy."
            )
        ),
        GuideSection(
            title = "Home-screen widgets",
            items = listOf(
                "Press and hold an empty spot on your home screen, tap Widgets and find Meal Planner.",
                "Today's plan shows today's meals. Press and hold it, then tap the settings button to show the week's notes too.",
                "Meal Notes shows the notes you wrote for this week.",
                "Shopping list shows this week's list. Tap an item to check it off.",
                "Next meal shows the next meal you planned. Tap it to open the recipe.",
                "Recipe of the day picks a recipe from your favorites each day. Tap the shuffle button for another one.",
                "Quick add opens a box to add an item to the shopping list without opening the app."
            )
        ),
        GuideSection(
            title = "Ask Gemini",
            items = listOf(
                "On Android 16 and later, Gemini can use Meal Planner for you.",
                "It can read your shopping list, add items to it and check them off.",
                "It can search recipes, read a recipe aloud and add a new recipe.",
                "It can read your meal plan for today or this week and add a recipe to it.",
                "It can tell you how much you spent today, this week or this month."
            ),
            examples = listOf(
                "“Hey Gemini, add milk to my Meal Planner shopping list”",
                "“Hey Gemini, what's on my meal plan today?”",
                "“Hey Gemini, find a chicken adobo recipe in Meal Planner”",
                "“Hey Gemini, how much did I spend this week in Meal Planner?”"
            )
        )
    )
)

/** The feature guide's Pantry section. French and Spanish show it in English until it is translated. */
internal val englishPantryGuideSection: GuideSection
    get() = GuideSection(
        title = "Pantry",
        items = listOf(
            "Open Pantry from the Profile tab to keep a list of what you have at home.",
            "Tap Add to pantry to add several ingredients at once, and tap the X on an item once it's used up.",
            "On the shopping list, tap the pantry button to put the items you checked off into the pantry.",
            "Cook from it shows recipes that use what you have and miss two ingredients at most, with the missing ones listed. Staples count as at home.",
            "Tap an item to set when it expires. Items that expire within three days move to Use soon, and recipes that use them come first in Cook from it.",
            "A reminder each morning lists what expires today or tomorrow. Change its time or turn it off in Notifications."
        )
    )

/** The feature guide's Prep ahead section. French and Spanish show it in English until it is translated. */
internal val englishPrepAheadGuideSection: GuideSection
    get() = GuideSection(
        title = "Prep ahead",
        items = listOf(
            "Add a prep-ahead note to a recipe for anything to do the day before, such as thawing meat or soaking beans. Some built-in recipes come with one.",
            "The note shows on the recipe, above the ingredients.",
            "Each evening, a reminder lists tomorrow's planned meals that have a note. Change its time or turn it off in Notifications."
        )
    )
