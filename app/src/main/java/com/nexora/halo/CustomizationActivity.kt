package com.nexora.halo

import android.graphics.Color as AndroidColor
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.nexora.halo.data.SettingsRepository

class CustomizationActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) { super.onCreate(savedInstanceState); setContent { Studio() } }

    @Composable private fun Studio() {
        val s = remember { SettingsRepository(this) }
        var bg by remember { mutableIntStateOf(s.backgroundColor) }
        var alpha by remember { mutableFloatStateOf(s.alpha.toFloat()) }
        var blur by remember { mutableFloatStateOf(s.blur.toFloat()) }
        var glow by remember { mutableFloatStateOf(s.glow.toFloat()) }
        var width by remember { mutableFloatStateOf(s.widthDp.toFloat()) }
        var height by remember { mutableFloatStateOf(s.heightDp.toFloat()) }
        var radius by remember { mutableFloatStateOf(s.radiusDp.toFloat()) }
        var x by remember { mutableFloatStateOf(s.offsetX.toFloat()) }
        var y by remember { mutableFloatStateOf(s.offsetY.toFloat()) }
        var speed by remember { mutableFloatStateOf(s.animationSpeed) }
        var hex by remember { mutableStateOf(String.format("#%06X", 0xFFFFFF and bg)) }
        val presets = listOf(
            "Pure Glass" to 0xFF111820.toInt(), "Midnight Black" to 0xFF020306.toInt(), "Ocean Blue" to 0xFF082A48.toInt(),
            "Emerald" to 0xFF063A2B.toInt(), "Crimson" to 0xFF480F20.toInt(), "Purple Neon" to 0xFF261044.toInt(),
            "Frosted Silver" to 0xFF626D78.toInt(), "Rose Pink" to 0xFF4A2038.toInt()
        )
        fun save() { s.backgroundColor = bg; s.alpha = alpha.toInt(); s.blur = blur.toInt(); s.glow = glow.toInt(); s.widthDp = width.toInt(); s.heightDp = height.toInt(); s.radiusDp = radius.toInt(); s.offsetX = x.toInt(); s.offsetY = y.toInt(); s.animationSpeed = speed }
        MaterialTheme(colorScheme = darkColorScheme()) {
            LazyColumn(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Color(0xFF171C28), Color(0xFF06080D)))).padding(18.dp), verticalArrangement = Arrangement.spacedBy(15.dp)) {
                item { Text("NEXORA HALO  /  STUDIO", color = Color(0xFF8DD7FF), style = MaterialTheme.typography.labelLarge); Text("Shape your glass", color = Color.White, style = MaterialTheme.typography.headlineLarge) }
                item {
                    Box(Modifier.fillMaxWidth().height(145.dp), contentAlignment = Alignment.TopCenter) {
                        Box(Modifier.padding(top = 24.dp).width(width.dp).height(height.dp).clip(RoundedCornerShape(radius.dp))
                            .background(Brush.verticalGradient(listOf(Color.White.copy(.18f), Color(bg).copy(alpha = alpha / 100f), Color.Black.copy(.2f))))
                            .border(1.dp, Color.White.copy(.35f), RoundedCornerShape(radius.dp)))
                        Text("LIVE ISLAND PREVIEW", color = Color.White.copy(.5f), modifier = Modifier.align(Alignment.BottomCenter), style = MaterialTheme.typography.labelSmall)
                    }
                }
                item { Text("Presets", color = Color.White, style = MaterialTheme.typography.titleMedium) }
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
                        presets.chunked(2).forEach { pair -> Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            pair.forEach { (name, color) -> OutlinedButton(onClick = { bg = color; hex = String.format("#%06X", 0xFFFFFF and color); save() }, modifier = Modifier.weight(1f)) { Text(name, color = Color.White, maxLines = 1) } }
                            if (pair.size == 1) Spacer(Modifier.weight(1f))
                        } }
                    }
                }
                item { OutlinedTextField(value = hex, onValueChange = { hex = it; try { bg = AndroidColor.parseColor(it); save() } catch (_: Exception) { } }, label = { Text("Custom HEX colour") }, singleLine = true, modifier = Modifier.fillMaxWidth()) }
                item { SliderSetting("Transparency", alpha, 0f..100f, "%") { alpha = it; save() } }
                item { SliderSetting("Glass blur (visual fallback)", blur, 0f..60f, "dp") { blur = it; save() } }
                item { SliderSetting("Glow intensity", glow, 0f..100f, "%") { glow = it; save() } }
                item { SliderSetting("Island width", width, 130f..330f, "dp") { width = it; save() } }
                item { SliderSetting("Island height", height, 28f..90f, "dp") { height = it; save() } }
                item { SliderSetting("Corner radius", radius, 12f..60f, "dp") { radius = it; save() } }
                item { SliderSetting("Horizontal position", x, -120f..120f, "dp") { x = it; save() } }
                item { SliderSetting("Vertical position", y, -40f..160f, "dp") { y = it; save() } }
                item { SliderSetting("Animation speed", speed, .25f..2.5f, "×") { speed = it; save() } }
                item { Text("Changes are saved on this device. Restart the island to apply layout changes. Camera cutout placement varies by phone, so fine-tune the vertical offset if needed.", color = Color.White.copy(.5f), style = MaterialTheme.typography.bodySmall) }
            }
        }
    }

    @Composable private fun SliderSetting(title: String, value: Float, range: ClosedFloatingPointRange<Float>, suffix: String, onChange: (Float) -> Unit) {
        Column {
            Row { Text(title, color = Color.White, modifier = Modifier.weight(1f)); Text("${"%.1f".format(value)}$suffix", color = Color(0xFF9BD8FF)) }
            Slider(value = value, onValueChange = onChange, valueRange = range)
        }
    }
}
