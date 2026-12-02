package com.example.testme.ui.dialogs

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.testme.data.AppLanguage
import com.example.testme.data.AppStrings

@Composable
fun VoiceDictationDialog(
    initialText: String,
    currentLanguage: AppLanguage = AppLanguage.SYSTEM,
    onDismiss: () -> Unit,
    onConfirm: (dictatedText: String) -> Unit
) {
    val context = LocalContext.current
    var hasAudioPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.RECORD_AUDIO
            ) == PackageManager.PERMISSION_GRANTED
        )
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        hasAudioPermission = isGranted
    }

    LaunchedEffect(Unit) {
        if (!hasAudioPermission) {
            permissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
        }
    }

    if (!hasAudioPermission) {
        AlertDialog(
            onDismissRequest = onDismiss,
            title = { Text(AppStrings.get(currentLanguage, "cancel")) },
            text = { Text("Pre nahrávanie hlasu je potrebné povoliť prístup k mikrofónu.") },
            confirmButton = {
                Button(onClick = { permissionLauncher.launch(Manifest.permission.RECORD_AUDIO) }) {
                    Text("Povoliť mikrofón")
                }
            },
            dismissButton = {
                TextButton(onClick = onDismiss) {
                    Text(AppStrings.get(currentLanguage, "cancel"))
                }
            }
        )
        return
    }

    var accumulatedText by remember { mutableStateOf(initialText) }
    var partialText by remember { mutableStateOf("") }
    var isRecording by remember { mutableStateOf(true) }
    var isRecognizerActive by remember { mutableStateOf(false) }

    val speechRecognizer = remember {
        SpeechRecognizer.createSpeechRecognizer(context)
    }

    val recognitionIntent = remember {
        Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, if (currentLanguage == AppLanguage.EN) "en-US" else if (currentLanguage == AppLanguage.CS) "cs-CZ" else "sk-SK")
            putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
            putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 1)
            putExtra(RecognizerIntent.EXTRA_SPEECH_INPUT_COMPLETE_SILENCE_LENGTH_MILLIS, 3600000L)
            putExtra(RecognizerIntent.EXTRA_SPEECH_INPUT_POSSIBLY_COMPLETE_SILENCE_LENGTH_MILLIS, 3600000L)
            putExtra(RecognizerIntent.EXTRA_SPEECH_INPUT_MINIMUM_LENGTH_MILLIS, 3600000L)
            putExtra("android.speech.extra.DICTATION_MODE", true)
        }
    }

    fun startListening() {
        if (SpeechRecognizer.isRecognitionAvailable(context)) {
            isRecording = true
            if (!isRecognizerActive) {
                isRecognizerActive = true
                runCatching {
                    speechRecognizer.startListening(recognitionIntent)
                }.onFailure {
                    isRecognizerActive = false
                }
            }
        } else {
            isRecording = false
        }
    }

    fun pauseListening() {
        isRecording = false
        isRecognizerActive = false
        runCatching {
            speechRecognizer.stopListening()
        }
        if (partialText.isNotBlank()) {
            accumulatedText = if (accumulatedText.isBlank()) partialText else "$accumulatedText $partialText"
            partialText = ""
        }
    }

    DisposableEffect(Unit) {
        speechRecognizer.setRecognitionListener(object : RecognitionListener {
            override fun onReadyForSpeech(params: Bundle?) {
                if (isRecording) {
                    isRecognizerActive = true
                }
            }

            override fun onBeginningOfSpeech() {
                if (isRecording) {
                    isRecognizerActive = true
                }
            }

            override fun onRmsChanged(rmsdB: Float) {}

            override fun onBufferReceived(buffer: ByteArray?) {}

            override fun onEndOfSpeech() {
                isRecognizerActive = false
                if (isRecording) {
                    startListening()
                }
            }

            override fun onError(error: Int) {
                isRecognizerActive = false
                if (isRecording && error != SpeechRecognizer.ERROR_CLIENT) {
                    startListening()
                }
            }

            override fun onResults(results: Bundle?) {
                isRecognizerActive = false
                val matches = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                val text = matches?.firstOrNull()
                if (!text.isNullOrBlank()) {
                    accumulatedText = if (accumulatedText.isBlank()) text else "$accumulatedText $text"
                    partialText = ""
                }
                if (isRecording) {
                    startListening()
                }
            }

            override fun onPartialResults(partialResults: Bundle?) {
                val matches = partialResults?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                val text = matches?.firstOrNull()
                if (!text.isNullOrBlank()) {
                    partialText = text
                }
            }

            override fun onEvent(eventType: Int, params: Bundle?) {}
        })

        startListening()

        onDispose {
            isRecognizerActive = false
            runCatching {
                speechRecognizer.stopListening()
                speechRecognizer.destroy()
            }
        }
    }

    val displayText = remember(accumulatedText, partialText) {
        if (partialText.isBlank()) accumulatedText else "$accumulatedText $partialText".trim()
    }

    val statusBgColor by animateColorAsState(
        if (isRecording) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant,
        label = "statusBg"
    )

    val statusText = if (isRecording) AppStrings.get(currentLanguage, "mic_active") else AppStrings.get(currentLanguage, "mic_paused")

    AlertDialog(
        onDismissRequest = {
            pauseListening()
            onDismiss()
        },
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(12.dp)
                        .background(
                            if (isRecording) Color.Red else Color.Gray,
                            CircleShape
                        )
                )
                Text(AppStrings.get(currentLanguage, "voice_dictation"), fontWeight = FontWeight.Bold)
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Card(
                    colors = CardDefaults.cardColors(containerColor = statusBgColor),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = statusText,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 8.dp)
                    )
                }

                Text(
                    text = AppStrings.get(currentLanguage, "editable_text"),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                OutlinedTextField(
                    value = displayText,
                    onValueChange = { updated ->
                        accumulatedText = updated
                        partialText = ""
                    },
                    placeholder = { Text("Diktovaný text sa objaví tu...") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(160.dp)
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedButton(
                        onClick = {
                            if (isRecording) {
                                pauseListening()
                            } else {
                                startListening()
                            }
                        }
                    ) {
                        Icon(
                            imageVector = if (isRecording) Icons.Default.Pause else Icons.Default.PlayArrow,
                            contentDescription = null
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(if (isRecording) AppStrings.get(currentLanguage, "pause") else AppStrings.get(currentLanguage, "resume"))
                    }

                    IconButton(
                        onClick = {
                            accumulatedText = ""
                            partialText = ""
                        }
                    ) {
                        Icon(Icons.Default.Refresh, contentDescription = AppStrings.get(currentLanguage, "clear_text"))
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    pauseListening()
                    onConfirm(displayText)
                }
            ) {
                Icon(Icons.Default.Check, contentDescription = null)
                Spacer(Modifier.width(6.dp))
                Text(AppStrings.get(currentLanguage, "confirm_answer"))
            }
        },
        dismissButton = {
            TextButton(
                onClick = {
                    pauseListening()
                    onDismiss()
                }
            ) {
                Text(AppStrings.get(currentLanguage, "cancel"))
            }
        }
    )
}
