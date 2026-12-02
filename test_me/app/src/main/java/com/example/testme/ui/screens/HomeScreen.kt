package com.example.testme.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.FileOpen
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.TextSnippet
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.testme.data.AppLanguage
import com.example.testme.data.AppSettings
import com.example.testme.data.AppStrings
import com.example.testme.data.TestRepository
import com.example.testme.model.TestFolder
import com.example.testme.ui.dialogs.ImportJsonDialog
import com.example.testme.ui.dialogs.SettingsDialog

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    repository: TestRepository,
    appSettings: AppSettings,
    currentLanguage: AppLanguage = AppLanguage.SYSTEM,
    onSettingsChanged: () -> Unit,
    onSelectFolder: (TestFolder) -> Unit
) {
    val context = LocalContext.current
    var testFolders by remember { mutableStateOf<List<TestFolder>>(emptyList()) }
    var showPasteDialog by remember { mutableStateOf(false) }
    var showSettingsDialog by remember { mutableStateOf(false) }
    var snackbarMessage by remember { mutableStateOf<String?>(null) }
    var folderToDelete by remember { mutableStateOf<TestFolder?>(null) }

    fun refreshFolders() {
        testFolders = repository.getAllTestFolders()
    }

    LaunchedEffect(Unit) {
        refreshFolders()
    }

    fun shareFolderJson(folder: TestFolder) {
        runCatching {
            val jsonStr = folder.toJsonObject().toString(2)
            val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
            val clip = ClipData.newPlainText("Test JSON - ${folder.title}", jsonStr)
            clipboard.setPrimaryClip(clip)
            Toast.makeText(context, AppStrings.get(currentLanguage, "json_copied"), Toast.LENGTH_SHORT).show()
        }.onFailure {
            Toast.makeText(context, "Nepodarilo sa skopírovať JSON.", Toast.LENGTH_SHORT).show()
        }
    }

    val jsonFilePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        uri?.let {
            runCatching {
                context.contentResolver.openInputStream(it)?.use { stream ->
                    stream.bufferedReader().readText()
                } ?: throw IllegalArgumentException("Nepodarilo sa otvoriť súbor.")
            }.onSuccess { jsonStr ->
                val result = repository.importJson(jsonStr)
                if (result.isSuccess) {
                    snackbarMessage = AppStrings.get(currentLanguage, "test_imported")
                    refreshFolders()
                } else {
                    snackbarMessage = "Chyba pri importe: ${result.exceptionOrNull()?.localizedMessage}"
                }
            }.onFailure { err ->
                snackbarMessage = "Nepodarilo sa načítať súbor: ${err.localizedMessage}"
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(AppStrings.get(currentLanguage, "app_title")) },
                actions = {
                    IconButton(onClick = { showSettingsDialog = true }) {
                        Icon(Icons.Default.Settings, contentDescription = AppStrings.get(currentLanguage, "settings"))
                    }
                    IconButton(onClick = {
                        jsonFilePicker.launch(arrayOf("application/json", "text/plain", "*/*"))
                    }) {
                        Icon(Icons.Default.FileOpen, contentDescription = AppStrings.get(currentLanguage, "import_file"))
                    }
                    IconButton(onClick = { showPasteDialog = true }) {
                        Icon(Icons.Default.TextSnippet, contentDescription = AppStrings.get(currentLanguage, "paste_json"))
                    }
                    IconButton(onClick = {
                        repository.seedSampleOpenQuestionsTest()
                        refreshFolders()
                        snackbarMessage = AppStrings.get(currentLanguage, "add_ai_test")
                    }) {
                        Icon(Icons.Default.AutoAwesome, contentDescription = AppStrings.get(currentLanguage, "add_ai_test"))
                    }
                }
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { showPasteDialog = true },
                icon = { Icon(Icons.Default.Add, contentDescription = null) },
                text = { Text(AppStrings.get(currentLanguage, "add_json_test")) }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp)
        ) {
            snackbarMessage?.let { msg ->
                Snackbar(
                    modifier = Modifier.padding(vertical = 8.dp),
                    action = {
                        TextButton(onClick = { snackbarMessage = null }) {
                            Text("OK")
                        }
                    }
                ) {
                    Text(msg)
                }
            }

            if (testFolders.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            AppStrings.get(currentLanguage, "no_folders"),
                            style = MaterialTheme.typography.titleMedium
                        )
                        Text(
                            AppStrings.get(currentLanguage, "no_folders_desc"),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Button(onClick = { showPasteDialog = true }) {
                            Icon(Icons.Default.Add, contentDescription = null)
                            Spacer(Modifier.width(8.dp))
                            Text(AppStrings.get(currentLanguage, "paste_json"))
                        }
                    }
                }
            } else {
                LazyVerticalGrid(
                    columns = GridCells.Adaptive(minSize = 300.dp),
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(vertical = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(testFolders, key = { it.id }) { folder ->
                        TestFolderItemCard(
                            folder = folder,
                            currentLanguage = currentLanguage,
                            onClick = { onSelectFolder(folder) },
                            onShare = { shareFolderJson(folder) },
                            onDelete = { folderToDelete = folder }
                        )
                    }
                }
            }
        }
    }

    if (showPasteDialog) {
        ImportJsonDialog(
            currentLanguage = currentLanguage,
            onDismiss = { showPasteDialog = false },
            onImport = { jsonContent, customTitle ->
                val result = repository.importJson(jsonContent, defaultTitle = customTitle.ifBlank { "Importovaný test" })
                if (result.isSuccess) {
                    snackbarMessage = AppStrings.get(currentLanguage, "test_imported")
                    refreshFolders()
                    showPasteDialog = false
                } else {
                    snackbarMessage = "Chyba pri importe JSON: ${result.exceptionOrNull()?.localizedMessage}"
                }
            }
        )
    }

    if (showSettingsDialog) {
        SettingsDialog(
            appSettings = appSettings,
            onDismiss = { showSettingsDialog = false },
            onSettingsChanged = {
                onSettingsChanged()
            }
        )
    }

    folderToDelete?.let { folder ->
        AlertDialog(
            onDismissRequest = { folderToDelete = null },
            title = { Text(AppStrings.get(currentLanguage, "delete_folder_title")) },
            text = { Text("${AppStrings.get(currentLanguage, "delete_folder_msg")} \"${folder.title}\"? Obsahuje ${folder.questions.size} ${AppStrings.get(currentLanguage, "questions_count")}.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        repository.deleteTestFolder(folder.id)
                        refreshFolders()
                        folderToDelete = null
                        snackbarMessage = AppStrings.get(currentLanguage, "folder_deleted")
                    }
                ) {
                    Text(AppStrings.get(currentLanguage, "delete"), color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { folderToDelete = null }) {
                    Text(AppStrings.get(currentLanguage, "cancel"))
                }
            }
        )
    }
}

@Composable
fun TestFolderItemCard(
    folder: TestFolder,
    currentLanguage: AppLanguage,
    onClick: () -> Unit,
    onShare: () -> Unit,
    onDelete: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = folder.title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (folder.description.isNotBlank()) {
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = folder.description,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Spacer(Modifier.height(8.dp))
                AssistChip(
                    onClick = { onClick() },
                    label = { Text("${folder.questions.size} ${AppStrings.get(currentLanguage, "questions_count")}") }
                )
            }

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                IconButton(onClick = onShare) {
                    Icon(
                        imageVector = Icons.Default.Share,
                        contentDescription = "Zdieľať test",
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
                IconButton(onClick = onDelete) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = AppStrings.get(currentLanguage, "delete"),
                        tint = MaterialTheme.colorScheme.error
                    )
                }
            }
        }
    }
}
