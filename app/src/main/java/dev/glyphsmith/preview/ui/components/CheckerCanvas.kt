package dev.glyphsmith.preview.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.graphics.Color

/**
 * Transparent-canvas indicator: a checkerboard, as established by the audit
 * (12-ish px cells in the reference, #999999 / #666666).
 */
@Composable
fun CheckerboardBox(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val cellPx = EditorMetrics.checkerCell.toPx()
        val cols = kotlin.math.ceil(size.width / cellPx).toInt()
        val rows = kotlin.math.ceil(size.height / cellPx).toInt()
        val light = Color(EditorMetrics.checkerLight)
        val dark = Color(EditorMetrics.checkerDark)
        drawRect(dark)
        for (r in 0 until rows) {
            for (c in 0 until cols) {
                if ((r + c) % 2 == 0) {
                    drawRect(
                        color = light,
                        topLeft = Offset(c * cellPx, r * cellPx),
                        size = Size(cellPx, cellPx),
                    )
                }
            }
        }
    }
}

@Composable
private fun GridOverlay(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val lines = 8
        val stroke = 1.dp.toPx()
        val stepX = size.width / lines
        val stepY = size.height / lines
        val lineColor = Color(0x66000000)
        for (i in 1 until lines) {
            drawLine(lineColor, Offset(i * stepX, 0f), Offset(i * stepX, size.height), stroke)
            drawLine(lineColor, Offset(0f, i * stepY), Offset(size.width, i * stepY), stroke)
        }
    }
}

/**
 * Square canvas centered in the available space, with the audited #505050
 * letterbox filling the remainder. Caller supplies the height via [modifier].
 */
@Composable
fun SquareCanvas(
    side: Dp,
    showGrid: Boolean,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier.background(Color(EditorMetrics.letterboxDark)),
        contentAlignment = Alignment.Center,
    ) {
        Box(modifier = Modifier.size(side, side).clip(androidx.compose.ui.graphics.RectangleShape)) {
            CheckerboardBox(Modifier.fillMaxSize())
            if (showGrid) {
                GridOverlay(Modifier.fillMaxSize())
            }
        }
    }
}
