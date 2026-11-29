package com.example.my_recipes.data

data class Recipe(
    val id: String,
    val title: String,
    val categories: List<String>,
    val prepTimeMinutes: Int,
    val difficulty: String, // "Ľahké", "Stredné", "Náročné"
    val calories: Int,
    val servings: Int = 4,
    val description: String,
    val ingredients: List<String>,
    val instructions: List<String>,
    val iconEmoji: String = "🍳",
    val photoUris: List<String> = emptyList()
) {
    // Backward compatibility helper
    val category: String
        get() = categories.firstOrNull() ?: "Hlavné jedlá"
}
