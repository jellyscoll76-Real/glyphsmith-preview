package dev.glyphsmith.preview

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import dev.glyphsmith.preview.data.ProjectStore
import dev.glyphsmith.preview.data.ProjectSummary
import dev.glyphsmith.preview.data.RecentMediaItem
import dev.glyphsmith.preview.data.RecentMediaRepository
import dev.glyphsmith.preview.editor.EditorScreen
import dev.glyphsmith.preview.effects.BuiltInTextEffects
import dev.glyphsmith.preview.home.AboutScreen
import dev.glyphsmith.preview.home.HomeScreen
import dev.glyphsmith.preview.home.SettingsScreen
import dev.glyphsmith.preview.model.EditorDocument
import dev.glyphsmith.preview.model.TextLayer
import dev.glyphsmith.preview.ui.renderDocumentBitmap
import dev.glyphsmith.preview.ui.renderDocumentThumbnail
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private fun decodeImageForExport(context: Context, uri: Uri, maxSide: Int = 4096): Bitmap? {
    val resolver = context.contentResolver
    val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
    resolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, bounds) }
    if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return null
    var sample = 1
    while (maxOf(bounds.outWidth, bounds.outHeight) / sample > maxSide) sample *= 2
    val options = BitmapFactory.Options().apply { inSampleSize = sample }
    return resolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, options) }
}

private fun imagePermissions(): Array<String> = when {
    Build.VERSION.SDK_INT >= 34 -> arrayOf(
        Manifest.permission.READ_MEDIA_IMAGES,
        Manifest.permission.READ_MEDIA_VISUAL_USER_SELECTED,
    )
    Build.VERSION.SDK_INT >= 33 -> arrayOf(Manifest.permission.READ_MEDIA_IMAGES)
    else -> arrayOf(Manifest.permission.READ_EXTERNAL_STORAGE)
}

private fun hasImagePermission(context: Context): Boolean = when {
    Build.VERSION.SDK_INT >= 34 ->
        ContextCompat.checkSelfPermission(context, Manifest.permission.READ_MEDIA_IMAGES) == PackageManager.PERMISSION_GRANTED ||
            ContextCompat.checkSelfPermission(context, Manifest.permission.READ_MEDIA_VISUAL_USER_SELECTED) == PackageManager.PERMISSION_GRANTED
    Build.VERSION.SDK_INT >= 33 ->
        ContextCompat.checkSelfPermission(context, Manifest.permission.READ_MEDIA_IMAGES) == PackageManager.PERMISSION_GRANTED
    else ->
        ContextCompat.checkSelfPermission(context, Manifest.permission.READ_EXTERNAL_STORAGE) == PackageManager.PERMISSION_GRANTED
}

private suspend fun persistDocument(context: Context, snapshot: EditorDocument) {
    withContext(Dispatchers.IO) {
        val background = snapshot.backgroundImageUri?.let { value ->
            decodeImageForExport(context, Uri.parse(value), maxSide = 1200)
        }
        val thumbnail = renderDocumentThumbnail(snapshot, background, targetSize = 240)
        try {
            ProjectStore.save(context, snapshot, thumbnail)
        } finally {
            thumbnail.recycle()
            background?.recycle()
        }
    }
}

private enum class RootScreen { Home, Editor, Settings, About }

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        BuiltInTextEffects.registerAll()
        setContent { GlyphsmithApp() }
    }
}

@Composable
private fun GlyphsmithApp() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var screen by remember { mutableStateOf(RootScreen.Home) }
    var document by remember { mutableStateOf(EditorDocument()) }
    var hasAutosave by remember { mutableStateOf(false) }
    var autosaveThumbnailPath by remember { mutableStateOf<String?>(null) }
    var projects by remember { mutableStateOf(emptyList<ProjectSummary>()) }
    var recentImages by remember { mutableStateOf(emptyList<RecentMediaItem>()) }
    var photoPermission by remember { mutableStateOf(hasImagePermission(context)) }
    var darkMode by remember { mutableStateOf(context.getSharedPreferences("glyphsmith-settings", 0).getBoolean("dark_mode", true)) }
    var gridSnapping by remember { mutableStateOf(context.getSharedPreferences("glyphsmith-settings", 0).getBoolean("grid_snapping", false)) }
    var exportSnapshot by remember { mutableStateOf<EditorDocument?>(null) }

    suspend fun refreshHomeContent() {
        val canReadPhotos = hasImagePermission(context)
        photoPermission = canReadPhotos
        val result = withContext(Dispatchers.IO) {
            ProjectStore.listRecent(context) to if (canReadPhotos) RecentMediaRepository.load(context) else emptyList()
        }
        projects = result.first
        recentImages = result.second
        hasAutosave = withContext(Dispatchers.IO) { ProjectStore.hasAutosave(context) }
        autosaveThumbnailPath = withContext(Dispatchers.IO) { ProjectStore.autosaveThumbnailPath(context) }
    }

    LaunchedEffect(Unit) {
        val saved = withContext(Dispatchers.IO) { ProjectStore.loadAutosave(context) }
        if (saved != null) {
            document = saved
            hasAutosave = true
        }
    }

    LaunchedEffect(screen) {
        if (screen == RootScreen.Home) refreshHomeContent()
    }

    LaunchedEffect(screen, document) {
        if (screen == RootScreen.Editor) {
            delay(500)
            val snapshot = document
            persistDocument(context, snapshot)
            hasAutosave = true
            autosaveThumbnailPath = withContext(Dispatchers.IO) { ProjectStore.autosaveThumbnailPath(context) }
        }
    }

    val imagePicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri: Uri? ->
        if (uri != null) {
            runCatching {
                context.contentResolver.takePersistableUriPermission(uri, android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            document = document.copy(
                backgroundImageUri = uri.toString(),
                backgroundColor = android.graphics.Color.TRANSPARENT,
            )
            screen = RootScreen.Editor
        }
    }

    val photoPermissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) {
        scope.launch { refreshHomeContent() }
    }

    val exportPicker = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("image/png")) { uri: Uri? ->
        val snapshot = exportSnapshot
        if (uri != null && snapshot != null) {
            scope.launch {
                val result = withContext(Dispatchers.IO) {
                    runCatching {
                        val background = snapshot.backgroundImageUri?.let { value ->
                            decodeImageForExport(context, Uri.parse(value))
                        }
                        val bitmap = renderDocumentBitmap(snapshot, background)
                        try {
                            val written = context.contentResolver.openOutputStream(uri)?.use { output ->
                                bitmap.compress(Bitmap.CompressFormat.PNG, 100, output)
                            } ?: false
                            check(written) { "The PNG could not be written to the selected destination." }
                        } finally {
                            bitmap.recycle()
                            background?.recycle()
                        }
                    }
                }
                Toast.makeText(
                    context,
                    if (result.isSuccess) "PNG exported" else "Export failed: ${result.exceptionOrNull()?.message ?: "unknown error"}",
                    Toast.LENGTH_LONG,
                ).show()
            }
        }
        exportSnapshot = null
    }

    fun newDocument(color: Int = android.graphics.Color.TRANSPARENT) {
        document = EditorDocument(backgroundColor = color)
        screen = RootScreen.Editor
    }

    BackHandler(enabled = screen != RootScreen.Home) {
        if (screen == RootScreen.Editor) {
            val snapshot = document
            scope.launch {
                persistDocument(context, snapshot)
                hasAutosave = true
                refreshHomeContent()
            }
        }
        screen = when (screen) {
            RootScreen.Editor, RootScreen.Settings, RootScreen.About -> RootScreen.Home
            RootScreen.Home -> RootScreen.Home
        }
    }

    when (screen) {
        RootScreen.Home -> HomeScreen(
            hasAutosave = hasAutosave,
            autosaveThumbnailPath = autosaveThumbnailPath,
            projects = projects,
            recentImages = recentImages,
            hasPhotoPermission = photoPermission,
            darkMode = darkMode,
            onDarkModeChange = { enabled ->
                darkMode = enabled
                context.getSharedPreferences("glyphsmith-settings", 0).edit().putBoolean("dark_mode", enabled).apply()
            },
            onNewCanvas = { newDocument() },
            onOpenAutosave = {
                scope.launch {
                    val saved = withContext(Dispatchers.IO) { ProjectStore.loadAutosave(context) }
                    if (saved != null) document = saved
                    screen = RootScreen.Editor
                }
            },
            onOpenProject = { id ->
                scope.launch {
                    val saved = withContext(Dispatchers.IO) { ProjectStore.load(context, id) }
                    if (saved != null) {
                        document = saved
                        screen = RootScreen.Editor
                    } else {
                        Toast.makeText(context, "Project could not be opened.", Toast.LENGTH_SHORT).show()
                    }
                }
            },
            onBackground = { color -> newDocument(color) },
            onGradient = { start, end ->
                document = EditorDocument(gradientEnabled = true, gradientStart = start, gradientEnd = end)
                screen = RootScreen.Editor
            },
            onGallery = { imagePicker.launch(arrayOf("image/*")) },
            onRecentImageSelected = { uri ->
                document = EditorDocument(backgroundImageUri = uri.toString())
                screen = RootScreen.Editor
            },
            onRequestPhotoPermission = {
                if (photoPermission) {
                    scope.launch { refreshHomeContent() }
                } else {
                    photoPermissionLauncher.launch(imagePermissions())
                }
            },
            onSettings = { screen = RootScreen.Settings },
            onAbout = { screen = RootScreen.About },
            onStyle = { style ->
                document = EditorDocument(layers = listOf(style.copy(id = java.util.UUID.randomUUID().toString())))
                screen = RootScreen.Editor
            },
        )
        RootScreen.Editor -> EditorScreen(
            document = document,
            onDocumentChange = { document = it },
            onBack = {
                val snapshot = document
                scope.launch {
                    persistDocument(context, snapshot)
                    hasAutosave = true
                    refreshHomeContent()
                    screen = RootScreen.Home
                }
            },
            onPickImage = { imagePicker.launch(arrayOf("image/*")) },
            onExport = {
                exportSnapshot = document
                exportPicker.launch("${document.title.ifBlank { "Glyphsmith" }}.png")
            },
            snapToGrid = gridSnapping,
        )
        RootScreen.Settings -> SettingsScreen(
            gridSnapping = gridSnapping,
            onGridSnappingChange = { enabled ->
                gridSnapping = enabled
                context.getSharedPreferences("glyphsmith-settings", 0).edit().putBoolean("grid_snapping", enabled).apply()
            },
            onBack = { screen = RootScreen.Home },
            onAbout = { screen = RootScreen.About },
        )
        RootScreen.About -> AboutScreen(onBack = { screen = RootScreen.Settings })
    }
}
