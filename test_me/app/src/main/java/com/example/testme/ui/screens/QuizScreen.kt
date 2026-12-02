package com.example.testme.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.testme.data.AnswerEvaluator
import com.example.testme.data.AppLanguage
import com.example.testme.data.AppStrings
import com.example.testme.data.OpenAnswerEvaluation
import com.example.testme.model.Question
import com.example.testme.model.QuestionType
import com.example.testme.model.TestFolder
import com.example.testme.ui.dialogs.VoiceDictationDialog

data class QuestionResult(
    val question: Question,
    val selectedIndex: Int = -1,
    val typedAnswer: String? = null,
    val openEvaluation: OpenAnswerEvaluation? = null,
    val isCorrect: Boolean
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QuizScreen(
    folder: TestFolder,
    questionCount: Int,
    currentLanguage: AppLanguage = AppLanguage.SYSTEM,
    onCancel: () -> Unit,
    onFinishQuiz: (results: List<QuestionResult>) -> Unit
) {
    val quizQuestions = remember(folder, questionCount) {
        folder.questions.shuffled().take(questionCount)
    }

    var currentIndex by remember { mutableIntStateOf(0) }
    var selectedOptionIndex by remember { mutableStateOf<Int?>(null) }
    var typedAnswerText by remember { mutableStateOf("") }
    var openEvaluationResult by remember { mutableStateOf<OpenAnswerEvaluation?>(null) }
    var showExitDialog by remember { mutableStateOf(false) }
    var showVoiceDialog by remember { mutableStateOf(false) }

    val results = remember { mutableStateListOf<QuestionResult>() }

    val currentQuestion = quizQuestions.getOrNull(currentIndex)
    val isOpenQuestion = currentQuestion?.type == QuestionType.OPEN_ENDED

    val isAnswered = if (isOpenQuestion) openEvaluationResult != null else selectedOptionIndex != null
    val isCorrect = if (isOpenQuestion) openEvaluationResult?.isCorrect == true else selectedOptionIndex?.let { it == currentQuestion?.correctIndex } ?: false

    val progress = if (quizQuestions.isNotEmpty()) {
        (currentIndex + 1).toFloat() / quizQuestions.size
    } else 0f

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text("Otázka ${currentIndex + 1} z ${quizQuestions.size}")
                },
                navigationIcon = {
                    IconButton(onClick = { showExitDialog = true }) {
                        Icon(Icons.Default.Close, contentDescription = AppStrings.get(currentLanguage, "exit"))
                    }
                }
            )
        },
        floatingActionButtonPosition = FabPosition.End,
        floatingActionButton = {
            if (isAnswered) {
                ExtendedFloatingActionButton(
                    onClick = {
                        if (currentQuestion != null) {
                            if (isOpenQuestion) {
                                val eval = openEvaluationResult
                                if (eval != null) {
                                    results.add(
                                        QuestionResult(
                                            question = currentQuestion,
                                            typedAnswer = typedAnswerText,
                                            openEvaluation = eval,
                                            isCorrect = eval.isCorrect
                                        )
                                    )
                                }
                            } else {
                                val selIdx = selectedOptionIndex
                                if (selIdx != null) {
                                    results.add(
                                        QuestionResult(
                                            question = currentQuestion,
                                            selectedIndex = selIdx,
                                            isCorrect = selIdx == currentQuestion.correctIndex
                                        )
                                    )
                                }
                            }
                        }
                        if (currentIndex + 1 < quizQuestions.size) {
                            currentIndex++
                            selectedOptionIndex = null
                            typedAnswerText = ""
                            openEvaluationResult = null
                        } else {
                            onFinishQuiz(results.toList())
                        }
                    },
                    text = {
                        Text(
                            text = if (currentIndex + 1 < quizQuestions.size) AppStrings.get(currentLanguage, "next_question") else AppStrings.get(currentLanguage, "show_result"),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                    },
                    icon = { },
                    modifier = Modifier.padding(bottom = 24.dp)
                )
            }
        }
    ) { padding ->
        if (currentQuestion == null) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("Test neobsahuje žiadne otázky.")
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(horizontal = 16.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Spacer(Modifier.height(8.dp))
                LinearProgressIndicator(
                    progress = { progress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp),
                    color = MaterialTheme.colorScheme.primary,
                    trackColor = MaterialTheme.colorScheme.surfaceVariant
                )

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Otázka ${currentIndex + 1}",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.primary
                            )
                            if (isOpenQuestion) {
                                SuggestionChip(
                                    onClick = { },
                                    label = { Text(AppStrings.get(currentLanguage, "ai_open_question")) }
                                )
                            }
                        }

                        Text(
                            text = currentQuestion.text,
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                if (isOpenQuestion) {
                    Text(
                        text = "Napíšte alebo nadiktujte odpoveď:",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )

                    OutlinedTextField(
                        value = typedAnswerText,
                        onValueChange = {
                            if (!isAnswered) typedAnswerText = it
                        },
                        label = { Text(AppStrings.get(currentLanguage, "your_answer")) },
                        placeholder = { Text("Vpíšte odpoveď alebo kliknite na mikrofón vpravo...") },
                        trailingIcon = {
                            IconButton(
                                onClick = { showVoiceDialog = true },
                                enabled = !isAnswered
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Mic,
                                    contentDescription = AppStrings.get(currentLanguage, "voice_dictation"),
                                    tint = if (!isAnswered) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline
                                )
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(140.dp),
                        enabled = !isAnswered
                    )

                    if (!isAnswered) {
                        Button(
                            onClick = {
                                openEvaluationResult = AnswerEvaluator.evaluate(typedAnswerText, currentQuestion)
                            },
                            enabled = typedAnswerText.isNotBlank(),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Default.AutoAwesome, contentDescription = null)
                            Spacer(Modifier.width(8.dp))
                            Text(AppStrings.get(currentLanguage, "evaluate_ai"))
                        }
                    }

                    openEvaluationResult?.let { eval ->
                        val feedbackBg = if (eval.isCorrect) Color(0xFFE8F5E9) else Color(0xFFFFEBEE)
                        val feedbackTextColor = if (eval.isCorrect) Color(0xFF1B5E20) else Color(0xFFB71C1C)

                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = feedbackBg),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Icon(
                                        imageVector = if (eval.isCorrect) Icons.Default.CheckCircle else Icons.Default.Cancel,
                                        contentDescription = null,
                                        tint = feedbackTextColor,
                                        modifier = Modifier.size(28.dp)
                                    )
                                    Text(
                                        text = "Zhoda: ${eval.scorePercentage}% - ${if (eval.isCorrect) AppStrings.get(currentLanguage, "correct_answer_banner") else AppStrings.get(currentLanguage, "incorrect_answer_banner")}",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = feedbackTextColor
                                    )
                                }

                                Text(
                                    text = eval.feedback,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = feedbackTextColor
                                )

                                HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp), color = feedbackTextColor.copy(alpha = 0.2f))

                                Text(
                                    text = "${AppStrings.get(currentLanguage, "correct_answer_label")} ${currentQuestion.sampleAnswer ?: ""}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = feedbackTextColor
                                )
                            }
                        }
                    }
                } else {
                    Text(
                        text = AppStrings.get(currentLanguage, "select_answer"),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )

                    Column(
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        currentQuestion.options.forEachIndexed { index, optionText ->
                            val isSelected = selectedOptionIndex == index
                            val isOptionCorrect = index == currentQuestion.correctIndex

                            val (bgColor, borderColor) = when {
                                !isAnswered -> {
                                    MaterialTheme.colorScheme.surface to MaterialTheme.colorScheme.outline
                                }
                                isSelected && isCorrect -> {
                                    Color(0xFFE8F5E9) to Color(0xFF2E7D32)
                                }
                                isSelected && !isCorrect -> {
                                    Color(0xFFFFEBEE) to Color(0xFFC62828)
                                }
                                isOptionCorrect -> {
                                    Color(0xFFE8F5E9) to Color(0xFF2E7D32)
                                }
                                else -> {
                                    MaterialTheme.colorScheme.surface.copy(alpha = 0.5f) to MaterialTheme.colorScheme.outlineVariant
                                }
                            }

                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable(enabled = !isAnswered) {
                                        selectedOptionIndex = index
                                    }
                                    .border(2.dp, borderColor, RoundedCornerShape(12.dp)),
                                colors = CardDefaults.cardColors(containerColor = bgColor),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(16.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = "${('A' + index)}) $optionText",
                                        style = MaterialTheme.typography.bodyLarge,
                                        fontWeight = if (isSelected || (isAnswered && isOptionCorrect)) FontWeight.Bold else FontWeight.Normal,
                                        modifier = Modifier.weight(1f)
                                    )

                                    if (isAnswered) {
                                        if (isOptionCorrect) {
                                            Icon(
                                                imageVector = Icons.Default.CheckCircle,
                                                contentDescription = AppStrings.get(currentLanguage, "correct_answer_banner"),
                                                tint = Color(0xFF2E7D32),
                                                modifier = Modifier.size(24.dp)
                                            )
                                        } else if (isSelected && !isCorrect) {
                                            Icon(
                                                imageVector = Icons.Default.Cancel,
                                                contentDescription = AppStrings.get(currentLanguage, "incorrect_answer_banner"),
                                                tint = Color(0xFFC62828),
                                                modifier = Modifier.size(24.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    AnimatedVisibility(
                        visible = isAnswered,
                        enter = fadeIn(),
                        exit = fadeOut()
                    ) {
                        val feedbackBg = if (isCorrect) Color(0xFFE8F5E9) else Color(0xFFFFEBEE)
                        val feedbackTextColor = if (isCorrect) Color(0xFF1B5E20) else Color(0xFFB71C1C)

                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = feedbackBg),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(16.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Icon(
                                    imageVector = if (isCorrect) Icons.Default.CheckCircle else Icons.Default.Cancel,
                                    contentDescription = null,
                                    tint = feedbackTextColor,
                                    modifier = Modifier.size(28.dp)
                                )
                                Column {
                                    Text(
                                        text = if (isCorrect) AppStrings.get(currentLanguage, "correct_answer_banner") else AppStrings.get(currentLanguage, "incorrect_answer_banner"),
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = feedbackTextColor
                                    )
                                    if (!isCorrect) {
                                        Text(
                                            text = "${AppStrings.get(currentLanguage, "correct_is")} ${('A' + currentQuestion.correctIndex)}) ${currentQuestion.options.getOrNull(currentQuestion.correctIndex)}",
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = feedbackTextColor
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
                Spacer(Modifier.height(100.dp))
            }
        }
    }

    if (showVoiceDialog) {
        VoiceDictationDialog(
            initialText = typedAnswerText,
            currentLanguage = currentLanguage,
            onDismiss = { showVoiceDialog = false },
            onConfirm = { resultText ->
                typedAnswerText = resultText
                showVoiceDialog = false
            }
        )
    }

    if (showExitDialog) {
        AlertDialog(
            onDismissRequest = { showExitDialog = false },
            title = { Text(AppStrings.get(currentLanguage, "exit_test")) },
            text = { Text(AppStrings.get(currentLanguage, "exit_test_msg")) },
            confirmButton = {
                TextButton(onClick = onCancel) {
                    Text(AppStrings.get(currentLanguage, "exit"), color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { showExitDialog = false }) {
                    Text(AppStrings.get(currentLanguage, "continue_test"))
                }
            }
        )
    }
}
