package dev.banatext.app

import android.Manifest
import android.content.Context
import android.content.ContentValues
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.os.Bundle
import android.provider.MediaStore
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
import dev.banatext.app.data.ProjectStore
import dev.banatext.app.data.ProjectSummary
import dev.banatext.app.data.RecentMediaItem
import dev.banatext.app.data.RecentMediaRepository
import dev.banatext.app.data.SavedImageRepository
import dev.banatext.app.editor.EditorScreen
import dev.banatext.app.effects.BuiltInTextEffects
import dev.banatext.app.home.AboutScreen
import dev.banatext.app.home.HomeScreen
import dev.banatext.app.home.SettingsScreen
import dev.banatext.app.model.EditorDocument
import dev.banatext.app.model.TextLayer
import dev.banatext.app.ui.renderDocumentBitmap
import dev.banatext.app.ui.renderDocumentThumbnail
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.util.UUID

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

private fun importPrivateAsset(context: Context, uri: Uri, folderName: String, fallbackExtension: String): String {
    val name = runCatching {
        context.contentResolver.query(uri, arrayOf(android.provider.OpenableColumns.DISPLAY_NAME), null, null, null)?.use { cursor ->
            if (cursor.moveToFirst()) cursor.getString(0) else null
        }
    }.getOrNull()
    val extension = name?.substringAfterLast('.', "")?.lowercase()?.takeIf { it.matches(Regex("[a-z0-9]{2,5}")) }
        ?: fallbackExtension
    val folder = File(context.filesDir, folderName).apply { mkdirs() }
    val target = File(folder, "${UUID.randomUUID()}.$extension")
    context.contentResolver.openInputStream(uri)?.use { input ->
        target.outputStream().use { output -> input.copyTo(output) }
    } ?: error("The selected file could not be read.")
    return target.absolutePath
}

private fun saveToBanaTextGallery(context: Context, bitmap: Bitmap, title: String): Uri? {
    if (Build.VERSION.SDK_INT < 29) return null
    val resolver = context.contentResolver
    val displayName = "${title.ifBlank { "BanaText" }.replace(Regex("[^A-Za-z0-9_-]"), "_")}_${System.currentTimeMillis()}.png"
    val values = ContentValues().apply {
        put(MediaStore.Images.Media.DISPLAY_NAME, displayName)
        put(MediaStore.Images.Media.MIME_TYPE, "image/png")
        put(MediaStore.Images.Media.RELATIVE_PATH, "${Environment.DIRECTORY_PICTURES}/BanaText/")
        put(MediaStore.Images.Media.IS_PENDING, 1)
    }
    val uri = resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values)
        ?: error("Could not create the BanaText Saved Images entry.")
    try {
        val written = resolver.openOutputStream(uri)?.use { output ->
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, output)
        } ?: false
        check(written) { "Could not write the BanaText Saved Images entry." }
        resolver.update(uri, ContentValues().apply { put(MediaStore.Images.Media.IS_PENDING, 0) }, null, null)
        return uri
    } catch (error: Throwable) {
        resolver.delete(uri, null, null)
        throw error
    }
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
        setContent { BanaTextApp() }
    }
}

@Composable
private fun BanaTextApp() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var screen by remember { mutableStateOf(RootScreen.Home) }
    var document by remember { mutableStateOf(EditorDocument()) }
    var hasAutosave by remember { mutableStateOf(false) }
    var autosaveThumbnailPath by remember { mutableStateOf<String?>(null) }
    var projects by remember { mutableStateOf(emptyList<ProjectSummary>()) }
    var recentImages by remember { mutableStateOf(emptyList<RecentMediaItem>()) }
    var savedImages by remember { mutableStateOf(emptyList<RecentMediaItem>()) }
    var pendingFontLayerId by remember { mutableStateOf<String?>(null) }
    var pendingTextureLayerId by remember { mutableStateOf<String?>(null) }
    var photoPermission by remember { mutableStateOf(hasImagePermission(context)) }
    var darkMode by remember { mutableStateOf(context.getSharedPreferences("banatext-settings", 0).getBoolean("dark_mode", true)) }
    var gridSnapping by remember { mutableStateOf(context.getSharedPreferences("banatext-settings", 0).getBoolean("grid_snapping", false)) }
    var exportSnapshot by remember { mutableStateOf<EditorDocument?>(null) }

    suspend fun refreshHomeContent() {
        val canReadPhotos = hasImagePermission(context)
        photoPermission = canReadPhotos
        val result = withContext(Dispatchers.IO) {
            Triple(
                ProjectStore.listRecent(context),
                if (canReadPhotos) RecentMediaRepository.load(context) else emptyList(),
                SavedImageRepository.load(context),
            )
        }
        projects = result.first
        recentImages = result.second
        savedImages = result.third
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

    val fontPicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri: Uri? ->
        val targetId = pendingFontLayerId
        if (uri != null && targetId != null) {
            runCatching { context.contentResolver.takePersistableUriPermission(uri, android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION) }
            runCatching { importPrivateAsset(context, uri, "fonts", "ttf") }
                .onSuccess { path ->
                    document = document.copy(layers = document.layers.map { if (it.id == targetId) it.copy(fontPath = path) else it })
                    Toast.makeText(context, "Font imported into BanaText", Toast.LENGTH_SHORT).show()
                }
                .onFailure { error -> Toast.makeText(context, "Font import failed: ${error.message}", Toast.LENGTH_LONG).show() }
        }
        pendingFontLayerId = null
    }

    val texturePicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri: Uri? ->
        val targetId = pendingTextureLayerId
        if (uri != null && targetId != null) {
            runCatching { context.contentResolver.takePersistableUriPermission(uri, android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION) }
            runCatching { importPrivateAsset(context, uri, "textures", "png") }
                .onSuccess { path ->
                    document = document.copy(layers = document.layers.map { if (it.id == targetId) it.copy(textureUri = path) else it })
                    Toast.makeText(context, "Text texture applied", Toast.LENGTH_SHORT).show()
                }
                .onFailure { error -> Toast.makeText(context, "Texture import failed: ${error.message}", Toast.LENGTH_LONG).show() }
        }
        pendingTextureLayerId = null
    }

    val photoPermissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) {
        scope.launch { refreshHomeContent() }
    }

    val projectExportPicker = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/json")) { uri: Uri? ->
        if (uri != null) {
            scope.launch {
                val result = runCatching {
                    context.contentResolver.openOutputStream(uri)?.use { output ->
                        output.write(document.toJson().toByteArray(Charsets.UTF_8))
                    } ?: error("Could not open the selected BanaText project destination.")
                }
                Toast.makeText(context, if (result.isSuccess) "BanaText project exported" else "Project export failed", Toast.LENGTH_LONG).show()
            }
        }
    }

    val projectImportPicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri: Uri? ->
        if (uri != null) {
            scope.launch {
                val imported = withContext(Dispatchers.IO) {
                    runCatching {
                        context.contentResolver.openInputStream(uri)?.bufferedReader()?.use { EditorDocument.fromJson(it.readText()) }
                            ?: error("Could not read the selected project file.")
                    }
                }
                imported.onSuccess {
                    document = it
                    screen = RootScreen.Editor
                }.onFailure {
                    Toast.makeText(context, "Project import failed: ${it.message}", Toast.LENGTH_LONG).show()
                }
            }
        }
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
                            saveToBanaTextGallery(context, bitmap, snapshot.title)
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
                refreshHomeContent()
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
            savedImages = savedImages,
            hasPhotoPermission = photoPermission,
            darkMode = darkMode,
            onDarkModeChange = { enabled ->
                darkMode = enabled
                context.getSharedPreferences("banatext-settings", 0).edit().putBoolean("dark_mode", enabled).apply()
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
            onSavedImageSelected = { uri ->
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
                exportPicker.launch("${document.title.ifBlank { "BanaText" }}.png")
            },
            snapToGrid = gridSnapping,
            onPickFont = { layerId ->
                pendingFontLayerId = layerId
                fontPicker.launch(arrayOf("font/ttf", "font/otf", "application/octet-stream"))
            },
            onPickTexture = { layerId ->
                pendingTextureLayerId = layerId
                texturePicker.launch(arrayOf("image/*"))
            },
        )
        RootScreen.Settings -> SettingsScreen(
            onBack = { screen = RootScreen.Home },
            onExport = { projectExportPicker.launch("BanaText_Project.json") },
            onImport = { projectImportPicker.launch(arrayOf("application/json", "application/octet-stream")) },
            onAbout = { screen = RootScreen.About },
            onReport = { Toast.makeText(context, "Support contact will be added in a later release.", Toast.LENGTH_SHORT).show() },
            onTutorials = { Toast.makeText(context, "Tutorials will be added in a later release.", Toast.LENGTH_SHORT).show() },
        )
        RootScreen.About -> AboutScreen(onBack = { screen = RootScreen.Settings })
    }
}
