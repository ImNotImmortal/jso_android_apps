package com.example.testme.ui.screens

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.testme.data.AppLanguage
import com.example.testme.data.AppStrings
import com.example.testme.model.QuestionType

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QuizResultScreen(
    results: List<QuestionResult>,
    currentLanguage: AppLanguage = AppLanguage.SYSTEM,
    onRepeat: () -> Unit,
    onBackToFolder: () -> Unit,
    onBackHome: () -> Unit
) {
    val totalCount = results.size
    val correctCount = results.count { it.isCorrect }
    val percentage = if (totalCount > 0) (correctCount * 100) / totalCount else 0

    val (headerBg, headerTextColor, resultMessage) = when {
        percentage >= 80 -> Triple(Color(0xFFE8F5E9), Color(0xFF1B5E20), "Skvelá práca! Vynikajúci výsledok! 🎉")
        percentage >= 50 -> Triple(Color(0xFFFFF3E0), Color(0xFFE65100), "Dobrý pokus! Máte priestor na zlepšenie. 👍")
        else -> Triple(Color(0xFFFFEBEE), Color(0xFFB71C1C), "Nevadí, učenie robí majstra. Skúste to znova! 💪")
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(AppStrings.get(currentLanguage, "test_evaluation")) },
                navigationIcon = {
                    IconButton(onClick = onBackToFolder) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = AppStrings.get(currentLanguage, "cancel"))
                    }
                }
            )
        },
        bottomBar = {
            Surface(
                tonalElevation = 6.dp,
                shadowElevation = 8.dp
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedButton(
                        onClick = onRepeat,
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                    ) {
                        Icon(Icons.Default.Refresh, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text(AppStrings.get(currentLanguage, "repeat_test"))
                    }

                    Button(
                        onClick = onBackHome,
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                    ) {
                        Text(AppStrings.get(currentLanguage, "done"))
                    }
                }
            }
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp),
            contentPadding = PaddingValues(vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = headerBg),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = "$percentage%",
                            style = MaterialTheme.typography.displayLarge,
                            fontWeight = FontWeight.Bold,
                            color = headerTextColor
                        )

                        Text(
                            text = "$correctCount z $totalCount ${AppStrings.get(currentLanguage, "questions_count")} správnych",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.SemiBold,
                            color = headerTextColor
                        )

                        Text(
                            text = resultMessage,
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Medium,
                            color = headerTextColor
                        )
                    }
                }
            }

            item {
                Text(
                    text = AppStrings.get(currentLanguage, "detailed_review"),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(top = 8.dp)
                )
            }

            itemsIndexed(results) { index, result ->
                ResultQuestionCard(
                    number = index + 1,
                    result = result,
                    currentLanguage = currentLanguage
                )
            }
        }
    }
}

@Composable
fun ResultQuestionCard(
    number: Int,
    result: QuestionResult,
    currentLanguage: AppLanguage
) {
    val q = result.question
    val isCorrect = result.isCorrect

    val borderColor = if (isCorrect) Color(0xFF2E7D32) else Color(0xFFC62828)
    val cardBg = if (isCorrect) Color(0xFFF1F8E9) else Color(0xFFFFEBEE)

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .border(1.5.dp, borderColor, RoundedCornerShape(12.dp)),
        colors = CardDefaults.cardColors(containerColor = cardBg),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Text(
                    text = "$number. ${q.text}",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f)
                )

                Icon(
                    imageVector = if (isCorrect) Icons.Default.CheckCircle else Icons.Default.Cancel,
                    contentDescription = if (isCorrect) AppStrings.get(currentLanguage, "correct_answer_banner") else AppStrings.get(currentLanguage, "incorrect_answer_banner"),
                    tint = if (isCorrect) Color(0xFF2E7D32) else Color(0xFFC62828),
                    modifier = Modifier.size(24.dp)
                )
            }

            if (q.type == QuestionType.OPEN_ENDED) {
                val eval = result.openEvaluation
                Column(
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = "${AppStrings.get(currentLanguage, "your_answer")} \"${result.typedAnswer ?: "Prázdna"}\"",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = if (isCorrect) Color(0xFF1B5E20) else Color(0xFFB71C1C)
                    )

                    eval?.let {
                        Text(
                            text = "AI Skóre: ${it.scorePercentage}% | ${it.feedback}",
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    Text(
                        text = "${AppStrings.get(currentLanguage, "correct_answer_label")} ${q.sampleAnswer ?: ""}",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF1B5E20)
                    )
                }
            } else {
                Column(
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    val userSelectedText = q.options.getOrNull(result.selectedIndex) ?: "Žiadna"
                    Text(
                        text = "${AppStrings.get(currentLanguage, "your_answer")} ${('A' + result.selectedIndex)}) $userSelectedText",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = if (isCorrect) Color(0xFF1B5E20) else Color(0xFFB71C1C)
                    )

                    if (!isCorrect) {
                        val correctText = q.options.getOrNull(q.correctIndex) ?: ""
                        Text(
                            text = "${AppStrings.get(currentLanguage, "correct_answer_label")} ${('A' + q.correctIndex)}) $correctText",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF1B5E20)
                        )
                    }
                }
            }
        }
    }
}
