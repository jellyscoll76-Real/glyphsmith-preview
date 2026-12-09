package dev.glyphsmith.preview.ui

import android.graphics.Bitmap
import android.graphics.Canvas as NativeCanvas
import android.graphics.Color as NativeColor
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import android.graphics.PorterDuff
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
import dev.glyphsmith.preview.model.EditorDocument
import dev.glyphsmith.preview.model.TextLayer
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
    modifier: Modifier = Modifier,
) {
    val currentDocument by rememberUpdatedState(document)
    val currentSelectedId by rememberUpdatedState(selectedId)
    val currentOnSelect by rememberUpdatedState(onSelect)
    val currentOnMove by rememberUpdatedState(onMove)
    val currentOnMoveStart by rememberUpdatedState(onMoveStart)
    val currentOnMoveEnd by rememberUpdatedState(onMoveEnd)

    Canvas(
        modifier = modifier.fillMaxSize()
            .pointerInput(Unit) {
                detectTapGestures { point ->
                    currentOnSelect(hitTest(currentDocument, point.x, point.y, size.width.toFloat(), size.height.toFloat()))
                }
            }
            .pointerInput(Unit) {
                var draggingId: String? = null
                detectDragGestures(
                    onDragStart = { point ->
                        draggingId = hitTest(currentDocument, point.x, point.y, size.width.toFloat(), size.height.toFloat()) ?: currentSelectedId
                        if (draggingId != null) {
                            currentOnSelect(draggingId)
                            currentOnMoveStart()
                        }
                    },
                    onDrag = { change, drag ->
                        change.consume()
                        draggingId?.let { currentOnMove(it, drag.x / size.width, drag.y / size.height) }
                    },
                    onDragEnd = { if (draggingId != null) currentOnMoveEnd(); draggingId = null },
                    onDragCancel = { if (draggingId != null) currentOnMoveEnd(); draggingId = null },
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
                if (layer.id == selectedId) drawSelection(canvas, layer, document.width, document.height)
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

private fun textPaint(layer: TextLayer): Paint {
    val typefaceStyle = when {
        layer.bold && layer.italic -> Typeface.BOLD_ITALIC
        layer.bold -> Typeface.BOLD
        layer.italic -> Typeface.ITALIC
        else -> Typeface.NORMAL
    }
    return Paint(Paint.ANTI_ALIAS_FLAG or Paint.SUBPIXEL_TEXT_FLAG).apply {
        typeface = Typeface.create(layer.fontFamily, typefaceStyle)
        textSize = layer.fontSize
        textAlign = Paint.Align.CENTER
        color = layer.color
        alpha = (layer.opacity.coerceIn(0f, 1f) * 255).toInt()
        isUnderlineText = layer.underline
        isStrikeThruText = layer.strike
    }
}

private fun linesFor(layer: TextLayer): List<String> = layer.text.split('\n').ifEmpty { listOf("") }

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
    val lines = linesFor(layer)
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
    val lines = linesFor(layer)
    val metrics = fill.fontMetrics
    val lineHeight = metrics.descent - metrics.ascent + layer.lineSpacing
    val bounds = textBounds(layer, fill, width, height)
    val centreX = layer.x * width
    val centreY = layer.y * height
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
            color = layer.color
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

    if (layer.highlightOpacity > 0f) {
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
    if (layer.gradientEnabled) {
        fill.shader = makeGradient(layer.gradientStart, layer.gradientEnd, layer.gradientAngle, width, height)
    }
    drawTextLines(canvas, layer, fill, lines, lineHeight, metrics, width, height)
    canvas.restoreToCount(checkpoint)
}

private fun drawSelection(canvas: NativeCanvas, layer: TextLayer, width: Int, height: Int) {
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
    val points = listOf(
        Offset(box.left, box.top), Offset(halfX, box.top), Offset(box.right, box.top),
        Offset(box.left, halfY), Offset(box.right, halfY),
        Offset(box.left, box.bottom), Offset(halfX, box.bottom), Offset(box.right, box.bottom),
    )
    points.forEach { point ->
        canvas.drawCircle(point.x, point.y, 9f, handleFill)
        canvas.drawCircle(point.x, point.y, 9f, handleEdge)
    }
    canvas.restoreToCount(checkpoint)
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
