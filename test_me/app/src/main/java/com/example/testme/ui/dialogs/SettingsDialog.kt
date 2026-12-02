package com.example.testme.ui.dialogs

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.testme.data.AppLanguage
import com.example.testme.data.AppSettings
import com.example.testme.data.AppStrings
import com.example.testme.data.ThemeMode

@Composable
fun SettingsDialog(
    appSettings: AppSettings,
    onDismiss: () -> Unit,
    onSettingsChanged: () -> Unit
) {
    var selectedTheme by remember { mutableStateOf(appSettings.themeMode) }
    var selectedLang by remember { mutableStateOf(appSettings.appLanguage) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(AppStrings.get(selectedLang, "settings")) },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 420.dp)
                    .verticalScroll(rememberScrollState())
                    .padding(vertical = 4.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Theme Mode
                Text(AppStrings.get(selectedLang, "color_mode"), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    ThemeMode.entries.forEach { mode ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(40.dp)
                        ) {
                            RadioButton(
                                selected = selectedTheme == mode,
                                onClick = {
                                    selectedTheme = mode
                                    appSettings.themeMode = mode
                                    appSettings.applyTheme()
                                    onSettingsChanged()
                                }
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = when (mode) {
                                    ThemeMode.SYSTEM -> AppStrings.get(selectedLang, "system_value")
                                    ThemeMode.LIGHT -> AppStrings.get(selectedLang, "light_mode")
                                    ThemeMode.DARK -> AppStrings.get(selectedLang, "dark_mode")
                                },
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                    }
                }

                HorizontalDivider()

                // Language
                Text(AppStrings.get(selectedLang, "app_language"), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    AppLanguage.entries.forEach { lang ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(40.dp)
                        ) {
                            RadioButton(
                                selected = selectedLang == lang,
                                onClick = {
                                    selectedLang = lang
                                    appSettings.appLanguage = lang
                                    appSettings.applyLanguage(lang)
                                    onSettingsChanged()
                                }
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(text = lang.displayName, style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = onDismiss
            ) {
                Text(AppStrings.get(selectedLang, "done"))
            }
        },
        dismissButton = {}
    )
}
