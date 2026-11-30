package com.adidimri.foody.core.model

/**
 * Everything that defines a recipe search. Persisted in DataStore so the list the user
 * sees after a restart matches the filters shown on screen.
 */
data class SearchParams(
    val mealType: MealType? = DEFAULT_MEAL_TYPE,
    val dietType: DietType? = null,
    val query: String = "",
) {
    companion object {
        val DEFAULT_MEAL_TYPE = MealType.MAIN_COURSE
    }
}

/** Spoonacular `type` values. [apiValue] is also the stable key stored in DataStore. */
enum class MealType(val apiValue: String) {
    MAIN_COURSE("main course"),
    SIDE_DISH("side dish"),
    DESSERT("dessert"),
    APPETIZER("appetizer"),
    SALAD("salad"),
    BREAD("bread"),
    BREAKFAST("breakfast"),
    SOUP("soup"),
    BEVERAGE("beverage"),
    SAUCE("sauce"),
    MARINADE("marinade"),
    FINGER_FOOD("fingerfood"),
    SNACK("snack"),
    DRINK("drink");

    companion object {
        fun fromApiValue(value: String?): MealType? = entries.firstOrNull { it.apiValue == value }
    }
}

/** Spoonacular `diet` values. [apiValue] is also the stable key stored in DataStore. */
enum class DietType(val apiValue: String) {
    GLUTEN_FREE("gluten free"),
    KETOGENIC("ketogenic"),
    VEGETARIAN("vegetarian"),
    VEGAN("vegan"),
    PESCETARIAN("pescetarian"),
    PALEO("paleo"),
    PRIMAL("primal"),
    WHOLE30("whole30");

    companion object {
        fun fromApiValue(value: String?): DietType? = entries.firstOrNull { it.apiValue == value }
    }
}
