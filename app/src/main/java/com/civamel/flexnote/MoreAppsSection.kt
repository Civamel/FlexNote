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
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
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

private data class MoreAppItem(
    val name: String,
    val description: String,
    val packageId: String,
    val logoUrl: String,
    val order: Long
)

private data class MoreAppsState(
    val items: List<MoreAppItem> = emptyList(),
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

    var state by remember { mutableStateOf(MoreAppsState()) }
    DisposableEffect(firestore) {
        if (firestore == null) {
            state = MoreAppsState(error = "Firebase More Apps belum dapat diinisialisasi.")
            onDispose { }
        } else {
            val registration = firestore.collection("apps")
                .orderBy("order")
                .addSnapshotListener { snapshot, listenerError ->
                    if (listenerError != null) {
                        val message = listenerError.localizedMessage ?: "Gagal memuat daftar aplikasi."
                        state = MoreAppsState(error = message)
                    } else {
                        val items = snapshot?.documents.orEmpty().mapNotNull { document ->
                            val name = document.getString("name")?.takeIf { it.isNotBlank() } ?: return@mapNotNull null
                            val packageId = document.getString("packageId")?.takeIf { it.isNotBlank() } ?: return@mapNotNull null
                            MoreAppItem(
                                name = name,
                                description = document.getString("description").orEmpty(),
                                packageId = packageId,
                                logoUrl = document.getString("logoUrl").orEmpty(),
                                order = document.getLong("order") ?: Long.MAX_VALUE
                            )
                        }.sortedBy { it.order }
                        state = MoreAppsState(items = items)
                    }
                }
            onDispose { registration.remove() }
        }
    }

    val heading = when (languageIndex) {
        1 -> "Aplikasi Lainnya"
        2 -> "Más aplicaciones"
        3 -> "Plus d'applications"
        4 -> "Weitere Apps"
        5 -> "Mais aplicativos"
        6 -> "Altre app"
        7 -> "その他のアプリ"
        8 -> "더 많은 앱"
        9 -> "更多应用"
        10 -> "المزيد من التطبيقات"
        11 -> "और ऐप्स"
        12 -> "Diğer uygulamalar"
        13 -> "Другие приложения"
        14 -> "Meer apps"
        15 -> "แอปเพิ่มเติม"
        16 -> "Ứng dụng khác"
        17 -> "আরও অ্যাপ"
        18 -> "برنامه‌های بیشتر"
        19 -> "Więcej aplikacji"
        else -> "More Apps"
    }

    Column(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = heading,
            color = MaterialTheme.colorScheme.onSurface,
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(start = 4.dp, top = 4.dp, bottom = 2.dp)
        )

        val errorMessage = state.error
        when {
            errorMessage != null -> Text(
                text = errorMessage,
                color = MaterialTheme.colorScheme.error,
                fontSize = 11.sp,
                modifier = Modifier.padding(horizontal = 4.dp)
            )
            state.items.isEmpty() -> Text(
                text = "Memuat aplikasi...",
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontSize = 11.sp,
                modifier = Modifier.padding(horizontal = 4.dp)
            )
            else -> state.items.forEach { app ->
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
        }
        Spacer(Modifier.height(4.dp))
    }
}
