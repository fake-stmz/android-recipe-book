package moe.stmz.recipebook

data class Ingredient(
    val id: Int,
    val recipeId: Int,
    val name: String,
    val quantity: String
)
