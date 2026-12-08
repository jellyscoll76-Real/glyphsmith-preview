package dev.glyphsmith.preview.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val Chrome = Color(EditorMetrics.chromeDark)
private val Active = Color(EditorMetrics.accentActive)

/**
 * Familiar seven-slot top bar (audited in docs/M0-02/03):
 * back · grid · undo · + · redo · style · export.
 *
 * In this preview build only BACK and GRID are functional. Undo/redo are
 * intentionally disabled (no document model yet). The remaining slots report
 * themselves as placeholders — they are visually present but inert.
 */
@Composable
fun EditorTopBar(
    gridOn: Boolean,
    onToggleGrid: () -> Unit,
    onBack: () -> Unit,
    onPlanned: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(EditorMetrics.topBarHeight)
            .background(Chrome),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        TopBarButton(Glyph.BACK, "Back") { onBack() }
        TopBarButton(
            Glyph.GRID,
            "Grid",
            tint = if (gridOn) Active else Color.White,
            onClick = onToggleGrid,
        )
        TopBarButton(Glyph.UNDO, "Undo", enabled = false) { onPlanned("Undo") }
        TopBarButton(Glyph.ADD, "Add layer") { onPlanned("Add layer") }
        TopBarButton(Glyph.REDO, "Redo", enabled = false) { onPlanned("Redo") }
        TopBarButton(Glyph.STYLE_DIAMOND, "Styles") { onPlanned("Styles") }
        TopBarButton(Glyph.EXPORT, "Export") { onPlanned("Export") }
    }
}

@Composable
private fun TopBarButton(
    glyph: Glyph,
    contentDescription: String,
    tint: Color = Color.White,
    enabled: Boolean = true,
    onClick: () -> Unit,
) {
    Box(
        modifier = Modifier
            .fillMaxHeight()
            .width(56.dp)
            .clickable(enabled = enabled) { onClick() }
            .padding(horizontal = 4.dp),
        contentAlignment = Alignment.Center,
    ) {
        GlyphIcon(
            glyph = glyph,
            size = 22.dp,
            tint = tint,
            disabled = !enabled,
        )
    }
}
