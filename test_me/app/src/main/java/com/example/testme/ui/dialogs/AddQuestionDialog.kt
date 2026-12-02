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
import java.util.UUID

@Composable
fun AddQuestionDialog(
    currentLanguage: AppLanguage = AppLanguage.SYSTEM,
    onDismiss: () -> Unit,
    onAdd: (newQuestion: Question) -> Unit
) {
    var text by remember { mutableStateOf("") }
    var currentType by remember { mutableStateOf(QuestionType.MULTIPLE_CHOICE) }
    var sampleAnswer by remember { mutableStateOf("") }
    var keywordsStr by remember { mutableStateOf("") }

    var option1 by remember { mutableStateOf("") }
    var option2 by remember { mutableStateOf("") }
    var option3 by remember { mutableStateOf("") }
    var option4 by remember { mutableStateOf("") }
    var correctIdx by remember { mutableIntStateOf(0) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(AppStrings.get(currentLanguage, "add_new_question")) },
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
                    Text(AppStrings.get(currentLanguage, "answer_options"), style = MaterialTheme.typography.labelMedium)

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
                    if (text.isNotBlank()) {
                        val newQ = if (currentType == QuestionType.OPEN_ENDED) {
                            Question(
                                id = UUID.randomUUID().toString(),
                                text = text,
                                type = QuestionType.OPEN_ENDED,
                                sampleAnswer = sampleAnswer.ifBlank { null },
                                keywords = keywordsStr.split(",").map { it.trim() }.filter { it.isNotBlank() }
                            )
                        } else {
                            val opts = listOf(option1, option2, option3, option4).filter { it.isNotBlank() }
                            Question(
                                id = UUID.randomUUID().toString(),
                                text = text,
                                type = QuestionType.MULTIPLE_CHOICE,
                                options = opts,
                                correctIndex = correctIdx.coerceIn(0, (opts.size - 1).coerceAtLeast(0))
                            )
                        }
                        onAdd(newQ)
                    }
                },
                enabled = text.isNotBlank()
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
