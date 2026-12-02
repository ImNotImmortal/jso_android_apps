package com.example.testme.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.testme.data.AppLanguage
import com.example.testme.data.AppStrings
import com.example.testme.data.TestRepository
import com.example.testme.model.Question
import com.example.testme.model.QuestionType
import com.example.testme.model.TestFolder
import com.example.testme.ui.dialogs.AddQuestionDialog
import com.example.testme.ui.dialogs.EditFolderDialog
import com.example.testme.ui.dialogs.EditQuestionDialog

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FolderDetailScreen(
    folder: TestFolder,
    repository: TestRepository,
    currentLanguage: AppLanguage = AppLanguage.SYSTEM,
    onBack: () -> Unit,
    onStartTest: (count: Int) -> Unit
) {
    var currentFolder by remember { mutableStateOf(folder) }
    var showQuizConfigDialog by remember { mutableStateOf(false) }
    var showEditFolderDialog by remember { mutableStateOf(false) }
    var showAddQuestionDialog by remember { mutableStateOf(false) }
    var longPressedQuestion by remember { mutableStateOf<Question?>(null) }
    var questionToEdit by remember { mutableStateOf<Question?>(null) }
    var questionToDelete by remember { mutableStateOf<Question?>(null) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(currentFolder.title) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = AppStrings.get(currentLanguage, "cancel"))
                    }
                }
            )
        },
        floatingActionButtonPosition = FabPosition.End,
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { showAddQuestionDialog = true },
                icon = { Icon(Icons.Default.Add, contentDescription = null) },
                text = { Text(AppStrings.get(currentLanguage, "add_new_question")) },
                modifier = Modifier.padding(bottom = 16.dp)
            )
        }
    ) { padding ->
        LazyVerticalGrid(
            columns = GridCells.Adaptive(minSize = 340.dp),
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp),
            contentPadding = PaddingValues(top = 16.dp, bottom = 100.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item(span = { GridItemSpan(maxLineSpan) }) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .pointerInput(Unit) {
                            detectTapGestures(
                                onLongPress = { showEditFolderDialog = true }
                            )
                        },
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = currentFolder.title,
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                        if (currentFolder.description.isNotBlank()) {
                            Text(
                                text = currentFolder.description,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
                            )
                        }
                        Text(
                            text = "Priečinok obsahuje ${currentFolder.questions.size} ${AppStrings.get(currentLanguage, "questions_count")}.",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.7f)
                        )
                    }
                }
            }

            item(span = { GridItemSpan(maxLineSpan) }) {
                Button(
                    onClick = { showQuizConfigDialog = true },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp),
                    enabled = currentFolder.questions.isNotEmpty()
                ) {
                    Icon(Icons.Default.PlayArrow, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text(
                        AppStrings.get(currentLanguage, "start_test"),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            item(span = { GridItemSpan(maxLineSpan) }) {
                Text(
                    text = AppStrings.get(currentLanguage, "question_list"),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(top = 8.dp)
                )
            }

            itemsIndexed(currentFolder.questions) { index, question ->
                QuestionDetailCard(
                    number = index + 1,
                    question = question,
                    currentLanguage = currentLanguage,
                    onLongPress = { longPressedQuestion = question }
                )
            }
        }
    }

    if (showEditFolderDialog) {
        EditFolderDialog(
            folder = currentFolder,
            currentLanguage = currentLanguage,
            onDismiss = { showEditFolderDialog = false },
            onSave = { newTitle, newDesc ->
                val updated = currentFolder.copy(title = newTitle, description = newDesc)
                repository.saveTestFolder(updated)
                currentFolder = updated
                showEditFolderDialog = false
            }
        )
    }

    if (showAddQuestionDialog) {
        AddQuestionDialog(
            currentLanguage = currentLanguage,
            onDismiss = { showAddQuestionDialog = false },
            onAdd = { newQ ->
                val newQuestions = currentFolder.questions + newQ
                val updated = currentFolder.copy(questions = newQuestions)
                repository.saveTestFolder(updated)
                currentFolder = updated
                showAddQuestionDialog = false
            }
        )
    }

    longPressedQuestion?.let { q ->
        AlertDialog(
            onDismissRequest = { longPressedQuestion = null },
            title = { Text(AppStrings.get(currentLanguage, "question_management")) },
            text = { Text("Vyberte akciu pre túto otázku:") },
            confirmButton = {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = {
                            longPressedQuestion = null
                            questionToEdit = q
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(AppStrings.get(currentLanguage, "edit_question"))
                    }
                    OutlinedButton(
                        onClick = {
                            longPressedQuestion = null
                            questionToDelete = q
                        },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error)
                    ) {
                        Text(AppStrings.get(currentLanguage, "delete_question"))
                    }
                    TextButton(
                        onClick = { longPressedQuestion = null },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(AppStrings.get(currentLanguage, "cancel"))
                    }
                }
            },
            dismissButton = {}
        )
    }

    questionToEdit?.let { q ->
        EditQuestionDialog(
            question = q,
            currentLanguage = currentLanguage,
            onDismiss = { questionToEdit = null },
            onSave = { updated ->
                val newQuestions = currentFolder.questions.map { if (it.id == updated.id) updated else it }
                val updatedFolder = currentFolder.copy(questions = newQuestions)
                repository.saveTestFolder(updatedFolder)
                currentFolder = updatedFolder
                questionToEdit = null
            }
        )
    }

    questionToDelete?.let { q ->
        AlertDialog(
            onDismissRequest = { questionToDelete = null },
            title = { Text(AppStrings.get(currentLanguage, "delete_question")) },
            text = { Text("Naozaj chcete odstrániť túto otázku z testu?") },
            confirmButton = {
                TextButton(
                    onClick = {
                        val newQuestions = currentFolder.questions.filter { it.id != q.id }
                        val updatedFolder = currentFolder.copy(questions = newQuestions)
                        repository.saveTestFolder(updatedFolder)
                        currentFolder = updatedFolder
                        questionToDelete = null
                    }
                ) {
                    Text(AppStrings.get(currentLanguage, "delete"), color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { questionToDelete = null }) {
                    Text(AppStrings.get(currentLanguage, "cancel"))
                }
            }
        )
    }

    if (showQuizConfigDialog) {
        QuizConfigDialog(
            totalQuestions = currentFolder.questions.size,
            currentLanguage = currentLanguage,
            onDismiss = { showQuizConfigDialog = false },
            onConfirm = { count ->
                showQuizConfigDialog = false
                onStartTest(count)
            }
        )
    }
}

@Composable
fun QuestionDetailCard(
    number: Int,
    question: Question,
    currentLanguage: AppLanguage,
    onLongPress: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .pointerInput(Unit) {
                detectTapGestures(
                    onLongPress = { onLongPress() }
                )
            },
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "$number. ${question.text}",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f)
                )

                if (question.type == QuestionType.OPEN_ENDED) {
                    SuggestionChip(
                        onClick = { },
                        label = { Text(AppStrings.get(currentLanguage, "ai_open_question"), style = MaterialTheme.typography.labelSmall) }
                    )
                }
            }

            if (question.type == QuestionType.OPEN_ENDED) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.4f), RoundedCornerShape(8.dp))
                        .border(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.5f), RoundedCornerShape(8.dp))
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = AppStrings.get(currentLanguage, "sample_answer"),
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.secondary
                    )
                    Text(
                        text = question.sampleAnswer ?: "Nenastavené",
                        style = MaterialTheme.typography.bodyMedium
                    )

                    if (question.keywords.isNotEmpty()) {
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = "${AppStrings.get(currentLanguage, "ai_keywords")} ${question.keywords.joinToString(", ")}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                    }
                }
            } else {
                Column(
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    question.options.forEachIndexed { optIndex, optionText ->
                        val isCorrect = optIndex == question.correctIndex
                        val backgroundColor = if (isCorrect) {
                            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)
                        } else {
                            MaterialTheme.colorScheme.surface
                        }
                        val borderColor = if (isCorrect) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            MaterialTheme.colorScheme.outlineVariant
                        }

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(backgroundColor, RoundedCornerShape(8.dp))
                                .border(1.dp, borderColor, RoundedCornerShape(8.dp))
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "${('A' + optIndex)}) $optionText",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = if (isCorrect) FontWeight.Bold else FontWeight.Normal,
                                modifier = Modifier.weight(1f)
                            )
                            if (isCorrect) {
                                Icon(
                                    imageVector = Icons.Default.CheckCircle,
                                    contentDescription = "Správna odpoveď",
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun QuizConfigDialog(
    totalQuestions: Int,
    currentLanguage: AppLanguage,
    onDismiss: () -> Unit,
    onConfirm: (count: Int) -> Unit
) {
    var selectedCount by remember { mutableStateOf(totalQuestions.coerceAtMost(5)) }

    val counts = remember(totalQuestions) {
        val list = mutableListOf<Int>()
        var i = 1
        while (i < totalQuestions) {
            list.add(i)
            i = if (i < 5) i + 1 else if (i < 20) i + 5 else i + 10
        }
        list.add(totalQuestions)
        list.distinct().sorted().filter { it <= totalQuestions }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(AppStrings.get(currentLanguage, "start_test")) },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    "Vyberte počet náhodných otázok (maximum je $totalQuestions):",
                    style = MaterialTheme.typography.bodyMedium
                )

                LazyRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    contentPadding = PaddingValues(horizontal = 4.dp)
                ) {
                    items(counts.size) { index ->
                        val count = counts[index]
                        FilterChip(
                            selected = selectedCount == count,
                            onClick = { selectedCount = count },
                            label = {
                                Text("$count")
                            }
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onConfirm(selectedCount.coerceIn(1, totalQuestions)) },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("${AppStrings.get(currentLanguage, "start_test")} ($selectedCount)")
            }
        },
        dismissButton = {}
    )
}
