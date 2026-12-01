package org.utl.cafeteriarulos.models

data class DrinkApiResponse(
    val drinks: List<DrinkItem>?
)

data class DrinkItem(
    val idDrink: String?,
    val strDrink: String?,
    val strCategory: String?,
    val strAlcoholic: String?,
    val strInstructionsES: String?,
    val strInstructions: String?,
    val strDrinkThumb: String?,
    val strIngredient1: String?,
    val strIngredient2: String?,
    val strIngredient3: String?,
    val strIngredient4: String?
)

data class MealApiResponse(
    val meals: List<MealItem>?
)

data class MealItem(
    val idMeal: String?,
    val strMeal: String?,
    val strCategory: String?,
    val strInstructions: String?,
    val strMealThumb: String?,
    val strIngredient1: String?,
    val strIngredient2: String?,
    val strIngredient3: String?,
    val strIngredient4: String?
)