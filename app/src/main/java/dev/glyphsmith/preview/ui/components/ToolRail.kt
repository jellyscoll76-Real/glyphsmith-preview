package dev.glyphsmith.preview.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.rememberScrollState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.material3.Text

/**
 * The audited bottom tool rail: one horizontally scrolling strip of the
 * 18 tools catalogued from the reference screenshots, in order. In this
 * preview build the tools are placeholders — horizontally scrolling is real,
 * but every tool tap is reported as "planned" rather than pretending to edit.
 */
data class RailTool(val label: String, val glyph: Glyph)

val RailTools: List<RailTool> = listOf(
    RailTool("Style", Glyph.STYLE),
    RailTool("Font", Glyph.FONT),
    RailTool("Format", Glyph.FORMAT),
    RailTool("Color", Glyph.COLOR),
    RailTool("Stroke", Glyph.STROKE),
    RailTool("Highlight", Glyph.HIGHLIGHT),
    RailTool("Background", Glyph.BACKGROUND),
    RailTool("Spacing", Glyph.SPACING),
    RailTool("Position", Glyph.POSITION),
    RailTool("3D Rotate", Glyph.ROTATE3D),
    RailTool("3D", Glyph.DEPTH3D),
    RailTool("Perspective", Glyph.PERSPECTIVE),
    RailTool("Bend", Glyph.BEND),
    RailTool("Shadow", Glyph.SHADOW),
    RailTool("Gradient", Glyph.GRADIENT),
    RailTool("Texture", Glyph.TEXTURE),
    RailTool("Opacity", Glyph.OPACITY),
    RailTool("Erase", Glyph.ERASE),
)

@Composable
fun ToolRail(
    onToolTap: (RailTool) -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(EditorMetrics.railHeight)
            .background(Color(EditorMetrics.chromeDark))
            .horizontalScroll(rememberScrollState()),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Spacer(Modifier.width(12.dp))
        RailTools.forEach { tool ->
            RailItem(tool) { onToolTap(tool) }
            Spacer(Modifier.width(6.dp))
        }
        Spacer(Modifier.width(12.dp))
    }
}

@Composable
private fun RailItem(tool: RailTool, onClick: () -> Unit) {
    Column(
        modifier = Modifier
            .width(60.dp)
            .clickable { onClick() }
            .padding(vertical = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        GlyphIcon(glyph = tool.glyph, size = EditorMetrics.railIconSize, tint = Color(0xFFE8E8E8))
        Spacer(Modifier.height(3.dp))
        Text(
            text = tool.label,
            color = Color(0xFFE8E8E8),
            fontSize = EditorMetrics.RAIL_LABEL_SP.sp,
            fontWeight = FontWeight.Medium,
            textAlign = TextAlign.Center,
            maxLines = 1,
        )
    }
}
