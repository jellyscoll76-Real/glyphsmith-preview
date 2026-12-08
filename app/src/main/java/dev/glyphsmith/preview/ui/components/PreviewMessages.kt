package dev.glyphsmith.preview.ui.components

import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import kotlinx.coroutines.launch

/**
 * Transient messages for the preview shell. Used to tell the user, honestly,
 * that a tapped control is a placeholder rather than a functional tool.
 */
object PreviewMessages {
    const val PLANNED_TOOL = "Planned for a later milestone — this preview build only demonstrates the editor shell."
    const val GRID_ON = "Grid overlay on"
    const val GRID_OFF = "Grid overlay off"
}

@Composable
fun rememberPreviewMessageHost(): Pair<SnackbarHostState, (String) -> Unit> {
    val hostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    return hostState to { message: String ->
        scope.launch {
            hostState.currentSnackbarData?.dismiss()
            hostState.showSnackbar(message, duration = SnackbarDuration.Short)
        }
    }
}

@Composable
fun PreviewMessageHost(hostState: SnackbarHostState, modifier: Modifier = Modifier) {
    SnackbarHost(hostState = hostState, modifier = modifier)
}
