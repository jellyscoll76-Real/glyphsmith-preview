package dev.glyphsmith.preview

import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.ComponentActivity
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.border
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Chrome = Color(0xFF121212)
private val Panel = Color(0xFF3E3E3E)
private val Accent = Color(0xFF59C2FF)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent { GlyphsmithPreviewScreen() }
    }
}

@Composable
private fun GlyphsmithPreviewScreen() {
    MaterialTheme {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Chrome)
                .padding(32.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            // Original placeholder mark: a ring and a diagonal stylus stroke.
            LogoMark()
            Spacer(Modifier.size(24.dp))
            Text(
                text = "GLYPHSMITH",
                color = Color.White,
                fontSize = 28.sp,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = 6.sp,
            )
            Spacer(Modifier.size(8.dp))
            Text(
                text = "Preview build · Milestone 1 verification",
                color = Accent,
                fontSize = 14.sp,
            )
            Spacer(Modifier.size(24.dp))
            StatusRow(label = "CI pipeline & signed artifact", state = "in progress", tint = Accent)
            StatusRow(label = "Editor canvas & tool rail", state = "not implemented yet", tint = Color(0xFFBDBDBD))
            StatusRow(label = "Text styling engine", state = "planned (M2)", tint = Color(0xFFBDBDBD))
            Spacer(Modifier.size(24.dp))
            Text(
                text = "Interim identifier: dev.glyphsmith.preview.\n" +
                    "Not the final application ID. Uninstall before the rename lands.",
                color = Color(0xFF9E9E9E),
                fontSize = 12.sp,
            )
        }
    }
}

@Composable
private fun LogoMark() {
    Column(
        modifier = Modifier
            .size(96.dp)
            .clip(RoundedCornerShape(24.dp))
            .background(Panel),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        androidx.compose.foundation.Canvas(modifier = Modifier.size(56.dp)) {
            val stroke = 9.dp.toPx()
            // Ring with a gap at lower-right and a stylus stroke — an abstract "G/pen" mark.
            drawArc(
                color = Accent,
                startAngle = 35f,
                sweepAngle = 290f,
                useCenter = false,
                style = androidx.compose.ui.graphics.drawscope.Stroke(width = stroke, cap = androidx.compose.ui.graphics.StrokeCap.Round),
            )
            drawLine(
                color = Color.White,
                start = androidx.compose.ui.geometry.Offset(size.width * 0.58f, size.height * 0.58f),
                end = androidx.compose.ui.geometry.Offset(size.width * 0.86f, size.height * 0.30f),
                strokeWidth = stroke,
                cap = androidx.compose.ui.graphics.StrokeCap.Round,
            )
        }
    }
}

@Composable
private fun StatusRow(label: String, state: String, tint: Color) {
    Row(
        modifier = Modifier
            .padding(vertical = 3.dp)
            .border(1.dp, Panel, RoundedCornerShape(10.dp))
            .clip(RoundedCornerShape(10.dp))
            .background(Color(0xFF1A1A1A))
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        androidx.compose.foundation.Canvas(modifier = Modifier.size(10.dp).clip(CircleShape)) {
            drawCircle(tint)
        }
        Spacer(Modifier.width(12.dp))
        Text(label, color = Color(0xFFE0E0E0), fontSize = 13.sp)
        Spacer(Modifier.width(12.dp))
        Text(state, color = tint, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
    }
}
