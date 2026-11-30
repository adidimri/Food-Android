package com.adidimri.foody.ui.recipes

import androidx.annotation.StringRes
import com.adidimri.foody.R
import com.adidimri.foody.core.model.DietType
import com.adidimri.foody.core.model.MealType

@get:StringRes
val MealType.labelRes: Int
    get() = when (this) {
        MealType.MAIN_COURSE -> R.string.meal_main_course
        MealType.SIDE_DISH -> R.string.meal_side_dish
        MealType.DESSERT -> R.string.meal_dessert
        MealType.APPETIZER -> R.string.meal_appetizer
        MealType.SALAD -> R.string.meal_salad
        MealType.BREAD -> R.string.meal_bread
        MealType.BREAKFAST -> R.string.meal_breakfast
        MealType.SOUP -> R.string.meal_soup
        MealType.BEVERAGE -> R.string.meal_beverage
        MealType.SAUCE -> R.string.meal_sauce
        MealType.MARINADE -> R.string.meal_marinade
        MealType.FINGER_FOOD -> R.string.meal_finger_food
        MealType.SNACK -> R.string.meal_snack
        MealType.DRINK -> R.string.meal_drink
    }

@get:StringRes
val DietType.labelRes: Int
    get() = when (this) {
        DietType.GLUTEN_FREE -> R.string.diet_gluten_free
        DietType.KETOGENIC -> R.string.diet_ketogenic
        DietType.VEGETARIAN -> R.string.diet_vegetarian
        DietType.VEGAN -> R.string.diet_vegan
        DietType.PESCETARIAN -> R.string.diet_pescetarian
        DietType.PALEO -> R.string.diet_paleo
        DietType.PRIMAL -> R.string.diet_primal
        DietType.WHOLE30 -> R.string.diet_whole30
    }
