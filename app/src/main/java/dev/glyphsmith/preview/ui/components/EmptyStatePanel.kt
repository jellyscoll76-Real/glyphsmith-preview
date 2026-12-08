package dev.glyphsmith.preview.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.border
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Chrome = Color(EditorMetrics.chromeDark)
private val Surface = Color(EditorMetrics.surfaceElevated)
private val Panel = Color(EditorMetrics.panelDark)
private val Accent = Color(EditorMetrics.accentActive)
private val PrimaryFill = Color(EditorMetrics.primaryAction)

/**
 * Empty-editor state as audited on reference screen p03: the bottom tool rail
 * is absent until an object is selected, and the two action sections are shown
 * instead. Every action here is a placeholder in this preview build and reports
 * itself as such when tapped.
 */
@Composable
fun EmptyStatePanel(
    onActionTap: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(Chrome)
            .padding(horizontal = 16.dp, vertical = 10.dp),
    ) {
        SectionLabel("Add Layer")
        Spacer(Modifier.height(6.dp))
        Row(modifier = Modifier.fillMaxWidth()) {
            PrimaryAction("Add Text") { onActionTap("Add Text") }
            Spacer(Modifier.width(8.dp))
            listOf("Photo", "Shape", "Sticker", "Style").forEach { label ->
                GhostAction(label) { onActionTap(label) }
                Spacer(Modifier.width(8.dp))
            }
        }
        Spacer(Modifier.height(12.dp))
        SectionLabel("Background")
        Spacer(Modifier.height(6.dp))
        Row(modifier = Modifier.fillMaxWidth()) {
            listOf("Replace", "Effects", "Crop", "Resize", "Flip/Rotate", "Square Fit").forEach { label ->
                GhostAction(label) { onActionTap(label) }
                Spacer(Modifier.width(8.dp))
            }
        }
    }
}

@Composable
private fun SectionLabel(text: String) {
    Text(
        text = text,
        color = Color(0xFFF2F2F2),
        fontSize = EditorMetrics.SECTION_LABEL_SP.sp,
        fontWeight = FontWeight.Bold,
    )
}

@Composable
private fun PrimaryAction(label: String, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .height(44.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(PrimaryFill)
            .clickable { onClick() }
            .padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(label, color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
private fun GhostAction(label: String, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .height(44.dp)
            .clip(RoundedCornerShape(10.dp))
            .border(1.dp, Panel, RoundedCornerShape(10.dp))
            .background(Surface)
            .clickable { onClick() }
            .padding(horizontal = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(label, color = Color(0xFFC9C9C9), fontSize = 13.sp)
    }
}
