package dev.banatext.app.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp

/**
 * Original, hand-drawn 24dp-viewport icons for the BanaText preview shell.
 * Drawn with primitives only — no third-party assets. Each icon is a simple
 * stroke glyph on a dark background, matching the audited reference style of
 * light-outline icons on dark chrome.
 */
enum class Glyph {
    STYLE, FONT, FORMAT, COLOR, STROKE, HIGHLIGHT, BACKGROUND, SPACING, POSITION,
    ROTATE3D, DEPTH3D, PERSPECTIVE, BEND, SHADOW, GRADIENT, TEXTURE, OPACITY, ERASE,
    BACK, GRID, UNDO, REDO, ADD, STYLE_DIAMOND, EXPORT, CHECK,
}

@Composable
fun GlyphIcon(
    glyph: Glyph,
    size: Dp,
    tint: Color,
    disabled: Boolean = false,
    modifier: Modifier = Modifier,
) {
    val alpha = if (disabled) 0.35f else 1f
    val color = tint.copy(alpha = alpha)
    Canvas(modifier = modifier) {
        val s = this.size.width / 24f

        fun v(x: Float) = x * s
        fun p(x: Float, y: Float) = Offset(x * s, y * s)
        fun stroke(w: Float = 1.8f) = Stroke(width = w * s, cap = androidx.compose.ui.graphics.StrokeCap.Round,
            join = androidx.compose.ui.graphics.StrokeJoin.Round)

        fun outlineRect(left: Float, top: Float, right: Float, bottom: Float, w: Float = 1.8f) {
            drawRect(
                color = color,
                topLeft = Offset(v(left), v(top)),
                size = Size(v(right - left), v(bottom - top)),
                style = stroke(w),
            )
        }

        fun line(x1: Float, y1: Float, x2: Float, y2: Float, w: Float = 1.8f) {
            drawLine(color, p(x1, y1), p(x2, y2), w * s, cap = androidx.compose.ui.graphics.StrokeCap.Round)
        }

        fun circle(cx: Float, cy: Float, r: Float, filled: Boolean = false, w: Float = 1.8f) {
            drawCircle(color, v(r), p(cx, cy), style = if (filled) androidx.compose.ui.graphics.drawscope.Fill else stroke(w))
        }

        fun path(block: Path.() -> Unit, w: Float = 1.8f, filled: Boolean = false) {
            val path = Path().apply(block)
            drawPath(path, color, style = if (filled) androidx.compose.ui.graphics.drawscope.Fill else stroke(w))
        }

        when (glyph) {
            Glyph.STYLE -> {
                outlineRect(5f, 4f, 19f, 20f)
                line(14f, 4f, 14f, 9f)
                line(14f, 9f, 19f, 9f)
            }

            Glyph.FONT -> {
                line(5f, 19f, 12f, 5f)
                line(12f, 5f, 19f, 19f)
                line(7.9f, 13.9f, 16.1f, 13.9f)
            }

            Glyph.FORMAT -> {
                line(4f, 17.9f, 9.6f, 5f)
                line(9.6f, 5f, 15.2f, 17.9f)
                line(6.4f, 13.4f, 12.8f, 13.4f)
                circle(17.6f, 16.4f, 1.5f, filled = true)
            }

            Glyph.COLOR -> {
                circle(12f, 12f, 7.2f)
                circle(9f, 11.4f, 1.25f, filled = true)
                circle(12f, 8.4f, 1.25f, filled = true)
                circle(15f, 11.4f, 1.25f, filled = true)
            }

            Glyph.STROKE -> {
                outlineRect(5f, 5f, 19f, 19f, 2.1f)
            }

            Glyph.HIGHLIGHT -> {
                path({
                    moveTo(7f, 13.3f)
                    lineTo(12.6f, 7.7f)
                    lineTo(17.1f, 12.2f)
                    lineTo(11.5f, 17.8f)
                    lineTo(7.2f, 19.2f)
                    close()
                })
                line(5f, 21f, 10.6f, 21f)
            }

            Glyph.BACKGROUND -> {
                drawRect(color.copy(alpha = 0.28f), topLeft = Offset(v(4f), v(4f)),
                    size = Size(v(16f), v(16f)))
                outlineRect(4f, 4f, 20f, 20f, 1.6f)
                line(8.2f, 15.6f, 12f, 8.4f)
                line(12f, 8.4f, 15.8f, 15.6f)
                line(9.8f, 12.6f, 14.2f, 12.6f)
            }

            Glyph.SPACING -> {
                line(3.5f, 12f, 20.5f, 12f)
                line(3.5f, 12f, 7.2f, 8.6f)
                line(3.5f, 12f, 7.2f, 15.4f)
                line(20.5f, 12f, 16.8f, 8.6f)
                line(20.5f, 12f, 16.8f, 15.4f)
            }

            Glyph.POSITION -> {
                line(12f, 3f, 12f, 21f)
                line(3f, 12f, 21f, 12f)
                line(12f, 3f, 9.4f, 5.6f)
                line(12f, 3f, 14.6f, 5.6f)
                line(12f, 21f, 9.4f, 18.4f)
                line(12f, 21f, 14.6f, 18.4f)
                line(3f, 12f, 5.6f, 9.4f)
                line(3f, 12f, 5.6f, 14.6f)
                line(21f, 12f, 18.4f, 9.4f)
                line(21f, 12f, 18.4f, 14.6f)
            }

            Glyph.ROTATE3D -> {
                drawArc(
                    color = color,
                    startAngle = -35f,
                    sweepAngle = 285f,
                    useCenter = false,
                    topLeft = Offset(v(4.5f), v(4.5f)),
                    size = Size(v(15f), v(15f)),
                    style = stroke(1.9f),
                )
                line(12.2f, 2.4f, 18.6f, 3.6f)
                line(18.6f, 3.6f, 17.4f, 9.8f)
            }

            Glyph.DEPTH3D -> {
                path({
                    moveTo(12f, 3.6f)
                    lineTo(19.6f, 7.9f)
                    lineTo(19.6f, 16.1f)
                    lineTo(12f, 20.4f)
                    lineTo(4.4f, 16.1f)
                    lineTo(4.4f, 7.9f)
                    close()
                })
                line(12f, 12f, 4.4f, 7.9f)
                line(12f, 12f, 19.6f, 7.9f)
                line(12f, 12f, 12f, 20.4f)
            }

            Glyph.PERSPECTIVE -> {
                path({
                    moveTo(6.5f, 6f)
                    lineTo(17.5f, 8.4f)
                    lineTo(15.4f, 18f)
                    lineTo(8.6f, 15.6f)
                    close()
                })
            }

            Glyph.BEND -> {
                path({
                    moveTo(4f, 16.5f)
                    quadraticBezierTo(12f, 3.5f, 20f, 16.5f)
                })
            }

            Glyph.SHADOW -> {
                outlineRect(9f, 9f, 20f, 20f, 1.5f)
                drawRect(color.copy(alpha = 0.85f), topLeft = Offset(v(4f), v(4f)),
                    size = Size(v(11f), v(11f)))
            }

            Glyph.GRADIENT -> {
                outlineRect(4f, 6f, 20f, 18f, 1.7f)
                line(9f, 18f, 15.5f, 6f)
                line(12.4f, 18f, 18.4f, 6f)
            }

            Glyph.TEXTURE -> {
                outlineRect(4f, 5.5f, 20f, 18.5f, 1.7f)
                circle(9.2f, 10.6f, 1.3f, filled = true)
                path({
                    moveTo(5.6f, 16f)
                    lineTo(10.4f, 11.6f)
                    lineTo(13.6f, 14.6f)
                    lineTo(16f, 12.2f)
                    lineTo(19.2f, 15.6f)
                })
            }

            Glyph.OPACITY -> {
                path({
                    moveTo(12f, 4f)
                    cubicTo(12f, 4f, 6.6f, 11.2f, 6.6f, 15.4f)
                    cubicTo(6.6f, 18.4f, 8.9f, 20.6f, 12f, 20.6f)
                    cubicTo(15.1f, 20.6f, 17.4f, 18.4f, 17.4f, 15.4f)
                    cubicTo(17.4f, 11.2f, 12f, 4f, 12f, 4f)
                    close()
                })
            }

            Glyph.ERASE -> {
                path({
                    moveTo(8f, 15.2f)
                    lineTo(14.3f, 8.9f)
                    lineTo(18.8f, 13.4f)
                    lineTo(12.5f, 19.7f)
                    lineTo(9f, 19.7f)
                    close()
                })
                line(5f, 20.8f, 19f, 20.8f)
            }

            Glyph.BACK -> {
                line(15f, 6f, 9f, 12f)
                line(9f, 12f, 15f, 18f)
                line(9f, 12f, 21f, 12f)
            }

            Glyph.GRID -> {
                outlineRect(4f, 4f, 20f, 20f, 1.6f)
                line(9.33f, 4f, 9.33f, 20f)
                line(14.67f, 4f, 14.67f, 20f)
                line(4f, 9.33f, 20f, 9.33f)
                line(4f, 14.67f, 20f, 14.67f)
            }

            Glyph.UNDO -> {
                drawArc(
                    color = color,
                    startAngle = 60f,
                    sweepAngle = 240f,
                    useCenter = false,
                    topLeft = Offset(v(5f), v(4f)),
                    size = Size(v(14f), v(12f)),
                    style = stroke(1.9f),
                )
                line(6.2f, 3f, 4.4f, 9.6f)
                line(4.4f, 9.6f, 10.6f, 8.9f)
            }

            Glyph.REDO -> {
                drawArc(
                    color = color,
                    startAngle = 180f,
                    sweepAngle = 240f,
                    useCenter = false,
                    topLeft = Offset(v(5f), v(4f)),
                    size = Size(v(14f), v(12f)),
                    style = stroke(1.9f),
                )
                line(17.8f, 3f, 19.6f, 9.6f)
                line(19.6f, 9.6f, 13.4f, 8.9f)
            }

            Glyph.ADD -> {
                line(12f, 5f, 12f, 19f)
                line(5f, 12f, 19f, 12f)
            }

            Glyph.STYLE_DIAMOND -> {
                path({
                    moveTo(12f, 3.5f)
                    lineTo(20.5f, 12f)
                    lineTo(12f, 20.5f)
                    lineTo(3.5f, 12f)
                    close()
                })
                circle(12f, 12f, 1.4f, filled = true)
            }

            Glyph.EXPORT -> {
                drawCircle(color, v(9.4f), p(12f, 12f), style = androidx.compose.ui.graphics.drawscope.Fill)
                val dark = Color(0xFF121212)
                drawLine(dark, p(8f, 12f), p(16.4f, 12f), v(2.2f), cap = androidx.compose.ui.graphics.StrokeCap.Round)
                drawLine(dark, p(12.6f, 7.6f), p(16.6f, 12f), v(2.2f), cap = androidx.compose.ui.graphics.StrokeCap.Round)
                drawLine(dark, p(12.6f, 16.4f), p(16.6f, 12f), v(2.2f), cap = androidx.compose.ui.graphics.StrokeCap.Round)
            }
            Glyph.CHECK -> {
                path {
                    moveTo(4f, 12.5f)
                    lineTo(9.5f, 18f)
                    lineTo(20f, 6f)
                }
            }

        }
    }
}
