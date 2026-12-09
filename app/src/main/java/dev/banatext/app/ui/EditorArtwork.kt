package dev.banatext.app.ui

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.BitmapShader
import android.util.LruCache
import android.graphics.Canvas as NativeCanvas
import android.graphics.Color as NativeColor
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import android.graphics.PorterDuff
import android.graphics.PorterDuffXfermode
import android.graphics.BlurMaskFilter
import java.io.File
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.input.pointer.pointerInput
import dev.banatext.app.model.EditorDocument
import dev.banatext.app.model.MaskPoint
import dev.banatext.app.model.TextLayer
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin

@Composable
fun EditorArtwork(
    document: EditorDocument,
    selectedId: String?,
    showGrid: Boolean,
    backgroundBitmap: Bitmap?,
    onSelect: (String?) -> Unit,
    onMove: (String, Float, Float) -> Unit,
    onMoveStart: () -> Unit,
    onMoveEnd: () -> Unit,
    showSelection: Boolean = true,
    perspectiveSelection: Boolean = false,
    eraseMode: Boolean = false,
    onHandleAction: (String, String) -> Unit = { _, _ -> },
    onErasePoints: (List<MaskPoint>) -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val currentDocument by rememberUpdatedState(document)
    val currentSelectedId by rememberUpdatedState(selectedId)
    val currentOnSelect by rememberUpdatedState(onSelect)
    val currentOnMove by rememberUpdatedState(onMove)
    val currentOnMoveStart by rememberUpdatedState(onMoveStart)
    val currentOnMoveEnd by rememberUpdatedState(onMoveEnd)
    val currentShowSelection by rememberUpdatedState(showSelection)
    val currentPerspectiveSelection by rememberUpdatedState(perspectiveSelection)
    val currentEraseMode by rememberUpdatedState(eraseMode)
    val currentOnHandleAction by rememberUpdatedState(onHandleAction)
    val currentOnErasePoints by rememberUpdatedState(onErasePoints)

    Canvas(
        modifier = modifier.fillMaxSize()
            .pointerInput(Unit) {
                detectTapGestures { point ->
                    val selected = currentSelectedId
                    val handleAction = if (selected != null && currentShowSelection && !currentEraseMode) {
                        hitHandle(currentDocument, selected, point.x, point.y, size.width.toFloat(), size.height.toFloat(), currentPerspectiveSelection)
                    } else null
                    if (handleAction != null && selected != null) {
                        currentOnHandleAction(handleAction, selected)
                    } else {
                        currentOnSelect(hitTest(currentDocument, point.x, point.y, size.width.toFloat(), size.height.toFloat()))
                    }
                }
            }
            .pointerInput(Unit) {
                var draggingId: String? = null
                val erasePoints = mutableListOf<MaskPoint>()
                fun normalized(point: Offset): MaskPoint {
                    val side = min(size.width, size.height)
                    val left = (size.width - side) / 2f
                    val top = (size.height - side) / 2f
                    return MaskPoint(
                        x = ((point.x - left) / side).coerceIn(0f, 1f),
                        y = ((point.y - top) / side).coerceIn(0f, 1f),
                    )
                }
                detectDragGestures(
                    onDragStart = { point ->
                        if (currentEraseMode) {
                            erasePoints.clear()
                            erasePoints += normalized(point)
                        } else {
                            draggingId = hitTest(currentDocument, point.x, point.y, size.width.toFloat(), size.height.toFloat()) ?: currentSelectedId
                            draggingId?.let {
                                currentOnSelect(it)
                                currentOnMoveStart()
                            }
                        }
                    },
                    onDrag = { change, drag ->
                        change.consume()
                        if (currentEraseMode) {
                            erasePoints += normalized(change.position)
                        } else {
                            draggingId?.let { currentOnMove(it, drag.x / size.width, drag.y / size.height) }
                        }
                    },
                    onDragEnd = {
                        if (currentEraseMode && erasePoints.isNotEmpty()) currentOnErasePoints(erasePoints.toList())
                        if (!currentEraseMode && draggingId != null) currentOnMoveEnd()
                        draggingId = null
                        erasePoints.clear()
                    },
                    onDragCancel = {
                        if (!currentEraseMode && draggingId != null) currentOnMoveEnd()
                        draggingId = null
                        erasePoints.clear()
                    },
                )
            },
    ) {
        drawIntoCanvas { composeCanvas ->
            val canvas = composeCanvas.nativeCanvas
            val checkpoint = canvas.save()
            canvas.drawColor(0xFF505050.toInt())
            val side = min(size.width, size.height)
            canvas.translate((size.width - side) / 2f, (size.height - side) / 2f)
            canvas.clipRect(0f, 0f, side, side)
            canvas.scale(side / document.width, side / document.height)
            drawChecker(canvas, document.width.toFloat(), document.height.toFloat(), 18f)

            if (document.backgroundColor != NativeColor.TRANSPARENT) {
                canvas.drawColor(document.backgroundColor)
            }
            if (document.gradientEnabled) {
                val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    shader = makeGradient(document.gradientStart, document.gradientEnd, document.gradientAngle, document.width, document.height)
                }
                canvas.drawRect(0f, 0f, document.width.toFloat(), document.height.toFloat(), paint)
            }
            backgroundBitmap?.let { bitmap ->
                canvas.drawBitmap(
                    bitmap, null, fitRect(bitmap.width, bitmap.height, document.width, document.height),
                    Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG),
                )
            }
            document.layers.forEach { layer ->
                drawLayer(canvas, layer, document.width, document.height)
                if (layer.id == selectedId && showSelection && !eraseMode) {
                    drawSelection(canvas, layer, document.width, document.height, perspectiveSelection)
                }
            }
            if (showGrid) drawGuides(canvas, document.width.toFloat(), document.height.toFloat())
            canvas.restoreToCount(checkpoint)
        }
    }
}

/** Render document output without the transparency checker or editor selection UI. */
fun renderDocumentBitmap(document: EditorDocument, backgroundBitmap: Bitmap?): Bitmap {
    val width = document.width.coerceIn(64, 8192)
    val height = document.height.coerceIn(64, 8192)
    val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
    val canvas = NativeCanvas(bitmap)
    canvas.drawColor(NativeColor.TRANSPARENT, PorterDuff.Mode.CLEAR)
    if (document.backgroundColor != NativeColor.TRANSPARENT) canvas.drawColor(document.backgroundColor)
    if (document.gradientEnabled) {
        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = makeGradient(document.gradientStart, document.gradientEnd, document.gradientAngle, width, height)
        }
        canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), paint)
    }
    backgroundBitmap?.let { image ->
        canvas.drawBitmap(image, null, fitRect(image.width, image.height, width, height), Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG))
    }
    document.layers.forEach { drawLayer(canvas, it, width, height) }
    return bitmap
}

private fun drawChecker(canvas: NativeCanvas, width: Float, height: Float, cell: Float) {
    val light = Paint().apply { color = 0xFF999999.toInt() }
    val dark = Paint().apply { color = 0xFF666666.toInt() }
    canvas.drawColor(0xFF666666.toInt())
    var y = 0f
    var row = 0
    while (y < height) {
        var x = 0f
        var col = 0
        while (x < width) {
            canvas.drawRect(x, y, x + cell, y + cell, if ((row + col) % 2 == 0) light else dark)
            x += cell
            col++
        }
        y += cell
        row++
    }
}

private fun drawGuides(canvas: NativeCanvas, width: Float, height: Float) {
    val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = 0x6659C2FF
        strokeWidth = 2f
        style = Paint.Style.STROKE
    }
    for (i in 1..3) {
        val x = width * i / 4f
        val y = height * i / 4f
        canvas.drawLine(x, 0f, x, height, paint)
        canvas.drawLine(0f, y, width, y, paint)
    }
}

private fun makeGradient(start: Int, end: Int, angle: Float, width: Int, height: Int): Shader {
    val radians = Math.toRadians(angle.toDouble())
    val dx = cos(radians).toFloat() * width / 2f
    val dy = sin(radians).toFloat() * height / 2f
    return LinearGradient(
        width / 2f - dx, height / 2f - dy,
        width / 2f + dx, height / 2f + dy,
        start, end, Shader.TileMode.CLAMP,
    )
}

private fun fitRect(imageWidth: Int, imageHeight: Int, width: Int, height: Int): RectF {
    val scale = max(width.toFloat() / imageWidth, height.toFloat() / imageHeight)
    val w = imageWidth * scale
    val h = imageHeight * scale
    return RectF((width - w) / 2f, (height - h) / 2f, (width + w) / 2f, (height + h) / 2f)
}

private object TypefaceCache {
    private val cache = LruCache<String, Typeface>(32)
    fun get(path: String): Typeface? = synchronized(cache) {
        cache.get(path) ?: runCatching { Typeface.createFromFile(path) }.getOrNull()?.also { cache.put(path, it) }
    }
}

private object TextureBitmapCache {
    private val cache = object : LruCache<String, Bitmap>(16 * 1024) {
        override fun sizeOf(key: String, value: Bitmap): Int = (value.byteCount / 1024).coerceAtLeast(1)
    }
    fun get(path: String): Bitmap? = synchronized(cache) {
        cache.get(path) ?: runCatching { BitmapFactory.decodeFile(path) }.getOrNull()?.also { cache.put(path, it) }
    }
}

private fun textPaint(layer: TextLayer): Paint {
    val typefaceStyle = when {
        layer.bold && layer.italic -> Typeface.BOLD_ITALIC
        layer.bold -> Typeface.BOLD
        layer.italic -> Typeface.ITALIC
        else -> Typeface.NORMAL
    }
    val typeface = layer.fontPath?.let { path -> TypefaceCache.get(path) } ?: Typeface.create(layer.fontFamily, typefaceStyle)
    return Paint(Paint.ANTI_ALIAS_FLAG or Paint.SUBPIXEL_TEXT_FLAG).apply {
        this.typeface = typeface
        textSize = layer.fontSize
        textAlign = Paint.Align.CENTER
        color = layer.color
        alpha = (layer.opacity.coerceIn(0f, 1f) * 255).toInt()
        isUnderlineText = layer.underline
        isStrikeThruText = layer.strike
    }
}

private fun linesFor(layer: TextLayer, paint: Paint? = null): List<String> {
    val raw = layer.text.split('\n')
    if (paint == null || layer.wrapWidth <= 1f) return raw.ifEmpty { listOf("") }
    return buildList {
        raw.forEach { paragraph ->
            if (paragraph.isEmpty()) {
                add("")
            } else {
                var line = ""
                paragraph.split(Regex("\\s+")).forEach { word ->
                    val candidate = if (line.isEmpty()) word else "$line $word"
                    if (line.isNotEmpty() && paint.measureText(candidate) > layer.wrapWidth) {
                        add(line)
                        line = word
                    } else line = candidate
                }
                add(line)
            }
        }
    }.ifEmpty { listOf("") }
}

private fun measuredWidth(paint: Paint, text: String, spacing: Float): Float =
    (paint.measureText(text) + spacing * (text.length - 1).coerceAtLeast(0)).coerceAtLeast(1f)

private fun anchorFor(layer: TextLayer, width: Int): Float = layer.x * width

private fun drawTrackedText(
    canvas: NativeCanvas,
    layer: TextLayer,
    paint: Paint,
    text: String,
    baseline: Float,
    documentWidth: Int,
) {
    val anchor = anchorFor(layer, documentWidth)
    val alignment = when (layer.alignment) {
        "left" -> Paint.Align.LEFT
        "right" -> Paint.Align.RIGHT
        else -> Paint.Align.CENTER
    }
    if (layer.bend != 0f) {
        val totalWidth = measuredWidth(paint, text, layer.letterSpacing)
        val bendAmount = layer.bend.coerceIn(-100f, 100f) / 100f * layer.fontSize * 0.55f
        val path = Path().apply {
            moveTo(anchor - totalWidth / 2f, baseline)
            cubicTo(
                anchor - totalWidth / 4f, baseline - bendAmount,
                anchor + totalWidth / 4f, baseline - bendAmount,
                anchor + totalWidth / 2f, baseline,
            )
        }
        paint.textAlign = Paint.Align.LEFT
        canvas.drawTextOnPath(text, path, 0f, 0f, paint)
        return
    }
    if (layer.letterSpacing == 0f || text.length < 2) {
        paint.textAlign = alignment
        canvas.drawText(text, anchor, baseline, paint)
        return
    }
    val total = measuredWidth(paint, text, layer.letterSpacing)
    var cursor = when (alignment) {
        Paint.Align.LEFT -> anchor
        Paint.Align.RIGHT -> anchor - total
        else -> anchor - total / 2f
    }
    val leftPaint = Paint(paint).apply { textAlign = Paint.Align.LEFT }
    text.forEach { character ->
        val part = character.toString()
        canvas.drawText(part, cursor, baseline, leftPaint)
        cursor += leftPaint.measureText(part) + layer.letterSpacing
    }
}

private fun textBounds(layer: TextLayer, paint: Paint, width: Int, height: Int): RectF {
    val lines = linesFor(layer, fill)
    val textWidth = (lines.maxOfOrNull { measuredWidth(paint, it, layer.letterSpacing) } ?: 1f).coerceAtLeast(1f)
    val fm = paint.fontMetrics
    val lineHeight = fm.descent - fm.ascent + layer.lineSpacing
    val textHeight = (lineHeight * lines.size).coerceAtLeast(layer.fontSize)
    val anchorX = layer.x * width
    val left = when (layer.alignment) {
        "left" -> anchorX
        "right" -> anchorX - textWidth
        else -> anchorX - textWidth / 2f
    }
    val top = layer.y * height - textHeight / 2f
    return RectF(left, top, left + textWidth, top + textHeight)
}

private fun drawTextLines(
    canvas: NativeCanvas,
    layer: TextLayer,
    paint: Paint,
    lines: List<String>,
    lineHeight: Float,
    metrics: Paint.FontMetrics,
    width: Int,
    height: Int,
) {
    lines.forEachIndexed { index, line ->
        val baseline = layer.y * height - lineHeight * (lines.size - 1) / 2f +
            index * lineHeight - (metrics.ascent + metrics.descent) / 2f
        drawTrackedText(canvas, layer, paint, line, baseline, width)
    }
}

private fun drawLayer(canvas: NativeCanvas, layer: TextLayer, width: Int, height: Int) {
    val fill = textPaint(layer)
    val lines = linesFor(layer, fill)
    val metrics = fill.fontMetrics
    val lineHeight = metrics.descent - metrics.ascent + layer.lineSpacing
    val bounds = textBounds(layer, fill, width, height)
    val centreX = layer.x * width
    val centreY = layer.y * height
    val layerCheckpoint = canvas.saveLayer(RectF(0f, 0f, width.toFloat(), height.toFloat()), null)
    val checkpoint = canvas.save()

    canvas.translate(centreX, centreY)
    val skew = layer.perspective.coerceIn(0, 4) * 0.025f
    if (skew != 0f) canvas.skew(skew, -skew * 0.35f)
    canvas.translate(-centreX, -centreY)
    val horizontalRadians = Math.toRadians(layer.horizontalRotation.toDouble()).toFloat()
    val verticalRadians = Math.toRadians(layer.verticalRotation.toDouble()).toFloat()
    val horizontalScale = cos(horizontalRadians).coerceIn(0.25f, 1f)
    val verticalScale = cos(verticalRadians).coerceIn(0.25f, 1f)
    canvas.translate(centreX, centreY)
    canvas.scale(horizontalScale, verticalScale)
    canvas.skew(sin(horizontalRadians) * 0.35f, -sin(verticalRadians) * 0.22f)
    canvas.translate(-centreX, -centreY)
    canvas.rotate(layer.rotation, centreX, centreY)

    // Extrusion is rendered behind the face, so the original glyph remains crisp.
    if (layer.depthEnabled && layer.depth > 0f) {
        val depthPaint = Paint(fill).apply {
            shader = null
            color = layer.depthColor
            alpha = (layer.opacity * (255f - layer.darken * 1.6f).coerceAtLeast(30f)).toInt()
            style = Paint.Style.FILL
        }
        for (step in layer.depth.toInt().coerceIn(0, 30) downTo 1) {
            canvas.save()
            canvas.translate(step * 0.75f, step * 0.75f)
            drawTextLines(canvas, layer, depthPaint, lines, lineHeight, metrics, width, height)
            canvas.restore()
        }
    }

    if (layer.shadowOpacity > 0f && layer.shadowBlur > 0f) {
        val shadowPaint = Paint(fill).apply {
            color = layer.shadowColor
            alpha = (layer.shadowOpacity.coerceIn(0f, 1f) * 255).toInt()
            setShadowLayer(layer.shadowBlur, layer.shadowX, layer.shadowY, layer.shadowColor)
        }
        drawTextLines(canvas, layer, shadowPaint, lines, lineHeight, metrics, width, height)
        shadowPaint.clearShadowLayer()
    }

    if (layer.backgroundOpacity > 0f && layer.backgroundColor != NativeColor.TRANSPARENT) {
        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = layer.backgroundColor
            alpha = (layer.backgroundOpacity.coerceIn(0f, 1f) * 255).toInt()
        }
        val rect = RectF(bounds).apply { inset(-layer.backgroundPadding, -layer.backgroundPadding * 0.6f) }
        canvas.drawRoundRect(rect, layer.backgroundRadius, layer.backgroundRadius, paint)
    }

    if (layer.highlightEnabled && layer.highlightOpacity > 0f) {
        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = layer.highlightColor
            alpha = (layer.highlightOpacity.coerceIn(0f, 1f) * 255).toInt()
        }
        lines.forEachIndexed { index, line ->
            val lineWidth = measuredWidth(fill, line, layer.letterSpacing)
            val left = when (layer.alignment) {
                "left" -> centreX
                "right" -> centreX - lineWidth
                else -> centreX - lineWidth / 2f
            }
            val top = centreY - lineHeight * (lines.size - 1) / 2f +
                index * lineHeight - layer.fontSize * 0.76f
            canvas.drawRoundRect(left - 6f, top, left + lineWidth + 6f, top + layer.fontSize, 7f, 7f, paint)
        }
    }

    if (layer.strokeWidth > 0f) {
        val stroke = Paint(fill).apply {
            shader = null
            style = Paint.Style.STROKE
            strokeWidth = layer.strokeWidth
            strokeJoin = Paint.Join.ROUND
            strokeCap = Paint.Cap.ROUND
            color = layer.strokeColor
        }
        drawTextLines(canvas, layer, stroke, lines, lineHeight, metrics, width, height)
    }
    if (layer.textureUri != null) {
        TextureBitmapCache.get(layer.textureUri)?.let { texture ->
            fill.shader = BitmapShader(texture, Shader.TileMode.REPEAT, Shader.TileMode.REPEAT)
        }
    } else if (layer.gradientEnabled) {
        fill.shader = makeGradient(layer.gradientStart, layer.gradientEnd, layer.gradientAngle, width, height)
    }
    drawTextLines(canvas, layer, fill, lines, lineHeight, metrics, width, height)
    canvas.restoreToCount(checkpoint)

    // Non-destructive erase history: the original text stays editable in the model;
    // ordered strokes are applied to an isolated renderer layer at preview/export time.
    layer.eraseStrokes.forEach { stroke ->
        if (stroke.points.isEmpty()) return@forEach
        val path = Path().apply {
            val first = stroke.points.first()
            moveTo(first.x * width, first.y * height)
            stroke.points.drop(1).forEach { point -> lineTo(point.x * width, point.y * height) }
        }
        if (stroke.mode == "restore") {
            val brushArea = Path()
            val brushPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                style = Paint.Style.STROKE
                strokeWidth = stroke.width.coerceIn(1f, 300f)
                strokeCap = Paint.Cap.ROUND
                strokeJoin = Paint.Join.ROUND
            }
            if (stroke.points.size == 1) {
                val point = stroke.points.first()
                brushArea.addCircle(point.x * width, point.y * height, stroke.width / 2f, Path.Direction.CW)
            } else brushPaint.getFillPath(path, brushArea)
            canvas.save()
            canvas.clipPath(brushArea)
            val restorePaint = textPaint(layer)
            if (layer.textureUri != null) {
                TextureBitmapCache.get(layer.textureUri)?.let { restorePaint.shader = BitmapShader(it, Shader.TileMode.REPEAT, Shader.TileMode.REPEAT) }
            } else if (layer.gradientEnabled) {
                restorePaint.shader = makeGradient(layer.gradientStart, layer.gradientEnd, layer.gradientAngle, width, height)
            }
            drawTextLines(canvas, layer, restorePaint, lines, lineHeight, metrics, width, height)
            canvas.restore()
        } else {
            val mask = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                style = Paint.Style.STROKE
                strokeWidth = stroke.width.coerceIn(1f, 300f)
                strokeCap = Paint.Cap.ROUND
                strokeJoin = Paint.Join.ROUND
                alpha = (stroke.opacity.coerceIn(0f, 1f) * 255).toInt()
                if (stroke.hardness < 1f) {
                    maskFilter = BlurMaskFilter((1f - stroke.hardness) * stroke.width * 0.45f, BlurMaskFilter.Blur.NORMAL)
                }
                xfermode = PorterDuffXfermode(PorterDuff.Mode.DST_OUT)
            }
            if (stroke.points.size == 1) {
                val point = stroke.points.first()
                canvas.drawCircle(point.x * width, point.y * height, stroke.width / 2f, mask)
            } else canvas.drawPath(path, mask)
        }
    }
    canvas.restoreToCount(layerCheckpoint)
}

private fun drawSelection(canvas: NativeCanvas, layer: TextLayer, width: Int, height: Int, perspective: Boolean) {
    val bounds = textBounds(layer, textPaint(layer), width, height)
    val checkpoint = canvas.save()
    canvas.rotate(layer.rotation, layer.x * width, layer.y * height)
    val box = RectF(bounds).apply { inset(-12f, -12f) }
    val border = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = 0xFF59C2FF.toInt()
        style = Paint.Style.STROKE
        strokeWidth = 2.5f
    }
    val handleFill = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFFF5FBFF.toInt() }
    val handleEdge = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = 0xFF59C2FF.toInt()
        style = Paint.Style.STROKE
        strokeWidth = 2.5f
    }
    canvas.drawRect(box, border)
    val halfX = (box.left + box.right) / 2f
    val halfY = (box.top + box.bottom) / 2f
    val points = if (perspective) {
        listOf(Offset(box.left, box.top), Offset(box.right, box.top), Offset(box.left, box.bottom), Offset(box.right, box.bottom))
    } else {
        listOf(
            Offset(box.left, box.top), Offset(halfX, box.top), Offset(box.right, box.top),
            Offset(box.left, halfY), Offset(box.right, halfY),
            Offset(box.left, box.bottom), Offset(halfX, box.bottom), Offset(box.right, box.bottom),
        )
    }
    points.forEach { point ->
        canvas.drawCircle(point.x, point.y, 9f, handleFill)
        canvas.drawCircle(point.x, point.y, 9f, handleEdge)
    }
    canvas.restoreToCount(checkpoint)
}

private fun hitHandle(
    document: EditorDocument,
    selectedId: String,
    viewX: Float,
    viewY: Float,
    viewWidth: Float,
    viewHeight: Float,
    perspective: Boolean,
): String? {
    val layer = document.layers.firstOrNull { it.id == selectedId } ?: return null
    val side = min(viewWidth, viewHeight)
    if (side <= 0f) return null
    val left = (viewWidth - side) / 2f
    val top = (viewHeight - side) / 2f
    val x = (viewX - left) / side * document.width
    val y = (viewY - top) / side * document.height
    val bounds = textBounds(layer, textPaint(layer), document.width, document.height).apply { inset(-12f, -12f) }
    val tolerance = (24f / side * document.width).coerceAtLeast(18f)
    fun near(px: Float, py: Float) = kotlin.math.hypot(x - px, y - py) <= tolerance
    if (perspective) return if (
        near(bounds.left, bounds.top) || near(bounds.right, bounds.top) ||
        near(bounds.left, bounds.bottom) || near(bounds.right, bounds.bottom)
    ) "perspective" else null
    return when {
        near(bounds.left, bounds.top) -> "delete"
        near(bounds.right, bounds.top) -> "rotate"
        near(bounds.left, bounds.bottom) -> "edit"
        near((bounds.left + bounds.right) / 2f - tolerance * 2f, bounds.bottom) -> "copy"
        near((bounds.left + bounds.right) / 2f + tolerance * 2f, bounds.bottom) -> "scale"
        near(bounds.right, bounds.bottom) -> "resize"
        else -> null
    }
}

private fun hitTest(
    document: EditorDocument,
    x: Float,
    y: Float,
    viewWidth: Float,
    viewHeight: Float,
): String? {
    val side = min(viewWidth, viewHeight)
    if (side <= 0f) return null
    val left = (viewWidth - side) / 2f
    val top = (viewHeight - side) / 2f
    val documentX = (x - left) / side * document.width
    val documentY = (y - top) / side * document.height
    if (documentX !in 0f..document.width.toFloat() || documentY !in 0f..document.height.toFloat()) return null
    return document.layers.asReversed().firstOrNull { layer ->
        val bounds = textBounds(layer, textPaint(layer), document.width, document.height)
        val padding = layer.fontSize / 3f
        documentX >= bounds.left - padding && documentX <= bounds.right + padding &&
            documentY >= bounds.top - padding && documentY <= bounds.bottom + padding
    }?.id
}

/** Small, independent artwork preview used by recent-project cards. */
fun renderDocumentThumbnail(
    document: EditorDocument,
    backgroundBitmap: Bitmap?,
    targetSize: Int = 224,
): Bitmap {
    val side = targetSize.coerceIn(96, 512)
    val bitmap = Bitmap.createBitmap(side, side, Bitmap.Config.ARGB_8888)
    val canvas = NativeCanvas(bitmap)
    canvas.drawColor(0xFF282828.toInt())
    canvas.save()
    canvas.scale(side.toFloat() / document.width, side.toFloat() / document.height)

    if (document.backgroundColor == NativeColor.TRANSPARENT && !document.gradientEnabled && backgroundBitmap == null) {
        drawChecker(canvas, document.width.toFloat(), document.height.toFloat(), 24f)
    } else if (document.backgroundColor != NativeColor.TRANSPARENT) {
        canvas.drawColor(document.backgroundColor)
    }
    if (document.gradientEnabled) {
        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = makeGradient(document.gradientStart, document.gradientEnd, document.gradientAngle, document.width, document.height)
        }
        canvas.drawRect(0f, 0f, document.width.toFloat(), document.height.toFloat(), paint)
    }
    backgroundBitmap?.let { image ->
        canvas.drawBitmap(image, null, fitRect(image.width, image.height, document.width, document.height), Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG))
    }
    document.layers.forEach { drawLayer(canvas, it, document.width, document.height) }
    canvas.restore()
    return bitmap
}
