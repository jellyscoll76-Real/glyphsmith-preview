package dev.banatext.app.home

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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val bg = Color(0xFF121212)
private val fg = Color(0xFFF5F5F5)
private val sub = Color(0xFF9E9E9E)
private val line = Color(0xFF333333)
private val blue = Color(0xFF59C2FF)

@Composable
fun SettingsScreen(
    onBack: () -> Unit,
    onExport: () -> Unit,
    onImport: () -> Unit,
    onAbout: () -> Unit,
    onReport: () -> Unit,
    onTutorials: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier.fillMaxSize().background(bg).verticalScroll(rememberScrollState()),
    ) {
        Row(
            Modifier.fillMaxWidth().height(52.dp).padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            TextButton(onClick = onBack) { Text("←", color = fg, fontSize = 24.sp) }
            Spacer(Modifier.weight(1f))
            Text("Settings", color = fg, fontSize = 18.sp, fontWeight = FontWeight.Medium)
            Spacer(Modifier.weight(1f))
            Spacer(Modifier.padding(end = 42.dp))
        }

        SettingsGroup(icon = "▤", title = "Data") {
            SettingsAction("Export", null, onExport)
            SettingsAction("Import", null, onImport)
        }
        SettingsDivider()
        SettingsGroup(icon = "▧", title = "Max image size") {
            SettingsAction("Resolution", "No Limit") {}
        }
        SettingsDivider()
        SettingsGroup(icon = "♧", title = "Support") {
            SettingsAction("Report", "Please describe the problem you encountered.", onReport)
            SettingsAction("Tutorials", null, onTutorials)
            SettingsAction("Priority Support", null, onReport)
        }
        SettingsDivider()
        SettingsGroup(icon = "ⓘ", title = "About") {
            SettingsAction("Privacy Policy", null, onAbout)
            SettingsAction("Open Source Licenses", null, onAbout)
            SettingsAction("Version", "0.2.0-preview") {}
        }
        Spacer(Modifier.height(28.dp))
    }
}

@Composable
private fun SettingsGroup(icon: String, title: String, content: @Composable () -> Unit) {
    Column(Modifier.fillMaxWidth().padding(horizontal = 15.dp, vertical = 8.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(icon, color = fg, fontSize = 18.sp, modifier = Modifier.padding(end = 12.dp))
            Text(title, color = fg, fontSize = 15.sp, fontWeight = FontWeight.Bold)
        }
        Spacer(Modifier.height(5.dp))
        Column(Modifier.padding(start = 31.dp)) { content() }
    }
}

@Composable
private fun SettingsAction(title: String, subtitle: String?, onClick: () -> Unit) {
    Column(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(3.dp)).clickable(onClick = onClick)
            .padding(vertical = 9.dp, horizontal = 4.dp),
    ) {
        Text(title, color = fg, fontSize = 13.sp)
        if (subtitle != null) {
            Spacer(Modifier.height(2.dp))
            Text(subtitle, color = sub, fontSize = 11.sp, lineHeight = 15.sp)
        }
    }
}

@Composable
private fun SettingsDivider() {
    Spacer(Modifier.fillMaxWidth().height(1.dp).background(line))
}
