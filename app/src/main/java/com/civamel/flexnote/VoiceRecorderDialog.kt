package com.civamel.flexnote

import android.Manifest
import android.content.pm.PackageManager
import android.media.MediaPlayer
import android.media.MediaRecorder
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlinx.coroutines.delay

@Composable
internal fun VoiceRecorderDialog(onDismiss: () -> Unit) {
    val context = LocalContext.current
    val recordings = remember { mutableStateListOf<File>() }
    var recorder by remember { mutableStateOf<MediaRecorder?>(null) }
    var activeFile by remember { mutableStateOf<File?>(null) }
    var recording by remember { mutableStateOf(false) }
    var paused by remember { mutableStateOf(false) }
    var elapsedSeconds by remember { mutableStateOf(0) }
    var playingName by remember { mutableStateOf<String?>(null) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var player by remember { mutableStateOf<MediaPlayer?>(null) }

    fun refreshRecordings() {
        val folder = File(context.filesDir, "voice_notes")
        if (!folder.exists()) folder.mkdirs()
        recordings.clear()
        recordings.addAll(folder.listFiles()?.filter { it.isFile && it.extension == "m4a" }?.sortedByDescending { it.lastModified() } ?: emptyList())
    }

    fun startRecording() {
        try {
            val folder = File(context.filesDir, "voice_notes").apply { mkdirs() }
            val output = File(folder, "voice_${System.currentTimeMillis()}.m4a")
            val newRecorder = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) MediaRecorder(context) else MediaRecorder()
            newRecorder.setAudioSource(MediaRecorder.AudioSource.MIC)
            newRecorder.setOutputFormat(MediaRecorder.OutputFormat.MPEG_4)
            newRecorder.setAudioEncoder(MediaRecorder.AudioEncoder.AAC)
            newRecorder.setAudioSamplingRate(44100)
            newRecorder.setAudioEncodingBitRate(96000)
            newRecorder.setOutputFile(output.absolutePath)
            newRecorder.prepare()
            newRecorder.start()
            player?.let { runCatching { it.stop(); it.release() } }
            player = null
            playingName = null
            recorder = newRecorder
            activeFile = output
            elapsedSeconds = 0
            paused = false
            recording = true
            errorMessage = null
        } catch (error: Exception) {
            recorder?.let { runCatching { it.reset(); it.release() } }
            recorder = null
            recording = false
            errorMessage = "Tidak dapat memulai rekaman: ${error.localizedMessage ?: "izin mikrofon atau perangkat tidak tersedia"}"
        }
    }

    fun stopRecording() {
        val current = recorder
        val file = activeFile
        try {
            current?.stop()
            if (file != null && file.exists() && file.length() > 0L) refreshRecordings()
        } catch (_: RuntimeException) {
            file?.delete()
            errorMessage = "Rekaman terlalu singkat dan tidak dapat disimpan."
        } finally {
            current?.release()
            recorder = null
            activeFile = null
            recording = false
            paused = false
        }
    }

    fun pauseRecording() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.N) {
            errorMessage = "Jeda rekaman memerlukan Android 7.0 atau lebih baru."
            return
        }
        runCatching {
            recorder?.pause()
            paused = true
        }.onFailure {
            errorMessage = "Tidak dapat menjeda rekaman: ${it.localizedMessage ?: "kesalahan perangkat"}"
        }
    }

    fun resumeRecording() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.N) return
        runCatching {
            recorder?.resume()
            paused = false
        }.onFailure {
            errorMessage = "Tidak dapat melanjutkan rekaman: ${it.localizedMessage ?: "kesalahan perangkat"}"
        }
    }

    val permissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (granted) startRecording() else errorMessage = "Izin mikrofon diperlukan untuk merekam suara."
    }

    LaunchedEffect(Unit) { refreshRecordings() }
    LaunchedEffect(recording, paused) {
        if (recording && !paused) {
            while (true) {
                delay(1000)
                elapsedSeconds += 1
            }
        }
    }
    DisposableEffect(Unit) {
        onDispose {
            recorder?.let { runCatching { it.stop(); it.release() } }
            player?.let { runCatching { it.release() } }
        }
    }

    AlertDialog(
        onDismissRequest = {
            if (recording) stopRecording()
            player?.release()
            player = null
            onDismiss()
        },
        title = { Text("Rekaman suara") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        when {
                            recording && paused -> "Rekaman dijeda"
                            recording -> "Sedang merekam suara…"
                            else -> "Rekam memo suara dan simpan di perangkat ini."
                        }
                    )
                    if (recording) {
                        Text(
                            String.format(Locale.getDefault(), "%02d:%02d", elapsedSeconds / 60, elapsedSeconds % 60),
                            style = MaterialTheme.typography.headlineMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            if (paused) "Tekan Lanjutkan untuk meneruskan rekaman." else "Tekan Jeda untuk berhenti sementara.",
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    if (recording) {
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                            OutlinedButton(onClick = { if (paused) resumeRecording() else pauseRecording() }) {
                                Icon(
                                    if (paused) Icons.Default.PlayArrow else Icons.Default.Pause,
                                    contentDescription = null
                                )
                                Text(if (paused) "  Lanjutkan" else "  Jeda")
                            }
                        }
                        Button(onClick = { stopRecording() }) {
                            Icon(Icons.Default.Stop, contentDescription = null)
                            Text("  Berhenti")
                        }
                    } else {
                        Button(onClick = {
                            val granted = ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED
                            if (granted) startRecording() else permissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                        }) {
                            Icon(Icons.Default.Mic, contentDescription = null)
                            Text("  Mulai rekam")
                        }
                    }
                }
                errorMessage?.let { Text(it, color = MaterialTheme.colorScheme.error) }
                Text("Rekaman tersimpan", style = MaterialTheme.typography.titleSmall)
                if (recordings.isEmpty()) {
                    Text("Belum ada rekaman.")
                } else {
                    LazyColumn(modifier = Modifier.fillMaxWidth().height(190.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        items(recordings, key = { it.name }) { file ->
                            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(SimpleDateFormat("dd MMM yyyy, HH:mm", Locale.getDefault()).format(Date(file.lastModified())), style = MaterialTheme.typography.bodyMedium)
                                    Text(String.format(Locale.getDefault(), "%.1f KB", file.length() / 1024f), style = MaterialTheme.typography.bodySmall)
                                }
                                IconButton(onClick = {
                                    if (playingName == file.name) {
                                        runCatching { player?.stop() }
                                        player?.release()
                                        player = null
                                        playingName = null
                                    } else {
                                        runCatching {
                                            player?.release()
                                            player = MediaPlayer().apply {
                                                setDataSource(file.absolutePath)
                                                setOnCompletionListener {
                                                    it.release()
                                                    player = null
                                                    playingName = null
                                                }
                                                prepare()
                                                start()
                                            }
                                            playingName = file.name
                                        }.onFailure {
                                            player?.release()
                                            player = null
                                            playingName = null
                                            errorMessage = "Tidak dapat memutar rekaman."
                                        }
                                    }
                                }) {
                                    Icon(
                                        if (playingName == file.name) Icons.Default.Stop else Icons.Default.PlayArrow,
                                        contentDescription = if (playingName == file.name) "Hentikan pemutaran" else "Putar rekaman"
                                    )
                                }
                                IconButton(onClick = {
                                    if (playingName == file.name) {
                                        runCatching { player?.stop() }
                                        player?.release()
                                        player = null
                                        playingName = null
                                    }
                                    if (!file.delete()) {
                                        errorMessage = "Rekaman tidak dapat dihapus."
                                    } else {
                                        refreshRecordings()
                                    }
                                }) {
                                    Icon(Icons.Default.Delete, contentDescription = "Hapus rekaman")
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = {
                if (recording) stopRecording()
                player?.release()
                player = null
                onDismiss()
            }) { Text("Selesai") }
        }
    )
}
