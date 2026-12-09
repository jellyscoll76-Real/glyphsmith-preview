package dev.glyphsmith.preview.editor

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.glyphsmith.preview.model.EditorDocument
import dev.glyphsmith.preview.model.TextLayer
import dev.glyphsmith.preview.ui.EditorArtwork
import dev.glyphsmith.preview.ui.components.EditorMetrics
import dev.glyphsmith.preview.ui.components.Glyph
import dev.glyphsmith.preview.ui.components.GlyphIcon
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.UUID

private fun decodeBackgroundBitmap(context: android.content.Context, uri: Uri): Bitmap? {
    val resolver = context.contentResolver
    val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
    resolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, bounds) }
    if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return null
    val largest = maxOf(bounds.outWidth, bounds.outHeight)
    var sample = 1
    while (largest / sample > 4096) sample *= 2
    val options = BitmapFactory.Options().apply { inSampleSize = sample }
    return resolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, options) }
}

private data class ToolSpec(val label: String, val glyph: Glyph)

private val tools = listOf(
    ToolSpec("Style", Glyph.STYLE), ToolSpec("Font", Glyph.FONT), ToolSpec("Format", Glyph.FORMAT),
    ToolSpec("Color", Glyph.COLOR), ToolSpec("Stroke", Glyph.STROKE), ToolSpec("Highlight", Glyph.HIGHLIGHT),
    ToolSpec("Background", Glyph.BACKGROUND), ToolSpec("Spacing", Glyph.SPACING),
    ToolSpec("Position", Glyph.POSITION), ToolSpec("3D Rotate", Glyph.ROTATE3D),
    ToolSpec("3D", Glyph.DEPTH3D), ToolSpec("Perspective", Glyph.PERSPECTIVE),
    ToolSpec("Bend", Glyph.BEND), ToolSpec("Shadow", Glyph.SHADOW),
    ToolSpec("Gradient", Glyph.GRADIENT), ToolSpec("Texture", Glyph.TEXTURE),
    ToolSpec("Opacity", Glyph.OPACITY), ToolSpec("Erase", Glyph.ERASE),
)

private val ink = Color(0xFFF0F0F0)
private val muted = Color(0xFFB8B8B8)
private val chrome = Color(0xFF121212)
private val panel = Color(0xFF3E3E3E)
private val elevated = Color(0xFF242424)
private val active = Color(0xFF59C2FF)
private val swatches = listOf(
    0xFFFFFFFF.toInt(), 0xFF111111.toInt(), 0xFFE53935.toInt(), 0xFFFF4081.toInt(),
    0xFF9C27B0.toInt(), 0xFF673AB7.toInt(), 0xFF3F51B5.toInt(), 0xFF2196F3.toInt(),
    0xFF00BCD4.toInt(), 0xFF009688.toInt(), 0xFF4CAF50.toInt(), 0xFFFFEB3B.toInt(),
    0xFFFF9800.toInt(), 0xFF795548.toInt(),
)

@Composable
fun EditorScreen(
    document: EditorDocument,
    onDocumentChange: (EditorDocument) -> Unit,
    onBack: () -> Unit,
    onPickImage: () -> Unit,
    onExport: () -> Unit,
    snapToGrid: Boolean,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    var selectedId by remember(document.id) { mutableStateOf(document.layers.lastOrNull()?.id) }
    var activeTool by remember { mutableStateOf("Font") }
    var gridOn by remember { mutableStateOf(false) }
    var showAddMenu by remember { mutableStateOf(false) }
    var showTextDialog by remember { mutableStateOf(false) }
    var draftText by remember { mutableStateOf("") }
    var editingId by remember { mutableStateOf<String?>(null) }
    var undoStack by remember(document.id) { mutableStateOf(listOf(document)) }
    var redoStack by remember(document.id) { mutableStateOf(emptyList<EditorDocument>()) }
    var dragStartDocument by remember(document.id) { mutableStateOf<EditorDocument?>(null) }
    var backgroundBitmap by remember(document.backgroundImageUri) { mutableStateOf<Bitmap?>(null) }

    LaunchedEffect(document.backgroundImageUri) {
        backgroundBitmap = withContext(Dispatchers.IO) {
            runCatching {
                document.backgroundImageUri?.let { value -> decodeBackgroundBitmap(context, Uri.parse(value)) }
            }.getOrNull()
        }
    }

    fun commit(next: EditorDocument) {
        undoStack = (undoStack + document).takeLast(40)
        redoStack = emptyList()
        onDocumentChange(next.copy(updatedAt = System.currentTimeMillis()))
    }

    fun updateSelected(change: (TextLayer) -> TextLayer) {
        val id = selectedId ?: return
        commit(document.copy(layers = document.layers.map { if (it.id == id) change(it) else it }))
    }

    fun addText(text: String, style: TextLayer? = null) {
        val layer = (style ?: TextLayer()).copy(
            id = UUID.randomUUID().toString(),
            text = text.ifBlank { "Your text" },
            x = 0.5f,
            y = 0.5f,
        )
        commit(document.copy(layers = document.layers + layer))
        selectedId = layer.id
        activeTool = "Font"
    }

    fun openEditor(layer: TextLayer?) {
        editingId = layer?.id
        draftText = layer?.text ?: ""
        showTextDialog = true
    }

    val selected = document.layers.firstOrNull { it.id == selectedId }

    Column(modifier = modifier.fillMaxSize().background(chrome)) {
        Row(
            modifier = Modifier.fillMaxWidth().height(44.dp).background(chrome),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            TopSlot(Glyph.BACK, "Back") { onBack() }
            TopSlot(Glyph.GRID, "Grid", if (gridOn) active else ink) { gridOn = !gridOn }
            TopSlot(Glyph.UNDO, "Undo", if (undoStack.size > 1) ink else muted, undoStack.size > 1) {
                if (undoStack.size > 1) {
                    redoStack = redoStack + document
                    val previous = undoStack.last()
                    undoStack = undoStack.dropLast(1)
                    onDocumentChange(previous)
                    selectedId = previous.layers.lastOrNull()?.id
                }
            }
            TopSlot(Glyph.ADD, "Add layer") { showAddMenu = true }
            TopSlot(Glyph.REDO, "Redo", if (redoStack.isNotEmpty()) ink else muted, redoStack.isNotEmpty()) {
                redoStack.lastOrNull()?.let { next ->
                    undoStack = (undoStack + document).takeLast(40)
                    redoStack = redoStack.dropLast(1)
                    onDocumentChange(next)
                    selectedId = next.layers.lastOrNull()?.id
                }
            }
            TopSlot(Glyph.STYLE_DIAMOND, "Styles") {
                selected?.let { layer -> updateSelected { it.copy(gradientEnabled = !it.gradientEnabled) } }
            }
            TopSlot(Glyph.EXPORT, "Export") { onExport() }
        }

        BoxWithConstraints(
            modifier = Modifier.fillMaxWidth().weight(1f).background(Color(EditorMetrics.letterboxDark)),
            contentAlignment = Alignment.Center,
        ) {
            val side = minOf(maxWidth, maxHeight)
            EditorArtwork(
                document = document,
                selectedId = selectedId,
                showGrid = gridOn,
                backgroundBitmap = backgroundBitmap,
                onSelect = { selectedId = it },
                onMove = { id, dx, dy ->
                    val moved = document.layers.map { layer ->
                        if (layer.id == id) {
                            var x = (layer.x + dx).coerceIn(0.04f, 0.96f)
                            var y = (layer.y + dy).coerceIn(0.04f, 0.96f)
                            if (snapToGrid) {
                                x = (x * 8f).toInt() / 8f
                                y = (y * 8f).toInt() / 8f
                            }
                            layer.copy(x = x, y = y)
                        } else layer
                    }
                    onDocumentChange(document.copy(layers = moved))
                },
                onMoveStart = { dragStartDocument = document },
                onMoveEnd = {
                    dragStartDocument?.let { origin ->
                        if (origin != document) {
                            undoStack = (undoStack + origin).takeLast(40)
                            redoStack = emptyList()
                        }
                    }
                    dragStartDocument = null
                },
                modifier = Modifier.size(side),
            )
        }

        if (selected == null) {
            EmptyEditorActions(
                onAddText = { openEditor(null) },
                onPhoto = onPickImage,
                onShape = { addText("●", TextLayer(fontSize = 260f)) },
                onSticker = { addText("⭐", TextLayer(fontSize = 220f)) },
                onStyle = { addText("Your text", TextLayer(gradientEnabled = true)) },
                onBackground = { color -> commit(document.copy(backgroundColor = color, gradientEnabled = false, backgroundImageUri = null)) },
                onGradient = { start, end -> commit(document.copy(gradientEnabled = true, gradientStart = start, gradientEnd = end, backgroundImageUri = null)) },
            )
        } else {
            Column(Modifier.fillMaxWidth().background(chrome)) {
                SelectionActions(
                    onEdit = { openEditor(selected) },
                    onDuplicate = {
                        val copy = selected.copy(id = UUID.randomUUID().toString(), x = (selected.x + 0.035f).coerceAtMost(0.95f), y = (selected.y + 0.035f).coerceAtMost(0.95f))
                        commit(document.copy(layers = document.layers + copy))
                        selectedId = copy.id
                    },
                    onDelete = {
                        commit(document.copy(layers = document.layers.filterNot { it.id == selected.id }))
                        selectedId = null
                    },
                )
                ToolRail(activeTool = activeTool, onSelect = { activeTool = it })
                ToolPanel(
                    tool = activeTool,
                    layer = selected,
                    onChange = { updateSelected(it) },
                    onEditText = { openEditor(selected) },
                    onPickImage = onPickImage,
                    onDelete = {
                        commit(document.copy(layers = document.layers.filterNot { it.id == selected.id }))
                        selectedId = null
                    },
                )
            }
        }
    }

    if (showAddMenu) {
        AlertDialog(
            onDismissRequest = { showAddMenu = false },
            title = { Text("Add layer", color = ink) },
            text = {
                Column {
                    DialogAction("Add Text") { showAddMenu = false; openEditor(null) }
                    DialogAction("Photo") { showAddMenu = false; onPickImage() }
                    DialogAction("Shape") { showAddMenu = false; addText("●", TextLayer(fontSize = 260f)) }
                    DialogAction("Sticker / Emoji") { showAddMenu = false; addText("⭐", TextLayer(fontSize = 220f)) }
                    DialogAction("Style preset") { showAddMenu = false; addText("Your text", TextLayer(gradientEnabled = true)) }
                }
            },
            confirmButton = { TextButton(onClick = { showAddMenu = false }) { Text("Close") } },
            containerColor = elevated,
        )
    }

    if (showTextDialog) {
        AlertDialog(
            onDismissRequest = { showTextDialog = false },
            title = { Text(if (editingId == null) "Add Text" else "Edit Text", color = ink) },
            text = {
                OutlinedTextField(
                    value = draftText,
                    onValueChange = { draftText = it },
                    label = { Text("Text") },
                    minLines = 2,
                    maxLines = 5,
                    modifier = Modifier.fillMaxWidth(),
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    val existing = editingId?.let { id -> document.layers.firstOrNull { it.id == id } }
                    if (existing == null) addText(draftText)
                    else {
                        commit(document.copy(layers = document.layers.map { if (it.id == existing.id) it.copy(text = draftText) else it }))
                        selectedId = existing.id
                    }
                    showTextDialog = false
                }) { Text("Apply") }
            },
            dismissButton = { TextButton(onClick = { showTextDialog = false }) { Text("Cancel") } },
            containerColor = elevated,
        )
    }
}

@Composable
private fun TopSlot(glyph: Glyph, description: String, tint: Color = ink, enabled: Boolean = true, onClick: () -> Unit) {
    Box(
        Modifier.width(50.dp).height(44.dp).clickable(enabled = enabled, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        GlyphIcon(glyph, 22.dp, tint, disabled = !enabled)
    }
}

@Composable
private fun DialogAction(label: String, onClick: () -> Unit) {
    TextButton(onClick = onClick, modifier = Modifier.fillMaxWidth()) {
        Text(label, modifier = Modifier.fillMaxWidth(), color = ink)
    }
}

@Composable
private fun EmptyEditorActions(
    onAddText: () -> Unit,
    onPhoto: () -> Unit,
    onShape: () -> Unit,
    onSticker: () -> Unit,
    onStyle: () -> Unit,
    onBackground: (Int) -> Unit,
    onGradient: (Int, Int) -> Unit,
) {
    Column(
        Modifier.fillMaxWidth().background(chrome).padding(horizontal = 14.dp, vertical = 9.dp),
    ) {
        Text("Add Layer", color = ink, fontSize = 12.sp, fontWeight = FontWeight.Bold)
        Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(top = 6.dp)) {
            ActionPill("Add Text", true, onAddText)
            ActionPill("Photo", false, onPhoto)
            ActionPill("Shape", false, onShape)
            ActionPill("Sticker", false, onSticker)
            ActionPill("Style", false, onStyle)
        }
        Spacer(Modifier.height(9.dp))
        Text("Background", color = ink, fontSize = 12.sp, fontWeight = FontWeight.Bold)
        Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(top = 6.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier.padding(end = 8.dp).size(34.dp).clip(RoundedCornerShape(5.dp)).background(Color(0xFF888888))
                    .clickable { onBackground(android.graphics.Color.TRANSPARENT) }
                    .border(1.dp, Color.White, RoundedCornerShape(5.dp)),
                contentAlignment = Alignment.Center,
            ) { Text("◫", color = ink, fontSize = 16.sp) }
            swatches.forEach { swatch ->
                Box(
                    Modifier.padding(end = 8.dp).size(34.dp).clip(CircleShape).background(Color(swatch))
                        .border(1.dp, Color(0xFF777777), CircleShape).clickable { onBackground(swatch) },
                )
            }
        }
        Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(top = 6.dp), verticalAlignment = Alignment.CenterVertically) {
            listOf(
                0xFF202020.toInt() to 0xFFAAAAAA.toInt(),
                0xFFEE5B75.toInt() to 0xFFFFD166.toInt(),
                0xFF2F80ED.toInt() to 0xFF56CCF2.toInt(),
                0xFF11998E.toInt() to 0xFF38EF7D.toInt(),
                0xFF654EA3.toInt() to 0xFFEAAFC8.toInt(),
            ).forEach { (start, end) ->
                Box(
                    Modifier.padding(end = 8.dp).size(width = 52.dp, height = 28.dp).clip(RoundedCornerShape(5.dp))
                        .background(Color(start)).clickable { onGradient(start, end) },
                    contentAlignment = Alignment.Center,
                ) { Text("◒", color = Color(end), fontSize = 18.sp) }
            }
        }
    }
}

@Composable
private fun SelectionActions(onEdit: () -> Unit, onDuplicate: () -> Unit, onDelete: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().height(34.dp).background(Color(0xFF181818)).padding(horizontal = 12.dp),
        horizontalArrangement = Arrangement.End,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        TextButton(onClick = onEdit) { Text("Edit", color = active, fontSize = 12.sp) }
        TextButton(onClick = onDuplicate) { Text("Copy", color = muted, fontSize = 12.sp) }
        TextButton(onClick = onDelete) { Text("Delete", color = Color(0xFFFF7777), fontSize = 12.sp) }
    }
}

@Composable
private fun ToolRail(activeTool: String, onSelect: (String) -> Unit) {
    Row(
        Modifier.fillMaxWidth().height(62.dp).background(Color(0xFF101010))
            .horizontalScroll(rememberScrollState()).padding(horizontal = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        tools.forEach { tool ->
            val isActive = tool.label == activeTool
            Column(
                Modifier.width(36.dp).height(60.dp).clickable { onSelect(tool.label) }.padding(top = 4.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {
                GlyphIcon(tool.glyph, 21.dp, if (isActive) active else Color(0xFFE2E2E2))
                Spacer(Modifier.height(3.dp))
                Text(tool.label, color = if (isActive) active else muted, fontSize = 9.sp, maxLines = 1, textAlign = TextAlign.Center)
            }
        }
    }
}

@Composable
private fun ToolPanel(
    tool: String,
    layer: TextLayer,
    onChange: ((TextLayer) -> TextLayer) -> Unit,
    onEditText: () -> Unit,
    onPickImage: () -> Unit,
    onDelete: () -> Unit,
) {
    Column(
        Modifier.fillMaxWidth().heightIn(min = 104.dp, max = 174.dp).background(panel)
            .verticalScroll(rememberScrollState()).padding(horizontal = 12.dp, vertical = 7.dp),
    ) {
        when (tool) {
            "Style" -> {
                Row(Modifier.horizontalScroll(rememberScrollState())) {
                    listOf("Original", "Shadow", "Stroke", "Gradient", "3D").forEach { preset ->
                        ActionPill(preset, preset == "Original", {
                            onChange { old ->
                                when (preset) {
                                    "Shadow" -> old.copy(shadowOpacity = 0.85f, shadowBlur = 25f, shadowX = 12f, shadowY = 14f)
                                    "Stroke" -> old.copy(strokeWidth = 9f, strokeColor = android.graphics.Color.BLACK)
                                    "Gradient" -> old.copy(gradientEnabled = true)
                                    "3D" -> old.copy(depthEnabled = true, depth = 22f)
                                    else -> TextLayer(id = old.id, text = old.text)
                                }
                            }
                        })
                    }
                }
            }
            "Font" -> {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    TextButton(onClick = onEditText) { Text("Edit text", color = active) }
                    listOf("sans-serif", "serif", "monospace", "cursive").forEach { family ->
                        TextButton(onClick = { onChange { it.copy(fontFamily = family) } }) {
                            Text(when (family) { "sans-serif" -> "Sans"; "serif" -> "Serif"; "monospace" -> "Mono"; else -> "Script" },
                                color = if (layer.fontFamily == family) active else muted, fontSize = 12.sp)
                        }
                    }
                }
                SliderControl("Text Size", layer.fontSize, 18f..360f, " px") { value -> onChange { it.copy(fontSize = value) } }
            }
            "Format" -> {
                Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                    TogglePill("B", layer.bold) { onChange { it.copy(bold = !it.bold) } }
                    TogglePill("I", layer.italic) { onChange { it.copy(italic = !it.italic) } }
                    TogglePill("U", layer.underline) { onChange { it.copy(underline = !it.underline) } }
                    TogglePill("S", layer.strike) { onChange { it.copy(strike = !it.strike) } }
                    Spacer(Modifier.width(8.dp))
                    listOf("left", "center", "right").forEach { align ->
                        TogglePill(align.replaceFirstChar { it.uppercase() }, layer.alignment == align) {
                            onChange { it.copy(alignment = align) }
                        }
                    }
                }
                SliderControl("Text Size", layer.fontSize, 18f..360f, " px") { value -> onChange { it.copy(fontSize = value) } }
            }
            "Color" -> {
                Text("Text color", color = ink, fontSize = 12.sp)
                SwatchRow(layer.color) { color -> onChange { it.copy(color = color, gradientEnabled = false) } }
                SliderControl("Opacity", layer.opacity, 0f..1f, "%", true) { value -> onChange { it.copy(opacity = value) } }
            }
            "Stroke" -> {
                SliderControl("Stroke width", layer.strokeWidth, 0f..30f, " px") { value -> onChange { it.copy(strokeWidth = value) } }
                Text("Outline color", color = ink, fontSize = 12.sp)
                SwatchRow(layer.strokeColor) { color -> onChange { it.copy(strokeColor = color) } }
            }
            "Highlight" -> {
                SliderControl("Highlight opacity", layer.highlightOpacity, 0f..1f, "%", true) { value -> onChange { it.copy(highlightOpacity = value) } }
                SwatchRow(layer.highlightColor.takeIf { it != android.graphics.Color.TRANSPARENT } ?: 0xFFFFFF00.toInt()) { color ->
                    onChange { it.copy(highlightColor = color) }
                }
            }
            "Background" -> {
                SliderControl("Round corner", layer.backgroundRadius, 0f..80f, " px") { value -> onChange { it.copy(backgroundRadius = value) } }
                SliderControl("Padding", layer.backgroundPadding, 0f..90f, " px") { value -> onChange { it.copy(backgroundPadding = value) } }
                SliderControl("Opacity", layer.backgroundOpacity, 0f..1f, "%", true) { value -> onChange { it.copy(backgroundOpacity = value) } }
                SwatchRow(layer.backgroundColor.takeIf { it != android.graphics.Color.TRANSPARENT } ?: 0xFF202020.toInt()) { color ->
                    onChange { it.copy(backgroundColor = color, backgroundOpacity = 1f) }
                }
            }
            "Spacing" -> {
                SliderControl("Letter spacing", layer.letterSpacing, -8f..30f, " px") { value -> onChange { it.copy(letterSpacing = value) } }
                SliderControl("Line spacing", layer.lineSpacing, -40f..100f, " px") { value -> onChange { it.copy(lineSpacing = value) } }
            }
            "Position" -> {
                Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                    listOf("L" to 0.12f, "H" to 0.5f, "R" to 0.88f).forEach { (label, x) ->
                        ActionPill(label, false) { onChange { it.copy(x = x) } }
                    }
                    listOf("T" to 0.12f, "C" to 0.5f, "B" to 0.88f).forEach { (label, y) ->
                        ActionPill(label, false) { onChange { it.copy(y = y) } }
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                    ActionPill("←") { onChange { it.copy(x = (it.x - 0.01f).coerceAtLeast(0f)) } }
                    ActionPill("→") { onChange { it.copy(x = (it.x + 0.01f).coerceAtMost(1f)) } }
                    ActionPill("↑") { onChange { it.copy(y = (it.y - 0.01f).coerceAtLeast(0f)) } }
                    ActionPill("↓") { onChange { it.copy(y = (it.y + 0.01f).coerceAtMost(1f)) } }
                }
            }
            "3D Rotate" -> {
                SliderControl("Vertical", layer.verticalRotation, -80f..80f, "°") { value -> onChange { it.copy(verticalRotation = value) } }
                SliderControl("Horizontal", layer.horizontalRotation, -80f..80f, "°") { value -> onChange { it.copy(horizontalRotation = value) } }
                SliderControl("2D Rotation", layer.rotation, -180f..180f, "°") { value -> onChange { it.copy(rotation = value) } }
            }
            "3D" -> {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Enable depth", color = ink, fontSize = 12.sp)
                    Switch(checked = layer.depthEnabled, onCheckedChange = { enabled -> onChange { it.copy(depthEnabled = enabled) } })
                }
                SliderControl("Depth", layer.depth, 0f..60f, " px") { value -> onChange { it.copy(depth = value) } }
                SliderControl("Darken", layer.darken, 0f..100f, "%", true) { value -> onChange { it.copy(darken = value) } }
            }
            "Perspective" -> {
                Text("Perspective presets", color = ink, fontSize = 12.sp)
                Row(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                    (0..4).forEach { preset ->
                        ActionPill(listOf("Reset", "Top", "Bottom", "Left", "Right")[preset], layer.perspective == preset) {
                            onChange {
                                it.copy(
                                    perspective = preset,
                                    horizontalRotation = when (preset) { 3 -> -28f; 4 -> 28f; else -> 0f },
                                    verticalRotation = when (preset) { 1 -> -22f; 2 -> 22f; else -> 0f },
                                )
                            }
                        }
                    }
                }
            }
            "Bend" -> SliderControl("Bend", layer.bend, -100f..100f, "") { value -> onChange { it.copy(bend = value) } }
            "Shadow" -> {
                SliderControl("Opacity", layer.shadowOpacity, 0f..1f, "%", true) { value -> onChange { it.copy(shadowOpacity = value) } }
                SliderControl("Blur", layer.shadowBlur, 0f..80f, " px") { value -> onChange { it.copy(shadowBlur = value) } }
                Row(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                    ActionPill("←") { onChange { it.copy(shadowX = (it.shadowX - 4f).coerceAtLeast(-100f)) } }
                    ActionPill("→") { onChange { it.copy(shadowX = (it.shadowX + 4f).coerceAtMost(100f)) } }
                    ActionPill("↑") { onChange { it.copy(shadowY = (it.shadowY - 4f).coerceAtLeast(-100f)) } }
                    ActionPill("↓") { onChange { it.copy(shadowY = (it.shadowY + 4f).coerceAtMost(100f)) } }
                }
            }
            "Gradient" -> {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Gradient fill", color = ink, fontSize = 12.sp)
                    Switch(checked = layer.gradientEnabled, onCheckedChange = { enabled -> onChange { it.copy(gradientEnabled = enabled) } })
                }
                SliderControl("Angle", layer.gradientAngle, 0f..360f, "°") { value -> onChange { it.copy(gradientAngle = value) } }
                Text("Start color", color = ink, fontSize = 11.sp)
                SwatchRow(layer.gradientStart) { color -> onChange { it.copy(gradientStart = color, gradientEnabled = true) } }
                Text("End color", color = ink, fontSize = 11.sp)
                SwatchRow(layer.gradientEnd) { color -> onChange { it.copy(gradientEnd = color, gradientEnabled = true) } }
            }
            "Texture" -> {
                Text("Choose an image to use as the canvas artwork background.", color = ink, fontSize = 12.sp)
                Button(onClick = onPickImage) { Text("Select image") }
            }
            "Opacity" -> SliderControl("Opacity", layer.opacity, 0f..1f, "%", true) { value -> onChange { it.copy(opacity = value) } }
            "Erase" -> {
                Text("This first renderer build does not yet include a pixel mask brush. You can remove the selected object here.", color = ink, fontSize = 12.sp, lineHeight = 17.sp)
                Button(onClick = onDelete) { Text("Remove selected object") }
            }
        }
    }
}

@Composable
private fun SliderControl(
    label: String,
    value: Float,
    range: ClosedFloatingPointRange<Float>,
    unit: String,
    percent: Boolean = false,
    onValue: (Float) -> Unit,
) {
    val display = if (percent) "${(value * 100).toInt()}%" else "${value.toInt()}${unit}"
    Row(Modifier.fillMaxWidth().height(45.dp), verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.width(104.dp)) {
            Text(label, color = ink, fontSize = 11.sp, maxLines = 1)
            Text(display, color = muted, fontSize = 11.sp)
        }
        Slider(
            value = value.coerceIn(range.start, range.endInclusive),
            onValueChange = onValue,
            valueRange = range,
            modifier = Modifier.weight(1f).height(34.dp),
        )
    }
}

@Composable
private fun SwatchRow(selected: Int, onPick: (Int) -> Unit) {
    Row(
        Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        swatches.forEach { color ->
            Box(
                Modifier.padding(end = 8.dp).size(29.dp).clip(CircleShape).background(Color(color))
                    .border(if (selected == color) 2.dp else 1.dp, if (selected == color) active else Color(0xFF8A8A8A), CircleShape)
                    .clickable { onPick(color) },
            )
        }
    }
}

@Composable
private fun TogglePill(label: String, checked: Boolean, onClick: () -> Unit) {
    Box(
        Modifier.height(34.dp).clip(RoundedCornerShape(6.dp))
            .background(if (checked) Color(0xFF254A63) else elevated)
            .border(1.dp, if (checked) active else Color(0xFF555555), RoundedCornerShape(6.dp))
            .clickable(onClick = onClick).padding(horizontal = 11.dp),
        contentAlignment = Alignment.Center,
    ) { Text(label, color = if (checked) active else ink, fontSize = 12.sp, fontWeight = FontWeight.SemiBold) }
}

@Composable
private fun ActionPill(label: String, primary: Boolean = false, onClick: () -> Unit) {
    Box(
        Modifier.height(32.dp).clip(RoundedCornerShape(6.dp))
            .background(if (primary) Color(0xFF254A63) else elevated)
            .border(1.dp, if (primary) active else Color(0xFF555555), RoundedCornerShape(6.dp))
            .clickable(onClick = onClick).padding(horizontal = 10.dp),
        contentAlignment = Alignment.Center,
    ) { Text(label, color = if (primary) active else ink, fontSize = 11.sp) }
}
