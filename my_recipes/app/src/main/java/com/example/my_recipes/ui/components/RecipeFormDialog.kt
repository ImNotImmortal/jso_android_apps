package com.example.my_recipes.ui.components

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.ContentPaste
import androidx.compose.material.icons.filled.Label
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.InputChip
import androidx.compose.material3.InputChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil.compose.AsyncImage
import com.example.my_recipes.data.Recipe
import com.example.my_recipes.data.RecipeStorage
import com.example.my_recipes.data.SampleData
import com.example.my_recipes.ui.AppStrings
import org.json.JSONObject
import java.io.File
import java.io.FileOutputStream
import java.util.UUID

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun RecipeFormDialog(
    recipeToEdit: Recipe?,
    strings: AppStrings,
    onDismiss: () -> Unit,
    onSave: (Recipe) -> Unit,
    modifier: Modifier = Modifier,
) {
    val isEditing = recipeToEdit != null

    var title by remember { mutableStateOf(recipeToEdit?.title ?: "") }
    var selectedCategories by remember {
        mutableStateOf(recipeToEdit?.categories?.toSet() ?: setOf("Hlavné jedlá"))
    }
    var prepTimeMinutes by remember { mutableStateOf(recipeToEdit?.prepTimeMinutes?.toString() ?: "30") }
    var difficulty by remember { mutableStateOf(recipeToEdit?.difficulty ?: "Stredné") }
    var calories by remember { mutableStateOf(recipeToEdit?.calories?.toString() ?: "450") }
    var description by remember { mutableStateOf(recipeToEdit?.description ?: "") }
    var ingredientsText by remember { mutableStateOf(recipeToEdit?.ingredients?.joinToString("\n") ?: "") }
    var instructionsText by remember { mutableStateOf(recipeToEdit?.instructions?.joinToString("\n") ?: "") }
    var iconEmoji by remember { mutableStateOf(recipeToEdit?.iconEmoji ?: "🍳") }
    var photoUris by remember { mutableStateOf(recipeToEdit?.photoUris ?: emptyList()) }

    val popularEmojis = listOf("🍳", "🍕", "🥩", "🥗", "🍲", "🥞", "🍰", "🥣", "🍔", "🥖")
    var customEmojis by remember {
        mutableStateOf(
            if (recipeToEdit != null && recipeToEdit.iconEmoji.isNotBlank() && !popularEmojis.contains(recipeToEdit.iconEmoji)) {
                listOf(recipeToEdit.iconEmoji)
            } else {
                emptyList()
            }
        )
    }

    var showJsonModal by remember { mutableStateOf(false) }
    var showTagModal by remember { mutableStateOf(false) }
    var showCustomEmojiDialog by remember { mutableStateOf(false) }

    val context = LocalContext.current
    val galleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetMultipleContents()
    ) { uris ->
        if (uris.isNotEmpty()) {
            val urisToProcess = uris.take(5)
            val compressedUris = urisToProcess.map { uri ->
                val compressed = compressImageUri(context, uri.toString())
                RecipeStorage.savePhotoPermanently(context, compressed)
            }
            photoUris = photoUris + compressedUris
        }
    }

    val availableDifficulties = listOf("Ľahké", "Stredné", "Náročné")

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Card(
            modifier = modifier
                .fillMaxWidth(0.92f)
                .padding(vertical = 24.dp),
            shape = RoundedCornerShape(28.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surface
            ),
            elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
        ) {
            Column(
                modifier = Modifier
                    .padding(20.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (isEditing) strings.editRecipeHeader else strings.newRecipeHeader,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.surfaceVariant)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = strings.close
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // JSON Import Button
                Button(
                    onClick = { showJsonModal = true },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Code,
                        contentDescription = "JSON import",
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = strings.loadJsonButtonText,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Title Input
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text(strings.recipeTitleLabel) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                )

                Spacer(modifier = Modifier.height(12.dp))

                // Emoji Picker
                Text(
                    text = strings.recipeIconLabel,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                ) {
                    // Plus button for custom emoji from device
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                            .clickable { showCustomEmojiDialog = true },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = "Vlastný emotikon",
                            modifier = Modifier.size(20.dp),
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }

                    customEmojis.forEach { emoji ->
                        val isSelected = iconEmoji == emoji
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(
                                    if (isSelected) MaterialTheme.colorScheme.primaryContainer
                                    else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                                )
                                .clickable {
                                    iconEmoji = if (isSelected) "" else emoji
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(text = emoji, fontSize = 20.sp)
                        }
                    }

                    popularEmojis.forEach { emoji ->
                        val isSelected = iconEmoji == emoji
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(
                                    if (isSelected) MaterialTheme.colorScheme.primaryContainer
                                    else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                                )
                                .clickable {
                                    iconEmoji = if (isSelected) "" else emoji
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(text = emoji, fontSize = 20.sp)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Photo Gallery Section in Form (Unlimited total, max 5 selected at once)
                Text(
                    text = "Fotky v galérii receptu (${photoUris.size})",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(6.dp))

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Add photo button card
                    Box(
                        modifier = Modifier
                            .size(80.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant)
                            .clickable { galleryLauncher.launch("image/*") },
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(
                                imageVector = Icons.Default.PhotoCamera,
                                contentDescription = "Pridať fotku",
                                tint = MaterialTheme.colorScheme.primary
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(text = "Pridať", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }

                    photoUris.forEachIndexed { index, uriStr ->
                        val isThumbnail = index == 0 && iconEmoji.isBlank()
                        Box(
                            modifier = Modifier
                                .size(80.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .combinedClickable(
                                    onClick = {},
                                    onLongClick = {
                                        val mutableUris = photoUris.toMutableList()
                                        mutableUris.removeAt(index)
                                        mutableUris.add(0, uriStr)
                                        photoUris = mutableUris
                                        iconEmoji = ""
                                        Toast.makeText(context, strings.thumbnailSetToast, Toast.LENGTH_SHORT).show()
                                    }
                                )
                                .border(
                                    width = if (isThumbnail) 3.dp else 0.dp,
                                    color = if (isThumbnail) MaterialTheme.colorScheme.primary else Color.Transparent,
                                    shape = RoundedCornerShape(14.dp)
                                )
                        ) {
                            AsyncImage(
                                model = uriStr,
                                contentDescription = null,
                                modifier = Modifier.fillMaxSize(),
                                contentScale = ContentScale.Crop
                            )
                            IconButton(
                                onClick = {
                                    photoUris = photoUris.toMutableList().also { it.removeAt(index) }
                                },
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .size(24.dp)
                                    .padding(2.dp)
                                    .background(Color.Black.copy(alpha = 0.6f), CircleShape)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Close,
                                    contentDescription = "Zmazať",
                                    tint = Color.White,
                                    modifier = Modifier.size(14.dp)
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                val translatedTagsStr = selectedCategories.joinToString(", ") { strings.translateCategory(it) }

                // Tag Management Button that opens Tag modal
                FilledTonalButton(
                    onClick = { showTagModal = true },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    colors = androidx.compose.material3.ButtonDefaults.filledTonalButtonColors(
                        containerColor = MaterialTheme.colorScheme.secondaryContainer,
                        contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                    )
                ) {
                    Icon(
                        imageVector = Icons.Default.Label,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "🏷️ Tagy: $translatedTagsStr",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Prep Time, Difficulty & Calories Row
                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    OutlinedTextField(
                        value = prepTimeMinutes,
                        onValueChange = { prepTimeMinutes = it.filter { char -> char.isDigit() } },
                        label = { Text(strings.prepTimeLabel) },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp)
                    )

                    OutlinedTextField(
                        value = calories,
                        onValueChange = { calories = it.filter { char -> char.isDigit() } },
                        label = { Text(strings.caloriesLabel) },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp)
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Difficulty Chips
                Text(
                    text = strings.difficultyHeader,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(4.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    availableDifficulties.forEach { diff ->
                        val translatedDiff = strings.translateDifficulty(diff)
                        val isSelected = difficulty == diff
                        FilterChip(
                            selected = isSelected,
                            onClick = { difficulty = diff },
                            label = { Text(translatedDiff, fontSize = 12.sp) },
                            shape = RoundedCornerShape(12.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Description Input
                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text(strings.descriptionLabel) },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    maxLines = 3
                )

                Spacer(modifier = Modifier.height(12.dp))

                // Ingredients Input
                OutlinedTextField(
                    value = ingredientsText,
                    onValueChange = { ingredientsText = it },
                    label = { Text(strings.ingredientsLabel) },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    minLines = 3,
                    maxLines = 5
                )

                Spacer(modifier = Modifier.height(12.dp))

                // Instructions Input
                OutlinedTextField(
                    value = instructionsText,
                    onValueChange = { instructionsText = it },
                    label = { Text(strings.instructionsLabel) },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    minLines = 3,
                    maxLines = 6
                )

                Spacer(modifier = Modifier.height(20.dp))

                // Action Buttons
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedButton(
                        onClick = onDismiss,
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(strings.cancel)
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    Button(
                        onClick = {
                            if (title.isNotBlank()) {
                                val ingredientsList = ingredientsText
                                    .lines()
                                    .map { it.trim() }
                                    .filter { it.isNotBlank() }

                                val instructionsList = instructionsText
                                    .lines()
                                    .map { it.trim() }
                                    .filter { it.isNotBlank() }

                                val newOrUpdatedRecipe = Recipe(
                                    id = recipeToEdit?.id ?: UUID.randomUUID().toString(),
                                    title = title.trim(),
                                    categories = selectedCategories.toList().ifEmpty { listOf("Hlavné jedlá") },
                                    prepTimeMinutes = prepTimeMinutes.toIntOrNull() ?: 30,
                                    difficulty = difficulty,
                                    calories = calories.toIntOrNull() ?: 400,
                                    description = description.trim(),
                                    ingredients = ingredientsList.ifEmpty { listOf("Podľa chuti") },
                                    instructions = instructionsList.ifEmpty { listOf("Pripravíme a podávame.") },
                                    iconEmoji = iconEmoji,
                                    photoUris = photoUris
                                )
                                onSave(newOrUpdatedRecipe)
                            }
                        },
                        enabled = title.isNotBlank(),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(if (isEditing) strings.saveChangesAction else strings.addRecipeAction)
                    }
                }
            }
        }
    }

    // Modal for Tag Management
    if (showTagModal) {
        TagManagementModal(
            initialTags = selectedCategories,
            strings = strings,
            onDismiss = { showTagModal = false },
            onSaveTags = { newTags ->
                selectedCategories = newTags
                showTagModal = false
            }
        )
    }

    // Modal for pasting/entering JSON
    if (showJsonModal) {
        JsonImportModal(
            strings = strings,
            onDismiss = { showJsonModal = false },
            onJsonParsed = { parsedRecipeData ->
                parsedRecipeData["title"]?.let { if (it.isNotBlank()) title = it }
                parsedRecipeData["categories"]?.let { catsStr ->
                    val cats = catsStr.split(",").map { it.trim() }.filter { it.isNotBlank() }
                    if (cats.isNotEmpty()) {
                        selectedCategories = cats.toSet()
                    }
                }
                parsedRecipeData["prepTimeMinutes"]?.let { if (it.isNotBlank()) prepTimeMinutes = it }
                parsedRecipeData["difficulty"]?.let { if (it.isNotBlank()) difficulty = it }
                parsedRecipeData["calories"]?.let { if (it.isNotBlank()) calories = it }
                parsedRecipeData["description"]?.let { if (it.isNotBlank()) description = it }
                parsedRecipeData["ingredientsText"]?.let { if (it.isNotBlank()) ingredientsText = it }
                parsedRecipeData["instructionsText"]?.let { if (it.isNotBlank()) instructionsText = it }
                parsedRecipeData["iconEmoji"]?.let { if (it.isNotBlank()) iconEmoji = it }

                showJsonModal = false
            }
        )
    }

    // Dialog for Custom Emoji Input
    if (showCustomEmojiDialog) {
        var customInput by remember { mutableStateOf("") }
        val focusRequester = remember { FocusRequester() }
        val keyboardController = LocalSoftwareKeyboardController.current

        LaunchedEffect(Unit) {
            focusRequester.requestFocus()
            keyboardController?.show()
        }

        AlertDialog(
            onDismissRequest = { showCustomEmojiDialog = false },
            title = { Text(strings.customEmojiLabel) },
            text = {
                OutlinedTextField(
                    value = customInput,
                    onValueChange = { if (it.length <= 4) customInput = it },
                    label = { Text(strings.customEmojiLabel) },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .focusRequester(focusRequester)
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        val cleanInput = customInput.trim()
                        if (cleanInput.isNotBlank()) {
                            iconEmoji = cleanInput
                            if (!popularEmojis.contains(cleanInput) && !customEmojis.contains(cleanInput)) {
                                customEmojis = customEmojis + cleanInput
                            }
                        }
                        showCustomEmojiDialog = false
                    },
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(strings.done)
                }
            },
            dismissButton = {
                OutlinedButton(
                    onClick = { showCustomEmojiDialog = false },
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(strings.cancel)
                }
            },
            shape = RoundedCornerShape(24.dp)
        )
    }
}

// Image compression utility function
private fun compressImageUri(context: Context, uriString: String, maxWidth: Int = 1200, maxHeight: Int = 1200, quality: Int = 85): String {
    try {
        val uri = Uri.parse(uriString)
        val inputStream = context.contentResolver.openInputStream(uri) ?: return uriString

        val options = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeStream(inputStream, null, options)
        inputStream.close()

        val originalWidth = options.outWidth
        val originalHeight = options.outHeight

        var inSampleSize = 1
        if (originalWidth > maxWidth || originalHeight > maxHeight) {
            val halfWidth = originalWidth / 2
            val halfHeight = originalHeight / 2
            while ((halfWidth / inSampleSize) >= maxWidth && (halfHeight / inSampleSize) >= maxHeight) {
                inSampleSize *= 2
            }
        }

        val inputStream2 = context.contentResolver.openInputStream(uri) ?: return uriString
        val decodeOptions = BitmapFactory.Options().apply { this.inSampleSize = inSampleSize }
        val bitmap = BitmapFactory.decodeStream(inputStream2, null, decodeOptions)
        inputStream2.close()

        if (bitmap == null) return uriString

        val scaledBitmap = if (bitmap.width > maxWidth || bitmap.height > maxHeight) {
            val ratio = minOf(maxWidth.toFloat() / bitmap.width, maxHeight.toFloat() / bitmap.height)
            val w = (bitmap.width * ratio).toInt()
            val h = (bitmap.height * ratio).toInt()
            Bitmap.createScaledBitmap(bitmap, w, h, true)
        } else {
            bitmap
        }

        val file = File(context.cacheDir, "recipe_img_${System.currentTimeMillis()}.jpg")
        val outputStream = FileOutputStream(file)
        scaledBitmap.compress(Bitmap.CompressFormat.JPEG, quality, outputStream)
        outputStream.flush()
        outputStream.close()

        return Uri.fromFile(file).toString()
    } catch (_: Exception) {
        return uriString
    }
}

@Composable
fun TagManagementModal(
    initialTags: Set<String>,
    strings: AppStrings,
    onDismiss: () -> Unit,
    onSaveTags: (Set<String>) -> Unit,
    modifier: Modifier = Modifier
) {
    var workingTags by remember { mutableStateOf(initialTags) }
    var customTagInput by remember { mutableStateOf("") }
    val availableCategories = SampleData.categories.filter { it != "Všetky" }

    fun addCustomTag() {
        val tag = customTagInput.trim()
        if (tag.isNotBlank()) {
            workingTags = workingTags + tag
            customTagInput = ""
        }
    }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = modifier
                .fillMaxWidth()
                .padding(16.dp),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surface
            ),
            elevation = CardDefaults.cardElevation(defaultElevation = 10.dp)
        ) {
            Column(
                modifier = Modifier
                    .padding(20.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = strings.tagModalTitle,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.surfaceVariant)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = strings.close
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = strings.tagModalSubtitle,
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Spacer(modifier = Modifier.height(8.dp))

                // Predefined Category Filter Chips
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    availableCategories.forEach { cat ->
                        val translatedCat = strings.translateCategory(cat)
                        val isSelected = workingTags.contains(cat)
                        FilterChip(
                            selected = isSelected,
                            onClick = {
                                workingTags = if (isSelected) {
                                    if (workingTags.size > 1) workingTags - cat else workingTags
                                } else {
                                    workingTags + cat
                                }
                            },
                            label = { Text(translatedCat, fontSize = 11.sp) },
                            shape = RoundedCornerShape(12.dp),
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primary,
                                selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                            )
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Custom Tag Input Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = customTagInput,
                        onValueChange = { customTagInput = it },
                        label = { Text(strings.customTagLabel) },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                        keyboardActions = KeyboardActions(onDone = { addCustomTag() }),
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp)
                    )

                    Spacer(modifier = Modifier.width(8.dp))

                    Button(
                        onClick = { addCustomTag() },
                        enabled = customTagInput.isNotBlank(),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = strings.customTagLabel,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = strings.currentTagsHeader,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(4.dp))

                // Display currently selected tags as removable InputChips
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    workingTags.forEach { tag ->
                        val translatedTag = strings.translateCategory(tag)
                        InputChip(
                            selected = true,
                            onClick = {
                                if (workingTags.size > 1) {
                                    workingTags = workingTags - tag
                                }
                            },
                            label = { Text(translatedTag, fontSize = 11.sp) },
                            trailingIcon = {
                                if (workingTags.size > 1) {
                                    Icon(
                                        imageVector = Icons.Default.Close,
                                        contentDescription = "Odstrániť",
                                        modifier = Modifier.size(14.dp)
                                    )
                                }
                            },
                            shape = RoundedCornerShape(12.dp),
                            colors = InputChipDefaults.inputChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.secondaryContainer,
                                selectedLabelColor = MaterialTheme.colorScheme.onSecondaryContainer
                            )
                        )
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    OutlinedButton(
                        onClick = onDismiss,
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(strings.cancel)
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    Button(
                        onClick = {
                            if (workingTags.isNotEmpty()) {
                                onSaveTags(workingTags)
                            }
                        },
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(strings.saveTagsAction)
                    }
                }
            }
        }
    }
}

@Composable
fun JsonImportModal(
    strings: AppStrings,
    onDismiss: () -> Unit,
    onJsonParsed: (Map<String, String>) -> Unit,
    modifier: Modifier = Modifier
) {
    var jsonInput by remember { mutableStateOf("") }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    val clipboardManager = LocalClipboardManager.current

    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = modifier
                .fillMaxWidth()
                .padding(16.dp),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surface
            ),
            elevation = CardDefaults.cardElevation(defaultElevation = 10.dp)
        ) {
            Column(
                modifier = Modifier
                    .padding(20.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = strings.jsonModalTitle,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.surfaceVariant)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = strings.close
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = strings.jsonModalSubtitle,
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Spacer(modifier = Modifier.height(12.dp))

                // Paste from clipboard button
                OutlinedButton(
                    onClick = {
                        val clipboardText = clipboardManager.getText()?.text
                        if (!clipboardText.isNullOrBlank()) {
                            jsonInput = clipboardText
                            errorMessage = null
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.ContentPaste,
                        contentDescription = strings.pasteClipboard,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(strings.pasteClipboard, fontSize = 12.sp)
                }

                Spacer(modifier = Modifier.height(10.dp))

                OutlinedTextField(
                    value = jsonInput,
                    onValueChange = {
                        jsonInput = it
                        errorMessage = null
                    },
                    placeholder = { Text("""{"title": "Recept...", "categories": ["Tradičné", "Hlavné jedlá"]}""", fontSize = 11.sp) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(140.dp),
                    shape = RoundedCornerShape(12.dp),
                    minLines = 4,
                    maxLines = 8
                )

                errorMessage?.let { err ->
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = err,
                        color = MaterialTheme.colorScheme.error,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    OutlinedButton(
                        onClick = onDismiss,
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(strings.cancel)
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    Button(
                        onClick = {
                            if (jsonInput.isBlank()) {
                                errorMessage = "Zadaj alebo vlož JSON reťazec."
                                return@Button
                            }

                            try {
                                val cleanInput = cleanJsonText(jsonInput)
                                val json = JSONObject(cleanInput)
                                val result = mutableMapOf<String, String>()

                                if (json.has("title")) result["title"] = json.getString("title")

                                // Handle categories as array or single string
                                if (json.has("categories")) {
                                    val catArr = json.optJSONArray("categories")
                                    if (catArr != null) {
                                        val list = mutableListOf<String>()
                                        for (i in 0 until catArr.length()) {
                                            list.add(catArr.getString(i))
                                        }
                                        result["categories"] = list.joinToString(",")
                                    } else {
                                        result["categories"] = json.getString("categories")
                                    }
                                } else if (json.has("category")) {
                                    result["categories"] = json.getString("category")
                                }

                                if (json.has("prepTimeMinutes")) result["prepTimeMinutes"] = json.get("prepTimeMinutes").toString()
                                if (json.has("difficulty")) result["difficulty"] = json.getString("difficulty")
                                if (json.has("calories")) result["calories"] = json.get("calories").toString()
                                if (json.has("description")) result["description"] = json.getString("description")
                                if (json.has("iconEmoji")) result["iconEmoji"] = json.getString("iconEmoji")

                                if (json.has("ingredients")) {
                                    val ingArr = json.optJSONArray("ingredients")
                                    if (ingArr != null) {
                                        val list = mutableListOf<String>()
                                        for (i in 0 until ingArr.length()) {
                                            list.add(ingArr.getString(i))
                                        }
                                        result["ingredientsText"] = list.joinToString("\n")
                                    } else {
                                        result["ingredientsText"] = json.getString("ingredients")
                                    }
                                }

                                if (json.has("instructions")) {
                                    val instArr = json.optJSONArray("instructions")
                                    if (instArr != null) {
                                        val list = mutableListOf<String>()
                                        for (i in 0 until instArr.length()) {
                                            list.add(instArr.getString(i))
                                        }
                                        result["instructionsTest"] = list.joinToString("\n")
                                    } else {
                                        result["instructionsText"] = json.getString("instructions")
                                    }
                                }

                                onJsonParsed(result)
                            } catch (_: Exception) {
                                errorMessage = "Neplatný JSON formát. Skontroluj vložený text."
                            }
                        },
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(strings.loadAndFill)
                    }
                }
            }
        }
    }
}

private fun cleanJsonText(rawInput: String): String {
    var text = rawInput.trim()
    if (text.startsWith("```json")) {
        text = text.removePrefix("```json").trim()
    } else if (text.startsWith("```")) {
        text = text.removePrefix("```").trim()
    }
    if (text.endsWith("```")) {
        text = text.removeSuffix("```").trim()
    }
    val startIdx = text.indexOf('{')
    val endIdx = text.lastIndexOf('}')
    if (startIdx >= 0 && endIdx > startIdx) {
        text = text.substring(startIdx, endIdx + 1)
    }
    return text
}
