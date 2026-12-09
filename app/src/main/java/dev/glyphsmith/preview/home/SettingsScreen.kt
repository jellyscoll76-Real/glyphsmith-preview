package dev.glyphsmith.preview.home

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun SettingsScreen(onBack: () -> Unit, onAbout: () -> Unit, modifier: Modifier = Modifier) {
    var autosave by remember { mutableStateOf(true) }
    var gridSnapping by remember { mutableStateOf(false) }
    Column(
        modifier.fillMaxSize().background(Color(0xFF121212)).verticalScroll(rememberScrollState()).padding(20.dp),
    ) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            TextButton(onClick = onBack) { Text("←", color = Color(0xFF59C2FF), fontSize = 22.sp) }
            Text("Settings", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
        }
        Spacer(Modifier.height(14.dp))
        GroupTitle("Data")
        SettingRow("Autosave", "Automatically save project changes on this device.", autosave) { autosave = it }
        SettingRow("Grid snapping", "Align objects to the canvas guide grid.", gridSnapping) { gridSnapping = it }
        DividerLine()
        GroupTitle("Canvas")
        SettingValueRow("Default canvas", "Square · 1080 × 1080")
        SettingValueRow("Image size limit", "No limit")
        DividerLine()
        GroupTitle("Support")
        SettingValueRow("Report a problem", "Feedback and bug reports")
        DividerLine()
        GroupTitle("About")
        SettingClickableRow("About Glyphsmith", onAbout)
        SettingValueRow("Version", "0.1.0-preview")
        SettingValueRow("License", "Apache-2.0")
        Spacer(Modifier.height(18.dp))
        Text("Glyphsmith works offline. Project files are stored inside the app's private storage. No analytics, advertising, subscriptions, or network permission are included.", color = Color(0xFF929292), fontSize = 12.sp, lineHeight = 18.sp)
    }
}

@Composable
private fun GroupTitle(title: String) {
    Text(title, color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 12.dp, bottom = 5.dp))
}
@Composable
private fun SettingRow(title: String, subtitle: String, enabled: Boolean, onChange: (Boolean) -> Unit) {
    Row(Modifier.fillMaxWidth().padding(vertical = 7.dp), verticalAlignment = Alignment.CenterVertically) {
        ColumnText(title, subtitle, Modifier.weight(1f))
        Switch(checked = enabled, onCheckedChange = onChange)
    }
}
@Composable
private fun SettingValueRow(title: String, value: String) {
    Row(Modifier.fillMaxWidth().padding(vertical = 12.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
        ColumnText(title, null, Modifier.weight(1f))
        Text(value, color = Color(0xFF9E9E9E), fontSize = 12.sp)
    }
}
@Composable
private fun SettingClickableRow(title: String, onClick: () -> Unit) {
    Text(title, color = Color(0xFFE5E5E5), fontSize = 13.sp, modifier = Modifier.fillMaxWidth().clickable(onClick = onClick).padding(vertical = 14.dp))
}
@Composable
private fun ColumnText(title: String, subtitle: String?, modifier: Modifier = Modifier) {
    Column(modifier) {
        Text(title, color = Color(0xFFEAEAEA), fontSize = 13.sp)
        if (subtitle != null) Text(subtitle, color = Color(0xFF929292), fontSize = 11.sp, lineHeight = 16.sp)
    }
}
@Composable
private fun DividerLine() {
    Spacer(Modifier.fillMaxWidth().height(1.dp).background(Color(0xFF333333)).padding(top = 5.dp))
}
