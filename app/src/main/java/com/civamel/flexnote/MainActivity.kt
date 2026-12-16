package com.civamel.flexnote

import android.os.Bundle
import android.os.SystemClock
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.lifecycle.lifecycleScope
import android.content.Context
import android.net.Uri
import android.graphics.Paint
import android.graphics.BitmapFactory
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import android.content.Intent
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Surface
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.sp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.foundation.Image
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.animation.togetherWith
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.res.painterResource
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.border
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.layout.offset
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.runtime.DisposableEffect
import com.google.android.libraries.ads.mobile.sdk.MobileAds
import com.google.android.libraries.ads.mobile.sdk.initialization.InitializationConfig
import com.google.android.libraries.ads.mobile.sdk.banner.AdView
import com.google.android.libraries.ads.mobile.sdk.banner.AdSize
import com.google.android.libraries.ads.mobile.sdk.banner.BannerAd
import com.google.android.libraries.ads.mobile.sdk.banner.BannerAdRequest
import com.google.android.libraries.ads.mobile.sdk.common.AdLoadCallback
import com.google.android.libraries.ads.mobile.sdk.common.LoadAdError
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.ViewAgenda
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.FormatStrikethrough
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Edit
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.grid.items as gridItems
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.rememberDrawerState
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.Widgets
import androidx.compose.material.icons.filled.OpenInNew
import androidx.compose.material.icons.filled.Help
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.CloudUpload
import androidx.compose.material.icons.filled.CloudDownload
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Archive
import androidx.compose.material.icons.filled.Sort
import androidx.compose.material.icons.filled.Unarchive
import androidx.compose.material.icons.filled.CheckBox
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.FormatBold
import androidx.compose.material.icons.filled.FormatItalic
import androidx.compose.material.icons.filled.FormatUnderlined
import androidx.compose.material.icons.filled.FormatSize
import androidx.compose.material.icons.filled.FormatColorText
import androidx.compose.material.icons.filled.BorderColor
import androidx.compose.material.icons.filled.FormatListBulleted
import androidx.compose.material.icons.filled.FormatListNumbered
import androidx.compose.material.icons.filled.KeyboardReturn
import androidx.compose.material.icons.filled.Alarm
import androidx.compose.material.icons.filled.NoteAdd
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.FormatPaint
import androidx.compose.material.icons.filled.TextIncrease
import androidx.compose.material.icons.filled.TextDecrease
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.compose.ui.Alignment
import com.civamel.flexnote.data.ChecklistEntity
import com.civamel.flexnote.data.ChecklistDao
import com.civamel.flexnote.data.FlexNoteDatabase
import com.civamel.flexnote.data.NoteDao
import com.civamel.flexnote.data.NoteEntity
import kotlinx.coroutines.launch
import kotlinx.coroutines.delay
import kotlinx.coroutines.async

private val elegantFontFamily = FontFamily(Font(R.font.elegant))

private const val FLEX_NOTE_ADMOB_APP_ID = "ca-app-pub-8497758897094065~7561127837"
private const val FLEX_NOTE_PRODUCTION_BANNER_AD_UNIT_ID = "ca-app-pub-8497758897094065/1578560456"
// Google GMA Next-Gen dedicated Android adaptive-banner test unit. Keep test ads enabled during development.
private const val FLEX_NOTE_TEST_BANNER_AD_UNIT_ID = "/21775744923/example/adaptive-banner"

@Composable
private fun FlexNoteBannerAd(adsInitialized: Boolean) {
    if (!adsInitialized) return
    val context = LocalContext.current
    BoxWithConstraints(
        modifier = Modifier.fillMaxWidth().background(Color.White),
        contentAlignment = androidx.compose.ui.Alignment.Center
    ) {
        val bannerWidthDp = maxWidth.value.toInt().coerceAtLeast(1)
        val adSize = remember(bannerWidthDp) {
            AdSize.getLargeAnchoredAdaptiveBannerAdSize(context, bannerWidthDp)
        }
        val adView = remember(context) { AdView(context) }

        LaunchedEffect(adSize) {
            val request = BannerAdRequest.Builder(
                FLEX_NOTE_TEST_BANNER_AD_UNIT_ID,
                adSize
            ).build()
            adView.loadAd(request, object : AdLoadCallback<BannerAd> {
                override fun onAdLoaded(ad: BannerAd) {
                    // The SDK renders the loaded banner in this AdView.
                }

                override fun onAdFailedToLoad(adError: LoadAdError) {
                    android.util.Log.w("FlexNoteAdMob", "Banner failed to load: $adError")
                }
            })
        }

        AndroidView(
            factory = { adView },
            modifier = Modifier.fillMaxWidth().wrapContentHeight()
        )

        DisposableEffect(adView) {
            onDispose { adView.destroy() }
        }
    }
}





private data class FlexNotePromoApp(
    val title: String, val logo: String, val packageId: String,
    val rating: String, val size: String, val description: String
)

private val flexNotePromoApps = listOf(
    FlexNotePromoApp("Ultra HD Wallpaper 4K 8K", "Logo UHD Wallpaper.png", "com.civamel.ultrahdwallpaper", "4,6", "18 MB",
        "Tersedia 10.000+ HD Wallpaper Temukan koleksi wallpaper berkualitas Ultra HD untuk membuat tampilan ponsel lebih tajam, elegan, dan menarik. Ubah suasana layar sesuai selera Anda"),
    FlexNotePromoApp("Target Menabung", "Logo Target Menabung.png", "com.target.menabung", "4,7", "20 MB",
        "Raih impian finansial dengan menetapkan target menabung yang jelas. Pantau progres tabungan dan nikmati setiap langkah menuju tujuan."),
    FlexNotePromoApp("StokPro", "Logo StokPro.png", "com.andalan.stokpro", "4,5", "30 MB",
        "Kelola stok barang dengan lebih praktis dan terorganisir. Pantau persediaan dan catat perubahan stok."),
    FlexNotePromoApp("TikSave Downloader Tiktok no Watermark", "FINISH-logo-Tiksave.png", "com.midas303.ttdownloader", "4,9", "20 MB",
        "Unduh video TikTok dengan mudah dan praktis tanpa watermark. Simpan video untuk ditonton kapan saja, langsung dari perangkat Anda."),
    FlexNotePromoApp("Omset Penjualan", "Logo Omset Penjualan.png", "id.omsetpenjualan", "4,8", "17 MB",
        "Kelola penjualan dan pantau omzet usaha dengan lebih mudah. Catat transaksi dan pantau perkembangan bisnis."),
    FlexNotePromoApp("4Save Downloader Tanpa Watermark", "Final logo 4save.png", "com.foursave.download", "4,8", "25,7 MB",
        "Satu aplikasi untuk mengunduh video dari TikTok, Facebook, YouTube, dan Instagram. Praktis, mudah digunakan, dan membantu menyimpan video favorit dalam satu tempat.")
)

@Composable
private fun FlexNotePromoBanner(modifier: Modifier = Modifier, languageIndex: Int) {
    val context = LocalContext.current
    var currentIndex by remember { mutableIntStateOf(0) }
    val promoInstallLabel = flexNotePromoInstallLabel(languageIndex)
    val playLogo = remember(context) {
        runCatching { context.assets.open("Logo-Play-Store.png").use { BitmapFactory.decodeStream(it)?.asImageBitmap() } }.getOrNull()
    }

    LaunchedEffect(Unit) {
        while (true) {
            delay(6_000L)
            currentIndex = (currentIndex + 1) % flexNotePromoApps.size
        }
    }

    Column(
        modifier = modifier
            .clip(RoundedCornerShape(18.dp))
            .background(Color.White)
            .pointerInput(Unit) {
                var dragDistance = 0f
                detectHorizontalDragGestures(
                    onHorizontalDrag = { change, amount -> change.consume(); dragDistance += amount },
                    onDragEnd = {
                        if (kotlin.math.abs(dragDistance) > 28f) {
                            currentIndex = (currentIndex + if (dragDistance < 0f) 1 else flexNotePromoApps.size - 1) % flexNotePromoApps.size
                        }
                        dragDistance = 0f
                    },
                    onDragCancel = { dragDistance = 0f }
                )
            }
    ) {
        androidx.compose.animation.AnimatedContent(
            targetState = currentIndex,
            modifier = Modifier.fillMaxWidth(),
            transitionSpec = {
                if (targetState > initialState) {
                    (androidx.compose.animation.slideInHorizontally(
                        animationSpec = tween(320), initialOffsetX = { it }
                    ) + androidx.compose.animation.fadeIn(tween(220))) togetherWith
                        (androidx.compose.animation.slideOutHorizontally(
                            animationSpec = tween(320), targetOffsetX = { -it / 3 }
                        ) + androidx.compose.animation.fadeOut(tween(180)))
                } else {
                    (androidx.compose.animation.slideInHorizontally(
                        animationSpec = tween(320), initialOffsetX = { -it }
                    ) + androidx.compose.animation.fadeIn(tween(220))) togetherWith
                        (androidx.compose.animation.slideOutHorizontally(
                            animationSpec = tween(320), targetOffsetX = { it / 3 }
                        ) + androidx.compose.animation.fadeOut(tween(180)))
                }
            },
            label = "FlexNotePromoSlide"
        ) { slideIndex ->
            val app = flexNotePromoApps[slideIndex]
            val promoDescription = flexNotePromoDescription(languageIndex, slideIndex, app.description)
            val appLogo = remember(context, app.logo) {
                runCatching { context.assets.open(app.logo).use { BitmapFactory.decodeStream(it)?.asImageBitmap() } }.getOrNull()
            }
            Row(
                modifier = Modifier.fillMaxWidth().height(96.dp)
                    .padding(start = 8.dp, top = 6.dp, end = 7.dp, bottom = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(
                    modifier = Modifier.width(76.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    if (appLogo != null) Image(bitmap = appLogo, contentDescription = app.title, modifier = Modifier.width(66.dp).height(54.dp), contentScale = ContentScale.Fit)
                    else Spacer(Modifier.width(66.dp).height(54.dp))
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center) {
                        if (playLogo != null) Image(bitmap = playLogo, contentDescription = "Google Play", modifier = Modifier.size(16.dp), contentScale = ContentScale.Fit)
                        Text("  ${app.rating} ★  ${app.size}", color = Color(0xFF333333), fontSize = 8.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                    }
                }
                Column(modifier = Modifier.weight(1f).padding(start = 7.dp, end = 3.dp), verticalArrangement = Arrangement.Top) {
                    Text(app.title, color = Color.Black, fontSize = 12.5.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis)
                    Text(promoDescription, color = Color(0xFF777777), fontSize = 10.sp, lineHeight = 12.sp, maxLines = 3, overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis)
                }
                Box(
                    modifier = Modifier.padding(start = 3.dp).clip(RoundedCornerShape(12.dp)).background(Color(0xFFE53935))
                        .clickable {
                            val marketIntent = Intent(Intent.ACTION_VIEW, Uri.parse("market://details?id=${app.packageId}"))
                            try { context.startActivity(marketIntent) } catch (_: Exception) {
                                context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://play.google.com/store/apps/details?id=${app.packageId}")))
                            }
                        }.padding(horizontal = 10.dp, vertical = 9.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(promoInstallLabel, color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
        Row(
            modifier = Modifier.fillMaxWidth().padding(bottom = 7.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            repeat(flexNotePromoApps.size) { index ->
                Box(
                    modifier = Modifier.padding(horizontal = 3.dp)
                        .size(width = if (index == currentIndex) 15.dp else 5.dp, height = 5.dp)
                        .clip(CircleShape)
                        .background(if (index == currentIndex) Color(0xFF167D9A) else Color(0xFFCBD5DB))
                        .clickable { currentIndex = index }
                )
            }
        }
    }
}

@Composable
private fun FlexNoteStartupLoadingScreen(progress: Float) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFB9F0F5)),
        contentAlignment = Alignment.Center
    ) {
        // Keep the logo exactly centered, matching the native Android SplashScreen.
        Image(
            painter = painterResource(id = R.drawable.flex_note_uploaded_logo),
            contentDescription = "Flex Note",
            modifier = Modifier.size(84.dp),
            contentScale = ContentScale.Fit
        )

        // Only the title and the real, animated progress bar are added below the logo.
        Column(
            modifier = Modifier
                .align(Alignment.Center)
                .offset(y = 82.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "Flexible Note",
                color = Color(0xFF174F67),
                fontSize = 18.sp,
                fontWeight = FontWeight.SemiBold
            )
            Spacer(modifier = Modifier.height(18.dp))
            Box(
                modifier = Modifier
                    .width(190.dp)
                    .height(7.dp)
                    .clip(CircleShape)
                    .background(Color(0xFF83D8E8))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(progress.coerceIn(0f, 1f))
                        .fillMaxSize()
                        .background(Color.White)
                )
            }
        }
    }
}

class MainActivity : ComponentActivity() {
    @Volatile
    private var nativeSplashReady = false

    @Suppress("DEPRECATION")
    private fun applyImmersiveNavigation() {
        window.navigationBarColor = android.graphics.Color.TRANSPARENT
        window.decorView.systemUiVisibility = (
            android.view.View.SYSTEM_UI_FLAG_HIDE_NAVIGATION or
                android.view.View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY or
                android.view.View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION or
                android.view.View.SYSTEM_UI_FLAG_LAYOUT_STABLE
            )
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        val splashScreen = installSplashScreen()
        splashScreen.setKeepOnScreenCondition { !nativeSplashReady }

        super.onCreate(savedInstanceState)
        applyImmersiveNavigation()

        // Compose takes over as soon as its first frame is ready. Its loading screen
        // uses the same background and same 84dp logo as the native splash screen.
        setContent {
            MaterialTheme {
                var database by remember { mutableStateOf<FlexNoteDatabase?>(null) }
                var startupProgressFinalizing by remember { mutableStateOf(false) }
                var startupFinished by remember { mutableStateOf(false) }
                var adsInitialized by remember { mutableStateOf(false) }

                val startupProgress by animateFloatAsState(
                    targetValue = if (startupProgressFinalizing) 1f else 0.92f,
                    animationSpec = tween(
                        durationMillis = if (startupProgressFinalizing) 180 else 6000,
                        easing = LinearEasing
                    ),
                    label = "databaseStartupProgress"
                )

                LaunchedEffect(Unit) {
                    // Release the native splash only after Compose has produced a frame.
                    withFrameNanos { }
                    nativeSplashReady = true

                    // Database initialization and the minimum six-second display run together.
                    val databaseTask = async(Dispatchers.IO) {
                        FlexNoteDatabase.getInstance(applicationContext)
                    }
                    delay(6000L)
                    database = databaseTask.await()

                    // Complete the final part of the progress animation before opening Home.
                    startupProgressFinalizing = true
                    delay(200L)
                    startupFinished = true
                }

                LaunchedEffect(Unit) {
                    withContext(Dispatchers.IO) {
                        MobileAds.initialize(
                            this@MainActivity,
                            InitializationConfig.Builder(FLEX_NOTE_ADMOB_APP_ID).build()
                        ) { }
                    }
                    adsInitialized = true
                }

                val readyDatabase = database
                if (startupFinished && readyDatabase != null) {
                    FlexNoteApp(
                        readyDatabase.noteDao(),
                        readyDatabase.checklistDao(),
                        adsInitialized
                    )
                } else {
                    FlexNoteStartupLoadingScreen(progress = startupProgress)
                }
            }
        }
    }

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        if (hasFocus) applyImmersiveNavigation()
    }
}

private fun writeNotePdf(context: Context, uri: Uri, title: String, body: String) {
    val document = PdfDocument()
    val pageWidth = 595
    val pageHeight = 842
    val margin = 42f
    val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = android.graphics.Color.rgb(65, 55, 48)
        textSize = 22f
        typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
    }
    val bodyPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = android.graphics.Color.rgb(55, 55, 55)
        textSize = 12f
    }
    val metaPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = android.graphics.Color.GRAY
        textSize = 9f
    }
    var pageNumber = 1
    var page = document.startPage(PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNumber).create())
    var canvas = page.canvas
    var y = margin + 24f
    canvas.drawText(title.ifBlank { "Untitled note" }, margin, y, titlePaint)
    y += 22f
    canvas.drawText(java.text.SimpleDateFormat("dd MMM yyyy, HH:mm", java.util.Locale.getDefault()).format(java.util.Date()), margin, y, metaPaint)
    y += 28f
    val maxWidth = pageWidth - margin * 2
    val lineHeight = 18f

    fun nextPage() {
        document.finishPage(page)
        pageNumber += 1
        page = document.startPage(PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNumber).create())
        canvas = page.canvas
        y = margin
    }

    body.split('\n').forEach { paragraph ->
        if (paragraph.isBlank()) {
            y += lineHeight
            if (y > pageHeight - margin) nextPage()
        } else {
            var currentLine = ""
            paragraph.split(Regex("\\s+")).forEach { word ->
                val candidate = if (currentLine.isEmpty()) word else "$currentLine $word"
                if (currentLine.isNotEmpty() && bodyPaint.measureText(candidate) > maxWidth) {
                    if (y > pageHeight - margin) nextPage()
                    canvas.drawText(currentLine, margin, y, bodyPaint)
                    y += lineHeight
                    currentLine = word
                } else currentLine = candidate
            }
            if (currentLine.isNotEmpty()) {
                if (y > pageHeight - margin) nextPage()
                canvas.drawText(currentLine, margin, y, bodyPaint)
                y += lineHeight
            }
        }
    }
    document.finishPage(page)
    try {
        val output = context.contentResolver.openOutputStream(uri) ?: error("File PDF tidak dapat dibuka.")
        output.use { document.writeTo(it) }
    } finally {
        document.close()
    }
}

private data class NavItem(val label: String, val icon: ImageVector)
private data class EditorTheme(val id:Int,val category:String,val header:Int,val background:Int,val line:Int,val text:Int)
private fun blendArgb(base: Int, target: Int, amount: Float): Int {
    val t = amount.coerceIn(0f, 1f)
    fun channel(shift: Int): Int {
        val a = (base ushr shift) and 0xFF
        val b = (target ushr shift) and 0xFF
        return (a + (b - a) * t).toInt().coerceIn(0, 255)
    }
    return (0xFF shl 24) or (channel(16) shl 16) or (channel(8) shl 8) or channel(0)
}

private fun colorLuminance(argb: Int): Float {
    fun linear(value: Int): Float {
        val c = value / 255f
        return if (c <= 0.04045f) c / 12.92f else Math.pow(((c + 0.055f) / 1.055f).toDouble(), 2.4).toFloat()
    }
    val red = linear((argb shr 16) and 0xFF)
    val green = linear((argb shr 8) and 0xFF)
    val blue = linear(argb and 0xFF)
    return 0.2126f * red + 0.7152f * green + 0.0722f * blue
}

private fun readableTextColor(background: Int): Int =
    if (colorLuminance(background) >= 0.42f) 0xFF111111.toInt() else 0xFFFFFFFF.toInt()

private fun themePaperColor(theme: EditorTheme): Int {
    val source = if (theme.background != 0 && (theme.background ushr 24) >= 0x80) theme.background else theme.header
    val lightness = if (colorLuminance(source) >= 0.42f) 0.78f else 0.22f
    return blendArgb(source, 0xFFFFFFFF.toInt(), lightness)
}

private fun themeRuleColor(paper: Int, header: Int): Int = if (colorLuminance(paper) >= 0.42f) blendArgb(paper, header, 0.10f) else blendArgb(paper, 0xFFFFFFFF.toInt(), 0.28f)

private val editorThemes = listOf(
EditorTheme(1,"Colors",0xFF2597F5.toInt(),0xFFFFFFFA.toInt(),0xFF1A1A1A.toInt(),0xFF1A1A1A.toInt()),
EditorTheme(2,"Colors",0xFFFBAC47.toInt(),0,0xFFFFD369.toInt(),0xFF000000.toInt()),
EditorTheme(3,"Colors",0xFF2ECC71.toInt(),0,0xFFA7FFBB.toInt(),0xFF000000.toInt()),
EditorTheme(4,"Colors",0xFF2597F5.toInt(),0,0xFFADDAFF.toInt(),0xFF000000.toInt()),
EditorTheme(5,"Colors",0xFFE74C3C.toInt(),0,0xFFFFADA7.toInt(),0xFF000000.toInt()),
EditorTheme(6,"Colors",0xFF9B59B6.toInt(),0,0xFFE5A2FF.toInt(),0xFF000000.toInt()),
EditorTheme(7,"Colors",0xFF00D6D0.toInt(),0,0xFF96E0FF.toInt(),0xFF000000.toInt()),
EditorTheme(8,"Colors",0xFF6D313C.toInt(),0,0x80FFFFFF.toInt(),0xFFFFFFFF.toInt()),
EditorTheme(12,"Arsitektur",0xFFFFF3D6.toInt(),0xFFFFF3D6.toInt(),0x62946E3B.toInt(),0xFF727272.toInt()),
EditorTheme(13,"Arsitektur",0xFFF1F4F7.toInt(),0xFFF1F4F7.toInt(),0x943B7194.toInt(),0xFF1A1A1A.toInt()),
EditorTheme(14,"Arsitektur",0xFF343434.toInt(),0xFF343434.toInt(),0x74D7D7D7.toInt(),0xFFFFFFFF.toInt()),
EditorTheme(15,"Arsitektur",0x33000000,0,0,0xFF1A1A1A.toInt()),
EditorTheme(17,"Seni",0xFFAD8679.toInt(),0,0,0xFF1A1A1A.toInt()),
EditorTheme(18,"Seni",0xFF75849E.toInt(),0,0,0xFF1A1A1A.toInt()),
EditorTheme(19,"Seni",0xFFBC9D99.toInt(),0,0,0xFF1A1A1A.toInt()),
EditorTheme(20,"Seni",0xFFBD868F.toInt(),0,0,0xFF1A1A1A.toInt()),
EditorTheme(33,"Alam",0xFFBAC794.toInt(),0xFFBAC794.toInt(),0x6281943B.toInt(),0xFFFFFFFF.toInt()),
EditorTheme(34,"Alam",0xFF649793.toInt(),0xFF649793.toInt(),0x4F40535A.toInt(),0xFFFFFFFF.toInt()),
EditorTheme(35,"Alam",0xFF99C084.toInt(),0xFF99C084.toInt(),0x4F405A4A.toInt(),0xFFFFFFFF.toInt()),
EditorTheme(36,"Alam",0x33000000,0,0,0xFFFFFFFF.toInt()),
EditorTheme(41,"Kertas",0xFF845209.toInt(),0,0,0xFF1A1A1A.toInt()),
EditorTheme(42,"Kertas",0xFFCCA982.toInt(),0,0,0xFF1A1A1A.toInt()),
EditorTheme(43,"Kertas",0xFFCCA982.toInt(),0,0,0xFF1A1A1A.toInt()),
EditorTheme(45,"Kertas",0xFF83682F.toInt(),0,0,0xFF1A1A1A.toInt()),
// Temporary visual themes; image assets can replace these placeholders later.
EditorTheme(51,"Ramadan",0xFF176B55.toInt(),0xFFEAF4E7.toInt(),0xFFB8D7B4.toInt(),0xFF173D32.toInt()),
EditorTheme(52,"Ramadan",0xFF245B86.toInt(),0xFFEAF2FA.toInt(),0xFFB8D4EA.toInt(),0xFF17334A.toInt()),
EditorTheme(53,"Ramadan",0xFF7A5630.toInt(),0xFFF8EBDD.toInt(),0xFFE5CBAA.toInt(),0xFF49301D.toInt()),
EditorTheme(61,"Acara Lainnya",0xFF563A72.toInt(),0xFFF0E8F7.toInt(),0xFFD7C2E8.toInt(),0xFF352044.toInt()),
EditorTheme(62,"Acara Lainnya",0xFFB94C32.toInt(),0xFFFFEEE8.toInt(),0xFFF3C2B5.toInt(),0xFF4B2119.toInt()),
EditorTheme(63,"Acara Lainnya",0xFF315A83.toInt(),0xFFEAF1F8.toInt(),0xFFC4D6E9.toInt(),0xFF20364D.toInt()),
EditorTheme(71,"Latar Belakang",0xFF477B9B.toInt(),0xFFEAF4FA.toInt(),0xFFC6DFEC.toInt(),0xFF203B4A.toInt()),
EditorTheme(72,"Latar Belakang",0xFF557A58.toInt(),0xFFEDF5EC.toInt(),0xFFC9DEC8.toInt(),0xFF243D26.toInt()),
EditorTheme(73,"Latar Belakang",0xFF826D58.toInt(),0xFFF5EEE6.toInt(),0xFFE2D1BE.toInt(),0xFF433426.toInt())
)
private val editorThemeCategories = listOf("Colors", "Images", "Ramadan", "Acara Lainnya", "Latar Belakang", "Arsitektur", "Seni", "Alam", "Kertas")

private fun restoreBodyField(text: String, encodedSpans: String): TextFieldValue {
    val builder = AnnotatedString.Builder(text)
    runCatching {
        val spans = org.json.JSONArray(encodedSpans)
        for (i in 0 until spans.length()) {
            val item = spans.getJSONObject(i)
            val start = item.optInt("start", -1)
            val end = item.optInt("end", -1)
            if (start < 0 || end <= start || end > text.length) continue
            val style = SpanStyle(
                fontWeight = if (item.optBoolean("bold")) FontWeight.Bold else FontWeight.Normal,
                fontStyle = if (item.optBoolean("italic")) FontStyle.Italic else FontStyle.Normal,
                textDecoration = when {
                    item.optBoolean("underline") && item.optBoolean("strikethrough") -> TextDecoration.combine(listOf(TextDecoration.Underline, TextDecoration.LineThrough))
                    item.optBoolean("underline") -> TextDecoration.Underline
                    item.optBoolean("strikethrough") -> TextDecoration.LineThrough
                    else -> TextDecoration.None
                },
                color = if (item.optInt("color", 0) != 0) Color(item.optInt("color")) else Color.Unspecified,
                background = if (item.optInt("highlight", 0) != 0) Color(item.optInt("highlight")) else Color.Transparent,
                fontSize = if (item.has("fontSize")) item.optDouble("fontSize").toFloat().sp else TextUnit.Unspecified
            )
            builder.addStyle(style, start, end)
        }
    }
    return TextFieldValue(builder.toAnnotatedString())
}

private fun encodeBodySpans(value: TextFieldValue): String {
    val output = org.json.JSONArray()
    value.annotatedString.spanStyles.forEach { range ->
        val style = range.item
        val bold = style.fontWeight == FontWeight.Bold
        val italic = style.fontStyle == FontStyle.Italic
        val underline = style.textDecoration?.contains(TextDecoration.Underline) == true
        val strikethrough = style.textDecoration?.contains(TextDecoration.LineThrough) == true
        val highlight = if (style.background != Color.Unspecified && style.background != Color.Transparent) style.background.toArgb() else 0
        val color = if (style.color != Color.Unspecified && style.color != Color.Black) style.color.toArgb() else 0
        val fontSize = if (style.fontSize != TextUnit.Unspecified) style.fontSize.value else 0f
        if (bold || italic || underline || strikethrough || highlight != 0 || color != 0 || fontSize > 0f) {
            output.put(org.json.JSONObject().apply {
                put("start", range.start); put("end", range.end)
                put("bold", bold); put("italic", italic); put("underline", underline); put("strikethrough", strikethrough)
                put("highlight", highlight); put("color", color); if (fontSize > 0f) put("fontSize", fontSize)
            })
        }
    }
    return output.toString()
}


private val coreTranslations = listOf(
    mapOf("Notes" to "Notes", "Checklist" to "Checklist", "Themes" to "Themes", "Settings" to "Settings", "Your notes" to "Your notes", "Your checklists" to "Your checklists", "Choose your style" to "Choose your style", "Language" to "Language", "Current language" to "Current language", "Choose language" to "Choose language", "Appearance" to "Appearance", "Change theme" to "Change theme", "Your data" to "Your data", "About Flex Note" to "About Flex Note", "Close" to "Close"),
    mapOf("Notes" to "Catatan", "Checklist" to "Daftar cek", "Themes" to "Tema", "Settings" to "Pengaturan", "Your notes" to "Catatan Anda", "Your checklists" to "Daftar cek Anda", "Choose your style" to "Pilih gaya Anda", "Language" to "Bahasa", "Current language" to "Bahasa saat ini", "Choose language" to "Pilih bahasa", "Appearance" to "Tampilan", "Change theme" to "Ubah tema", "Your data" to "Data Anda", "About Flex Note" to "Tentang Flex Note", "Close" to "Tutup"),
    mapOf("Notes" to "Notas", "Checklist" to "Lista", "Themes" to "Temas", "Settings" to "Ajustes", "Your notes" to "Tus notas", "Your checklists" to "Tus listas", "Choose your style" to "Elige tu estilo", "Language" to "Idioma", "Current language" to "Idioma actual", "Choose language" to "Elegir idioma", "Appearance" to "Apariencia", "Change theme" to "Cambiar tema", "Your data" to "Tus datos", "About Flex Note" to "Acerca de Flex Note", "Close" to "Cerrar"),
    mapOf("Notes" to "Notes", "Checklist" to "Liste", "Themes" to "Thèmes", "Settings" to "Paramètres", "Your notes" to "Vos notes", "Your checklists" to "Vos listes", "Choose your style" to "Choisissez votre style", "Language" to "Langue", "Current language" to "Langue actuelle", "Choose language" to "Choisir la langue", "Appearance" to "Apparence", "Change theme" to "Changer le thème", "Your data" to "Vos données", "About Flex Note" to "À propos de Flex Note", "Close" to "Fermer"),
    mapOf("Notes" to "Notizen", "Checklist" to "Checkliste", "Themes" to "Designs", "Settings" to "Einstellungen", "Your notes" to "Deine Notizen", "Your checklists" to "Deine Checklisten", "Choose your style" to "Wähle deinen Stil", "Language" to "Sprache", "Current language" to "Aktuelle Sprache", "Choose language" to "Sprache wählen", "Appearance" to "Darstellung", "Change theme" to "Design ändern", "Your data" to "Deine Daten", "About Flex Note" to "Über Flex Note", "Close" to "Schließen"),
    mapOf("Notes" to "Notas", "Checklist" to "Lista", "Themes" to "Temas", "Settings" to "Configurações", "Your notes" to "Suas notas", "Your checklists" to "Suas listas", "Choose your style" to "Escolha seu estilo", "Language" to "Idioma", "Current language" to "Idioma atual", "Choose language" to "Escolher idioma", "Appearance" to "Aparência", "Change theme" to "Mudar tema", "Your data" to "Seus dados", "About Flex Note" to "Sobre o Flex Note", "Close" to "Fechar"),
    mapOf("Notes" to "Note", "Checklist" to "Elenco", "Themes" to "Temi", "Settings" to "Impostazioni", "Your notes" to "Le tue note", "Your checklists" to "I tuoi elenchi", "Choose your style" to "Scegli il tuo stile", "Language" to "Lingua", "Current language" to "Lingua attuale", "Choose language" to "Scegli lingua", "Appearance" to "Aspetto", "Change theme" to "Cambia tema", "Your data" to "I tuoi dati", "About Flex Note" to "Informazioni su Flex Note", "Close" to "Chiudi"),
    mapOf("Notes" to "ノート", "Checklist" to "チェックリスト", "Themes" to "テーマ", "Settings" to "設定", "Your notes" to "あなたのノート", "Your checklists" to "あなたのチェックリスト", "Choose your style" to "スタイルを選択", "Language" to "言語", "Current language" to "現在の言語", "Choose language" to "言語を選択", "Appearance" to "外観", "Change theme" to "テーマを変更", "Your data" to "あなたのデータ", "About Flex Note" to "Flex Noteについて", "Close" to "閉じる"),
    mapOf("Notes" to "메모", "Checklist" to "체크리스트", "Themes" to "테마", "Settings" to "설정", "Your notes" to "내 메모", "Your checklists" to "내 체크리스트", "Choose your style" to "스타일 선택", "Language" to "언어", "Current language" to "현재 언어", "Choose language" to "언어 선택", "Appearance" to "모양", "Change theme" to "테마 변경", "Your data" to "내 데이터", "About Flex Note" to "Flex Note 정보", "Close" to "닫기"),
    mapOf("Notes" to "笔记", "Checklist" to "清单", "Themes" to "主题", "Settings" to "设置", "Your notes" to "你的笔记", "Your checklists" to "你的清单", "Choose your style" to "选择风格", "Language" to "语言", "Current language" to "当前语言", "Choose language" to "选择语言", "Appearance" to "外观", "Change theme" to "更改主题", "Your data" to "你的数据", "About Flex Note" to "关于 Flex Note", "Close" to "关闭"),
    mapOf("Notes" to "ملاحظات", "Checklist" to "قائمة", "Themes" to "السمات", "Settings" to "الإعدادات", "Your notes" to "ملاحظاتك", "Your checklists" to "قوائمك", "Choose your style" to "اختر نمطك", "Language" to "اللغة", "Current language" to "اللغة الحالية", "Choose language" to "اختر اللغة", "Appearance" to "المظهر", "Change theme" to "تغيير السمة", "Your data" to "بياناتك", "About Flex Note" to "حول Flex Note", "Close" to "إغلاق"),
    mapOf("Notes" to "नोट्स", "Checklist" to "जाँच सूची", "Themes" to "थीम", "Settings" to "सेटिंग्स", "Your notes" to "आपके नोट्स", "Your checklists" to "आपकी जाँच सूचियाँ", "Choose your style" to "अपनी शैली चुनें", "Language" to "भाषा", "Current language" to "वर्तमान भाषा", "Choose language" to "भाषा चुनें", "Appearance" to "दिखावट", "Change theme" to "थीम बदलें", "Your data" to "आपका डेटा", "About Flex Note" to "Flex Note के बारे में", "Close" to "बंद करें"),
    mapOf("Notes" to "Notlar", "Checklist" to "Kontrol listesi", "Themes" to "Temalar", "Settings" to "Ayarlar", "Your notes" to "Notların", "Your checklists" to "Listelerin", "Choose your style" to "Stilini seç", "Language" to "Dil", "Current language" to "Geçerli dil", "Choose language" to "Dil seç", "Appearance" to "Görünüm", "Change theme" to "Temayı değiştir", "Your data" to "Verilerin", "About Flex Note" to "Flex Note hakkında", "Close" to "Kapat"),
    mapOf("Notes" to "Заметки", "Checklist" to "Список", "Themes" to "Темы", "Settings" to "Настройки", "Your notes" to "Ваши заметки", "Your checklists" to "Ваши списки", "Choose your style" to "Выберите стиль", "Language" to "Язык", "Current language" to "Текущий язык", "Choose language" to "Выбрать язык", "Appearance" to "Внешний вид", "Change theme" to "Изменить тему", "Your data" to "Ваши данные", "About Flex Note" to "О Flex Note", "Close" to "Закрыть"),
    mapOf("Notes" to "Notities", "Checklist" to "Checklist", "Themes" to "Thema's", "Settings" to "Instellingen", "Your notes" to "Jouw notities", "Your checklists" to "Jouw checklists", "Choose your style" to "Kies je stijl", "Language" to "Taal", "Current language" to "Huidige taal", "Choose language" to "Kies taal", "Appearance" to "Uiterlijk", "Change theme" to "Thema wijzigen", "Your data" to "Jouw gegevens", "About Flex Note" to "Over Flex Note", "Close" to "Sluiten"),
    mapOf("Notes" to "บันทึก", "Checklist" to "รายการตรวจสอบ", "Themes" to "ธีม", "Settings" to "การตั้งค่า", "Your notes" to "บันทึกของคุณ", "Your checklists" to "รายการของคุณ", "Choose your style" to "เลือกสไตล์", "Language" to "ภาษา", "Current language" to "ภาษาปัจจุบัน", "Choose language" to "เลือกภาษา", "Appearance" to "รูปลักษณ์", "Change theme" to "เปลี่ยนธีม", "Your data" to "ข้อมูลของคุณ", "About Flex Note" to "เกี่ยวกับ Flex Note", "Close" to "ปิด"),
    mapOf("Notes" to "Ghi chú", "Checklist" to "Danh sách", "Themes" to "Chủ đề", "Settings" to "Cài đặt", "Your notes" to "Ghi chú của bạn", "Your checklists" to "Danh sách của bạn", "Choose your style" to "Chọn phong cách", "Language" to "Ngôn ngữ", "Current language" to "Ngôn ngữ hiện tại", "Choose language" to "Chọn ngôn ngữ", "Appearance" to "Giao diện", "Change theme" to "Đổi chủ đề", "Your data" to "Dữ liệu của bạn", "About Flex Note" to "Giới thiệu Flex Note", "Close" to "Đóng"),
    mapOf("Notes" to "নোট", "Checklist" to "তালিকা", "Themes" to "থিম", "Settings" to "সেটিংস", "Your notes" to "আপনার নোট", "Your checklists" to "আপনার তালিকা", "Choose your style" to "স্টাইল বেছে নিন", "Language" to "ভাষা", "Current language" to "বর্তমান ভাষা", "Choose language" to "ভাষা বেছে নিন", "Appearance" to "চেহারা", "Change theme" to "থিম পরিবর্তন", "Your data" to "আপনার ডেটা", "About Flex Note" to "Flex Note সম্পর্কে", "Close" to "বন্ধ"),
    mapOf("Notes" to "نوٹس", "Checklist" to "فہرست", "Themes" to "تھیمز", "Settings" to "ترتیبات", "Your notes" to "آپ کے نوٹس", "Your checklists" to "آپ کی فہرستیں", "Choose your style" to "اپنا انداز منتخب کریں", "Language" to "زبان", "Current language" to "موجودہ زبان", "Choose language" to "زبان منتخب کریں", "Appearance" to "ظاہری شکل", "Change theme" to "تھیم تبدیل کریں", "Your data" to "آپ کا ڈیٹا", "About Flex Note" to "Flex Note کے بارے میں", "Close" to "بند کریں"),
    mapOf("Notes" to "Notatki", "Checklist" to "Lista", "Themes" to "Motywy", "Settings" to "Ustawienia", "Your notes" to "Twoje notatki", "Your checklists" to "Twoje listy", "Choose your style" to "Wybierz styl", "Language" to "Język", "Current language" to "Obecny język", "Choose language" to "Wybierz język", "Appearance" to "Wygląd", "Change theme" to "Zmień motyw", "Your data" to "Twoje dane", "About Flex Note" to "O Flex Note", "Close" to "Zamknij")
)

private val screenKeys = listOf(
    "Archive", "Search notes", "Search checklists", "Share", "Unpin", "Pin",
    "Restore", "No archived notes.", "No notes yet. Tap + to create your first note.",
    "No matching notes found.", "No checklists yet. Tap + to create one.",
    "No matching checklists found.", "Choose a theme", "Selected ✓", "Choose",
    "Complete all", "Uncheck all", "Clear completed", "Edit", "Save", "Cancel",
    "New note",
    "Edit note",
    "New checklist",
    "Edit checklist",
    "Title",
    "Category (e.g. Work, Personal, Ideas)",
    "Write a note…",
    "Items (one per line)",
    "Delete note?",
    "This note will be permanently deleted.",
    "Delete checklist?",
    "This checklist will be permanently deleted.",
    "Delete",
    "Note",
    "AI Voice Note",
    "Recent / pinned",
    "All",
    "Untitled note",
    "Untitled checklist",
    "completed",
    "Current theme",
    "Open navigation menu",
    "Create",
    "Close create menu",
    "characters",
    "words",
    "Category",
    "A simple space for notes, ideas, and checklists.",
    "Notes and checklists are stored locally on this device. They remain available when you reopen the app.",
    "Organize everyday thoughts with notes, archives, and checklists."
)

private val screenTranslations = listOf(
    listOf("Archive", "Search notes", "Search checklists", "Share", "Unpin", "Pin", "Restore", "No archived notes.", "No notes yet. Tap + to create your first note.", "No matching notes found.", "No checklists yet. Tap + to create one.", "No matching checklists found.", "Choose a theme", "Selected ✓", "Choose", "Complete all", "Uncheck all", "Clear completed", "Edit", "Save", "Cancel"),
    listOf("Arsip", "Cari catatan", "Cari daftar cek", "Bagikan", "Lepas pin", "Sematkan", "Pulihkan", "Tidak ada catatan arsip.", "Belum ada catatan. Ketuk + untuk membuat catatan pertama.", "Catatan tidak ditemukan.", "Belum ada daftar cek. Ketuk + untuk membuatnya.", "Daftar cek tidak ditemukan.", "Pilih tema", "Dipilih ✓", "Pilih", "Selesaikan semua", "Batalkan semua centang", "Hapus yang selesai", "Edit", "Simpan", "Batal"),
    listOf("Archivo", "Buscar notas", "Buscar listas", "Compartir", "Desfijar", "Fijar", "Restaurar", "No hay notas archivadas.", "Aún no hay notas. Pulsa + para crear la primera.", "No se encontraron notas.", "Aún no hay listas. Pulsa + para crear una.", "No se encontraron listas.", "Elige un tema", "Seleccionado ✓", "Elegir", "Completar todo", "Desmarcar todo", "Borrar completados", "Editar", "Guardar", "Cancelar"),
    listOf("Archive", "Rechercher des notes", "Rechercher des listes", "Partager", "Désépingler", "Épingler", "Restaurer", "Aucune note archivée.", "Aucune note. Appuyez sur + pour en créer une.", "Aucune note trouvée.", "Aucune liste. Appuyez sur + pour en créer une.", "Aucune liste trouvée.", "Choisir un thème", "Sélectionné ✓", "Choisir", "Tout terminer", "Tout décocher", "Effacer les éléments terminés", "Modifier", "Enregistrer", "Annuler"),
    listOf("Archiv", "Notizen suchen", "Checklisten suchen", "Teilen", "Lösen", "Anheften", "Wiederherstellen", "Keine archivierten Notizen.", "Noch keine Notizen. Tippe auf +, um eine zu erstellen.", "Keine passenden Notizen gefunden.", "Noch keine Checklisten. Tippe auf +, um eine zu erstellen.", "Keine passenden Checklisten gefunden.", "Design wählen", "Ausgewählt ✓", "Wählen", "Alle erledigen", "Alle abwählen", "Erledigte löschen", "Bearbeiten", "Speichern", "Abbrechen"),
    listOf("Arquivo", "Buscar notas", "Buscar listas", "Compartilhar", "Desafixar", "Fixar", "Restaurar", "Nenhuma nota arquivada.", "Ainda não há notas. Toque em + para criar a primeira.", "Nenhuma nota encontrada.", "Ainda não há listas. Toque em + para criar uma.", "Nenhuma lista encontrada.", "Escolher tema", "Selecionado ✓", "Escolher", "Concluir tudo", "Desmarcar tudo", "Limpar concluídos", "Editar", "Salvar", "Cancelar"),
    listOf("Archivio", "Cerca note", "Cerca elenchi", "Condividi", "Rimuovi pin", "Fissa", "Ripristina", "Nessuna nota archiviata.", "Ancora nessuna nota. Tocca + per crearne una.", "Nessuna nota trovata.", "Ancora nessun elenco. Tocca + per crearne uno.", "Nessun elenco trovato.", "Scegli un tema", "Selezionato ✓", "Scegli", "Completa tutto", "Deseleziona tutto", "Cancella completati", "Modifica", "Salva", "Annulla"),
    listOf("アーカイブ", "ノートを検索", "チェックリストを検索", "共有", "ピン解除", "ピン留め", "復元", "アーカイブしたノートはありません。", "ノートはまだありません。+ をタップして作成します。", "一致するノートがありません。", "チェックリストはまだありません。+ をタップして作成します。", "一致するリストがありません。", "テーマを選択", "選択済み ✓", "選択", "すべて完了", "すべて解除", "完了項目を削除", "編集", "保存", "キャンセル"),
    listOf("보관함", "메모 검색", "체크리스트 검색", "공유", "고정 해제", "고정", "복원", "보관된 메모가 없습니다.", "아직 메모가 없습니다. +를 눌러 만드세요.", "일치하는 메모가 없습니다.", "체크리스트가 없습니다. +를 눌러 만드세요.", "일치하는 목록이 없습니다.", "테마 선택", "선택됨 ✓", "선택", "모두 완료", "모두 선택 해제", "완료 항목 지우기", "편집", "저장", "취소"),
    listOf("归档", "搜索笔记", "搜索清单", "分享", "取消置顶", "置顶", "恢复", "没有已归档的笔记。", "还没有笔记。点击 + 创建第一条笔记。", "没有找到匹配的笔记。", "还没有清单。点击 + 创建一个。", "没有找到匹配的清单。", "选择主题", "已选择 ✓", "选择", "全部完成", "全部取消勾选", "清除已完成项", "编辑", "保存", "取消"),
    listOf("الأرشيف", "ابحث في الملاحظات", "ابحث في القوائم", "مشاركة", "إلغاء التثبيت", "تثبيت", "استعادة", "لا توجد ملاحظات مؤرشفة.", "لا توجد ملاحظات بعد. اضغط + لإنشاء أول ملاحظة.", "لم يتم العثور على ملاحظات.", "لا توجد قوائم بعد. اضغط + لإنشاء قائمة.", "لم يتم العثور على قوائم.", "اختر سمة", "تم الاختيار ✓", "اختيار", "إكمال الكل", "إلغاء تحديد الكل", "مسح المكتمل", "تعديل", "حفظ", "إلغاء"),
    listOf("संग्रह", "नोट खोजें", "सूचियाँ खोजें", "साझा करें", "पिन हटाएँ", "पिन करें", "पुनर्स्थापित करें", "कोई संग्रहीत नोट नहीं।", "अभी कोई नोट नहीं। पहला नोट बनाने के लिए + दबाएँ।", "कोई मेल खाता नोट नहीं मिला।", "अभी कोई सूची नहीं। सूची बनाने के लिए + दबाएँ।", "कोई मेल खाती सूची नहीं मिली।", "थीम चुनें", "चयनित ✓", "चुनें", "सभी पूरे करें", "सभी का चयन हटाएँ", "पूरे किए हटाएँ", "संपादित करें", "सहेजें", "रद्द करें"),
    listOf("Arşiv", "Notları ara", "Listeleri ara", "Paylaş", "Sabitlemeyi kaldır", "Sabitle", "Geri yükle", "Arşivlenmiş not yok.", "Henüz not yok. İlk notu oluşturmak için + simgesine dokun.", "Eşleşen not bulunamadı.", "Henüz liste yok. Oluşturmak için + simgesine dokun.", "Eşleşen liste bulunamadı.", "Tema seç", "Seçildi ✓", "Seç", "Tümünü tamamla", "Tüm işaretleri kaldır", "Tamamlananları temizle", "Düzenle", "Kaydet", "İptal"),
    listOf("Архив", "Поиск заметок", "Поиск списков", "Поделиться", "Открепить", "Закрепить", "Восстановить", "Нет архивных заметок.", "Заметок пока нет. Нажмите +, чтобы создать первую.", "Подходящие заметки не найдены.", "Списков пока нет. Нажмите +, чтобы создать.", "Подходящие списки не найдены.", "Выберите тему", "Выбрано ✓", "Выбрать", "Отметить всё", "Снять все отметки", "Очистить выполненное", "Изменить", "Сохранить", "Отмена"),
    listOf("Archief", "Notities zoeken", "Checklists zoeken", "Delen", "Losmaken", "Vastmaken", "Herstellen", "Geen gearchiveerde notities.", "Nog geen notities. Tik op + om er een te maken.", "Geen notities gevonden.", "Nog geen checklists. Tik op + om er een te maken.", "Geen checklists gevonden.", "Kies een thema", "Geselecteerd ✓", "Kiezen", "Alles voltooien", "Alles uitvinken", "Voltooide wissen", "Bewerken", "Opslaan", "Annuleren"),
    listOf("คลังเก็บ", "ค้นหาบันทึก", "ค้นหารายการ", "แชร์", "เลิกปักหมุด", "ปักหมุด", "กู้คืน", "ไม่มีบันทึกที่เก็บไว้", "ยังไม่มีบันทึก แตะ + เพื่อสร้างรายการแรก", "ไม่พบบันทึกที่ตรงกัน", "ยังไม่มีรายการ แตะ + เพื่อสร้าง", "ไม่พบรายการที่ตรงกัน", "เลือกธีม", "เลือกแล้ว ✓", "เลือก", "ทำทั้งหมดให้เสร็จ", "ยกเลิกทั้งหมด", "ล้างรายการที่เสร็จแล้ว", "แก้ไข", "บันทึก", "ยกเลิก"),
    listOf("Lưu trữ", "Tìm ghi chú", "Tìm danh sách", "Chia sẻ", "Bỏ ghim", "Ghim", "Khôi phục", "Không có ghi chú lưu trữ.", "Chưa có ghi chú. Nhấn + để tạo ghi chú đầu tiên.", "Không tìm thấy ghi chú phù hợp.", "Chưa có danh sách. Nhấn + để tạo.", "Không tìm thấy danh sách phù hợp.", "Chọn chủ đề", "Đã chọn ✓", "Chọn", "Hoàn thành tất cả", "Bỏ chọn tất cả", "Xóa mục đã hoàn thành", "Sửa", "Lưu", "Hủy"),
    listOf("আর্কাইভ", "নোট খুঁজুন", "তালিকা খুঁজুন", "শেয়ার", "পিন সরান", "পিন করুন", "পুনরুদ্ধার", "কোনো আর্কাইভ করা নোট নেই।", "এখনও কোনো নোট নেই। প্রথমটি তৈরি করতে + চাপুন।", "মিল থাকা নোট পাওয়া যায়নি।", "এখনও কোনো তালিকা নেই। তৈরি করতে + চাপুন।", "মিল থাকা তালিকা পাওয়া যায়নি।", "থিম বেছে নিন", "নির্বাচিত ✓", "বেছে নিন", "সব সম্পূর্ণ করুন", "সব আনচেক করুন", "সম্পূর্ণগুলো মুছুন", "সম্পাদনা", "সংরক্ষণ", "বাতিল"),
    listOf("آرکائیو", "نوٹس تلاش کریں", "فہرستیں تلاش کریں", "شیئر کریں", "پن ہٹائیں", "پن کریں", "بحال کریں", "کوئی محفوظ شدہ نوٹس نہیں۔", "ابھی کوئی نوٹس نہیں۔ پہلا نوٹ بنانے کے لیے + دبائیں۔", "مماثل نوٹس نہیں ملے۔", "ابھی کوئی فہرست نہیں۔ بنانے کے لیے + دبائیں۔", "مماثل فہرستیں نہیں ملیں۔", "تھیم منتخب کریں", "منتخب ✓", "منتخب کریں", "سب مکمل کریں", "سب کے نشان ہٹائیں", "مکمل شدہ صاف کریں", "ترمیم", "محفوظ کریں", "منسوخ"),
    listOf("Archiwum", "Szukaj notatek", "Szukaj list", "Udostępnij", "Odepnij", "Przypnij", "Przywróć", "Brak zarchiwizowanych notatek.", "Brak notatek. Naciśnij +, aby utworzyć pierwszą.", "Nie znaleziono pasujących notatek.", "Brak list. Naciśnij +, aby utworzyć listę.", "Nie znaleziono pasujących list.", "Wybierz motyw", "Wybrano ✓", "Wybierz", "Zaznacz wszystko", "Odznacz wszystko", "Wyczyść ukończone", "Edytuj", "Zapisz", "Anuluj"),
    listOf("New note", "Edit note", "New checklist", "Edit checklist", "Title", "Category (e.g. Work, Personal, Ideas)", "Write a note…", "Items (one per line)", "Delete note?", "This note will be permanently deleted.", "Delete checklist?", "This checklist will be permanently deleted.", "Delete", "Note", "AI Voice Note", "Recent / pinned", "All", "Untitled note", "Untitled checklist", "completed", "Current theme", "Open navigation menu", "Create", "Close create menu", "characters", "words"),
    listOf("Catatan baru", "Edit catatan", "Checklist baru", "Edit checklist", "Judul", "Kategori (mis. Kerja, Pribadi, Ide)", "Tulis catatan…", "Item (satu per baris)", "Hapus catatan?", "Catatan ini akan dihapus permanen.", "Hapus checklist?", "Checklist ini akan dihapus permanen.", "Hapus", "Catatan", "Catatan Suara AI", "Terbaru / disematkan", "Semua", "Catatan tanpa judul", "Checklist tanpa judul", "selesai", "Tema saat ini", "Buka menu navigasi", "Buat", "Tutup menu buat", "karakter", "kata"),
    listOf("Nueva nota", "Editar nota", "Nueva lista", "Editar lista", "Título", "Categoría (p. ej., Trabajo, Personal, Ideas)", "Escribe una nota…", "Elementos (uno por línea)", "¿Eliminar nota?", "Esta nota se eliminará permanentemente.", "¿Eliminar lista?", "Esta lista se eliminará permanentemente.", "Eliminar", "Nota", "Nota de voz IA", "Recientes / fijadas", "Todas", "Nota sin título", "Lista sin título", "completado", "Tema actual", "Abrir menú de navegación", "Crear", "Cerrar menú de creación", "caracteres", "palabras"),
    listOf("Nouvelle note", "Modifier la note", "Nouvelle liste", "Modifier la liste", "Titre", "Catégorie (ex. Travail, Personnel, Idées)", "Écrire une note…", "Éléments (un par ligne)", "Supprimer la note ?", "Cette note sera définitivement supprimée.", "Supprimer la liste ?", "Cette liste sera définitivement supprimée.", "Supprimer", "Note", "Note vocale IA", "Récentes / épinglées", "Toutes", "Note sans titre", "Liste sans titre", "terminé", "Thème actuel", "Ouvrir le menu", "Créer", "Fermer le menu de création", "caractères", "mots"),
    listOf("Neue Notiz", "Notiz bearbeiten", "Neue Checkliste", "Checkliste bearbeiten", "Titel", "Kategorie (z. B. Arbeit, Privat, Ideen)", "Notiz schreiben…", "Einträge (eine pro Zeile)", "Notiz löschen?", "Diese Notiz wird dauerhaft gelöscht.", "Checkliste löschen?", "Diese Checkliste wird dauerhaft gelöscht.", "Löschen", "Notiz", "KI-Sprachnotiz", "Neueste / angeheftet", "Alle", "Unbenannte Notiz", "Unbenannte Checkliste", "erledigt", "Aktuelles Design", "Navigationsmenü öffnen", "Erstellen", "Erstellungsmenü schließen", "Zeichen", "Wörter"),
    listOf("Nova nota", "Editar nota", "Nova lista", "Editar lista", "Título", "Categoria (ex.: Trabalho, Pessoal, Ideias)", "Escreva uma nota…", "Itens (um por linha)", "Excluir nota?", "Esta nota será excluída permanentemente.", "Excluir lista?", "Esta lista será excluída permanentemente.", "Excluir", "Nota", "Nota de voz IA", "Recentes / fixadas", "Todas", "Nota sem título", "Lista sem título", "concluído", "Tema atual", "Abrir menu de navegação", "Criar", "Fechar menu de criação", "caracteres", "palavras"),
    listOf("Nuova nota", "Modifica nota", "Nuova lista", "Modifica elenco", "Titolo", "Categoria (es. Lavoro, Personale, Idee)", "Scrivi una nota…", "Elementi (uno per riga)", "Eliminare la nota?", "La nota verrà eliminata definitivamente.", "Eliminare l'elenco?", "L'elenco verrà eliminato definitivamente.", "Elimina", "Nota", "Nota vocale IA", "Recenti / fissate", "Tutte", "Nota senza titolo", "Elenco senza titolo", "completato", "Tema attuale", "Apri menu di navigazione", "Crea", "Chiudi menu di creazione", "caratteri", "parole"),
    listOf("新しいノート", "ノートを編集", "新しいリスト", "リストを編集", "タイトル", "カテゴリ（仕事、個人、アイデアなど）", "ノートを書く…", "項目（1行に1つ）", "ノートを削除しますか？", "このノートは完全に削除されます。", "リストを削除しますか？", "このリストは完全に削除されます。", "削除", "ノート", "AI音声ノート", "新しい順 / ピン留め", "すべて", "無題のノート", "無題のリスト", "完了", "現在のテーマ", "ナビゲーションメニューを開く", "作成", "作成メニューを閉じる", "文字", "単語"),
    listOf("새 메모", "메모 수정", "새 체크리스트", "체크리스트 수정", "제목", "카테고리 (예: 업무, 개인, 아이디어)", "메모 작성…", "항목 (한 줄에 하나)", "메모를 삭제할까요?", "이 메모는 영구적으로 삭제됩니다.", "체크리스트를 삭제할까요?", "이 체크리스트는 영구적으로 삭제됩니다.", "삭제", "메모", "AI 음성 메모", "최신 / 고정", "전체", "제목 없는 메모", "제목 없는 체크리스트", "완료", "현재 테마", "탐색 메뉴 열기", "만들기", "만들기 메뉴 닫기", "문자", "단어"),
    listOf("新建笔记", "编辑笔记", "新建清单", "编辑清单", "标题", "类别（例如工作、个人、想法）", "写一条笔记…", "项目（每行一个）", "删除笔记？", "此笔记将被永久删除。", "删除清单？", "此清单将被永久删除。", "删除", "笔记", "AI语音笔记", "最近 / 置顶", "全部", "无标题笔记", "无标题清单", "已完成", "当前主题", "打开导航菜单", "创建", "关闭创建菜单", "字符", "字"),
    listOf("ملاحظة جديدة", "تعديل الملاحظة", "قائمة جديدة", "تعديل القائمة", "العنوان", "الفئة (مثل العمل، شخصي، أفكار)", "اكتب ملاحظة…", "العناصر (عنصر في كل سطر)", "حذف الملاحظة؟", "سيتم حذف هذه الملاحظة نهائيًا.", "حذف القائمة؟", "سيتم حذف هذه القائمة نهائيًا.", "حذف", "ملاحظة", "ملاحظة صوتية بالذكاء الاصطناعي", "الأحدث / المثبتة", "الكل", "ملاحظة بلا عنوان", "قائمة بلا عنوان", "مكتمل", "السمة الحالية", "فتح قائمة التنقل", "إنشاء", "إغلاق قائمة الإنشاء", "أحرف", "كلمات"),
    listOf("नया नोट", "नोट संपादित करें", "नई सूची", "सूची संपादित करें", "शीर्षक", "श्रेणी (जैसे काम, निजी, विचार)", "नोट लिखें…", "आइटम (प्रति पंक्ति एक)", "नोट हटाएँ?", "यह नोट स्थायी रूप से हट जाएगा।", "सूची हटाएँ?", "यह सूची स्थायी रूप से हट जाएगी।", "हटाएँ", "नोट", "AI वॉइस नोट", "नवीनतम / पिन किए गए", "सभी", "बिना शीर्षक का नोट", "बिना शीर्षक की सूची", "पूर्ण", "वर्तमान थीम", "नेविगेशन मेनू खोलें", "बनाएँ", "बनाने का मेनू बंद करें", "अक्षर", "शब्द"),
    listOf("Yeni not", "Notu düzenle", "Yeni liste", "Listeyi düzenle", "Başlık", "Kategori (örn. İş, Kişisel, Fikirler)", "Not yaz…", "Öğeler (her satıra bir tane)", "Not silinsin mi?", "Bu not kalıcı olarak silinecek.", "Liste silinsin mi?", "Bu liste kalıcı olarak silinecek.", "Sil", "Not", "Yapay zekâ sesli notu", "En yeni / sabitlenen", "Tümü", "Başlıksız not", "Başlıksız liste", "tamamlandı", "Geçerli tema", "Gezinme menüsünü aç", "Oluştur", "Oluşturma menüsünü kapat", "karakter", "kelime"),
    listOf("Новая заметка", "Изменить заметку", "Новый список", "Изменить список", "Название", "Категория (например, работа, личное, идеи)", "Напишите заметку…", "Элементы (по одному в строке)", "Удалить заметку?", "Эта заметка будет удалена навсегда.", "Удалить список?", "Этот список будет удалён навсегда.", "Удалить", "Заметка", "Голосовая заметка ИИ", "Сначала новые / закреплённые", "Все", "Без названия", "Список без названия", "выполнено", "Текущая тема", "Открыть меню навигации", "Создать", "Закрыть меню создания", "символов", "слов"),
    listOf("Nieuwe notitie", "Notitie bewerken", "Nieuwe checklist", "Checklist bewerken", "Titel", "Categorie (bijv. Werk, Privé, Ideeën)", "Schrijf een notitie…", "Items (één per regel)", "Notitie verwijderen?", "Deze notitie wordt permanent verwijderd.", "Checklist verwijderen?", "Deze checklist wordt permanent verwijderd.", "Verwijderen", "Notitie", "AI-spraaknotitie", "Recent / vastgezet", "Alle", "Naamloze notitie", "Naamloze checklist", "voltooid", "Huidig thema", "Navigatiemenu openen", "Maken", "Maakmenu sluiten", "tekens", "woorden"),
    listOf("บันทึกใหม่", "แก้ไขบันทึก", "รายการใหม่", "แก้ไขรายการ", "ชื่อเรื่อง", "หมวดหมู่ (เช่น งาน ส่วนตัว ไอเดีย)", "เขียนบันทึก…", "รายการ (หนึ่งรายการต่อบรรทัด)", "ลบบันทึกหรือไม่?", "บันทึกนี้จะถูกลบอย่างถาวร", "ลบรายการหรือไม่?", "รายการนี้จะถูกลบอย่างถาวร", "ลบ", "บันทึก", "บันทึกเสียง AI", "ล่าสุด / ปักหมุด", "ทั้งหมด", "บันทึกไม่มีชื่อ", "รายการไม่มีชื่อ", "เสร็จแล้ว", "ธีมปัจจุบัน", "เปิดเมนูนำทาง", "สร้าง", "ปิดเมนูสร้าง", "ตัวอักษร", "คำ"),
    listOf("Ghi chú mới", "Sửa ghi chú", "Danh sách mới", "Sửa danh sách", "Tiêu đề", "Danh mục (ví dụ: Công việc, Cá nhân, Ý tưởng)", "Viết ghi chú…", "Mục (mỗi dòng một mục)", "Xóa ghi chú?", "Ghi chú này sẽ bị xóa vĩnh viễn.", "Xóa danh sách?", "Danh sách này sẽ bị xóa vĩnh viễn.", "Xóa", "Ghi chú", "Ghi chú thoại AI", "Mới nhất / đã ghim", "Tất cả", "Ghi chú không tiêu đề", "Danh sách không tiêu đề", "đã hoàn thành", "Chủ đề hiện tại", "Mở menu điều hướng", "Tạo", "Đóng menu tạo", "ký tự", "từ"),
    listOf("নতুন নোট", "নোট সম্পাদনা", "নতুন তালিকা", "তালিকা সম্পাদনা", "শিরোনাম", "বিভাগ (যেমন কাজ, ব্যক্তিগত, ধারণা)", "একটি নোট লিখুন…", "আইটেম (প্রতি লাইনে একটি)", "নোট মুছবেন?", "এই নোট স্থায়ীভাবে মুছে যাবে।", "তালিকা মুছবেন?", "এই তালিকা স্থায়ীভাবে মুছে যাবে।", "মুছুন", "নোট", "AI ভয়েস নোট", "সাম্প্রতিক / পিন করা", "সব", "শিরোনামহীন নোট", "শিরোনামহীন তালিকা", "সম্পন্ন", "বর্তমান থিম", "নেভিগেশন মেনু খুলুন", "তৈরি করুন", "তৈরি মেনু বন্ধ করুন", "অক্ষর", "শব্দ"),
    listOf("نیا نوٹ", "نوٹ میں ترمیم", "نئی فہرست", "فہرست میں ترمیم", "عنوان", "زمرہ (مثلاً کام، ذاتی، خیالات)", "نوٹ لکھیں…", "آئٹمز (ہر سطر میں ایک)", "نوٹ حذف کریں؟", "یہ نوٹ مستقل طور پر حذف ہو جائے گا۔", "فہرست حذف کریں؟", "یہ فہرست مستقل طور پر حذف ہو جائے گی۔", "حذف کریں", "نوٹ", "AI صوتی نوٹ", "حالیہ / پن شدہ", "سب", "بلا عنوان نوٹ", "بلا عنوان فہرست", "مکمل", "موجودہ تھیم", "نیویگیشن مینو کھولیں", "بنائیں", "تخلیق مینو بند کریں", "حروف", "الفاظ"),
    listOf("Nowa notatka", "Edytuj notatkę", "Nowa lista", "Edytuj listę", "Tytuł", "Kategoria (np. Praca, Osobiste, Pomysły)", "Napisz notatkę…", "Elementy (po jednym w wierszu)", "Usunąć notatkę?", "Ta notatka zostanie trwale usunięta.", "Usunąć listę?", "Ta lista zostanie trwale usunięta.", "Usuń", "Notatka", "Notatka głosowa AI", "Najnowsze / przypięte", "Wszystkie", "Notatka bez tytułu", "Lista bez tytułu", "ukończono", "Aktualny motyw", "Otwórz menu nawigacji", "Utwórz", "Zamknij menu tworzenia", "znaki", "słowa"),
    listOf("Category", "A simple space for notes, ideas, and checklists.", "Notes and checklists are stored locally on this device. They remain available when you reopen the app.", "Organize everyday thoughts with notes, categories, archives, and checklists."),
    listOf("Kategori", "Tempat sederhana untuk catatan, ide, dan daftar cek.", "Catatan dan daftar cek disimpan secara lokal di perangkat ini dan tersedia saat aplikasi dibuka kembali.", "Atur pemikiran sehari-hari dengan catatan, kategori, arsip, dan daftar cek."),
    listOf("Categoría", "Un espacio sencillo para notas, ideas y listas.", "Las notas y listas se guardan localmente en este dispositivo y estarán disponibles al volver a abrir la aplicación.", "Organiza tus ideas diarias con notas, categorías, archivos y listas."),
    listOf("Catégorie", "Un espace simple pour les notes, idées et listes.", "Les notes et listes sont stockées localement sur cet appareil et restent disponibles à la réouverture de l’application.", "Organisez vos pensées avec des notes, catégories, archives et listes."),
    listOf("Kategorie", "Ein einfacher Ort für Notizen, Ideen und Checklisten.", "Notizen und Checklisten werden lokal auf diesem Gerät gespeichert und sind beim erneuten Öffnen verfügbar.", "Organisiere Gedanken mit Notizen, Kategorien, Archiven und Checklisten."),
    listOf("Categoria", "Um espaço simples para notas, ideias e listas.", "Notas e listas são armazenadas localmente neste dispositivo e ficam disponíveis ao reabrir o app.", "Organize suas ideias com notas, categorias, arquivos e listas."),
    listOf("Categoria", "Uno spazio semplice per note, idee ed elenchi.", "Note ed elenchi sono salvati localmente su questo dispositivo e restano disponibili alla riapertura dell'app.", "Organizza i tuoi pensieri con note, categorie, archivi ed elenchi."),
    listOf("カテゴリ", "ノート、アイデア、チェックリストのためのシンプルな場所。", "ノートとチェックリストはこの端末に保存され、アプリを再度開いても利用できます。", "ノート、カテゴリ、アーカイブ、チェックリストで日々の考えを整理しましょう。"),
    listOf("카테고리", "메모, 아이디어, 체크리스트를 위한 간단한 공간입니다.", "메모와 체크리스트는 이 기기에 저장되며 앱을 다시 열어도 사용할 수 있습니다.", "메모, 카테고리, 보관함, 체크리스트로 생각을 정리하세요."),
    listOf("类别", "用于记录笔记、想法和清单的简洁空间。", "笔记和清单保存在此设备本地，重新打开应用后仍可使用。", "使用笔记、类别、归档和清单整理日常想法。"),
    listOf("الفئة", "مساحة بسيطة للملاحظات والأفكار والقوائم.", "تُحفظ الملاحظات والقوائم على هذا الجهاز وتظل متاحة عند فتح التطبيق مجددًا.", "نظّم أفكارك اليومية باستخدام الملاحظات والفئات والأرشيف والقوائم."),
    listOf("श्रेणी", "नोट्स, विचारों और सूचियों के लिए एक सरल स्थान।", "नोट्स और सूचियाँ इस डिवाइस पर स्थानीय रूप से संग्रहीत रहती हैं और ऐप दोबारा खोलने पर उपलब्ध होती हैं।", "नोट्स, श्रेणियों, संग्रह और सूचियों से अपने विचार व्यवस्थित करें।"),
    listOf("Kategori", "Notlar, fikirler ve listeler için sade bir alan.", "Notlar ve listeler bu cihazda yerel olarak saklanır ve uygulamayı yeniden açtığınızda kullanılabilir.", "Notlar, kategoriler, arşivler ve listelerle günlük düşüncelerinizi düzenleyin."),
    listOf("Категория", "Простое пространство для заметок, идей и списков.", "Заметки и списки хранятся на этом устройстве и доступны при повторном открытии приложения.", "Организуйте мысли с помощью заметок, категорий, архива и списков."),
    listOf("Categorie", "Een eenvoudige plek voor notities, ideeën en checklists.", "Notities en checklists worden lokaal op dit apparaat opgeslagen en zijn beschikbaar wanneer je de app opnieuw opent.", "Orden je dagelijkse gedachten met notities, categorieën, archieven en checklists."),
    listOf("หมวดหมู่", "พื้นที่เรียบง่ายสำหรับบันทึก ไอเดีย และรายการตรวจสอบ", "บันทึกและรายการจะถูกเก็บไว้ในอุปกรณ์นี้ และยังใช้ได้เมื่อเปิดแอปอีกครั้ง", "จัดระเบียบความคิดด้วยบันทึก หมวดหมู่ คลังเก็บ และรายการตรวจสอบ"),
    listOf("Danh mục", "Không gian đơn giản cho ghi chú, ý tưởng và danh sách.", "Ghi chú và danh sách được lưu trên thiết bị này và vẫn có khi bạn mở lại ứng dụng.", "Sắp xếp suy nghĩ hằng ngày bằng ghi chú, danh mục, lưu trữ và danh sách."),
    listOf("বিভাগ", "নোট, ধারণা এবং তালিকার জন্য একটি সহজ জায়গা।", "নোট ও তালিকা এই ডিভাইসে সংরক্ষিত থাকে এবং অ্যাপ আবার খুললেও পাওয়া যায়।", "নোট, বিভাগ, আর্কাইভ ও তালিকা দিয়ে দৈনন্দিন ভাবনা সাজান।"),
    listOf("زمرہ", "نوٹس، خیالات اور فہرستوں کے لیے ایک سادہ جگہ۔", "نوٹس اور فہرستیں اسی ڈیوائس پر محفوظ رہتی ہیں اور ایپ دوبارہ کھولنے پر دستیاب ہوتی ہیں۔", "نوٹس، زمروں، آرکائیو اور فہرستوں سے روزمرہ خیالات منظم کریں۔"),
    listOf("Kategoria", "Proste miejsce na notatki, pomysły i listy.", "Notatki i listy są przechowywane lokalnie na tym urządzeniu i będą dostępne po ponownym otwarciu aplikacji.", "Porządkuj codzienne myśli za pomocą notatek, kategorii, archiwum i list.")
)

private val extendedTranslations = listOf(
    mapOf(
        "Notes, ideas, and lists in one place" to "Notes, ideas, and lists in one place",
        "Close panel" to "Close panel",
        "More" to "More",
        "Voice recording" to "Voice recording",
        "Move to Trash" to "Move to Trash",
        "Export PDF" to "Export PDF",
        "Choose App Theme" to "Choose App Theme",
        "Colors" to "Colors",
        "Images" to "Images",
        "59 image options" to "59 image options",
        "CANCEL" to "CANCEL",
        "SAVE" to "SAVE",
        "Editor Background" to "Editor Background",
        "Select design" to "Select design",
        "APPLY" to "APPLY",
        "This checklist cannot be restored after deletion." to "This checklist cannot be restored after deletion.",
        "Background Theme" to "Background Theme",
        "Write a checklist item…" to "Write a checklist item…",
        "Add item" to "Add item",
        "Remove reminder" to "Remove reminder",
        "Notes Saved" to "Notes Saved",
        "More options" to "More options",
        "Clear search" to "Clear search",
        "Checklist options" to "Checklist options",
        "Recording paused" to "Recording paused",
        "Recording audio…" to "Recording audio…",
        "Record a voice memo and save it on this device." to "Record a voice memo and save it on this device.",
        "Tap Resume to continue recording." to "Tap Resume to continue recording.",
        "Tap Pause to pause recording." to "Tap Pause to pause recording.",
        "Resume" to "Resume",
        "Pause" to "Pause",
        "Stop" to "Stop",
        "Start recording" to "Start recording",
        "Saved recordings" to "Saved recordings",
        "No recordings yet." to "No recordings yet.",
        "Unable to play recording." to "Unable to play recording.",
        "Note / checklist title" to "Note / checklist title",
        "Sample note content" to "Sample note content",
        "Note title" to "Note title",
        "OK" to "OK",
        "Version 1.0" to "Version 1.0",
        "Checklist item" to "Checklist item",
        "Numbered list" to "Numbered list",
        "Bulleted list" to "Bulleted list",
        "Done" to "Done",
        "Recording is too short and cannot be saved." to "Recording is too short and cannot be saved.",
        "Pausing a recording requires Android 7.0 or later." to "Pausing a recording requires Android 7.0 or later.",
        "Microphone permission is required to record audio." to "Microphone permission is required to record audio.",
        "Recording could not be deleted." to "Recording could not be deleted.",
        "Exit app" to "Press back again to exit",
        "Notes" to "Notes",
        "Archive" to "Archive",
        "Grid view" to "Grid view",
        "List view" to "List view",
        "Unarchive" to "Unarchive",
        "Move out of Archive" to "Move out of Archive",
        "Preview active" to "Preview active",
        "Select" to "Select",
        "Theme image" to "Theme image",
        "Selected" to "Selected",
        "Set reminder" to "Set reminder",
        "Back" to "Back",
        "CHECKLIST" to "CHECKLIST",
        "Delete item" to "Delete item",
        "Move item down" to "Move item down",
        "Move item up" to "Move item up",
        "No notes or checklists yet. Tap + to create one." to "No notes or checklists yet. Tap + to create one.",
        "Organize everyday thoughts with notes, categories, archives, and checklists." to "Organize everyday thoughts with notes, categories, archives, and checklists.",
        "Speak now" to "Speak now",
        "Unable to start recording." to "Unable to start recording.",
        "Unable to pause recording." to "Unable to pause recording.",
        "Unable to resume recording." to "Unable to resume recording.",
        "Play recording" to "Play recording",
        "Stop playback" to "Stop playback",
        "Delete recording" to "Delete recording",
        "Trash" to "Trash",
        "Sync account" to "Sync account",
        "Back up data" to "Back up data",
        "Restore data" to "Restore data",
        "Widget" to "Widget",
        "Help center" to "Help center",
        "Other apps" to "Other apps",
        "Smart Notepad" to "Smart Notepad",
        "Note could not be saved." to "Note could not be saved.",
        "Reminder saved but notifications are disabled until permission is granted." to "Reminder saved but notifications are disabled until permission is granted.",
        "Authentication cancelled. Notes remain locked." to "Authentication cancelled. Notes remain locked.",
        "Set up a device screen lock before opening locked notes." to "Set up a device screen lock before opening locked notes.",
        "Device authentication is unavailable." to "Device authentication is unavailable.",
        "Speech recognition is unavailable on this device. Enable Android speech recognition first." to "Speech recognition is unavailable on this device. Enable Android speech recognition first.",
        "Could not open speech recognition." to "Could not open speech recognition.",
        "PDF saved." to "PDF saved.",
        "Could not create PDF." to "Could not create PDF.",
        "Flex Note backup created." to "Flex Note backup created.",
        "Could not create backup." to "Could not create backup.",
        "Backup file could not be opened." to "Backup file could not be opened.",
        "Backup file could not be read." to "Backup file could not be read.",
        "Backup file format is not recognized." to "Backup file format is not recognized.",
        "Restore completed: {notes} notes and {checklists} checklists processed." to "Restore completed: {notes} notes and {checklists} checklists processed.",
        "Could not restore data." to "Could not restore data.",
        "Account sync is not available yet. Your notes are currently stored on this device." to "Account sync is not available yet. Your notes are currently stored on this device.",
        "Could not add widget. Add Flex Note from your home screen widget list." to "Could not add widget. Add Flex Note from your home screen widget list.",
        "Open the Widgets list on your home screen, then choose Flex Note to add it." to "Open the Widgets list on your home screen, then choose Flex Note to add it.",
        "Use the + button to create a note, voice note, or checklist." to "Use the + button to create a note, voice note, or checklist.",
        "More apps will be available later." to "More apps will be available later.",
        "Checklist could not be saved." to "Checklist could not be saved.",
        "Unlock note" to "Unlock note",
        "Verify your identity to continue." to "Verify your identity to continue.",
        "Switch to card view" to "Switch to card view",
        "Switch to list view" to "Switch to list view",
        "App Theme" to "App Theme",
        "Sort" to "Sort",
        "Account sync is not available yet. Your notes are currently stored on this device." to "Account sync is not available yet. Your notes are currently stored on this device.",
        "Exit app" to "Press back again to exit",
        "No notes yet" to "No notes yet",
        "Tap to start writing" to "Tap to start writing",
        "No note content" to "No note content",
        "Tap to open" to "Tap to open",
        "Notes without a title" to "Notes without a title",
        "{count} more notes" to "{count} more notes",
        "Note reminders" to "Note reminders",
        "Flex Note Reminder" to "Flex Note Reminder",
        "It's time to check your note." to "It's time to check your note.",
    ),
    mapOf(
        "Notes, ideas, and lists in one place" to "Catatan, ide, dan daftar dalam satu tempat",
        "Close panel" to "Tutup panel",
        "More" to "Lainnya",
        "Voice recording" to "Rekaman suara",
        "Move to Trash" to "Pindahkan ke Sampah",
        "Export PDF" to "Ekspor PDF",
        "Choose App Theme" to "Pilih Tema Aplikasi",
        "Colors" to "Warna",
        "Images" to "Gambar",
        "59 image options" to "59 pilihan gambar",
        "CANCEL" to "BATAL",
        "SAVE" to "SIMPAN",
        "Editor Background" to "Latar Editor",
        "Select design" to "Pilih desain",
        "APPLY" to "TERAPKAN",
        "This checklist cannot be restored after deletion." to "Checklist ini tidak dapat dipulihkan setelah dihapus.",
        "Background Theme" to "Tema Latar",
        "Write a checklist item…" to "Tulis item checklist…",
        "Add item" to "Tambah item",
        "Remove reminder" to "Hapus pengingat",
        "Notes Saved" to "Catatan Tersimpan",
        "More options" to "Opsi lainnya",
        "Clear search" to "Hapus pencarian",
        "Checklist options" to "Opsi checklist",
        "Recording paused" to "Rekaman dijeda",
        "Recording audio…" to "Sedang merekam suara…",
        "Record a voice memo and save it on this device." to "Rekam memo suara dan simpan di perangkat ini.",
        "Tap Resume to continue recording." to "Ketuk Lanjutkan untuk meneruskan rekaman.",
        "Tap Pause to pause recording." to "Ketuk Jeda untuk menjeda rekaman.",
        "Resume" to "Lanjutkan",
        "Pause" to "Jeda",
        "Stop" to "Berhenti",
        "Start recording" to "Mulai merekam",
        "Saved recordings" to "Rekaman tersimpan",
        "No recordings yet." to "Belum ada rekaman.",
        "Unable to play recording." to "Tidak dapat memutar rekaman.",
        "Note / checklist title" to "Judul catatan / checklist",
        "Sample note content" to "Contoh isi catatan",
        "Note title" to "Judul catatan",
        "OK" to "OKE",
        "Version 1.0" to "Versi 1.0",
        "Checklist item" to "Item checklist",
        "Numbered list" to "Daftar bernomor",
        "Bulleted list" to "Daftar berpoin",
        "Done" to "Selesai",
        "Recording is too short and cannot be saved." to "Rekaman terlalu singkat dan tidak dapat disimpan.",
        "Pausing a recording requires Android 7.0 or later." to "Menjeda rekaman memerlukan Android 7.0 atau lebih baru.",
        "Microphone permission is required to record audio." to "Izin mikrofon diperlukan untuk merekam audio.",
        "Recording could not be deleted." to "Rekaman tidak dapat dihapus.",
        "Exit app" to "Tekan kembali sekali lagi untuk keluar",
        "Notes" to "Catatan",
        "Archive" to "Arsip",
        "Grid view" to "Tampilan kisi",
        "List view" to "Tampilan daftar",
        "Unarchive" to "Keluarkan dari Arsip",
        "Move out of Archive" to "Keluarkan dari Arsip",
        "Preview active" to "Pratinjau aktif",
        "Select" to "Pilih",
        "Theme image" to "Gambar tema",
        "Selected" to "Dipilih",
        "Set reminder" to "Atur pengingat",
        "Back" to "Kembali",
        "CHECKLIST" to "DAFTAR CEK",
        "Delete item" to "Hapus item",
        "Move item down" to "Pindahkan item ke bawah",
        "Move item up" to "Pindahkan item ke atas",
        "No notes or checklists yet. Tap + to create one." to "Belum ada catatan atau daftar cek. Ketuk + untuk membuatnya.",
        "Organize everyday thoughts with notes, categories, archives, and checklists." to "Atur ide sehari-hari dengan catatan, kategori, arsip, dan daftar cek.",
        "Speak now" to "Mulai bicara",
        "Unable to start recording." to "Tidak dapat memulai rekaman.",
        "Unable to pause recording." to "Tidak dapat menjeda rekaman.",
        "Unable to resume recording." to "Tidak dapat melanjutkan rekaman.",
        "Play recording" to "Putar rekaman",
        "Stop playback" to "Hentikan pemutaran",
        "Delete recording" to "Hapus rekaman",
        "Trash" to "Sampah",
        "Sync account" to "Sinkronkan akun",
        "Back up data" to "Cadangkan data",
        "Restore data" to "Pulihkan data",
        "Widget" to "Widget",
        "Help center" to "Pusat bantuan",
        "Other apps" to "Aplikasi lainnya",
        "Smart Notepad" to "Notepad pintar",
        "Note could not be saved." to "Catatan tidak dapat disimpan.",
        "Reminder saved but notifications are disabled until permission is granted." to "Pengingat tersimpan, tetapi notifikasi tidak akan muncul sebelum izin notifikasi diberikan.",
        "Authentication cancelled. Notes remain locked." to "Autentikasi dibatalkan. Catatan tetap terkunci.",
        "Set up a device screen lock before opening locked notes." to "Atur kunci layar perangkat sebelum membuka catatan terkunci.",
        "Device authentication is unavailable." to "Autentikasi perangkat tidak tersedia.",
        "Speech recognition is unavailable on this device. Enable Android speech recognition first." to "Pengenalan suara tidak tersedia di perangkat ini. Aktifkan layanan pengenalan suara Android terlebih dahulu.",
        "Could not open speech recognition." to "Tidak dapat membuka pengenalan suara.",
        "PDF saved." to "PDF berhasil disimpan.",
        "Could not create PDF." to "PDF tidak dapat dibuat.",
        "Flex Note backup created." to "Cadangan Flex Note berhasil dibuat.",
        "Could not create backup." to "Cadangan tidak dapat dibuat.",
        "Backup file could not be opened." to "File cadangan tidak dapat dibuka.",
        "Backup file could not be read." to "File cadangan tidak dapat dibaca.",
        "Backup file format is not recognized." to "Format file cadangan tidak dikenali.",
        "Restore completed: {notes} notes and {checklists} checklists processed." to "Pemulihan selesai: {notes} catatan dan {checklists} daftar cek diproses.",
        "Could not restore data." to "Data tidak dapat dipulihkan.",
        "Account sync is not available yet. Your notes are currently stored on this device." to "Sinkronisasi akun belum tersedia. Catatan Anda saat ini tersimpan di perangkat ini.",
        "Could not add widget. Add Flex Note from your home screen widget list." to "Widget tidak dapat ditambahkan. Tambahkan Flex Note dari daftar widget layar utama.",
        "Open the Widgets list on your home screen, then choose Flex Note to add it." to "Buka daftar Widget di layar utama, lalu pilih Flex Note untuk menambahkannya.",
        "Use the + button to create a note, voice note, or checklist." to "Gunakan tombol + untuk membuat catatan, catatan suara, atau daftar cek.",
        "More apps will be available later." to "Aplikasi lainnya akan tersedia nanti.",
        "Checklist could not be saved." to "Daftar cek tidak dapat disimpan.",
        "Unlock note" to "Buka catatan",
        "Verify your identity to continue." to "Verifikasi identitas Anda untuk melanjutkan.",
        "Switch to card view" to "Ubah ke tampilan kartu",
        "Switch to list view" to "Ubah ke tampilan daftar",
        "App Theme" to "Tema aplikasi",
        "Sort" to "Urutkan",
        "Account sync is not available yet. Your notes are currently stored on this device." to "Sinkronisasi akun belum tersedia. Catatan Anda saat ini tersimpan di perangkat ini.",
        "Device authentication is unavailable." to "Autentikasi perangkat tidak tersedia.",
        "Flex Note backup created." to "Cadangan Flex Note berhasil dibuat.",
        "More apps will be available later." to "Aplikasi lainnya akan tersedia nanti.",
        "No notes yet" to "Belum ada catatan",
        "Tap to start writing" to "Ketuk untuk mulai menulis",
        "No note content" to "Tidak ada isi catatan",
        "Tap to open" to "Ketuk untuk membuka",
        "Notes without a title" to "Catatan tanpa judul",
        "{count} more notes" to "{count} catatan lainnya",
        "Note reminders" to "Pengingat catatan",
        "Flex Note Reminder" to "Pengingat Flex Note",
        "It's time to check your note." to "Saatnya melihat catatan Anda.",
    ),
    mapOf(
        "Notes, ideas, and lists in one place" to "Notas, ideas y listas en un solo lugar",
        "Close panel" to "Cerrar panel",
        "More" to "Más",
        "Voice recording" to "Grabación de voz",
        "Move to Trash" to "Mover a la papelera",
        "Export PDF" to "Exportar PDF",
        "Choose App Theme" to "Elegir tema de la aplicación",
        "Colors" to "Colores",
        "Images" to "Imágenes",
        "59 image options" to "59 opciones de imagen",
        "CANCEL" to "CANCELAR",
        "SAVE" to "GUARDAR",
        "Editor Background" to "Fondo del editor",
        "Select design" to "Elegir diseño",
        "APPLY" to "APLICAR",
        "This checklist cannot be restored after deletion." to "Esta lista no se puede restaurar después de eliminarla.",
        "Background Theme" to "Tema de fondo",
        "Write a checklist item…" to "Escribe un elemento…",
        "Add item" to "Añadir elemento",
        "Remove reminder" to "Eliminar recordatorio",
        "Notes Saved" to "Notas guardadas",
        "More options" to "Más opciones",
        "Clear search" to "Borrar búsqueda",
        "Checklist options" to "Opciones de lista",
        "Recording paused" to "Grabación pausada",
        "Recording audio…" to "Grabando audio…",
        "Record a voice memo and save it on this device." to "Graba una nota de voz y guárdala en este dispositivo.",
        "Tap Resume to continue recording." to "Toca Reanudar para continuar.",
        "Tap Pause to pause recording." to "Toca Pausar para detener temporalmente.",
        "Resume" to "Reanudar",
        "Pause" to "Pausar",
        "Stop" to "Detener",
        "Start recording" to "Iniciar grabación",
        "Saved recordings" to "Grabaciones guardadas",
        "No recordings yet." to "Aún no hay grabaciones.",
        "Unable to play recording." to "No se pudo reproducir la grabación.",
        "Note / checklist title" to "Título de nota / lista",
        "Sample note content" to "Ejemplo de contenido",
        "Note title" to "Título de nota",
        "OK" to "Aceptar",
        "Version 1.0" to "Versión 1.0",
        "Checklist item" to "Elemento de lista",
        "Numbered list" to "Lista numerada",
        "Bulleted list" to "Lista con viñetas",
        "Done" to "Hecho",
        "Recording is too short and cannot be saved." to "La grabación es demasiado corta y no se puede guardar.",
        "Pausing a recording requires Android 7.0 or later." to "Pausar requiere Android 7.0 o posterior.",
        "Microphone permission is required to record audio." to "Se necesita permiso del micrófono para grabar audio.",
        "Recording could not be deleted." to "No se pudo eliminar la grabación.",
        "Exit app" to "Pulsa atrás otra vez para salir",
        "Notes" to "Notas",
        "Archive" to "Archivo",
        "Grid view" to "Vista de cuadrícula",
        "List view" to "Vista de lista",
        "Unarchive" to "Desarchivar",
        "Move out of Archive" to "Sacar del archivo",
        "Preview active" to "Vista previa activa",
        "Select" to "Seleccionar",
        "Theme image" to "Imagen del tema",
        "Selected" to "Seleccionado",
        "Set reminder" to "Establecer recordatorio",
        "Back" to "Atrás",
        "CHECKLIST" to "LISTA",
        "Delete item" to "Eliminar elemento",
        "Move item down" to "Mover elemento hacia abajo",
        "Move item up" to "Mover elemento hacia arriba",
        "No notes or checklists yet. Tap + to create one." to "Aún no hay notas ni listas. Toca + para crear una.",
        "Organize everyday thoughts with notes, categories, archives, and checklists." to "Organiza tus ideas diarias con notas, categorías, archivos y listas.",
        "Speak now" to "Habla ahora",
        "Unable to start recording." to "No se pudo iniciar la grabación.",
        "Unable to pause recording." to "No se pudo pausar la grabación.",
        "Unable to resume recording." to "No se pudo reanudar la grabación.",
        "Play recording" to "Reproducir grabación",
        "Stop playback" to "Detener reproducción",
        "Delete recording" to "Eliminar grabación",
        "Trash" to "Papelera",
        "Sync account" to "Sincronizar cuenta",
        "Back up data" to "Hacer copia de seguridad",
        "Restore data" to "Restaurar datos",
        "Widget" to "Widget",
        "Help center" to "Centro de ayuda",
        "Other apps" to "Otras aplicaciones",
        "Smart Notepad" to "Bloc de notas inteligente",
        "Note could not be saved." to "No se pudo guardar la nota.",
        "Reminder saved but notifications are disabled until permission is granted." to "El recordatorio está guardado, pero las notificaciones permanecerán desactivadas hasta conceder el permiso.",
        "Authentication cancelled. Notes remain locked." to "Autenticación cancelada. Las notas siguen bloqueadas.",
        "Set up a device screen lock before opening locked notes." to "Configura un bloqueo de pantalla antes de abrir notas bloqueadas.",
        "Device authentication is unavailable." to "La autenticación del dispositivo no está disponible.",
        "Speech recognition is unavailable on this device. Enable Android speech recognition first." to "El reconocimiento de voz no está disponible en este dispositivo. Activa primero el servicio de reconocimiento de voz de Android.",
        "Could not open speech recognition." to "No se pudo abrir el reconocimiento de voz.",
        "PDF saved." to "PDF guardado.",
        "Could not create PDF." to "No se pudo crear el PDF.",
        "Flex Note backup created." to "Copia de seguridad de Flex Note creada.",
        "Could not create backup." to "No se pudo crear la copia de seguridad.",
        "Backup file could not be opened." to "No se pudo abrir el archivo de copia de seguridad.",
        "Backup file could not be read." to "No se pudo leer el archivo de copia de seguridad.",
        "Backup file format is not recognized." to "El formato del archivo de copia de seguridad no es válido.",
        "Restore completed: {notes} notes and {checklists} checklists processed." to "Restauración completada: {notes} notas y {checklists} listas procesadas.",
        "Could not restore data." to "No se pudieron restaurar los datos.",
        "Account sync is not available yet. Your notes are currently stored on this device." to "La sincronización de cuenta aún no está disponible. Tus notas se guardan en este dispositivo.",
        "Could not add widget. Add Flex Note from your home screen widget list." to "No se pudo añadir el widget. Añade Flex Note desde la lista de widgets de la pantalla de inicio.",
        "Open the Widgets list on your home screen, then choose Flex Note to add it." to "Abre la lista de widgets de la pantalla de inicio y selecciona Flex Note para añadirlo.",
        "Use the + button to create a note, voice note, or checklist." to "Usa el botón + para crear una nota, una nota de voz o una lista.",
        "More apps will be available later." to "Habrá más aplicaciones disponibles próximamente.",
        "Checklist could not be saved." to "No se pudo guardar la lista.",
        "Unlock note" to "Abrir nota",
        "Verify your identity to continue." to "Verifica tu identidad para continuar.",
        "Switch to card view" to "Cambiar a vista de tarjetas",
        "Switch to list view" to "Cambiar a vista de lista",
        "App Theme" to "Tema de la aplicación",
        "Sort" to "Ordenar",
        "Account sync is not available yet. Your notes are currently stored on this device." to "La sincronización de cuenta aún no está disponible. Tus notas se guardan actualmente en este dispositivo.",
        "No notes yet" to "Aún no hay notas",
        "Tap to start writing" to "Toca para empezar a escribir",
        "No note content" to "La nota no tiene contenido",
        "Tap to open" to "Toca para abrir",
        "Notes without a title" to "Nota sin título",
        "{count} more notes" to "{count} notas más",
        "Note reminders" to "Recordatorios de notas",
        "Flex Note Reminder" to "Recordatorio de Flex Note",
        "It's time to check your note." to "Es hora de revisar tu nota.",
    ),
    mapOf(
        "Notes, ideas, and lists in one place" to "Notes, idées et listes au même endroit",
        "Close panel" to "Fermer le panneau",
        "More" to "Plus",
        "Voice recording" to "Enregistrement vocal",
        "Move to Trash" to "Déplacer vers la corbeille",
        "Export PDF" to "Exporter en PDF",
        "Choose App Theme" to "Choisir le thème de l’application",
        "Colors" to "Couleurs",
        "Images" to "Images",
        "59 image options" to "59 options d’image",
        "CANCEL" to "ANNULER",
        "SAVE" to "ENREGISTRER",
        "Editor Background" to "Arrière-plan de l’éditeur",
        "Select design" to "Choisir le design",
        "APPLY" to "APPLIQUER",
        "This checklist cannot be restored after deletion." to "Cette liste ne peut pas être restaurée après sa suppression.",
        "Background Theme" to "Thème d’arrière-plan",
        "Write a checklist item…" to "Écrire un élément…",
        "Add item" to "Ajouter un élément",
        "Remove reminder" to "Supprimer le rappel",
        "Notes Saved" to "Notes enregistrées",
        "More options" to "Plus d’options",
        "Clear search" to "Effacer la recherche",
        "Checklist options" to "Options de liste",
        "Recording paused" to "Enregistrement en pause",
        "Recording audio…" to "Enregistrement audio…",
        "Record a voice memo and save it on this device." to "Enregistrez un mémo vocal et sauvegardez-le sur cet appareil.",
        "Tap Resume to continue recording." to "Appuyez sur Reprendre pour continuer.",
        "Tap Pause to pause recording." to "Appuyez sur Pause pour mettre en pause.",
        "Resume" to "Reprendre",
        "Pause" to "Pause",
        "Stop" to "Arrêter",
        "Start recording" to "Démarrer l’enregistrement",
        "Saved recordings" to "Enregistrements enregistrés",
        "No recordings yet." to "Aucun enregistrement.",
        "Unable to play recording." to "Impossible de lire l’enregistrement.",
        "Note / checklist title" to "Titre de note / liste",
        "Sample note content" to "Exemple de contenu",
        "Note title" to "Titre de note",
        "OK" to "OK",
        "Version 1.0" to "Version 1.0",
        "Checklist item" to "Élément de liste",
        "Numbered list" to "Liste numérotée",
        "Bulleted list" to "Liste à puces",
        "Done" to "Terminé",
        "Recording is too short and cannot be saved." to "L’enregistrement est trop court pour être sauvegardé.",
        "Pausing a recording requires Android 7.0 or later." to "La pause nécessite Android 7.0 ou une version ultérieure.",
        "Microphone permission is required to record audio." to "L’autorisation du microphone est requise.",
        "Recording could not be deleted." to "Impossible de supprimer l’enregistrement.",
        "Exit app" to "Appuyez à nouveau sur Retour pour quitter",
        "Notes" to "Notes",
        "Archive" to "Archive",
        "Grid view" to "Vue en grille",
        "List view" to "Vue en liste",
        "Unarchive" to "Désarchiver",
        "Move out of Archive" to "Sortir de l’archive",
        "Preview active" to "Aperçu actif",
        "Select" to "Sélectionner",
        "Theme image" to "Image du thème",
        "Selected" to "Sélectionné",
        "Set reminder" to "Définir un rappel",
        "Back" to "Retour",
        "CHECKLIST" to "LISTE",
        "Delete item" to "Supprimer l’élément",
        "Move item down" to "Déplacer l’élément vers le bas",
        "Move item up" to "Déplacer l’élément vers le haut",
        "No notes or checklists yet. Tap + to create one." to "Aucune note ni liste pour le moment. Appuyez sur + pour en créer une.",
        "Organize everyday thoughts with notes, categories, archives, and checklists." to "Organisez vos idées avec des notes, des catégories, des archives et des listes.",
        "Speak now" to "Parlez maintenant",
        "Unable to start recording." to "Impossible de démarrer l’enregistrement.",
        "Unable to pause recording." to "Impossible de mettre l’enregistrement en pause.",
        "Unable to resume recording." to "Impossible de reprendre l’enregistrement.",
        "Play recording" to "Lire l’enregistrement",
        "Stop playback" to "Arrêter la lecture",
        "Delete recording" to "Supprimer l’enregistrement",
        "Trash" to "Corbeille",
        "Sync account" to "Synchroniser le compte",
        "Back up data" to "Sauvegarder les données",
        "Restore data" to "Restaurer les données",
        "Widget" to "Widget",
        "Help center" to "Centre d’aide",
        "Other apps" to "Autres applications",
        "Smart Notepad" to "Bloc-notes intelligent",
        "Note could not be saved." to "Impossible d’enregistrer la note.",
        "Reminder saved but notifications are disabled until permission is granted." to "Le rappel est enregistré, mais les notifications resteront désactivées jusqu’à l’autorisation.",
        "Authentication cancelled. Notes remain locked." to "Authentification annulée. Les notes restent verrouillées.",
        "Set up a device screen lock before opening locked notes." to "Configurez un verrouillage d’écran avant d’ouvrir les notes verrouillées.",
        "Device authentication is unavailable." to "L’authentification de l’appareil est indisponible.",
        "Speech recognition is unavailable on this device. Enable Android speech recognition first." to "La reconnaissance vocale n’est pas disponible sur cet appareil. Activez d’abord le service de reconnaissance vocale Android.",
        "Could not open speech recognition." to "Impossible d’ouvrir la reconnaissance vocale.",
        "PDF saved." to "PDF enregistré.",
        "Could not create PDF." to "Impossible de créer le PDF.",
        "Flex Note backup created." to "Sauvegarde Flex Note créée.",
        "Could not create backup." to "Impossible de créer la sauvegarde.",
        "Backup file could not be opened." to "Impossible d’ouvrir le fichier de sauvegarde.",
        "Backup file could not be read." to "Impossible de lire le fichier de sauvegarde.",
        "Backup file format is not recognized." to "Le format du fichier de sauvegarde est inconnu.",
        "Restore completed: {notes} notes and {checklists} checklists processed." to "Restauration terminée : {notes} notes et {checklists} listes traitées.",
        "Could not restore data." to "Impossible de restaurer les données.",
        "Account sync is not available yet. Your notes are currently stored on this device." to "La synchronisation du compte n’est pas encore disponible. Vos notes sont stockées sur cet appareil.",
        "Could not add widget. Add Flex Note from your home screen widget list." to "Impossible d’ajouter le widget. Ajoutez Flex Note depuis la liste des widgets de l’écran d’accueil.",
        "Open the Widgets list on your home screen, then choose Flex Note to add it." to "Ouvrez la liste des widgets de l’écran d’accueil, puis choisissez Flex Note pour l’ajouter.",
        "Use the + button to create a note, voice note, or checklist." to "Utilisez le bouton + pour créer une note, une note vocale ou une liste.",
        "More apps will be available later." to "D’autres applications seront bientôt disponibles.",
        "Checklist could not be saved." to "Impossible d’enregistrer la liste.",
        "Unlock note" to "Ouvrir la note",
        "Verify your identity to continue." to "Vérifiez votre identité pour continuer.",
        "Switch to card view" to "Passer à la vue en cartes",
        "Switch to list view" to "Passer à la vue en liste",
        "App Theme" to "Thème de l’application",
        "Sort" to "Trier",
        "Account sync is not available yet. Your notes are currently stored on this device." to "La synchronisation du compte n’est pas encore disponible. Vos notes sont actuellement stockées sur cet appareil.",
        "No notes yet" to "Aucune note",
        "Tap to start writing" to "Appuyez pour commencer à écrire",
        "No note content" to "Aucun contenu de note",
        "Tap to open" to "Appuyez pour ouvrir",
        "Notes without a title" to "Note sans titre",
        "{count} more notes" to "{count} notes supplémentaires",
        "Note reminders" to "Rappels de notes",
        "Flex Note Reminder" to "Rappel Flex Note",
        "It's time to check your note." to "Il est temps de consulter votre note.",
    ),
    mapOf(
        "Notes, ideas, and lists in one place" to "Notizen, Ideen und Listen an einem Ort",
        "Close panel" to "Panel schließen",
        "More" to "Mehr",
        "Voice recording" to "Sprachaufnahme",
        "Move to Trash" to "In den Papierkorb verschieben",
        "Export PDF" to "PDF exportieren",
        "Choose App Theme" to "App-Design auswählen",
        "Colors" to "Farben",
        "Images" to "Bilder",
        "59 image options" to "59 Bildoptionen",
        "CANCEL" to "ABBRECHEN",
        "SAVE" to "SPEICHERN",
        "Editor Background" to "Editor-Hintergrund",
        "Select design" to "Design auswählen",
        "APPLY" to "ANWENDEN",
        "This checklist cannot be restored after deletion." to "Diese Checkliste kann nach dem Löschen nicht wiederhergestellt werden.",
        "Background Theme" to "Hintergrunddesign",
        "Write a checklist item…" to "Checklistenpunkt schreiben…",
        "Add item" to "Element hinzufügen",
        "Remove reminder" to "Erinnerung entfernen",
        "Notes Saved" to "Notizen gespeichert",
        "More options" to "Weitere Optionen",
        "Clear search" to "Suche löschen",
        "Checklist options" to "Checklistenoptionen",
        "Recording paused" to "Aufnahme pausiert",
        "Recording audio…" to "Audioaufnahme läuft…",
        "Record a voice memo and save it on this device." to "Nimm eine Sprachnotiz auf und speichere sie auf diesem Gerät.",
        "Tap Resume to continue recording." to "Tippe auf Fortsetzen, um weiter aufzunehmen.",
        "Tap Pause to pause recording." to "Tippe auf Pause, um die Aufnahme anzuhalten.",
        "Resume" to "Fortsetzen",
        "Pause" to "Pause",
        "Stop" to "Stopp",
        "Start recording" to "Aufnahme starten",
        "Saved recordings" to "Gespeicherte Aufnahmen",
        "No recordings yet." to "Noch keine Aufnahmen.",
        "Unable to play recording." to "Aufnahme kann nicht abgespielt werden.",
        "Note / checklist title" to "Notiz-/Checklisten-Titel",
        "Sample note content" to "Beispielinhalt",
        "Note title" to "Notiztitel",
        "OK" to "OK",
        "Version 1.0" to "Version 1.0",
        "Checklist item" to "Listenelement",
        "Numbered list" to "Nummerierte Liste",
        "Bulleted list" to "Aufzählungsliste",
        "Done" to "Fertig",
        "Recording is too short and cannot be saved." to "Die Aufnahme ist zu kurz und kann nicht gespeichert werden.",
        "Pausing a recording requires Android 7.0 or later." to "Pausieren erfordert Android 7.0 oder höher.",
        "Microphone permission is required to record audio." to "Mikrofonberechtigung erforderlich.",
        "Recording could not be deleted." to "Aufnahme konnte nicht gelöscht werden.",
        "Exit app" to "Zum Beenden erneut Zurück drücken",
        "Notes" to "Notizen",
        "Archive" to "Archiv",
        "Grid view" to "Rasteransicht",
        "List view" to "Listenansicht",
        "Unarchive" to "Aus Archiv entfernen",
        "Move out of Archive" to "Aus dem Archiv entfernen",
        "Preview active" to "Vorschau aktiv",
        "Select" to "Auswählen",
        "Theme image" to "Themenbild",
        "Selected" to "Ausgewählt",
        "Set reminder" to "Erinnerung festlegen",
        "Back" to "Zurück",
        "CHECKLIST" to "CHECKLISTE",
        "Delete item" to "Element löschen",
        "Move item down" to "Element nach unten verschieben",
        "Move item up" to "Element nach oben verschieben",
        "No notes or checklists yet. Tap + to create one." to "Noch keine Notizen oder Checklisten. Tippe auf +, um eine zu erstellen.",
        "Organize everyday thoughts with notes, categories, archives, and checklists." to "Organisiere Gedanken mit Notizen, Kategorien, Archiven und Checklisten.",
        "Speak now" to "Jetzt sprechen",
        "Unable to start recording." to "Aufnahme konnte nicht gestartet werden.",
        "Unable to pause recording." to "Aufnahme konnte nicht pausiert werden.",
        "Unable to resume recording." to "Aufnahme konnte nicht fortgesetzt werden.",
        "Play recording" to "Aufnahme abspielen",
        "Stop playback" to "Wiedergabe stoppen",
        "Delete recording" to "Aufnahme löschen",
        "Trash" to "Papierkorb",
        "Sync account" to "Konto synchronisieren",
        "Back up data" to "Daten sichern",
        "Restore data" to "Daten wiederherstellen",
        "Widget" to "Widget",
        "Help center" to "Hilfe",
        "Other apps" to "Weitere Apps",
        "Smart Notepad" to "Intelligenter Notizblock",
        "Note could not be saved." to "Notiz konnte nicht gespeichert werden.",
        "Reminder saved but notifications are disabled until permission is granted." to "Die Erinnerung ist gespeichert, aber Benachrichtigungen bleiben deaktiviert, bis die Berechtigung erteilt wurde.",
        "Authentication cancelled. Notes remain locked." to "Authentifizierung abgebrochen. Notizen bleiben gesperrt.",
        "Set up a device screen lock before opening locked notes." to "Richte eine Displaysperre ein, bevor du gesperrte Notizen öffnest.",
        "Device authentication is unavailable." to "Geräteauthentifizierung ist nicht verfügbar.",
        "Speech recognition is unavailable on this device. Enable Android speech recognition first." to "Spracherkennung ist auf diesem Gerät nicht verfügbar. Aktiviere zuerst die Android-Spracherkennung.",
        "Could not open speech recognition." to "Spracherkennung konnte nicht geöffnet werden.",
        "PDF saved." to "PDF gespeichert.",
        "Could not create PDF." to "PDF konnte nicht erstellt werden.",
        "Flex Note backup created." to "Flex Note-Sicherung erstellt.",
        "Could not create backup." to "Sicherung konnte nicht erstellt werden.",
        "Backup file could not be opened." to "Sicherungsdatei konnte nicht geöffnet werden.",
        "Backup file could not be read." to "Sicherungsdatei konnte nicht gelesen werden.",
        "Backup file format is not recognized." to "Das Sicherungsdateiformat ist unbekannt.",
        "Restore completed: {notes} notes and {checklists} checklists processed." to "Wiederherstellung abgeschlossen: {notes} Notizen und {checklists} Checklisten verarbeitet.",
        "Could not restore data." to "Daten konnten nicht wiederhergestellt werden.",
        "Account sync is not available yet. Your notes are currently stored on this device." to "Kontosynchronisierung ist noch nicht verfügbar. Deine Notizen werden derzeit auf diesem Gerät gespeichert.",
        "Could not add widget. Add Flex Note from your home screen widget list." to "Widget konnte nicht hinzugefügt werden. Füge Flex Note über die Widget-Liste des Startbildschirms hinzu.",
        "Open the Widgets list on your home screen, then choose Flex Note to add it." to "Öffne die Widget-Liste auf dem Startbildschirm und wähle Flex Note aus.",
        "Use the + button to create a note, voice note, or checklist." to "Verwende die Schaltfläche +, um eine Notiz, Sprachnotiz oder Checkliste zu erstellen.",
        "More apps will be available later." to "Weitere Apps sind später verfügbar.",
        "Checklist could not be saved." to "Checkliste konnte nicht gespeichert werden.",
        "Unlock note" to "Notiz öffnen",
        "Verify your identity to continue." to "Bestätige deine Identität, um fortzufahren.",
        "Switch to card view" to "Zur Kartenansicht wechseln",
        "Switch to list view" to "Zur Listenansicht wechseln",
        "App Theme" to "App-Design",
        "Sort" to "Sortieren",
        "Account sync is not available yet. Your notes are currently stored on this device." to "Die Kontosynchronisierung ist noch nicht verfügbar. Deine Notizen werden derzeit auf diesem Gerät gespeichert.",
        "No notes yet" to "Noch keine Notizen",
        "Tap to start writing" to "Tippe, um mit dem Schreiben zu beginnen",
        "No note content" to "Kein Notizinhalt",
        "Tap to open" to "Zum Öffnen tippen",
        "Notes without a title" to "Unbenannte Notiz",
        "{count} more notes" to "{count} weitere Notizen",
        "Note reminders" to "Notiz-Erinnerungen",
        "Flex Note Reminder" to "Flex Note-Erinnerung",
        "It's time to check your note." to "Zeit, deine Notiz anzusehen.",
    ),
    mapOf(
        "Notes, ideas, and lists in one place" to "Notas, ideias e listas em um só lugar",
        "Close panel" to "Fechar painel",
        "More" to "Mais",
        "Voice recording" to "Gravação de voz",
        "Move to Trash" to "Mover para a lixeira",
        "Export PDF" to "Exportar PDF",
        "Choose App Theme" to "Escolher tema do aplicativo",
        "Colors" to "Cores",
        "Images" to "Imagens",
        "59 image options" to "59 opções de imagem",
        "CANCEL" to "CANCELAR",
        "SAVE" to "SALVAR",
        "Editor Background" to "Plano de fundo do editor",
        "Select design" to "Selecionar design",
        "APPLY" to "APLICAR",
        "This checklist cannot be restored after deletion." to "Esta lista não pode ser restaurada após a exclusão.",
        "Background Theme" to "Tema de fundo",
        "Write a checklist item…" to "Escreva um item…",
        "Add item" to "Adicionar item",
        "Remove reminder" to "Remover lembrete",
        "Notes Saved" to "Notas salvas",
        "More options" to "Mais opções",
        "Clear search" to "Limpar pesquisa",
        "Checklist options" to "Opções da lista",
        "Recording paused" to "Gravação pausada",
        "Recording audio…" to "Gravando áudio…",
        "Record a voice memo and save it on this device." to "Grave um memorando de voz e salve neste dispositivo.",
        "Tap Resume to continue recording." to "Toque em Retomar para continuar.",
        "Tap Pause to pause recording." to "Toque em Pausar para pausar.",
        "Resume" to "Retomar",
        "Pause" to "Pausar",
        "Stop" to "Parar",
        "Start recording" to "Iniciar gravação",
        "Saved recordings" to "Gravações salvas",
        "No recordings yet." to "Ainda não há gravações.",
        "Unable to play recording." to "Não foi possível reproduzir a gravação.",
        "Note / checklist title" to "Título da nota / lista",
        "Sample note content" to "Exemplo de conteúdo",
        "Note title" to "Título da nota",
        "OK" to "OK",
        "Version 1.0" to "Versão 1.0",
        "Checklist item" to "Item da lista",
        "Numbered list" to "Lista numerada",
        "Bulleted list" to "Lista com marcadores",
        "Done" to "Concluído",
        "Recording is too short and cannot be saved." to "A gravação é muito curta para ser salva.",
        "Pausing a recording requires Android 7.0 or later." to "Pausar requer Android 7.0 ou superior.",
        "Microphone permission is required to record audio." to "É necessária permissão do microfone.",
        "Recording could not be deleted." to "Não foi possível excluir a gravação.",
        "Exit app" to "Pressione voltar novamente para sair",
        "Notes" to "Notas",
        "Archive" to "Arquivo",
        "Grid view" to "Visualização em grade",
        "List view" to "Visualização em lista",
        "Unarchive" to "Remover do arquivo",
        "Move out of Archive" to "Retirar do arquivo",
        "Preview active" to "Prévia ativa",
        "Select" to "Selecionar",
        "Theme image" to "Imagem do tema",
        "Selected" to "Selecionado",
        "Set reminder" to "Definir lembrete",
        "Back" to "Voltar",
        "CHECKLIST" to "LISTA",
        "Delete item" to "Excluir item",
        "Move item down" to "Mover item para baixo",
        "Move item up" to "Mover item para cima",
        "No notes or checklists yet. Tap + to create one." to "Ainda não há notas ou listas. Toque em + para criar uma.",
        "Organize everyday thoughts with notes, categories, archives, and checklists." to "Organize suas ideias com notas, categorias, arquivos e listas.",
        "Speak now" to "Fale agora",
        "Unable to start recording." to "Não foi possível iniciar a gravação.",
        "Unable to pause recording." to "Não foi possível pausar a gravação.",
        "Unable to resume recording." to "Não foi possível retomar a gravação.",
        "Play recording" to "Reproduzir gravação",
        "Stop playback" to "Parar reprodução",
        "Delete recording" to "Excluir gravação",
        "Trash" to "Lixeira",
        "Sync account" to "Sincronizar conta",
        "Back up data" to "Fazer backup dos dados",
        "Restore data" to "Restaurar dados",
        "Widget" to "Widget",
        "Help center" to "Central de ajuda",
        "Other apps" to "Outros aplicativos",
        "Smart Notepad" to "Bloco de notas inteligente",
        "Note could not be saved." to "Não foi possível salvar a nota.",
        "Reminder saved but notifications are disabled until permission is granted." to "O lembrete foi salvo, mas as notificações ficarão desativadas até que a permissão seja concedida.",
        "Authentication cancelled. Notes remain locked." to "Autenticação cancelada. As notas continuam bloqueadas.",
        "Set up a device screen lock before opening locked notes." to "Configure o bloqueio de tela do dispositivo antes de abrir notas bloqueadas.",
        "Device authentication is unavailable." to "A autenticação do dispositivo não está disponível.",
        "Speech recognition is unavailable on this device. Enable Android speech recognition first." to "O reconhecimento de voz não está disponível neste dispositivo. Ative primeiro o serviço de reconhecimento de voz do Android.",
        "Could not open speech recognition." to "Não foi possível abrir o reconhecimento de voz.",
        "PDF saved." to "PDF salvo.",
        "Could not create PDF." to "Não foi possível criar o PDF.",
        "Flex Note backup created." to "Backup do Flex Note criado.",
        "Could not create backup." to "Não foi possível criar o backup.",
        "Backup file could not be opened." to "Não foi possível abrir o arquivo de backup.",
        "Backup file could not be read." to "Não foi possível ler o arquivo de backup.",
        "Backup file format is not recognized." to "O formato do arquivo de backup não é reconhecido.",
        "Restore completed: {notes} notes and {checklists} checklists processed." to "Restauração concluída: {notes} notas e {checklists} listas processadas.",
        "Could not restore data." to "Não foi possível restaurar os dados.",
        "Account sync is not available yet. Your notes are currently stored on this device." to "A sincronização da conta ainda não está disponível. Suas notas estão armazenadas neste dispositivo.",
        "Could not add widget. Add Flex Note from your home screen widget list." to "Não foi possível adicionar o widget. Adicione o Flex Note pela lista de widgets da tela inicial.",
        "Open the Widgets list on your home screen, then choose Flex Note to add it." to "Abra a lista de widgets na tela inicial e escolha Flex Note para adicioná-lo.",
        "Use the + button to create a note, voice note, or checklist." to "Use o botão + para criar uma nota, nota de voz ou lista.",
        "More apps will be available later." to "Mais aplicativos estarão disponíveis em breve.",
        "Checklist could not be saved." to "Não foi possível salvar a lista.",
        "Unlock note" to "Abrir nota",
        "Verify your identity to continue." to "Verifique sua identidade para continuar.",
        "Switch to card view" to "Mudar para visualização em cartões",
        "Switch to list view" to "Mudar para visualização em lista",
        "App Theme" to "Tema do aplicativo",
        "Sort" to "Ordenar",
        "Account sync is not available yet. Your notes are currently stored on this device." to "A sincronização da conta ainda não está disponível. Suas notas estão armazenadas neste dispositivo.",
        "No notes yet" to "Ainda não há notas",
        "Tap to start writing" to "Toque para começar a escrever",
        "No note content" to "Nota sem conteúdo",
        "Tap to open" to "Toque para abrir",
        "Notes without a title" to "Nota sem título",
        "{count} more notes" to "Mais {count} notas",
        "Note reminders" to "Lembretes de notas",
        "Flex Note Reminder" to "Lembrete do Flex Note",
        "It's time to check your note." to "Está na hora de ver sua nota.",
    ),
    mapOf(
        "Notes, ideas, and lists in one place" to "Note, idee ed elenchi in un unico posto",
        "Close panel" to "Chiudi pannello",
        "More" to "Altro",
        "Voice recording" to "Registrazione vocale",
        "Move to Trash" to "Sposta nel cestino",
        "Export PDF" to "Esporta PDF",
        "Choose App Theme" to "Scegli tema app",
        "Colors" to "Colori",
        "Images" to "Immagini",
        "59 image options" to "59 opzioni immagine",
        "CANCEL" to "ANNULLA",
        "SAVE" to "SALVA",
        "Editor Background" to "Sfondo editor",
        "Select design" to "Scegli design",
        "APPLY" to "APPLICA",
        "This checklist cannot be restored after deletion." to "Questa lista non può essere ripristinata dopo l’eliminazione.",
        "Background Theme" to "Tema sfondo",
        "Write a checklist item…" to "Scrivi un elemento…",
        "Add item" to "Aggiungi elemento",
        "Remove reminder" to "Rimuovi promemoria",
        "Notes Saved" to "Note salvate",
        "More options" to "Altre opzioni",
        "Clear search" to "Cancella ricerca",
        "Checklist options" to "Opzioni elenco",
        "Recording paused" to "Registrazione in pausa",
        "Recording audio…" to "Registrazione audio…",
        "Record a voice memo and save it on this device." to "Registra un memo vocale e salvalo su questo dispositivo.",
        "Tap Resume to continue recording." to "Tocca Riprendi per continuare.",
        "Tap Pause to pause recording." to "Tocca Pausa per mettere in pausa.",
        "Resume" to "Riprendi",
        "Pause" to "Pausa",
        "Stop" to "Stop",
        "Start recording" to "Avvia registrazione",
        "Saved recordings" to "Registrazioni salvate",
        "No recordings yet." to "Nessuna registrazione.",
        "Unable to play recording." to "Impossibile riprodurre la registrazione.",
        "Note / checklist title" to "Titolo nota / elenco",
        "Sample note content" to "Esempio di contenuto",
        "Note title" to "Titolo nota",
        "OK" to "OK",
        "Version 1.0" to "Versione 1.0",
        "Checklist item" to "Elemento elenco",
        "Numbered list" to "Elenco numerato",
        "Bulleted list" to "Elenco puntato",
        "Done" to "Fatto",
        "Recording is too short and cannot be saved." to "La registrazione è troppo breve per essere salvata.",
        "Pausing a recording requires Android 7.0 or later." to "La pausa richiede Android 7.0 o versioni successive.",
        "Microphone permission is required to record audio." to "È necessario il permesso del microfono.",
        "Recording could not be deleted." to "Impossibile eliminare la registrazione.",
        "Exit app" to "Premi indietro di nuovo per uscire",
        "Notes" to "Note",
        "Archive" to "Archivio",
        "Grid view" to "Vista griglia",
        "List view" to "Vista elenco",
        "Unarchive" to "Rimuovi dall’archivio",
        "Move out of Archive" to "Togli dall’archivio",
        "Preview active" to "Anteprima attiva",
        "Select" to "Seleziona",
        "Theme image" to "Immagine del tema",
        "Selected" to "Selezionato",
        "Set reminder" to "Imposta promemoria",
        "Back" to "Indietro",
        "CHECKLIST" to "ELENCO",
        "Delete item" to "Elimina elemento",
        "Move item down" to "Sposta elemento in basso",
        "Move item up" to "Sposta elemento in alto",
        "No notes or checklists yet. Tap + to create one." to "Nessuna nota o elenco. Tocca + per crearne uno.",
        "Organize everyday thoughts with notes, categories, archives, and checklists." to "Organizza le idee con note, categorie, archivi ed elenchi.",
        "Speak now" to "Parla ora",
        "Unable to start recording." to "Impossibile avviare la registrazione.",
        "Unable to pause recording." to "Impossibile mettere in pausa la registrazione.",
        "Unable to resume recording." to "Impossibile riprendere la registrazione.",
        "Play recording" to "Riproduci registrazione",
        "Stop playback" to "Interrompi riproduzione",
        "Delete recording" to "Elimina registrazione",
        "Trash" to "Cestino",
        "Sync account" to "Sincronizza account",
        "Back up data" to "Esegui backup dei dati",
        "Restore data" to "Ripristina dati",
        "Widget" to "Widget",
        "Help center" to "Centro assistenza",
        "Other apps" to "Altre app",
        "Smart Notepad" to "Blocco note intelligente",
        "Note could not be saved." to "Impossibile salvare la nota.",
        "Reminder saved but notifications are disabled until permission is granted." to "Il promemoria è stato salvato, ma le notifiche resteranno disattivate finché non concedi l’autorizzazione.",
        "Authentication cancelled. Notes remain locked." to "Autenticazione annullata. Le note restano bloccate.",
        "Set up a device screen lock before opening locked notes." to "Configura un blocco schermo prima di aprire le note bloccate.",
        "Device authentication is unavailable." to "Autenticazione del dispositivo non disponibile.",
        "Speech recognition is unavailable on this device. Enable Android speech recognition first." to "Il riconoscimento vocale non è disponibile su questo dispositivo. Attiva prima il servizio di riconoscimento vocale Android.",
        "Could not open speech recognition." to "Impossibile aprire il riconoscimento vocale.",
        "PDF saved." to "PDF salvato.",
        "Could not create PDF." to "Impossibile creare il PDF.",
        "Flex Note backup created." to "Backup di Flex Note creato.",
        "Could not create backup." to "Impossibile creare il backup.",
        "Backup file could not be opened." to "Impossibile aprire il file di backup.",
        "Backup file could not be read." to "Impossibile leggere il file di backup.",
        "Backup file format is not recognized." to "Formato del file di backup non riconosciuto.",
        "Restore completed: {notes} notes and {checklists} checklists processed." to "Ripristino completato: elaborate {notes} note e {checklists} liste.",
        "Could not restore data." to "Impossibile ripristinare i dati.",
        "Account sync is not available yet. Your notes are currently stored on this device." to "La sincronizzazione dell’account non è ancora disponibile. Le note sono archiviate su questo dispositivo.",
        "Could not add widget. Add Flex Note from your home screen widget list." to "Impossibile aggiungere il widget. Aggiungi Flex Note dall’elenco dei widget della schermata iniziale.",
        "Open the Widgets list on your home screen, then choose Flex Note to add it." to "Apri l’elenco dei widget nella schermata iniziale e scegli Flex Note per aggiungerlo.",
        "Use the + button to create a note, voice note, or checklist." to "Usa il pulsante + per creare una nota, una nota vocale o un elenco.",
        "More apps will be available later." to "Altre app saranno disponibili più avanti.",
        "Checklist could not be saved." to "Impossibile salvare l’elenco.",
        "Unlock note" to "Apri nota",
        "Verify your identity to continue." to "Verifica la tua identità per continuare.",
        "Switch to card view" to "Passa alla vista a schede",
        "Switch to list view" to "Passa alla vista elenco",
        "App Theme" to "Tema dell’app",
        "Sort" to "Ordina",
        "Account sync is not available yet. Your notes are currently stored on this device." to "La sincronizzazione dell’account non è ancora disponibile. Le note sono attualmente salvate su questo dispositivo.",
        "No notes yet" to "Nessuna nota",
        "Tap to start writing" to "Tocca per iniziare a scrivere",
        "No note content" to "Nessun contenuto",
        "Tap to open" to "Tocca per aprire",
        "Notes without a title" to "Nota senza titolo",
        "{count} more notes" to "Altre {count} note",
        "Note reminders" to "Promemoria note",
        "Flex Note Reminder" to "Promemoria Flex Note",
        "It's time to check your note." to "È ora di controllare la tua nota.",
    ),
    mapOf(
        "Notes, ideas, and lists in one place" to "メモ、アイデア、リストをひとつに",
        "Close panel" to "パネルを閉じる",
        "More" to "その他",
        "Voice recording" to "音声録音",
        "Move to Trash" to "ゴミ箱に移動",
        "Export PDF" to "PDFを書き出す",
        "Choose App Theme" to "アプリのテーマを選択",
        "Colors" to "色",
        "Images" to "画像",
        "59 image options" to "画像オプション59件",
        "CANCEL" to "キャンセル",
        "SAVE" to "保存",
        "Editor Background" to "エディターの背景",
        "Select design" to "デザインを選択",
        "APPLY" to "適用",
        "This checklist cannot be restored after deletion." to "このチェックリストは削除後に復元できません。",
        "Background Theme" to "背景テーマ",
        "Write a checklist item…" to "項目を入力…",
        "Add item" to "項目を追加",
        "Remove reminder" to "リマインダーを削除",
        "Notes Saved" to "ノートを保存しました",
        "More options" to "その他のオプション",
        "Clear search" to "検索をクリア",
        "Checklist options" to "チェックリストのオプション",
        "Recording paused" to "録音を一時停止中",
        "Recording audio…" to "音声を録音中…",
        "Record a voice memo and save it on this device." to "音声メモを録音してこの端末に保存します。",
        "Tap Resume to continue recording." to "再開をタップして録音を続けます。",
        "Tap Pause to pause recording." to "一時停止をタップして録音を止めます。",
        "Resume" to "再開",
        "Pause" to "一時停止",
        "Stop" to "停止",
        "Start recording" to "録音開始",
        "Saved recordings" to "保存済みの録音",
        "No recordings yet." to "録音はありません。",
        "Unable to play recording." to "録音を再生できません。",
        "Note / checklist title" to "ノート／リストのタイトル",
        "Sample note content" to "サンプルの内容",
        "Note title" to "ノートのタイトル",
        "OK" to "OK",
        "Version 1.0" to "バージョン 1.0",
        "Checklist item" to "リスト項目",
        "Numbered list" to "番号付きリスト",
        "Bulleted list" to "箇条書き",
        "Done" to "完了",
        "Recording is too short and cannot be saved." to "録音が短すぎるため保存できません。",
        "Pausing a recording requires Android 7.0 or later." to "一時停止には Android 7.0 以降が必要です。",
        "Microphone permission is required to record audio." to "録音にはマイクの許可が必要です。",
        "Recording could not be deleted." to "録音を削除できませんでした。",
        "Exit app" to "もう一度戻るを押して終了",
        "Notes" to "ノート",
        "Archive" to "アーカイブ",
        "Grid view" to "グリッド表示",
        "List view" to "リスト表示",
        "Unarchive" to "アーカイブから戻す",
        "Move out of Archive" to "アーカイブから取り出す",
        "Preview active" to "プレビュー中",
        "Select" to "選択",
        "Theme image" to "テーマ画像",
        "Selected" to "選択済み",
        "Set reminder" to "リマインダーを設定",
        "Back" to "戻る",
        "CHECKLIST" to "チェックリスト",
        "Delete item" to "項目を削除",
        "Move item down" to "項目を下へ移動",
        "Move item up" to "項目を上へ移動",
        "No notes or checklists yet. Tap + to create one." to "ノートやリストはまだありません。＋をタップして作成してください。",
        "Organize everyday thoughts with notes, categories, archives, and checklists." to "ノート、カテゴリ、アーカイブ、リストで日々のアイデアを整理しましょう。",
        "Speak now" to "話してください",
        "Unable to start recording." to "録音を開始できませんでした。",
        "Unable to pause recording." to "録音を一時停止できませんでした。",
        "Unable to resume recording." to "録音を再開できませんでした。",
        "Play recording" to "録音を再生",
        "Stop playback" to "再生を停止",
        "Delete recording" to "録音を削除",
        "Trash" to "ゴミ箱",
        "Sync account" to "アカウントを同期",
        "Back up data" to "データをバックアップ",
        "Restore data" to "データを復元",
        "Widget" to "ウィジェット",
        "Help center" to "ヘルプセンター",
        "Other apps" to "その他のアプリ",
        "Smart Notepad" to "スマートメモ帳",
        "Note could not be saved." to "ノートを保存できませんでした。",
        "Reminder saved but notifications are disabled until permission is granted." to "リマインダーは保存されましたが、通知の許可が有効になるまで通知は表示されません。",
        "Authentication cancelled. Notes remain locked." to "認証がキャンセルされました。ノートはロックされたままです。",
        "Set up a device screen lock before opening locked notes." to "ロックされたノートを開く前に、画面ロックを設定してください。",
        "Device authentication is unavailable." to "端末の認証を利用できません。",
        "Speech recognition is unavailable on this device. Enable Android speech recognition first." to "この端末では音声認識を利用できません。Android の音声認識サービスを有効にしてください。",
        "Could not open speech recognition." to "音声認識を起動できませんでした。",
        "PDF saved." to "PDFを保存しました。",
        "Could not create PDF." to "PDFを作成できませんでした。",
        "Flex Note backup created." to "Flex Note のバックアップを作成しました。",
        "Could not create backup." to "バックアップを作成できませんでした。",
        "Backup file could not be opened." to "バックアップファイルを開けませんでした。",
        "Backup file could not be read." to "バックアップファイルを読み込めませんでした。",
        "Backup file format is not recognized." to "バックアップファイルの形式が認識されません。",
        "Restore completed: {notes} notes and {checklists} checklists processed." to "復元完了：ノート {notes} 件、リスト {checklists} 件を処理しました。",
        "Could not restore data." to "データを復元できませんでした。",
        "Account sync is not available yet. Your notes are currently stored on this device." to "アカウント同期はまだ利用できません。ノートは現在この端末に保存されています。",
        "Could not add widget. Add Flex Note from your home screen widget list." to "ウィジェットを追加できません。ホーム画面のウィジェット一覧から Flex Note を追加してください。",
        "Open the Widgets list on your home screen, then choose Flex Note to add it." to "ホーム画面のウィジェット一覧を開き、Flex Note を選択して追加してください。",
        "Use the + button to create a note, voice note, or checklist." to "+ ボタンからノート、音声メモ、またはリストを作成できます。",
        "More apps will be available later." to "その他のアプリは今後利用可能になります。",
        "Checklist could not be saved." to "リストを保存できませんでした。",
        "Unlock note" to "ノートを開く",
        "Verify your identity to continue." to "続行するには本人確認を行ってください。",
        "Switch to card view" to "カード表示に切り替え",
        "Switch to list view" to "リスト表示に切り替え",
        "App Theme" to "アプリのテーマ",
        "Sort" to "並べ替え",
        "Account sync is not available yet. Your notes are currently stored on this device." to "アカウント同期はまだ利用できません。ノートは現在この端末に保存されています。",
        "No notes yet" to "ノートはまだありません",
        "Tap to start writing" to "タップして書き始める",
        "No note content" to "ノートの内容はありません",
        "Tap to open" to "タップして開く",
        "Notes without a title" to "無題のノート",
        "{count} more notes" to "他 {count} 件のノート",
        "Note reminders" to "ノートのリマインダー",
        "Flex Note Reminder" to "Flex Note リマインダー",
        "It's time to check your note." to "ノートを確認する時間です。",
    ),
    mapOf(
        "Notes, ideas, and lists in one place" to "메모, 아이디어, 목록을 한곳에",
        "Close panel" to "패널 닫기",
        "More" to "더보기",
        "Voice recording" to "음성 녹음",
        "Move to Trash" to "휴지통으로 이동",
        "Export PDF" to "PDF 내보내기",
        "Choose App Theme" to "앱 테마 선택",
        "Colors" to "색상",
        "Images" to "이미지",
        "59 image options" to "이미지 옵션 59개",
        "CANCEL" to "취소",
        "SAVE" to "저장",
        "Editor Background" to "편집기 배경",
        "Select design" to "디자인 선택",
        "APPLY" to "적용",
        "This checklist cannot be restored after deletion." to "이 체크리스트는 삭제 후 복원할 수 없습니다.",
        "Background Theme" to "배경 테마",
        "Write a checklist item…" to "체크리스트 항목 입력…",
        "Add item" to "항목 추가",
        "Remove reminder" to "알림 제거",
        "Notes Saved" to "메모 저장됨",
        "More options" to "더 많은 옵션",
        "Clear search" to "검색 지우기",
        "Checklist options" to "체크리스트 옵션",
        "Recording paused" to "녹음 일시중지",
        "Recording audio…" to "오디오 녹음 중…",
        "Record a voice memo and save it on this device." to "음성 메모를 녹음하여 이 기기에 저장하세요.",
        "Tap Resume to continue recording." to "재개를 눌러 녹음을 계속하세요.",
        "Tap Pause to pause recording." to "일시중지를 눌러 녹음을 멈추세요.",
        "Resume" to "재개",
        "Pause" to "일시중지",
        "Stop" to "중지",
        "Start recording" to "녹음 시작",
        "Saved recordings" to "저장된 녹음",
        "No recordings yet." to "녹음이 없습니다.",
        "Unable to play recording." to "녹음을 재생할 수 없습니다.",
        "Note / checklist title" to "메모/체크리스트 제목",
        "Sample note content" to "샘플 내용",
        "Note title" to "메모 제목",
        "OK" to "확인",
        "Version 1.0" to "버전 1.0",
        "Checklist item" to "체크리스트 항목",
        "Numbered list" to "번호 목록",
        "Bulleted list" to "글머리 기호 목록",
        "Done" to "완료",
        "Recording is too short and cannot be saved." to "녹음이 너무 짧아 저장할 수 없습니다.",
        "Pausing a recording requires Android 7.0 or later." to "일시 중지하려면 Android 7.0 이상이 필요합니다.",
        "Microphone permission is required to record audio." to "오디오 녹음에는 마이크 권한이 필요합니다.",
        "Recording could not be deleted." to "녹음을 삭제할 수 없습니다.",
        "Exit app" to "뒤로를 한 번 더 눌러 종료",
        "Notes" to "메모",
        "Archive" to "보관함",
        "Grid view" to "그리드 보기",
        "List view" to "목록 보기",
        "Unarchive" to "보관함에서 꺼내기",
        "Move out of Archive" to "보관함에서 꺼내기",
        "Preview active" to "미리보기 활성",
        "Select" to "선택",
        "Theme image" to "테마 이미지",
        "Selected" to "선택됨",
        "Set reminder" to "알림 설정",
        "Back" to "뒤로",
        "CHECKLIST" to "체크리스트",
        "Delete item" to "항목 삭제",
        "Move item down" to "항목 아래로 이동",
        "Move item up" to "항목 위로 이동",
        "No notes or checklists yet. Tap + to create one." to "아직 메모나 체크리스트가 없습니다. +를 눌러 만드세요.",
        "Organize everyday thoughts with notes, categories, archives, and checklists." to "메모, 카테고리, 보관함, 체크리스트로 일상의 생각을 정리하세요.",
        "Speak now" to "말씀하세요",
        "Unable to start recording." to "녹음을 시작할 수 없습니다.",
        "Unable to pause recording." to "녹음을 일시 중지할 수 없습니다.",
        "Unable to resume recording." to "녹음을 다시 시작할 수 없습니다.",
        "Play recording" to "녹음 재생",
        "Stop playback" to "재생 중지",
        "Delete recording" to "녹음 삭제",
        "Trash" to "휴지통",
        "Sync account" to "계정 동기화",
        "Back up data" to "데이터 백업",
        "Restore data" to "데이터 복원",
        "Widget" to "위젯",
        "Help center" to "도움말 센터",
        "Other apps" to "다른 앱",
        "Smart Notepad" to "스마트 메모장",
        "Note could not be saved." to "메모를 저장할 수 없습니다.",
        "Reminder saved but notifications are disabled until permission is granted." to "알림이 저장되었지만 알림 권한을 허용할 때까지 알림이 표시되지 않습니다.",
        "Authentication cancelled. Notes remain locked." to "인증이 취소되었습니다. 메모는 계속 잠겨 있습니다.",
        "Set up a device screen lock before opening locked notes." to "잠긴 메모를 열기 전에 기기 화면 잠금을 설정하세요.",
        "Device authentication is unavailable." to "기기 인증을 사용할 수 없습니다.",
        "Speech recognition is unavailable on this device. Enable Android speech recognition first." to "이 기기에서는 음성 인식을 사용할 수 없습니다. Android 음성 인식 서비스를 먼저 활성화하세요.",
        "Could not open speech recognition." to "음성 인식을 열 수 없습니다.",
        "PDF saved." to "PDF가 저장되었습니다.",
        "Could not create PDF." to "PDF를 만들 수 없습니다.",
        "Flex Note backup created." to "Flex Note 백업이 생성되었습니다.",
        "Could not create backup." to "백업을 만들 수 없습니다.",
        "Backup file could not be opened." to "백업 파일을 열 수 없습니다.",
        "Backup file could not be read." to "백업 파일을 읽을 수 없습니다.",
        "Backup file format is not recognized." to "백업 파일 형식을 인식할 수 없습니다.",
        "Restore completed: {notes} notes and {checklists} checklists processed." to "복원 완료: 메모 {notes}개와 체크리스트 {checklists}개를 처리했습니다.",
        "Could not restore data." to "데이터를 복원할 수 없습니다.",
        "Account sync is not available yet. Your notes are currently stored on this device." to "계정 동기화는 아직 사용할 수 없습니다. 메모는 현재 이 기기에 저장되어 있습니다.",
        "Could not add widget. Add Flex Note from your home screen widget list." to "위젯을 추가할 수 없습니다. 홈 화면의 위젯 목록에서 Flex Note를 추가하세요.",
        "Open the Widgets list on your home screen, then choose Flex Note to add it." to "홈 화면에서 위젯 목록을 열고 Flex Note를 선택하여 추가하세요.",
        "Use the + button to create a note, voice note, or checklist." to "+ 버튼을 사용해 메모, 음성 메모 또는 체크리스트를 만드세요.",
        "More apps will be available later." to "다른 앱은 추후 제공됩니다.",
        "Checklist could not be saved." to "체크리스트를 저장할 수 없습니다.",
        "Unlock note" to "메모 열기",
        "Verify your identity to continue." to "계속하려면 본인 인증을 하세요.",
        "Switch to card view" to "카드 보기로 전환",
        "Switch to list view" to "목록 보기로 전환",
        "App Theme" to "앱 테마",
        "Sort" to "정렬",
        "Account sync is not available yet. Your notes are currently stored on this device." to "계정 동기화는 아직 사용할 수 없습니다. 메모는 현재 이 기기에 저장되어 있습니다.",
        "No notes yet" to "아직 메모가 없습니다",
        "Tap to start writing" to "탭하여 작성을 시작하세요",
        "No note content" to "메모 내용이 없습니다",
        "Tap to open" to "탭하여 열기",
        "Notes without a title" to "제목 없는 메모",
        "{count} more notes" to "메모 {count}개 더",
        "Note reminders" to "메모 알림",
        "Flex Note Reminder" to "Flex Note 알림",
        "It's time to check your note." to "메모를 확인할 시간입니다.",
    ),
    mapOf(
        "Notes, ideas, and lists in one place" to "笔记、想法和清单尽在一处",
        "Close panel" to "关闭面板",
        "More" to "更多",
        "Voice recording" to "语音录制",
        "Move to Trash" to "移至回收站",
        "Export PDF" to "导出 PDF",
        "Choose App Theme" to "选择应用主题",
        "Colors" to "颜色",
        "Images" to "图片",
        "59 image options" to "59 个图片选项",
        "CANCEL" to "取消",
        "SAVE" to "保存",
        "Editor Background" to "编辑器背景",
        "Select design" to "选择设计",
        "APPLY" to "应用",
        "This checklist cannot be restored after deletion." to "删除后无法恢复此清单。",
        "Background Theme" to "背景主题",
        "Write a checklist item…" to "输入清单项目…",
        "Add item" to "添加项目",
        "Remove reminder" to "移除提醒",
        "Notes Saved" to "笔记已保存",
        "More options" to "更多选项",
        "Clear search" to "清除搜索",
        "Checklist options" to "清单选项",
        "Recording paused" to "录音已暂停",
        "Recording audio…" to "正在录音…",
        "Record a voice memo and save it on this device." to "录制语音备忘并保存到此设备。",
        "Tap Resume to continue recording." to "点击继续以继续录音。",
        "Tap Pause to pause recording." to "点击暂停以暂停录音。",
        "Resume" to "继续",
        "Pause" to "暂停",
        "Stop" to "停止",
        "Start recording" to "开始录音",
        "Saved recordings" to "已保存的录音",
        "No recordings yet." to "暂无录音。",
        "Unable to play recording." to "无法播放录音。",
        "Note / checklist title" to "笔记/清单标题",
        "Sample note content" to "示例内容",
        "Note title" to "笔记标题",
        "OK" to "确定",
        "Version 1.0" to "版本 1.0",
        "Checklist item" to "清单项目",
        "Numbered list" to "编号列表",
        "Bulleted list" to "项目符号列表",
        "Done" to "完成",
        "Recording is too short and cannot be saved." to "录音时间太短，无法保存。",
        "Pausing a recording requires Android 7.0 or later." to "暂停录音需要 Android 7.0 或更高版本。",
        "Microphone permission is required to record audio." to "录音需要麦克风权限。",
        "Recording could not be deleted." to "无法删除录音。",
        "Exit app" to "再次按返回键退出",
        "Notes" to "笔记",
        "Archive" to "归档",
        "Grid view" to "网格视图",
        "List view" to "列表视图",
        "Unarchive" to "取消归档",
        "Move out of Archive" to "移出归档",
        "Preview active" to "预览已启用",
        "Select" to "选择",
        "Theme image" to "主题图片",
        "Selected" to "已选择",
        "Set reminder" to "设置提醒",
        "Back" to "返回",
        "CHECKLIST" to "清单",
        "Delete item" to "删除项目",
        "Move item down" to "下移项目",
        "Move item up" to "上移项目",
        "No notes or checklists yet. Tap + to create one." to "还没有笔记或清单。点击 + 创建一个。",
        "Organize everyday thoughts with notes, categories, archives, and checklists." to "使用笔记、分类、归档和清单整理日常想法。",
        "Speak now" to "请说话",
        "Unable to start recording." to "无法开始录音。",
        "Unable to pause recording." to "无法暂停录音。",
        "Unable to resume recording." to "无法继续录音。",
        "Play recording" to "播放录音",
        "Stop playback" to "停止播放",
        "Delete recording" to "删除录音",
        "Trash" to "回收站",
        "Sync account" to "同步账户",
        "Back up data" to "备份数据",
        "Restore data" to "恢复数据",
        "Widget" to "小组件",
        "Help center" to "帮助中心",
        "Other apps" to "更多应用",
        "Smart Notepad" to "智能记事本",
        "Note could not be saved." to "无法保存笔记。",
        "Reminder saved but notifications are disabled until permission is granted." to "提醒已保存，但在授予通知权限之前，通知不会显示。",
        "Authentication cancelled. Notes remain locked." to "身份验证已取消。笔记仍处于锁定状态。",
        "Set up a device screen lock before opening locked notes." to "打开锁定笔记前，请先设置设备屏幕锁。",
        "Device authentication is unavailable." to "设备身份验证不可用。",
        "Speech recognition is unavailable on this device. Enable Android speech recognition first." to "此设备无法使用语音识别。请先启用 Android 语音识别服务。",
        "Could not open speech recognition." to "无法打开语音识别。",
        "PDF saved." to "PDF 已保存。",
        "Could not create PDF." to "无法创建 PDF。",
        "Flex Note backup created." to "Flex Note 备份已创建。",
        "Could not create backup." to "无法创建备份。",
        "Backup file could not be opened." to "无法打开备份文件。",
        "Backup file could not be read." to "无法读取备份文件。",
        "Backup file format is not recognized." to "无法识别备份文件格式。",
        "Restore completed: {notes} notes and {checklists} checklists processed." to "恢复完成：已处理 {notes} 条笔记和 {checklists} 个清单。",
        "Could not restore data." to "无法恢复数据。",
        "Account sync is not available yet. Your notes are currently stored on this device." to "账户同步功能尚未提供。您的笔记目前保存在此设备上。",
        "Could not add widget. Add Flex Note from your home screen widget list." to "无法添加小组件。请从主屏幕的小组件列表添加 Flex Note。",
        "Open the Widgets list on your home screen, then choose Flex Note to add it." to "打开主屏幕的小组件列表，然后选择 Flex Note 进行添加。",
        "Use the + button to create a note, voice note, or checklist." to "点击 + 按钮创建笔记、语音笔记或清单。",
        "More apps will be available later." to "更多应用将在稍后推出。",
        "Checklist could not be saved." to "无法保存清单。",
        "Unlock note" to "打开笔记",
        "Verify your identity to continue." to "请验证身份以继续。",
        "Switch to card view" to "切换到卡片视图",
        "Switch to list view" to "切换到列表视图",
        "App Theme" to "应用主题",
        "Sort" to "排序",
        "Account sync is not available yet. Your notes are currently stored on this device." to "账户同步功能尚未提供。您的笔记目前保存在此设备上。",
        "No notes yet" to "暂无笔记",
        "Tap to start writing" to "点击开始编写",
        "No note content" to "笔记没有内容",
        "Tap to open" to "点击打开",
        "Notes without a title" to "无标题笔记",
        "{count} more notes" to "另有 {count} 条笔记",
        "Note reminders" to "笔记提醒",
        "Flex Note Reminder" to "Flex Note 提醒",
        "It's time to check your note." to "该查看您的笔记了。",
    ),
    mapOf(
        "Notes, ideas, and lists in one place" to "ملاحظات وأفكار وقوائم في مكان واحد",
        "Close panel" to "إغلاق اللوحة",
        "More" to "المزيد",
        "Voice recording" to "تسجيل صوتي",
        "Move to Trash" to "نقل إلى سلة المهملات",
        "Export PDF" to "تصدير PDF",
        "Choose App Theme" to "اختر سمة التطبيق",
        "Colors" to "الألوان",
        "Images" to "الصور",
        "59 image options" to "59 خيارًا للصور",
        "CANCEL" to "إلغاء",
        "SAVE" to "حفظ",
        "Editor Background" to "خلفية المحرر",
        "Select design" to "اختر التصميم",
        "APPLY" to "تطبيق",
        "This checklist cannot be restored after deletion." to "لا يمكن استعادة هذه القائمة بعد حذفها.",
        "Background Theme" to "سمة الخلفية",
        "Write a checklist item…" to "اكتب عنصرًا…",
        "Add item" to "إضافة عنصر",
        "Remove reminder" to "إزالة التذكير",
        "Notes Saved" to "تم حفظ الملاحظات",
        "More options" to "خيارات إضافية",
        "Clear search" to "مسح البحث",
        "Checklist options" to "خيارات القائمة",
        "Recording paused" to "تم إيقاف التسجيل مؤقتًا",
        "Recording audio…" to "جارٍ تسجيل الصوت…",
        "Record a voice memo and save it on this device." to "سجّل مذكرة صوتية واحفظها على هذا الجهاز.",
        "Tap Resume to continue recording." to "اضغط على استئناف لمتابعة التسجيل.",
        "Tap Pause to pause recording." to "اضغط على إيقاف مؤقت لتعليق التسجيل.",
        "Resume" to "استئناف",
        "Pause" to "إيقاف مؤقت",
        "Stop" to "إيقاف",
        "Start recording" to "بدء التسجيل",
        "Saved recordings" to "التسجيلات المحفوظة",
        "No recordings yet." to "لا توجد تسجيلات بعد.",
        "Unable to play recording." to "تعذّر تشغيل التسجيل.",
        "Note / checklist title" to "عنوان الملاحظة / القائمة",
        "Sample note content" to "محتوى تجريبي",
        "Note title" to "عنوان الملاحظة",
        "OK" to "موافق",
        "Version 1.0" to "الإصدار 1.0",
        "Checklist item" to "عنصر القائمة",
        "Numbered list" to "قائمة مرقمة",
        "Bulleted list" to "قائمة نقطية",
        "Done" to "تم",
        "Recording is too short and cannot be saved." to "التسجيل قصير جدًا ولا يمكن حفظه.",
        "Pausing a recording requires Android 7.0 or later." to "يتطلب الإيقاف المؤقت Android 7.0 أو أحدث.",
        "Microphone permission is required to record audio." to "يلزم إذن الميكروفون لتسجيل الصوت.",
        "Recording could not be deleted." to "تعذر حذف التسجيل.",
        "Exit app" to "اضغط على رجوع مرة أخرى للخروج",
        "Notes" to "الملاحظات",
        "Archive" to "الأرشيف",
        "Grid view" to "عرض الشبكة",
        "List view" to "عرض القائمة",
        "Unarchive" to "إلغاء الأرشفة",
        "Move out of Archive" to "إخراج من الأرشيف",
        "Preview active" to "المعاينة نشطة",
        "Select" to "اختيار",
        "Theme image" to "صورة السمة",
        "Selected" to "محدد",
        "Set reminder" to "تعيين تذكير",
        "Back" to "رجوع",
        "CHECKLIST" to "قائمة التحقق",
        "Delete item" to "حذف العنصر",
        "Move item down" to "نقل العنصر لأسفل",
        "Move item up" to "نقل العنصر لأعلى",
        "No notes or checklists yet. Tap + to create one." to "لا توجد ملاحظات أو قوائم بعد. اضغط على + لإنشاء واحدة.",
        "Organize everyday thoughts with notes, categories, archives, and checklists." to "نظّم أفكارك اليومية باستخدام الملاحظات والفئات والأرشيف والقوائم.",
        "Speak now" to "تحدث الآن",
        "Unable to start recording." to "تعذر بدء التسجيل.",
        "Unable to pause recording." to "تعذر إيقاف التسجيل مؤقتًا.",
        "Unable to resume recording." to "تعذر استئناف التسجيل.",
        "Play recording" to "تشغيل التسجيل",
        "Stop playback" to "إيقاف التشغيل",
        "Delete recording" to "حذف التسجيل",
        "Trash" to "سلة المهملات",
        "Sync account" to "مزامنة الحساب",
        "Back up data" to "نسخ البيانات احتياطيًا",
        "Restore data" to "استعادة البيانات",
        "Widget" to "الأداة",
        "Help center" to "مركز المساعدة",
        "Other apps" to "تطبيقات أخرى",
        "Smart Notepad" to "دفتر ملاحظات ذكي",
        "Note could not be saved." to "تعذر حفظ الملاحظة.",
        "Reminder saved but notifications are disabled until permission is granted." to "تم حفظ التذكير، لكن الإشعارات ستظل مخفية حتى يتم منح الإذن.",
        "Authentication cancelled. Notes remain locked." to "تم إلغاء المصادقة. لا تزال الملاحظات مقفلة.",
        "Set up a device screen lock before opening locked notes." to "قم بإعداد قفل شاشة الجهاز قبل فتح الملاحظات المقفلة.",
        "Device authentication is unavailable." to "مصادقة الجهاز غير متاحة.",
        "Speech recognition is unavailable on this device. Enable Android speech recognition first." to "التعرف على الكلام غير متاح على هذا الجهاز. فعّل خدمة التعرف على الكلام في Android أولًا.",
        "Could not open speech recognition." to "تعذر فتح التعرف على الكلام.",
        "PDF saved." to "تم حفظ PDF.",
        "Could not create PDF." to "تعذر إنشاء PDF.",
        "Flex Note backup created." to "تم إنشاء نسخة Flex Note الاحتياطية.",
        "Could not create backup." to "تعذر إنشاء النسخة الاحتياطية.",
        "Backup file could not be opened." to "تعذر فتح ملف النسخة الاحتياطية.",
        "Backup file could not be read." to "تعذر قراءة ملف النسخة الاحتياطية.",
        "Backup file format is not recognized." to "تنسيق ملف النسخة الاحتياطية غير معروف.",
        "Restore completed: {notes} notes and {checklists} checklists processed." to "اكتملت الاستعادة: تمت معالجة {notes} ملاحظات و{checklists} قوائم.",
        "Could not restore data." to "تعذرت استعادة البيانات.",
        "Account sync is not available yet. Your notes are currently stored on this device." to "مزامنة الحساب غير متاحة بعد. ملاحظاتك محفوظة حاليًا على هذا الجهاز.",
        "Could not add widget. Add Flex Note from your home screen widget list." to "تعذرت إضافة الأداة. أضف Flex Note من قائمة الأدوات في الشاشة الرئيسية.",
        "Open the Widgets list on your home screen, then choose Flex Note to add it." to "افتح قائمة الأدوات في الشاشة الرئيسية واختر Flex Note لإضافته.",
        "Use the + button to create a note, voice note, or checklist." to "استخدم زر + لإنشاء ملاحظة أو ملاحظة صوتية أو قائمة تحقق.",
        "More apps will be available later." to "ستتوفر تطبيقات أخرى لاحقًا.",
        "Checklist could not be saved." to "تعذر حفظ القائمة.",
        "Unlock note" to "فتح الملاحظة",
        "Verify your identity to continue." to "تحقق من هويتك للمتابعة.",
        "Switch to card view" to "التبديل إلى عرض البطاقات",
        "Switch to list view" to "التبديل إلى عرض القائمة",
        "App Theme" to "سمة التطبيق",
        "Sort" to "ترتيب",
        "Account sync is not available yet. Your notes are currently stored on this device." to "مزامنة الحساب غير متاحة بعد. ملاحظاتك محفوظة حاليًا على هذا الجهاز.",
        "No notes yet" to "لا توجد ملاحظات بعد",
        "Tap to start writing" to "اضغط لبدء الكتابة",
        "No note content" to "لا يوجد محتوى للملاحظة",
        "Tap to open" to "اضغط للفتح",
        "Notes without a title" to "ملاحظة بلا عنوان",
        "{count} more notes" to "{count} ملاحظات أخرى",
        "Note reminders" to "تذكيرات الملاحظات",
        "Flex Note Reminder" to "تذكير Flex Note",
        "It's time to check your note." to "حان وقت مراجعة ملاحظتك.",
    ),
    mapOf(
        "Notes, ideas, and lists in one place" to "नोट्स, विचार और सूचियाँ एक ही जगह",
        "Close panel" to "पैनल बंद करें",
        "More" to "और",
        "Voice recording" to "वॉइस रिकॉर्डिंग",
        "Move to Trash" to "ट्रैश में भेजें",
        "Export PDF" to "PDF निर्यात करें",
        "Choose App Theme" to "ऐप थीम चुनें",
        "Colors" to "रंग",
        "Images" to "छवियाँ",
        "59 image options" to "59 छवि विकल्प",
        "CANCEL" to "रद्द करें",
        "SAVE" to "सहेजें",
        "Editor Background" to "एडिटर पृष्ठभूमि",
        "Select design" to "डिज़ाइन चुनें",
        "APPLY" to "लागू करें",
        "This checklist cannot be restored after deletion." to "हटाने के बाद इस सूची को पुनर्स्थापित नहीं किया जा सकता।",
        "Background Theme" to "पृष्ठभूमि थीम",
        "Write a checklist item…" to "सूची आइटम लिखें…",
        "Add item" to "आइटम जोड़ें",
        "Remove reminder" to "रिमाइंडर हटाएँ",
        "Notes Saved" to "नोट्स सहेजे गए",
        "More options" to "अधिक विकल्प",
        "Clear search" to "खोज साफ़ करें",
        "Checklist options" to "सूची विकल्प",
        "Recording paused" to "रिकॉर्डिंग रुकी हुई है",
        "Recording audio…" to "ऑडियो रिकॉर्ड हो रहा है…",
        "Record a voice memo and save it on this device." to "वॉइस मेमो रिकॉर्ड करें और इस डिवाइस पर सहेजें।",
        "Tap Resume to continue recording." to "जारी रखने के लिए फिर से शुरू करें पर टैप करें।",
        "Tap Pause to pause recording." to "रोकने के लिए पॉज़ पर टैप करें।",
        "Resume" to "फिर शुरू करें",
        "Pause" to "रोकें",
        "Stop" to "बंद करें",
        "Start recording" to "रिकॉर्डिंग शुरू करें",
        "Saved recordings" to "सहेजी गई रिकॉर्डिंग",
        "No recordings yet." to "अभी कोई रिकॉर्डिंग नहीं।",
        "Unable to play recording." to "रिकॉर्डिंग नहीं चला सकते।",
        "Note / checklist title" to "नोट/सूची शीर्षक",
        "Sample note content" to "नमूना सामग्री",
        "Note title" to "नोट शीर्षक",
        "OK" to "ठीक है",
        "Version 1.0" to "संस्करण 1.0",
        "Checklist item" to "सूची आइटम",
        "Numbered list" to "क्रमांकित सूची",
        "Bulleted list" to "बुलेट सूची",
        "Done" to "हो गया",
        "Recording is too short and cannot be saved." to "रिकॉर्डिंग बहुत छोटी है और सहेजी नहीं जा सकती।",
        "Pausing a recording requires Android 7.0 or later." to "रिकॉर्डिंग रोकने के लिए Android 7.0 या नया चाहिए।",
        "Microphone permission is required to record audio." to "ऑडियो रिकॉर्ड करने के लिए माइक्रोफ़ोन अनुमति आवश्यक है।",
        "Recording could not be deleted." to "रिकॉर्डिंग हटाई नहीं जा सकी।",
        "Exit app" to "फिर से वापस दबाकर बाहर निकलें",
        "Notes" to "नोट्स",
        "Archive" to "आर्काइव",
        "Grid view" to "ग्रिड दृश्य",
        "List view" to "सूची दृश्य",
        "Unarchive" to "आर्काइव से निकालें",
        "Move out of Archive" to "आर्काइव से बाहर करें",
        "Preview active" to "पूर्वावलोकन सक्रिय",
        "Select" to "चुनें",
        "Theme image" to "थीम छवि",
        "Selected" to "चयनित",
        "Set reminder" to "रिमाइंडर सेट करें",
        "Back" to "वापस",
        "CHECKLIST" to "चेकलिस्ट",
        "Delete item" to "आइटम हटाएँ",
        "Move item down" to "आइटम नीचे ले जाएँ",
        "Move item up" to "आइटम ऊपर ले जाएँ",
        "No notes or checklists yet. Tap + to create one." to "अभी कोई नोट या सूची नहीं है। बनाने के लिए + दबाएँ।",
        "Organize everyday thoughts with notes, categories, archives, and checklists." to "नोट्स, श्रेणियों, आर्काइव और सूचियों के साथ रोज़मर्रा के विचार व्यवस्थित करें।",
        "Speak now" to "अभी बोलें",
        "Unable to start recording." to "रिकॉर्डिंग शुरू नहीं हो सकी।",
        "Unable to pause recording." to "रिकॉर्डिंग रोकी नहीं जा सकी।",
        "Unable to resume recording." to "रिकॉर्डिंग फिर शुरू नहीं हो सकी।",
        "Play recording" to "रिकॉर्डिंग चलाएँ",
        "Stop playback" to "प्लेबैक रोकें",
        "Delete recording" to "रिकॉर्डिंग हटाएँ",
        "Trash" to "ट्रैश",
        "Sync account" to "खाता सिंक करें",
        "Back up data" to "डेटा बैकअप लें",
        "Restore data" to "डेटा पुनर्स्थापित करें",
        "Widget" to "विजेट",
        "Help center" to "सहायता केंद्र",
        "Other apps" to "अन्य ऐप्स",
        "Smart Notepad" to "स्मार्ट नोटपैड",
        "Note could not be saved." to "नोट सहेजा नहीं जा सका।",
        "Reminder saved but notifications are disabled until permission is granted." to "रिमाइंडर सहेजा गया है, लेकिन अनुमति मिलने तक सूचनाएँ दिखाई नहीं देंगी।",
        "Authentication cancelled. Notes remain locked." to "प्रमाणीकरण रद्द किया गया। नोट लॉक रहेंगे।",
        "Set up a device screen lock before opening locked notes." to "लॉक किए गए नोट खोलने से पहले डिवाइस स्क्रीन लॉक सेट करें।",
        "Device authentication is unavailable." to "डिवाइस प्रमाणीकरण उपलब्ध नहीं है।",
        "Speech recognition is unavailable on this device. Enable Android speech recognition first." to "इस डिवाइस पर वॉइस रिकग्निशन उपलब्ध नहीं है। पहले Android वॉइस रिकग्निशन सेवा चालू करें।",
        "Could not open speech recognition." to "वॉइस रिकग्निशन नहीं खुल सका।",
        "PDF saved." to "PDF सहेज लिया गया।",
        "Could not create PDF." to "PDF नहीं बनाया जा सका।",
        "Flex Note backup created." to "Flex Note बैकअप बनाया गया।",
        "Could not create backup." to "बैकअप नहीं बनाया जा सका।",
        "Backup file could not be opened." to "बैकअप फ़ाइल नहीं खुल सकी।",
        "Backup file could not be read." to "बैकअप फ़ाइल पढ़ी नहीं जा सकी।",
        "Backup file format is not recognized." to "बैकअप फ़ाइल का प्रारूप पहचाना नहीं गया।",
        "Restore completed: {notes} notes and {checklists} checklists processed." to "पुनर्स्थापना पूरी: {notes} नोट और {checklists} सूचियाँ संसाधित की गईं।",
        "Could not restore data." to "डेटा पुनर्स्थापित नहीं किया जा सका।",
        "Account sync is not available yet. Your notes are currently stored on this device." to "खाता सिंक अभी उपलब्ध नहीं है। आपके नोट अभी इस डिवाइस पर सहेजे गए हैं।",
        "Could not add widget. Add Flex Note from your home screen widget list." to "विजेट नहीं जोड़ा जा सका। होम स्क्रीन की विजेट सूची से Flex Note जोड़ें।",
        "Open the Widgets list on your home screen, then choose Flex Note to add it." to "होम स्क्रीन पर विजेट सूची खोलें और Flex Note चुनकर जोड़ें।",
        "Use the + button to create a note, voice note, or checklist." to "+ बटन से नोट, वॉइस नोट या चेकलिस्ट बनाएँ।",
        "More apps will be available later." to "अन्य ऐप जल्द उपलब्ध होंगे।",
        "Checklist could not be saved." to "चेकलिस्ट सहेजी नहीं जा सकी।",
        "Unlock note" to "नोट खोलें",
        "Verify your identity to continue." to "जारी रखने के लिए अपनी पहचान सत्यापित करें।",
        "Switch to card view" to "कार्ड दृश्य पर जाएँ",
        "Switch to list view" to "सूची दृश्य पर जाएँ",
        "App Theme" to "ऐप थीम",
        "Sort" to "क्रमबद्ध करें",
        "Account sync is not available yet. Your notes are currently stored on this device." to "खाता सिंक अभी उपलब्ध नहीं है। आपके नोट अभी इस डिवाइस पर सहेजे गए हैं।",
        "No notes yet" to "अभी कोई नोट नहीं",
        "Tap to start writing" to "लिखना शुरू करने के लिए टैप करें",
        "No note content" to "नोट में कोई सामग्री नहीं",
        "Tap to open" to "खोलने के लिए टैप करें",
        "Notes without a title" to "बिना शीर्षक का नोट",
        "{count} more notes" to "{count} और नोट",
        "Note reminders" to "नोट रिमाइंडर",
        "Flex Note Reminder" to "Flex Note रिमाइंडर",
        "It's time to check your note." to "अपने नोट को देखने का समय है।",
    ),
    mapOf(
        "Notes, ideas, and lists in one place" to "Notlar, fikirler ve listeler tek yerde",
        "Close panel" to "Paneli kapat",
        "More" to "Daha fazla",
        "Voice recording" to "Ses kaydı",
        "Move to Trash" to "Çöp kutusuna taşı",
        "Export PDF" to "PDF dışa aktar",
        "Choose App Theme" to "Uygulama temasını seç",
        "Colors" to "Renkler",
        "Images" to "Görseller",
        "59 image options" to "59 görsel seçeneği",
        "CANCEL" to "İPTAL",
        "SAVE" to "KAYDET",
        "Editor Background" to "Düzenleyici arka planı",
        "Select design" to "Tasarım seç",
        "APPLY" to "UYGULA",
        "This checklist cannot be restored after deletion." to "Bu kontrol listesi silindikten sonra geri yüklenemez.",
        "Background Theme" to "Arka plan teması",
        "Write a checklist item…" to "Bir liste öğesi yaz…",
        "Add item" to "Öğe ekle",
        "Remove reminder" to "Hatırlatıcıyı kaldır",
        "Notes Saved" to "Notlar kaydedildi",
        "More options" to "Diğer seçenekler",
        "Clear search" to "Aramayı temizle",
        "Checklist options" to "Liste seçenekleri",
        "Recording paused" to "Kayıt duraklatıldı",
        "Recording audio…" to "Ses kaydediliyor…",
        "Record a voice memo and save it on this device." to "Sesli not kaydedin ve bu cihaza kaydedin.",
        "Tap Resume to continue recording." to "Devam etmek için Sürdür'e dokunun.",
        "Tap Pause to pause recording." to "Duraklatmak için Duraklat'a dokunun.",
        "Resume" to "Sürdür",
        "Pause" to "Duraklat",
        "Stop" to "Durdur",
        "Start recording" to "Kaydı başlat",
        "Saved recordings" to "Kaydedilen kayıtlar",
        "No recordings yet." to "Henüz kayıt yok.",
        "Unable to play recording." to "Kayıt oynatılamıyor.",
        "Note / checklist title" to "Not / liste başlığı",
        "Sample note content" to "Örnek içerik",
        "Note title" to "Not başlığı",
        "OK" to "Tamam",
        "Version 1.0" to "Sürüm 1.0",
        "Checklist item" to "Liste öğesi",
        "Numbered list" to "Numaralı liste",
        "Bulleted list" to "Madde işaretli liste",
        "Done" to "Bitti",
        "Recording is too short and cannot be saved." to "Kayıt çok kısa olduğu için kaydedilemiyor.",
        "Pausing a recording requires Android 7.0 or later." to "Duraklatma için Android 7.0 veya üzeri gerekir.",
        "Microphone permission is required to record audio." to "Ses kaydı için mikrofon izni gerekir.",
        "Recording could not be deleted." to "Kayıt silinemedi.",
        "Exit app" to "Çıkmak için geri tuşuna tekrar basın",
        "Notes" to "Notlar",
        "Archive" to "Arşiv",
        "Grid view" to "Izgara görünümü",
        "List view" to "Liste görünümü",
        "Unarchive" to "Arşivden çıkar",
        "Move out of Archive" to "Arşivden çıkar",
        "Preview active" to "Önizleme etkin",
        "Select" to "Seç",
        "Theme image" to "Tema görseli",
        "Selected" to "Seçildi",
        "Set reminder" to "Hatırlatıcı ayarla",
        "Back" to "Geri",
        "CHECKLIST" to "KONTROL LİSTESİ",
        "Delete item" to "Öğeyi sil",
        "Move item down" to "Öğeyi aşağı taşı",
        "Move item up" to "Öğeyi yukarı taşı",
        "No notes or checklists yet. Tap + to create one." to "Henüz not veya liste yok. Oluşturmak için + simgesine dokunun.",
        "Organize everyday thoughts with notes, categories, archives, and checklists." to "Notlar, kategoriler, arşiv ve listelerle günlük düşüncelerinizi düzenleyin.",
        "Speak now" to "Şimdi konuşun",
        "Unable to start recording." to "Kayıt başlatılamadı.",
        "Unable to pause recording." to "Kayıt duraklatılamadı.",
        "Unable to resume recording." to "Kayıt sürdürülemedi.",
        "Play recording" to "Kaydı oynat",
        "Stop playback" to "Oynatmayı durdur",
        "Delete recording" to "Kaydı sil",
        "Trash" to "Çöp Kutusu",
        "Sync account" to "Hesabı eşitle",
        "Back up data" to "Verileri yedekle",
        "Restore data" to "Verileri geri yükle",
        "Widget" to "Widget",
        "Help center" to "Yardım merkezi",
        "Other apps" to "Diğer uygulamalar",
        "Smart Notepad" to "Akıllı not defteri",
        "Note could not be saved." to "Not kaydedilemedi.",
        "Reminder saved but notifications are disabled until permission is granted." to "Hatırlatıcı kaydedildi ancak izin verilene kadar bildirimler gösterilmeyecek.",
        "Authentication cancelled. Notes remain locked." to "Kimlik doğrulama iptal edildi. Notlar kilitli kalacak.",
        "Set up a device screen lock before opening locked notes." to "Kilitli notları açmadan önce cihaz ekran kilidini ayarlayın.",
        "Device authentication is unavailable." to "Cihaz kimlik doğrulaması kullanılamıyor.",
        "Speech recognition is unavailable on this device. Enable Android speech recognition first." to "Bu cihazda konuşma tanıma kullanılamıyor. Önce Android konuşma tanıma hizmetini etkinleştirin.",
        "Could not open speech recognition." to "Konuşma tanıma açılamadı.",
        "PDF saved." to "PDF kaydedildi.",
        "Could not create PDF." to "PDF oluşturulamadı.",
        "Flex Note backup created." to "Flex Note yedeği oluşturuldu.",
        "Could not create backup." to "Yedek oluşturulamadı.",
        "Backup file could not be opened." to "Yedek dosyası açılamadı.",
        "Backup file could not be read." to "Yedek dosyası okunamadı.",
        "Backup file format is not recognized." to "Yedek dosyası biçimi tanınmıyor.",
        "Restore completed: {notes} notes and {checklists} checklists processed." to "Geri yükleme tamamlandı: {notes} not ve {checklists} liste işlendi.",
        "Could not restore data." to "Veriler geri yüklenemedi.",
        "Account sync is not available yet. Your notes are currently stored on this device." to "Hesap eşitleme henüz kullanılamıyor. Notlarınız şu anda bu cihazda saklanıyor.",
        "Could not add widget. Add Flex Note from your home screen widget list." to "Widget eklenemedi. Flex Note'u ana ekran widget listesinden ekleyin.",
        "Open the Widgets list on your home screen, then choose Flex Note to add it." to "Ana ekrandaki Widget listesini açın ve eklemek için Flex Note'u seçin.",
        "Use the + button to create a note, voice note, or checklist." to "Not, sesli not veya kontrol listesi oluşturmak için + düğmesini kullanın.",
        "More apps will be available later." to "Diğer uygulamalar daha sonra kullanılabilir olacak.",
        "Checklist could not be saved." to "Kontrol listesi kaydedilemedi.",
        "Unlock note" to "Notu aç",
        "Verify your identity to continue." to "Devam etmek için kimliğinizi doğrulayın.",
        "Switch to card view" to "Kart görünümüne geç",
        "Switch to list view" to "Liste görünümüne geç",
        "App Theme" to "Uygulama teması",
        "Sort" to "Sırala",
        "Account sync is not available yet. Your notes are currently stored on this device." to "Hesap eşitleme henüz kullanılamıyor. Notlarınız şu anda bu cihazda saklanıyor.",
        "No notes yet" to "Henüz not yok",
        "Tap to start writing" to "Yazmaya başlamak için dokunun",
        "No note content" to "Not içeriği yok",
        "Tap to open" to "Açmak için dokunun",
        "Notes without a title" to "Başlıksız not",
        "{count} more notes" to "{count} not daha",
        "Note reminders" to "Not hatırlatıcıları",
        "Flex Note Reminder" to "Flex Note hatırlatıcısı",
        "It's time to check your note." to "Notunuza göz atma zamanı.",
    ),
    mapOf(
        "Notes, ideas, and lists in one place" to "Заметки, идеи и списки в одном месте",
        "Close panel" to "Закрыть панель",
        "More" to "Ещё",
        "Voice recording" to "Запись голоса",
        "Move to Trash" to "Переместить в корзину",
        "Export PDF" to "Экспорт PDF",
        "Choose App Theme" to "Выбрать тему приложения",
        "Colors" to "Цвета",
        "Images" to "Изображения",
        "59 image options" to "59 вариантов изображений",
        "CANCEL" to "ОТМЕНА",
        "SAVE" to "СОХРАНИТЬ",
        "Editor Background" to "Фон редактора",
        "Select design" to "Выбрать дизайн",
        "APPLY" to "ПРИМЕНИТЬ",
        "This checklist cannot be restored after deletion." to "Этот список нельзя восстановить после удаления.",
        "Background Theme" to "Фоновая тема",
        "Write a checklist item…" to "Введите пункт списка…",
        "Add item" to "Добавить пункт",
        "Remove reminder" to "Удалить напоминание",
        "Notes Saved" to "Заметки сохранены",
        "More options" to "Дополнительные параметры",
        "Clear search" to "Очистить поиск",
        "Checklist options" to "Параметры списка",
        "Recording paused" to "Запись приостановлена",
        "Recording audio…" to "Идёт запись аудио…",
        "Record a voice memo and save it on this device." to "Запишите голосовую заметку и сохраните её на этом устройстве.",
        "Tap Resume to continue recording." to "Нажмите «Продолжить», чтобы продолжить запись.",
        "Tap Pause to pause recording." to "Нажмите «Пауза», чтобы приостановить запись.",
        "Resume" to "Продолжить",
        "Pause" to "Пауза",
        "Stop" to "Стоп",
        "Start recording" to "Начать запись",
        "Saved recordings" to "Сохранённые записи",
        "No recordings yet." to "Записей пока нет.",
        "Unable to play recording." to "Не удалось воспроизвести запись.",
        "Note / checklist title" to "Заголовок заметки / списка",
        "Sample note content" to "Пример содержимого",
        "Note title" to "Заголовок заметки",
        "OK" to "ОК",
        "Version 1.0" to "Версия 1.0",
        "Checklist item" to "Элемент списка",
        "Numbered list" to "Нумерованный список",
        "Bulleted list" to "Маркированный список",
        "Done" to "Готово",
        "Recording is too short and cannot be saved." to "Запись слишком короткая и не может быть сохранена.",
        "Pausing a recording requires Android 7.0 or later." to "Для паузы требуется Android 7.0 или новее.",
        "Microphone permission is required to record audio." to "Для записи звука требуется разрешение на микрофон.",
        "Recording could not be deleted." to "Не удалось удалить запись.",
        "Exit app" to "Нажмите «Назад» ещё раз для выхода",
        "Notes" to "Заметки",
        "Archive" to "Архив",
        "Grid view" to "Сетка",
        "List view" to "Список",
        "Unarchive" to "Извлечь из архива",
        "Move out of Archive" to "Убрать из архива",
        "Preview active" to "Предпросмотр активен",
        "Select" to "Выбрать",
        "Theme image" to "Изображение темы",
        "Selected" to "Выбрано",
        "Set reminder" to "Установить напоминание",
        "Back" to "Назад",
        "CHECKLIST" to "СПИСОК",
        "Delete item" to "Удалить элемент",
        "Move item down" to "Переместить элемент вниз",
        "Move item up" to "Переместить элемент вверх",
        "No notes or checklists yet. Tap + to create one." to "Заметок и списков пока нет. Нажмите +, чтобы создать.",
        "Organize everyday thoughts with notes, categories, archives, and checklists." to "Организуйте повседневные мысли с помощью заметок, категорий, архива и списков.",
        "Speak now" to "Говорите",
        "Unable to start recording." to "Не удалось начать запись.",
        "Unable to pause recording." to "Не удалось приостановить запись.",
        "Unable to resume recording." to "Не удалось продолжить запись.",
        "Play recording" to "Воспроизвести запись",
        "Stop playback" to "Остановить воспроизведение",
        "Delete recording" to "Удалить запись",
        "Trash" to "Корзина",
        "Sync account" to "Синхронизация аккаунта",
        "Back up data" to "Резервное копирование данных",
        "Restore data" to "Восстановить данные",
        "Widget" to "Виджет",
        "Help center" to "Справочный центр",
        "Other apps" to "Другие приложения",
        "Smart Notepad" to "Умный блокнот",
        "Note could not be saved." to "Не удалось сохранить заметку.",
        "Reminder saved but notifications are disabled until permission is granted." to "Напоминание сохранено, но уведомления не будут отображаться до предоставления разрешения.",
        "Authentication cancelled. Notes remain locked." to "Аутентификация отменена. Заметки остаются заблокированными.",
        "Set up a device screen lock before opening locked notes." to "Настройте блокировку экрана устройства перед открытием заблокированных заметок.",
        "Device authentication is unavailable." to "Аутентификация устройства недоступна.",
        "Speech recognition is unavailable on this device. Enable Android speech recognition first." to "Распознавание речи недоступно на этом устройстве. Сначала включите службу распознавания речи Android.",
        "Could not open speech recognition." to "Не удалось открыть распознавание речи.",
        "PDF saved." to "PDF сохранён.",
        "Could not create PDF." to "Не удалось создать PDF.",
        "Flex Note backup created." to "Резервная копия Flex Note создана.",
        "Could not create backup." to "Не удалось создать резервную копию.",
        "Backup file could not be opened." to "Не удалось открыть файл резервной копии.",
        "Backup file could not be read." to "Не удалось прочитать файл резервной копии.",
        "Backup file format is not recognized." to "Неизвестный формат файла резервной копии.",
        "Restore completed: {notes} notes and {checklists} checklists processed." to "Восстановление завершено: обработано заметок — {notes}, списков — {checklists}.",
        "Could not restore data." to "Не удалось восстановить данные.",
        "Account sync is not available yet. Your notes are currently stored on this device." to "Синхронизация аккаунта пока недоступна. Заметки хранятся на этом устройстве.",
        "Could not add widget. Add Flex Note from your home screen widget list." to "Не удалось добавить виджет. Добавьте Flex Note из списка виджетов на главном экране.",
        "Open the Widgets list on your home screen, then choose Flex Note to add it." to "Откройте список виджетов на главном экране и выберите Flex Note.",
        "Use the + button to create a note, voice note, or checklist." to "Нажмите +, чтобы создать заметку, голосовую заметку или список.",
        "More apps will be available later." to "Другие приложения появятся позже.",
        "Checklist could not be saved." to "Не удалось сохранить список.",
        "Unlock note" to "Открыть заметку",
        "Verify your identity to continue." to "Подтвердите свою личность, чтобы продолжить.",
        "Switch to card view" to "Переключить на карточки",
        "Switch to list view" to "Переключить на список",
        "App Theme" to "Тема приложения",
        "Sort" to "Сортировка",
        "Account sync is not available yet. Your notes are currently stored on this device." to "Синхронизация аккаунта пока недоступна. Заметки сейчас хранятся на этом устройстве.",
        "No notes yet" to "Заметок пока нет",
        "Tap to start writing" to "Нажмите, чтобы начать писать",
        "No note content" to "Нет содержимого заметки",
        "Tap to open" to "Нажмите, чтобы открыть",
        "Notes without a title" to "Заметка без названия",
        "{count} more notes" to "Ещё заметок: {count}",
        "Note reminders" to "Напоминания о заметках",
        "Flex Note Reminder" to "Напоминание Flex Note",
        "It's time to check your note." to "Пора посмотреть свою заметку.",
    ),
    mapOf(
        "Notes, ideas, and lists in one place" to "Notities, ideeën en lijsten op één plek",
        "Close panel" to "Paneel sluiten",
        "More" to "Meer",
        "Voice recording" to "Spraakopname",
        "Move to Trash" to "Naar prullenbak verplaatsen",
        "Export PDF" to "PDF exporteren",
        "Choose App Theme" to "App-thema kiezen",
        "Colors" to "Kleuren",
        "Images" to "Afbeeldingen",
        "59 image options" to "59 afbeeldingsopties",
        "CANCEL" to "ANNULEREN",
        "SAVE" to "OPSLAAN",
        "Editor Background" to "Editorachtergrond",
        "Select design" to "Ontwerp kiezen",
        "APPLY" to "TOEPASSEN",
        "This checklist cannot be restored after deletion." to "Deze checklist kan na verwijdering niet worden hersteld.",
        "Background Theme" to "Achtergrondthema",
        "Write a checklist item…" to "Schrijf een checklistitem…",
        "Add item" to "Item toevoegen",
        "Remove reminder" to "Herinnering verwijderen",
        "Notes Saved" to "Notities opgeslagen",
        "More options" to "Meer opties",
        "Clear search" to "Zoekopdracht wissen",
        "Checklist options" to "Checklistopties",
        "Recording paused" to "Opname gepauzeerd",
        "Recording audio…" to "Audio opnemen…",
        "Record a voice memo and save it on this device." to "Neem een spraakmemo op en sla deze op dit apparaat op.",
        "Tap Resume to continue recording." to "Tik op Hervatten om door te gaan.",
        "Tap Pause to pause recording." to "Tik op Pauze om de opname te pauzeren.",
        "Resume" to "Hervatten",
        "Pause" to "Pauze",
        "Stop" to "Stoppen",
        "Start recording" to "Opname starten",
        "Saved recordings" to "Opgeslagen opnamen",
        "No recordings yet." to "Nog geen opnamen.",
        "Unable to play recording." to "Kan opname niet afspelen.",
        "Note / checklist title" to "Titel van notitie / checklist",
        "Sample note content" to "Voorbeeldinhoud",
        "Note title" to "Notitietitel",
        "OK" to "OK",
        "Version 1.0" to "Versie 1.0",
        "Checklist item" to "Checklistitem",
        "Numbered list" to "Genummerde lijst",
        "Bulleted list" to "Lijst met opsommingstekens",
        "Done" to "Gereed",
        "Recording is too short and cannot be saved." to "De opname is te kort en kan niet worden opgeslagen.",
        "Pausing a recording requires Android 7.0 or later." to "Pauzeren vereist Android 7.0 of hoger.",
        "Microphone permission is required to record audio." to "Microfoontoestemming is vereist om audio op te nemen.",
        "Recording could not be deleted." to "Opname kan niet worden verwijderd.",
        "Exit app" to "Druk nogmaals op Terug om af te sluiten",
        "Notes" to "Notities",
        "Archive" to "Archief",
        "Grid view" to "Rasterweergave",
        "List view" to "Lijstweergave",
        "Unarchive" to "Uit archief halen",
        "Move out of Archive" to "Uit het archief halen",
        "Preview active" to "Voorbeeld actief",
        "Select" to "Selecteren",
        "Theme image" to "Thema-afbeelding",
        "Selected" to "Geselecteerd",
        "Set reminder" to "Herinnering instellen",
        "Back" to "Terug",
        "CHECKLIST" to "CHECKLIST",
        "Delete item" to "Item verwijderen",
        "Move item down" to "Item omlaag verplaatsen",
        "Move item up" to "Item omhoog verplaatsen",
        "No notes or checklists yet. Tap + to create one." to "Er zijn nog geen notities of checklists. Tik op + om er een te maken.",
        "Organize everyday thoughts with notes, categories, archives, and checklists." to "Orden dagelijkse gedachten met notities, categorieën, archieven en checklists.",
        "Speak now" to "Spreek nu",
        "Unable to start recording." to "Opname starten is mislukt.",
        "Unable to pause recording." to "Opname pauzeren is mislukt.",
        "Unable to resume recording." to "Opname hervatten is mislukt.",
        "Play recording" to "Opname afspelen",
        "Stop playback" to "Afspelen stoppen",
        "Delete recording" to "Opname verwijderen",
        "Trash" to "Prullenbak",
        "Sync account" to "Account synchroniseren",
        "Back up data" to "Gegevens back-uppen",
        "Restore data" to "Gegevens herstellen",
        "Widget" to "Widget",
        "Help center" to "Helpcentrum",
        "Other apps" to "Andere apps",
        "Smart Notepad" to "Slim notitieblok",
        "Note could not be saved." to "Notitie kon niet worden opgeslagen.",
        "Reminder saved but notifications are disabled until permission is granted." to "De herinnering is opgeslagen, maar meldingen blijven uit totdat toestemming is verleend.",
        "Authentication cancelled. Notes remain locked." to "Authenticatie geannuleerd. Notities blijven vergrendeld.",
        "Set up a device screen lock before opening locked notes." to "Stel een schermvergrendeling in voordat je vergrendelde notities opent.",
        "Device authentication is unavailable." to "Apparaatauthenticatie is niet beschikbaar.",
        "Speech recognition is unavailable on this device. Enable Android speech recognition first." to "Spraakherkenning is niet beschikbaar op dit apparaat. Schakel eerst Android-spraakherkenning in.",
        "Could not open speech recognition." to "Spraakherkenning kon niet worden geopend.",
        "PDF saved." to "PDF opgeslagen.",
        "Could not create PDF." to "PDF kon niet worden gemaakt.",
        "Flex Note backup created." to "Flex Note-back-up gemaakt.",
        "Could not create backup." to "Back-up kon niet worden gemaakt.",
        "Backup file could not be opened." to "Back-upbestand kon niet worden geopend.",
        "Backup file could not be read." to "Back-upbestand kon niet worden gelezen.",
        "Backup file format is not recognized." to "Back-upbestandsindeling wordt niet herkend.",
        "Restore completed: {notes} notes and {checklists} checklists processed." to "Herstel voltooid: {notes} notities en {checklists} checklists verwerkt.",
        "Could not restore data." to "Gegevens konden niet worden hersteld.",
        "Account sync is not available yet. Your notes are currently stored on this device." to "Accountsynchronisatie is nog niet beschikbaar. Je notities worden momenteel op dit apparaat opgeslagen.",
        "Could not add widget. Add Flex Note from your home screen widget list." to "Widget toevoegen mislukt. Voeg Flex Note toe via de widgetlijst op je startscherm.",
        "Open the Widgets list on your home screen, then choose Flex Note to add it." to "Open de widgetlijst op je startscherm en kies Flex Note om deze toe te voegen.",
        "Use the + button to create a note, voice note, or checklist." to "Gebruik de knop + om een notitie, spraaknotitie of checklist te maken.",
        "More apps will be available later." to "Meer apps zijn later beschikbaar.",
        "Checklist could not be saved." to "Checklist kon niet worden opgeslagen.",
        "Unlock note" to "Notitie openen",
        "Verify your identity to continue." to "Verifieer je identiteit om door te gaan.",
        "Switch to card view" to "Overschakelen naar kaartweergave",
        "Switch to list view" to "Overschakelen naar lijstweergave",
        "App Theme" to "App-thema",
        "Sort" to "Sorteren",
        "Account sync is not available yet. Your notes are currently stored on this device." to "Accountsynchronisatie is nog niet beschikbaar. Je notities worden momenteel op dit apparaat opgeslagen.",
        "No notes yet" to "Nog geen notities",
        "Tap to start writing" to "Tik om te beginnen met schrijven",
        "No note content" to "Geen notitie-inhoud",
        "Tap to open" to "Tik om te openen",
        "Notes without a title" to "Naamloze notitie",
        "{count} more notes" to "Nog {count} notities",
        "Note reminders" to "Notitieherinneringen",
        "Flex Note Reminder" to "Flex Note-herinnering",
        "It's time to check your note." to "Het is tijd om je notitie te bekijken.",
    ),
    mapOf(
        "Notes, ideas, and lists in one place" to "บันทึก ไอเดีย และรายการในที่เดียว",
        "Close panel" to "ปิดแผง",
        "More" to "เพิ่มเติม",
        "Voice recording" to "บันทึกเสียง",
        "Move to Trash" to "ย้ายไปถังขยะ",
        "Export PDF" to "ส่งออก PDF",
        "Choose App Theme" to "เลือกธีมแอป",
        "Colors" to "สี",
        "Images" to "รูปภาพ",
        "59 image options" to "ตัวเลือกรูปภาพ 59 รายการ",
        "CANCEL" to "ยกเลิก",
        "SAVE" to "บันทึก",
        "Editor Background" to "พื้นหลังตัวแก้ไข",
        "Select design" to "เลือกการออกแบบ",
        "APPLY" to "นำไปใช้",
        "This checklist cannot be restored after deletion." to "ไม่สามารถกู้คืนรายการนี้ได้หลังจากลบ",
        "Background Theme" to "ธีมพื้นหลัง",
        "Write a checklist item…" to "เขียนรายการ…",
        "Add item" to "เพิ่มรายการ",
        "Remove reminder" to "นำการเตือนออก",
        "Notes Saved" to "บันทึกแล้ว",
        "More options" to "ตัวเลือกเพิ่มเติม",
        "Clear search" to "ล้างการค้นหา",
        "Checklist options" to "ตัวเลือกรายการ",
        "Recording paused" to "หยุดบันทึกชั่วคราว",
        "Recording audio…" to "กำลังบันทึกเสียง…",
        "Record a voice memo and save it on this device." to "บันทึกเสียงและจัดเก็บไว้ในอุปกรณ์นี้",
        "Tap Resume to continue recording." to "แตะเล่นต่อเพื่อบันทึกต่อ",
        "Tap Pause to pause recording." to "แตะหยุดชั่วคราวเพื่อพักการบันทึก",
        "Resume" to "เล่นต่อ",
        "Pause" to "หยุดชั่วคราว",
        "Stop" to "หยุด",
        "Start recording" to "เริ่มบันทึก",
        "Saved recordings" to "การบันทึกที่บันทึกไว้",
        "No recordings yet." to "ยังไม่มีการบันทึก",
        "Unable to play recording." to "ไม่สามารถเล่นการบันทึกได้",
        "Note / checklist title" to "ชื่อบันทึก / รายการ",
        "Sample note content" to "เนื้อหาตัวอย่าง",
        "Note title" to "ชื่อบันทึก",
        "OK" to "ตกลง",
        "Version 1.0" to "เวอร์ชัน 1.0",
        "Checklist item" to "รายการตรวจสอบ",
        "Numbered list" to "รายการลำดับเลข",
        "Bulleted list" to "รายการหัวข้อย่อย",
        "Done" to "เสร็จแล้ว",
        "Recording is too short and cannot be saved." to "การบันทึกสั้นเกินไปและไม่สามารถบันทึกได้",
        "Pausing a recording requires Android 7.0 or later." to "การหยุดชั่วคราวต้องใช้ Android 7.0 ขึ้นไป",
        "Microphone permission is required to record audio." to "ต้องได้รับอนุญาตให้ใช้ไมโครโฟน",
        "Recording could not be deleted." to "ไม่สามารถลบการบันทึกได้",
        "Exit app" to "กดกลับอีกครั้งเพื่อออก",
        "Notes" to "โน้ต",
        "Archive" to "คลังเก็บ",
        "Grid view" to "มุมมองตาราง",
        "List view" to "มุมมองรายการ",
        "Unarchive" to "นำออกจากคลังเก็บ",
        "Move out of Archive" to "นำออกจากคลังเก็บ",
        "Preview active" to "เปิดใช้งานตัวอย่าง",
        "Select" to "เลือก",
        "Theme image" to "รูปภาพธีม",
        "Selected" to "เลือกแล้ว",
        "Set reminder" to "ตั้งการเตือน",
        "Back" to "กลับ",
        "CHECKLIST" to "รายการตรวจสอบ",
        "Delete item" to "ลบรายการ",
        "Move item down" to "ย้ายรายการลง",
        "Move item up" to "ย้ายรายการขึ้น",
        "No notes or checklists yet. Tap + to create one." to "ยังไม่มีโน้ตหรือรายการ แตะ + เพื่อสร้าง",
        "Organize everyday thoughts with notes, categories, archives, and checklists." to "จัดระเบียบความคิดในแต่ละวันด้วยโน้ต หมวดหมู่ คลังเก็บ และรายการ",
        "Speak now" to "พูดเลย",
        "Unable to start recording." to "ไม่สามารถเริ่มบันทึกได้",
        "Unable to pause recording." to "ไม่สามารถหยุดบันทึกชั่วคราวได้",
        "Unable to resume recording." to "ไม่สามารถบันทึกต่อได้",
        "Play recording" to "เล่นการบันทึก",
        "Stop playback" to "หยุดเล่น",
        "Delete recording" to "ลบการบันทึก",
        "Trash" to "ถังขยะ",
        "Sync account" to "ซิงค์บัญชี",
        "Back up data" to "สำรองข้อมูล",
        "Restore data" to "กู้คืนข้อมูล",
        "Widget" to "วิดเจ็ต",
        "Help center" to "ศูนย์ช่วยเหลือ",
        "Other apps" to "แอปอื่นๆ",
        "Smart Notepad" to "สมุดบันทึกอัจฉริยะ",
        "Note could not be saved." to "ไม่สามารถบันทึกโน้ตได้",
        "Reminder saved but notifications are disabled until permission is granted." to "บันทึกการเตือนแล้ว แต่การแจ้งเตือนจะไม่แสดงจนกว่าจะอนุญาต",
        "Authentication cancelled. Notes remain locked." to "ยกเลิกการยืนยันตัวตน โน้ตยังคงล็อกอยู่",
        "Set up a device screen lock before opening locked notes." to "ตั้งค่าการล็อกหน้าจอก่อนเปิดโน้ตที่ล็อกไว้",
        "Device authentication is unavailable." to "ไม่สามารถใช้การยืนยันตัวตนของอุปกรณ์ได้",
        "Speech recognition is unavailable on this device. Enable Android speech recognition first." to "อุปกรณ์นี้ไม่รองรับการรู้จำเสียง โปรดเปิดใช้บริการรู้จำเสียงของ Android ก่อน",
        "Could not open speech recognition." to "ไม่สามารถเปิดการรู้จำเสียงได้",
        "PDF saved." to "บันทึก PDF แล้ว",
        "Could not create PDF." to "ไม่สามารถสร้าง PDF ได้",
        "Flex Note backup created." to "สร้างข้อมูลสำรอง Flex Note แล้ว",
        "Could not create backup." to "ไม่สามารถสร้างข้อมูลสำรองได้",
        "Backup file could not be opened." to "ไม่สามารถเปิดไฟล์สำรองได้",
        "Backup file could not be read." to "ไม่สามารถอ่านไฟล์สำรองได้",
        "Backup file format is not recognized." to "ไม่รู้จักรูปแบบไฟล์สำรอง",
        "Restore completed: {notes} notes and {checklists} checklists processed." to "กู้คืนเสร็จสิ้น: ประมวลผลโน้ต {notes} รายการและรายการ {checklists} รายการ",
        "Could not restore data." to "ไม่สามารถกู้คืนข้อมูลได้",
        "Account sync is not available yet. Your notes are currently stored on this device." to "ยังไม่รองรับการซิงค์บัญชี ขณะนี้โน้ตของคุณจัดเก็บอยู่ในอุปกรณ์นี้",
        "Could not add widget. Add Flex Note from your home screen widget list." to "ไม่สามารถเพิ่มวิดเจ็ตได้ โปรดเพิ่ม Flex Note จากรายการวิดเจ็ตบนหน้าจอหลัก",
        "Open the Widgets list on your home screen, then choose Flex Note to add it." to "เปิดรายการวิดเจ็ตบนหน้าจอหลัก แล้วเลือก Flex Note เพื่อเพิ่ม",
        "Use the + button to create a note, voice note, or checklist." to "ใช้ปุ่ม + เพื่อสร้างโน้ต โน้ตเสียง หรือรายการตรวจสอบ",
        "More apps will be available later." to "แอปอื่นจะพร้อมใช้งานในภายหลัง",
        "Checklist could not be saved." to "ไม่สามารถบันทึกรายการตรวจสอบได้",
        "Unlock note" to "เปิดโน้ต",
        "Verify your identity to continue." to "ยืนยันตัวตนเพื่อดำเนินการต่อ",
        "Switch to card view" to "เปลี่ยนเป็นมุมมองการ์ด",
        "Switch to list view" to "เปลี่ยนเป็นมุมมองรายการ",
        "App Theme" to "ธีมแอป",
        "Sort" to "เรียงลำดับ",
        "Account sync is not available yet. Your notes are currently stored on this device." to "การซิงค์บัญชียังไม่พร้อมใช้งาน ขณะนี้โน้ตของคุณจัดเก็บอยู่ในอุปกรณ์นี้",
        "No notes yet" to "ยังไม่มีโน้ต",
        "Tap to start writing" to "แตะเพื่อเริ่มเขียน",
        "No note content" to "ไม่มีเนื้อหาโน้ต",
        "Tap to open" to "แตะเพื่อเปิด",
        "Notes without a title" to "โน้ตไม่มีชื่อ",
        "{count} more notes" to "โน้ตอีก {count} รายการ",
        "Note reminders" to "การเตือนโน้ต",
        "Flex Note Reminder" to "การเตือน Flex Note",
        "It's time to check your note." to "ถึงเวลาตรวจดูโน้ตของคุณแล้ว",
    ),
    mapOf(
        "Notes, ideas, and lists in one place" to "Ghi chú, ý tưởng và danh sách trong một nơi",
        "Close panel" to "Đóng bảng",
        "More" to "Thêm",
        "Voice recording" to "Ghi âm giọng nói",
        "Move to Trash" to "Chuyển vào thùng rác",
        "Export PDF" to "Xuất PDF",
        "Choose App Theme" to "Chọn giao diện ứng dụng",
        "Colors" to "Màu sắc",
        "Images" to "Hình ảnh",
        "59 image options" to "59 tùy chọn hình ảnh",
        "CANCEL" to "HỦY",
        "SAVE" to "LƯU",
        "Editor Background" to "Nền trình chỉnh sửa",
        "Select design" to "Chọn thiết kế",
        "APPLY" to "ÁP DỤNG",
        "This checklist cannot be restored after deletion." to "Danh sách này không thể khôi phục sau khi xóa.",
        "Background Theme" to "Chủ đề nền",
        "Write a checklist item…" to "Viết một mục…",
        "Add item" to "Thêm mục",
        "Remove reminder" to "Xóa lời nhắc",
        "Notes Saved" to "Đã lưu ghi chú",
        "More options" to "Tùy chọn khác",
        "Clear search" to "Xóa tìm kiếm",
        "Checklist options" to "Tùy chọn danh sách",
        "Recording paused" to "Đã tạm dừng ghi âm",
        "Recording audio…" to "Đang ghi âm…",
        "Record a voice memo and save it on this device." to "Ghi âm ghi chú và lưu trên thiết bị này.",
        "Tap Resume to continue recording." to "Nhấn Tiếp tục để ghi âm tiếp.",
        "Tap Pause to pause recording." to "Nhấn Tạm dừng để dừng ghi âm tạm thời.",
        "Resume" to "Tiếp tục",
        "Pause" to "Tạm dừng",
        "Stop" to "Dừng",
        "Start recording" to "Bắt đầu ghi âm",
        "Saved recordings" to "Bản ghi đã lưu",
        "No recordings yet." to "Chưa có bản ghi nào.",
        "Unable to play recording." to "Không thể phát bản ghi.",
        "Note / checklist title" to "Tiêu đề ghi chú / danh sách",
        "Sample note content" to "Nội dung mẫu",
        "Note title" to "Tiêu đề ghi chú",
        "OK" to "OK",
        "Version 1.0" to "Phiên bản 1.0",
        "Checklist item" to "Mục danh sách",
        "Numbered list" to "Danh sách đánh số",
        "Bulleted list" to "Danh sách dấu đầu dòng",
        "Done" to "Xong",
        "Recording is too short and cannot be saved." to "Bản ghi quá ngắn và không thể lưu.",
        "Pausing a recording requires Android 7.0 or later." to "Tạm dừng yêu cầu Android 7.0 trở lên.",
        "Microphone permission is required to record audio." to "Cần quyền micrô để ghi âm.",
        "Recording could not be deleted." to "Không thể xóa bản ghi.",
        "Exit app" to "Nhấn quay lại lần nữa để thoát",
        "Notes" to "Ghi chú",
        "Archive" to "Lưu trữ",
        "Grid view" to "Dạng lưới",
        "List view" to "Dạng danh sách",
        "Unarchive" to "Bỏ lưu trữ",
        "Move out of Archive" to "Đưa ra khỏi mục lưu trữ",
        "Preview active" to "Đang xem trước",
        "Select" to "Chọn",
        "Theme image" to "Hình ảnh chủ đề",
        "Selected" to "Đã chọn",
        "Set reminder" to "Đặt lời nhắc",
        "Back" to "Quay lại",
        "CHECKLIST" to "DANH SÁCH KIỂM TRA",
        "Delete item" to "Xóa mục",
        "Move item down" to "Di chuyển mục xuống",
        "Move item up" to "Di chuyển mục lên",
        "No notes or checklists yet. Tap + to create one." to "Chưa có ghi chú hoặc danh sách. Nhấn + để tạo.",
        "Organize everyday thoughts with notes, categories, archives, and checklists." to "Sắp xếp ý tưởng hằng ngày bằng ghi chú, danh mục, lưu trữ và danh sách.",
        "Speak now" to "Nói ngay",
        "Unable to start recording." to "Không thể bắt đầu ghi âm.",
        "Unable to pause recording." to "Không thể tạm dừng ghi âm.",
        "Unable to resume recording." to "Không thể tiếp tục ghi âm.",
        "Play recording" to "Phát bản ghi",
        "Stop playback" to "Dừng phát",
        "Delete recording" to "Xóa bản ghi",
        "Trash" to "Thùng rác",
        "Sync account" to "Đồng bộ tài khoản",
        "Back up data" to "Sao lưu dữ liệu",
        "Restore data" to "Khôi phục dữ liệu",
        "Widget" to "Widget",
        "Help center" to "Trung tâm trợ giúp",
        "Other apps" to "Ứng dụng khác",
        "Smart Notepad" to "Sổ tay thông minh",
        "Note could not be saved." to "Không thể lưu ghi chú.",
        "Reminder saved but notifications are disabled until permission is granted." to "Lời nhắc đã lưu, nhưng thông báo sẽ bị ẩn cho đến khi được cấp quyền.",
        "Authentication cancelled. Notes remain locked." to "Đã hủy xác thực. Ghi chú vẫn bị khóa.",
        "Set up a device screen lock before opening locked notes." to "Thiết lập khóa màn hình trước khi mở ghi chú bị khóa.",
        "Device authentication is unavailable." to "Không có xác thực thiết bị.",
        "Speech recognition is unavailable on this device. Enable Android speech recognition first." to "Nhận dạng giọng nói không khả dụng trên thiết bị này. Hãy bật dịch vụ nhận dạng giọng nói Android trước.",
        "Could not open speech recognition." to "Không thể mở nhận dạng giọng nói.",
        "PDF saved." to "Đã lưu PDF.",
        "Could not create PDF." to "Không thể tạo PDF.",
        "Flex Note backup created." to "Đã tạo bản sao lưu Flex Note.",
        "Could not create backup." to "Không thể tạo bản sao lưu.",
        "Backup file could not be opened." to "Không thể mở tệp sao lưu.",
        "Backup file could not be read." to "Không thể đọc tệp sao lưu.",
        "Backup file format is not recognized." to "Không nhận dạng được định dạng tệp sao lưu.",
        "Restore completed: {notes} notes and {checklists} checklists processed." to "Đã khôi phục: xử lý {notes} ghi chú và {checklists} danh sách.",
        "Could not restore data." to "Không thể khôi phục dữ liệu.",
        "Account sync is not available yet. Your notes are currently stored on this device." to "Đồng bộ tài khoản chưa khả dụng. Ghi chú hiện được lưu trên thiết bị này.",
        "Could not add widget. Add Flex Note from your home screen widget list." to "Không thể thêm widget. Hãy thêm Flex Note từ danh sách widget trên màn hình chính.",
        "Open the Widgets list on your home screen, then choose Flex Note to add it." to "Mở danh sách Widget trên màn hình chính rồi chọn Flex Note để thêm.",
        "Use the + button to create a note, voice note, or checklist." to "Dùng nút + để tạo ghi chú, ghi chú thoại hoặc danh sách kiểm tra.",
        "More apps will be available later." to "Các ứng dụng khác sẽ có sau.",
        "Checklist could not be saved." to "Không thể lưu danh sách kiểm tra.",
        "Unlock note" to "Mở ghi chú",
        "Verify your identity to continue." to "Xác minh danh tính để tiếp tục.",
        "Switch to card view" to "Chuyển sang dạng thẻ",
        "Switch to list view" to "Chuyển sang dạng danh sách",
        "App Theme" to "Giao diện ứng dụng",
        "Sort" to "Sắp xếp",
        "Account sync is not available yet. Your notes are currently stored on this device." to "Đồng bộ tài khoản chưa khả dụng. Ghi chú hiện được lưu trên thiết bị này.",
        "No notes yet" to "Chưa có ghi chú",
        "Tap to start writing" to "Chạm để bắt đầu viết",
        "No note content" to "Ghi chú không có nội dung",
        "Tap to open" to "Chạm để mở",
        "Notes without a title" to "Ghi chú chưa có tiêu đề",
        "{count} more notes" to "Thêm {count} ghi chú",
        "Note reminders" to "Lời nhắc ghi chú",
        "Flex Note Reminder" to "Lời nhắc Flex Note",
        "It's time to check your note." to "Đã đến lúc xem ghi chú của bạn.",
    ),
    mapOf(
        "Notes, ideas, and lists in one place" to "নোট, ধারণা ও তালিকা এক জায়গায়",
        "Close panel" to "প্যানেল বন্ধ করুন",
        "More" to "আরও",
        "Voice recording" to "ভয়েস রেকর্ডিং",
        "Move to Trash" to "ট্র্যাশে সরান",
        "Export PDF" to "PDF রপ্তানি",
        "Choose App Theme" to "অ্যাপের থিম বেছে নিন",
        "Colors" to "রং",
        "Images" to "ছবি",
        "59 image options" to "৫৯টি ছবির বিকল্প",
        "CANCEL" to "বাতিল",
        "SAVE" to "সংরক্ষণ",
        "Editor Background" to "এডিটরের পটভূমি",
        "Select design" to "ডিজাইন নির্বাচন",
        "APPLY" to "প্রয়োগ করুন",
        "This checklist cannot be restored after deletion." to "মুছে ফেলার পর এই তালিকা পুনরুদ্ধার করা যাবে না।",
        "Background Theme" to "পটভূমির থিম",
        "Write a checklist item…" to "একটি আইটেম লিখুন…",
        "Add item" to "আইটেম যোগ করুন",
        "Remove reminder" to "অনুস্মারক সরান",
        "Notes Saved" to "নোট সংরক্ষিত",
        "More options" to "আরও বিকল্প",
        "Clear search" to "অনুসন্ধান মুছুন",
        "Checklist options" to "তালিকার বিকল্প",
        "Recording paused" to "রেকর্ডিং বিরতি দেওয়া হয়েছে",
        "Recording audio…" to "অডিও রেকর্ড হচ্ছে…",
        "Record a voice memo and save it on this device." to "একটি ভয়েস মেমো রেকর্ড করে এই ডিভাইসে সংরক্ষণ করুন।",
        "Tap Resume to continue recording." to "চালিয়ে যেতে পুনরায় শুরুতে ট্যাপ করুন।",
        "Tap Pause to pause recording." to "বিরতি দিতে পজে ট্যাপ করুন।",
        "Resume" to "পুনরায় শুরু",
        "Pause" to "বিরতি",
        "Stop" to "থামুন",
        "Start recording" to "রেকর্ডিং শুরু",
        "Saved recordings" to "সংরক্ষিত রেকর্ডিং",
        "No recordings yet." to "এখনও কোনো রেকর্ডিং নেই।",
        "Unable to play recording." to "রেকর্ডিং চালানো যাচ্ছে না।",
        "Note / checklist title" to "নোট/তালিকার শিরোনাম",
        "Sample note content" to "নমুনা বিষয়বস্তু",
        "Note title" to "নোটের শিরোনাম",
        "OK" to "ঠিক আছে",
        "Version 1.0" to "সংস্করণ ১.০",
        "Checklist item" to "তালিকার আইটেম",
        "Numbered list" to "নম্বরযুক্ত তালিকা",
        "Bulleted list" to "বুলেট তালিকা",
        "Done" to "সম্পন্ন",
        "Recording is too short and cannot be saved." to "রেকর্ডিংটি খুব ছোট, সংরক্ষণ করা যাবে না।",
        "Pausing a recording requires Android 7.0 or later." to "বিরতির জন্য Android 7.0 বা পরবর্তী সংস্করণ প্রয়োজন।",
        "Microphone permission is required to record audio." to "অডিও রেকর্ড করতে মাইক্রোফোনের অনুমতি প্রয়োজন।",
        "Recording could not be deleted." to "রেকর্ডিং মুছে ফেলা যায়নি।",
        "Exit app" to "আবার ফিরে যান চাপুন এবং বেরিয়ে যান",
        "Notes" to "নোট",
        "Archive" to "আর্কাইভ",
        "Grid view" to "গ্রিড ভিউ",
        "List view" to "তালিকা ভিউ",
        "Unarchive" to "আর্কাইভ থেকে সরান",
        "Move out of Archive" to "আর্কাইভ থেকে বের করুন",
        "Preview active" to "প্রিভিউ সক্রিয়",
        "Select" to "নির্বাচন করুন",
        "Theme image" to "থিমের ছবি",
        "Selected" to "নির্বাচিত",
        "Set reminder" to "রিমাইন্ডার সেট করুন",
        "Back" to "ফিরে যান",
        "CHECKLIST" to "চেকলিস্ট",
        "Delete item" to "আইটেম মুছুন",
        "Move item down" to "আইটেম নিচে সরান",
        "Move item up" to "আইটেম উপরে সরান",
        "No notes or checklists yet. Tap + to create one." to "এখনও কোনো নোট বা তালিকা নেই। তৈরি করতে + চাপুন।",
        "Organize everyday thoughts with notes, categories, archives, and checklists." to "নোট, বিভাগ, আর্কাইভ ও তালিকা দিয়ে দৈনন্দিন ভাবনা সাজান।",
        "Speak now" to "এখন বলুন",
        "Unable to start recording." to "রেকর্ডিং শুরু করা যায়নি।",
        "Unable to pause recording." to "রেকর্ডিং বিরতি দেওয়া যায়নি।",
        "Unable to resume recording." to "রেকর্ডিং পুনরায় শুরু করা যায়নি।",
        "Play recording" to "রেকর্ডিং চালান",
        "Stop playback" to "প্লেব্যাক থামান",
        "Delete recording" to "রেকর্ডিং মুছুন",
        "Trash" to "ট্র্যাশ",
        "Sync account" to "অ্যাকাউন্ট সিঙ্ক করুন",
        "Back up data" to "ডেটা ব্যাকআপ নিন",
        "Restore data" to "ডেটা পুনরুদ্ধার করুন",
        "Widget" to "উইজেট",
        "Help center" to "সহায়তা কেন্দ্র",
        "Other apps" to "অন্যান্য অ্যাপ",
        "Smart Notepad" to "স্মার্ট নোটপ্যাড",
        "Note could not be saved." to "নোট সংরক্ষণ করা যায়নি।",
        "Reminder saved but notifications are disabled until permission is granted." to "রিমাইন্ডার সংরক্ষিত হয়েছে, তবে অনুমতি না দেওয়া পর্যন্ত বিজ্ঞপ্তি দেখা যাবে না।",
        "Authentication cancelled. Notes remain locked." to "প্রমাণীকরণ বাতিল হয়েছে। নোট লক অবস্থায় থাকবে।",
        "Set up a device screen lock before opening locked notes." to "লক করা নোট খোলার আগে ডিভাইসের স্ক্রিন লক সেট করুন।",
        "Device authentication is unavailable." to "ডিভাইস প্রমাণীকরণ উপলব্ধ নয়।",
        "Speech recognition is unavailable on this device. Enable Android speech recognition first." to "এই ডিভাইসে ভয়েস রিকগনিশন নেই। প্রথমে Android ভয়েস রিকগনিশন চালু করুন।",
        "Could not open speech recognition." to "ভয়েস রিকগনিশন খোলা যায়নি।",
        "PDF saved." to "PDF সংরক্ষিত হয়েছে।",
        "Could not create PDF." to "PDF তৈরি করা যায়নি।",
        "Flex Note backup created." to "Flex Note ব্যাকআপ তৈরি হয়েছে।",
        "Could not create backup." to "ব্যাকআপ তৈরি করা যায়নি।",
        "Backup file could not be opened." to "ব্যাকআপ ফাইল খোলা যায়নি।",
        "Backup file could not be read." to "ব্যাকআপ ফাইল পড়া যায়নি।",
        "Backup file format is not recognized." to "ব্যাকআপ ফাইলের ফরম্যাট চেনা যায়নি।",
        "Restore completed: {notes} notes and {checklists} checklists processed." to "পুনরুদ্ধার সম্পন্ন: {notes}টি নোট এবং {checklists}টি তালিকা প্রক্রিয়া করা হয়েছে।",
        "Could not restore data." to "ডেটা পুনরুদ্ধার করা যায়নি।",
        "Account sync is not available yet. Your notes are currently stored on this device." to "অ্যাকাউন্ট সিঙ্ক এখনো উপলব্ধ নয়। আপনার নোট বর্তমানে এই ডিভাইসে সংরক্ষিত।",
        "Could not add widget. Add Flex Note from your home screen widget list." to "উইজেট যোগ করা যায়নি। হোম স্ক্রিনের উইজেট তালিকা থেকে Flex Note যোগ করুন।",
        "Open the Widgets list on your home screen, then choose Flex Note to add it." to "হোম স্ক্রিনের উইজেট তালিকা খুলুন এবং যোগ করতে Flex Note বেছে নিন।",
        "Use the + button to create a note, voice note, or checklist." to "+ বোতাম ব্যবহার করে নোট, ভয়েস নোট বা চেকলিস্ট তৈরি করুন।",
        "More apps will be available later." to "অন্যান্য অ্যাপ পরে উপলব্ধ হবে।",
        "Checklist could not be saved." to "চেকলিস্ট সংরক্ষণ করা যায়নি।",
        "Unlock note" to "নোট খুলুন",
        "Verify your identity to continue." to "চালিয়ে যেতে আপনার পরিচয় যাচাই করুন।",
        "Switch to card view" to "কার্ড ভিউতে যান",
        "Switch to list view" to "তালিকা ভিউতে যান",
        "App Theme" to "অ্যাপের থিম",
        "Sort" to "সাজান",
        "Account sync is not available yet. Your notes are currently stored on this device." to "অ্যাকাউন্ট সিঙ্ক এখনো উপলব্ধ নয়। আপনার নোট বর্তমানে এই ডিভাইসে সংরক্ষিত।",
        "No notes yet" to "এখনও কোনো নোট নেই",
        "Tap to start writing" to "লেখা শুরু করতে ট্যাপ করুন",
        "No note content" to "নোটে কোনো বিষয়বস্তু নেই",
        "Tap to open" to "খুলতে ট্যাপ করুন",
        "Notes without a title" to "শিরোনামহীন নোট",
        "{count} more notes" to "আরও {count}টি নোট",
        "Note reminders" to "নোট রিমাইন্ডার",
        "Flex Note Reminder" to "Flex Note রিমাইন্ডার",
        "It's time to check your note." to "আপনার নোট দেখার সময় হয়েছে।",
    ),
    mapOf(
        "Notes, ideas, and lists in one place" to "نوٹس، خیالات اور فہرستیں ایک جگہ",
        "Close panel" to "پینل بند کریں",
        "More" to "مزید",
        "Voice recording" to "آواز کی ریکارڈنگ",
        "Move to Trash" to "ردی میں منتقل کریں",
        "Export PDF" to "PDF برآمد کریں",
        "Choose App Theme" to "ایپ کی تھیم منتخب کریں",
        "Colors" to "رنگ",
        "Images" to "تصاویر",
        "59 image options" to "تصاویر کے 59 اختیارات",
        "CANCEL" to "منسوخ",
        "SAVE" to "محفوظ کریں",
        "Editor Background" to "ایڈیٹر کا پس منظر",
        "Select design" to "ڈیزائن منتخب کریں",
        "APPLY" to "لاگو کریں",
        "This checklist cannot be restored after deletion." to "حذف کرنے کے بعد اس فہرست کو بحال نہیں کیا جا سکتا۔",
        "Background Theme" to "پس منظر کی تھیم",
        "Write a checklist item…" to "فہرست کا آئٹم لکھیں…",
        "Add item" to "آئٹم شامل کریں",
        "Remove reminder" to "یاد دہانی ہٹائیں",
        "Notes Saved" to "نوٹس محفوظ ہو گئے",
        "More options" to "مزید اختیارات",
        "Clear search" to "تلاش صاف کریں",
        "Checklist options" to "فہرست کے اختیارات",
        "Recording paused" to "ریکارڈنگ روک دی گئی",
        "Recording audio…" to "آڈیو ریکارڈ ہو رہی ہے…",
        "Record a voice memo and save it on this device." to "وائس میمو ریکارڈ کریں اور اس ڈیوائس پر محفوظ کریں۔",
        "Tap Resume to continue recording." to "جاری رکھنے کے لیے دوبارہ شروع پر ٹیپ کریں۔",
        "Tap Pause to pause recording." to "وقفہ دینے کے لیے روکیں پر ٹیپ کریں۔",
        "Resume" to "دوبارہ شروع",
        "Pause" to "روکیں",
        "Stop" to "بند کریں",
        "Start recording" to "ریکارڈنگ شروع کریں",
        "Saved recordings" to "محفوظ ریکارڈنگز",
        "No recordings yet." to "ابھی کوئی ریکارڈنگ نہیں۔",
        "Unable to play recording." to "ریکارڈنگ نہیں چلائی جا سکی۔",
        "Note / checklist title" to "نوٹ / فہرست کا عنوان",
        "Sample note content" to "نمونہ مواد",
        "Note title" to "نوٹ کا عنوان",
        "OK" to "ٹھیک ہے",
        "Version 1.0" to "ورژن 1.0",
        "Checklist item" to "فہرست کا آئٹم",
        "Numbered list" to "نمبر والی فہرست",
        "Bulleted list" to "بلٹ والی فہرست",
        "Done" to "مکمل",
        "Recording is too short and cannot be saved." to "ریکارڈنگ بہت مختصر ہے اور محفوظ نہیں کی جا سکتی۔",
        "Pausing a recording requires Android 7.0 or later." to "وقفے کے لیے Android 7.0 یا اس کے بعد کا ورژن درکار ہے۔",
        "Microphone permission is required to record audio." to "آڈیو ریکارڈ کرنے کے لیے مائیکروفون کی اجازت درکار ہے۔",
        "Recording could not be deleted." to "ریکارڈنگ حذف نہیں ہو سکی۔",
        "Exit app" to "باہر نکلنے کے لیے دوبارہ واپس دبائیں",
        "Notes" to "نوٹس",
        "Archive" to "محفوظ شدہ",
        "Grid view" to "گرڈ منظر",
        "List view" to "فہرست منظر",
        "Unarchive" to "محفوظ شدہ سے نکالیں",
        "Move out of Archive" to "محفوظ شدہ سے باہر کریں",
        "Preview active" to "پیش نظارہ فعال",
        "Select" to "منتخب کریں",
        "Theme image" to "تھیم کی تصویر",
        "Selected" to "منتخب شدہ",
        "Set reminder" to "یاد دہانی مقرر کریں",
        "Back" to "واپس",
        "CHECKLIST" to "چیک لسٹ",
        "Delete item" to "آئٹم حذف کریں",
        "Move item down" to "آئٹم نیچے منتقل کریں",
        "Move item up" to "آئٹم اوپر منتقل کریں",
        "No notes or checklists yet. Tap + to create one." to "ابھی کوئی نوٹ یا فہرست نہیں۔ بنانے کے لیے + دبائیں۔",
        "Organize everyday thoughts with notes, categories, archives, and checklists." to "نوٹس، زمروں، محفوظ شدہ اور فہرستوں سے روزمرہ خیالات منظم کریں۔",
        "Speak now" to "اب بولیں",
        "Unable to start recording." to "ریکارڈنگ شروع نہیں ہو سکی۔",
        "Unable to pause recording." to "ریکارڈنگ روک نہیں سکے۔",
        "Unable to resume recording." to "ریکارڈنگ دوبارہ شروع نہیں ہو سکی۔",
        "Play recording" to "ریکارڈنگ چلائیں",
        "Stop playback" to "پلے بیک روکیں",
        "Delete recording" to "ریکارڈنگ حذف کریں",
        "Trash" to "کوڑا دان",
        "Sync account" to "اکاؤنٹ ہم وقت کریں",
        "Back up data" to "ڈیٹا کا بیک اپ لیں",
        "Restore data" to "ڈیٹا بحال کریں",
        "Widget" to "ویجیٹ",
        "Help center" to "مدد مرکز",
        "Other apps" to "دیگر ایپس",
        "Smart Notepad" to "اسمارٹ نوٹ پیڈ",
        "Note could not be saved." to "نوٹ محفوظ نہیں ہو سکا۔",
        "Reminder saved but notifications are disabled until permission is granted." to "یاد دہانی محفوظ ہے، لیکن اجازت ملنے تک اطلاعات ظاہر نہیں ہوں گی۔",
        "Authentication cancelled. Notes remain locked." to "تصدیق منسوخ کر دی گئی۔ نوٹس مقفل رہیں گے۔",
        "Set up a device screen lock before opening locked notes." to "مقفل نوٹس کھولنے سے پہلے ڈیوائس اسکرین لاک ترتیب دیں۔",
        "Device authentication is unavailable." to "ڈیوائس کی تصدیق دستیاب نہیں۔",
        "Speech recognition is unavailable on this device. Enable Android speech recognition first." to "اس ڈیوائس پر آواز کی شناخت دستیاب نہیں۔ پہلے Android کی آواز شناخت سروس فعال کریں۔",
        "Could not open speech recognition." to "آواز کی شناخت نہیں کھل سکی۔",
        "PDF saved." to "PDF محفوظ ہو گئی۔",
        "Could not create PDF." to "PDF نہیں بن سکی۔",
        "Flex Note backup created." to "Flex Note بیک اپ تیار ہو گیا۔",
        "Could not create backup." to "بیک اپ نہیں بن سکا۔",
        "Backup file could not be opened." to "بیک اپ فائل نہیں کھل سکی۔",
        "Backup file could not be read." to "بیک اپ فائل پڑھی نہیں جا سکی۔",
        "Backup file format is not recognized." to "بیک اپ فائل کی قسم پہچانی نہیں گئی۔",
        "Restore completed: {notes} notes and {checklists} checklists processed." to "بحالی مکمل: {notes} نوٹس اور {checklists} فہرستیں پراسیس ہوئیں۔",
        "Could not restore data." to "ڈیٹا بحال نہیں ہو سکا۔",
        "Account sync is not available yet. Your notes are currently stored on this device." to "اکاؤنٹ کی ہم وقت سازی ابھی دستیاب نہیں۔ آپ کے نوٹس فی الحال اس ڈیوائس پر محفوظ ہیں۔",
        "Could not add widget. Add Flex Note from your home screen widget list." to "ویجیٹ شامل نہیں ہو سکا۔ ہوم اسکرین کی ویجیٹ فہرست سے Flex Note شامل کریں۔",
        "Open the Widgets list on your home screen, then choose Flex Note to add it." to "ہوم اسکرین پر ویجیٹ فہرست کھولیں اور Flex Note منتخب کریں۔",
        "Use the + button to create a note, voice note, or checklist." to "+ بٹن سے نوٹ، صوتی نوٹ یا چیک لسٹ بنائیں۔",
        "More apps will be available later." to "دیگر ایپس بعد میں دستیاب ہوں گی۔",
        "Checklist could not be saved." to "چیک لسٹ محفوظ نہیں ہو سکی۔",
        "Unlock note" to "نوٹ کھولیں",
        "Verify your identity to continue." to "جاری رکھنے کے لیے اپنی شناخت کی تصدیق کریں۔",
        "Switch to card view" to "کارڈ منظر پر جائیں",
        "Switch to list view" to "فہرست منظر پر جائیں",
        "App Theme" to "ایپ کی تھیم",
        "Sort" to "ترتیب دیں",
        "Account sync is not available yet. Your notes are currently stored on this device." to "اکاؤنٹ کی ہم وقت سازی ابھی دستیاب نہیں۔ آپ کے نوٹس فی الحال اس ڈیوائس پر محفوظ ہیں۔",
        "No notes yet" to "ابھی کوئی نوٹ نہیں",
        "Tap to start writing" to "لکھنا شروع کرنے کے لیے ٹیپ کریں",
        "No note content" to "نوٹ میں کوئی مواد نہیں",
        "Tap to open" to "کھولنے کے لیے ٹیپ کریں",
        "Notes without a title" to "بلا عنوان نوٹ",
        "{count} more notes" to "مزید {count} نوٹس",
        "Note reminders" to "نوٹ یاد دہانیاں",
        "Flex Note Reminder" to "Flex Note یاد دہانی",
        "It's time to check your note." to "اپنا نوٹ دیکھنے کا وقت ہے۔",
    ),
    mapOf(
        "Notes, ideas, and lists in one place" to "Notatki, pomysły i listy w jednym miejscu",
        "Close panel" to "Zamknij panel",
        "More" to "Więcej",
        "Voice recording" to "Nagrywanie głosu",
        "Move to Trash" to "Przenieś do kosza",
        "Export PDF" to "Eksportuj PDF",
        "Choose App Theme" to "Wybierz motyw aplikacji",
        "Colors" to "Kolory",
        "Images" to "Obrazy",
        "59 image options" to "59 opcji obrazów",
        "CANCEL" to "ANULUJ",
        "SAVE" to "ZAPISZ",
        "Editor Background" to "Tło edytora",
        "Select design" to "Wybierz projekt",
        "APPLY" to "ZASTOSUJ",
        "This checklist cannot be restored after deletion." to "Tej listy nie można przywrócić po usunięciu.",
        "Background Theme" to "Motyw tła",
        "Write a checklist item…" to "Wpisz element listy…",
        "Add item" to "Dodaj element",
        "Remove reminder" to "Usuń przypomnienie",
        "Notes Saved" to "Notatki zapisane",
        "More options" to "Więcej opcji",
        "Clear search" to "Wyczyść wyszukiwanie",
        "Checklist options" to "Opcje listy",
        "Recording paused" to "Nagrywanie wstrzymane",
        "Recording audio…" to "Nagrywanie dźwięku…",
        "Record a voice memo and save it on this device." to "Nagraj notatkę głosową i zapisz ją na tym urządzeniu.",
        "Tap Resume to continue recording." to "Dotknij Wznów, aby kontynuować.",
        "Tap Pause to pause recording." to "Dotknij Pauza, aby wstrzymać nagrywanie.",
        "Resume" to "Wznów",
        "Pause" to "Pauza",
        "Stop" to "Zatrzymaj",
        "Start recording" to "Rozpocznij nagrywanie",
        "Saved recordings" to "Zapisane nagrania",
        "No recordings yet." to "Brak nagrań.",
        "Unable to play recording." to "Nie można odtworzyć nagrania.",
        "Note / checklist title" to "Tytuł notatki / listy",
        "Sample note content" to "Przykładowa treść",
        "Note title" to "Tytuł notatki",
        "OK" to "OK",
        "Version 1.0" to "Wersja 1.0",
        "Checklist item" to "Element listy",
        "Numbered list" to "Lista numerowana",
        "Bulleted list" to "Lista punktowana",
        "Done" to "Gotowe",
        "Recording is too short and cannot be saved." to "Nagranie jest zbyt krótkie, aby je zapisać.",
        "Pausing a recording requires Android 7.0 or later." to "Wstrzymywanie wymaga Androida 7.0 lub nowszego.",
        "Microphone permission is required to record audio." to "Do nagrywania dźwięku wymagane jest uprawnienie mikrofonu.",
        "Recording could not be deleted." to "Nie udało się usunąć nagrania.",
        "Exit app" to "Naciśnij ponownie Wstecz, aby wyjść",
        "Notes" to "Notatki",
        "Archive" to "Archiwum",
        "Grid view" to "Widok siatki",
        "List view" to "Widok listy",
        "Unarchive" to "Przywróć z archiwum",
        "Move out of Archive" to "Wyjmij z archiwum",
        "Preview active" to "Podgląd aktywny",
        "Select" to "Wybierz",
        "Theme image" to "Obraz motywu",
        "Selected" to "Wybrano",
        "Set reminder" to "Ustaw przypomnienie",
        "Back" to "Wstecz",
        "CHECKLIST" to "CHECKLISTA",
        "Delete item" to "Usuń element",
        "Move item down" to "Przenieś element w dół",
        "Move item up" to "Przenieś element w górę",
        "No notes or checklists yet. Tap + to create one." to "Nie ma jeszcze notatek ani list. Dotknij +, aby utworzyć.",
        "Organize everyday thoughts with notes, categories, archives, and checklists." to "Porządkuj codzienne myśli za pomocą notatek, kategorii, archiwum i list.",
        "Speak now" to "Mów teraz",
        "Unable to start recording." to "Nie udało się rozpocząć nagrywania.",
        "Unable to pause recording." to "Nie udało się wstrzymać nagrywania.",
        "Unable to resume recording." to "Nie udało się wznowić nagrywania.",
        "Play recording" to "Odtwórz nagranie",
        "Stop playback" to "Zatrzymaj odtwarzanie",
        "Delete recording" to "Usuń nagranie",
        "Trash" to "Kosz",
        "Sync account" to "Synchronizuj konto",
        "Back up data" to "Utwórz kopię zapasową",
        "Restore data" to "Przywróć dane",
        "Widget" to "Widżet",
        "Help center" to "Centrum pomocy",
        "Other apps" to "Inne aplikacje",
        "Smart Notepad" to "Inteligentny notatnik",
        "Note could not be saved." to "Nie udało się zapisać notatki.",
        "Reminder saved but notifications are disabled until permission is granted." to "Przypomnienie zapisano, ale powiadomienia będą ukryte do czasu przyznania uprawnień.",
        "Authentication cancelled. Notes remain locked." to "Anulowano uwierzytelnianie. Notatki pozostają zablokowane.",
        "Set up a device screen lock before opening locked notes." to "Skonfiguruj blokadę ekranu przed otwarciem zablokowanych notatek.",
        "Device authentication is unavailable." to "Uwierzytelnianie urządzenia jest niedostępne.",
        "Speech recognition is unavailable on this device. Enable Android speech recognition first." to "Rozpoznawanie mowy nie jest dostępne na tym urządzeniu. Najpierw włącz usługę rozpoznawania mowy Androida.",
        "Could not open speech recognition." to "Nie udało się otworzyć rozpoznawania mowy.",
        "PDF saved." to "PDF zapisano.",
        "Could not create PDF." to "Nie udało się utworzyć PDF.",
        "Flex Note backup created." to "Utworzono kopię zapasową Flex Note.",
        "Could not create backup." to "Nie udało się utworzyć kopii zapasowej.",
        "Backup file could not be opened." to "Nie udało się otworzyć pliku kopii zapasowej.",
        "Backup file could not be read." to "Nie udało się odczytać pliku kopii zapasowej.",
        "Backup file format is not recognized." to "Nie rozpoznano formatu pliku kopii zapasowej.",
        "Restore completed: {notes} notes and {checklists} checklists processed." to "Przywracanie zakończone: przetworzono {notes} notatek i {checklists} list.",
        "Could not restore data." to "Nie udało się przywrócić danych.",
        "Account sync is not available yet. Your notes are currently stored on this device." to "Synchronizacja konta nie jest jeszcze dostępna. Notatki są obecnie przechowywane na tym urządzeniu.",
        "Could not add widget. Add Flex Note from your home screen widget list." to "Nie udało się dodać widżetu. Dodaj Flex Note z listy widżetów ekranu głównego.",
        "Open the Widgets list on your home screen, then choose Flex Note to add it." to "Otwórz listę widżetów na ekranie głównym i wybierz Flex Note, aby go dodać.",
        "Use the + button to create a note, voice note, or checklist." to "Użyj przycisku +, aby utworzyć notatkę, notatkę głosową lub listę.",
        "More apps will be available later." to "Więcej aplikacji będzie dostępnych później.",
        "Checklist could not be saved." to "Nie udało się zapisać listy.",
        "Unlock note" to "Otwórz notatkę",
        "Verify your identity to continue." to "Potwierdź swoją tożsamość, aby kontynuować.",
        "Switch to card view" to "Przełącz na widok kart",
        "Switch to list view" to "Przełącz na widok listy",
        "App Theme" to "Motyw aplikacji",
        "Sort" to "Sortuj",
        "Account sync is not available yet. Your notes are currently stored on this device." to "Synchronizacja konta nie jest jeszcze dostępna. Notatki są obecnie przechowywane na tym urządzeniu.",
        "No notes yet" to "Brak notatek",
        "Tap to start writing" to "Dotknij, aby zacząć pisać",
        "No note content" to "Brak treści notatki",
        "Tap to open" to "Dotknij, aby otworzyć",
        "Notes without a title" to "Notatka bez tytułu",
        "{count} more notes" to "Jeszcze {count} notatek",
        "Note reminders" to "Przypomnienia o notatkach",
        "Flex Note Reminder" to "Przypomnienie Flex Note",
        "It's time to check your note." to "Czas sprawdzić swoją notatkę.",
    )
)


private fun localizedThemeCategory(name: String, languageIndex: Int): String {
    val translations = listOf(
        listOf("Colors", "Images", "Elegant", "Other Events", "Dop", "Architecture", "Art", "Nature", "Paper"),
        listOf("Warna", "Gambar", "Elegan", "Acara Lainnya", "Dop", "Arsitektur", "Seni", "Alam", "Kertas"),
        listOf("Colores", "Imágenes", "Elegante", "Otros eventos", "Dop", "Arquitectura", "Arte", "Naturaleza", "Papel"),
        listOf("Couleurs", "Images", "Élégant", "Autres événements", "Dop", "Architecture", "Art", "Nature", "Papier"),
        listOf("Farben", "Bilder", "Elegant", "Andere Ereignisse", "Dop", "Architektur", "Kunst", "Natur", "Papier"),
        listOf("Cores", "Imagens", "Elegante", "Outros eventos", "Dop", "Arquitetura", "Arte", "Natureza", "Papel"),
        listOf("Colori", "Immagini", "Elegante", "Altri eventi", "Dop", "Architettura", "Arte", "Natura", "Carta"),
        listOf("色", "画像", "エレガント", "その他のイベント", "Dop", "建築", "アート", "自然", "紙"),
        listOf("색상", "이미지", "우아한", "기타 이벤트", "Dop", "건축", "예술", "자연", "종이"),
        listOf("颜色", "图片", "优雅", "其他活动", "Dop", "建筑", "艺术", "自然", "纸张"),
        listOf("الألوان", "الصور", "أنيق", "مناسبات أخرى", "Dop", "العمارة", "الفن", "الطبيعة", "الورق"),
        listOf("रंग", "छवियाँ", "सुरुचिपूर्ण", "अन्य कार्यक्रम", "Dop", "वास्तुकला", "कला", "प्रकृति", "कागज़"),
        listOf("Renkler", "Görseller", "Zarif", "Diğer etkinlikler", "Dop", "Mimari", "Sanat", "Doğa", "Kâğıt"),
        listOf("Цвета", "Изображения", "Элегантный", "Другие события", "Dop", "Архитектура", "Искусство", "Природа", "Бумага"),
        listOf("Kleuren", "Afbeeldingen", "Elegant", "Andere evenementen", "Dop", "Architectuur", "Kunst", "Natuur", "Papier"),
        listOf("สี", "รูปภาพ", "หรูหรา", "กิจกรรมอื่น ๆ", "Dop", "สถาปัตยกรรม", "ศิลปะ", "ธรรมชาติ", "กระดาษ"),
        listOf("Màu sắc", "Hình ảnh", "Thanh lịch", "Sự kiện khác", "Dop", "Kiến trúc", "Nghệ thuật", "Thiên nhiên", "Giấy"),
        listOf("রং", "ছবি", "মার্জিত", "অন্যান্য অনুষ্ঠান", "Dop", "স্থাপত্য", "শিল্প", "প্রকৃতি", "কাগজ"),
        listOf("الألوان", "الصور", "نفیس", "دیگر تقریبات", "Dop", "فنِ تعمیر", "فن", "قدرت", "کاغذ"),
        listOf("Kolory", "Obrazy", "Elegancki", "Inne wydarzenia", "Dop", "Architektura", "Sztuka", "Natura", "Papier")
    )
    val source = listOf("Colors", "Images", "Ramadan", "Acara Lainnya", "Latar Belakang", "Arsitektur", "Seni", "Alam", "Kertas")
    val index = source.indexOf(name)
    return if (index < 0) name else translations.getOrNull(languageIndex)?.getOrNull(index) ?: name
}

private fun localizedThemeName(index: Int, languageIndex: Int): String {
    val names = listOf(
        listOf("Paper", "Lavender", "Forest", "Sunset", "Midnight", "Rose", "Mint", "Sand", "Sky", "Plum"),
        listOf("Kertas", "Ungu Lavender", "Hutan", "Senja", "Tengah Malam", "Mawar", "Hijau Mint", "Pasir", "Langit", "Ungu Plum"),
        listOf("Papel", "Lavanda", "Bosque", "Atardecer", "Medianoche", "Rosa", "Verde menta", "Arena", "Cielo", "Ciruela"),
        listOf("Papier", "Lavande", "Forêt", "Coucher de soleil", "Minuit", "Rose", "Vert menthe", "Sable", "Ciel", "Prune"),
        listOf("Papier", "Lavendel", "Wald", "Sonnenuntergang", "Mitternacht", "Rose", "Minzgrün", "Sand", "Himmel", "Pflaume"),
        listOf("Papel", "Lavanda", "Floresta", "Pôr do sol", "Meia-noite", "Rosa", "Verde-menta", "Areia", "Céu", "Ameixa"),
        listOf("Carta", "Lavanda", "Foresta", "Tramonto", "Mezzanotte", "Rosa", "Verde menta", "Sabbia", "Cielo", "Prugna"),
        listOf("紙", "薄紫", "森", "夕焼け", "真夜中", "バラ", "ミントグリーン", "砂", "空", "プラム"),
        listOf("종이", "연보라", "숲", "노을", "자정", "장미", "민트색", "모래", "하늘", "자두색"),
        listOf("纸张", "薰衣草紫", "森林", "日落", "午夜", "玫瑰", "薄荷绿", "沙色", "天空", "梅紫色"),
        listOf("ورق", "بنفسجي فاتح", "غابة", "غروب الشمس", "منتصف الليل", "وردي", "أخضر نعناعي", "رملي", "سماء", "برقوقي"),
        listOf("कागज़", "हल्का बैंगनी", "वन", "सूर्यास्त", "आधी रात", "गुलाबी", "पुदीना हरा", "रेतीला", "आकाश", "जामुनी"),
        listOf("Kâğıt", "Lavanta", "Orman", "Gün batımı", "Gece yarısı", "Gül", "Nane yeşili", "Kum", "Gökyüzü", "Erik"),
        listOf("Бумага", "Лавандовый", "Лес", "Закат", "Полночь", "Розовый", "Мятный", "Песочный", "Небесный", "Сливовый"),
        listOf("Papier", "Lavendel", "Bos", "Zonsondergang", "Middernacht", "Roze", "Mintgroen", "Zand", "Lucht", "Pruim"),
        listOf("กระดาษ", "ม่วงลาเวนเดอร์", "ป่า", "พระอาทิตย์ตก", "เที่ยงคืน", "กุหลาบ", "เขียวมิ้นต์", "ทราย", "ท้องฟ้า", "สีพลัม"),
        listOf("Giấy", "Tím oải hương", "Rừng", "Hoàng hôn", "Nửa đêm", "Hoa hồng", "Xanh bạc hà", "Cát", "Bầu trời", "Mận"),
        listOf("কাগজ", "ল্যাভেন্ডার", "বন", "সূর্যাস্ত", "মধ্যরাত", "গোলাপি", "পুদিনা সবুজ", "বালুরঙা", "আকাশি", "বরই"),
        listOf("کاغذ", "ہلکا جامنی", "جنگل", "غروب آفتاب", "آدھی رات", "گلابی", "پودینے کا سبز", "ریتلا", "آسمانی", "آلوچہ"),
        listOf("Papier", "Lawenda", "Las", "Zachód słońca", "Północ", "Różowy", "Miętowy", "Piaskowy", "Błękitny", "Śliwkowy")
    )
    return names.getOrNull(languageIndex)?.getOrNull(index)
        ?: names.first().getOrNull(index) ?: ""
}

internal fun tr(key: String, languageIndex: Int): String {
    val index = screenKeys.indexOf(key)
    if (index >= 0) {
        val rowIndex = when {
            index <= 20 -> languageIndex
            index <= 46 -> 20 + languageIndex
            else -> 40 + languageIndex
        }
        val valueIndex = when {
            index <= 20 -> index
            index <= 46 -> index - 21
            else -> index - 47
        }
        return screenTranslations.getOrNull(rowIndex)?.getOrNull(valueIndex) ?: key
    }
    return extendedTranslations.getOrNull(languageIndex)?.get(key)
        ?: coreTranslations.getOrNull(languageIndex)?.get(key)
        ?: key
}

private fun trashText(key: String, languageIndex: Int): String {
    val translations = listOf(
        mapOf(
            "trashTitle" to "Trash",
            "trashEmpty" to "Trash is empty. Deleted notes and checklists will appear here.",
            "notesHeader" to "NOTES",
            "checklistsHeader" to "CHECKLISTS",
            "untitledNote" to "Untitled note",
            "untitledChecklist" to "Untitled checklist",
            "restore" to "Restore",
            "deleteForever" to "Delete permanently",
            "moveNoteTitle" to "Move note to Trash?",
            "moveNoteBody" to "You can restore this note later from Trash.",
            "moveChecklistTitle" to "Move checklist to Trash?",
            "moveChecklistBody" to "You can restore this checklist later from Trash.",
            "move" to "Move",
            "permanentNoteTitle" to "Delete note permanently?",
            "permanentChecklistTitle" to "Delete checklist permanently?",
            "permanentBody" to "This item cannot be restored after it is deleted.",
            "cancel" to "Cancel"
        ),
        mapOf(
            "trashTitle" to "Sampah",
            "trashEmpty" to "Sampah kosong. Catatan dan daftar cek yang dihapus akan muncul di sini.",
            "notesHeader" to "CATATAN",
            "checklistsHeader" to "DAFTAR CEK",
            "untitledNote" to "Catatan tanpa judul",
            "untitledChecklist" to "Daftar cek tanpa judul",
            "restore" to "Pulihkan",
            "deleteForever" to "Hapus permanen",
            "moveNoteTitle" to "Pindahkan catatan ke Sampah?",
            "moveNoteBody" to "Anda dapat memulihkan catatan ini nanti dari Sampah.",
            "moveChecklistTitle" to "Pindahkan daftar cek ke Sampah?",
            "moveChecklistBody" to "Anda dapat memulihkan daftar cek ini nanti dari Sampah.",
            "move" to "Pindahkan",
            "permanentNoteTitle" to "Hapus catatan secara permanen?",
            "permanentChecklistTitle" to "Hapus daftar cek secara permanen?",
            "permanentBody" to "Item ini tidak dapat dipulihkan setelah dihapus.",
            "cancel" to "Batal"
        ),
        mapOf(
            "trashTitle" to "Papelera",
            "trashEmpty" to "La papelera está vacía. Las notas y listas eliminadas aparecerán aquí.",
            "notesHeader" to "NOTAS",
            "checklistsHeader" to "LISTAS",
            "untitledNote" to "Nota sin título",
            "untitledChecklist" to "Lista sin título",
            "restore" to "Restaurar",
            "deleteForever" to "Eliminar permanentemente",
            "moveNoteTitle" to "¿Mover la nota a la papelera?",
            "moveNoteBody" to "Puedes restaurar esta nota más tarde desde la papelera.",
            "moveChecklistTitle" to "¿Mover la lista a la papelera?",
            "moveChecklistBody" to "Puedes restaurar esta lista más tarde desde la papelera.",
            "move" to "Mover",
            "permanentNoteTitle" to "¿Eliminar la nota permanentemente?",
            "permanentChecklistTitle" to "¿Eliminar la lista permanentemente?",
            "permanentBody" to "Este elemento no se puede restaurar después de eliminarlo.",
            "cancel" to "Cancelar"
        ),
        mapOf(
            "trashTitle" to "Corbeille",
            "trashEmpty" to "La corbeille est vide. Les notes et listes supprimées apparaîtront ici.",
            "notesHeader" to "NOTES",
            "checklistsHeader" to "LISTES",
            "untitledNote" to "Note sans titre",
            "untitledChecklist" to "Liste sans titre",
            "restore" to "Restaurer",
            "deleteForever" to "Supprimer définitivement",
            "moveNoteTitle" to "Déplacer la note vers la corbeille ?",
            "moveNoteBody" to "Vous pourrez restaurer cette note depuis la corbeille.",
            "moveChecklistTitle" to "Déplacer la liste vers la corbeille ?",
            "moveChecklistBody" to "Vous pourrez restaurer cette liste depuis la corbeille.",
            "move" to "Déplacer",
            "permanentNoteTitle" to "Supprimer définitivement la note ?",
            "permanentChecklistTitle" to "Supprimer définitivement la liste ?",
            "permanentBody" to "Cet élément ne peut pas être restauré après sa suppression.",
            "cancel" to "Annuler"
        ),
        mapOf(
            "trashTitle" to "Papierkorb",
            "trashEmpty" to "Der Papierkorb ist leer. Gelöschte Notizen und Checklisten erscheinen hier.",
            "notesHeader" to "NOTIZEN",
            "checklistsHeader" to "CHECKLISTEN",
            "untitledNote" to "Unbenannte Notiz",
            "untitledChecklist" to "Unbenannte Checkliste",
            "restore" to "Wiederherstellen",
            "deleteForever" to "Endgültig löschen",
            "moveNoteTitle" to "Notiz in den Papierkorb verschieben?",
            "moveNoteBody" to "Du kannst diese Notiz später aus dem Papierkorb wiederherstellen.",
            "moveChecklistTitle" to "Checkliste in den Papierkorb verschieben?",
            "moveChecklistBody" to "Du kannst diese Checkliste später aus dem Papierkorb wiederherstellen.",
            "move" to "Verschieben",
            "permanentNoteTitle" to "Notiz endgültig löschen?",
            "permanentChecklistTitle" to "Checkliste endgültig löschen?",
            "permanentBody" to "Dieser Eintrag kann nach dem Löschen nicht wiederhergestellt werden.",
            "cancel" to "Abbrechen"
        ),
        mapOf(
            "trashTitle" to "Lixeira",
            "trashEmpty" to "A lixeira está vazia. As notas e listas excluídas aparecerão aqui.",
            "notesHeader" to "NOTAS",
            "checklistsHeader" to "LISTAS",
            "untitledNote" to "Nota sem título",
            "untitledChecklist" to "Lista sem título",
            "restore" to "Restaurar",
            "deleteForever" to "Excluir permanentemente",
            "moveNoteTitle" to "Mover nota para a lixeira?",
            "moveNoteBody" to "Você pode restaurar esta nota depois pela lixeira.",
            "moveChecklistTitle" to "Mover lista para a lixeira?",
            "moveChecklistBody" to "Você pode restaurar esta lista depois pela lixeira.",
            "move" to "Mover",
            "permanentNoteTitle" to "Excluir nota permanentemente?",
            "permanentChecklistTitle" to "Excluir lista permanentemente?",
            "permanentBody" to "Este item não pode ser restaurado depois de excluído.",
            "cancel" to "Cancelar"
        ),
        mapOf(
            "trashTitle" to "Cestino",
            "trashEmpty" to "Il cestino è vuoto. Le note e gli elenchi eliminati appariranno qui.",
            "notesHeader" to "NOTE",
            "checklistsHeader" to "ELENCHI",
            "untitledNote" to "Nota senza titolo",
            "untitledChecklist" to "Elenco senza titolo",
            "restore" to "Ripristina",
            "deleteForever" to "Elimina definitivamente",
            "moveNoteTitle" to "Spostare la nota nel cestino?",
            "moveNoteBody" to "Puoi ripristinare questa nota in seguito dal cestino.",
            "moveChecklistTitle" to "Spostare l’elenco nel cestino?",
            "moveChecklistBody" to "Puoi ripristinare questo elenco in seguito dal cestino.",
            "move" to "Sposta",
            "permanentNoteTitle" to "Eliminare definitivamente la nota?",
            "permanentChecklistTitle" to "Eliminare definitivamente l’elenco?",
            "permanentBody" to "Questo elemento non può essere ripristinato dopo l’eliminazione.",
            "cancel" to "Annulla"
        ),
        mapOf(
            "trashTitle" to "ゴミ箱",
            "trashEmpty" to "ゴミ箱は空です。削除したノートやリストがここに表示されます。",
            "notesHeader" to "ノート",
            "checklistsHeader" to "チェックリスト",
            "untitledNote" to "無題のノート",
            "untitledChecklist" to "無題のリスト",
            "restore" to "復元",
            "deleteForever" to "完全に削除",
            "moveNoteTitle" to "ノートをゴミ箱に移動しますか？",
            "moveNoteBody" to "このノートは後でゴミ箱から復元できます。",
            "moveChecklistTitle" to "リストをゴミ箱に移動しますか？",
            "moveChecklistBody" to "このリストは後でゴミ箱から復元できます。",
            "move" to "移動",
            "permanentNoteTitle" to "ノートを完全に削除しますか？",
            "permanentChecklistTitle" to "リストを完全に削除しますか？",
            "permanentBody" to "削除後、この項目は復元できません。",
            "cancel" to "キャンセル"
        ),
        mapOf(
            "trashTitle" to "휴지통",
            "trashEmpty" to "휴지통이 비어 있습니다. 삭제된 메모와 체크리스트가 여기에 표시됩니다.",
            "notesHeader" to "메모",
            "checklistsHeader" to "체크리스트",
            "untitledNote" to "제목 없는 메모",
            "untitledChecklist" to "제목 없는 체크리스트",
            "restore" to "복원",
            "deleteForever" to "영구 삭제",
            "moveNoteTitle" to "메모를 휴지통으로 이동할까요?",
            "moveNoteBody" to "이 메모는 나중에 휴지통에서 복원할 수 있습니다.",
            "moveChecklistTitle" to "체크리스트를 휴지통으로 이동할까요?",
            "moveChecklistBody" to "이 체크리스트는 나중에 휴지통에서 복원할 수 있습니다.",
            "move" to "이동",
            "permanentNoteTitle" to "메모를 영구 삭제할까요?",
            "permanentChecklistTitle" to "체크리스트를 영구 삭제할까요?",
            "permanentBody" to "삭제한 항목은 복원할 수 없습니다.",
            "cancel" to "취소"
        ),
        mapOf(
            "trashTitle" to "回收站",
            "trashEmpty" to "回收站为空。已删除的笔记和清单会显示在这里。",
            "notesHeader" to "笔记",
            "checklistsHeader" to "清单",
            "untitledNote" to "无标题笔记",
            "untitledChecklist" to "无标题清单",
            "restore" to "恢复",
            "deleteForever" to "永久删除",
            "moveNoteTitle" to "将笔记移至回收站？",
            "moveNoteBody" to "您以后可以从回收站恢复此笔记。",
            "moveChecklistTitle" to "将清单移至回收站？",
            "moveChecklistBody" to "您以后可以从回收站恢复此清单。",
            "move" to "移动",
            "permanentNoteTitle" to "永久删除笔记？",
            "permanentChecklistTitle" to "永久删除清单？",
            "permanentBody" to "此项目删除后无法恢复。",
            "cancel" to "取消"
        ),
        mapOf(
            "trashTitle" to "سلة المهملات",
            "trashEmpty" to "سلة المهملات فارغة. ستظهر الملاحظات والقوائم المحذوفة هنا.",
            "notesHeader" to "الملاحظات",
            "checklistsHeader" to "القوائم",
            "untitledNote" to "ملاحظة بلا عنوان",
            "untitledChecklist" to "قائمة بلا عنوان",
            "restore" to "استعادة",
            "deleteForever" to "حذف نهائي",
            "moveNoteTitle" to "هل تريد نقل الملاحظة إلى سلة المهملات؟",
            "moveNoteBody" to "يمكنك استعادة هذه الملاحظة لاحقًا من سلة المهملات.",
            "moveChecklistTitle" to "هل تريد نقل القائمة إلى سلة المهملات؟",
            "moveChecklistBody" to "يمكنك استعادة هذه القائمة لاحقًا من سلة المهملات.",
            "move" to "نقل",
            "permanentNoteTitle" to "هل تريد حذف الملاحظة نهائيًا؟",
            "permanentChecklistTitle" to "هل تريد حذف القائمة نهائيًا؟",
            "permanentBody" to "لا يمكن استعادة هذا العنصر بعد حذفه.",
            "cancel" to "إلغاء"
        ),
        mapOf(
            "trashTitle" to "ट्रैश",
            "trashEmpty" to "ट्रैश खाली है। हटाए गए नोट और सूचियाँ यहाँ दिखाई देंगी।",
            "notesHeader" to "नोट्स",
            "checklistsHeader" to "सूचियाँ",
            "untitledNote" to "बिना शीर्षक का नोट",
            "untitledChecklist" to "बिना शीर्षक की सूची",
            "restore" to "पुनर्स्थापित करें",
            "deleteForever" to "स्थायी रूप से हटाएँ",
            "moveNoteTitle" to "नोट को ट्रैश में भेजें?",
            "moveNoteBody" to "आप इस नोट को बाद में ट्रैश से पुनर्स्थापित कर सकते हैं।",
            "moveChecklistTitle" to "सूची को ट्रैश में भेजें?",
            "moveChecklistBody" to "आप इस सूची को बाद में ट्रैश से पुनर्स्थापित कर सकते हैं।",
            "move" to "भेजें",
            "permanentNoteTitle" to "नोट को स्थायी रूप से हटाएँ?",
            "permanentChecklistTitle" to "सूची को स्थायी रूप से हटाएँ?",
            "permanentBody" to "हटाने के बाद इस आइटम को पुनर्स्थापित नहीं किया जा सकता।",
            "cancel" to "रद्द करें"
        ),
        mapOf(
            "trashTitle" to "Çöp Kutusu",
            "trashEmpty" to "Çöp kutusu boş. Silinen notlar ve listeler burada görünür.",
            "notesHeader" to "NOTLAR",
            "checklistsHeader" to "LİSTELER",
            "untitledNote" to "Başlıksız not",
            "untitledChecklist" to "Başlıksız liste",
            "restore" to "Geri yükle",
            "deleteForever" to "Kalıcı olarak sil",
            "moveNoteTitle" to "Not çöp kutusuna taşınsın mı?",
            "moveNoteBody" to "Bu notu daha sonra çöp kutusundan geri yükleyebilirsiniz.",
            "moveChecklistTitle" to "Liste çöp kutusuna taşınsın mı?",
            "moveChecklistBody" to "Bu listeyi daha sonra çöp kutusundan geri yükleyebilirsiniz.",
            "move" to "Taşı",
            "permanentNoteTitle" to "Not kalıcı olarak silinsin mi?",
            "permanentChecklistTitle" to "Liste kalıcı olarak silinsin mi?",
            "permanentBody" to "Bu öğe silindikten sonra geri yüklenemez.",
            "cancel" to "İptal"
        ),
        mapOf(
            "trashTitle" to "Корзина",
            "trashEmpty" to "Корзина пуста. Удалённые заметки и списки появятся здесь.",
            "notesHeader" to "ЗАМЕТКИ",
            "checklistsHeader" to "СПИСКИ",
            "untitledNote" to "Заметка без названия",
            "untitledChecklist" to "Список без названия",
            "restore" to "Восстановить",
            "deleteForever" to "Удалить навсегда",
            "moveNoteTitle" to "Переместить заметку в корзину?",
            "moveNoteBody" to "Позже вы сможете восстановить эту заметку из корзины.",
            "moveChecklistTitle" to "Переместить список в корзину?",
            "moveChecklistBody" to "Позже вы сможете восстановить этот список из корзины.",
            "move" to "Переместить",
            "permanentNoteTitle" to "Удалить заметку навсегда?",
            "permanentChecklistTitle" to "Удалить список навсегда?",
            "permanentBody" to "Этот элемент нельзя восстановить после удаления.",
            "cancel" to "Отмена"
        ),
        mapOf(
            "trashTitle" to "Prullenbak",
            "trashEmpty" to "De prullenbak is leeg. Verwijderde notities en checklists verschijnen hier.",
            "notesHeader" to "NOTITIES",
            "checklistsHeader" to "CHECKLISTS",
            "untitledNote" to "Naamloze notitie",
            "untitledChecklist" to "Naamloze checklist",
            "restore" to "Herstellen",
            "deleteForever" to "Permanent verwijderen",
            "moveNoteTitle" to "Notitie naar de prullenbak verplaatsen?",
            "moveNoteBody" to "Je kunt deze notitie later herstellen vanuit de prullenbak.",
            "moveChecklistTitle" to "Checklist naar de prullenbak verplaatsen?",
            "moveChecklistBody" to "Je kunt deze checklist later herstellen vanuit de prullenbak.",
            "move" to "Verplaatsen",
            "permanentNoteTitle" to "Notitie permanent verwijderen?",
            "permanentChecklistTitle" to "Checklist permanent verwijderen?",
            "permanentBody" to "Dit item kan na verwijdering niet worden hersteld.",
            "cancel" to "Annuleren"
        ),
        mapOf(
            "trashTitle" to "ถังขยะ",
            "trashEmpty" to "ถังขยะว่างเปล่า โน้ตและรายการที่ลบจะแสดงที่นี่",
            "notesHeader" to "โน้ต",
            "checklistsHeader" to "รายการ",
            "untitledNote" to "โน้ตไม่มีชื่อ",
            "untitledChecklist" to "รายการไม่มีชื่อ",
            "restore" to "กู้คืน",
            "deleteForever" to "ลบถาวร",
            "moveNoteTitle" to "ย้ายโน้ตไปถังขยะหรือไม่",
            "moveNoteBody" to "คุณสามารถกู้คืนโน้ตนี้จากถังขยะได้ภายหลัง",
            "moveChecklistTitle" to "ย้ายรายการไปถังขยะหรือไม่",
            "moveChecklistBody" to "คุณสามารถกู้คืนรายการนี้จากถังขยะได้ภายหลัง",
            "move" to "ย้าย",
            "permanentNoteTitle" to "ลบโน้ตถาวรหรือไม่",
            "permanentChecklistTitle" to "ลบรายการถาวรหรือไม่",
            "permanentBody" to "รายการนี้ไม่สามารถกู้คืนได้หลังจากลบ",
            "cancel" to "ยกเลิก"
        ),
        mapOf(
            "trashTitle" to "Thùng rác",
            "trashEmpty" to "Thùng rác trống. Ghi chú và danh sách đã xóa sẽ xuất hiện tại đây.",
            "notesHeader" to "GHI CHÚ",
            "checklistsHeader" to "DANH SÁCH",
            "untitledNote" to "Ghi chú chưa có tiêu đề",
            "untitledChecklist" to "Danh sách chưa có tiêu đề",
            "restore" to "Khôi phục",
            "deleteForever" to "Xóa vĩnh viễn",
            "moveNoteTitle" to "Chuyển ghi chú vào thùng rác?",
            "moveNoteBody" to "Bạn có thể khôi phục ghi chú này từ thùng rác sau.",
            "moveChecklistTitle" to "Chuyển danh sách vào thùng rác?",
            "moveChecklistBody" to "Bạn có thể khôi phục danh sách này từ thùng rác sau.",
            "move" to "Chuyển",
            "permanentNoteTitle" to "Xóa ghi chú vĩnh viễn?",
            "permanentChecklistTitle" to "Xóa danh sách vĩnh viễn?",
            "permanentBody" to "Mục này không thể khôi phục sau khi xóa.",
            "cancel" to "Hủy"
        ),
        mapOf(
            "trashTitle" to "ট্র্যাশ",
            "trashEmpty" to "ট্র্যাশ খালি। মুছে ফেলা নোট ও তালিকা এখানে দেখা যাবে।",
            "notesHeader" to "নোট",
            "checklistsHeader" to "তালিকা",
            "untitledNote" to "শিরোনামহীন নোট",
            "untitledChecklist" to "শিরোনামহীন তালিকা",
            "restore" to "পুনরুদ্ধার",
            "deleteForever" to "স্থায়ীভাবে মুছুন",
            "moveNoteTitle" to "নোটটি ট্র্যাশে সরাবেন?",
            "moveNoteBody" to "আপনি পরে ট্র্যাশ থেকে এই নোটটি পুনরুদ্ধার করতে পারবেন।",
            "moveChecklistTitle" to "তালিকাটি ট্র্যাশে সরাবেন?",
            "moveChecklistBody" to "আপনি পরে ট্র্যাশ থেকে এই তালিকাটি পুনরুদ্ধার করতে পারবেন।",
            "move" to "সরান",
            "permanentNoteTitle" to "নোটটি স্থায়ীভাবে মুছবেন?",
            "permanentChecklistTitle" to "তালিকাটি স্থায়ীভাবে মুছবেন?",
            "permanentBody" to "মুছে ফেলার পর এই আইটেমটি পুনরুদ্ধার করা যাবে না।",
            "cancel" to "বাতিল"
        ),
        mapOf(
            "trashTitle" to "کوڑا دان",
            "trashEmpty" to "کوڑا دان خالی ہے۔ حذف شدہ نوٹس اور فہرستیں یہاں دکھائی دیں گی۔",
            "notesHeader" to "نوٹس",
            "checklistsHeader" to "فہرستیں",
            "untitledNote" to "بلا عنوان نوٹ",
            "untitledChecklist" to "بلا عنوان فہرست",
            "restore" to "بحال کریں",
            "deleteForever" to "مستقل حذف کریں",
            "moveNoteTitle" to "نوٹ کو کوڑے دان میں منتقل کریں؟",
            "moveNoteBody" to "آپ اس نوٹ کو بعد میں کوڑے دان سے بحال کر سکتے ہیں۔",
            "moveChecklistTitle" to "فہرست کو کوڑے دان میں منتقل کریں؟",
            "moveChecklistBody" to "آپ اس فہرست کو بعد میں کوڑے دان سے بحال کر سکتے ہیں۔",
            "move" to "منتقل کریں",
            "permanentNoteTitle" to "نوٹ مستقل حذف کریں؟",
            "permanentChecklistTitle" to "فہرست مستقل حذف کریں؟",
            "permanentBody" to "حذف ہونے کے بعد یہ آئٹم بحال نہیں کیا جا سکتا۔",
            "cancel" to "منسوخ"
        ),
        mapOf(
            "trashTitle" to "Kosz",
            "trashEmpty" to "Kosz jest pusty. Usunięte notatki i listy pojawią się tutaj.",
            "notesHeader" to "NOTATKI",
            "checklistsHeader" to "LISTY",
            "untitledNote" to "Notatka bez tytułu",
            "untitledChecklist" to "Lista bez tytułu",
            "restore" to "Przywróć",
            "deleteForever" to "Usuń na zawsze",
            "moveNoteTitle" to "Przenieść notatkę do kosza?",
            "moveNoteBody" to "Możesz później przywrócić tę notatkę z kosza.",
            "moveChecklistTitle" to "Przenieść listę do kosza?",
            "moveChecklistBody" to "Możesz później przywrócić tę listę z kosza.",
            "move" to "Przenieś",
            "permanentNoteTitle" to "Usunąć notatkę na zawsze?",
            "permanentChecklistTitle" to "Usunąć listę na zawsze?",
            "permanentBody" to "Tego elementu nie można przywrócić po usunięciu.",
            "cancel" to "Anuluj"
        )
    )
    return translations.getOrNull(languageIndex)?.get(key) ?: translations.first().getValue(key)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun NoteCardTypeIcon(
    isNote: Boolean,
    tint: Color,
    modifier: Modifier = Modifier
) {
    androidx.compose.foundation.Canvas(modifier = modifier) {
        val sx = size.width / 24f
        val sy = size.height / 24f
        fun pt(x: Float, y: Float) = androidx.compose.ui.geometry.Offset(x * sx, y * sy)
        val lineWidth = 1.8f * sx
        val outline = androidx.compose.ui.graphics.drawscope.Stroke(width = lineWidth)
        // Lembar kertas dengan sudut kanan atas terlipat.
        val paper = androidx.compose.ui.graphics.Path().apply {
            moveTo(4f * sx, 2f * sy)
            lineTo(15f * sx, 2f * sy)
            lineTo(20f * sx, 7f * sy)
            lineTo(20f * sx, 21f * sy)
            lineTo(4f * sx, 21f * sy)
            close()
        }
        drawPath(paper, tint, style = outline)
        drawLine(tint, pt(15f, 2.5f), pt(15f, 7f), lineWidth)
        drawLine(tint, pt(15f, 7f), pt(19.5f, 7f), lineWidth)
        if (isNote) {
            // Garis tulisan dan bolpoin diagonal.
            drawLine(tint, pt(7f, 10f), pt(16f, 10f), lineWidth)
            drawLine(tint, pt(7f, 13.5f), pt(13f, 13.5f), lineWidth)
            drawLine(tint, pt(7f, 17f), pt(11f, 17f), lineWidth)
            drawLine(tint, pt(13f, 19f), pt(20.5f, 11.5f), 2.4f * sx)
            drawLine(tint, pt(18.8f, 11.2f), pt(20.8f, 13.2f), 2.4f * sx)
            drawLine(tint, pt(12.5f, 19.5f), pt(13f, 17.8f), 1.6f * sx)
        } else {
            // Tiga kotak ceklis dengan tanda centang dan garis teks.
            for (y in listOf(9f, 13f, 17f)) {
                drawRoundRect(
                    color = tint,
                    topLeft = pt(6f, y - 1.2f),
                    size = androidx.compose.ui.geometry.Size(2.5f * sx, 2.5f * sy),
                    cornerRadius = androidx.compose.ui.geometry.CornerRadius(0.45f * sx),
                    style = outline
                )
                drawLine(tint, pt(10f, y), pt(17.5f, y), lineWidth)
            }
            drawLine(tint, pt(6.3f, 9f), pt(7.1f, 9.8f), 1.1f * sx)
            drawLine(tint, pt(7.1f, 9.8f), pt(8.4f, 8.2f), 1.1f * sx)
            drawLine(tint, pt(6.3f, 17f), pt(7.1f, 17.8f), 1.1f * sx)
            drawLine(tint, pt(7.1f, 17.8f), pt(8.4f, 16.2f), 1.1f * sx)
        }
    }
}

@Composable
private fun DrawerMenuRow(
    icon: ImageVector,
    label: String,
    showDot: Boolean = false,
    selected: Boolean = false,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth().height(40.dp)
            .background(if (selected) Color(0xFFF7EFE8) else Color.Transparent)
            .clickable(onClick = onClick).padding(horizontal = 5.dp),
        verticalAlignment = androidx.compose.ui.Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = null, tint = if (selected) Color(0xFF9A6A45) else Color(0xFFA8ADB4), modifier = Modifier.size(30.dp).padding(5.dp))
        Text(label, modifier = Modifier.weight(1f).padding(start = 5.dp), color = if (selected) Color(0xFF9A6A45) else Color(0xFF24272B), fontSize = 12.sp)
        if (showDot) Box(modifier = Modifier.padding(end = 8.dp).size(7.dp).background(Color(0xFFE85D62), androidx.compose.foundation.shape.CircleShape))
        Icon(Icons.Default.ChevronRight, contentDescription = null, tint = Color(0xFF45494E), modifier = Modifier.size(18.dp))
    }
}

@OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)
@Composable
private fun FlexNoteApp(dao: NoteDao, checklistDao: ChecklistDao, adsInitialized: Boolean) {
    val context = LocalContext.current
    val hostActivity = context as? ComponentActivity
    val configuration = LocalConfiguration.current
    val keyboardController = LocalSoftwareKeyboardController.current
    val focusManager = LocalFocusManager.current
    val imeVisible = WindowInsets.ime.getBottom(LocalDensity.current) > 0
    var selected by remember { mutableIntStateOf(0) }
    var showNavigationMenu by remember { mutableStateOf(false) }
    var drawerNotice by remember { mutableStateOf<String?>(null) }
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    var showCreateMenu by remember { mutableStateOf(false) }
    var showAudioRecorder by remember { mutableStateOf(false) }
    var searchExpanded by remember { mutableStateOf(false) }
    var isListView by remember { mutableStateOf(context.getSharedPreferences("flexnote_settings", android.content.Context.MODE_PRIVATE).getBoolean("note_list_view", false)) }
    var homeOverflow by remember { mutableStateOf(false) }
    var showSettingsPanel by remember { mutableStateOf(false) }
    var showRecommendationDialog by remember { mutableStateOf(false) }
    var showMoreAppsPanel by remember { mutableStateOf(false) }
    var noteMenuId by remember { mutableStateOf(-1L) }
    val languages = listOf("English", "Bahasa Indonesia", "Español", "Français", "Deutsch", "Português", "Italiano", "日本語", "한국어", "中文", "العربية", "हिन्दी", "Türkçe", "Русский", "Nederlands", "ไทย", "Tiếng Việt", "বাংলা", "اردو", "Polski")
    var languagePreference by remember { mutableIntStateOf(context.getSharedPreferences("flexnote_settings", android.content.Context.MODE_PRIVATE).getInt("language_choice", -1).coerceIn(-1, 19)) }
    var showLanguagePicker by remember { mutableStateOf(false) }
    val deviceLanguageChoice = languageIndexForLocale(configuration.locales.get(0) ?: java.util.Locale.getDefault())
    val languageChoice = if (languagePreference == -1) deviceLanguageChoice else languagePreference
    val items = listOf(
        NavItem(tr("Notes", languageChoice), Icons.Default.Description),
        NavItem(tr("Checklist", languageChoice), Icons.Default.CheckBox),
        NavItem(tr("Themes", languageChoice), Icons.Default.Palette),
        NavItem(tr("Settings", languageChoice), Icons.Default.Settings)
    )
    var themeChoice by remember { mutableIntStateOf(context.getSharedPreferences("flexnote_settings", android.content.Context.MODE_PRIVATE).getInt("theme_choice", 8).coerceIn(0, 9)) }
    var themeDraftChoice by remember { mutableIntStateOf(themeChoice) }
    var themeOriginalChoice by remember { mutableIntStateOf(themeChoice) }
    var themeImageChoice by remember { mutableIntStateOf(context.getSharedPreferences("flexnote_settings", android.content.Context.MODE_PRIVATE).getInt("app_theme_image", -1).coerceIn(-1, 59)) }
    var themeDraftImageChoice by remember { mutableIntStateOf(themeImageChoice.coerceAtLeast(0)) }
    var editorImageChoice by remember { mutableIntStateOf(context.getSharedPreferences("flexnote_settings", android.content.Context.MODE_PRIVATE).getInt("editor_theme_image", -1).coerceIn(-1, 59)) }
    var noteBackgroundImageIndex by remember { mutableIntStateOf(-2) }
    var checklistBackgroundImageIndex by remember { mutableIntStateOf(-2) }
    val themeNames = listOf("Paper", "Lavender", "Forest", "Sunset", "Midnight", "Rose", "Mint", "Sand", "Sky", "Plum")
    val appHeaderColors = listOf(0xFFFBAC47L,0xFF8064B5L,0xFF477A55L,0xFFD87942L,0xFF292D35L,0xFFC45D78L,0xFF3C9B83L,0xFF9A7954L,0xFF176B8A,0xFF7653A2L)
    val statusBarThemeColor = appHeaderColors[themeChoice].toInt()
    SideEffect {
        hostActivity?.window?.let { window ->
            window.statusBarColor = statusBarThemeColor
            val flags = window.decorView.systemUiVisibility
            val useDarkIcons = colorLuminance(statusBarThemeColor) >= 0.42f
            window.decorView.systemUiVisibility = if (useDarkIcons) {
                flags or android.view.View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR
            } else {
                flags and android.view.View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR.inv()
            }
        }
    }
    val appAccentColors = listOf(0xFF9A6A45L,0xFF6650A4L,0xFF376B45L,0xFFB85B2EL,0xFF454B58L,0xFFA84360L,0xFF287B68L,0xFF80613FL,0xFF10536F,0xFF63428FL)
    val themeColors = listOf(
        Color(0xFFFFF7D6), Color(0xFFF1EAFE), Color(0xFFE8F4E8), Color(0xFFFFF0E5), Color(0xFF20242C),
        Color(0xFFFFEAF0), Color(0xFFE4F5EF), Color(0xFFF5EBDD), Color(0xFFE4F5F8), Color(0xFFF0E8F7)
    )
    val appThemeBitmap = remember(themeImageChoice) { if (themeImageChoice >= 0) runCatching { context.assets.open("theme_images/theme_image_${(themeImageChoice + 1).toString().padStart(2, '0')}.jpg").use { BitmapFactory.decodeStream(it) } }.getOrNull() else null }
    val editorThemeBitmap = remember(editorImageChoice) { if (editorImageChoice >= 0) runCatching { context.assets.open("theme_images/theme_image_${(editorImageChoice + 1).toString().padStart(2, '0')}.jpg").use { BitmapFactory.decodeStream(it) } }.getOrNull() else null }
    val activeNoteImageIndex = if (noteBackgroundImageIndex == -2) editorImageChoice else noteBackgroundImageIndex
    val activeChecklistImageIndex = if (checklistBackgroundImageIndex == -2) editorImageChoice else checklistBackgroundImageIndex
    val noteEditorThemeBitmap = remember(activeNoteImageIndex) { if (activeNoteImageIndex >= 0) runCatching { context.assets.open("theme_images/theme_image_${(activeNoteImageIndex + 1).toString().padStart(2, '0')}.jpg").use { BitmapFactory.decodeStream(it) } }.getOrNull() else null }
    val checklistEditorThemeBitmap = remember(activeChecklistImageIndex) { if (activeChecklistImageIndex >= 0) runCatching { context.assets.open("theme_images/theme_image_${(activeChecklistImageIndex + 1).toString().padStart(2, '0')}.jpg").use { BitmapFactory.decodeStream(it) } }.getOrNull() else null }
    val themeTextColors = listOf(
        Color(0xFF6B4B35), Color(0xFF392B58), Color(0xFF23452B), Color(0xFF633A20), Color(0xFFF4F4F5),
        Color(0xFF71384B), Color(0xFF245744), Color(0xFF60472F), Color(0xFF204653), Color(0xFF50365F)
    )
    val notes by dao.observeAll().collectAsState(initial = emptyList())
    LaunchedEffect(notes) { FlexNoteWidgetProvider.refreshAll(context) }
    val checklists by checklistDao.observeAll().collectAsState(initial = emptyList())
    LaunchedEffect(Unit) {
        while (true) {
            val expiryCutoff = System.currentTimeMillis() - 60L * 24L * 60L * 60L * 1000L
            dao.permanentlyDeleteExpired(expiryCutoff)
            checklistDao.permanentlyDeleteExpired(expiryCutoff)
            kotlinx.coroutines.delay(60L * 60L * 1000L)
        }
    }
    var showChecklistEditor by remember { mutableStateOf(false) }
    var isSavingChecklist by remember { mutableStateOf(false) }
    var isSavingNote by remember { mutableStateOf(false) }
    var pendingPdfExport by remember { mutableStateOf<Pair<String, String>?>(null) }
    var checklistEditorMenuExpanded by remember { mutableStateOf(false) }
    var editingChecklist by remember { mutableStateOf<ChecklistEntity?>(null) }
    var pendingDeleteChecklist by remember { mutableStateOf<ChecklistEntity?>(null) }
    var pendingDeleteNote by remember { mutableStateOf<NoteEntity?>(null) }
    var pendingPermanentChecklist by remember { mutableStateOf<ChecklistEntity?>(null) }
    var pendingPermanentNote by remember { mutableStateOf<NoteEntity?>(null) }
    var checklistTitle by remember { mutableStateOf("") }
    var checklistSearch by remember { mutableStateOf("") }
    var checklistItems by remember { mutableStateOf("") }
    var checklistFocusTarget by remember { mutableIntStateOf(-1) }
    val scope = rememberCoroutineScope()
    var editing by remember { mutableStateOf<NoteEntity?>(null) }
    var pendingUnlockNote by remember { mutableStateOf<NoteEntity?>(null) }
    var showEditor by remember { mutableStateOf(false) }
    var noteEditorMenuExpanded by remember { mutableStateOf(false) }
    var showNoteColorPicker by remember { mutableStateOf(false) }
    var themeTargetChecklist by remember { mutableStateOf(false) }
    var themeCategory by remember { mutableStateOf("Kertas") }
    var appThemeCategory by remember { mutableStateOf("Images") }
    LaunchedEffect(selected) { if (selected == 2) appThemeCategory = "Images" }
    var themeDraftEditorImage by remember { mutableIntStateOf(editorImageChoice.coerceAtLeast(0)) }
    var themeDraftId by remember { mutableIntStateOf(42) }
    var noteThemeId by remember { mutableIntStateOf(42) }
    var noteHeaderColor by remember { mutableIntStateOf(0xFFCCA982.toInt()) }
    var noteLineColor by remember { mutableIntStateOf(themeRuleColor(themePaperColor(editorThemes.first { it.id == 42 }), 0xFFCCA982.toInt())) }
    var noteTextColor by remember { mutableIntStateOf(0xFF000000.toInt()) }
    var checklistColor by remember { mutableIntStateOf(themePaperColor(editorThemes.first { it.id == 42 })) }
    var checklistThemeId by remember { mutableIntStateOf(42) }
    var checklistHeaderColor by remember { mutableIntStateOf(0xFFCCA982.toInt()) }
    var checklistLineColor by remember { mutableIntStateOf(themeRuleColor(themePaperColor(editorThemes.first { it.id == 42 }), 0xFFCCA982.toInt())) }
    var checklistTextColor by remember { mutableIntStateOf(0xFF000000.toInt()) }
    var showTextColorPicker by remember { mutableStateOf(false) }
    var textColorSelection by remember { mutableStateOf(TextRange.Zero) }
    var bodyTypingColor by remember { mutableIntStateOf(noteTextColor) }
    var showSavedOverlay by remember { mutableStateOf(false) }
    var lastBackPress by remember { mutableStateOf(0L) }
    var noteColor by remember { mutableIntStateOf(themePaperColor(editorThemes.first { it.id == 42 })) }
    var reminderAt by remember { mutableStateOf<Long?>(null) }
    var bodyBold by remember { mutableStateOf(false) }
    var bodyItalic by remember { mutableStateOf(false) }
    var bodyUnderline by remember { mutableStateOf(false) }
    var bodyStrike by remember { mutableStateOf(false) }
    var bodyFontSize by remember { mutableStateOf(18f) }
    var bodyHighlightColor by remember { mutableIntStateOf(0) }
    var title by remember { mutableStateOf("") }
    var body by remember { mutableStateOf("") }
    var bodyField by remember { mutableStateOf(TextFieldValue("")) }
    var noteSearch by remember { mutableStateOf("") }
    var showArchived by remember { mutableStateOf(false) }
    var selectedCategory by remember { mutableStateOf("All") }
    var sortAlphabetically by remember { mutableStateOf(false) }
    BackHandler(enabled = !showEditor && !showChecklistEditor) {
        if (drawerState.isOpen) {
            scope.launch { drawerState.close() }
        } else {
            val now = System.currentTimeMillis()
            if (now - lastBackPress < 2000L) {
                (context as? android.app.Activity)?.finish()
            } else {
                lastBackPress = now
                android.widget.Toast.makeText(context, tr("Exit app", languageChoice), android.widget.Toast.LENGTH_SHORT).show()
            }
        }
    }
    LaunchedEffect(showSavedOverlay) {
        if (showSavedOverlay) {
            delay(1400)
            showSavedOverlay = false
        }
    }
    val filteredNotes = notes.filter { !it.isDeleted && it.isArchived == showArchived && (noteSearch.isBlank() || (!it.isLocked && (it.title.contains(noteSearch, ignoreCase = true) || it.body.contains(noteSearch, ignoreCase = true)))) }.let { filtered -> if (sortAlphabetically) filtered.sortedBy { it.title.lowercase() } else filtered.sortedWith(compareByDescending<NoteEntity> { it.isPinned }.thenByDescending { it.updatedAt }) }

    fun insertAtBodyCursor(inserted: String) {
        val current = bodyField
        val start = minOf(current.selection.start, current.selection.end).coerceIn(0, current.text.length)
        val end = maxOf(current.selection.start, current.selection.end).coerceIn(0, current.text.length)
        val updated = buildAnnotatedString {
            append(current.annotatedString.subSequence(0, start))
            append(inserted)
            append(current.annotatedString.subSequence(end, current.text.length))
        }
        val cursor = start + inserted.length
        bodyField = current.copy(annotatedString = updated, selection = TextRange(cursor))
        body = updated.text
    }

    fun startNewNote() {
        editing = null
        title = ""
        body = ""
        bodyField = TextFieldValue("")
        noteColor = 0xFFE4F5F8.toInt()
        noteBackgroundImageIndex = editorImageChoice
        noteThemeId = 4; noteHeaderColor = 0xFF176B8A.toInt(); noteLineColor = 0xFFB5DFE8.toInt(); noteTextColor = 0xFF000000.toInt()
        bodyTypingColor = noteTextColor
        bodyBold = false; bodyItalic = false; bodyUnderline = false; bodyStrike = false; bodyFontSize = 18f; bodyHighlightColor = 0
        reminderAt = null
        showEditor = true
    }
    fun continueNumberedLine(value: TextFieldValue): TextFieldValue {
        val cursor = value.selection.end.coerceIn(0, value.text.length)
        if (cursor == 0 || value.text.getOrNull(cursor - 1) != '\n') return value
        val previousLine = value.text.substring(0, cursor - 1).substringAfterLast('\n')
        val match = Regex("^(\\s*)(\\d+)\\.\\s*(.*)$").matchEntire(previousLine) ?: return value
        val nextPrefix = match.groupValues[1] + ((match.groupValues[2].toIntOrNull() ?: 0) + 1) + ". "
        val updated = buildAnnotatedString {
            append(value.annotatedString.subSequence(0, cursor))
            append(nextPrefix)
            append(value.annotatedString.subSequence(cursor, value.text.length))
        }
        return value.copy(annotatedString = updated, selection = TextRange(cursor + nextPrefix.length))
    }

    fun saveNoteNow() {
        if (isSavingNote) return
        isSavingNote = true
        val old = editing
        val savedTitle = title.trim()
        val savedBody = bodyField.text
        val savedCategory = "Umum"
        val savedReminder = reminderAt
        val savedSpans = encodeBodySpans(bodyField)
        scope.launch {
            try {
                if (old == null) {
                    val id = dao.insert(NoteEntity(title = savedTitle, body = savedBody, category = savedCategory, backgroundColor = noteColor, reminderAt = savedReminder, themeId = noteThemeId, headerColor = noteHeaderColor, lineColor = noteLineColor, textColor = noteTextColor, backgroundImageIndex = noteBackgroundImageIndex, bodyFontSize = bodyFontSize, bodySpans = savedSpans))
                    runCatching { ReminderScheduler.schedule(context, id, savedTitle, savedBody, savedReminder) }
                } else {
                    dao.update(old.copy(title = savedTitle, body = savedBody, category = savedCategory, backgroundColor = noteColor, reminderAt = savedReminder, themeId = noteThemeId, headerColor = noteHeaderColor, lineColor = noteLineColor, textColor = noteTextColor, backgroundImageIndex = noteBackgroundImageIndex, bodyFontSize = bodyFontSize, bodySpans = savedSpans, updatedAt = System.currentTimeMillis()))
                    runCatching { ReminderScheduler.schedule(context, old.id, savedTitle, savedBody, savedReminder) }
                }
                keyboardController?.hide()
                focusManager.clearFocus()
                showEditor = false
                showSavedOverlay = true
            } catch (error: Exception) {
                drawerNotice = tr("Note could not be saved.", languageChoice)
            } finally { isSavingNote = false }
        }
    }

    fun startEdit(note: NoteEntity) {
        editing = note
        title = note.title
        body = note.body
        bodyField = restoreBodyField(note.body, note.bodySpans)
        noteColor = note.backgroundColor
        bodyTypingColor = 0xFF000000.toInt()
        noteThemeId = note.themeId; noteHeaderColor = note.headerColor; noteLineColor = note.lineColor; noteTextColor = 0xFF000000.toInt()
        noteBackgroundImageIndex = note.backgroundImageIndex
        bodyBold = note.bodyBold; bodyItalic = note.bodyItalic; bodyUnderline = note.bodyUnderline; bodyStrike = false
        bodyFontSize = note.bodyFontSize.coerceIn(12f, 32f); bodyHighlightColor = note.bodyHighlightColor
        reminderAt = note.reminderAt
        showEditor = true
    }
    val notificationPermissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (!granted) drawerNotice = tr("Reminder saved but notifications are disabled until permission is granted.", languageChoice)
    }
    val unlockLauncher = rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        val note = pendingUnlockNote
        pendingUnlockNote = null
        if (result.resultCode == android.app.Activity.RESULT_OK && note != null) {
            scope.launch {
                val unlocked = note.copy(isLocked = false, updatedAt = System.currentTimeMillis())
                dao.update(unlocked)
                startEdit(unlocked)
            }
        } else if (note != null) {
            drawerNotice = tr("Authentication cancelled. Notes remain locked.", languageChoice)
        }
    }
    fun openNote(note: NoteEntity) {
        if (!note.isLocked) {
            startEdit(note)
            return
        }
        val keyguard = context.getSystemService(android.content.Context.KEYGUARD_SERVICE) as android.app.KeyguardManager
        if (!keyguard.isDeviceSecure) {
            drawerNotice = tr("Set up a device screen lock before opening locked notes.", languageChoice)
            return
        }
        val authIntent = keyguard.createConfirmDeviceCredentialIntent(tr("Unlock note", languageChoice), tr("Verify your identity to continue.", languageChoice))
        if (authIntent == null) {
            drawerNotice = tr("Device authentication is unavailable.", languageChoice)
        } else {
            pendingUnlockNote = note
            unlockLauncher.launch(authIntent)
        }
    }
    val voiceInputLauncher = rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        val spokenText = result.data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)?.firstOrNull()
        if (!spokenText.isNullOrBlank()) {
            if (!showEditor) startNewNote()
            if (title.isBlank()) title = tr("AI Voice Note", languageChoice)
            insertAtBodyCursor(if (bodyField.text.isBlank()) spokenText else "\n$spokenText")
        }
    }


    fun launchVoiceInput() {
        if (!SpeechRecognizer.isRecognitionAvailable(context)) {
            drawerNotice = tr("Speech recognition is unavailable on this device. Enable Android speech recognition first.", languageChoice)
            return
        }
        val selectedLanguage = when (languageChoice) {
            1 -> "id-ID"; 2 -> "es-ES"; 3 -> "fr-FR"; 4 -> "de-DE"; 5 -> "pt-PT"; 6 -> "it-IT"
            7 -> "ja-JP"; 8 -> "ko-KR"; 9 -> "zh-CN"; 10 -> "ar-SA"; 11 -> "hi-IN"
            12 -> "tr-TR"; 13 -> "ru-RU"; 14 -> "nl-NL"; 15 -> "th-TH"; 16 -> "vi-VN"
            17 -> "bn-BD"; 18 -> "ur-PK"; 19 -> "pl-PL"; else -> "en-US"
        }
        val voiceIntent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, selectedLanguage)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_PREFERENCE, selectedLanguage)
            putExtra(RecognizerIntent.EXTRA_PROMPT, tr("Speak now", languageChoice))
        }
        runCatching { voiceInputLauncher.launch(voiceIntent) }
            .onFailure { drawerNotice = tr("Could not open speech recognition.", languageChoice) }
    }

    val pdfExportLauncher = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/pdf")) { uri ->
        val exportData = pendingPdfExport
        pendingPdfExport = null
        if (uri != null && exportData != null) {
            scope.launch(Dispatchers.IO) {
                val result = runCatching { writeNotePdf(context, uri, exportData.first, exportData.second) }
                withContext(Dispatchers.Main) {
                    drawerNotice = if (result.isSuccess) tr("PDF saved.", languageChoice) else tr("Could not create PDF.", languageChoice)
                }
            }
        }
    }
    val backupLauncher = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/json")) { uri ->
        if (uri != null) {
            scope.launch {
                val outcome = runCatching {
                    val backup = org.json.JSONObject().apply {
                        put("formatVersion", 1)
                        put("exportedAt", System.currentTimeMillis())
                        put("notes", org.json.JSONArray().apply {
                            dao.getAll().forEach { note ->
                                put(org.json.JSONObject().apply {
                                    put("id", note.id)
                                    put("title", note.title)
                                    put("body", note.body)
                                    put("updatedAt", note.updatedAt)
                                    put("isPinned", note.isPinned)
                                    put("isArchived", note.isArchived)
                                    put("category", note.category)
                                    put("isDeleted", note.isDeleted)
                                    put("backgroundColor", note.backgroundColor)
                                    put("reminderAt", note.reminderAt)
                                    put("bodyBold", note.bodyBold)
                                    put("bodyItalic", note.bodyItalic)
                                    put("bodyUnderline", note.bodyUnderline)
                                    put("bodyFontSize", note.bodyFontSize)
                                    put("bodyHighlightColor", note.bodyHighlightColor)
                                    put("bodySpans", note.bodySpans)
                                    put("isLocked", note.isLocked)
                                })
                            }
                        })
                        put("checklists", org.json.JSONArray().apply {
                            checklistDao.getAll().forEach { list ->
                                put(org.json.JSONObject().apply {
                                    put("id", list.id)
                                    put("title", list.title)
                                    put("items", list.items)
                                    put("updatedAt", list.updatedAt)
                                    put("isDeleted", list.isDeleted)
                                })
                            }
                        })
                    }
                    val output = context.contentResolver.openOutputStream(uri) ?: error(tr("Backup file could not be opened.", languageChoice))
                    output.bufferedWriter().use { it.write(backup.toString(2)) }
                }
                drawerNotice = if (outcome.isSuccess) {
                    tr("Flex Note backup created.", languageChoice)
                } else {
                    tr("Could not create backup.", languageChoice)
                }
            }
        }
    }

    val restoreLauncher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            scope.launch {
                val outcome = runCatching {
                    val raw = context.contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() }
                        ?: error(tr("Backup file could not be read.", languageChoice))
                    val backup = org.json.JSONObject(raw)
                    val noteArray = backup.optJSONArray("notes") ?: org.json.JSONArray()
                    val checklistArray = backup.optJSONArray("checklists") ?: org.json.JSONArray()
                    if (!backup.has("notes") && !backup.has("checklists")) error(tr("Backup file format is not recognized.", languageChoice))

                    val importedNotes = buildList {
                        for (index in 0 until noteArray.length()) {
                            val item = noteArray.getJSONObject(index)
                            add(NoteEntity(
                                id = item.optLong("id"),
                                title = item.optString("title"),
                                body = item.optString("body"),
                                updatedAt = item.optLong("updatedAt", System.currentTimeMillis()),
                                isPinned = item.optBoolean("isPinned"),
                                isArchived = item.optBoolean("isArchived"),
                                category = item.optString("category", "Umum"),
                                isDeleted = item.optBoolean("isDeleted"),
                                backgroundColor = item.optInt("backgroundColor", 0xFFFFEDDE.toInt()),
                                reminderAt = if (item.has("reminderAt") && !item.isNull("reminderAt")) item.optLong("reminderAt") else null,
                                bodyBold = item.optBoolean("bodyBold", false),
                                bodyItalic = item.optBoolean("bodyItalic", false),
                                bodyUnderline = item.optBoolean("bodyUnderline", false),
                                bodyFontSize = item.optDouble("bodyFontSize", 18.0).toFloat().coerceIn(12f, 32f),
                                bodyHighlightColor = item.optInt("bodyHighlightColor", 0),
                                bodySpans = item.optString("bodySpans", "[]"),
                                isLocked = item.optBoolean("isLocked", false)
                            ))
                        }
                    }
                    val importedChecklists = buildList {
                        for (index in 0 until checklistArray.length()) {
                            val item = checklistArray.getJSONObject(index)
                            add(ChecklistEntity(
                                id = item.optLong("id"),
                                title = item.optString("title"),
                                items = item.optString("items"),
                                updatedAt = item.optLong("updatedAt", System.currentTimeMillis()),
                                isDeleted = item.optBoolean("isDeleted")
                            ))
                        }
                    }
                    if (importedNotes.isNotEmpty()) { dao.insertAll(importedNotes); importedNotes.filterNot { it.isDeleted }.forEach { ReminderScheduler.schedule(context, it.id, it.title, it.body, it.reminderAt) } }
                    if (importedChecklists.isNotEmpty()) checklistDao.insertAll(importedChecklists)
                    tr("Restore completed: {notes} notes and {checklists} checklists processed.", languageChoice).replace("{notes}", importedNotes.size.toString()).replace("{checklists}", importedChecklists.size.toString())
                }
                drawerNotice = outcome.getOrElse {
                    tr("Could not restore data.", languageChoice)
                }
            }
        }
    }

    BackHandler(
        enabled = !showEditor && !showChecklistEditor && !showAudioRecorder &&
            (drawerState.isOpen || showCreateMenu || searchExpanded || showArchived || selected != 0),
        onBack = {
            when {
                drawerState.isOpen -> scope.launch { drawerState.close() }
                showCreateMenu -> showCreateMenu = false
                searchExpanded -> { searchExpanded = false; noteSearch = "" }
                showArchived -> { showArchived = false; noteSearch = "" }
                selected != 0 -> selected = 0
            }
        }
    )

    BackHandler(
        enabled = showEditor || showChecklistEditor,
        onBack = {
            // Back first dismisses the keyboard; a second Back exits the editor.
            if (imeVisible) {
                keyboardController?.hide()
            } else {
                focusManager.clearFocus()
                if (showEditor) showEditor = false
                else {
                    editingChecklist = null
                    showChecklistEditor = false
                }
            }
        }
    )


    val recommendationTitle = when (languageChoice) {
        1 -> "Rekomendasikan ke Teman"; 2 -> "Recomendar a amigos"; 3 -> "Recommander à des amis"
        4 -> "Freunden empfehlen"; 5 -> "Recomendar a amigos"; 6 -> "Consiglia agli amici"
        7 -> "友達におすすめ"; 8 -> "친구에게 추천하기"; 9 -> "推荐给朋友"; 10 -> "اقترح التطبيق على الأصدقاء"
        11 -> "दोस्तों को सुझाएं"; 12 -> "Arkadaşlarına öner"; 13 -> "Порекомендовать друзьям"
        14 -> "Aan vrienden aanbevelen"; 15 -> "แนะนำให้เพื่อน"; 16 -> "Giới thiệu cho bạn bè"
        17 -> "বন্ধুদের সুপারিশ করুন"; 18 -> "دوستوں کو تجویز کریں"; 19 -> "Poleć znajomym"
        else -> "Recommend to Friends"
    }
    val recommendationMessage = when (languageChoice) {
        1 -> "Jika Anda menyukai aplikasi kami, silakan rekomendasikan kepada teman-teman Anda~"
        2 -> "Si te gusta nuestra aplicación, recomiéndala a tus amigos~"
        3 -> "Si notre application vous plaît, recommandez-la à vos amis~"
        4 -> "Wenn Ihnen unsere App gefällt, empfehlen Sie sie bitte Ihren Freunden~"
        5 -> "Se você gosta do nosso aplicativo, recomende-o aos seus amigos~"
        6 -> "Se ti piace la nostra app, consigliala ai tuoi amici~"
        7 -> "アプリを気に入っていただけたら、ぜひ友達にもおすすめしてください~"
        8 -> "앱이 마음에 드신다면 친구들에게도 추천해 주세요~"
        9 -> "如果您喜欢我们的应用，请推荐给您的朋友~"
        10 -> "إذا أعجبك تطبيقنا، يُرجى اقتراحه على أصدقائك~"
        11 -> "अगर आपको हमारा ऐप पसंद है, तो इसे अपने दोस्तों को सुझाएं~"
        12 -> "Uygulamamızı beğendiyseniz arkadaşlarınıza önerin~"
        13 -> "Если вам нравится наше приложение, порекомендуйте его друзьям~"
        14 -> "Vind je onze app leuk? Beveel deze dan aan bij je vrienden~"
        15 -> "หากคุณชอบแอปของเรา โปรดแนะนำให้เพื่อนของคุณ~"
        16 -> "Nếu bạn thích ứng dụng của chúng tôi, hãy giới thiệu cho bạn bè nhé~"
        17 -> "আপনি আমাদের অ্যাপ পছন্দ করলে বন্ধুদের কাছে সুপারিশ করুন~"
        18 -> "اگر آپ کو ہماری ایپ پسند ہے تو اسے اپنے دوستوں کو تجویز کریں~"
        19 -> "Jeśli podoba Ci się nasza aplikacja, poleć ją znajomym~"
        else -> "If you enjoy our app, please recommend it to your friends~"
    }
    if (showRecommendationDialog) {
        AlertDialog(
            onDismissRequest = { showRecommendationDialog = false },
            containerColor = Color.White,
            title = { Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                IconButton(onClick = { showRecommendationDialog = false }) {
                    Icon(Icons.Default.Close, contentDescription = tr("Close", languageChoice), tint = Color.Gray)
                }
            } },
            text = {
                Column(horizontalAlignment = androidx.compose.ui.Alignment.CenterHorizontally) {
                    Box(modifier = Modifier.fillMaxWidth().height(150.dp).background(Color(0xFFE5F4FC), RoundedCornerShape(24.dp)),
                        contentAlignment = androidx.compose.ui.Alignment.Center) {
                        Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                            listOf(Color(0xFF69C9D8), Color(0xFFB58ADB), Color(0xFFE99A80), Color(0xFF7D9EDB)).forEach { tint ->
                                Box(modifier = Modifier.padding(4.dp).size(48.dp).background(Color.White, CircleShape),
                                    contentAlignment = androidx.compose.ui.Alignment.Center) {
                                    Icon(Icons.Default.Person, contentDescription = null, tint = tint, modifier = Modifier.size(32.dp))
                                }
                            }
                        }
                    }
                    Spacer(Modifier.height(22.dp))
                    Text(recommendationMessage, color = Color.Black, fontSize = 18.sp, lineHeight = 25.sp,
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center)
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        showRecommendationDialog = false
                        val sendIntent = Intent(Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(Intent.EXTRA_SUBJECT, recommendationTitle)
                            putExtra(Intent.EXTRA_TEXT, "Flex Note")
                        }
                        context.startActivity(Intent.createChooser(sendIntent, recommendationTitle))
                    },
                    colors = androidx.compose.material3.ButtonDefaults.buttonColors(containerColor = Color(0xFFE53935), contentColor = Color.White),
                    modifier = Modifier.fillMaxWidth().height(58.dp),
                    shape = RoundedCornerShape(18.dp)
                ) { Text(recommendationTitle, fontSize = 17.sp, fontWeight = FontWeight.Bold) }
            }
        )
    }

    if (showMoreAppsPanel) {
        Dialog(
            onDismissRequest = { showMoreAppsPanel = false },
            properties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            Surface(
                modifier = Modifier.fillMaxWidth(0.92f).widthIn(max = 520.dp).fillMaxHeight(0.82f),
                shape = RoundedCornerShape(22.dp),
                color = Color(0xFF090B0F),
                shadowElevation = 22.dp
            ) {
                Column(modifier = Modifier.fillMaxSize()) {
                    Row(
                        modifier = Modifier.fillMaxWidth()
                            .background(Color(0xFF050608))
                            .padding(start = 18.dp, top = 14.dp, end = 10.dp, bottom = 14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            if (languageChoice == 1) "Aplikasi Lainnya" else "More Apps",
                            modifier = Modifier.weight(1f),
                            color = Color(0xFFF4F6F8),
                            fontSize = 19.sp,
                            fontWeight = FontWeight.Bold
                        )
                        IconButton(onClick = { showMoreAppsPanel = false }) {
                            Icon(Icons.Default.Close, contentDescription = tr("Close", languageChoice),
                                tint = Color(0xFFE6EAF0))
                        }
                    }
                    HorizontalDivider(color = Color(0xFF242A33), thickness = 1.dp)
                    Column(
                        modifier = Modifier.fillMaxWidth().weight(1f).verticalScroll(rememberScrollState())
                            .background(Color(0xFF0D1117)).padding(vertical = 12.dp)
                    ) {
                        MoreAppsSection(languageIndex = languageChoice)
                    }
                }
            }
        }
    }

    ModalNavigationDrawer(
        drawerState = drawerState,
        gesturesEnabled = !showEditor && !showChecklistEditor,
        drawerContent = {
            ModalDrawerSheet(
                modifier = Modifier
                    .fillMaxWidth(0.759f)
                    .widthIn(max = 384.dp)
                    .padding(vertical = 12.dp),
                drawerShape = RoundedCornerShape(22.dp),
                drawerContainerColor = themeColors[themeChoice]
            ) {
                    if (showSettingsPanel) {
                        Column(modifier = Modifier.fillMaxWidth()) {
                            Row(
                                modifier = Modifier.fillMaxWidth()
                                    .background(Color(appHeaderColors[themeChoice].toLong()))
                                    .padding(start = 12.dp, top = 12.dp, end = 6.dp, bottom = 12.dp),
                                verticalAlignment = androidx.compose.ui.Alignment.CenterVertically
                            ) {
                                Text(
                                    tr("Settings", languageChoice),
                                    modifier = Modifier.weight(1f),
                                    color = Color(readableTextColor(appHeaderColors[themeChoice].toInt())),
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                                IconButton(
                                    onClick = {
                                        showSettingsPanel = false
                                        scope.launch { drawerState.close() }
                                    },
                                    modifier = Modifier.size(34.dp)
                                ) {
                                    Icon(Icons.Default.Close, contentDescription = tr("Close", languageChoice),
                                        tint = Color(readableTextColor(appHeaderColors[themeChoice].toInt())))
                                }
                            }
                            HorizontalDivider(color = Color(0xFFE7E7E7), modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp))
                            Column(
                                modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState())
                                    .padding(horizontal = 8.dp),
                                verticalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                @Composable
                                fun SettingsEntry(icon: ImageVector?, title: String, description: String, customIcon: (@Composable () -> Unit)? = null, onClick: (() -> Unit)? = null) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth().clickable(enabled = onClick != null) { onClick?.invoke() }
                                            .padding(horizontal = 8.dp, vertical = 8.dp),
                                        verticalAlignment = androidx.compose.ui.Alignment.Top
                                    ) {
                                        Box(modifier = Modifier.padding(top = 2.dp).size(24.dp), contentAlignment = androidx.compose.ui.Alignment.Center) {
                                            if (customIcon != null) customIcon()
                                            else if (icon != null) Icon(icon, contentDescription = null, modifier = Modifier.size(20.dp),
                                                tint = Color(readableTextColor(themeColors[themeChoice].toArgb())))
                                        }
                                        Spacer(Modifier.width(10.dp))
                                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                            Text(title, fontSize = 14.sp, fontWeight = FontWeight.Medium,
                                                color = Color(readableTextColor(themeColors[themeChoice].toArgb())))
                                            Text(description, fontSize = 11.sp, lineHeight = 14.sp,
                                                color = Color(readableTextColor(themeColors[themeChoice].toArgb())).copy(alpha = 0.68f))
                                        }
                                    }
                                }
                                SettingsEntry(
                                    null,
                                    tr("Language", languageChoice),
                                    "${tr("Current language", languageChoice)}: ${languages[languageChoice]} • ${languageModeLabel(languagePreference == -1, languageChoice)}",
                                    onClick = { showLanguagePicker = true },
                                    customIcon = {
                                        val iconTint = Color(readableTextColor(themeColors[themeChoice].toArgb()))
                                        Box(modifier = Modifier.size(24.dp), contentAlignment = androidx.compose.ui.Alignment.Center) {
                                            Box(modifier = Modifier.align(androidx.compose.ui.Alignment.Center).padding(start = 5.dp, top = 3.dp)
                                                .size(width = 16.dp, height = 19.dp)
                                                .border(1.5.dp, iconTint, RoundedCornerShape(3.dp)))
                                            Box(modifier = Modifier.align(androidx.compose.ui.Alignment.Center).padding(end = 5.dp, bottom = 3.dp)
                                                .size(width = 16.dp, height = 19.dp)
                                                .background(iconTint, RoundedCornerShape(3.dp)),
                                                contentAlignment = androidx.compose.ui.Alignment.Center) {
                                                Text("G", color = themeColors[themeChoice], fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                            }
                                            Text("文", modifier = Modifier.align(androidx.compose.ui.Alignment.BottomEnd).padding(end = 1.dp, bottom = 1.dp),
                                                color = iconTint, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                )
                                SettingsEntry(
                                    Icons.Default.Palette,
                                    tr("Appearance", languageChoice),
                                    "${tr("Current theme", languageChoice)}: ${localizedThemeName(themeChoice, languageChoice)}"
                                ) {
                                    themeOriginalChoice = themeChoice
                                    themeDraftChoice = themeChoice
                                    showSettingsPanel = false
                                    selected = 2
                                    scope.launch { drawerState.close() }
                                }
                                SettingsEntry(
                                    Icons.Default.Description,
                                    tr("About Flex Note", languageChoice),
                                    tr("Organize everyday thoughts with notes, categories, archives, and checklists.", languageChoice) + "  •  Version 1.0"
                                ) { }
                            }
                        }
                    } else {
                        Column(modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState())) {
                            Row(
                                modifier = Modifier.fillMaxWidth().background(Color(appHeaderColors[themeChoice].toLong())).padding(start = 12.dp, top = 12.dp, end = 6.dp, bottom = 12.dp),
                                verticalAlignment = androidx.compose.ui.Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Text("Flex Note", color = Color(readableTextColor(appHeaderColors[themeChoice].toInt())), fontSize = 18.sp, fontWeight = FontWeight.SemiBold, fontFamily = elegantFontFamily)
                                    Text(tr("Notes, ideas, and lists in one place", languageChoice), color = Color(readableTextColor(appHeaderColors[themeChoice].toInt())).copy(alpha = 0.8f), fontSize = 10.sp)
                                }
                                IconButton(onClick = { scope.launch { drawerState.close() } }, modifier = Modifier.size(34.dp)) {
                                    Icon(Icons.Default.Close, contentDescription = tr("Close panel", languageChoice), tint = Color(readableTextColor(appHeaderColors[themeChoice].toInt())))
                                }
                            }
                            HorizontalDivider(color = Color(0xFFE7E7E7), modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp))
                            items.forEachIndexed { index, item ->
                                if (index >= 2) {
                                    DrawerMenuRow(item.icon, item.label, selected = selected == index) {
                                        if (index == 3) {
                                            showSettingsPanel = true
                                        } else {
                                            scope.launch { drawerState.close() }
                                            if (index == 2) { themeOriginalChoice = themeChoice; themeDraftChoice = themeChoice }
                                            selected = index
                                            showArchived = false
                                            searchExpanded = false
                                            noteSearch = ""
                                            showCreateMenu = false
                                        }
                                    }
                                }
                            }
                            HorizontalDivider(color = Color(0xFFE7E7E7), modifier = Modifier.padding(horizontal = 18.dp, vertical = 8.dp))
                            DrawerMenuRow(Icons.Default.Delete, tr("Trash", languageChoice)) {
                                scope.launch { drawerState.close() }
                                showArchived = false
                                selected = 4
                            }
                            DrawerMenuRow(Icons.Default.Sync, tr("Sync account", languageChoice)) {
                                scope.launch { drawerState.close() }
                                selected = 3
                                drawerNotice = tr("Account sync is not available yet. Your notes are currently stored on this device.", languageChoice)
                            }
                            DrawerMenuRow(Icons.Default.CloudUpload, tr("Back up data", languageChoice)) {
                                scope.launch { drawerState.close() }
                                val stamp = java.text.SimpleDateFormat("yyyyMMdd-HHmm", java.util.Locale.getDefault()).format(java.util.Date())
                                backupLauncher.launch("FlexNote-backup-$stamp.json")
                            }
                            DrawerMenuRow(Icons.Default.CloudDownload, tr("Restore data", languageChoice)) {
                                scope.launch { drawerState.close() }
                                restoreLauncher.launch(arrayOf("application/json", "text/plain"))
                            }
                            DrawerMenuRow(Icons.Default.Share, tr("Recommend to Friends", languageChoice)) { showRecommendationDialog = true }
                            DrawerMenuRow(Icons.Default.Widgets, if (languageChoice == 1) "Aplikasi Lainnya" else "More Apps") {
                                scope.launch { drawerState.close() }
                                showMoreAppsPanel = true
                            }
                            Spacer(Modifier.height(12.dp))
                            FlexNotePromoBanner(modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp), languageIndex = languageChoice)
                            Spacer(Modifier.height(12.dp))
                            HorizontalDivider(color = Color(0xFFE7E7E7), modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp))
                        }
                    }
            }
        }
    ) {
    Scaffold(
        bottomBar = {
            if (selected == 0 && !showArchived) {
                FlexNoteBannerAd(adsInitialized)
            }
        },
        topBar = {
            Box(
                modifier = Modifier.fillMaxWidth()
                    .background(Color(appHeaderColors[themeChoice].toLong()))
                    .padding(top = WindowInsets.statusBars.asPaddingValues().calculateTopPadding())
            ) {
            TopAppBar(
                modifier = Modifier.fillMaxWidth().height(52.dp),
                windowInsets = WindowInsets(0, 0, 0, 0),
                title = {
                    val barTitle = when {
                        selected == 4 -> trashText("trashTitle", languageChoice)
                        selected == 1 -> tr("Checklist", languageChoice)
                        selected == 2 -> tr("Themes", languageChoice)
                        selected == 3 -> tr("Settings", languageChoice)
                        showArchived -> tr("Archive", languageChoice)
                        else -> "Flex Note"
                    }
                    Row(
                        modifier = Modifier.fillMaxHeight(),
                        verticalAlignment = androidx.compose.ui.Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        if (selected == 0 && !showArchived) {
                            Image(
                                painter = painterResource(id = R.drawable.flex_note_uploaded_logo),
                                contentDescription = "Logo Flex Note",
                                modifier = Modifier.size(36.dp).background(Color.Transparent),
                                contentScale = androidx.compose.ui.layout.ContentScale.Fit
                            )
                        }
                        Text(
                            barTitle,
                            color = Color(readableTextColor(appHeaderColors[themeChoice].toInt())),
                            style = TextStyle(fontSize = 18.sp, fontWeight = FontWeight.Medium)
                        )
                    }
                },
                colors = androidx.compose.material3.TopAppBarDefaults.topAppBarColors(containerColor = Color(appHeaderColors[themeChoice].toLong()), titleContentColor = Color(readableTextColor(appHeaderColors[themeChoice].toInt())), navigationIconContentColor = Color(readableTextColor(appHeaderColors[themeChoice].toInt())), actionIconContentColor = Color(readableTextColor(appHeaderColors[themeChoice].toInt()))),
                navigationIcon = {
                    IconButton(
                        onClick = {
                            if (selected != 0 || showArchived) {
                                if (showArchived) showArchived = false else selected = 0
                            } else {
                                showSettingsPanel = false
                                scope.launch { drawerState.open() }
                            }
                        }
                    ) {
                        Icon(
                            if (selected != 0 || showArchived) Icons.Default.ArrowBack else Icons.Default.Menu,
                            contentDescription = if (selected != 0 || showArchived) tr("Back", languageChoice) else tr("Open navigation menu", languageChoice),
                            tint = Color.White
                        )
                    }
                },
                actions = {
                    if (selected == 0) {
                        IconButton(onClick = { searchExpanded = !searchExpanded; if (!searchExpanded) noteSearch = "" }) { Icon(Icons.Default.Search, contentDescription = tr("Search notes", languageChoice), tint = Color.White, modifier = Modifier.size(22.dp)) }
                        androidx.compose.foundation.layout.Box {
                            IconButton(onClick = { homeOverflow = true }) { Icon(Icons.Default.MoreVert, contentDescription = tr("More", languageChoice), tint = Color.White, modifier = Modifier.size(22.dp)) }
                            DropdownMenu(
                                expanded = homeOverflow,
                                onDismissRequest = { homeOverflow = false },
                                modifier = Modifier.width(220.dp).background(Color.White),
                                shape = RoundedCornerShape(2.dp),
                                containerColor = Color.White,
                                tonalElevation = 2.dp,
                                shadowElevation = 5.dp
                            ) {
                                @Composable
                                fun OverflowRow(icon: ImageVector, label: String, onClick: () -> Unit) {
                                    DropdownMenuItem(
                                        text = { Text(label, color = Color(0xFF242424), fontSize = 14.sp, maxLines = 1) },
                                        leadingIcon = { Icon(icon, contentDescription = null, tint = Color(0xFF333333), modifier = Modifier.size(20.dp)) },
                                        onClick = onClick,
                                        modifier = Modifier.height(48.dp),
                                        contentPadding = androidx.compose.foundation.layout.PaddingValues(start = 14.dp, end = 10.dp)
                                    )
                                }
                                OverflowRow(Icons.Default.ViewAgenda, if (isListView) tr("Switch to card view", languageChoice) else tr("Switch to list view", languageChoice)) {
                                    isListView = !isListView
                                    context.getSharedPreferences("flexnote_settings", android.content.Context.MODE_PRIVATE)
                                        .edit().putBoolean("note_list_view", isListView).apply()
                                    homeOverflow = false
                                }
                                OverflowRow(Icons.Default.Palette, tr("App Theme", languageChoice)) {
                                    themeOriginalChoice = themeChoice
                                    themeDraftChoice = themeChoice
                                    themeDraftImageChoice = themeImageChoice
                                    selected = 2
                                    showArchived = false
                                    homeOverflow = false
                                }
                                HorizontalDivider(color = Color(0xFFD6D6D6), thickness = 1.dp, modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp))
                                OverflowRow(Icons.Default.DeleteOutline, tr("Trash", languageChoice)) {
                                    showArchived = false
                                    selected = 4
                                    homeOverflow = false
                                }
                                OverflowRow(Icons.Default.Settings, tr("Settings", languageChoice)) {
                                    selected = 0
                                    showSettingsPanel = true
                                    homeOverflow = false
                                    scope.launch { drawerState.open() }
                                }
                                OverflowRow(Icons.Default.GridView, if (languageChoice == 1) "Aplikasi Lainnya" else "More Apps") {
                                    homeOverflow = false
                                    showMoreAppsPanel = true
                                }
                            }
                        }
                    }
                }
            )
            }
        },
        floatingActionButton = {
            if (selected == 0 || selected == 1) {
            Column(horizontalAlignment = androidx.compose.ui.Alignment.End, verticalArrangement = Arrangement.spacedBy(10.dp)) {
                if (showCreateMenu) {
                    Card(
                        modifier = Modifier.widthIn(min = 216.dp, max = 240.dp).padding(bottom = 4.dp).border(1.dp, Color(appHeaderColors[themeChoice]), androidx.compose.foundation.shape.RoundedCornerShape(18.dp)),
                        shape = androidx.compose.foundation.shape.RoundedCornerShape(18.dp),
                        colors = androidx.compose.material3.CardDefaults.cardColors(containerColor = themeColors[themeChoice]),
                        elevation = androidx.compose.material3.CardDefaults.cardElevation(defaultElevation = 6.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 8.dp),
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            if (selected == 0) {
                            androidx.compose.material3.TextButton(
                                onClick = { showCreateMenu = false; startNewNote() },
                                modifier = Modifier.fillMaxWidth().height(44.dp),
                                contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 10.dp, vertical = 0.dp)
                            ) {
                                Icon(Icons.Default.NoteAdd, contentDescription = null, modifier = Modifier.size(20.dp), tint = themeTextColors[themeChoice])
                                Spacer(Modifier.width(12.dp))
                                Text(tr("Note", languageChoice), modifier = Modifier.weight(1f), color = themeTextColors[themeChoice], style = MaterialTheme.typography.labelLarge)
                            }
                            androidx.compose.material3.TextButton(
                                onClick = {
                                    showCreateMenu = false
                                    startNewNote()
                                    title = tr("AI Voice Note", languageChoice)
                                    launchVoiceInput()
                                },
                                modifier = Modifier.fillMaxWidth().height(44.dp),
                                contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 10.dp, vertical = 0.dp)
                            ) {
                                Icon(Icons.Default.Mic, contentDescription = null, modifier = Modifier.size(20.dp), tint = Color(0xFF9A6A45))
                                Spacer(Modifier.width(12.dp))
                                Text(tr("AI Voice Note", languageChoice), modifier = Modifier.weight(1f), color = Color(0xFF65594F), style = MaterialTheme.typography.labelLarge)
                            }
                            androidx.compose.material3.TextButton(
                                onClick = { showCreateMenu = false; showAudioRecorder = true },
                                modifier = Modifier.fillMaxWidth().height(44.dp),
                                contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 10.dp, vertical = 0.dp)
                            ) {
                                Icon(Icons.Default.Mic, contentDescription = null, modifier = Modifier.size(20.dp), tint = Color(0xFF9A6A45))
                                Spacer(Modifier.width(12.dp))
                                Text(tr("Voice recording", languageChoice), modifier = Modifier.weight(1f), color = Color(0xFF65594F), style = MaterialTheme.typography.labelLarge)
                            }
                            }
                            androidx.compose.material3.TextButton(
                                onClick = {
                                    showCreateMenu = false
                                    editingChecklist = null
                                    checklistTitle = ""
                                    checklistItems = ""
                                    checklistColor = 0xFFE4F5F8.toInt(); checklistThemeId = 4; checklistHeaderColor = 0xFF176B8A.toInt(); checklistLineColor = 0xFFB5DFE8.toInt(); checklistTextColor = 0xFF000000.toInt()
                                    checklistBackgroundImageIndex = editorImageChoice
                                    showChecklistEditor = true
                                },
                                modifier = Modifier.fillMaxWidth().height(44.dp),
                                contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 10.dp, vertical = 0.dp)
                            ) {
                                Icon(Icons.Default.CheckBox, contentDescription = null, modifier = Modifier.size(20.dp), tint = Color(0xFF9A6A45))
                                Spacer(Modifier.width(12.dp))
                                Text(tr("Checklist", languageChoice), modifier = Modifier.weight(1f), color = Color(0xFF65594F), style = MaterialTheme.typography.labelLarge)
                            }
                        }
                    }
                }
                FloatingActionButton(onClick = { showCreateMenu = !showCreateMenu }, modifier = Modifier.size(56.dp), containerColor = Color(appAccentColors[themeChoice].toLong()), contentColor = Color(readableTextColor(appAccentColors[themeChoice].toInt()))) {
                    Icon(if (showCreateMenu) Icons.Default.Close else Icons.Default.Add, contentDescription = if (showCreateMenu) tr("Close create menu", languageChoice) else tr("Create", languageChoice), modifier = Modifier.size(24.dp))
                }
            }
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier.fillMaxSize().background(themeColors[themeChoice]).drawBehind { appThemeBitmap?.let { drawImage(it.asImageBitmap(), dstSize = IntSize(size.width.toInt(), size.height.toInt())) } }.padding(padding).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (selected != 0 && selected != 2 && selected != 4) {
                Text(
                    text = when (selected) {
                        1 -> tr("Your checklists", languageChoice)
                        4 -> trashText("trashTitle", languageChoice)
                        else -> tr("Settings", languageChoice)
                    },
                    style = MaterialTheme.typography.headlineSmall
                )
            }
            when (selected) {
                0 -> {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = androidx.compose.ui.Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        val homeIconPanelColor = Color(appHeaderColors[themeChoice].toLong())
                        val homeIconTint = Color(readableTextColor(appHeaderColors[themeChoice].toInt()))
                        androidx.compose.material3.Surface(
                            modifier = Modifier.size(48.dp).clickable { showArchived = !showArchived },
                            shape = RoundedCornerShape(12.dp),
                            color = homeIconPanelColor
                        ) {
                            Box(contentAlignment = androidx.compose.ui.Alignment.Center) {
                                Icon(if (showArchived) Icons.Default.Unarchive else Icons.Default.Archive, contentDescription = if (showArchived) tr("Notes", languageChoice) else tr("Archive", languageChoice), tint = homeIconTint, modifier = Modifier.size(22.dp))
                            }
                        }
                        Spacer(Modifier.weight(1f))
                        androidx.compose.material3.Surface(
                            modifier = Modifier.size(48.dp).clickable {
                                isListView = !isListView
                                context.getSharedPreferences("flexnote_settings", android.content.Context.MODE_PRIVATE)
                                    .edit().putBoolean("note_list_view", isListView).apply()
                            },
                            shape = RoundedCornerShape(12.dp),
                            color = homeIconPanelColor
                        ) {
                            Box(contentAlignment = androidx.compose.ui.Alignment.Center) {
                                Icon(if (isListView) Icons.Default.GridView else Icons.Default.ViewAgenda, contentDescription = if (isListView) tr("Grid view", languageChoice) else tr("List view", languageChoice), tint = homeIconTint, modifier = Modifier.size(23.dp))
                            }
                        }
                    }
                    if (searchExpanded) {
                        OutlinedTextField(
                            value = noteSearch,
                            onValueChange = { noteSearch = it },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true,
                            shape = androidx.compose.foundation.shape.RoundedCornerShape(14.dp),
                            textStyle = MaterialTheme.typography.bodyMedium,
                            placeholder = { Text(tr("Search notes", languageChoice), style = MaterialTheme.typography.bodyMedium) },
                            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = Color(0xFF9A6A45)) },
                            trailingIcon = {
                                if (noteSearch.isNotEmpty()) {
                                    IconButton(onClick = { noteSearch = "" }) {
                                        Icon(Icons.Default.Close, contentDescription = tr("Clear search", languageChoice))
                                    }
                                }
                            }
                        )
                    }
                    val homeItems: List<Any> = buildList {
                        addAll(filteredNotes)
                        if (!showArchived) {
                            addAll(checklists.filter {
                                !it.isDeleted &&
                                    (noteSearch.isBlank() || it.title.contains(noteSearch, ignoreCase = true) || it.items.contains(noteSearch, ignoreCase = true))
                            })
                        }
                    }.sortedWith(compareByDescending<Any> {
                        when (it) {
                            is NoteEntity -> it.isPinned
                            else -> false
                        }
                    }.thenByDescending {
                        when (it) {
                            is NoteEntity -> it.updatedAt
                            is ChecklistEntity -> it.updatedAt
                            else -> 0L
                        }
                    })

                    if (homeItems.isEmpty()) {
                        if (showArchived) {
                            Text(tr("No archived notes.", languageChoice))
                        } else if (noteSearch.isBlank()) {
                            Surface(
                                modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 22.dp),
                                shape = RoundedCornerShape(16.dp),
                                color = Color.White,
                                shadowElevation = 2.dp
                            ) {
                                Text(
                                    tr("No notes or checklists yet. Tap + to create one.", languageChoice)
                                        .replace(Regex("(?<=[.!?。])\\s*"), "\n"),
                                    modifier = Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 20.dp),
                                    color = Color(0xFF252525),
                                    fontSize = 15.sp,
                                    lineHeight = 22.sp,
                                    fontWeight = FontWeight.Bold,
                                    textAlign = androidx.compose.ui.text.style.TextAlign.Center
                                )
                            }
                        } else {
                            Text(tr("No matching notes found.", languageChoice))
                        }
                    } else {
                        androidx.compose.foundation.lazy.grid.LazyVerticalGrid(
                            columns = androidx.compose.foundation.lazy.grid.GridCells.Fixed(if (isListView) 1 else 2),
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            gridItems(homeItems, key = {
                                when (it) {
                                    is NoteEntity -> "note-${it.id}"
                                    is ChecklistEntity -> "checklist-${it.id}"
                                    else -> it.hashCode().toString()
                                }
                            }) { item ->
                                val isNote = item is NoteEntity
                                val cardTitle = when (item) {
                                    is NoteEntity -> item.title.ifBlank { tr("Untitled note", languageChoice) }
                                    is ChecklistEntity -> item.title.ifBlank { tr("Untitled checklist", languageChoice) }
                                    else -> ""
                                }
                                val cardColor = when (item) {
                                    is NoteEntity -> Color(item.backgroundColor)
                                    is ChecklistEntity -> Color(item.backgroundColor)
                                    else -> Color.White
                                }
                                val cardHeaderColor = when (item) {
                                    is NoteEntity -> item.headerColor
                                    is ChecklistEntity -> item.headerColor
                                    else -> 0xFFFBAC47.toInt()
                                }
                                val cardTextColor = 0xFF111111.toInt()
                                val cardHeaderImageIndex = when (item) {
                                    is NoteEntity -> if (item.backgroundImageIndex == -2) editorImageChoice else item.backgroundImageIndex
                                    is ChecklistEntity -> if (item.backgroundImageIndex == -2) editorImageChoice else item.backgroundImageIndex
                                    else -> -1
                                }
                                val cardHeaderBitmap = remember(cardHeaderImageIndex) { if (cardHeaderImageIndex >= 0) runCatching { context.assets.open("theme_images/theme_image_${(cardHeaderImageIndex + 1).toString().padStart(2, '0')}.jpg").use { BitmapFactory.decodeStream(it) } }.getOrNull() else null }
                                val cardHeaderTextColor = readableTextColor(cardHeaderColor)
                                Card(
                                    modifier = Modifier.fillMaxWidth().height(121.dp).clickable {
                                        when (item) {
                                            is NoteEntity -> openNote(item)
                                            is ChecklistEntity -> {
                                                editingChecklist = item
                                                checklistTitle = item.title
                                                checklistItems = item.items.lines().joinToString("\n") {
                                                    if (it.startsWith("✓ ")) "[x] ${it.removePrefix("✓ ")}" else it
                                                }
                                                checklistColor = item.backgroundColor
                                                checklistThemeId = item.themeId
                                                checklistHeaderColor = item.headerColor
                                                checklistLineColor = item.lineColor
                                                checklistTextColor = 0xFF000000.toInt()
                                                checklistBackgroundImageIndex = item.backgroundImageIndex
                                                showChecklistEditor = true
                                            }
                                        }
                                    },
                                    shape = androidx.compose.foundation.shape.RoundedCornerShape(9.dp),
                                    elevation = androidx.compose.material3.CardDefaults.cardElevation(defaultElevation = 3.dp),
                                    colors = androidx.compose.material3.CardDefaults.cardColors(containerColor = Color.White)
                                ) {
                                    Column(modifier = Modifier.fillMaxSize()) {
                                        Column(modifier = Modifier.fillMaxSize()) {
                                        Box(modifier = Modifier.fillMaxWidth().height(42.dp)) {
                                            if (cardHeaderBitmap != null) {
                                                Image(
                                                    bitmap = cardHeaderBitmap.asImageBitmap(),
                                                    contentDescription = null,
                                                    modifier = Modifier.fillMaxSize(),
                                                    contentScale = ContentScale.Crop
                                                )
                                                Box(
                                                    modifier = Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.24f))
                                                )
                                            }
                                            Row(
                                                modifier = Modifier.fillMaxSize()
                                                    .background(if (cardHeaderBitmap != null) Color.Transparent else Color(cardHeaderColor))
                                                    .padding(start = 10.dp, end = 4.dp),
                                                verticalAlignment = androidx.compose.ui.Alignment.CenterVertically
                                            ) {
                                            NoteCardTypeIcon(
                                                isNote = isNote,
                                                tint = Color(cardHeaderTextColor),
                                                modifier = Modifier.size(24.dp)
                                            )
                                            Text(
                                                cardTitle,
                                                modifier = Modifier.padding(start = 8.dp).weight(1f),
                                                style = TextStyle(fontSize = 16.sp, fontWeight = FontWeight.Bold),
                                                color = Color(cardHeaderTextColor),
                                                maxLines = 1,
                                                overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
                                            )
                                            Box {
                                                var showHomeItemMenu by remember(item) { mutableStateOf(false) }
                                                IconButton(onClick = { showHomeItemMenu = true }, modifier = Modifier.size(32.dp)) {
                                                    Icon(Icons.Default.MoreVert, contentDescription = tr("More", languageChoice), tint = Color(cardHeaderTextColor), modifier = Modifier.size(18.dp))
                                                }
                                                DropdownMenu(expanded = showHomeItemMenu, onDismissRequest = { showHomeItemMenu = false }) {
                                                    if (item is NoteEntity) {
                                                        DropdownMenuItem(
                                                            text = { Text(if (item.isPinned) tr("Unpin", languageChoice) else tr("Pin", languageChoice)) },
                                                            leadingIcon = { Icon(Icons.Default.PushPin, contentDescription = null) },
                                                            onClick = {
                                                                scope.launch { dao.update(item.copy(isPinned = !item.isPinned, updatedAt = System.currentTimeMillis())) }
                                                                showHomeItemMenu = false
                                                            }
                                                        )
                                                        DropdownMenuItem(
                                                            text = { Text(if (showArchived) tr("Move out of Archive", languageChoice) else tr("Archive", languageChoice)) },
                                                            leadingIcon = { Icon(if (showArchived) Icons.Default.Unarchive else Icons.Default.Archive, contentDescription = null) },
                                                            onClick = {
                                                                scope.launch {
                                                                    dao.update(item.copy(isArchived = !showArchived, updatedAt = System.currentTimeMillis()))
                                                                }
                                                                showHomeItemMenu = false
                                                            }
                                                        )
                                                        DropdownMenuItem(
                                                            text = { Text(tr("Move to Trash", languageChoice)) },
                                                            leadingIcon = { Icon(Icons.Default.DeleteOutline, contentDescription = null) },
                                                            onClick = { pendingDeleteNote = item; showHomeItemMenu = false }
                                                        )
                                                    } else if (item is ChecklistEntity) {
                                                        DropdownMenuItem(
                                                            text = { Text(tr("Edit", languageChoice)) },
                                                            leadingIcon = { Icon(Icons.Default.Edit, contentDescription = null) },
                                                            onClick = {
                                                                editingChecklist = item
                                                                checklistTitle = item.title
                                                                checklistItems = item.items.lines().joinToString("\n") {
                                                                    if (it.startsWith("✓ ")) "[x] ${it.removePrefix("✓ ")}" else it
                                                                }
                                                                checklistColor = item.backgroundColor
                                                                checklistThemeId = item.themeId
                                                                checklistHeaderColor = item.headerColor
                                                                checklistLineColor = item.lineColor
                                                                checklistTextColor = 0xFF000000.toInt()
                                                                checklistBackgroundImageIndex = item.backgroundImageIndex
                                                                showChecklistEditor = true
                                                                showHomeItemMenu = false
                                                            }
                                                        )
                                                        DropdownMenuItem(
                                                            text = { Text(tr("Move to Trash", languageChoice)) },
                                                            leadingIcon = { Icon(Icons.Default.DeleteOutline, contentDescription = null) },
                                                            onClick = { pendingDeleteChecklist = item; showHomeItemMenu = false }
                                                        )
                                                    }
                                                }
                                            }
                                            }
                                        }
                                        Column(
                                            modifier = Modifier.fillMaxSize()
                                                .background(Color.White)
                                                .drawBehind {
                                                    val step = 17.dp.toPx()
                                                    var y = step
                                                    while (y < size.height) {
                                                        drawLine(
                                                            Color(0xFFDCE5EC),
                                                            androidx.compose.ui.geometry.Offset(0f, y),
                                                            androidx.compose.ui.geometry.Offset(size.width, y),
                                                            strokeWidth = 0.65.dp.toPx()
                                                        )
                                                        y += step
                                                    }
                                                }
                                                .padding(horizontal = 10.dp, vertical = 6.dp)
                                        ) {
                                        val preview = when (item) {
                                            is NoteEntity -> item.body
                                            is ChecklistEntity -> item.items.lines().filter { it.isNotBlank() }.take(2).joinToString(" • ") { it.removePrefix("✓ ") }
                                            else -> ""
                                        }
                                        if (preview.isNotBlank()) {
                                            Text(
                                                preview,
                                                modifier = Modifier.padding(top = 2.dp),
                                                maxLines = 2,
                                                overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
                                                style = TextStyle(fontSize = 10.sp, lineHeight = 12.sp),
                                                color = Color(cardTextColor)
                                            )
                                        }
                                        Spacer(modifier = Modifier.weight(1f))
                                        val updatedAt = when (item) {
                                            is NoteEntity -> item.updatedAt
                                            is ChecklistEntity -> item.updatedAt
                                            else -> 0L
                                        }
                                        Text(
                                            java.text.SimpleDateFormat("dd/MM/yyyy", java.util.Locale.getDefault()).format(java.util.Date(updatedAt)),
                                            modifier = Modifier.align(androidx.compose.ui.Alignment.End),
                                            color = Color(cardTextColor),
                                            style = TextStyle(fontSize = 9.sp)
                                        )
                                        }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
                1 -> {
                    OutlinedTextField(
                        value = checklistSearch,
                        onValueChange = { checklistSearch = it },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        shape = androidx.compose.foundation.shape.RoundedCornerShape(14.dp),
                        textStyle = MaterialTheme.typography.bodyMedium,
                        placeholder = { Text(tr("Search checklists", languageChoice), style = MaterialTheme.typography.bodyMedium) },
                        leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = Color(0xFF9A6A45)) },
                        trailingIcon = {
                            if (checklistSearch.isNotEmpty()) {
                                IconButton(onClick = { checklistSearch = "" }) {
                                    Icon(Icons.Default.Close, contentDescription = tr("Clear search", languageChoice))
                                }
                            }
                        }
                    )
                    val visibleChecklists = checklists.filter { !it.isDeleted && (it.title.contains(checklistSearch, ignoreCase = true) || it.items.contains(checklistSearch, ignoreCase = true)) }
                    if (visibleChecklists.isEmpty()) {
                        Text(if (checklists.none { !it.isDeleted }) tr("No checklists yet. Tap + to create one.", languageChoice) else tr("No matching checklists found.", languageChoice))
                    } else {
                    LazyColumn(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(visibleChecklists, key = { it.id }) { list ->
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = androidx.compose.foundation.shape.RoundedCornerShape(9.dp),
                                elevation = androidx.compose.material3.CardDefaults.cardElevation(defaultElevation = 3.dp),
                                colors = androidx.compose.material3.CardDefaults.cardColors(containerColor = Color(0xFFFFFBF6))
                            ) {
                                Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    var showChecklistOptions by remember(list.id) { mutableStateOf(false) }
                                    Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically, modifier = Modifier.fillMaxWidth().height(40.dp)) {
                                        Image(
                                            painter = painterResource(R.drawable.fly_checklist_item),
                                            contentDescription = null,
                                            modifier = Modifier.size(28.dp)
                                        )
                                        Text(
                                            list.title.ifBlank { tr("Untitled checklist", languageChoice) },
                                            style = MaterialTheme.typography.titleSmall,
                                            color = Color(0xFF342A23),
                                            maxLines = 1,
                                            modifier = Modifier.weight(1f).padding(start = 9.dp)
                                        )
                                        Box {
                                            IconButton(onClick = { showChecklistOptions = true }, modifier = Modifier.size(40.dp)) {
                                                Icon(Icons.Default.MoreVert, contentDescription = tr("Checklist options", languageChoice), tint = Color(0xFF8A725F), modifier = Modifier.size(20.dp))
                                            }
                                            DropdownMenu(expanded = showChecklistOptions, onDismissRequest = { showChecklistOptions = false }) {
                                                DropdownMenuItem(
                                                    text = { Text(tr("Share", languageChoice)) },
                                                    leadingIcon = { Icon(Icons.Default.Share, contentDescription = null) },
                                                    onClick = {
                                                        showChecklistOptions = false
                                                        val sharedText = buildString {
                                                            append(list.title.ifBlank { tr("Untitled checklist", languageChoice) })
                                                            append("\n\n")
                                                            append(list.items.lines().joinToString("\n") { if (it.startsWith("✓ ")) "[x] ${it.removePrefix("✓ ")}" else "[ ] $it" })
                                                        }
                                                        val sendIntent = Intent(Intent.ACTION_SEND).apply {
                                                            type = "text/plain"
                                                            putExtra(Intent.EXTRA_TEXT, sharedText)
                                                        }
                                                        context.startActivity(Intent.createChooser(sendIntent, tr("Share", languageChoice)))
                                                    }
                                                )
                                                DropdownMenuItem(
                                                    text = { Text(tr("Export PDF", languageChoice)) },
                                                    onClick = {
                                                        showChecklistOptions = false
                                                        val pdfBody = list.items.lines().joinToString("\n") { if (it.startsWith("✓ ")) "[x] ${it.removePrefix("✓ ")}" else "[ ] $it" }
                                                        pendingPdfExport = list.title to pdfBody
                                                        val fileName = (list.title.ifBlank { "Checklist" }.replace(Regex("[^A-Za-z0-9 _-]"), "").take(48).ifBlank { "Checklist" }) + ".pdf"
                                                        pdfExportLauncher.launch(fileName)
                                                    }
                                                )
                                                DropdownMenuItem(
                                                    text = { Text(tr("Edit", languageChoice)) },
                                                    leadingIcon = { Icon(Icons.Default.Edit, contentDescription = null) },
                                                    onClick = {
                                                        showChecklistOptions = false
                                                        editingChecklist = list
                                                        checklistTitle = list.title
                                                        checklistItems = list.items.lines().joinToString("\n") { if (it.startsWith("✓ ")) "[x] ${it.removePrefix("✓ ")}" else it }
                                                        checklistColor = list.backgroundColor; checklistThemeId = list.themeId; checklistHeaderColor = list.headerColor; checklistLineColor = list.lineColor; checklistTextColor = 0xFF000000.toInt(); checklistBackgroundImageIndex = list.backgroundImageIndex
                                                        showChecklistEditor = true
                                                    }
                                                )
                                                DropdownMenuItem(
                                                    text = { Text(tr("Move to Trash", languageChoice)) },
                                                    leadingIcon = { Icon(Icons.Default.DeleteOutline, contentDescription = null) },
                                                    onClick = {
                                                        showChecklistOptions = false
                                                        pendingDeleteChecklist = list
                                                    }
                                                )
                                            }
                                        }
                                    }
                                    val checklistLines = list.items.lines().filter { it.isNotBlank() }
                                    val completedCount = checklistLines.count { it.startsWith("✓ ") }
                                    Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                                        Text("$completedCount / ${checklistLines.size} ${tr("completed", languageChoice)}", style = MaterialTheme.typography.labelSmall, color = Color(0xFF78685B))
                                        Text(if (checklistLines.isEmpty()) "0%" else "${(completedCount * 100 / checklistLines.size)}%", style = MaterialTheme.typography.labelSmall, color = Color(0xFF9A6A45))
                                    }
                                    androidx.compose.material3.LinearProgressIndicator(
                                        progress = { if (checklistLines.isEmpty()) 0f else completedCount.toFloat() / checklistLines.size },
                                        modifier = Modifier.fillMaxWidth().height(4.dp),
                                        color = Color(0xFF9A6A45),
                                        trackColor = Color(0xFFE9DED2)
                                    )
                                    if (checklistLines.isNotEmpty() || completedCount > 0) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = androidx.compose.ui.Alignment.CenterVertically
                                        ) {
                                            if (checklistLines.isNotEmpty()) {
                                                TextButton(
                                                    onClick = {
                                                        val markAll = completedCount < checklistLines.size
                                                        val updatedItems = list.items.lines().map { line ->
                                                            when {
                                                                line.isBlank() -> line
                                                                markAll && !line.startsWith("✓ ") -> "✓ $line"
                                                                !markAll && line.startsWith("✓ ") -> line.removePrefix("✓ ")
                                                                else -> line
                                                            }.trimEnd()
                                                        }.joinToString("\n")
                                                        scope.launch { checklistDao.update(list.copy(items = updatedItems, updatedAt = System.currentTimeMillis())) }
                                                    },
                                                    contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                                                ) {
                                                    Text(
                                                        if (completedCount == checklistLines.size) tr("Uncheck all", languageChoice) else tr("Complete all", languageChoice),
                                                        style = MaterialTheme.typography.labelMedium
                                                    )
                                                }
                                            } else {
                                                Spacer(modifier = Modifier.weight(1f))
                                            }
                                            if (completedCount > 0) {
                                                TextButton(
                                                    onClick = {
                                                        val remaining = list.items.lines().filter { it.isNotBlank() && !it.startsWith("✓ ") }.joinToString("\n")
                                                        scope.launch { checklistDao.update(list.copy(items = remaining, updatedAt = System.currentTimeMillis())) }
                                                    },
                                                    contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                                                ) {
                                                    Text(tr("Clear completed", languageChoice), style = MaterialTheme.typography.labelMedium)
                                                }
                                            }
                                        }
                                    }
                                    list.items.lines().forEachIndexed { index, line ->
                                        if (line.isNotBlank()) {
                                            val checked = line.startsWith("✓ ")
                                            val label = if (checked) line.removePrefix("✓ ") else line
                                            Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                                                Checkbox(checked = checked, onCheckedChange = {
                                                    val changed = list.items.lines().toMutableList()
                                                    changed[index] = if (it) "✓ $label" else label
                                                    scope.launch { checklistDao.update(list.copy(items = changed.joinToString("\n"), updatedAt = System.currentTimeMillis())) }
                                                })
                                                Text(label, modifier = Modifier.weight(1f), color = if (checked) Color(0xFF8A8179) else Color(0xFF342A23))
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                    }
                }
                4 -> {
                    val trashedNotes = notes.filter { it.isDeleted }.sortedByDescending { it.updatedAt }
                    val trashedChecklists = checklists.filter { it.isDeleted }.sortedByDescending { it.updatedAt }
                    if (trashedNotes.isEmpty() && trashedChecklists.isEmpty()) {
                        Text(trashText("trashEmpty", languageChoice))
                    } else {
                        LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            if (trashedNotes.isNotEmpty()) {
                                item { androidx.compose.material3.Surface(shape = RoundedCornerShape(8.dp), color = Color(appHeaderColors[themeChoice].toLong())) { Text(trashText("notesHeader", languageChoice), modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp), style = MaterialTheme.typography.labelLarge, color = Color(readableTextColor(appHeaderColors[themeChoice].toInt()))) } }
                                items(trashedNotes, key = { "note-${it.id}" }) { note ->
                                    Card(modifier = Modifier.fillMaxWidth()) {
                                        Column(modifier = Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                            Text(note.title.ifBlank { trashText("untitledNote", languageChoice) }, style = MaterialTheme.typography.titleMedium)
                                            if (note.body.isNotBlank()) Text(note.body, maxLines = 2, style = MaterialTheme.typography.bodyMedium)
                                            Row(horizontalArrangement = Arrangement.End, modifier = Modifier.fillMaxWidth()) {
                                                TextButton(onClick = {
                                                    scope.launch {
                                                        val restored = note.copy(isDeleted = false, updatedAt = System.currentTimeMillis())
                                                        dao.update(restored)
                                                        runCatching { ReminderScheduler.schedule(context, restored.id, restored.title, restored.body, restored.reminderAt) }
                                                    }
                                                }) { Text(trashText("restore", languageChoice)) }
                                                TextButton(onClick = { pendingPermanentNote = note }) { Text(trashText("deleteForever", languageChoice), color = Color(0xFFB3261E)) }
                                            }
                                        }
                                    }
                                }
                            }
                            if (trashedChecklists.isNotEmpty()) {
                                item { androidx.compose.material3.Surface(shape = RoundedCornerShape(8.dp), color = Color(appHeaderColors[themeChoice].toLong())) { Text(trashText("checklistsHeader", languageChoice), modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp), style = MaterialTheme.typography.labelLarge, color = Color(readableTextColor(appHeaderColors[themeChoice].toInt()))) } }
                                items(trashedChecklists, key = { "checklist-${it.id}" }) { list ->
                                    Card(modifier = Modifier.fillMaxWidth()) {
                                        Column(modifier = Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                            Text(list.title.ifBlank { trashText("untitledChecklist", languageChoice) }, style = MaterialTheme.typography.titleMedium)
                                            Text(list.items.lines().filter { it.isNotBlank() }.take(3).joinToString(" • ") { it.removePrefix("✓ ") }, maxLines = 2)
                                            Row(horizontalArrangement = Arrangement.End, modifier = Modifier.fillMaxWidth()) {
                                                TextButton(onClick = {
                                                    scope.launch { checklistDao.update(list.copy(isDeleted = false, updatedAt = System.currentTimeMillis())) }
                                                }) { Text(trashText("restore", languageChoice)) }
                                                TextButton(onClick = { pendingPermanentChecklist = list }) { Text(trashText("deleteForever", languageChoice), color = Color(0xFFB3261E)) }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
                2 -> {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = androidx.compose.material3.CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.92f))
                    ) {
                        Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(tr("Choose your style", languageChoice), fontSize = 12.sp, fontWeight = FontWeight.Medium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text(tr("Choose App Theme", languageChoice), fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Surface(modifier = Modifier.weight(1f).clickable { appThemeCategory = "Images" }, shape = RoundedCornerShape(10.dp), color = if (appThemeCategory == "Images") Color(0xFF477A55) else Color(0xFFE9EDF2)) {
                            Text(tr("Images", languageChoice), modifier = Modifier.padding(12.dp), textAlign = androidx.compose.ui.text.style.TextAlign.Center, color = if (appThemeCategory == "Images") Color.White else Color.DarkGray)
                        }
                        Surface(modifier = Modifier.weight(1f).clickable { appThemeCategory = "Colors" }, shape = RoundedCornerShape(10.dp), color = if (appThemeCategory == "Colors") Color(0xFF477A55) else Color(0xFFE9EDF2)) {
                            Text(tr("Colors", languageChoice), modifier = Modifier.padding(12.dp), textAlign = androidx.compose.ui.text.style.TextAlign.Center, color = if (appThemeCategory == "Colors") Color.White else Color.DarkGray)
                        }
                            }
                            if (appThemeCategory == "Images") {
                                Text(tr("59 image options", languageChoice).replace("59", "60"), fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                    if (appThemeCategory == "Colors") {
                        LazyColumn(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(9.dp)) {
                            items(themeNames.size) { index ->
                                val selectedTheme = themeDraftChoice == index
                                Card(modifier = Modifier.fillMaxWidth().clickable { themeDraftChoice = index }, shape = RoundedCornerShape(12.dp), colors = androidx.compose.material3.CardDefaults.cardColors(containerColor = themeColors[index])) {
                                    Column(modifier = Modifier.fillMaxWidth()) {
                                        Row(modifier = Modifier.fillMaxWidth().background(Color(appHeaderColors[index].toLong())).padding(horizontal = 14.dp, vertical = 10.dp), verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                                            Text("Flex Note", modifier = Modifier.weight(1f), color = Color(readableTextColor(appHeaderColors[index].toInt())), fontWeight = FontWeight.Bold, fontFamily = elegantFontFamily)
                                            if (selectedTheme) Text("✓", color = Color(readableTextColor(appHeaderColors[index].toInt())), fontWeight = FontWeight.Bold)
                                        }
                                        Row(modifier = Modifier.fillMaxWidth().padding(14.dp), verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                                            Text(localizedThemeName(index, languageChoice), modifier = Modifier.weight(1f), color = themeTextColors[index], fontWeight = FontWeight.SemiBold)
                                            Text(if (selectedTheme) tr("Preview active", languageChoice) else tr("Select", languageChoice), color = Color(appAccentColors[index].toLong()), fontSize = 11.sp)
                                        }
                                    }
                                }
                            }
                        }
                    } else {
                        LazyColumn(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(60) { index ->
                                val selectedImage = themeDraftImageChoice == index
                                val thumb = remember(index) { runCatching { context.assets.open("theme_images/theme_image_${(index + 1).toString().padStart(2, '0')}.jpg").use { BitmapFactory.decodeStream(it) } }.getOrNull() }
                                Card(modifier = Modifier.fillMaxWidth().clickable { themeDraftImageChoice = index }, border = androidx.compose.foundation.BorderStroke(if (selectedImage) 2.dp else 1.dp, if (selectedImage) Color(0xFF2196F3) else Color(0xFFD9DEE5))) {
                                    Row(modifier = Modifier.padding(7.dp), verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                                        if (thumb != null) Image(bitmap = thumb.asImageBitmap(), contentDescription = tr("Theme image", languageChoice) + " ${index + 1}", modifier = Modifier.width(96.dp).height(68.dp).clip(RoundedCornerShape(8.dp)), contentScale = ContentScale.Crop)
                                        Spacer(Modifier.width(12.dp))
                                        Text(tr("Images", languageChoice) + " ${index + 1}", modifier = Modifier.weight(1f), fontWeight = FontWeight.SemiBold)
                                        if (selectedImage) Text("✓", color = Color(0xFF2196F3), fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedButton(onClick = { themeChoice = themeOriginalChoice; themeDraftChoice = themeOriginalChoice; themeDraftImageChoice = themeImageChoice.coerceAtLeast(0); selected = 0 }, modifier = Modifier.weight(1f)) { Text(tr("CANCEL", languageChoice)) }
                        Button(onClick = {
                            if (appThemeCategory == "Images") {
                                themeImageChoice = themeDraftImageChoice.coerceIn(0, 59)
                                context.getSharedPreferences("flexnote_settings", android.content.Context.MODE_PRIVATE).edit().putInt("app_theme_image", themeImageChoice).apply()
                            } else {
                                themeImageChoice = -1
                                themeChoice = themeDraftChoice
                                context.getSharedPreferences("flexnote_settings", android.content.Context.MODE_PRIVATE).edit().putInt("theme_choice", themeChoice).putInt("app_theme_image", -1).apply()
                            }
                            selected = 0
                        }, modifier = Modifier.weight(1.2f)) { Icon(Icons.Default.Save, contentDescription = null, modifier = Modifier.size(18.dp)); Spacer(Modifier.width(7.dp)); Text(tr("SAVE", languageChoice)) }
                    }
                }
                3 -> { /* Pengaturan ditampilkan melalui panel terbaru. */ }
            }
        }
    }

    if (showNoteColorPicker) {
        val currentThemeId = if (themeTargetChecklist) checklistThemeId else noteThemeId
        val draftTheme = editorThemes.firstOrNull { it.id == themeDraftId } ?: editorThemes.first { it.id == currentThemeId }
        val visibleThemes = editorThemes.filter { it.category == themeCategory }
        val previewBackground = themePaperColor(draftTheme)
        val previewText = readableTextColor(previewBackground)
        val previewLine = themeRuleColor(previewBackground, draftTheme.header)
        val headerText = readableTextColor(draftTheme.header)
        val placeholderLabel = "✦  " + localizedThemeCategory(themeCategory, languageChoice) + "  ✦"
        Dialog(onDismissRequest = { showNoteColorPicker = false }, properties = DialogProperties(usePlatformDefaultWidth = false)) {
            Column(
                modifier = Modifier.fillMaxWidth().fillMaxHeight(0.86f)
                    .clip(RoundedCornerShape(topStart = 18.dp, topEnd = 18.dp))
                    .background(Color(0xFFF8F9FB)).padding(bottom = 12.dp)
            ) {
                Row(modifier = Modifier.fillMaxWidth().height(56.dp).padding(start = 18.dp, end = 12.dp), verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                    Text(tr("Editor Background", languageChoice), fontSize = 19.sp, fontWeight = FontWeight.SemiBold, color = Color(0xFF202124))
                    Spacer(modifier = Modifier.weight(1f))
                    IconButton(onClick = { showNoteColorPicker = false }, modifier = Modifier.size(40.dp)) {
                        Icon(Icons.Default.Close, contentDescription = tr("Close", languageChoice), tint = Color(0xFF555555))
                    }
                }
                Row(modifier = Modifier.fillMaxWidth().height(48.dp).horizontalScroll(rememberScrollState()).padding(horizontal = 8.dp),
                    verticalAlignment = androidx.compose.ui.Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    editorThemeCategories.forEach { name ->
                        val selectedCategory = themeCategory == name
                        Surface(modifier = Modifier.clickable {
                            themeCategory = name
                            if (name != "Images") editorThemes.firstOrNull { it.category == name }?.let { themeDraftId = it.id }
                        }, shape = RoundedCornerShape(20.dp), color = if (selectedCategory) Color(0xFF2196F3) else Color(0xFFE9EDF2)) {
                            Text(localizedThemeCategory(name, languageChoice), modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp), fontSize = 12.sp,
                                color = if (selectedCategory) Color.White else Color(0xFF59616B),
                                fontWeight = if (selectedCategory) FontWeight.SemiBold else FontWeight.Normal, maxLines = 1)
                        }
                    }
                }
                Text(tr("Select design", languageChoice), modifier = Modifier.padding(start = 18.dp, top = 10.dp, bottom = 8.dp), fontSize = 12.sp, color = Color(0xFF737B85))
                Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp).height(142.dp)
                    .clip(RoundedCornerShape(12.dp)).background(Color(previewBackground))) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Box(modifier = Modifier.fillMaxWidth().height(34.dp).background(Color(draftTheme.header)).padding(horizontal = 12.dp),
                            contentAlignment = androidx.compose.ui.Alignment.CenterStart) {
                            Text(if (themeCategory == "Colors") "Flex Note" else placeholderLabel, color = Color(headerText), fontSize = 13.sp, fontWeight = FontWeight.SemiBold, fontFamily = if (themeCategory == "Colors") elegantFontFamily else FontFamily.Default)
                        }
                        Column(modifier = Modifier.fillMaxWidth().weight(1f).padding(horizontal = 13.dp, vertical = 9.dp)) {
                            Text(tr("Note / checklist title", languageChoice), color = Color(draftTheme.text), fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                            Spacer(Modifier.height(7.dp))
                            repeat(3) { HorizontalDivider(color = Color(previewLine), thickness = 1.dp); Spacer(Modifier.height(7.dp)) }
                            Text(tr("Sample note content", languageChoice), color = Color(previewText), fontSize = 11.sp)
                        }
                    }
                }
                Text(tr("Select design", languageChoice), modifier = Modifier.padding(start = 18.dp, top = 14.dp, bottom = 8.dp), fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = Color(0xFF343A40))

                if (themeCategory == "Images") {
                    LazyColumn(modifier = Modifier.fillMaxWidth().weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(60) { index ->
                            val selectedImage = themeDraftEditorImage == index
                            val thumb = remember(index) {
                                runCatching {
                                    context.assets.open("theme_images/theme_image_" + (index + 1).toString().padStart(2, '0') + ".jpg").use { BitmapFactory.decodeStream(it) }
                                }.getOrNull()
                            }
                            Card(modifier = Modifier.fillMaxWidth().clickable { themeDraftEditorImage = index }, border = androidx.compose.foundation.BorderStroke(if (selectedImage) 2.dp else 1.dp, if (selectedImage) Color(0xFF2196F3) else Color(0xFFD9DEE5))) {
                                Row(modifier = Modifier.padding(7.dp), verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                                    if (thumb != null) Image(bitmap = thumb.asImageBitmap(), contentDescription = tr("Theme image", languageChoice) + " " + (index + 1), modifier = Modifier.width(96.dp).height(68.dp).clip(RoundedCornerShape(8.dp)), contentScale = ContentScale.Crop)
                                    Spacer(Modifier.width(12.dp))
                                    Text(tr("Images", languageChoice) + " " + (index + 1), modifier = Modifier.weight(1f), fontWeight = FontWeight.SemiBold)
                                    if (selectedImage) Text("✓", color = Color(0xFF2196F3), fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                } else {
                    Row(modifier = Modifier.fillMaxWidth().weight(1f).horizontalScroll(rememberScrollState()).padding(horizontal = 14.dp, vertical = 4.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        visibleThemes.forEach { theme ->
                            val selectedTheme = themeDraftId == theme.id
                            val paper = themePaperColor(theme)
                            val ink = readableTextColor(paper)
                            val topLabel = when (theme.category) {
                                "Ramadan", "Latar Belakang" -> ""
                                "Acara Lainnya" -> "✦ ✧"
                                else -> "Flex Note"
                            }
                            Column(modifier = Modifier.width(112.dp).height(164.dp).clip(RoundedCornerShape(10.dp))
                                .border(if (selectedTheme) 2.dp else 1.dp, if (selectedTheme) Color(0xFF2196F3) else Color(0xFFD9DEE5), RoundedCornerShape(10.dp))
                                .clickable { themeDraftId = theme.id }.background(Color(paper))) {
                                Box(modifier = Modifier.fillMaxWidth().height(48.dp).background(Color(theme.header)), contentAlignment = androidx.compose.ui.Alignment.Center) {
                                    Text(topLabel, color = Color(readableTextColor(theme.header)), fontSize = 13.sp, fontWeight = FontWeight.Bold, fontFamily = if (topLabel == "Flex Note") elegantFontFamily else FontFamily.Default)
                                }
                                Column(modifier = Modifier.fillMaxWidth().weight(1f).padding(8.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
                                    Text(tr("Note title", languageChoice), color = Color(theme.text), fontSize = 10.sp, fontWeight = FontWeight.SemiBold, maxLines = 1)
                                    repeat(3) { HorizontalDivider(color = Color(themeRuleColor(paper, theme.header)), thickness = 1.dp) }
                                    Spacer(Modifier.weight(1f))
                                    Text(if (selectedTheme) "✓ " + tr("Selected", languageChoice) else tr("Select", languageChoice), color = if (selectedTheme) Color(0xFF1976D2) else Color(ink), fontSize = 10.sp)
                                }
                            }
                        }
                    }
                }
                Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Button(onClick = { themeDraftEditorImage = editorImageChoice.coerceAtLeast(0); showNoteColorPicker = false }, modifier = Modifier.weight(1f).height(46.dp)) { Text(tr("CANCEL", languageChoice)) }
                    Button(onClick = {
                        if (themeCategory == "Images") {
                            if (themeTargetChecklist) checklistBackgroundImageIndex = themeDraftEditorImage.coerceIn(0, 59)
                            else noteBackgroundImageIndex = themeDraftEditorImage.coerceIn(0, 59)
                        } else {
                            if (themeTargetChecklist) checklistBackgroundImageIndex = -1 else noteBackgroundImageIndex = -1
                            val chosen = editorThemes.firstOrNull { it.id == themeDraftId } ?: draftTheme
                            val paper = themePaperColor(chosen)
                            val line = themeRuleColor(paper, chosen.header)
                            val ink = readableTextColor(paper)
                            if (themeTargetChecklist) {
                                checklistThemeId = chosen.id; checklistColor = paper; checklistHeaderColor = chosen.header
                                checklistLineColor = line; checklistTextColor = 0xFF000000.toInt()
                            } else {
                                noteThemeId = chosen.id; noteColor = paper; noteHeaderColor = chosen.header
                                noteLineColor = line; noteTextColor = 0xFF000000.toInt()
                            }
                        }
                        showNoteColorPicker = false
                    }, modifier = Modifier.weight(1.3f).height(46.dp)) { Text(tr("APPLY", languageChoice)) }
                }
            }
        }
    }

    if (pendingDeleteNote != null) {
        AlertDialog(
            onDismissRequest = { pendingDeleteNote = null },
            title = { Text(trashText("moveNoteTitle", languageChoice)) },
            text = { Text(trashText("moveNoteBody", languageChoice)) },
            confirmButton = {
                Button(onClick = {
                    val noteToDelete = pendingDeleteNote
                    pendingDeleteNote = null
                    if (noteToDelete != null) scope.launch {
                        dao.update(noteToDelete.copy(isDeleted = true, updatedAt = System.currentTimeMillis()))
                        ReminderScheduler.schedule(context, noteToDelete.id, noteToDelete.title, noteToDelete.body, null)
                    }
                }) { Text(trashText("move", languageChoice)) }
            },
            dismissButton = { TextButton(onClick = { pendingDeleteNote = null }) { Text(trashText("cancel", languageChoice)) } }
        )
    }

    if (pendingDeleteChecklist != null) {
        AlertDialog(
            onDismissRequest = { pendingDeleteChecklist = null },
            title = { Text(trashText("moveChecklistTitle", languageChoice)) },
            text = { Text(trashText("moveChecklistBody", languageChoice)) },
            confirmButton = {
                Button(onClick = {
                    val checklistToDelete = pendingDeleteChecklist
                    pendingDeleteChecklist = null
                    if (checklistToDelete != null) scope.launch { checklistDao.update(checklistToDelete.copy(isDeleted = true, updatedAt = System.currentTimeMillis())) }
                }) { Text(trashText("move", languageChoice)) }
            },
            dismissButton = { TextButton(onClick = { pendingDeleteChecklist = null }) { Text(trashText("cancel", languageChoice)) } }
        )
    }

    if (pendingPermanentNote != null) {
        AlertDialog(
            onDismissRequest = { pendingPermanentNote = null },
            title = { Text(trashText("permanentNoteTitle", languageChoice)) },
            text = { Text(trashText("permanentBody", languageChoice)) },
            confirmButton = {
                Button(onClick = {
                    val item = pendingPermanentNote
                    pendingPermanentNote = null
                    if (item != null) scope.launch {
                        ReminderScheduler.schedule(context, item.id, item.title, item.body, null)
                        dao.delete(item)
                    }
                }) { Text(trashText("deleteForever", languageChoice)) }
            },
            dismissButton = { TextButton(onClick = { pendingPermanentNote = null }) { Text(trashText("cancel", languageChoice)) } }
        )
    }

    if (pendingPermanentChecklist != null) {
        AlertDialog(
            onDismissRequest = { pendingPermanentChecklist = null },
            title = { Text(trashText("permanentChecklistTitle", languageChoice)) },
            text = { Text(tr("This checklist cannot be restored after deletion.", languageChoice)) },
            confirmButton = {
                Button(onClick = {
                    val item = pendingPermanentChecklist
                    pendingPermanentChecklist = null
                    if (item != null) scope.launch { checklistDao.delete(item) }
                }) { Text(trashText("deleteForever", languageChoice)) }
            },
            dismissButton = { TextButton(onClick = { pendingPermanentChecklist = null }) { Text(trashText("cancel", languageChoice)) } }
        )
    }

    }
    if (showLanguagePicker) {
        Dialog(
            onDismissRequest = { showLanguagePicker = false },
            properties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            BoxWithConstraints(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                Surface(
                    modifier = Modifier.width(maxWidth * 0.7f),
                    shape = RoundedCornerShape(22.dp),
                    color = themeColors[themeChoice],
                    tonalElevation = 8.dp
                ) {
                    Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 12.dp)) {
                        Text(
                            tr("Choose language", languageChoice),
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 6.dp),
                            color = Color.Black,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        Column(
                            modifier = Modifier.fillMaxWidth().height(420.dp).verticalScroll(rememberScrollState())
                        ) {
                            TextButton(
                                onClick = {
                                    languagePreference = -1
                                    context.getSharedPreferences("flexnote_settings", android.content.Context.MODE_PRIVATE)
                                        .edit().putInt("language_choice", -1).apply()
                                    showLanguagePicker = false
                                },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    "${if (languagePreference == -1) "✓  " else "    "}${tr("Automatic (device language)", languageChoice)}",
                                    modifier = Modifier.fillMaxWidth(),
                                    color = Color.Black
                                )
                            }
                            languages.forEachIndexed { index, language ->
                                TextButton(
                                    onClick = {
                                        languagePreference = index
                                        context.getSharedPreferences("flexnote_settings", android.content.Context.MODE_PRIVATE)
                                            .edit().putInt("language_choice", index).apply()
                                        showLanguagePicker = false
                                    },
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        "${if (languagePreference == index) "✓  " else "    "}$language",
                                        modifier = Modifier.fillMaxWidth(),
                                        color = Color.Black
                                    )
                                }
                            }
                        }
                        TextButton(
                            onClick = { showLanguagePicker = false },
                            modifier = Modifier.align(Alignment.End)
                        ) {
                            Text(tr("Close", languageChoice), color = Color.Black)
                        }
                    }
                }
            }
        }
    }

    if (drawerNotice != null) {
        AlertDialog(
            onDismissRequest = { drawerNotice = null },
            confirmButton = { TextButton(onClick = { drawerNotice = null }) { Text(tr("OK", languageChoice)) } },
            title = { Text("Flex Note", fontFamily = elegantFontFamily) },
            text = { Text(drawerNotice.orEmpty()) }
        )
    }

    if (showChecklistEditor) {
        Dialog(
            onDismissRequest = {
                keyboardController?.hide()
                focusManager.clearFocus()
                editingChecklist = null
                showChecklistEditor = false
            },
            properties = DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = false)
        ) {
            BackHandler(enabled = true) {
                if (imeVisible) {
                    keyboardController?.hide()
                    focusManager.clearFocus()
                } else {
                    focusManager.clearFocus()
                    editingChecklist = null
                    showChecklistEditor = false
                }
            }
            Surface(modifier = Modifier.fillMaxSize().drawBehind { checklistEditorThemeBitmap?.let { drawImage(it.asImageBitmap(), dstSize = IntSize(size.width.toInt(), size.height.toInt())) } }, color = if (activeChecklistImageIndex >= 0) Color.Transparent else Color(checklistColor)) {
                Column(modifier = Modifier.fillMaxSize().imePadding()) {
                    Row(
                        modifier = Modifier.fillMaxWidth().background(Color(checklistHeaderColor))
                            .padding(top = WindowInsets.statusBars.asPaddingValues().calculateTopPadding())
                            .height(48.dp).padding(horizontal = 4.dp),
                        verticalAlignment = androidx.compose.ui.Alignment.CenterVertically
                    ) {
                        IconButton(onClick = {
                            if (imeVisible) {
                                keyboardController?.hide()
                                focusManager.clearFocus()
                            } else {
                                focusManager.clearFocus()
                                editingChecklist = null
                                showChecklistEditor = false
                            }
                        }, modifier = Modifier.size(36.dp)) {
                            Icon(Icons.Default.ArrowBack, contentDescription = tr("Back", languageChoice), tint = Color(readableTextColor(checklistHeaderColor)))
                        }
                        Text("Flex Note", color = Color(readableTextColor(checklistHeaderColor)), fontSize = 22.sp,
                            fontFamily = elegantFontFamily, fontWeight = FontWeight.ExtraBold)
                        Spacer(modifier = Modifier.weight(1f))
                        IconButton(onClick = {
                            if (isSavingChecklist) return@IconButton
                            isSavingChecklist = true
                            val lines = checklistItems.lines().map { it.trim() }.filter { it.isNotEmpty() }.joinToString("\n") { line ->
                                when {
                                    line.startsWith("[x] ", ignoreCase = true) -> "✓ ${line.substring(4).trim()}"
                                    line.startsWith("✓ ") -> line
                                    line.startsWith("[ ] ") -> line.substring(4).trim()
                                    else -> line
                                }
                            }
                            scope.launch {
                                try {
                                    val existing = editingChecklist
                                    if (existing == null) checklistDao.insert(ChecklistEntity(title = checklistTitle.trim(), items = lines, backgroundColor = checklistColor, themeId = checklistThemeId, headerColor = checklistHeaderColor, lineColor = checklistLineColor, textColor = checklistTextColor, backgroundImageIndex = checklistBackgroundImageIndex))
                                    else checklistDao.update(existing.copy(title = checklistTitle.trim(), items = lines, backgroundColor = checklistColor, themeId = checklistThemeId, headerColor = checklistHeaderColor, lineColor = checklistLineColor, textColor = checklistTextColor, backgroundImageIndex = checklistBackgroundImageIndex, updatedAt = System.currentTimeMillis()))
                                    selected = 0
                                    editingChecklist = null
                                    showChecklistEditor = false
                                } catch (error: Exception) {
                                    drawerNotice = tr("Checklist could not be saved.", languageChoice)
                                } finally { isSavingChecklist = false }
                            }
                        }, enabled = !isSavingChecklist, modifier = Modifier.size(42.dp)) {
                            Icon(Icons.Default.Save, contentDescription = tr("Save", languageChoice), tint = Color(readableTextColor(checklistHeaderColor)), modifier = Modifier.size(25.dp))
                        }
                        Box {
                            IconButton(onClick = { checklistEditorMenuExpanded = true }, modifier = Modifier.size(36.dp)) { Icon(Icons.Default.MoreVert, contentDescription = tr("More options", languageChoice), tint = Color(readableTextColor(checklistHeaderColor))) }
                            DropdownMenu(expanded = checklistEditorMenuExpanded, onDismissRequest = { checklistEditorMenuExpanded = false }) {
                                DropdownMenuItem(
                                    text = { Text(tr("Background Theme", languageChoice)) },
                                    leadingIcon = { Icon(Icons.Default.Palette, contentDescription = null, tint = Color(checklistHeaderColor)) },
                                    onClick = {
                                        checklistEditorMenuExpanded = false
                                        themeTargetChecklist = true
                                        themeCategory = "Colors"
                                        themeDraftId = checklistThemeId
                                        themeDraftEditorImage = (if (checklistBackgroundImageIndex == -2) editorImageChoice else checklistBackgroundImageIndex).coerceAtLeast(0)
                                        showNoteColorPicker = true
                                    }
                                )
                                DropdownMenuItem(
                                    text = { Text(tr("Share", languageChoice)) },
                                    leadingIcon = { Icon(Icons.Default.Share, contentDescription = null, tint = Color(0xFF80634F)) },
                                    onClick = {
                                        val sendIntent = Intent(Intent.ACTION_SEND).apply {
                                            type = "text/plain"
                                            putExtra(Intent.EXTRA_TEXT, "${checklistTitle.ifBlank { "Untitled checklist" }}\n\n$checklistItems")
                                        }
                                        context.startActivity(Intent.createChooser(sendIntent, tr("Share", languageChoice)))
                                        checklistEditorMenuExpanded = false
                                    }
                                )
                                DropdownMenuItem(
                                    text = { Text(tr("Export PDF", languageChoice)) },
                                    leadingIcon = { Icon(Icons.Default.Description, contentDescription = null, tint = Color(0xFFB45D4A)) },
                                    onClick = {
                                        val pdfBody = checklistItems.lines().joinToString("\n") { line ->
                                            when {
                                                line.startsWith("[x] ", ignoreCase = true) -> "[x] ${line.substring(4)}"
                                                line.startsWith("✓ ") -> "[x] ${line.removePrefix("✓ ")}"
                                                line.startsWith("[ ] ") -> "[ ] ${line.substring(4)}"
                                                else -> "[ ] $line"
                                            }
                                        }
                                        pendingPdfExport = checklistTitle to pdfBody
                                        val fileName = (checklistTitle.ifBlank { "Checklist" }.replace(Regex("[^A-Za-z0-9 _-]"), "").take(48).ifBlank { "Checklist" }) + ".pdf"
                                        pdfExportLauncher.launch(fileName)
                                        checklistEditorMenuExpanded = false
                                    }
                                )
                                if (editingChecklist != null) {
                                    DropdownMenuItem(
                                        text = { Text(tr("Move to Trash", languageChoice)) },
                                        leadingIcon = { Icon(Icons.Default.DeleteOutline, contentDescription = null, tint = Color(0xFFB45D4A)) },
                                        onClick = {
                                            pendingDeleteChecklist = editingChecklist
                                            checklistEditorMenuExpanded = false
                                            showChecklistEditor = false
                                        }
                                    )
                                }
                            }
                        }
                    }
                    Column(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 5.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = androidx.compose.ui.Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier.clip(RoundedCornerShape(12.dp)).background(Color(checklistHeaderColor)).border(2.dp, Color(checklistHeaderColor), RoundedCornerShape(12.dp)).padding(horizontal = 13.dp, vertical = 9.dp)
                        ) {
                            Text(tr("CHECKLIST", languageChoice), color = Color(readableTextColor(checklistHeaderColor)), fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        }
                        Box(
                            modifier = Modifier.clip(RoundedCornerShape(12.dp)).background(Color(checklistHeaderColor)).border(2.dp, Color(checklistHeaderColor), RoundedCornerShape(12.dp)).padding(horizontal = 13.dp, vertical = 9.dp)
                        ) {
                            Text(java.text.SimpleDateFormat("dd.MM.yyyy", java.util.Locale.getDefault()).format(java.util.Date()), color = Color(readableTextColor(checklistHeaderColor)), style = TextStyle(fontSize = 12.sp, fontWeight = FontWeight.Bold))
                        }
                    }
                    HorizontalDivider(color = Color(checklistHeaderColor), thickness = 2.dp)
                    }
                    Column(
                        modifier = Modifier.fillMaxWidth().weight(1f)
                            .padding(horizontal = 16.dp)
                            .background(Color.White.copy(alpha = 0.88f))
                    ) {
                        HorizontalDivider(color = Color(checklistHeaderColor), thickness = 2.dp)
                        androidx.compose.foundation.text.BasicTextField(
                            value = checklistTitle,
                            onValueChange = { checklistTitle = it },
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 8.dp),
                            textStyle = TextStyle(fontSize = 16.sp, color = Color(checklistTextColor), fontWeight = FontWeight.Bold),
                            singleLine = true,
                            decorationBox = { inner -> if (checklistTitle.isEmpty()) Text(tr("Title", languageChoice), color = Color.Black, fontSize = 16.sp); inner() }
                        )
                        HorizontalDivider(color = Color(checklistHeaderColor), thickness = 2.dp)
                        Column(
                            modifier = Modifier.fillMaxWidth().weight(1f).padding(horizontal = 0.dp, vertical = 4.dp).verticalScroll(rememberScrollState()),
                            verticalArrangement = Arrangement.spacedBy(1.dp)
                        ) {
                        val draftRows = checklistItems.lines()
                        draftRows.forEachIndexed { index, rawLine ->
                            val itemFocusRequester = remember(index) { FocusRequester() }
                            LaunchedEffect(checklistFocusTarget, draftRows.size) {
                                if (checklistFocusTarget == index) {
                                    itemFocusRequester.requestFocus()
                                    keyboardController?.show()
                                    checklistFocusTarget = -1
                                }
                            }
                            val checked = rawLine.startsWith("[x] ", ignoreCase = true) || rawLine.startsWith("✓ ")
                            val uncheckedPrefix = rawLine.startsWith("[ ] ")
                            val label = when {
                                rawLine.startsWith("[x] ", ignoreCase = true) -> rawLine.substring(4)
                                rawLine.startsWith("✓ ") -> rawLine.removePrefix("✓ ")
                                uncheckedPrefix -> rawLine.substring(4)
                                else -> rawLine
                            }
                            Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                                Checkbox(
                                    checked = checked,
                                    modifier = Modifier.size(36.dp),
                                    enabled = label.isNotBlank(),
                                    onCheckedChange = { value ->
                                        val updated = draftRows.toMutableList()
                                        updated[index] = (if (value) "[x] " else "") + label
                                        checklistItems = updated.joinToString("\n")
                                    }
                                )
                                BasicTextField(
                                    value = label,
                                    onValueChange = { value ->
                                        val capitalized = value.replaceFirstChar { if (it.isLowerCase()) it.titlecase() else it.toString() }
                                        val updated = draftRows.toMutableList()
                                        val prefix = if (checked) "[x] " else if (uncheckedPrefix) "[ ] " else ""
                                        updated[index] = prefix + capitalized
                                        checklistItems = updated.joinToString("\n")
                                    },
                                    modifier = Modifier.weight(1f).focusRequester(itemFocusRequester).padding(horizontal = 8.dp, vertical = 3.dp).drawBehind {
                                        drawLine(Color(checklistLineColor), androidx.compose.ui.geometry.Offset(0f, size.height - 1.dp.toPx()), androidx.compose.ui.geometry.Offset(size.width, size.height - 1.dp.toPx()), strokeWidth = 0.7.dp.toPx())
                                    },
                                    textStyle = TextStyle(fontSize = 14.sp, color = Color(checklistTextColor), fontWeight = FontWeight.Bold, lineHeight = 14.sp),
                                    singleLine = true,
                                    keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(capitalization = androidx.compose.ui.text.input.KeyboardCapitalization.Sentences, imeAction = androidx.compose.ui.text.input.ImeAction.Done),
                                    keyboardActions = androidx.compose.foundation.text.KeyboardActions(onDone = {
                                        val updated = draftRows.toMutableList()
                                        val number = (Regex("^\\s*(\\d+)\\.").find(label)?.groupValues?.get(1)?.toIntOrNull() ?: 0) + 1
                                        updated.add(index + 1, if (number > 1) "$number. " else "")
                                        checklistItems = updated.joinToString("\n")
                                        checklistFocusTarget = index + 1
                                    }),
                                    decorationBox = { inner ->
                                        if (label.isEmpty()) Text(tr("Write a checklist item…", languageChoice), color = Color.Black, fontSize = 14.sp)
                                        inner()
                                    }
                                )
                                IconButton(
                                    modifier = Modifier.size(30.dp),
                                    enabled = index > 0,
                                    onClick = {
                                        val updated = draftRows.toMutableList()
                                        val current = updated[index]
                                        updated[index] = updated[index - 1]
                                        updated[index - 1] = current
                                        checklistItems = updated.joinToString("\n")
                                    }
                                ) {
                                    Icon(Icons.Default.KeyboardArrowUp, contentDescription = tr("Move item up", languageChoice), tint = Color(0xFF9A6A45), modifier = Modifier.size(18.dp))
                                }
                                IconButton(
                                    modifier = Modifier.size(30.dp),
                                    enabled = index < draftRows.lastIndex,
                                    onClick = {
                                        val updated = draftRows.toMutableList()
                                        val current = updated[index]
                                        updated[index] = updated[index + 1]
                                        updated[index + 1] = current
                                        checklistItems = updated.joinToString("\n")
                                    }
                                ) {
                                    Icon(Icons.Default.KeyboardArrowDown, contentDescription = tr("Move item down", languageChoice), tint = Color(0xFF9A6A45), modifier = Modifier.size(18.dp))
                                }
                                IconButton(onClick = {
                                    val updated = draftRows.toMutableList()
                                    updated.removeAt(index)
                                    checklistItems = updated.joinToString("\n")
                                }) {
                                    Icon(Icons.Default.DeleteOutline, contentDescription = tr("Delete item", languageChoice), tint = Color(0xFF9A6A45), modifier = Modifier.size(18.dp))
                                }
                            }
                            if (index < draftRows.lastIndex) HorizontalDivider(color = Color(checklistLineColor), thickness = 0.5.dp)
                        }
                        TextButton(
                            onClick = {
                                val updated = checklistItems.lines().toMutableList()
                                if (checklistItems.isBlank()) updated.clear()
                                updated.add("")
                                checklistItems = updated.joinToString("\n")
                                checklistFocusTarget = updated.lastIndex
                            },
                            modifier = Modifier.fillMaxWidth().height(36.dp)
                        ) {
                            Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                            Text("  " + tr("Add item", languageChoice))
                        }
                        HorizontalDivider(color = Color(0xFFE8DCCB), thickness = 0.7.dp)
                        }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth().background(Color.White).padding(horizontal = 4.dp, vertical = 3.dp).height(46.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = androidx.compose.ui.Alignment.CenterVertically
                    ) {
                        IconButton(onClick = { themeTargetChecklist = true; themeCategory = "Colors"; themeDraftId = checklistThemeId; themeDraftEditorImage = (if (checklistBackgroundImageIndex == -2) editorImageChoice else checklistBackgroundImageIndex).coerceAtLeast(0); showNoteColorPicker = true }, modifier = Modifier.size(36.dp)) { Icon(Icons.Default.Palette, contentDescription = "Editor Background", tint = Color(checklistHeaderColor)) }
                        IconButton(onClick = {
                            val updated = if (checklistItems.isBlank()) mutableListOf("[ ] ") else checklistItems.lines().toMutableList().apply { add("[ ] ") }
                            checklistItems = updated.joinToString("\n")
                            checklistFocusTarget = updated.lastIndex
                        }, modifier = Modifier.size(36.dp)) {
                            Icon(Icons.Default.CheckBox, contentDescription = tr("Checklist item", languageChoice), tint = Color(0xFF676F91))
                        }
                        IconButton(onClick = {
                            val next = (checklistItems.lines().mapNotNull { Regex("^\\s*(\\d+)\\.").find(it)?.groupValues?.get(1)?.toIntOrNull() }.maxOrNull() ?: 0) + 1
                            val updated = if (checklistItems.isBlank()) mutableListOf("$next. ") else checklistItems.lines().toMutableList().apply { add("$next. ") }
                            checklistItems = updated.joinToString("\n")
                            checklistFocusTarget = updated.lastIndex
                        }, modifier = Modifier.size(36.dp)) {
                            Image(painter = painterResource(R.drawable.fly_text_numbered), contentDescription = tr("Numbered list", languageChoice), modifier = Modifier.size(22.dp))
                        }
                        IconButton(onClick = {
                            val updated = if (checklistItems.isBlank()) mutableListOf("• ") else checklistItems.lines().toMutableList().apply { add("• ") }
                            checklistItems = updated.joinToString("\n")
                            checklistFocusTarget = updated.lastIndex
                        }, modifier = Modifier.size(36.dp)) {
                            Image(painter = painterResource(R.drawable.fly_text_bullet), contentDescription = tr("Bulleted list", languageChoice), modifier = Modifier.size(22.dp))
                        }
                    }
                }
            }
        }
    }

    if (showAudioRecorder) { VoiceRecorderDialog(languageChoice) { showAudioRecorder = false } }

    if (showEditor) {
        Dialog(
            onDismissRequest = {
                if (!isSavingNote) saveNoteNow()
            },
            properties = DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = false)
        ) {
            BackHandler(enabled = true) {
                if (imeVisible) {
                    keyboardController?.hide()
                    focusManager.clearFocus()
                } else {
                    focusManager.clearFocus()
                    saveNoteNow()
                }
            }
            Surface(modifier = Modifier.fillMaxSize().drawBehind { noteEditorThemeBitmap?.let { drawImage(it.asImageBitmap(), dstSize = IntSize(size.width.toInt(), size.height.toInt())) } }, color = if (activeNoteImageIndex >= 0) Color.Transparent else Color(noteColor)) {
                Column(modifier = Modifier.fillMaxSize().imePadding()) {
                    Row(
                        modifier = Modifier.fillMaxWidth().background(Color(noteHeaderColor))
                            .padding(top = WindowInsets.statusBars.asPaddingValues().calculateTopPadding())
                            .height(48.dp).padding(horizontal = 4.dp),
                        verticalAlignment = androidx.compose.ui.Alignment.CenterVertically
                    ) {
                        IconButton(onClick = {
                            if (imeVisible) {
                                keyboardController?.hide()
                                focusManager.clearFocus()
                            } else {
                                focusManager.clearFocus()
                                saveNoteNow()
                            }
                        }, modifier = Modifier.size(40.dp)) {
                            Icon(Icons.Default.ArrowBack, contentDescription = tr("Back", languageChoice), tint = Color(readableTextColor(noteHeaderColor)))
                        }
                        Text("Flex Note", color = Color(readableTextColor(noteHeaderColor)), fontSize = 22.sp,
                            fontFamily = elegantFontFamily, fontWeight = FontWeight.ExtraBold)
                        Spacer(modifier = Modifier.weight(1f))
                        IconButton(onClick = { saveNoteNow() }, enabled = !isSavingNote, modifier = Modifier.size(42.dp)) {
                            Icon(Icons.Default.Save, contentDescription = tr("Save", languageChoice), tint = Color(readableTextColor(noteHeaderColor)), modifier = Modifier.size(25.dp))
                        }
                        Box {
                            IconButton(onClick = { noteEditorMenuExpanded = true }, modifier = Modifier.size(36.dp)) { Icon(Icons.Default.MoreVert, contentDescription = tr("More options", languageChoice), tint = Color(readableTextColor(noteHeaderColor))) }
                            DropdownMenu(expanded = noteEditorMenuExpanded, onDismissRequest = { noteEditorMenuExpanded = false }) {
                                DropdownMenuItem(
                                    text = { Text(tr("Background Theme", languageChoice)) },
                                    leadingIcon = { Icon(Icons.Default.Palette, contentDescription = null, tint = Color(noteHeaderColor)) },
                                    onClick = {
                                        noteEditorMenuExpanded = false
                                        themeTargetChecklist = false
                                        themeCategory = "Colors"
                                        themeDraftId = noteThemeId
                                        themeDraftEditorImage = (if (noteBackgroundImageIndex == -2) editorImageChoice else noteBackgroundImageIndex).coerceAtLeast(0)
                                        showNoteColorPicker = true
                                    }
                                )
                                DropdownMenuItem(
                                    text = { Text(tr("Share", languageChoice)) },
                                    leadingIcon = { Icon(Icons.Default.Share, contentDescription = null, tint = Color(0xFF80634F)) },
                                    onClick = {
                                        val sendIntent = Intent(Intent.ACTION_SEND).apply {
                                            type = "text/plain"
                                            putExtra(Intent.EXTRA_TEXT, "${title.ifBlank { "Untitled note" }}\n\n$body")
                                        }
                                        context.startActivity(Intent.createChooser(sendIntent, tr("Share", languageChoice)))
                                        noteEditorMenuExpanded = false
                                    }
                                )
                                DropdownMenuItem(
                                    text = { Text(tr("Export PDF", languageChoice)) },
                                    onClick = {
                                        pendingPdfExport = title to bodyField.text
                                        val fileName = (title.ifBlank { "FlexNote" }.replace(Regex("[^A-Za-z0-9 _-]"), "").take(48).ifBlank { "FlexNote" }) + ".pdf"
                                        pdfExportLauncher.launch(fileName)
                                        noteEditorMenuExpanded = false
                                    }
                                )
                                if (editing != null) {
                                    DropdownMenuItem(
                                        text = { Text(tr("Move to Trash", languageChoice)) },
                                        onClick = {
                                            pendingDeleteNote = editing
                                            noteEditorMenuExpanded = false
                                            showEditor = false
                                        }
                                    )
                                }
                            }
                        }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 5.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = androidx.compose.ui.Alignment.CenterVertically
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            TextButton(
                                onClick = {
                                    val now = java.util.Calendar.getInstance()
                                    android.app.DatePickerDialog(context, { _, year, month, day ->
                                        val chosen = java.util.Calendar.getInstance().apply { set(year, month, day) }
                                        android.app.TimePickerDialog(context, { _, hour, minute ->
                                            chosen.set(java.util.Calendar.HOUR_OF_DAY, hour); chosen.set(java.util.Calendar.MINUTE, minute); chosen.set(java.util.Calendar.SECOND, 0)
                                            reminderAt = chosen.timeInMillis
                                            if (android.os.Build.VERSION.SDK_INT >= 33 &&
                                                androidx.core.content.ContextCompat.checkSelfPermission(context, android.Manifest.permission.POST_NOTIFICATIONS) != android.content.pm.PackageManager.PERMISSION_GRANTED
                                            ) {
                                                notificationPermissionLauncher.launch(android.Manifest.permission.POST_NOTIFICATIONS)
                                            }
                                        }, now.get(java.util.Calendar.HOUR_OF_DAY), now.get(java.util.Calendar.MINUTE), true).show()
                                    }, now.get(java.util.Calendar.YEAR), now.get(java.util.Calendar.MONTH), now.get(java.util.Calendar.DAY_OF_MONTH)).show()
                                },
                                modifier = Modifier.clip(RoundedCornerShape(12.dp)).background(Color(noteHeaderColor)).border(2.dp, Color(noteHeaderColor), RoundedCornerShape(12.dp)).height(38.dp),
                                contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 12.dp, vertical = 0.dp)
                            ) {
                                Text(reminderAt?.let { "⏰  " + java.text.SimpleDateFormat("dd MMM yyyy, HH:mm", java.util.Locale.getDefault()).format(java.util.Date(it)) } ?: "⏰  " + tr("Set reminder", languageChoice),
                                    color = Color(readableTextColor(noteHeaderColor)), fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            }
                            if (reminderAt != null) {
                                TextButton(onClick = { reminderAt = null }, contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 8.dp, vertical = 0.dp)) {
                                    Text(tr("Remove reminder", languageChoice), fontSize = 11.sp, color = Color(noteTextColor))
                                }
                            }
                        }
                        Box(
                            modifier = Modifier.clip(RoundedCornerShape(12.dp)).background(Color(noteHeaderColor)).border(2.dp, Color(noteHeaderColor), RoundedCornerShape(12.dp)).padding(horizontal = 13.dp, vertical = 10.dp)
                        ) {
                            Text(java.text.SimpleDateFormat("dd.MM.yyyy", java.util.Locale.getDefault()).format(java.util.Date()),
                                color = Color(readableTextColor(noteHeaderColor)), style = TextStyle(fontSize = 12.sp, fontWeight = FontWeight.Bold))
                        }
                    }
                    Column(
                        modifier = Modifier.fillMaxWidth().weight(1f)
                            .padding(horizontal = 16.dp)
                            .background(Color.White.copy(alpha = 0.88f))
                    ) {
                        HorizontalDivider(color = Color(noteHeaderColor), thickness = 2.dp)
                        androidx.compose.foundation.text.BasicTextField(
                            value = title,
                            onValueChange = { title = it.replaceFirstChar { ch -> if (ch.isLowerCase()) ch.titlecase() else ch.toString() } },
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 8.dp),
                            textStyle = TextStyle(fontSize = 16.sp, color = Color(noteTextColor), fontWeight = FontWeight.Bold),
                            singleLine = true,
                            keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(capitalization = androidx.compose.ui.text.input.KeyboardCapitalization.Sentences),
                            decorationBox = { inner -> if (title.isEmpty()) Text(tr("Title", languageChoice), color = Color.Black, fontSize = 16.sp); inner() }
                        )
                        HorizontalDivider(color = Color(noteHeaderColor), thickness = 2.dp)
                        androidx.compose.foundation.text.BasicTextField(
                            value = bodyField,
                            onValueChange = { val continued = continueNumberedLine(it); bodyField = continued; body = continued.text },
                            modifier = Modifier.fillMaxWidth().weight(1f).padding(horizontal = 8.dp, vertical = 4.dp)
                                .drawBehind {
                                    val step = 23.5.dp.toPx()
                                    var y = step
                                    while (y < size.height) {
                                        drawLine(Color(noteLineColor), androidx.compose.ui.geometry.Offset(0f, y), androidx.compose.ui.geometry.Offset(size.width, y), strokeWidth = 0.7.dp.toPx())
                                        y += step
                                    }
                                }.verticalScroll(rememberScrollState()),
                            textStyle = TextStyle(fontSize = bodyFontSize.sp, color = Color(noteTextColor), lineHeight = (bodyFontSize * 1.75f).sp),
                            keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(capitalization = androidx.compose.ui.text.input.KeyboardCapitalization.Sentences),
                            decorationBox = { inner ->
                                Column {
                                    if (body.isEmpty()) Text(tr("Write a note…", languageChoice), color = Color.Black, fontSize = 16.sp)
                                    inner()
                                }
                            }
                        )
                        HorizontalDivider(color = Color(0xFFE8DCCB), thickness = 0.7.dp)
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth().background(Color.White).padding(horizontal = 4.dp, vertical = 3.dp).height(46.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = androidx.compose.ui.Alignment.CenterVertically
                    ) {
                        IconButton(onClick = { themeTargetChecklist = false; themeCategory = "Colors"; themeDraftId = noteThemeId; themeDraftEditorImage = (if (noteBackgroundImageIndex == -2) editorImageChoice else noteBackgroundImageIndex).coerceAtLeast(0); showNoteColorPicker = true }, modifier = Modifier.size(36.dp)) { Icon(Icons.Default.Palette, contentDescription = "Theme & Color", tint = Color(noteHeaderColor)) }
                        IconButton(onClick = { saveNoteNow() }, modifier = Modifier.size(40.dp)) {
                            Box(modifier = Modifier.size(36.dp).clip(RoundedCornerShape(10.dp)).background(Color(noteHeaderColor).copy(alpha = 0.18f)), contentAlignment = androidx.compose.ui.Alignment.Center) {
                                Icon(Icons.Default.Save, contentDescription = tr("Save", languageChoice), tint = Color(noteTextColor), modifier = Modifier.size(23.dp))
                            }
                        }
                        IconButton(onClick = { insertAtBodyCursor("\n• ") }, modifier = Modifier.size(36.dp)) { Image(painter = painterResource(R.drawable.fly_text_bullet), contentDescription = tr("Bulleted list", languageChoice), modifier = Modifier.size(22.dp)) }
                        IconButton(onClick = {
                            val cursor = bodyField.selection.end.coerceIn(0, bodyField.text.length)
                            val before = bodyField.text.substring(0, cursor)
                            val previousLine = before.substringAfterLast('\n')
                            val number = (Regex("^\\s*(\\d+)\\.").find(previousLine)?.groupValues?.get(1)?.toIntOrNull() ?: 0) + 1
                            insertAtBodyCursor(if (before.isEmpty() || before.endsWith('\n')) "$number. " else "\n$number. ")
                        }, modifier = Modifier.size(36.dp)) { Image(painter = painterResource(R.drawable.fly_text_numbered), contentDescription = tr("Numbered list", languageChoice), modifier = Modifier.size(22.dp)) }
                        IconButton(onClick = { launchVoiceInput() }, modifier = Modifier.size(36.dp)) {
                            Icon(Icons.Default.Mic, contentDescription = tr("AI Voice Note", languageChoice), tint = Color(0xFF676F91))
                        }
                    }
                }
            }
        }
    }

    if (showSavedOverlay) {
        Dialog(onDismissRequest = { showSavedOverlay = false }) {
            Surface(shape = RoundedCornerShape(18.dp), color = Color(0xFF263238), shadowElevation = 12.dp) {
                Row(
                    modifier = Modifier.padding(horizontal = 24.dp, vertical = 18.dp),
                    verticalAlignment = androidx.compose.ui.Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Icon(Icons.Default.CloudDone, contentDescription = null, tint = Color(0xFF8BE0A2), modifier = Modifier.size(24.dp))
                    Text(tr("Notes Saved", languageChoice), color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
