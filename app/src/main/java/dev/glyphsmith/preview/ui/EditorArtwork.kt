package dev.glyphsmith.preview.ui

import android.graphics.Bitmap
import android.graphics.Canvas as NativeCanvas
import android.graphics.Color as NativeColor
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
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
    modifier: Modifier = Modifier,
) {
    Canvas(
        modifier = modifier.fillMaxSize()
            .pointerInput(document, selectedId) {
                detectTapGestures { point ->
                    val hit = hitTest(document, point.x / size.width, point.y / size.height, size.width, size.height)
                    onSelect(hit ?: selectedId)
                }
            }
            .pointerInput(selectedId) {
                detectDragGestures { change, drag ->
                    change.consume()
                    selectedId?.let { onMove(it, drag.x / size.width, drag.y / size.height) }
                }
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
                val p = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    shader = makeGradient(document.gradientStart, document.gradientEnd, document.gradientAngle, document.width, document.height)
                }
                canvas.drawRect(0f, 0f, document.width.toFloat(), document.height.toFloat(), p)
            }
            backgroundBitmap?.let { bitmap ->
                val dst = fitRect(bitmap.width, bitmap.height, document.width, document.height)
                canvas.drawBitmap(bitmap, null, dst, Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG))
            }
            document.layers.forEach { layer ->
                drawLayer(canvas, layer)
                if (layer.id == selectedId) drawSelection(canvas, layer)
            }
            if (showGrid) drawGuides(canvas, document.width.toFloat(), document.height.toFloat())
            canvas.restoreToCount(checkpoint)
        }
    }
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
    val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0x6659C2FF; strokeWidth = 2f }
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
    return LinearGradient(width / 2f - dx, height / 2f - dy, width / 2f + dx, height / 2f + dy, start, end, Shader.TileMode.CLAMP)
}

private fun fitRect(imageWidth: Int, imageHeight: Int, width: Int, height: Int): RectF {
    val scale = max(width.toFloat() / imageWidth, height.toFloat() / imageHeight)
    val w = imageWidth * scale
    val h = imageHeight * scale
    return RectF((width - w) / 2f, (height - h) / 2f, (width + w) / 2f, (height + h) / 2f)
}

private fun textPaint(layer: TextLayer): Paint {
    val style = when {
        layer.bold && layer.italic -> Typeface.BOLD_ITALIC
        layer.bold -> Typeface.BOLD
        layer.italic -> Typeface.ITALIC
        else -> Typeface.NORMAL
    }
    return Paint(Paint.ANTI_ALIAS_FLAG or Paint.SUBPIXEL_TEXT_FLAG).apply {
        typeface = Typeface.create(layer.fontFamily, style)
        textSize = layer.fontSize
        textAlign = Paint.Align.CENTER
        color = layer.color
        alpha = (layer.opacity.coerceIn(0f, 1f) * 255).toInt()
        isUnderlineText = layer.underline
        isStrikeThruText = layer.strike
    }
}

private fun linesFor(layer: TextLayer): List<String> = layer.text.split('\n').ifEmpty { listOf("") }

private fun measureText(paint: Paint, text: String, spacing: Float): Float {
    if (text.isEmpty()) return 1f
    return paint.measureText(text) + spacing * (text.length - 1).coerceAtLeast(0)
}

private fun drawTrackedText(canvas: NativeCanvas, layer: TextLayer, paint: Paint, text: String, baseline: Float) {
    if (layer.letterSpacing == 0f || text.length < 2) {
        canvas.drawText(text, layer.x * 1080f, baseline, paint)
        return
    }
    val total = measureText(paint, text, layer.letterSpacing)
    var cursor = layer.x * 1080f - total / 2f
    val leftPaint = Paint(paint).apply { textAlign = Paint.Align.LEFT }
    text.forEach { character ->
        val piece = character.toString()
        canvas.drawText(piece, cursor, baseline, leftPaint)
        cursor += leftPaint.measureText(piece) + layer.letterSpacing
    }
}

private fun measure(layer: TextLayer, paint: Paint): RectF {
    val lines = linesFor(layer)
    val widths = lines.map { measureText(paint, it, layer.letterSpacing) }
    val fm = paint.fontMetrics
    val lineHeight = fm.descent - fm.ascent + layer.lineSpacing
    val width = (widths.maxOrNull() ?: 1f).coerceAtLeast(1f)
    val height = (lineHeight * lines.size).coerceAtLeast(layer.fontSize)
    return RectF(layer.x * 1080f - width / 2f, layer.y * 1080f - height / 2f, layer.x * 1080f + width / 2f, layer.y * 1080f + height / 2f)
}

private fun drawLines(canvas: NativeCanvas, layer: TextLayer, paint: Paint, lines: List<String>, lineHeight: Float, fm: Paint.FontMetrics) {
    lines.forEachIndexed { index, line ->
        val baseline = layer.y * 1080f - lineHeight * (lines.size - 1) / 2f + index * lineHeight - (fm.ascent + fm.descent) / 2f
        drawTrackedText(canvas, layer, paint, line, baseline)
    }
}

private fun drawLayer(canvas: NativeCanvas, layer: TextLayer) {
    val fill = textPaint(layer)
    val lines = linesFor(layer)
    val fm = fill.fontMetrics
    val lineHeight = fm.descent - fm.ascent + layer.lineSpacing
    val bounds = measure(layer, fill)
    val save = canvas.save()
    canvas.rotate(layer.rotation, layer.x * 1080f, layer.y * 1080f)

    if (layer.shadowOpacity > 0f && layer.shadowBlur > 0f) {
        val shadowPaint = Paint(fill).apply {
            color = layer.shadowColor
            alpha = (layer.shadowOpacity * 255).toInt()
            setShadowLayer(layer.shadowBlur, layer.shadowX, layer.shadowY, layer.shadowColor)
        }
        drawLines(canvas, layer, shadowPaint, lines, lineHeight, fm)
        shadowPaint.clearShadowLayer()
    }
    if (layer.backgroundOpacity > 0f && layer.backgroundColor != NativeColor.TRANSPARENT) {
        val p = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = layer.backgroundColor
            alpha = (layer.backgroundOpacity * 255).toInt()
        }
        val rect = RectF(bounds).apply { inset(-layer.backgroundPadding, -layer.backgroundPadding * 0.6f) }
        canvas.drawRoundRect(rect, layer.backgroundRadius, layer.backgroundRadius, p)
    }
    if (layer.highlightOpacity > 0f) {
        val p = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = layer.highlightColor
            alpha = (layer.highlightOpacity * 255).toInt()
        }
        lines.forEachIndexed { index, line ->
            val width = measureText(fill, line, layer.letterSpacing)
            val top = layer.y * 1080f - lineHeight * (lines.size - 1) / 2f + index * lineHeight - layer.fontSize * 0.76f
            canvas.drawRoundRect(layer.x * 1080f - width / 2f - 6f, top, layer.x * 1080f + width / 2f + 6f, top + layer.fontSize, 7f, 7f, p)
        }
    }
    if (layer.strokeWidth > 0f) {
        val stroke = Paint(fill).apply {
            style = Paint.Style.STROKE
            strokeWidth = layer.strokeWidth
            strokeJoin = Paint.Join.ROUND
            strokeCap = Paint.Cap.ROUND
            color = layer.strokeColor
        }
        drawLines(canvas, layer, stroke, lines, lineHeight, fm)
    }
    if (layer.gradientEnabled) fill.shader = makeGradient(layer.gradientStart, layer.gradientEnd, layer.gradientAngle, 1080, 1080)
    drawLines(canvas, layer, fill, lines, lineHeight, fm)

    if (layer.depthEnabled && layer.depth > 0f) {
        val depthPaint = Paint(fill).apply {
            shader = null; color = layer.color
            alpha = (layer.opacity * (255f - layer.darken * 1.6f).coerceAtLeast(30f)).toInt()
            style = Paint.Style.FILL
        }
        for (step in 1..layer.depth.toInt().coerceAtMost(30)) {
            canvas.translate(0.6f, 0.6f)
            drawLines(canvas, layer, depthPaint, lines, lineHeight, fm)
        }
    }
    canvas.restoreToCount(save)
}

private fun drawSelection(canvas: NativeCanvas, layer: TextLayer) {
    val bounds = measure(layer, textPaint(layer))
    val saved = canvas.save()
    canvas.rotate(layer.rotation, layer.x * 1080f, layer.y * 1080f)
    val border = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = 0xFF59C2FF.toInt(); style = Paint.Style.STROKE; strokeWidth = 2.5f
    }
    val b = RectF(bounds).apply { inset(-12f, -12f) }
    canvas.drawRect(b, border)
    val fill = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFFF5FBFF.toInt() }
    val edge = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = 0xFF59C2FF.toInt(); style = Paint.Style.STROKE; strokeWidth = 2.5f
    }
    val r = 9f
    listOf(
        Offset(b.left, b.top), Offset((b.left+b.right)/2f, b.top), Offset(b.right,b.top),
        Offset(b.left,(b.top+b.bottom)/2f), Offset(b.right,(b.top+b.bottom)/2f),
        Offset(b.left,b.bottom), Offset((b.left+b.right)/2f,b.bottom), Offset(b.right,b.bottom),
    ).forEach { point -> canvas.drawCircle(point.x, point.y, r, fill); canvas.drawCircle(point.x, point.y, r, edge) }
    canvas.restoreToCount(saved)
}

private fun hitTest(document: EditorDocument, x: Float, y: Float, viewWidth: Float, viewHeight: Float): String? {
    val side = min(viewWidth, viewHeight)
    val padX = (viewWidth - side) / 2f
    val padY = (viewHeight - side) / 2f
    val nx = (x * viewWidth - padX) / side
    val ny = (y * viewHeight - padY) / side
    if (nx !in 0f..1f || ny !in 0f..1f) return null
    return document.layers.asReversed().firstOrNull { layer ->
        val bounds = measure(layer, textPaint(layer))
        val pad = layer.fontSize / 3f
        nx * document.width >= bounds.left - pad && nx * document.width <= bounds.right + pad &&
            ny * document.height >= bounds.top - pad && ny * document.height <= bounds.bottom + pad
    }?.id
}
