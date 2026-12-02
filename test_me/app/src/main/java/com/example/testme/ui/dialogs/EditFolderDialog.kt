package com.example.testme.ui.dialogs

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.testme.data.AppLanguage
import com.example.testme.data.AppStrings
import com.example.testme.model.TestFolder

@Composable
fun EditFolderDialog(
    folder: TestFolder,
    currentLanguage: AppLanguage = AppLanguage.SYSTEM,
    onDismiss: () -> Unit,
    onSave: (title: String, description: String) -> Unit
) {
    var title by remember { mutableStateOf(folder.title) }
    var description by remember { mutableStateOf(folder.description) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(AppStrings.get(currentLanguage, "edit_group_title")) },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text(AppStrings.get(currentLanguage, "group_title")) },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text(AppStrings.get(currentLanguage, "group_desc")) },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onSave(title.ifBlank { folder.title }, description)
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
