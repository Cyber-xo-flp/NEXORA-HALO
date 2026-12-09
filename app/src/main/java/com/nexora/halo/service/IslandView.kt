package com.nexora.halo.service

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BatteryFull
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color as ComposeColor
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.nexora.halo.data.SettingsRepository

@Composable
fun IslandView(
    settings: SettingsRepository,
    battery: Int,
    network: String,
    notification: String,
    mediaTitle: String,
    mediaPlaying: Boolean,
    volume: Int,
    onVolume: (Boolean) -> Unit,
    onMediaToggle: () -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    var timer by remember { mutableIntStateOf(0) }
    val bg = ComposeColor(settings.backgroundColor).copy(alpha = settings.alpha / 100f)
    val border = ComposeColor(settings.borderColor).copy(alpha = .34f)
    val glow = ComposeColor(settings.glowColor).copy(alpha = settings.glow / 250f)
    val shape = RoundedCornerShape(settings.radiusDp.dp)
    Column(
        modifier = Modifier
            .width(settings.widthDp.dp)
            .shadow((settings.glow / 18f).dp, shape, ambientColor = glow, spotColor = glow)
            .clip(shape)
            .background(Brush.verticalGradient(listOf(ComposeColor.White.copy(alpha = .22f), ComposeColor.White.copy(alpha = .045f), bg, ComposeColor.Black.copy(alpha = .22f))))
            .border(1.dp, Brush.verticalGradient(listOf(ComposeColor.White.copy(alpha = .62f), border, ComposeColor.White.copy(alpha = .10f))), shape)
            .clickable { expanded = !expanded }
            .padding(horizontal = 13.dp, vertical = 8.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.height(settings.heightDp.dp - 16.dp)) {
            Box(Modifier.size(7.dp).background(if (mediaPlaying) ComposeColor(0xFF61E6B2) else ComposeColor(0xFF8B9AA8), RoundedCornerShape(50)))
            Text(if (mediaTitle == "No media playing") "NEXORA" else mediaTitle, color = ComposeColor.White, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f), style = MaterialTheme.typography.labelMedium)
            if (mediaTitle != "No media playing") {
                Icon(if (mediaPlaying) Icons.Default.Pause else Icons.Default.PlayArrow, null, tint = ComposeColor.White, modifier = Modifier.size(19.dp).clickable { onMediaToggle() })
            } else {
                Text("$battery%", color = ComposeColor.White.copy(alpha = .8f), style = MaterialTheme.typography.labelSmall)
            }
        }
        AnimatedVisibility(expanded, enter = expandVertically(tween(220)) + fadeIn(), exit = shrinkVertically(tween(180)) + fadeOut()) {
            Column(Modifier.fillMaxWidth().padding(top = 8.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.BatteryFull, null, tint = ComposeColor.White.copy(alpha = .8f), modifier = Modifier.size(16.dp))
                    Text("Battery  $battery%", color = ComposeColor.White, style = MaterialTheme.typography.labelSmall)
                    Spacer(Modifier.weight(1f))
                    Icon(Icons.Default.Wifi, null, tint = ComposeColor.White.copy(alpha = .8f), modifier = Modifier.size(16.dp))
                    Text(network, color = ComposeColor.White, style = MaterialTheme.typography.labelSmall)
                }
                if (notification.isNotBlank()) {
                    Row(verticalAlignment = Alignment.Top) {
                        Icon(Icons.Default.Notifications, null, tint = ComposeColor.White.copy(alpha = .8f), modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(notification, color = ComposeColor.White, maxLines = 2, overflow = TextOverflow.Ellipsis, style = MaterialTheme.typography.labelSmall)
                    }
                }
                Text("Volume  $volume%", color = ComposeColor.White.copy(alpha = .85f), style = MaterialTheme.typography.labelSmall)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("−", color = ComposeColor.White, modifier = Modifier.clickable { onVolume(false) })
                    Text("+", color = ComposeColor.White, modifier = Modifier.clickable { onVolume(true) })
                    Spacer(Modifier.weight(1f))
                    Text(if (timer > 0) "Timer ${timer}s" else "Start 60s timer", color = ComposeColor(0xFF9BD8FF), modifier = Modifier.clickable { timer = if (timer > 0) 0 else 60 })
                }
                LaunchedEffect(timer) {
                    if (timer > 0) { kotlinx.coroutines.delay(1000); timer -= 1 }
                }
            }
        }
    }
}
