package dev.glyphsmith.preview.editor

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import dev.glyphsmith.preview.ui.components.EditorMetrics
import dev.glyphsmith.preview.ui.components.EditorTopBar
import dev.glyphsmith.preview.ui.components.EmptyStatePanel
import dev.glyphsmith.preview.ui.components.PreviewMessageHost
import dev.glyphsmith.preview.ui.components.PreviewMessages
import dev.glyphsmith.preview.ui.components.SquareCanvas
import dev.glyphsmith.preview.ui.components.ToolRail
import dev.glyphsmith.preview.ui.components.rememberPreviewMessageHost
import androidx.compose.ui.graphics.Color

/**
 * Two deliberate preview modes so reviewers can see both audited editor states:
 *
 * - [Empty]: faithful empty-editor state — canvas + "Add Layer"/"Background"
 *   action strips, no tool rail (rail appears only once an object exists).
 * - [RailPreview]: shell-only preview of the 18-tool rail, every tool a
 *   placeholder. Clearly labeled as a preview; no editing is implied.
 */
enum class EditorPreviewMode { Empty, RailPreview }

@Composable
fun EditorScreen(
    mode: EditorPreviewMode,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val (hostState, showMessage) = rememberPreviewMessageHost()
    var gridOn by remember { mutableStateOf(false) }

    Box(modifier = modifier.fillMaxSize().background(Color(EditorMetrics.chromeDark))) {
        Column(modifier = Modifier.fillMaxSize()) {
            EditorTopBar(
                gridOn = gridOn,
                onToggleGrid = {
                    gridOn = !gridOn
                    showMessage(if (gridOn) PreviewMessages.GRID_ON else PreviewMessages.GRID_OFF)
                },
                onBack = onBack,
                onPlanned = { showMessage(PreviewMessages.PLANNED_TOOL) },
            )

            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
            ) {
                val side = minOf(maxWidth, maxHeight)
                SquareCanvas(side = side, showGrid = gridOn, modifier = Modifier.fillMaxSize())
            }

            when (mode) {
                EditorPreviewMode.Empty -> EmptyStatePanel(
                    onActionTap = { showMessage(PreviewMessages.PLANNED_TOOL) },
                )
                EditorPreviewMode.RailPreview -> ToolRail(
                    onToolTap = { showMessage(PreviewMessages.PLANNED_TOOL) },
                )
            }
        }

        PreviewMessageHost(
            hostState,
            Modifier.align(Alignment.BottomCenter).padding(bottom = 24.dp),
        )
    }
}
