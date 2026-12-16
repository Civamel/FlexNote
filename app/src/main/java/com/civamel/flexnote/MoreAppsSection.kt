package com.civamel.flexnote

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.material.icons.filled.OpenInNew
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
import androidx.compose.ui.graphics.Color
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
    val documentId: String,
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

private val moreAppsBackground = Color(0xFF0D1117)
private val moreAppsCard = Color(0xFF171D26)
private val moreAppsPrimary = Color(0xFFF2F5F8)
private val moreAppsSecondary = Color(0xFF9AA7B5)
private val moreAppsAccent = Color(0xFF69C7D5)

@Composable
fun MoreAppsSection(languageIndex: Int) {
    val context = LocalContext.current
    val firestoreResult = remember(context) {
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
        }
    }
    val firestore = firestoreResult.getOrNull()

    var retryCount by remember { mutableIntStateOf(0) }
    var state by remember { mutableStateOf(MoreAppsState()) }

    DisposableEffect(firestore, retryCount) {
        state = MoreAppsState(loading = true)
        if (firestore == null) {
            state = MoreAppsState(loading = false, error = firestoreResult.exceptionOrNull()?.localizedMessage
                ?: "Firebase More Apps tidak dapat diinisialisasi.")
            onDispose { }
        } else {
            val registration = firestore.collection("apps")
                .addSnapshotListener { snapshot, listenerError ->
                    when {
                        listenerError != null -> {
                            android.util.Log.e("FlexNoteMoreApps", "Firestore apps listener failed", listenerError)
                            state = MoreAppsState(loading = false, error = listenerError.localizedMessage
                                ?: "Tidak dapat membaca koleksi apps dari project moreapp-civamel.")
                        }
                        snapshot == null -> {
                            state = MoreAppsState(loading = false, error = "Firebase tidak mengirim data. Periksa koneksi internet lalu coba lagi.")
                        }
                        snapshot.metadata.isFromCache && snapshot.isEmpty -> {
                            // Do not mistake an empty local cache for an empty Firestore collection.
                            // Wait for the server snapshot before displaying the empty-state message.
                            android.util.Log.d("FlexNoteMoreApps", "Empty cached snapshot; waiting for server data")
                        }
                        else -> {
                            android.util.Log.d(
                                "FlexNoteMoreApps",
                                "Firestore project=moreapp-civamel collection=apps documents=${snapshot.size()} fromCache=${snapshot.metadata.isFromCache}"
                            )
                            val items = snapshot.documents.map { document ->
                                val name = document.getString("name")?.takeIf { it.isNotBlank() }
                                    ?: document.getString("title")?.takeIf { it.isNotBlank() }
                                    ?: document.id
                                val packageId = document.getString("packageId")
                                    ?: document.getString("package_id")
                                    ?: ""
                                MoreAppItem(
                                    documentId = document.id,
                                    name = name,
                                    description = document.getString("description").orEmpty(),
                                    packageId = packageId,
                                    logoUrl = document.getString("logoUrl")
                                        ?: document.getString("logo_url").orEmpty(),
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
        delay(20_000L)
        if (state.loading) {
            state = MoreAppsState(
                loading = false,
                error = "Belum menerima jawaban dari Firestore. Pastikan dokumen berada di project moreapp-civamel, database (default), koleksi apps, lalu tekan Coba Lagi."
            )
        }
    }

    Column(
        modifier = Modifier.fillMaxWidth().background(moreAppsBackground).padding(horizontal = 14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(top = 4.dp, bottom = 2.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    "APLIKASI CIVAMEL",
                    color = moreAppsAccent,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.5.sp
                )
                Text(
                    if (languageIndex == 1) "Temukan aplikasi lainnya" else "Discover more apps",
                    color = moreAppsPrimary,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold
                )
            }
            Box(
                modifier = Modifier.size(42.dp).clip(RoundedCornerShape(13.dp))
                    .background(Color(0xFF202A35)).border(1.dp, Color(0xFF303B49), RoundedCornerShape(13.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Default.Apps, contentDescription = null, tint = moreAppsAccent, modifier = Modifier.size(22.dp))
            }
        }

        when {
            state.loading -> Row(
                modifier = Modifier.fillMaxWidth().padding(vertical = 24.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                CircularProgressIndicator(
                    modifier = Modifier.size(22.dp),
                    strokeWidth = 2.dp,
                    color = moreAppsAccent
                )
                Text("Memuat aplikasi...", color = moreAppsSecondary, fontSize = 13.sp,
                    modifier = Modifier.padding(start = 12.dp))
            }
            state.error != null -> Column(
                modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp))
                    .background(moreAppsCard).border(1.dp, Color(0xFF303B49), RoundedCornerShape(16.dp))
                    .padding(18.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text("Tidak dapat memuat aplikasi", color = moreAppsPrimary, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                Text(state.error.orEmpty(), color = moreAppsSecondary, fontSize = 12.sp)
                TextButton(onClick = { retryCount++ }) { Text("Coba Lagi", color = moreAppsAccent) }
            }
            state.items.isEmpty() -> Column(
                modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp))
                    .background(moreAppsCard).border(1.dp, Color(0xFF303B49), RoundedCornerShape(16.dp))
                    .padding(18.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(Icons.Default.Apps, contentDescription = null, tint = moreAppsAccent, modifier = Modifier.size(28.dp))
                Text("Belum ada aplikasi yang terbaca", color = moreAppsPrimary, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                Text(
                    "Terhubung ke moreapp-civamel, tetapi koleksi apps pada database (default) terbaca kosong. Periksa apakah dokumen flexnote berada di koleksi apps.",
                    color = moreAppsSecondary, fontSize = 12.sp
                )
                TextButton(onClick = { retryCount++ }) { Text("Muat Ulang", color = moreAppsAccent) }
            }
            else -> {
                Text(
                    "${state.items.size} APLIKASI",
                    color = moreAppsSecondary,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.2.sp
                )
                state.items.forEach { app ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = moreAppsCard),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier.size(58.dp).clip(RoundedCornerShape(13.dp))
                                    .background(Color(0xFF242D38)),
                                contentAlignment = Alignment.Center
                            ) {
                                if (app.logoUrl.isNotBlank()) {
                                    AsyncImage(
                                        model = app.logoUrl,
                                        contentDescription = app.name,
                                        modifier = Modifier.size(52.dp).clip(RoundedCornerShape(10.dp))
                                    )
                                } else {
                                    Icon(Icons.Default.Apps, contentDescription = null, tint = moreAppsAccent, modifier = Modifier.size(26.dp))
                                }
                            }
                            Spacer(Modifier.size(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    app.name,
                                    color = moreAppsPrimary,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                if (app.description.isNotBlank()) {
                                    Text(
                                        app.description,
                                        color = moreAppsSecondary,
                                        fontSize = 11.sp,
                                        lineHeight = 15.sp,
                                        maxLines = 3,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.padding(top = 3.dp)
                                    )
                                }
                                Text(
                                    if (app.packageId.isBlank()) "Google Play • menunggu Package ID" else "GOOGLE PLAY",
                                    color = moreAppsAccent,
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 0.6.sp,
                                    modifier = Modifier.padding(top = 6.dp)
                                )
                            }
                            if (app.packageId.isNotBlank()) {
                                androidx.compose.material3.IconButton(
                                    onClick = {
                                        val url = "https://play.google.com/store/apps/details?id=${app.packageId}"
                                        runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url))) }
                                    }
                                ) {
                                    Icon(Icons.Default.OpenInNew, contentDescription = "Open ${app.name} on Google Play", tint = moreAppsAccent)
                                }
                            }
                        }
                    }
                }
                Spacer(Modifier.height(8.dp))
            }
        }
    }
}
