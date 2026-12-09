package dev.banatext.app.editor

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.banatext.app.model.EditorDocument
import dev.banatext.app.model.TextLayer
import dev.banatext.app.ui.EditorArtwork
import dev.banatext.app.ui.components.Glyph
import dev.banatext.app.ui.components.GlyphIcon
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.util.UUID

private data class ToolSpec(val name: String, val glyph: Glyph)

private val editorTools = listOf(
    ToolSpec("Style", Glyph.STYLE), ToolSpec("Font", Glyph.FONT), ToolSpec("Format", Glyph.FORMAT),
    ToolSpec("Color", Glyph.COLOR), ToolSpec("Stroke", Glyph.STROKE), ToolSpec("Highlight", Glyph.HIGHLIGHT),
    ToolSpec("Background", Glyph.BACKGROUND), ToolSpec("Spacing", Glyph.SPACING), ToolSpec("Position", Glyph.POSITION),
    ToolSpec("3D Rotate", Glyph.ROTATE3D), ToolSpec("3D", Glyph.DEPTH3D), ToolSpec("Perspective", Glyph.PERSPECTIVE),
    ToolSpec("Bend", Glyph.BEND), ToolSpec("Shadow", Glyph.SHADOW), ToolSpec("Gradient", Glyph.GRADIENT),
    ToolSpec("Texture", Glyph.TEXTURE), ToolSpec("Opacity", Glyph.OPACITY), ToolSpec("Erase", Glyph.ERASE),
)

private val chrome = Color(0xFF121212)
private val base = Color(0xFF101010)
private val panelSurface = Color(0xFF3E3E3E)
private val ink = Color(0xFFF8F8F8)
private val secondary = Color(0xFFBDBDBD)
private val accent = Color(0xFF59C2FF)
private val swatches = listOf(
    0xFFFFFFFF.toInt(), 0xFF111111.toInt(), 0xFFE53935.toInt(), 0xFFE91E63.toInt(),
    0xFF9C27B0.toInt(), 0xFF673AB7.toInt(), 0xFF3F51B5.toInt(), 0xFF2196F3.toInt(),
    0xFF00BCD4.toInt(), 0xFF009688.toInt(), 0xFF4CAF50.toInt(), 0xFF8BC34A.toInt(),
    0xFFFFEB3B.toInt(), 0xFFFF9800.toInt(), 0xFF795548.toInt(),
)
private val gradients = listOf(
    0xFF202020.toInt() to 0xFFAAAAAA.toInt(), 0xFFEE5B75.toInt() to 0xFFFFD166.toInt(),
    0xFF2F80ED.toInt() to 0xFF56CCF2.toInt(), 0xFF11998E.toInt() to 0xFF38EF7D.toInt(),
    0xFF654EA3.toInt() to 0xFFEAAFC8.toInt(), 0xFF3A1C71.toInt() to 0xFFD76D77.toInt(),
    0xFF00B4DB.toInt() to 0xFF0083B0.toInt(), 0xFFFC466B.toInt() to 0xFF3F5EFB.toInt(),
    0xFFFF9966.toInt() to 0xFFFF5E62.toInt(), 0xFF7F00FF.toInt() to 0xFFE100FF.toInt(),
    0xFF36D1DC.toInt() to 0xFF5B86E5.toInt(), 0xFFDA22FF.toInt() to 0xFF9733EE.toInt(),
    0xFF00C9FF.toInt() to 0xFF92FE9D.toInt(), 0xFFF7971E.toInt() to 0xFFFFD200.toInt(),
    0xFF4568DC.toInt() to 0xFFB06AB3.toInt(), 0xFFFC4A1A.toInt() to 0xFFF7B733.toInt(),
)

private fun decodeImage(context: Context, uri: Uri, maxSide: Int = 4096): Bitmap? {
    val resolver = context.contentResolver
    val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
    resolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, bounds) }
    if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return null
    var sample = 1
    while (maxOf(bounds.outWidth, bounds.outHeight) / sample > maxSide) sample *= 2
    return resolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, BitmapFactory.Options().apply { inSampleSize = sample }) }
}

@Composable
fun EditorScreen(
    document: EditorDocument,
    onDocumentChange: (EditorDocument) -> Unit,
    onBack: () -> Unit,
    onPickImage: () -> Unit,
    onExport: () -> Unit,
    snapToGrid: Boolean,
    onPickFont: (String) -> Unit = {},
    onPickTexture: (String) -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    var selectedId by remember(document.id) { mutableStateOf(document.layers.lastOrNull()?.id) }
    var activeTool by remember(document.id) { mutableStateOf("Font") }
    var gridOn by remember { mutableStateOf(false) }
    var addStripExpanded by remember { mutableStateOf(false) }
    var editingText by remember { mutableStateOf(false) }
    var textDraft by remember { mutableStateOf("") }
    var fontTab by remember { mutableStateOf("Standard") }
    var fontQuery by remember { mutableStateOf("") }
    var backgroundTab by remember { mutableStateOf("Color") }
    var positionTab by remember { mutableStateOf("Move") }
    var fontSizeZoom by remember { mutableStateOf(356f) }
    var nudgeStep by remember { mutableStateOf(10f) }
    var eraseMode by remember { mutableStateOf(false) }
    var brushMode by remember { mutableStateOf("Eraser") }
    var brushSize by remember { mutableStateOf(50f) }
    var brushOpacity by remember { mutableStateOf(100f) }
    var brushHardness by remember { mutableStateOf(50f) }
    var showOriginal by remember { mutableStateOf(false) }
    var backgroundBitmap by remember(document.backgroundImageUri) { mutableStateOf<Bitmap?>(null) }
    var undoStack by remember(document.id) { mutableStateOf(listOf(document)) }
    var redoStack by remember(document.id) { mutableStateOf(emptyList<EditorDocument>()) }
    var dragOrigin by remember(document.id) { mutableStateOf<EditorDocument?>(null) }

    LaunchedEffect(document.backgroundImageUri) {
        backgroundBitmap = withContext(Dispatchers.IO) {
            runCatching { document.backgroundImageUri?.let { decodeImage(context, Uri.parse(it)) } }.getOrNull()
        }
    }

    val selected = document.layers.firstOrNull { it.id == selectedId }

    fun commit(next: EditorDocument, recordUndo: Boolean = true) {
        if (recordUndo && next != document) undoStack = (undoStack + document).takeLast(50)
        if (recordUndo) redoStack = emptyList()
        onDocumentChange(next.copy(updatedAt = System.currentTimeMillis()))
    }

    fun updateLayer(change: (TextLayer) -> TextLayer) {
        val id = selectedId ?: return
        commit(document.copy(layers = document.layers.map { if (it.id == id) change(it) else it }))
    }

    fun addText(text: String = "Your text", preset: TextLayer? = null) {
        val layer = (preset ?: TextLayer()).copy(id = UUID.randomUUID().toString(), text = text.ifBlank { "Your text" })
        commit(document.copy(layers = document.layers + layer))
        selectedId = layer.id
        activeTool = "Font"
        addStripExpanded = false
        textDraft = layer.text
    }

    fun applyTextEdit() {
        val id = selectedId
        if (id == null) addText(textDraft)
        else updateLayer { it.copy(text = textDraft) }
        editingText = false
    }

    fun undo() {
        if (undoStack.size > 1) {
            redoStack = redoStack + document
            val prev = undoStack.last()
            undoStack = undoStack.dropLast(1)
            onDocumentChange(prev)
            selectedId = prev.layers.lastOrNull()?.id
        }
    }

    fun redo() {
        val next = redoStack.lastOrNull() ?: return
        undoStack = (undoStack + document).takeLast(50)
        redoStack = redoStack.dropLast(1)
        onDocumentChange(next)
        selectedId = next.layers.lastOrNull()?.id
    }

    fun deleteSelected() {
        val id = selectedId ?: return
        commit(document.copy(layers = document.layers.filterNot { it.id == id }))
        selectedId = document.layers.firstOrNull { it.id != id }?.id
        activeTool = "Font"
    }

    fun duplicateSelected() {
        val layer = selected ?: return
        val copy = layer.copy(
            id = UUID.randomUUID().toString(),
            x = (layer.x + 0.035f).coerceAtMost(0.95f),
            y = (layer.y + 0.035f).coerceAtMost(0.95f),
        )
        commit(document.copy(layers = document.layers + copy))
        selectedId = copy.id
    }

    val isSelected = selected != null
    val isEraseWorkspace = eraseMode || (isSelected && activeTool == "Erase")
    val isPerspective = isSelected && activeTool == "Perspective"

    Column(modifier.fillMaxSize().background(chrome)) {
        if (isEraseWorkspace) {
            EraseTopBar(
                onCancel = { eraseMode = false; activeTool = "Font" },
                onUndo = ::undo,
                onRedo = ::redo,
                onApply = { eraseMode = false; activeTool = "Opacity" },
                undoEnabled = undoStack.size > 1,
                redoEnabled = redoStack.isNotEmpty(),
            )
        } else {
            EditorTopBar(
                gridOn = gridOn,
                canUndo = undoStack.size > 1,
                canRedo = redoStack.isNotEmpty(),
                onBack = onBack,
                onGrid = { gridOn = !gridOn },
                onUndo = ::undo,
                onAdd = { addStripExpanded = !addStripExpanded },
                onRedo = ::redo,
                onStyles = { activeTool = if (isSelected) "Style" else "Font" },
                onExport = onExport,
            )
        }

        Box(modifier = Modifier.weight(1f).fillMaxWidth().background(Color(0xFF505050)), contentAlignment = Alignment.Center) {
            EditorArtwork(
                document = document,
                selectedId = selectedId,
                showGrid = gridOn,
                backgroundBitmap = backgroundBitmap,
                showSelection = isSelected && !isEraseWorkspace,
                perspectiveSelection = isPerspective,
                onSelect = { id -> selectedId = id; if (id != null) activeTool = "Font" },
                onMove = { id, dx, dy ->
                    val moved = document.layers.map { layer ->
                        if (layer.id == id) {
                            var x = (layer.x + dx).coerceIn(0.02f, 0.98f)
                            var y = (layer.y + dy).coerceIn(0.02f, 0.98f)
                            if (snapToGrid || gridOn) {
                                x = (x * 8f).toInt() / 8f
                                y = (y * 8f).toInt() / 8f
                            }
                            layer.copy(x = x, y = y)
                        } else layer
                    }
                    commit(document.copy(layers = moved), recordUndo = false)
                },
                onMoveStart = { dragOrigin = document },
                onMoveEnd = {
                    dragOrigin?.let { origin ->
                        if (origin != document) {
                            undoStack = (undoStack + origin).takeLast(50)
                            redoStack = emptyList()
                        }
                    }
                    dragOrigin = null
                },
                onHandleAction = { action, id ->
                    selectedId = id
                    when (action) {
                        "delete" -> deleteSelected()
                        "edit" -> { textDraft = selected?.text.orEmpty(); editingText = true }
                        "copy" -> duplicateSelected()
                        "rotate" -> updateLayer { it.copy(rotation = it.rotation + 5f) }
                        "scale" -> updateLayer { it.copy(fontSize = (it.fontSize * 1.08f).coerceAtMost(420f)) }
                        "resize" -> updateLayer { it.copy(wrapWidth = (it.wrapWidth * 1.08f).coerceAtMost(1080f)) }
                    }
                },
                onErasePoints = { points ->
                    if (selectedId != null && points.isNotEmpty()) {
                        updateLayer {
                            it.copy(
                                eraseStrokes = it.eraseStrokes + dev.banatext.app.model.EraseStroke(
                                    points = points,
                                    width = brushSize,
                                    opacity = brushOpacity / 100f,
                                    hardness = brushHardness / 100f,
                                    mode = if (brushMode == "Eraser") "erase" else "restore",
                                ),
                            )
                        }
                    }
                },
                eraseMode = isEraseWorkspace,
                modifier = Modifier.fillMaxSize(),
            )
        }

        if (isEraseWorkspace) {
            ErasePanel(
                brushMode = brushMode,
                brushSize = brushSize,
                brushOpacity = brushOpacity,
                brushHardness = brushHardness,
                showOriginal = showOriginal,
                onModeChange = { brushMode = it },
                onSize = { brushSize = it },
                onOpacity = { brushOpacity = it },
                onHardness = { brushHardness = it },
                onOriginal = { showOriginal = !showOriginal },
            )
        } else if (!isSelected) {
            EmptyStatePanel(
                addExpanded = addStripExpanded,
                editing = editingText,
                text = textDraft,
                onTextChange = { textDraft = it },
                onAddText = { if (editingText) applyTextEdit() else { textDraft = ""; editingText = true; addStripExpanded = true } },
                onPhoto = onPickImage,
                onShape = { addText("●", TextLayer(fontSize = 260f)) },
                onSticker = { addText("★", TextLayer(fontSize = 220f)) },
                onStyle = { addText("Your text", TextLayer(gradientEnabled = true)) },
                onBackgroundAction = { action ->
                    when (action) {
                        "Replace" -> onPickImage()
                        "Square Fit" -> commit(document.copy(width = 1080, height = 1080))
                        "Flip/Rotate" -> commit(document.copy(backgroundImageUri = document.backgroundImageUri))
                        else -> { /* crop/effects/resize panels are implemented in later image tools */ }
                    }
                },
                onToggleAdd = { addStripExpanded = !addStripExpanded },
                onCancelText = { editingText = false },
                onSolidBackground = { color -> commit(document.copy(backgroundColor = color, gradientEnabled = false, backgroundImageUri = null)) },
                onGradientBackground = { a, b -> commit(document.copy(gradientEnabled = true, gradientStart = a, gradientEnd = b, backgroundImageUri = null)) },
            )
        } else {
            if (editingText) {
                InlineTextEditor(value = textDraft, onValueChange = { textDraft = it }, onApply = ::applyTextEdit, onCancel = { editingText = false })
            }
            ToolPanel(
                tool = activeTool,
                layer = selected!!,
                fontTab = fontTab,
                fontQuery = fontQuery,
                backgroundTab = backgroundTab,
                positionTab = positionTab,
                onFontTab = { fontTab = it },
                onFontQuery = { fontQuery = it },
                onBackgroundTab = { backgroundTab = it },
                onPositionTab = { positionTab = it },
                onChange = ::updateLayer,
                onEditText = { textDraft = selected.text; editingText = true },
                onImportFont = onPickFont,
                onPickTexture = onPickTexture,
                onErase = { eraseMode = true },
                onReset = { activeTool = "Font" },
            )
            ToolRail(
                activeTool = activeTool,
                onSelect = { tool -> activeTool = tool; if (tool == "Erase") eraseMode = true },
            )
        }
    }
}

@Composable
private fun EditorTopBar(
    gridOn: Boolean,
    canUndo: Boolean,
    canRedo: Boolean,
    onBack: () -> Unit,
    onGrid: () -> Unit,
    onUndo: () -> Unit,
    onAdd: () -> Unit,
    onRedo: () -> Unit,
    onStyles: () -> Unit,
    onExport: () -> Unit,
) {
    Row(
        Modifier.fillMaxWidth().height(44.dp).background(chrome),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        TopBarSlot(Glyph.BACK, "Back", onBack)
        TopBarSlot(Glyph.GRID, "Grid", onGrid, if (gridOn) accent else ink)
        TopBarSlot(Glyph.UNDO, "Undo", onUndo, if (canUndo) ink else secondary, canUndo)
        TopBarSlot(Glyph.ADD, "Add", onAdd)
        TopBarSlot(Glyph.REDO, "Redo", onRedo, if (canRedo) ink else secondary, canRedo)
        TopBarSlot(Glyph.STYLE_DIAMOND, "Style", onStyles)
        TopBarSlot(Glyph.EXPORT, "Export", onExport)
    }
}

@Composable
private fun EraseTopBar(
    onCancel: () -> Unit,
    onUndo: () -> Unit,
    onRedo: () -> Unit,
    onApply: () -> Unit,
    undoEnabled: Boolean,
    redoEnabled: Boolean,
) {
    Row(Modifier.fillMaxWidth().height(44.dp).background(chrome), verticalAlignment = Alignment.CenterVertically) {
        TopBarSlot(Glyph.BACK, "Cancel", onCancel)
        TopBarSlot(Glyph.UNDO, "Undo", onUndo, if (undoEnabled) ink else secondary, undoEnabled)
        TopBarSlot(Glyph.REDO, "Redo", onRedo, if (redoEnabled) ink else secondary, redoEnabled)
        TopBarSlot(Glyph.EXPORT, "Apply", onApply, accent)
    }
}

@Composable
private fun TopBarSlot(glyph: Glyph, label: String, onClick: () -> Unit, tint: Color = ink, enabled: Boolean = true) {
    Box(Modifier.width(51.dp).height(44.dp).clickable(enabled = enabled, onClick = onClick), contentAlignment = Alignment.Center) {
        GlyphIcon(glyph, 23.dp, tint, disabled = !enabled)
    }
}

@Composable
private fun ToolRail(activeTool: String, onSelect: (String) -> Unit) {
    val scroll = rememberScrollState()
    LaunchedEffect(activeTool) {
        val index = editorTools.indexOfFirst { it.name == activeTool }.coerceAtLeast(0)
        scroll.animateScrollTo((index * 36).coerceAtLeast(0))
    }
    Row(
        Modifier.fillMaxWidth().height(43.dp).background(base).horizontalScroll(scroll),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        editorTools.forEach { tool ->
            val activeToolItem = tool.name == activeTool
            Column(
                Modifier.width(36.dp).height(43.dp).clickable { onSelect(tool.name) },
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {
                GlyphIcon(tool.glyph, 21.dp, if (activeToolItem) accent else ink)
                Text(tool.name, color = if (activeToolItem) accent else secondary, fontSize = 8.sp, maxLines = 1, textAlign = TextAlign.Center)
            }
        }
    }
}

@Composable
private fun EmptyStatePanel(
    addExpanded: Boolean,
    editing: Boolean,
    text: String,
    onTextChange: (String) -> Unit,
    onAddText: () -> Unit,
    onPhoto: () -> Unit,
    onShape: () -> Unit,
    onSticker: () -> Unit,
    onStyle: () -> Unit,
    onBackgroundAction: (String) -> Unit,
    onToggleAdd: () -> Unit,
    onCancelText: () -> Unit,
    onSolidBackground: (Int) -> Unit,
    onGradientBackground: (Int, Int) -> Unit,
) {
    Column(Modifier.fillMaxWidth().background(chrome).padding(horizontal = 10.dp, vertical = 5.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            SectionTitle("Add Layer")
            Spacer(Modifier.weight(1f))
            Text("⌄", color = secondary, modifier = Modifier.clickable(onClick = onToggleAdd).padding(horizontal = 8.dp))
        }
        if (editing) {
            InlineTextEditor(value = text, onValueChange = onTextChange, onApply = onAddText, onCancel = onCancelText)
        } else {
            HorizontalButtons {
                ActionButton("Add Text", true, onAddText)
                ActionButton("Photo", false, onPhoto)
                ActionButton("Shape", false, onShape)
                ActionButton("Sticker", false, onSticker)
                ActionButton("Style", false, onStyle)
            }
        }
        if (addExpanded || !editing) {
            SectionTitle("Background")
            HorizontalButtons {
                listOf("Replace", "Effects", "Crop", "Resize", "Flip/Rotate", "Square Fit").forEach { action ->
                    ActionButton(action, false) { onBackgroundAction(action) }
                }
            }
            Text("Canvas colours", color = secondary, fontSize = 10.sp, modifier = Modifier.padding(top = 4.dp))
            Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.padding(end = 6.dp).size(29.dp).clip(CircleShape).background(Color(0xFF666666)).clickable { onSolidBackground(android.graphics.Color.TRANSPARENT) }, contentAlignment = Alignment.Center) {
                    Text("⊘", color = ink, fontSize = 15.sp)
                }
                listOf(0xFFFFFFFF.toInt(), 0xFF111111.toInt(), 0xFFE53935.toInt(), 0xFFE91E63.toInt(), 0xFF9C27B0.toInt(), 0xFF673AB7.toInt(), 0xFF2196F3.toInt(), 0xFF00BCD4.toInt(), 0xFF4CAF50.toInt()).forEach { argb ->
                    Box(Modifier.padding(end = 6.dp).size(29.dp).clip(CircleShape).background(Color(argb)).border(1.dp, Color(0xFF777777), CircleShape).clickable { onSolidBackground(argb) })
                }
            }
            Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), verticalAlignment = Alignment.CenterVertically) {
                gradients.forEach { (a, b) -> GradientTile(a, b) { onGradientBackground(a, b) } }
            }
        }
    }
}

@Composable
private fun ToolPanel(
    tool: String,
    layer: TextLayer,
    fontTab: String,
    fontQuery: String,
    backgroundTab: String,
    positionTab: String,
    onFontTab: (String) -> Unit,
    onFontQuery: (String) -> Unit,
    onBackgroundTab: (String) -> Unit,
    onPositionTab: (String) -> Unit,
    onChange: ((TextLayer) -> TextLayer) -> Unit,
    onEditText: () -> Unit,
    onImportFont: (String) -> Unit,
    onPickTexture: (String) -> Unit,
    onErase: () -> Unit,
    onReset: () -> Unit,
) {
    Column(Modifier.fillMaxWidth().background(panelSurface).heightIn(min = 88.dp, max = 155.dp).verticalScroll(rememberScrollState()).padding(horizontal = 9.dp, vertical = 5.dp)) {
        when (tool) {
            "Style" -> StylePanel(layer, onChange)
            "Font" -> FontPanel(layer, fontTab, fontQuery, onFontTab, onFontQuery, onChange, onEditText, onImportFont)
            "Format" -> FormatPanel(layer, onChange)
            "Color" -> ColorPanel(layer, onChange)
            "Stroke" -> StrokePanel(layer, onChange)
            "Highlight" -> HighlightPanel(layer, onChange)
            "Background" -> ObjectBackgroundPanel(layer, backgroundTab, onBackgroundTab, onChange)
            "Spacing" -> SpacingPanel(layer, onChange, onReset)
            "Position" -> PositionPanel(layer, positionTab, onPositionTab, onChange)
            "3D Rotate" -> Rotate3DPanel(layer, onChange, onReset)
            "3D" -> DepthPanel(layer, onChange)
            "Perspective" -> PerspectivePanel(layer, onChange, onReset)
            "Bend" -> BendPanel(layer, onChange, onReset)
            "Shadow" -> ShadowPanel(layer, onChange, onReset)
            "Gradient" -> GradientPanel(layer, onChange, onReset)
            "Texture" -> TexturePanel { onPickTexture(layer.id) }
            "Opacity" -> OpacityPanel(layer, onChange)
            "Erase" -> onErase()
        }
    }
}

@Composable
private fun StylePanel(layer: TextLayer, onChange: ((TextLayer) -> TextLayer) -> Unit) {
    HorizontalButtons {
        listOf(
            "Original" to { t: TextLayer -> t.copy(shadowOpacity = 0f, strokeWidth = 0f, gradientEnabled = false, depthEnabled = false) },
            "Shadow" to { t: TextLayer -> t.copy(shadowOpacity = 0.75f, shadowBlur = 25f) },
            "Stroke" to { t: TextLayer -> t.copy(strokeWidth = 10f) },
            "Gradient" to { t: TextLayer -> t.copy(gradientEnabled = true) },
            "3D" to { t: TextLayer -> t.copy(depthEnabled = true) },
        ).forEach { (name, edit) -> ActionButton(name, false) { onChange(edit) } }
    }
}

@Composable
private fun FontPanel(
    layer: TextLayer,
    tab: String,
    query: String,
    onTab: (String) -> Unit,
    onQuery: (String) -> Unit,
    onChange: ((TextLayer) -> TextLayer) -> Unit,
    onEditText: () -> Unit,
    onImportFont: (String) -> Unit,
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.weight(1f).clip(RoundedCornerShape(4.dp)).background(Color(0xFF171717)).clickable(onClick = onEditText).padding(horizontal = 10.dp, vertical = 6.dp)) {
            Text(layer.text.ifBlank { "Text" }, color = ink, fontSize = 12.sp, maxLines = 1)
        }
        TextButton(onClick = onEditText) { Text("EDIT", color = accent, fontSize = 9.sp) }
    }
    FormatBlock(layer, onChange)
    HorizontalButtons {
        listOf("Standard", "1800+", "My Fonts", "Favorites").forEach { choice -> TabPill(choice, tab == choice) { onTab(choice) } }
        ActionButton("?", false) { }
        ActionButton("+", false) { onImportFont(layer.id) }
        ActionButton("Aa", false) { }
        ActionButton("⌕", false) { }
    }
    var searchVisible by remember { mutableStateOf(false) }
    if (searchVisible) InlineTextEditor(query, onQuery, {}, { searchVisible = false })
    HorizontalButtons {
        val families = listOf("sans-serif", "serif", "monospace", "cursive", "sans-serif-condensed", "sans-serif-black")
            .filter { query.isBlank() || it.contains(query, ignoreCase = true) }
        families.forEach { family ->
            Box(Modifier.width(92.dp).height(42.dp).padding(end = 5.dp).clip(RoundedCornerShape(4.dp))
                .border(1.dp, Color(0xFF555555), RoundedCornerShape(4.dp))
                .clickable { onChange { it.copy(fontFamily = family) } }, contentAlignment = Alignment.Center) {
                Text(family.substringAfterLast('-').replaceFirstChar { it.uppercase() }, color = if (layer.fontFamily == family) accent else ink, fontSize = 12.sp, fontFamily = when (family) {
                    "serif" -> FontFamily.Serif
                    "monospace" -> FontFamily.Monospace
                    "cursive" -> FontFamily.Cursive
                    else -> FontFamily.SansSerif
                })
            }
        }
    }
}

@Composable
private fun FormatBlock(layer: TextLayer, onChange: ((TextLayer) -> TextLayer) -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
            HorizontalButtons {
                listOf("L" to "left", "C" to "center", "R" to "right").forEach { (label, align) ->
                    ActionButton(label, layer.alignment == align) { onChange { it.copy(alignment = align) } }
                }
            }
        }
        Column(Modifier.weight(1.7f)) {
            InlineStepper("Text Size", layer.fontSize) { value -> onChange { it.copy(fontSize = value) } }
            InlineStepper("Zoom", layer.zoom) { value -> onChange { it.copy(zoom = value) } }
            InlineStepper("Width", layer.wrapWidth) { value -> onChange { it.copy(wrapWidth = value) } }
        }
    }
    HorizontalButtons {
        ToggleKey("B", layer.bold) { onChange { it.copy(bold = !it.bold) } }
        ToggleKey("I", layer.italic) { onChange { it.copy(italic = !it.italic) } }
        ToggleKey("U", layer.underline) { onChange { it.copy(underline = !it.underline) } }
        ToggleKey("S", layer.strike) { onChange { it.copy(strike = !it.strike) } }
    }
}

@Composable
private fun FormatPanel(layer: TextLayer, onChange: ((TextLayer) -> TextLayer) -> Unit) {
    FormatBlock(layer, onChange)
}

@Composable
private fun ColorPanel(layer: TextLayer, onChange: ((TextLayer) -> TextLayer) -> Unit) {
    ValueSlider("Opacity", layer.opacity * 100f, 0f..100f, "%") { value -> onChange { it.copy(opacity = value / 100f) } }
    ColorSwatchRail(layer.color) { colour -> onChange { it.copy(color = colour) } }
}

@Composable
private fun StrokePanel(layer: TextLayer, onChange: ((TextLayer) -> TextLayer) -> Unit) {
    ValueSlider("Stroke width", if (layer.strokeWidth == 0f) 10f else layer.strokeWidth, 0f..40f, "") { value -> onChange { it.copy(strokeWidth = value) } }
    ColorSwatchRail(layer.strokeColor) { colour -> onChange { it.copy(strokeColor = colour) } }
}

@Composable
private fun HighlightPanel(layer: TextLayer, onChange: ((TextLayer) -> TextLayer) -> Unit) {
    ValueSlider("Opacity", if (layer.highlightEnabled) layer.highlightOpacity * 100f else 100f, 0f..100f, "%") { value -> onChange { it.copy(highlightEnabled = value > 0f, highlightOpacity = value / 100f) } }
    ColorSwatchRail(layer.highlightColor) { colour -> onChange { it.copy(highlightEnabled = true, highlightColor = colour) } }
}

@Composable
private fun ObjectBackgroundPanel(layer: TextLayer, tab: String, onTab: (String) -> Unit, onChange: ((TextLayer) -> TextLayer) -> Unit) {
    HorizontalButtons { listOf("Color", "Size", "Opacity").forEach { TabUnderline(it, tab == it) { onTab(it) } } }
    when (tab) {
        "Color" -> {
            ValueSlider("Round Corner", layer.backgroundRadius, 0f..100f, "%") { value -> onChange { it.copy(backgroundRadius = value) } }
            ColorSwatchRail(layer.backgroundColor.takeIf { it != android.graphics.Color.TRANSPARENT } ?: 0xFF202020.toInt()) { colour ->
                onChange { it.copy(backgroundColor = colour, backgroundOpacity = 1f) }
            }
        }
        "Size" -> ValueSlider("Padding", layer.backgroundPadding, 0f..100f, "") { value -> onChange { it.copy(backgroundPadding = value) } }
        "Opacity" -> ValueSlider("Opacity", layer.backgroundOpacity * 100f, 0f..100f, "%") { value -> onChange { it.copy(backgroundOpacity = value / 100f) } }
    }
}

@Composable
private fun SpacingPanel(layer: TextLayer, onChange: ((TextLayer) -> TextLayer) -> Unit, onReset: () -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text("↶", color = ink, modifier = Modifier.clickable(onClick = onReset).padding(end = 10.dp))
        Column(Modifier.weight(1f)) {
            InlineStepper("Letter spacing", layer.letterSpacing) { value -> onChange { it.copy(letterSpacing = value) } }
            InlineStepper("Line spacing", layer.lineSpacing) { value -> onChange { it.copy(lineSpacing = value) } }
        }
    }
}

@Composable
private fun PositionPanel(layer: TextLayer, tab: String, onTab: (String) -> Unit, onChange: ((TextLayer) -> TextLayer) -> Unit) {
    HorizontalButtons { listOf("Move", "Zoom", "Rotate", "Layer Order").forEach { TabUnderline(it, tab == it) { onTab(it) } } }
    when (tab) {
        "Move" -> {
            HorizontalButtons {
                listOf("↤" to 0.08f, "↔" to 0.5f, "↦" to 0.92f).forEach { (label, x) -> ActionButton(label, false) { onChange { it.copy(x = x) } } }
                listOf("↥" to 0.08f, "↕" to 0.5f, "↧" to 0.92f).forEach { (label, y) -> ActionButton(label, false) { onChange { it.copy(y = y) } } }
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                InlineStepper("Step", nudgeStep, "") { nudgeStep = it.coerceIn(1f, 100f) }
                Column {
                    Row {
                        ActionButton("←") { onChange { it.copy(x = (it.x - nudgeStep / 1080f).coerceAtLeast(0f)) } }
                        ActionButton("→") { onChange { it.copy(x = (it.x + nudgeStep / 1080f).coerceAtMost(1f)) } }
                    }
                    Row {
                        ActionButton("↑") { onChange { it.copy(y = (it.y - nudgeStep / 1080f).coerceAtLeast(0f)) } }
                        ActionButton("↓") { onChange { it.copy(y = (it.y + nudgeStep / 1080f).coerceAtMost(1f)) } }
                    }
                }
            }
        }
        "Zoom" -> ValueSlider("Zoom", layer.zoom, 1f..1000f, "") { value -> onChange { it.copy(zoom = value) } }
        "Rotate" -> ValueSlider("Rotate", layer.rotation, -180f..180f, "°") { value -> onChange { it.copy(rotation = value) } }
        else -> Text("Use layer order controls from the layer list.", color = secondary, fontSize = 11.sp)
    }
}

@Composable
private fun Rotate3DPanel(layer: TextLayer, onChange: ((TextLayer) -> TextLayer) -> Unit, onReset: () -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text("↶", color = ink, modifier = Modifier.clickable(onClick = onReset).padding(end = 10.dp))
        Column(Modifier.weight(1f)) {
            ValueSlider("Vertical", layer.verticalRotation, -80f..80f, "°") { value -> onChange { it.copy(verticalRotation = value) } }
            ValueSlider("Horizontal", layer.horizontalRotation, -80f..80f, "°") { value -> onChange { it.copy(horizontalRotation = value) } }
            ValueSlider("2D", layer.rotation, -180f..180f, "°") { value -> onChange { it.copy(rotation = value) } }
        }
    }
}

@Composable
private fun DepthPanel(layer: TextLayer, onChange: ((TextLayer) -> TextLayer) -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text("3D", color = ink, fontSize = 12.sp)
        Switch(checked = layer.depthEnabled, onCheckedChange = { on -> onChange { it.copy(depthEnabled = on) } })
    }
    ValueSlider("Depth", layer.depth, 0f..100f, "") { value -> onChange { it.copy(depth = value) } }
    ValueSlider("Darken", layer.darken, 0f..100f, "%") { value -> onChange { it.copy(darken = value) } }
    ColorSwatchRail(layer.depthColor) { color -> onChange { it.copy(depthColor = color) } }
}

@Composable
private fun PerspectivePanel(layer: TextLayer, onChange: ((TextLayer) -> TextLayer) -> Unit, onReset: () -> Unit) {
    HorizontalButtons {
        ActionButton("RESET", false, onReset)
        (0..3).forEach { preset ->
            ActionButton(listOf("▱", "⏢", "◩", "◪")[preset], layer.perspective == preset + 1) {
                onChange { it.copy(perspective = preset + 1, horizontalRotation = if (preset == 2) -28f else if (preset == 3) 28f else 0f, verticalRotation = if (preset == 0) -22f else if (preset == 1) 22f else 0f) }
            }
        }
    }
}

@Composable
private fun BendPanel(layer: TextLayer, onChange: ((TextLayer) -> TextLayer) -> Unit, onReset: () -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        ActionButton("RESET", false, onReset)
        ValueSlider("Bend", layer.bend, -100f..100f, "") { value -> onChange { it.copy(bend = value) } }
    }
}

@Composable
private fun ShadowPanel(layer: TextLayer, onChange: ((TextLayer) -> TextLayer) -> Unit, onReset: () -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text("↶", color = ink, modifier = Modifier.clickable(onClick = onReset).padding(end = 7.dp))
        Column(Modifier.weight(1f)) {
            ValueSlider("Opacity", layer.shadowOpacity * 100f, 0f..100f, "%") { value -> onChange { it.copy(shadowOpacity = value / 100f) } }
            ValueSlider("Blur", layer.shadowBlur, 0f..100f, "") { value -> onChange { it.copy(shadowBlur = value) } }
        }
        Column {
            Row { ActionButton("↑") { onChange { it.copy(shadowY = it.shadowY - 4f) } }; ActionButton("↓") { onChange { it.copy(shadowY = it.shadowY + 4f) } } }
            Row { ActionButton("←") { onChange { it.copy(shadowX = it.shadowX - 4f) } }; ActionButton("→") { onChange { it.copy(shadowX = it.shadowX + 4f) } } }
        }
    }
    ColorSwatchRail(layer.shadowColor) { colour -> onChange { it.copy(shadowColor = colour) } }
}

@Composable
private fun GradientPanel(layer: TextLayer, onChange: ((TextLayer) -> TextLayer) -> Unit, onReset: () -> Unit) {
    HorizontalButtons {
        gradients.forEach { (a, b) -> GradientTile(a, b) { onChange { it.copy(gradientEnabled = true, gradientStart = a, gradientEnd = b) } } }
    }
    ValueSlider("Angle", layer.gradientAngle, 0f..360f, "°") { value -> onChange { it.copy(gradientEnabled = true, gradientAngle = value) } }
    HorizontalButtons {
        listOf("↑", "→", "↓", "←").forEachIndexed { index, label ->
            ActionButton(label, false) { onChange { it.copy(gradientEnabled = true, gradientAngle = index * 90f) } }
        }
        ToggleKey("◉", layer.gradientEnabled) { onChange { it.copy(gradientEnabled = !it.gradientEnabled) } }
        ActionButton("Start") {}
        ActionButton("End") {}
    }
}

@Composable
private fun TexturePanel(onSelectImage: () -> Unit) {
    Box(Modifier.fillMaxWidth().padding(vertical = 9.dp), contentAlignment = Alignment.Center) {
        ActionButton("SELECT IMAGE", true, onSelectImage)
    }
}

@Composable
private fun OpacityPanel(layer: TextLayer, onChange: ((TextLayer) -> TextLayer) -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Checkbox(checked = layer.blendEnabled, onCheckedChange = { enabled -> onChange { it.copy(blendEnabled = enabled) } })
        Text("Blend", color = ink, fontSize = 11.sp)
    }
    ValueSlider("Opacity", layer.opacity * 100f, 0f..100f, "%") { value -> onChange { it.copy(opacity = value / 100f) } }
}

@Composable
private fun ErasePanel(
    brushMode: String,
    brushSize: Float,
    brushOpacity: Float,
    brushHardness: Float,
    showOriginal: Boolean,
    onModeChange: (String) -> Unit,
    onSize: (Float) -> Unit,
    onOpacity: (Float) -> Unit,
    onHardness: (Float) -> Unit,
    onOriginal: () -> Unit,
) {
    Column(Modifier.fillMaxWidth().background(panelSurface).padding(horizontal = 10.dp, vertical = 7.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            ActionButton(if (showOriginal) "◉" else "◯", showOriginal, onOriginal)
            Column(Modifier.weight(1f)) {
                ValueSlider("Size", brushSize, 1f..300f, "") { onSize(it) }
                ValueSlider("Opacity", brushOpacity, 0f..100f, "") { onOpacity(it) }
                ValueSlider("Hardness", brushHardness, 0f..100f, "") { onHardness(it) }
            }
        }
        HorizontalButtons {
            ActionButton("Brush", brushMode == "Brush") { onModeChange("Brush") }
            ActionButton("Eraser", brushMode == "Eraser") { onModeChange("Eraser") }
        }
    }
}

@Composable
private fun InlineTextEditor(value: String, onValueChange: (String) -> Unit, onApply: () -> Unit, onCancel: () -> Unit) {
    Row(Modifier.fillMaxWidth().background(Color(0xFF1E1E1E)).padding(5.dp), verticalAlignment = Alignment.CenterVertically) {
        BasicTextField(
            value = value,
            onValueChange = onValueChange,
            modifier = Modifier.weight(1f).background(Color(0xFF2A2A2A), RoundedCornerShape(4.dp)).padding(8.dp),
            textStyle = androidx.compose.ui.text.TextStyle(color = ink, fontSize = 14.sp),
            decorationBox = { inner -> if (value.isEmpty()) Text("Type your text", color = secondary, fontSize = 14.sp); inner() },
        )
        TextButton(onClick = onCancel) { Text("×", color = secondary) }
        TextButton(onClick = onApply) { Text("✓", color = accent) }
    }
}

@Composable
private fun InlineStepper(label: String, value: Float, unit: String = "", onChange: (Float) -> Unit) {
    Row(Modifier.fillMaxWidth().height(30.dp), verticalAlignment = Alignment.CenterVertically) {
        Text("$label  ${value.toInt()}${unit}", color = ink, fontSize = 11.sp, modifier = Modifier.weight(1f))
        ActionButton("−") { onChange(value - 1f) }
        ActionButton("+") { onChange(value + 1f) }
    }
}

@Composable
private fun ValueSlider(label: String, value: Float, range: ClosedFloatingPointRange<Float>, unit: String, onChange: (Float) -> Unit) {
    Row(Modifier.fillMaxWidth().height(33.dp), verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.width(110.dp)) {
            Text(label, color = ink, fontSize = 10.sp)
            Text("$value$unit", color = secondary, fontSize = 9.sp)
        }
        Slider(value = value.coerceIn(range.start, range.endInclusive), onValueChange = onChange, valueRange = range, modifier = Modifier.weight(1f))
        ActionButton("−") { onChange((value - 1f).coerceIn(range.start, range.endInclusive)) }
        ActionButton("+") { onChange((value + 1f).coerceIn(range.start, range.endInclusive)) }
    }
}

@Composable
private fun ColorSwatchRail(selected: Int, onPick: (Int) -> Unit) {
    HorizontalButtons {
        ActionButton("⊘", selected == android.graphics.Color.TRANSPARENT) { onPick(android.graphics.Color.TRANSPARENT) }
        ActionButton("◉", false) {}
        ActionButton("◌", false) {}
        swatches.forEach { color ->
            Box(Modifier.padding(end = 5.dp).size(22.dp).clip(CircleShape).background(Color(color))
                .border(if (selected == color) 2.dp else 1.dp, if (selected == color) accent else Color(0xFF7A7A7A), CircleShape)
                .clickable { onPick(color) })
        }
    }
}

@Composable
private fun HorizontalButtons(content: @Composable androidx.compose.foundation.layout.RowScope.() -> Unit) {
    Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(vertical = 3.dp), verticalAlignment = Alignment.CenterVertically, content = content)
}

@Composable
private fun SectionTitle(title: String) {
    Text(title, color = ink, fontSize = 12.sp, fontWeight = FontWeight.Bold)
}

@Composable
private fun ActionButton(label: String, selected: Boolean = false, onClick: () -> Unit) {
    Box(
        Modifier.padding(end = 5.dp).height(29.dp).clip(RoundedCornerShape(5.dp))
            .background(if (selected) Color(0xFF254A63) else Color(0xFF242424))
            .border(1.dp, if (selected) accent else Color(0xFF555555), RoundedCornerShape(5.dp))
            .clickable(onClick = onClick).padding(horizontal = 9.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(label, color = if (selected) accent else ink, fontSize = 10.sp)
    }
}

@Composable
private fun TabPill(label: String, selected: Boolean, onClick: () -> Unit) {
    ActionButton(label, selected, onClick)
}

@Composable
private fun TabUnderline(label: String, selected: Boolean, onClick: () -> Unit) {
    Column(Modifier.clickable(onClick = onClick).padding(horizontal = 8.dp, vertical = 4.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Text(label, color = if (selected) accent else ink, fontSize = 10.sp)
        Spacer(Modifier.height(2.dp))
        Spacer(Modifier.width(34.dp).height(if (selected) 2.dp else 1.dp).background(if (selected) accent else Color.Transparent))
    }
}

@Composable
private fun ToggleKey(label: String, selected: Boolean, onClick: () -> Unit) {
    ActionButton(label, selected, onClick)
}

@Composable
private fun GradientTile(start: Int, end: Int, onClick: () -> Unit) {
    Box(Modifier.padding(end = 6.dp).size(width = 38.dp, height = 24.dp).clip(RoundedCornerShape(4.dp))
        .background(androidx.compose.ui.graphics.Brush.linearGradient(listOf(Color(start), Color(end))))
        .clickable(onClick = onClick))
}
