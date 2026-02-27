package moe.stmz.recipebook

data class Recipe(
    val id: Int,
    val name: String,
    val categoryId: Int,
    val time: Int,
    val difficultyId: Int,
    val photo: String?,
    var isFavorite: Boolean
)
