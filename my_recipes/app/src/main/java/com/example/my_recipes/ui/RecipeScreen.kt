package com.example.my_recipes.ui

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.RestaurantMenu
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.my_recipes.data.SampleData
import com.example.my_recipes.ui.components.AiChefDialog
import com.example.my_recipes.ui.components.DeleteRecipeDialog
import com.example.my_recipes.ui.components.RecipeCard
import com.example.my_recipes.ui.components.RecipeDetailSheet
import com.example.my_recipes.ui.components.RecipeFormDialog
import com.example.my_recipes.ui.components.RecipeSearchBar
import com.example.my_recipes.ui.components.SettingsDialog

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RecipeScreen(
    viewModel: RecipeViewModel = viewModel(),
    modifier: Modifier = Modifier,
) {
    val searchQuery by viewModel.searchQuery.collectAsState()
    val suggestions by viewModel.suggestions.collectAsState()
    val selectedCategory by viewModel.selectedCategory.collectAsState()
    val recipes by viewModel.filteredRecipes.collectAsState()
    val selectedRecipe by viewModel.selectedRecipe.collectAsState()
    val favoriteIds by viewModel.favoriteIds.collectAsState()
    val isFormOpen by viewModel.isFormOpen.collectAsState()
    val isAiChefOpen by viewModel.isAiChefOpen.collectAsState()
    val isSettingsOpen by viewModel.isSettingsOpen.collectAsState()
    val language by viewModel.language.collectAsState()
    val themeMode by viewModel.themeMode.collectAsState()
    val recipeToEdit by viewModel.recipeToEdit.collectAsState()
    val recipeToDelete by viewModel.recipeToDelete.collectAsState()

    val strings = remember(language) { AppStrings(language) }
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        floatingActionButton = {
            Column(
                horizontalAlignment = Alignment.End,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // 1. Nový recept
                RecipeIconButton(
                    contentDescription = strings.newRecipe,
                    icon = Icons.Default.Add,
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                    onClick = viewModel::openAddRecipeDialog
                )

                // 2. AI Šéf
                RecipeIconButton(
                    contentDescription = strings.aiChef,
                    icon = Icons.Default.AutoAwesome,
                    containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                    contentColor = MaterialTheme.colorScheme.onTertiaryContainer,
                    onClick = viewModel::openAiChefDialog
                )

                // 3. Nastavenia
                RecipeIconButton(
                    contentDescription = strings.settings,
                    icon = Icons.Default.Settings,
                    containerColor = MaterialTheme.colorScheme.secondaryContainer,
                    contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                    onClick = viewModel::openSettingsDialog
                )
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp)
        ) {
            Spacer(modifier = Modifier.height(16.dp))

            // App Title Header
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = strings.appTitle,
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = strings.searchSubtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f)
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Quick Search Bar with Instant Autocomplete Suggestions
            RecipeSearchBar(
                query = searchQuery,
                onQueryChanged = viewModel::onQueryChanged,
                suggestions = suggestions,
                onSuggestionSelected = viewModel::onSuggestionSelected,
                onClearSearch = viewModel::clearSearch,
                strings = strings
            )

            Spacer(modifier = Modifier.height(14.dp))

            // Categories Filter Chips
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                SampleData.categories.forEach { category ->
                    val translatedCatName = strings.translateCategory(category)
                    val isSelected = selectedCategory == category
                    FilterChip(
                        selected = isSelected,
                        onClick = { viewModel.onCategorySelected(category) },
                        label = {
                            Text(
                                text = translatedCatName,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                            )
                        },
                        shape = RoundedCornerShape(16.dp),
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primary,
                            selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Results count text
            Text(
                text = strings.foundRecipes(recipes.size),
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(start = 4.dp, bottom = 8.dp)
            )

            // Recipe List or Empty state
            if (recipes.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.RestaurantMenu,
                            contentDescription = null,
                            modifier = Modifier.size(64.dp),
                            tint = MaterialTheme.colorScheme.outline
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = strings.noRecipesFound,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = strings.tryDifferentSearch,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                        )
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(bottom = 150.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(recipes, key = { it.id }) { recipe ->
                        RecipeCard(
                            recipe = recipe,
                            strings = strings,
                            onRecipeClick = viewModel::onRecipeClick,
                            onRecipeLongClick = viewModel::openDeleteRecipeDialog
                        )
                    }
                }
            }
        }

        // Modal Bottom Sheet for Recipe Details
        selectedRecipe?.let { recipe ->
            RecipeDetailSheet(
                recipe = recipe,
                isFavorite = favoriteIds.contains(recipe.id),
                strings = strings,
                onDismiss = viewModel::dismissRecipeDetail,
                onFavoriteToggle = viewModel::toggleFavorite,
                onEditClick = viewModel::openEditRecipeDialog,
                sheetState = sheetState
            )
        }

        // Dialog for Adding or Editing a Recipe
        if (isFormOpen) {
            RecipeFormDialog(
                recipeToEdit = recipeToEdit,
                strings = strings,
                onDismiss = viewModel::dismissRecipeFormDialog,
                onSave = viewModel::saveRecipe
            )
        }

        // AI Chef Assistant Dialog
        if (isAiChefOpen) {
            AiChefDialog(
                strings = strings,
                onDismiss = viewModel::dismissAiChefDialog,
                onAddRecipeToLibrary = { generatedRecipe ->
                    viewModel.saveRecipe(generatedRecipe)
                }
            )
        }

        // Settings Dialog
        if (isSettingsOpen) {
            SettingsDialog(
                currentLanguage = language,
                currentThemeMode = themeMode,
                strings = strings,
                onLanguageSelected = viewModel::setLanguage,
                onThemeModeSelected = viewModel::setThemeMode,
                onDismiss = viewModel::dismissSettingsDialog
            )
        }

        // Confirmation Modal Dialog for Deleting a Recipe
        recipeToDelete?.let { recipe ->
            DeleteRecipeDialog(
                recipe = recipe,
                strings = strings,
                onDismiss = viewModel::dismissDeleteRecipeDialog,
                onConfirmDelete = viewModel::deleteRecipe
            )
        }
    }
}

@Composable
fun RecipeIconButton(
    contentDescription: String,
    icon: ImageVector,
    containerColor: Color,
    contentColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    FloatingActionButton(
        onClick = onClick,
        containerColor = containerColor,
        contentColor = contentColor,
        shape = RoundedCornerShape(16.dp),
        modifier = modifier.size(48.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            modifier = Modifier.size(22.dp)
        )
    }
}
