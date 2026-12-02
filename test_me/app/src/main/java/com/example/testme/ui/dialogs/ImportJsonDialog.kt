package com.example.testme.ui.dialogs

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.testme.data.AppLanguage
import com.example.testme.data.AppStrings

@Composable
fun ImportJsonDialog(
    currentLanguage: AppLanguage = AppLanguage.SYSTEM,
    onDismiss: () -> Unit,
    onImport: (jsonContent: String, title: String) -> Unit
) {
    var jsonText by remember { mutableStateOf("") }
    var customTitle by remember { mutableStateOf("") }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(AppStrings.get(currentLanguage, "paste_json")) },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    "Vložte JSON štruktúru s testovými otázkami.",
                    style = MaterialTheme.typography.bodySmall
                )

                OutlinedTextField(
                    value = customTitle,
                    onValueChange = { customTitle = it },
                    label = { Text(AppStrings.get(currentLanguage, "group_title")) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = jsonText,
                    onValueChange = {
                        jsonText = it
                        errorMessage = null
                    },
                    label = { Text("JSON obsah") },
                    placeholder = {
                        Text(
                            """
                            {
                              "title": "Moja téma",
                              "questions": [
                                {
                                  "question": "Aké je hlavné mesto?",
                                  "options": ["A", "B"],
                                  "correctIndex": 0
                                }
                              ]
                            }
                            """.trimIndent()
                        )
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(180.dp),
                    isError = errorMessage != null
                )

                errorMessage?.let { err ->
                    Text(
                        text = err,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (jsonText.isBlank()) {
                        errorMessage = "JSON text nesmie byť prázdny."
                    } else {
                        onImport(jsonText, customTitle)
                    }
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
