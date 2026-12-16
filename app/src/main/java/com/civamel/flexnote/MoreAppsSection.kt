package com.civamel.flexnote

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.google.firebase.FirebaseApp
import com.google.firebase.FirebaseOptions
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.delay

private data class MoreAppItem(
    val name: String,
    val description: String,
    val packageId: String,
    val logoUrl: String,
    val order: Long
)

private data class MoreAppsState(
    val items: List<MoreAppItem> = emptyList(),
    val loading: Boolean = true,
    val error: String? = null
)

@Composable
fun MoreAppsSection(languageIndex: Int) {
    val context = LocalContext.current
    val firestore = remember(context) {
        runCatching {
            val options = FirebaseOptions.Builder()
                .setApplicationId("1:604162520909:android:799d5eb5d1508ca9bb2904")
                .setApiKey("AIzaSyBJvukXBDhHbvzRcX6f2WWoan6I6IBLArk")
                .setProjectId("moreapp-civamel")
                .setGcmSenderId("604162520909")
                .setStorageBucket("moreapp-civamel.firebasestorage.app")
                .build()
            val secondaryApp = FirebaseApp.getApps(context)
                .firstOrNull { it.name == "MoreAppCivamel" }
                ?: FirebaseApp.initializeApp(context, options, "MoreAppCivamel")
            FirebaseFirestore.getInstance(secondaryApp)
        }.getOrNull()
    }

    var retryCount by remember { mutableIntStateOf(0) }
    var state by remember { mutableStateOf(MoreAppsState()) }

    DisposableEffect(firestore, retryCount) {
        state = MoreAppsState(loading = true)
        if (firestore == null) {
            state = MoreAppsState(loading = false, error = "Firebase More Apps belum dapat diinisialisasi.")
            onDispose { }
        } else {
            val registration = firestore.collection("apps")
                .addSnapshotListener { snapshot, listenerError ->
                    when {
                        listenerError != null -> {
                            val message = listenerError.localizedMessage ?: "Gagal memuat daftar aplikasi."
                            state = MoreAppsState(loading = false, error = message)
                        }
                        snapshot == null -> {
                            state = MoreAppsState(loading = false, error = "Server tidak mengirim data aplikasi. Periksa koneksi internet lalu coba lagi.")
                        }
                        else -> {
                            val items = snapshot.documents.mapNotNull { document ->
                                val name = document.getString("name")?.takeIf { it.isNotBlank() } ?: return@mapNotNull null
                                val packageId = document.getString("packageId")?.takeIf { it.isNotBlank() } ?: return@mapNotNull null
                                MoreAppItem(
                                    name = name,
                                    description = document.getString("description").orEmpty(),
                                    packageId = packageId,
                                    logoUrl = document.getString("logoUrl").orEmpty(),
                                    order = document.getLong("order") ?: Long.MAX_VALUE
                                )
                            }.sortedWith(compareBy<MoreAppItem> { it.order }.thenBy { it.name.lowercase() })
                            state = MoreAppsState(items = items, loading = false)
                        }
                    }
                }
            onDispose { registration.remove() }
        }
    }

    LaunchedEffect(retryCount) {
        delay(15_000L)
        if (state.loading) {
            state = MoreAppsState(
                loading = false,
                error = "Koneksi ke daftar aplikasi terlalu lama. Periksa internet lalu tekan Coba Lagi."
            )
        }
    }

    val errorMessage = state.error
    when {
        state.loading -> Row(
            modifier = Modifier.fillMaxWidth().padding(18.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            CircularProgressIndicator(modifier = Modifier.size(22.dp), strokeWidth = 2.dp)
            Text("Memuat aplikasi...", color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontSize = 13.sp, modifier = Modifier.padding(start = 12.dp))
        }
        errorMessage != null -> Column(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text("Tidak dapat memuat aplikasi.", color = MaterialTheme.colorScheme.error,
                fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
            Text(errorMessage, color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 12.sp)
            TextButton(onClick = { retryCount++ }) { Text("Coba Lagi") }
        }
        state.items.isEmpty() -> Text(
            "Belum ada aplikasi yang ditambahkan.",
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            fontSize = 13.sp,
            modifier = Modifier.fillMaxWidth().padding(16.dp)
        )
        else -> Column(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            state.items.forEach { app ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (app.logoUrl.isNotBlank()) {
                            AsyncImage(
                                model = app.logoUrl,
                                contentDescription = app.name,
                                modifier = Modifier.size(52.dp).clip(RoundedCornerShape(10.dp))
                            )
                        } else {
                            androidx.compose.foundation.layout.Box(
                                modifier = Modifier.size(52.dp).clip(RoundedCornerShape(10.dp))
                                    .background(MaterialTheme.colorScheme.surfaceVariant),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Default.Apps, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                        Spacer(Modifier.size(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = app.name,
                                color = MaterialTheme.colorScheme.onSurface,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            if (app.description.isNotBlank()) {
                                Text(
                                    text = app.description,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    fontSize = 10.sp,
                                    lineHeight = 13.sp,
                                    maxLines = 3,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Text(
                                text = "Google Play",
                                color = MaterialTheme.colorScheme.primary,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(top = 3.dp)
                            )
                        }
                        androidx.compose.material3.IconButton(
                            onClick = {
                                val url = "https://play.google.com/store/apps/details?id=${app.packageId}"
                                runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url))) }
                            }
                        ) {
                            Icon(Icons.Default.Apps, contentDescription = "Open ${app.name} on Google Play", tint = MaterialTheme.colorScheme.primary)
                        }
                    }
                }
            }
            Spacer(Modifier.height(4.dp))
        }
    }
}
