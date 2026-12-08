package dev.glyphsmith.preview.home

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.glyphsmith.preview.ui.components.EditorMetrics

private val Chrome = Color(EditorMetrics.chromeDark)
private val Panel = Color(EditorMetrics.panelDark)
private val Surface = Color(EditorMetrics.surfaceElevated)
private val Accent = Color(EditorMetrics.accentActive)
private val PrimaryFill = Color(EditorMetrics.primaryAction)

/**
 * Preview launcher: original identity, clearly labeled as an interim
 * development build. No store listings, no brand claims.
 */
@Composable
fun HomeScreen(
    onNewCanvas: () -> Unit,
    onRailPreview: () -> Unit,
    onAbout: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Chrome)
            .padding(horizontal = 24.dp, vertical = 28.dp),
    ) {
        val topSpacer = 28.dp
        Spacer(Modifier.height(topSpacer))
        Text(
            text = "G L Y P H S M I T H",
            color = Color.White,
            fontSize = 22.sp,
            fontWeight = FontWeight.ExtraBold,
        )
        Spacer(Modifier.height(4.dp))
        Text(
            text = "Independent, open-source text-on-image editor",
            color = Color(0xFF9E9E9E),
            fontSize = 13.sp,
        )
        Spacer(Modifier.height(2.dp))
        Text(
            text = "Preview · in development · nothing to edit yet",
            color = Accent,
            fontSize = 12.sp,
        )

        Spacer(Modifier.weight(1f))

        Text(
            text = "Start",
            color = Color(0xFFF2F2F2),
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
        )
        Spacer(Modifier.height(8.dp))
        PrimaryButton("New canvas — editor shell", onNewCanvas)
        Spacer(Modifier.height(10.dp))
        SecondaryButton("Preview tool rail (placeholder)", onRailPreview)
        Spacer(Modifier.height(10.dp))
        SecondaryButton("About & licenses", onAbout)

        Spacer(Modifier.weight(1f))

        Text(
            text = "v0.1.0-preview (1) · interim ID dev.glyphsmith.preview\n" +
                "Apache-2.0 · not affiliated with Add Text.\n" +
                "Projects and edits cannot be saved yet; see docs/milestones/.",
            color = Color(0xFF757575),
            fontSize = 11.sp,
            lineHeight = 16.sp,
        )
    }
}

@Composable
private fun PrimaryButton(label: String, onClick: () -> Unit) {
    ColumnButton(label, PrimaryFill, Color.White, onClick)
}

@Composable
private fun SecondaryButton(label: String, onClick: () -> Unit) {
    ColumnButton(label, Surface, Color(0xFFE0E0E0), onClick, border = Panel)
}

@Composable
private fun ColumnButton(
    label: String,
    fill: Color,
    text: Color,
    onClick: () -> Unit,
    border: Color? = null,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(48.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(fill)
            .let { mod -> if (border != null) mod.border(1.dp, border, RoundedCornerShape(12.dp)) else mod }
            .clickable { onClick() }
            .padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(label, color = text, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
    }
}
