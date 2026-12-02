package com.example.testme.ui.dialogs

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.testme.data.AppLanguage
import com.example.testme.data.AppStrings
import com.example.testme.model.Question
import com.example.testme.model.QuestionType

data class OptionRow(
    val label: String,
    val value: String,
    val onValueChange: (String) -> Unit
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditQuestionDialog(
    question: Question,
    currentLanguage: AppLanguage = AppLanguage.SYSTEM,
    onDismiss: () -> Unit,
    onSave: (updatedQuestion: Question) -> Unit
) {
    var text by remember { mutableStateOf(question.text) }
    var currentType by remember { mutableStateOf(question.type) }
    var sampleAnswer by remember { mutableStateOf(question.sampleAnswer ?: "") }
    var keywordsStr by remember { mutableStateOf(question.keywords.joinToString(", ")) }

    var option1 by remember { mutableStateOf(question.options.getOrNull(0) ?: "") }
    var option2 by remember { mutableStateOf(question.options.getOrNull(1) ?: "") }
    var option3 by remember { mutableStateOf(question.options.getOrNull(2) ?: "") }
    var option4 by remember { mutableStateOf(question.options.getOrNull(3) ?: "") }
    var correctIdx by remember { mutableIntStateOf(question.correctIndex) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(AppStrings.get(currentLanguage, "edit_question_title")) },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 480.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(AppStrings.get(currentLanguage, "question_type"), style = MaterialTheme.typography.labelMedium)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(
                            selected = currentType == QuestionType.OPEN_ENDED,
                            onClick = { currentType = QuestionType.OPEN_ENDED },
                            label = { Text(AppStrings.get(currentLanguage, "open")) }
                        )
                        FilterChip(
                            selected = currentType == QuestionType.MULTIPLE_CHOICE,
                            onClick = { currentType = QuestionType.MULTIPLE_CHOICE },
                            label = { Text(AppStrings.get(currentLanguage, "abc")) }
                        )
                    }
                }

                OutlinedTextField(
                    value = text,
                    onValueChange = { text = it },
                    label = { Text(AppStrings.get(currentLanguage, "question_text")) },
                    modifier = Modifier.fillMaxWidth()
                )

                if (currentType == QuestionType.OPEN_ENDED) {
                    OutlinedTextField(
                        value = sampleAnswer,
                        onValueChange = { sampleAnswer = it },
                        label = { Text(AppStrings.get(currentLanguage, "ai_sample_answer")) },
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = keywordsStr,
                        onValueChange = { keywordsStr = it },
                        label = { Text(AppStrings.get(currentLanguage, "keywords_comma")) },
                        modifier = Modifier.fillMaxWidth()
                    )
                } else {
                    Text(
                        AppStrings.get(currentLanguage, "answer_options"),
                        style = MaterialTheme.typography.labelMedium
                    )

                    val optionsList = listOf(
                        OptionRow("Možnosť A", option1) { option1 = it },
                        OptionRow("Možnosť B", option2) { option2 = it },
                        OptionRow("Možnosť C", option3) { option3 = it },
                        OptionRow("Možnosť D", option4) { option4 = it }
                    )

                    optionsList.forEachIndexed { idx, opt ->
                        val isCorrect = correctIdx == idx

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            RadioButton(
                                selected = isCorrect,
                                onClick = { correctIdx = idx }
                            )

                            OutlinedTextField(
                                value = opt.value,
                                onValueChange = opt.onValueChange,
                                label = { Text(opt.label) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val updated = if (currentType == QuestionType.OPEN_ENDED) {
                        question.copy(
                            text = text.ifBlank { question.text },
                            type = QuestionType.OPEN_ENDED,
                            options = emptyList(),
                            sampleAnswer = sampleAnswer.ifBlank { null },
                            keywords = keywordsStr.split(",").map { it.trim() }.filter { it.isNotBlank() }
                        )
                    } else {
                        val opts = listOf(option1, option2, option3, option4).filter { it.isNotBlank() }
                        question.copy(
                            text = text.ifBlank { question.text },
                            type = QuestionType.MULTIPLE_CHOICE,
                            options = opts,
                            correctIndex = correctIdx.coerceIn(0, (opts.size - 1).coerceAtLeast(0))
                        )
                    }
                    onSave(updated)
                }
            ) {
                Text(AppStrings.get(currentLanguage, "save"))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(AppStrings.get(currentLanguage, "cancel"))
            }
        }
    )
}
