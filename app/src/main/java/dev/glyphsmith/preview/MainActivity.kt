package dev.glyphsmith.preview

import android.graphics.BitmapFactory
import android.net.Uri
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
import dev.glyphsmith.preview.data.ProjectStore
import dev.glyphsmith.preview.editor.EditorScreen
import dev.glyphsmith.preview.home.AboutScreen
import dev.glyphsmith.preview.home.HomeScreen
import dev.glyphsmith.preview.home.SettingsScreen
import dev.glyphsmith.preview.model.EditorDocument
import dev.glyphsmith.preview.model.TextLayer
import dev.glyphsmith.preview.ui.renderDocumentBitmap
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private enum class RootScreen { Home, Editor, Settings, About }

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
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
    var exportSnapshot by remember { mutableStateOf<EditorDocument?>(null) }

    LaunchedEffect(Unit) {
        val saved = withContext(Dispatchers.IO) { ProjectStore.loadAutosave(context) }
        if (saved != null) {
            document = saved
            hasAutosave = true
        }
    }

    LaunchedEffect(screen, document) {
        if (screen == RootScreen.Editor) {
            delay(400)
            val snapshot = document
            withContext(Dispatchers.IO) { ProjectStore.save(context, snapshot) }
            hasAutosave = true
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

    val exportPicker = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("image/png")) { uri: Uri? ->
        val snapshot = exportSnapshot
        if (uri != null && snapshot != null) {
            scope.launch {
                val result = withContext(Dispatchers.IO) {
                    runCatching {
                        val background = snapshot.backgroundImageUri?.let { value ->
                            context.contentResolver.openInputStream(Uri.parse(value))?.use { stream -> BitmapFactory.decodeStream(stream) }
                        }
                        val bitmap = renderDocumentBitmap(snapshot, background)
                        context.contentResolver.openOutputStream(uri)?.use { output ->
                            bitmap.compress(android.graphics.Bitmap.CompressFormat.PNG, 100, output)
                        } ?: error("The selected destination could not be opened.")
                        bitmap.recycle()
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
        screen = when (screen) {
            RootScreen.Editor, RootScreen.Settings, RootScreen.About -> RootScreen.Home
            RootScreen.Home -> RootScreen.Home
        }
    }

    when (screen) {
        RootScreen.Home -> HomeScreen(
            hasAutosave = hasAutosave,
            onNewCanvas = { newDocument() },
            onOpenAutosave = {
                scope.launch {
                    val saved = withContext(Dispatchers.IO) { ProjectStore.loadAutosave(context) }
                    if (saved != null) document = saved
                    screen = RootScreen.Editor
                }
            },
            onBackground = { color -> newDocument(color) },
            onGradient = { start, end ->
                document = EditorDocument(gradientEnabled = true, gradientStart = start, gradientEnd = end)
                screen = RootScreen.Editor
            },
            onGallery = { imagePicker.launch(arrayOf("image/*")) },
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
            onBack = { screen = RootScreen.Home },
            onPickImage = { imagePicker.launch(arrayOf("image/*")) },
            onExport = {
                exportSnapshot = document
                exportPicker.launch("${document.title.ifBlank { "Glyphsmith" }}.png")
            },
        )
        RootScreen.Settings -> SettingsScreen(
            onBack = { screen = RootScreen.Home },
            onAbout = { screen = RootScreen.About },
        )
        RootScreen.About -> AboutScreen(onBack = { screen = RootScreen.Settings })
    }
}
