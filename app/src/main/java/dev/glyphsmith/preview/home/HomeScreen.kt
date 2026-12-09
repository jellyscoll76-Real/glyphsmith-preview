package dev.glyphsmith.preview.home

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.IconButton
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.glyphsmith.preview.model.TextLayer

private val background = Color(0xFF121212)
private val surface = Color(0xFF1D1D1D)
private val secondary = Color(0xFFBDBDBD)
private val accent = Color(0xFF59C2FF)

private val homeSwatches = listOf(
    0xFFFFFFFF.toInt(), 0xFF101010.toInt(), 0xFFE53935.toInt(), 0xFFE91E63.toInt(),
    0xFF9C27B0.toInt(), 0xFF673AB7.toInt(), 0xFF3F51B5.toInt(), 0xFF2196F3.toInt(),
    0xFF00BCD4.toInt(), 0xFF009688.toInt(), 0xFF4CAF50.toInt(), 0xFF8BC34A.toInt(),
    0xFFFFEB3B.toInt(), 0xFFFF9800.toInt(),
)

@Composable
fun HomeScreen(
    hasAutosave: Boolean,
    darkMode: Boolean,
    onDarkModeChange: (Boolean) -> Unit,
    onNewCanvas: () -> Unit,
    onOpenAutosave: () -> Unit,
    onBackground: (Int) -> Unit,
    onGradient: (Int, Int) -> Unit,
    onGallery: () -> Unit,
    onSettings: () -> Unit,
    onAbout: () -> Unit,
    onStyle: (TextLayer) -> Unit,
    modifier: Modifier = Modifier,
) {
    val pageColor = if (darkMode) background else Color(0xFFF1F1F1)
    val textColor = if (darkMode) Color(0xFFF0F0F0) else Color(0xFF202020)
    val secondaryColor = if (darkMode) secondary else Color(0xFF555555)
    // Project thumbnails stay dark in both modes, matching the artwork-preview tiles.
    val cardColor = surface
    Column(
        modifier = modifier.fillMaxSize().background(pageColor).verticalScroll(rememberScrollState())
            .padding(start = 16.dp, end = 16.dp, top = 22.dp, bottom = 30.dp),
    ) {
        Row(
            Modifier.fillMaxWidth().height(48.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text("Dark mode", color = textColor, fontSize = 14.sp, fontWeight = FontWeight.Medium)
            Switch(checked = darkMode, onCheckedChange = onDarkModeChange)
            Spacer(Modifier.weight(1f))
            IconButton(onClick = onSettings) {
                Text("⚙", color = textColor, fontSize = 25.sp)
            }
        }

        HomeSection("Background", textColor) {
            Row(
                Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    Modifier.padding(end = 10.dp).size(42.dp).clip(RoundedCornerShape(6.dp))
                        .background(Color(0xFF777777)).border(1.dp, Color(0xFFBBBBBB), RoundedCornerShape(6.dp))
                        .clickable { onBackground(android.graphics.Color.TRANSPARENT) },
                    contentAlignment = Alignment.Center,
                ) { Text("◫", color = Color.White, fontSize = 20.sp) }
                homeSwatches.forEach { color ->
                    Box(
                        Modifier.padding(end = 10.dp).size(42.dp).clip(CircleShape)
                            .background(Color(color)).border(1.dp, Color(0xFF777777), CircleShape)
                            .clickable { onBackground(color) },
                    )
                }
            }
            Spacer(Modifier.height(9.dp))
            Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState())) {
                listOf(
                    0xFF202020.toInt() to 0xFFAAAAAA.toInt(),
                    0xFFEE5B75.toInt() to 0xFFFFD166.toInt(),
                    0xFF2F80ED.toInt() to 0xFF56CCF2.toInt(),
                    0xFF11998E.toInt() to 0xFF38EF7D.toInt(),
                    0xFF654EA3.toInt() to 0xFFEAAFC8.toInt(),
                    0xFF3A1C71.toInt() to 0xFFD76D77.toInt(),
                    0xFF00B4DB.toInt() to 0xFF0083B0.toInt(),
                    0xFFFC466B.toInt() to 0xFF3F5EFB.toInt(),
                ).forEach { (start, end) ->
                    Box(
                        Modifier.padding(end = 9.dp).size(width = 58.dp, height = 34.dp)
                            .clip(RoundedCornerShape(5.dp)).background(Color(start))
                            .clickable { onGradient(start, end) },
                        contentAlignment = Alignment.Center,
                    ) { Text("◒", color = Color(end), fontSize = 22.sp) }
                }
            }
            Spacer(Modifier.height(9.dp))
            Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), verticalAlignment = Alignment.CenterVertically) {
                Box(
                    Modifier.size(width = 88.dp, height = 94.dp).clip(RoundedCornerShape(7.dp))
                        .border(1.dp, Color(0xFF5C5C5C), RoundedCornerShape(7.dp))
                        .clickable(onClick = onGallery),
                    contentAlignment = Alignment.Center,
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("▧", color = textColor, fontSize = 26.sp)
                        Text("Gallery", color = textColor, fontSize = 12.sp)
                    }
                }
            }
        }

        HomeSection("Projects", textColor) {
            Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState())) {
                if (hasAutosave) {
                    Box(
                        Modifier.padding(end = 9.dp).size(width = 92.dp, height = 112.dp)
                            .clip(RoundedCornerShape(7.dp)).background(cardColor)
                            .border(1.dp, Color(0xFF5D5D5D), RoundedCornerShape(7.dp))
                            .clickable(onClick = onOpenAutosave),
                        contentAlignment = Alignment.Center,
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("◫", color = Color(0xFFE7E7E7), fontSize = 29.sp)
                            Spacer(Modifier.height(6.dp))
                            Text("Autosaved", color = Color.White, fontSize = 12.sp)
                        }
                    }
                } else {
                    Box(
                        Modifier.padding(end = 9.dp).size(width = 92.dp, height = 112.dp)
                            .clip(RoundedCornerShape(7.dp)).background(cardColor)
                            .border(1.dp, Color(0xFF444444), RoundedCornerShape(7.dp)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text("No projects yet", color = Color(0xFFBDBDBD), fontSize = 11.sp, textAlign = TextAlign.Center)
                    }
                }
                Box(
                    Modifier.size(width = 92.dp, height = 112.dp).clip(RoundedCornerShape(7.dp))
                        .background(Color(0xFF242424)).border(1.dp, Color(0xFF444444), RoundedCornerShape(7.dp))
                        .clickable(onClick = onNewCanvas),
                    contentAlignment = Alignment.Center,
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("+", color = accent, fontSize = 28.sp)
                        Text("New", color = Color.White, fontSize = 12.sp)
                    }
                }
            }
        }

        HomeSection("Style", textColor) {
            var styles by remember { mutableStateOf("Standard") }
            Row(verticalAlignment = Alignment.CenterVertically) {
                listOf("Standard", "My Styles").forEach { label ->
                    Box(
                        Modifier.padding(end = 8.dp).clip(RoundedCornerShape(16.dp))
                            .background(if (styles == label) Color(0xFF254A63) else if (darkMode) surface else Color(0xFFE0E0E0))
                            .clickable { styles = label }.padding(horizontal = 14.dp, vertical = 7.dp),
                    ) { Text(label, color = if (styles == label) accent else secondaryColor, fontSize = 12.sp) }
                }
            }
            Spacer(Modifier.height(10.dp))
            Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState())) {
                val presets = listOf(
                    Triple("Shadow", TextLayer(shadowOpacity = 0.9f, shadowBlur = 26f, shadowX = 12f, shadowY = 12f, color = android.graphics.Color.WHITE), Color.White),
                    Triple("Bend", TextLayer(bend = 38f, color = 0xFFFFD166.toInt()), Color(0xFFFFD166)),
                    Triple("Stroke", TextLayer(strokeWidth = 8f, strokeColor = android.graphics.Color.BLACK, color = android.graphics.Color.WHITE), Color.White),
                    Triple("3D", TextLayer(depthEnabled = true, depth = 26f, color = 0xFF68D9FF.toInt()), Color(0xFF68D9FF)),
                    Triple("Gradient", TextLayer(gradientEnabled = true), Color(0xFFFF6B9A)),
                )
                presets.forEach { (name, style, tint) ->
                    Box(
                        Modifier.padding(end = 9.dp).size(width = 100.dp, height = 82.dp)
                            .clip(RoundedCornerShape(7.dp)).background(Color(0xFF202020))
                            .border(1.dp, Color(0xFF474747), RoundedCornerShape(7.dp))
                            .clickable { onStyle(style) }.padding(8.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("Aa", color = tint, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                            Text(name, color = Color(0xFFD0D0D0), fontSize = 11.sp)
                        }
                    }
                }
            }
        }

        Spacer(Modifier.height(26.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
            Text("Glyphsmith  ·  independent and open source", color = secondaryColor, fontSize = 11.sp)
        }
        Text(
            "No ads. No subscriptions. Your projects stay on this device.",
            Modifier.fillMaxWidth().padding(top = 5.dp),
            color = secondaryColor, fontSize = 10.sp, textAlign = TextAlign.Center,
        )
        TextButtonLike("About & open-source licenses", onAbout)
    }
}

@Composable
private fun HomeSection(title: String, titleColor: Color, content: @Composable () -> Unit) {
    Column(Modifier.fillMaxWidth().padding(top = 15.dp)) {
        Text(title, color = titleColor, fontSize = 14.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(8.dp))
        content()
    }
}

@Composable
private fun TextButtonLike(label: String, onClick: () -> Unit) {
    Box(Modifier.fillMaxWidth().padding(top = 13.dp).clickable(onClick = onClick), contentAlignment = Alignment.Center) {
        Text(label, color = accent, fontSize = 12.sp)
    }
}
