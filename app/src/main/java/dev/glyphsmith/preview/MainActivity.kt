package dev.glyphsmith.preview

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import dev.glyphsmith.preview.editor.EditorPreviewMode
import dev.glyphsmith.preview.editor.EditorScreen
import dev.glyphsmith.preview.home.AboutScreen
import dev.glyphsmith.preview.home.HomeScreen

private sealed interface PreviewRoute {
    data object Home : PreviewRoute
    data object EditorEmpty : PreviewRoute
    data object EditorRail : PreviewRoute
    data object About : PreviewRoute
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent { GlyphsmithPreviewApp() }
    }
}

@Composable
private fun GlyphsmithPreviewApp() {
    var route by remember { mutableStateOf<PreviewRoute>(PreviewRoute.Home) }

    when (val r = route) {
        PreviewRoute.Home -> HomeScreen(
            onNewCanvas = { route = PreviewRoute.EditorEmpty },
            onRailPreview = { route = PreviewRoute.EditorRail },
            onAbout = { route = PreviewRoute.About },
        )

        PreviewRoute.EditorEmpty -> EditorScreen(
            mode = EditorPreviewMode.Empty,
            onBack = { route = PreviewRoute.Home },
        )

        PreviewRoute.EditorRail -> EditorScreen(
            mode = EditorPreviewMode.RailPreview,
            onBack = { route = PreviewRoute.Home },
        )

        PreviewRoute.About -> AboutScreen(onBack = { route = PreviewRoute.Home })
    }
}
