package dev.glyphsmith.preview.home

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.glyphsmith.preview.ui.components.EditorMetrics

@Composable
fun AboutScreen(onBack: () -> Unit, modifier: Modifier = Modifier) {
    val chrome = Color(EditorMetrics.chromeDark)
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(chrome)
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
    ) {
        androidx.compose.material3.TextButton(onClick = onBack) {
            Text("← Back", color = Color(EditorMetrics.accentActive), fontSize = 14.sp)
        }
        Text("About Glyphsmith", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
        Spacer24()
        Body(
            "Glyphsmith is an independent, open-source Android application for placing and styling text on images. " +
                "It is implemented from scratch and is not affiliated with, endorsed by, or derived from Add Text " +
                "(com.nand.addtext) or its publisher. Reference material used during design research is not included in this app.",
        )
        Spacer24()
        Body("Build: 0.1.0-preview (versionCode 1)\nApplication ID: dev.glyphsmith.preview (interim development identifier, not final)\nLicense: Apache-2.0\nSource: see repository README and LICENSES.md")
        Spacer24()
        Body("This preview contains no analytics, advertisements, subscriptions or in-app purchases, and no network access. " +
            "Core editing will run fully offline. Bundled fonts, when added, will ship their SIL OFL-1.1 license texts with the application.")
        Spacer24()
        Body(
            "Third-party components in this build:\n" +
                "Kotlin (Apache-2.0), AndroidX and Jetpack Compose (Apache-2.0), Gradle/Android Gradle Plugin (Apache-2.0). " +
                "Full notices are maintained in LICENSES.md in the source repository and will be mirrored in-app as dependencies are integrated.",
        )
    }
}

@Composable
private fun Body(text: String) {
    Text(text, color = Color(0xFFCFCFCF), fontSize = 13.sp, lineHeight = 20.sp)
}

@Composable
private fun Spacer24() {
    androidx.compose.foundation.layout.Spacer(Modifier.height(16.dp))
}
