package com.adidimri.foody.testing

import com.adidimri.foody.core.model.DietFlags
import com.adidimri.foody.core.model.Ingredient
import com.adidimri.foody.core.model.Recipe

/** Hand-written sample recipes. Tests and screenshots never call the real Spoonacular API. */
object TestData {

    val shakshuka = Recipe(
        id = 1001,
        title = "Smoky Shakshuka with Feta",
        imageUrl = "https://img.example.test/1001.jpg",
        summary = "Eggs gently poached in a spiced tomato and pepper sauce, finished with crumbled feta and fresh herbs. A one-pan dinner that is ready in half an hour.",
        readyInMinutes = 30,
        servings = 4,
        likes = 412,
        sourceName = "Foody Test Kitchen",
        sourceUrl = "https://example.test/recipes/shakshuka",
        diet = DietFlags(vegetarian = true, glutenFree = true),
        ingredients = listOf(
            Ingredient("olive oil", "2 tbsp olive oil", 2.0, "tbsp"),
            Ingredient("onion", "1 onion, finely chopped", 1.0, ""),
            Ingredient("red pepper", "2 red peppers, sliced", 2.0, ""),
            Ingredient("tomatoes", "800 g canned tomatoes", 800.0, "g"),
            Ingredient("smoked paprika", "1 tsp smoked paprika", 1.0, "tsp"),
            Ingredient("eggs", "6 eggs", 6.0, ""),
            Ingredient("feta", "100 g feta, crumbled", 100.0, "g"),
        ),
        steps = listOf(
            "Soften the onion and peppers in the olive oil for 8 minutes.",
            "Stir in the paprika and tomatoes and simmer until thick, about 10 minutes.",
            "Make six wells, crack in the eggs, cover and cook until the whites are set.",
            "Scatter over the feta and herbs and serve straight from the pan.",
        ),
    )

    val buddhaBowl = Recipe(
        id = 1002,
        title = "Rainbow Buddha Bowl",
        imageUrl = "https://img.example.test/1002.jpg",
        summary = "Roasted chickpeas, quinoa, avocado and crunchy vegetables with a lemon tahini dressing.",
        readyInMinutes = 25,
        servings = 2,
        likes = 1290,
        sourceName = "Foody Test Kitchen",
        sourceUrl = "https://example.test/recipes/buddha-bowl",
        diet = DietFlags(vegan = true, vegetarian = true, glutenFree = true, dairyFree = true, veryHealthy = true),
        ingredients = listOf(
            Ingredient("quinoa", "1 cup quinoa", 1.0, "cup"),
            Ingredient("chickpeas", "1 can chickpeas", 1.0, "can"),
            Ingredient("avocado", "1 avocado", 1.0, ""),
        ),
        steps = listOf("Roast the chickpeas.", "Cook the quinoa.", "Assemble and drizzle with dressing."),
    )

    val pastaPomodoro = Recipe(
        id = 1003,
        title = "Weeknight Pasta Pomodoro",
        imageUrl = "https://img.example.test/1003.jpg",
        summary = "Spaghetti tossed in a quick garlic, basil and cherry tomato sauce.",
        readyInMinutes = 20,
        servings = 4,
        likes = 876,
        sourceName = "Foody Test Kitchen",
        sourceUrl = "https://example.test/recipes/pomodoro",
        diet = DietFlags(vegetarian = true, cheap = true),
        ingredients = listOf(Ingredient("spaghetti", "400 g spaghetti", 400.0, "g")),
        steps = emptyList(),
    )

    val lemonSalmon = Recipe(
        id = 1004,
        title = "Lemon Herb Salmon Traybake",
        imageUrl = "https://img.example.test/1004.jpg",
        summary = "Salmon fillets roasted with new potatoes, green beans and a lemon herb butter.",
        readyInMinutes = 35,
        servings = 4,
        likes = 655,
        sourceName = "Foody Test Kitchen",
        sourceUrl = "https://example.test/recipes/salmon",
        diet = DietFlags(glutenFree = true, veryHealthy = true),
        ingredients = listOf(Ingredient("salmon", "4 salmon fillets", 4.0, "")),
        steps = emptyList(),
    )

    val pancakes = Recipe(
        id = 1005,
        title = "Fluffy Blueberry Pancakes",
        imageUrl = "https://img.example.test/1005.jpg",
        summary = "Thick buttermilk pancakes studded with blueberries and served with maple syrup.",
        readyInMinutes = 15,
        servings = 3,
        likes = 2048,
        sourceName = "Foody Test Kitchen",
        sourceUrl = "https://example.test/recipes/pancakes",
        diet = DietFlags(vegetarian = true),
        ingredients = listOf(
            Ingredient("flour", "200 g flour", 200.0, "g"),
            Ingredient("baking powder", "2 tsp baking powder", 2.0, "tsp"),
            Ingredient("buttermilk", "300 ml buttermilk", 300.0, "ml"),
            Ingredient("eggs", "2 eggs", 2.0, ""),
            Ingredient("blueberries", "150 g blueberries", 150.0, "g"),
            Ingredient("maple syrup", "maple syrup, to serve", 0.0, ""),
        ),
        steps = listOf(
            "Whisk the flour and baking powder, then beat in the buttermilk and eggs.",
            "Fold in most of the blueberries.",
            "Cook ladlefuls in a buttered pan until bubbles appear, then flip.",
            "Stack, top with the remaining berries and drizzle with maple syrup.",
        ),
    )

    val all = listOf(shakshuka, buddhaBowl, pastaPomodoro, lemonSalmon, pancakes)
}
