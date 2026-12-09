package dev.banatext.app.home

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Color as NativeColor
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.Shader
import android.graphics.Typeface
import android.net.Uri
import android.os.Build
import android.util.Size
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.banatext.app.data.ProjectSummary
import dev.banatext.app.data.RecentMediaItem
import dev.banatext.app.model.TextLayer
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlin.math.cos
import kotlin.math.sin

private val pageBackground = Color(0xFF111111)
private val cardBackground = Color(0xFF202020)
private val textPrimary = Color(0xFFF3F3F3)
private val textSecondary = Color(0xFFB9B9B9)
private val borderColor = Color(0xFF424242)
private val selectedBlue = Color(0xFF59C2FF)

private val solidSwatches = listOf(
    0xFFFFFFFF.toInt(), 0xFF101010.toInt(), 0xFFE53935.toInt(), 0xFFE91E63.toInt(),
    0xFF9C27B0.toInt(), 0xFF673AB7.toInt(), 0xFF3F51B5.toInt(), 0xFF2196F3.toInt(),
    0xFF00BCD4.toInt(), 0xFF009688.toInt(), 0xFF4CAF50.toInt(), 0xFF8BC34A.toInt(),
    0xFFFFEB3B.toInt(), 0xFFFF9800.toInt(), 0xFF795548.toInt(),
)

private data class GradientPreset(val start: Int, val end: Int)

private val gradientPresets = listOf(
    GradientPreset(0xFF171717.toInt(), 0xFFB8B8B8.toInt()),
    GradientPreset(0xFFE94E72.toInt(), 0xFFFFD166.toInt()),
    GradientPreset(0xFF1686E8.toInt(), 0xFF58D8FF.toInt()),
    GradientPreset(0xFF11998E.toInt(), 0xFF38EF7D.toInt()),
    GradientPreset(0xFF654EA3.toInt(), 0xFFEAAFC8.toInt()),
    GradientPreset(0xFF3A1C71.toInt(), 0xFFD76D77.toInt()),
    GradientPreset(0xFF00B4DB.toInt(), 0xFF0083B0.toInt()),
    GradientPreset(0xFFFC466B.toInt(), 0xFF3F5EFB.toInt()),
    GradientPreset(0xFFFF9966.toInt(), 0xFFFF5E62.toInt()),
    GradientPreset(0xFF7F00FF.toInt(), 0xFFE100FF.toInt()),
)

private data class StylePreset(val title: String, val layer: TextLayer)

private val stylePresets = listOf(
    StylePreset(
        "Shadow",
        TextLayer(
            color = 0xFF43D4DB.toInt(), shadowOpacity = 1f, shadowColor = 0xFF0B606B.toInt(),
            shadowBlur = 8f, shadowX = 4f, shadowY = 7f, bold = true,
        ),
    ),
    StylePreset("Bend", TextLayer(color = 0xFFEB4E90.toInt(), bold = true, bend = 34f, fontSize = 124f)),
    StylePreset(
        "Stroke",
        TextLayer(color = NativeColor.WHITE, strokeColor = 0xFFB4B4B4.toInt(), strokeWidth = 2.5f, bold = true),
    ),
    StylePreset(
        "3D",
        TextLayer(color = 0xFF101010.toInt(), bold = true, depthEnabled = true, depth = 22f, darken = 24f),
    ),
    StylePreset(
        "Gradient",
        TextLayer(color = NativeColor.WHITE, bold = true, gradientEnabled = true,
            gradientStart = 0xFFFF4E81.toInt(), gradientEnd = 0xFF55C7F2.toInt()),
    ),
)

@Composable
fun HomeScreen(
    hasAutosave: Boolean,
    autosaveThumbnailPath: String?,
    projects: List<ProjectSummary>,
    recentImages: List<RecentMediaItem>,
    savedImages: List<RecentMediaItem>,
    hasPhotoPermission: Boolean,
    darkMode: Boolean,
    onDarkModeChange: (Boolean) -> Unit,
    onNewCanvas: () -> Unit,
    onOpenAutosave: () -> Unit,
    onOpenProject: (String) -> Unit,
    onBackground: (Int) -> Unit,
    onGradient: (Int, Int) -> Unit,
    onGallery: () -> Unit,
    onRecentImageSelected: (Uri) -> Unit,
    onSavedImageSelected: (Uri) -> Unit,
    onRequestPhotoPermission: () -> Unit,
    onSettings: () -> Unit,
    onAbout: () -> Unit,
    onStyle: (TextLayer) -> Unit,
    modifier: Modifier = Modifier,
) {
    val pageColor = if (darkMode) pageBackground else Color(0xFFF1F1F1)
    val pageText = if (darkMode) textPrimary else Color(0xFF202020)
    val secondaryText = if (darkMode) textSecondary else Color(0xFF606060)

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(pageColor)
            .verticalScroll(rememberScrollState())
            .padding(start = 12.dp, end = 12.dp, top = 36.dp, bottom = 22.dp),
    ) {
        HeaderRow(
            darkMode = darkMode,
            pageText = pageText,
            onDarkModeChange = onDarkModeChange,
            onSettings = onSettings,
        )
        Spacer(Modifier.fillMaxWidth().height(1.dp).background(if (darkMode) Color(0xFF303030) else Color(0xFFCCCCCC)))

        HomeSection(title = "Background", titleColor = pageText, topPadding = 12.dp) {
            HorizontalRail {
                PaletteButton()
                Spacer(Modifier.width(8.dp))
                CheckerboardSwatch(onClick = { onBackground(NativeColor.TRANSPARENT) })
                Spacer(Modifier.width(8.dp))
                solidSwatches.forEach { color ->
                    SolidColorSwatch(color = color, onClick = { onBackground(color) })
                    Spacer(Modifier.width(8.dp))
                }
            }

            Spacer(Modifier.height(9.dp))
            HorizontalRail {
                gradientPresets.forEach { preset ->
                    GradientSwatch(preset = preset, onClick = { onGradient(preset.start, preset.end) })
                    Spacer(Modifier.width(8.dp))
                }
            }

            Spacer(Modifier.height(10.dp))
            HorizontalRail {
                GalleryTile(onClick = onGallery)
                recentImages.forEach { item ->
                    Spacer(Modifier.width(8.dp))
                    RecentImageTile(item = item, onClick = onRecentImageSelected)
                }
                if (!hasPhotoPermission) {
                    Spacer(Modifier.width(8.dp))
                    AllowPhotosTile(onClick = onRequestPhotoPermission)
                }
            }
        }

        HomeSection(title = "Projects", titleColor = pageText, topPadding = 16.dp) {
            HorizontalRail(verticalAlignment = Alignment.Top) {
                if (hasAutosave) {
                    AutosaveProjectTile(thumbnailPath = autosaveThumbnailPath, onClick = onOpenAutosave)
                    Spacer(Modifier.width(8.dp))
                }
                projects.forEach { project ->
                    ProjectTile(
                        project = project,
                        onClick = { onOpenProject(project.id) },
                    )
                    Spacer(Modifier.width(8.dp))
                }
                NewProjectTile(onClick = onNewCanvas)
            }
        }

        HomeSection(title = "Saved Images", titleColor = pageText, topPadding = 15.dp) {
            HorizontalRail(verticalAlignment = Alignment.Top) {
                if (savedImages.isEmpty()) {
                    Box(
                        Modifier.size(width = 104.dp, height = 112.dp).clip(RoundedCornerShape(7.dp))
                            .border(1.dp, borderColor, RoundedCornerShape(7.dp)).background(cardBackground),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text("No saved images", color = textSecondary, fontSize = 10.sp, textAlign = TextAlign.Center)
                    }
                } else {
                    savedImages.forEach { item ->
                        RecentImageTile(item = item, onClick = onSavedImageSelected)
                        Spacer(Modifier.width(8.dp))
                    }
                }
            }
        }

        HomeSection(title = "Style", titleColor = pageText, topPadding = 15.dp) {
            var selectedTab by remember { mutableStateOf("Standard") }
            Row(verticalAlignment = Alignment.CenterVertically) {
                listOf("Standard", "My Styles").forEach { tab ->
                    StyleTab(
                        title = tab,
                        selected = selectedTab == tab,
                        darkMode = darkMode,
                        onClick = { selectedTab = tab },
                    )
                    Spacer(Modifier.width(7.dp))
                }
            }
            Spacer(Modifier.height(10.dp))
            if (selectedTab == "Standard") {
                HorizontalRail {
                    stylePresets.forEach { preset ->
                        StylePreviewCard(preset = preset, onClick = { onStyle(preset.layer) })
                        Spacer(Modifier.width(8.dp))
                    }
                    CustomStyleCard(onClick = { onStyle(TextLayer(text = "Your text")) })
                }
            } else {
                Text("No saved styles yet", color = secondaryText, fontSize = 12.sp, modifier = Modifier.padding(vertical = 12.dp))
            }
        }
    }
}

@Composable
private fun HorizontalRail(
    verticalAlignment: Alignment.Vertical = Alignment.CenterVertically,
    content: @Composable RowScope.() -> Unit,
) {
    val scrollState = rememberScrollState()
    Column(Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth().horizontalScroll(scrollState),
            verticalAlignment = verticalAlignment,
            content = content,
        )
        if (scrollState.maxValue > 0) {
            Canvas(Modifier.fillMaxWidth().height(2.dp)) {
                drawRect(Color(0xFF424242))
                val total = (scrollState.viewportSize + scrollState.maxValue).toFloat().coerceAtLeast(1f)
                val thumbWidth = size.width * (scrollState.viewportSize / total)
                val travel = (size.width - thumbWidth).coerceAtLeast(0f)
                val fraction = scrollState.value.toFloat() / scrollState.maxValue.toFloat()
                drawRoundRect(
                    color = Color(0xFF9B9B9B),
                    topLeft = androidx.compose.ui.geometry.Offset(travel * fraction, 0f),
                    size = androidx.compose.ui.geometry.Size(thumbWidth.coerceAtLeast(10f), size.height),
                    cornerRadius = androidx.compose.ui.geometry.CornerRadius(size.height, size.height),
                )
            }
        }
    }
}

@Composable
private fun HeaderRow(
    darkMode: Boolean,
    pageText: Color,
    onDarkModeChange: (Boolean) -> Unit,
    onSettings: () -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth().height(46.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text("Dark mode", color = pageText, fontSize = 14.sp, fontWeight = FontWeight.Medium)
        Spacer(Modifier.width(8.dp))
        Switch(
            checked = darkMode,
            onCheckedChange = onDarkModeChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = Color(0xFF797979),
                checkedBorderColor = Color(0xFF797979),
                uncheckedThumbColor = Color(0xFFE5E5E5),
                uncheckedTrackColor = Color(0xFF424242),
                uncheckedBorderColor = Color(0xFF666666),
            ),
        )
        Spacer(Modifier.weight(1f))
        Box(
            modifier = Modifier.size(42.dp).clip(CircleShape).clickable(onClick = onSettings),
            contentAlignment = Alignment.Center,
        ) {
            HomeGlyph(kind = HomeGlyphKind.Settings, tint = pageText, modifier = Modifier.size(25.dp))
        }
    }
}

@Composable
private fun HomeSection(
    title: String,
    titleColor: Color,
    topPadding: androidx.compose.ui.unit.Dp,
    content: @Composable () -> Unit,
) {
    Column(Modifier.fillMaxWidth().padding(top = topPadding)) {
        Text(title, color = titleColor, fontSize = 14.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(8.dp))
        content()
    }
}

@Composable
private fun PaletteButton() {
    Box(
        Modifier.padding(end = 1.dp).size(42.dp),
        contentAlignment = Alignment.Center,
    ) {
        HomeGlyph(kind = HomeGlyphKind.Palette, tint = Color.White, modifier = Modifier.size(34.dp))
    }
}

@Composable
private fun CheckerboardSwatch(onClick: () -> Unit) {
    Box(
        Modifier.size(42.dp).clip(CircleShape).border(1.dp, Color(0xFF888888), CircleShape)
            .clickable(onClick = onClick),
    ) {
        Canvas(Modifier.fillMaxSize()) {
            val cell = size.width / 6f
            for (row in 0..5) for (column in 0..5) {
                drawRect(
                    color = if ((row + column) % 2 == 0) Color(0xFFEEEEEE) else Color(0xFF8A8A8A),
                    topLeft = androidx.compose.ui.geometry.Offset(column * cell, row * cell),
                    size = androidx.compose.ui.geometry.Size(cell, cell),
                )
            }
        }
    }
}

@Composable
private fun SolidColorSwatch(color: Int, onClick: () -> Unit) {
    Box(
        Modifier.size(42.dp).clip(CircleShape)
            .background(Color(color))
            .border(1.dp, if (color == NativeColor.BLACK) Color(0xFF4C4C4C) else Color(0xFF646464), CircleShape)
            .clickable(onClick = onClick),
    )
}

@Composable
private fun GradientSwatch(preset: GradientPreset, onClick: () -> Unit) {
    Box(
        Modifier.size(width = 58.dp, height = 43.dp).clip(RoundedCornerShape(6.dp))
            .background(Brush.linearGradient(listOf(Color(preset.start), Color(preset.end))))
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Canvas(Modifier.size(22.dp)) {
            drawCircle(Color.White.copy(alpha = 0.20f), style = androidx.compose.ui.graphics.drawscope.Stroke(width = 1.5.dp.toPx()))
            drawCircle(Color.White.copy(alpha = 0.55f), radius = size.minDimension * 0.22f)
        }
    }
}

@Composable
private fun GalleryTile(onClick: () -> Unit) {
    Column(
        modifier = Modifier.padding(end = 2.dp).size(width = 112.dp, height = 112.dp)
            .clip(RoundedCornerShape(7.dp)).border(1.dp, Color(0xFF666666), RoundedCornerShape(7.dp))
            .clickable(onClick = onClick),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        HomeGlyph(HomeGlyphKind.Gallery, Color.White, Modifier.size(34.dp))
        Spacer(Modifier.height(6.dp))
        Text("Gallery", color = Color.White, fontSize = 12.sp)
    }
}

@Composable
private fun AllowPhotosTile(onClick: () -> Unit) {
    Column(
        Modifier.size(width = 112.dp, height = 112.dp).clip(RoundedCornerShape(7.dp))
            .background(cardBackground).border(1.dp, borderColor, RoundedCornerShape(7.dp))
            .clickable(onClick = onClick).padding(8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Text("Show recent photos", color = textPrimary, fontSize = 11.sp, textAlign = TextAlign.Center)
        Spacer(Modifier.height(5.dp))
        Text("Allow access", color = selectedBlue, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
private fun RecentImageTile(item: RecentMediaItem, onClick: (Uri) -> Unit) {
    val context = LocalContext.current
    val bitmap by produceState<Bitmap?>(initialValue = null, item.uri) {
        value = withContext(Dispatchers.IO) {
            runCatching {
                if (Build.VERSION.SDK_INT >= 29) {
                    context.contentResolver.loadThumbnail(item.uri, Size(240, 240), null)
                } else {
                    context.contentResolver.openInputStream(item.uri)?.use { input ->
                        val options = BitmapFactory.Options().apply { inSampleSize = 4 }
                        BitmapFactory.decodeStream(input, null, options)
                    }
                }
            }.getOrNull()
        }
    }
    Box(
        Modifier.size(width = 112.dp, height = 112.dp).clip(RoundedCornerShape(6.dp))
            .border(1.dp, borderColor, RoundedCornerShape(6.dp)).clickable { onClick(item.uri) },
        contentAlignment = Alignment.Center,
    ) {
        bitmap?.let {
            Image(bitmap = it.asImageBitmap(), contentDescription = item.displayName, modifier = Modifier.fillMaxSize())
        } ?: Box(Modifier.fillMaxSize().background(cardBackground))
    }
}

@Composable
private fun AutosaveProjectTile(thumbnailPath: String?, onClick: () -> Unit) {
    ProjectArtworkTile(
        title = "Autosaved",
        thumbnailPath = thumbnailPath,
        modifier = Modifier.size(width = 112.dp, height = 144.dp),
        onClick = onClick,
    )
}

@Composable
private fun ProjectTile(project: ProjectSummary, onClick: () -> Unit) {
    ProjectArtworkTile(
        title = project.title,
        thumbnailPath = project.thumbnailPath,
        modifier = Modifier.padding(end = 0.dp).size(width = 112.dp, height = 144.dp),
        onClick = onClick,
    )
}

@Composable
private fun ProjectArtworkTile(
    title: String,
    thumbnailPath: String?,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    val bitmap by produceState<Bitmap?>(initialValue = null, thumbnailPath) {
        value = withContext(Dispatchers.IO) {
            thumbnailPath?.let { path -> runCatching { BitmapFactory.decodeFile(path) }.getOrNull() }
        }
    }
    Column(
        modifier = modifier.clip(RoundedCornerShape(7.dp)).background(Color(0xFF1C1C1C))
            .border(1.dp, Color(0xFF454545), RoundedCornerShape(7.dp))
            .clickable(onClick = onClick),
    ) {
        Box(Modifier.fillMaxWidth().weight(1f).background(Color(0xFF202020)), contentAlignment = Alignment.Center) {
            bitmap?.let {
                Image(bitmap = it.asImageBitmap(), contentDescription = title, modifier = Modifier.fillMaxSize())
            } ?: Text("◫", color = Color(0xFFBDBDBD), fontSize = 28.sp)
        }
        Text(
            text = title,
            color = Color(0xFFE4E4E4),
            fontSize = 11.sp,
            maxLines = 1,
            modifier = Modifier.fillMaxWidth().padding(horizontal = 7.dp, vertical = 6.dp),
        )
    }
}

@Composable
private fun NewProjectTile(onClick: () -> Unit) {
    Column(
        Modifier.size(width = 112.dp, height = 144.dp).clip(RoundedCornerShape(7.dp))
            .background(Color(0xFF202020)).border(1.dp, Color(0xFF454545), RoundedCornerShape(7.dp))
            .clickable(onClick = onClick),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Text("+", color = selectedBlue, fontSize = 30.sp)
        Text("New", color = Color(0xFFE8E8E8), fontSize = 11.sp)
    }
}

@Composable
private fun StyleTab(title: String, selected: Boolean, darkMode: Boolean, onClick: () -> Unit) {
    val fill = when {
        selected -> Color.White
        darkMode -> Color(0xFF1F1F1F)
        else -> Color(0xFFE2E2E2)
    }
    val ink = when {
        selected -> Color(0xFF222222)
        darkMode -> Color(0xFFE0E0E0)
        else -> Color(0xFF333333)
    }
    Box(
        Modifier.clip(RoundedCornerShape(18.dp))
            .background(fill)
            .border(if (selected) 0.dp else 1.dp, if (darkMode) Color(0xFF494949) else Color(0xFFBDBDBD), RoundedCornerShape(18.dp))
            .clickable(onClick = onClick).padding(horizontal = 14.dp, vertical = 7.dp),
        contentAlignment = Alignment.Center,
    ) { Text(title, color = ink, fontSize = 12.sp, fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal) }
}

@Composable
private fun StylePreviewCard(preset: StylePreset, onClick: () -> Unit) {
    Box(
        Modifier.size(width = 116.dp, height = 94.dp).clip(RoundedCornerShape(7.dp))
            .background(Color(0xFF3A3A3A)).border(1.dp, Color(0xFF4D4D4D), RoundedCornerShape(7.dp))
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        TextStylePreview(preset = preset)
    }
}

@Composable
private fun CustomStyleCard(onClick: () -> Unit) {
    Box(
        Modifier.size(width = 56.dp, height = 94.dp).clip(RoundedCornerShape(7.dp))
            .background(Color(0xFF292929)).border(1.dp, Color(0xFF4D4D4D), RoundedCornerShape(7.dp))
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) { Text("+", color = textSecondary, fontSize = 26.sp) }
}

@Composable
private fun TextStylePreview(preset: StylePreset) {
    Canvas(Modifier.fillMaxSize().padding(5.dp)) {
        val canvas = drawContext.canvas.nativeCanvas
        val save = canvas.save()
        val paint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.SUBPIXEL_TEXT_FLAG).apply {
            typeface = Typeface.create("sans-serif", if (preset.layer.bold) Typeface.BOLD else Typeface.NORMAL)
            textAlign = Paint.Align.CENTER
            textSize = size.width * 0.205f
            color = preset.layer.color
        }
        val label = preset.title
        val x = size.width / 2f
        val y = size.height / 2f + paint.textSize * 0.34f
        when (preset.title) {
            "Shadow" -> {
                val shadow = Paint(paint).apply { color = 0xFF008B96.toInt() }
                canvas.drawText(label, x + 2f, y + 4f, shadow)
                canvas.drawText(label, x, y, paint)
            }
            "Bend" -> {
                val path = Path().apply {
                    moveTo(x - size.width * 0.43f, y + 4f)
                    cubicTo(x - size.width * 0.22f, y - 19f, x + size.width * 0.22f, y - 19f, x + size.width * 0.43f, y + 4f)
                }
                canvas.drawTextOnPath(label, path, 0f, 0f, paint.apply { color = 0xFFFF70AE.toInt() })
            }
            "Stroke" -> {
                val outline = Paint(paint).apply {
                    color = 0xFF171717.toInt()
                    style = Paint.Style.STROKE
                    strokeWidth = 2.2f
                }
                canvas.drawText(label, x, y, outline)
                canvas.drawText(label, x, y, paint.apply { color = Color.White.toArgb() })
            }
            "3D" -> {
                val extrusion = Paint(paint).apply { color = 0xFF111111.toInt() }
                for (step in 8 downTo 1) canvas.drawText(label, x + step * 1.4f, y + step * 1.4f, extrusion)
                canvas.drawText(label, x, y, paint.apply { color = 0xFF050505.toInt() })
            }
            else -> {
                paint.shader = LinearGradient(
                    x - size.width * 0.35f, y - 10f, x + size.width * 0.35f, y + 10f,
                    0xFFFF4E81.toInt(), 0xFF55C7F2.toInt(), Shader.TileMode.CLAMP,
                )
                canvas.drawText("Gradient", x, y, paint.apply { textSize = size.width * 0.155f })
            }
        }
        canvas.restoreToCount(save)
    }
}

private enum class HomeGlyphKind { Settings, Palette, Gallery }

@Composable
private fun HomeGlyph(kind: HomeGlyphKind, tint: Color, modifier: Modifier = Modifier) {
    Canvas(modifier) {
        val c = drawContext.canvas.nativeCanvas
        val centerX = size.width / 2f
        val centerY = size.height / 2f
        val unit = size.minDimension
        val p = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = tint.toArgb()
            style = Paint.Style.STROKE
            strokeWidth = unit * 0.075f
            strokeCap = Paint.Cap.ROUND
            strokeJoin = Paint.Join.ROUND
        }
        when (kind) {
            HomeGlyphKind.Settings -> {
                val radius = unit * 0.28f
                for (i in 0 until 8) {
                    val angle = Math.toRadians(i * 45.0)
                    val inner = radius * 0.82f
                    val outer = radius * 1.35f
                    c.drawLine(
                        centerX + cos(angle).toFloat() * inner,
                        centerY + sin(angle).toFloat() * inner,
                        centerX + cos(angle).toFloat() * outer,
                        centerY + sin(angle).toFloat() * outer,
                        p,
                    )
                }
                c.drawCircle(centerX, centerY, radius, p)
                c.drawCircle(centerX, centerY, radius * 0.34f, p)
            }
            HomeGlyphKind.Palette -> {
                p.style = Paint.Style.FILL
                c.drawCircle(centerX, centerY, unit * 0.44f, p)
                val dots = listOf(
                    0xFFE84E61.toInt(), 0xFFFFC84A.toInt(), 0xFF5DBD80.toInt(),
                    0xFF58A8E8.toInt(), 0xFFA47ADB.toInt(),
                )
                dots.forEachIndexed { i, color ->
                    val angle = Math.toRadians(-135.0 + i * 55.0)
                    val dot = Paint(Paint.ANTI_ALIAS_FLAG).apply { this.color = color }
                    c.drawCircle(
                        centerX + cos(angle).toFloat() * unit * 0.23f,
                        centerY + sin(angle).toFloat() * unit * 0.23f,
                        unit * 0.055f,
                        dot,
                    )
                }
                c.drawCircle(centerX + unit * 0.22f, centerY + unit * 0.20f, unit * 0.11f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFF111111.toInt() })
            }
            HomeGlyphKind.Gallery -> {
                val left = centerX - unit * 0.37f
                val top = centerY - unit * 0.29f
                val right = centerX + unit * 0.37f
                val bottom = centerY + unit * 0.30f
                c.drawRoundRect(left, top, right, bottom, unit * 0.06f, unit * 0.06f, p)
                p.style = Paint.Style.FILL
                c.drawCircle(centerX + unit * 0.17f, centerY - unit * 0.10f, unit * 0.055f, p)
                val mountain = Path().apply {
                    moveTo(left + unit * 0.07f, bottom - unit * 0.06f)
                    lineTo(centerX - unit * 0.08f, centerY + unit * 0.01f)
                    lineTo(centerX + unit * 0.02f, centerY + unit * 0.10f)
                    lineTo(centerX + unit * 0.16f, centerY - unit * 0.02f)
                    lineTo(right - unit * 0.07f, bottom - unit * 0.06f)
                    close()
                }
                c.drawPath(mountain, p)
            }
        }
    }
}
