package moe.stmz.recipebook

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

class DatabaseHelper(context: Context) :
    SQLiteOpenHelper(context, "recipes.db", null, 1) {

    override fun onCreate(db: SQLiteDatabase) {

        db.execSQL("""
            CREATE TABLE Category(
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                name TEXT NOT NULL
            )
        """)

        db.execSQL("""
            CREATE TABLE Difficulty(
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                name TEXT NOT NULL
            )
        """)

        db.execSQL("""
            CREATE TABLE Recipe(
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                name TEXT,
                category INTEGER,
                time INTEGER,
                difficulty INTEGER,
                photo TEXT,
                favorite INTEGER DEFAULT 0,
                FOREIGN KEY(category) REFERENCES Category(id),
                FOREIGN KEY(difficulty) REFERENCES Difficulty(id)
            )
        """)

        db.execSQL("""
            CREATE TABLE Ingredient(
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                name TEXT,
                recipe INTEGER,
                quantity TEXT,
                FOREIGN KEY(recipe) REFERENCES Recipe(id)
            )
        """)

        db.execSQL("""
            CREATE TABLE Step(
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                recipe INTEGER,
                number INTEGER,
                description TEXT,
                FOREIGN KEY(recipe) REFERENCES Recipe(id)
            )
        """)

        insertInitialData(db)
    }

    private fun insertInitialData(db: SQLiteDatabase) {
        listOf("Завтрак","Обед","Ужин","Десерт")
            .forEach { db.execSQL("INSERT INTO Category(name) VALUES('$it')") }

        listOf("Низкий","Средний","Высокий")
            .forEach { db.execSQL("INSERT INTO Difficulty(name) VALUES('$it')") }
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {}

    fun getRecipesByCategory(catId: Int, query: String? = null): List<Recipe> {

        val list = mutableListOf<Recipe>()
        val db = readableDatabase

        val sql = if (query.isNullOrEmpty()) {
            """
        SELECT DISTINCT Recipe.*
        FROM Recipe
        WHERE category=?
        """
        } else {
            """
        SELECT DISTINCT Recipe.*
        FROM Recipe
        LEFT JOIN Ingredient ON Recipe.id = Ingredient.recipe
        WHERE Recipe.category=?
        AND (
            Recipe.name LIKE ?
            OR Ingredient.name LIKE ?
        )
        """
        }

        val cursor = if (query.isNullOrEmpty()) {
            db.rawQuery(sql, arrayOf(catId.toString()))
        } else {
            val like = "%$query%"
            db.rawQuery(sql, arrayOf(catId.toString(), like, like))
        }

        while (cursor.moveToNext()) {
            list.add(
                Recipe(
                    cursor.getInt(0),
                    cursor.getString(1),
                    cursor.getInt(2),
                    cursor.getInt(3),
                    cursor.getInt(4),
                    cursor.getString(5),
                    cursor.getInt(6) == 1
                )
            )
        }

        cursor.close()
        return list
    }

    fun toggleFavorite(id:Int){
        writableDatabase.execSQL(
            "UPDATE Recipe SET favorite = CASE favorite WHEN 1 THEN 0 ELSE 1 END WHERE id=?",
            arrayOf(id)
        )
    }

    fun insertRecipe(recipe: Recipe): Long {
        val cv = ContentValues()
        cv.put("name", recipe.name)
        cv.put("category", recipe.categoryId)
        cv.put("time", recipe.time)
        cv.put("difficulty", recipe.difficultyId)
        cv.put("photo", recipe.photo)
        cv.put("favorite", 0)
        return writableDatabase.insert("Recipe", null, cv)
    }

    fun insertIngredient(recipeId:Int, name:String, quantity:String){
        val cv = ContentValues()
        cv.put("name", name)
        cv.put("recipe", recipeId)
        cv.put("quantity", quantity)
        writableDatabase.insert("Ingredient", null, cv)
    }

    fun insertStep(recipeId:Int, number:Int, desc:String){
        val cv = ContentValues()
        cv.put("recipe", recipeId)
        cv.put("number", number)
        cv.put("description", desc)
        writableDatabase.insert("Step", null, cv)
    }

    fun getIngredients(recipeId:Int): List<Ingredient>{
        val list= mutableListOf<Ingredient>()
        val c = readableDatabase.rawQuery(
            "SELECT * FROM Ingredient WHERE recipe=?",
            arrayOf(recipeId.toString())
        )
        while(c.moveToNext()){
            list.add(
                Ingredient(
                    c.getInt(0),
                    c.getInt(2),
                    c.getString(1),
                    c.getString(3)
                )
            )
        }
        c.close()
        return list
    }

    fun getSteps(recipeId:Int): List<Step>{
        val list= mutableListOf<Step>()
        val c = readableDatabase.rawQuery(
            "SELECT * FROM Step WHERE recipe=? ORDER BY number",
            arrayOf(recipeId.toString())
        )
        while(c.moveToNext()){
            list.add(
                Step(
                    c.getInt(0),
                    c.getInt(1),
                    c.getInt(2),
                    c.getString(3)
                )
            )
        }
        c.close()
        return list
    }
}