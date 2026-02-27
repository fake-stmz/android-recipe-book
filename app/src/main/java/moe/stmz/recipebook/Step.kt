package moe.stmz.recipebook

data class Step(
    val id: Int,
    val recipeId: Int,
    val number: Int,
    val description: String
)
