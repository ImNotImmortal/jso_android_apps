package com.example.my_recipes.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import com.example.my_recipes.data.Recipe
import com.example.my_recipes.data.RecipeStorage
import com.example.my_recipes.data.SampleData
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.text.Normalizer

class RecipeViewModel(application: Application) : AndroidViewModel(application) {
    private val appContext = application.applicationContext

    private val _allRecipes = MutableStateFlow<List<Recipe>>(
        RecipeStorage.loadRecipes(appContext) ?: SampleData.recipes
    )

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _selectedCategory = MutableStateFlow("Všetky")
    val selectedCategory: StateFlow<String> = _selectedCategory.asStateFlow()

    private val _filteredRecipes = MutableStateFlow<List<Recipe>>(SampleData.recipes)
    val filteredRecipes: StateFlow<List<Recipe>> = _filteredRecipes.asStateFlow()

    private val _suggestions = MutableStateFlow<List<String>>(emptyList())
    val suggestions: StateFlow<List<String>> = _suggestions.asStateFlow()

    private val _selectedRecipe = MutableStateFlow<Recipe?>(null)
    val selectedRecipe: StateFlow<Recipe?> = _selectedRecipe.asStateFlow()

    private val _isFormOpen = MutableStateFlow(false)
    val isFormOpen: StateFlow<Boolean> = _isFormOpen.asStateFlow()

    private val _isAiChefOpen = MutableStateFlow(false)
    val isAiChefOpen: StateFlow<Boolean> = _isAiChefOpen.asStateFlow()

    private val _isSettingsOpen = MutableStateFlow(false)
    val isSettingsOpen: StateFlow<Boolean> = _isSettingsOpen.asStateFlow()

    private val _language = MutableStateFlow("system")
    val language: StateFlow<String> = _language.asStateFlow()

    private val _themeMode = MutableStateFlow(ThemeMode.SYSTEM)
    val themeMode: StateFlow<ThemeMode> = _themeMode.asStateFlow()

    private val _recipeToEdit = MutableStateFlow<Recipe?>(null)
    val recipeToEdit: StateFlow<Recipe?> = _recipeToEdit.asStateFlow()

    private val _recipeToDelete = MutableStateFlow<Recipe?>(null)
    val recipeToDelete: StateFlow<Recipe?> = _recipeToDelete.asStateFlow()

    private val _favoriteIds = MutableStateFlow<Set<String>>(emptySet())
    val favoriteIds: StateFlow<Set<String>> = _favoriteIds.asStateFlow()

    init {
        updateFilteredList()
    }

    fun openSettingsDialog() {
        _isSettingsOpen.value = true
    }

    fun dismissSettingsDialog() {
        _isSettingsOpen.value = false
    }

    fun setLanguage(lang: String) {
        _language.value = lang
    }

    fun setThemeMode(mode: ThemeMode) {
        _themeMode.value = mode
    }

    fun onQueryChanged(query: String) {
        _searchQuery.value = query
        generateSuggestions(query)
        updateFilteredList()
    }

    fun onSuggestionSelected(suggestion: String) {
        _searchQuery.value = suggestion
        _suggestions.value = emptyList()
        updateFilteredList()
    }

    fun onCategorySelected(category: String) {
        _selectedCategory.value = category
        updateFilteredList()
    }

    fun onRecipeClick(recipe: Recipe) {
        _selectedRecipe.value = recipe
    }

    fun dismissRecipeDetail() {
        _selectedRecipe.value = null
    }

    fun openAddRecipeDialog() {
        _recipeToEdit.value = null
        _isFormOpen.value = true
    }

    fun openEditRecipeDialog(recipe: Recipe) {
        _recipeToEdit.value = recipe
        _isFormOpen.value = true
    }

    fun openDeleteRecipeDialog(recipe: Recipe) {
        _recipeToDelete.value = recipe
    }

    fun dismissDeleteRecipeDialog() {
        _recipeToDelete.value = null
    }

    fun deleteRecipe(recipe: Recipe) {
        val currentList = _allRecipes.value.toMutableList()
        currentList.removeAll { it.id == recipe.id }
        _allRecipes.value = currentList
        persistRecipes()

        if (_selectedRecipe.value?.id == recipe.id) {
            _selectedRecipe.value = null
        }
        _recipeToDelete.value = null
        updateFilteredList()
    }

    fun dismissRecipeFormDialog() {
        _isFormOpen.value = false
        _recipeToEdit.value = null
    }

    fun openAiChefDialog() {
        _isAiChefOpen.value = true
    }

    fun dismissAiChefDialog() {
        _isAiChefOpen.value = false
    }

    fun saveRecipe(recipe: Recipe) {
        val currentList = _allRecipes.value.toMutableList()
        val index = currentList.indexOfFirst { it.id == recipe.id }
        if (index >= 0) {
            currentList[index] = recipe
        } else {
            currentList.add(0, recipe)
        }
        _allRecipes.value = currentList
        persistRecipes()

        if (_selectedRecipe.value?.id == recipe.id) {
            _selectedRecipe.value = recipe
        }
        _isFormOpen.value = false
        _recipeToEdit.value = null
        updateFilteredList()
    }

    fun toggleFavorite(recipeId: String) {
        val current = _favoriteIds.value.toMutableSet()
        if (current.contains(recipeId)) {
            current.remove(recipeId)
        } else {
            current.add(recipeId)
        }
        _favoriteIds.value = current
        persistRecipes()
    }

    fun clearSearch() {
        _searchQuery.value = ""
        _suggestions.value = emptyList()
        updateFilteredList()
    }

    private fun persistRecipes() {
        RecipeStorage.saveRecipes(appContext, _allRecipes.value)
    }

    private fun generateSuggestions(rawQuery: String) {
        val q = normalizeText(rawQuery.trim())
        if (q.isBlank()) {
            _suggestions.value = emptyList()
            return
        }

        val resultSet = LinkedHashSet<String>()

        // 1. Match recipe titles
        _allRecipes.value.forEach { recipe ->
            val normTitle = normalizeText(recipe.title)
            if (normTitle.contains(q)) {
                resultSet.add(recipe.title)
            }
        }

        // 2. Match categories
        SampleData.categories.filter { it != "Všetky" }.forEach { cat ->
            if (normalizeText(cat).contains(q)) {
                resultSet.add("Kategória: $cat")
            }
        }

        // 3. Match ingredients
        _allRecipes.value.forEach { recipe ->
            recipe.ingredients.forEach { ing ->
                val normIng = normalizeText(ing)
                if (normIng.contains(q)) {
                    val cleanIng = ing.replace(Regex("^[0-9./]+\\s*(g|ml|ks|PL|ČL|balíček|hlávky|plátky)?\\s*"), "").trim()
                        .replaceFirstChar { if (it.isLowerCase()) it.titlecase() else it.toString() }
                    if (cleanIng.isNotBlank()) {
                        resultSet.add("Ingrediencia: $cleanIng")
                    }
                }
            }
        }

        _suggestions.value = resultSet.take(7).toList()
    }

    private fun updateFilteredList() {
        val q = normalizeText(_searchQuery.value.trim())
        val category = _selectedCategory.value

        _filteredRecipes.value = _allRecipes.value.filter { recipe ->
            val matchesCategory = (category == "Všetky" || recipe.categories.contains(category))

            val matchesQuery = if (q.isBlank()) {
                true
            } else {
                val normTitle = normalizeText(recipe.title)
                val normDesc = normalizeText(recipe.description)
                val normCategories = recipe.categories.joinToString(" ") { normalizeText(it) }
                val normIngredients = recipe.ingredients.joinToString(" ") { normalizeText(it) }

                normTitle.contains(q) ||
                        normDesc.contains(q) ||
                        normCategories.contains(q) ||
                        normIngredients.contains(q)
            }

            matchesCategory && matchesQuery
        }
    }

    private fun normalizeText(text: String): String {
        val normalized = Normalizer.normalize(text, Normalizer.Form.NFD)
        return normalized.replace(Regex("\\p{InCombiningDiacriticalMarks}+"), "").lowercase()
    }
}
