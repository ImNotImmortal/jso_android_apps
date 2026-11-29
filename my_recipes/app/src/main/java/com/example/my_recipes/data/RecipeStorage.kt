package com.example.my_recipes.data

import android.content.Context
import android.net.Uri
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.io.FileOutputStream

object RecipeStorage {
    private const val FILE_NAME = "recipes_storage.json"

    fun saveRecipes(context: Context, recipes: List<Recipe>) {
        try {
            val jsonArray = JSONArray()
            recipes.forEach { recipe ->
                val obj = JSONObject().apply {
                    put("id", recipe.id)
                    put("title", recipe.title)
                    put("categories", JSONArray(recipe.categories))
                    put("prepTimeMinutes", recipe.prepTimeMinutes)
                    put("difficulty", recipe.difficulty)
                    put("calories", recipe.calories)
                    put("servings", recipe.servings)
                    put("description", recipe.description)
                    put("ingredients", JSONArray(recipe.ingredients))
                    put("instructions", JSONArray(recipe.instructions))
                    put("iconEmoji", recipe.iconEmoji)
                    put("photoUris", JSONArray(recipe.photoUris))
                }
                jsonArray.put(obj)
            }

            val file = File(context.filesDir, FILE_NAME)
            FileOutputStream(file).use { stream ->
                stream.write(jsonArray.toString().toByteArray())
            }
        } catch (_: Exception) {}
    }

    fun loadRecipes(context: Context): List<Recipe>? {
        try {
            val file = File(context.filesDir, FILE_NAME)
            if (!file.exists()) return null

            val jsonString = file.readText()
            val jsonArray = JSONArray(jsonString)
            val list = mutableListOf<Recipe>()

            for (i in 0 until jsonArray.length()) {
                val obj = jsonArray.getJSONObject(i)

                val categoriesList = mutableListOf<String>()
                val catArr = obj.optJSONArray("categories")
                if (catArr != null) {
                    for (j in 0 until catArr.length()) {
                        categoriesList.add(catArr.getString(j))
                    }
                } else {
                    categoriesList.add(obj.optString("category", "Hlavné jedlá"))
                }

                val ingredientsList = mutableListOf<String>()
                val ingArr = obj.optJSONArray("ingredients")
                if (ingArr != null) {
                    for (j in 0 until ingArr.length()) {
                        ingredientsList.add(ingArr.getString(j))
                    }
                }

                val instructionsList = mutableListOf<String>()
                val instArr = obj.optJSONArray("instructions")
                if (instArr != null) {
                    for (j in 0 until instArr.length()) {
                        instructionsList.add(instArr.getString(j))
                    }
                }

                val photoList = mutableListOf<String>()
                val photoArr = obj.optJSONArray("photoUris")
                if (photoArr != null) {
                    for (j in 0 until photoArr.length()) {
                        photoList.add(photoArr.getString(j))
                    }
                }

                list.add(
                    Recipe(
                        id = obj.getString("id"),
                        title = obj.getString("title"),
                        categories = categoriesList,
                        prepTimeMinutes = obj.optInt("prepTimeMinutes", 30),
                        difficulty = obj.optString("difficulty", "Stredné"),
                        calories = obj.optInt("calories", 400),
                        servings = obj.optInt("servings", 4),
                        description = obj.optString("description", ""),
                        ingredients = ingredientsList,
                        instructions = instructionsList,
                        iconEmoji = obj.optString("iconEmoji", "🍳"),
                        photoUris = photoList
                    )
                )
            }
            return list
        } catch (_: Exception) {
            return null
        }
    }

    fun savePhotoPermanently(context: Context, uriString: String): String {
        try {
            val uri = Uri.parse(uriString)
            // If already internal file, return as is
            if (uriString.contains(context.filesDir.absolutePath)) {
                return uriString
            }

            val inputStream = context.contentResolver.openInputStream(uri) ?: return uriString
            val imagesDir = File(context.filesDir, "recipe_images").apply { mkdirs() }
            val file = File(imagesDir, "img_${System.currentTimeMillis()}_${java.util.UUID.randomUUID()}.jpg")

            FileOutputStream(file).use { outputStream ->
                inputStream.copyTo(outputStream)
            }
            inputStream.close()

            return Uri.fromFile(file).toString()
        } catch (_: Exception) {
            return uriString
        }
    }
}
