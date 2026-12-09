package com.nexora.halo

import android.Manifest
import android.content.ComponentName
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.PowerSettingsNew
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.nexora.halo.data.SettingsRepository
import com.nexora.halo.service.IslandOverlayService

private val Ink = Color(0xFF080A0F)
private val GlassBlue = Color(0xFF9CCBFF)
private val Muted = Color(0xFFA8B0C0)

class MainActivity : ComponentActivity() {
    private val notificationPermission = registerForActivityResult(ActivityResultContracts.RequestPermission()) { }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (Build.VERSION.SDK_INT >= 33 && checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
            notificationPermission.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
        setContent { NexoraHome() }
    }

    @Composable
    private fun NexoraHome() {
        val settings = remember { SettingsRepository(this@MainActivity) }
        var overlayAllowed by remember { mutableStateOf(Settings.canDrawOverlays(this@MainActivity)) }
        var listenerAllowed by remember { mutableStateOf(isNotificationAccessEnabled()) }
        var notificationAllowed by remember { mutableStateOf(Build.VERSION.SDK_INT < 33 || checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED) }
        var running by remember { mutableStateOf(false) }
        val lifecycleOwner = LocalLifecycleOwner.current

        DisposableEffect(lifecycleOwner) {
            val observer = LifecycleEventObserver { _, event ->
                if (event == Lifecycle.Event.ON_RESUME) {
                    overlayAllowed = Settings.canDrawOverlays(this@MainActivity)
                    listenerAllowed = isNotificationAccessEnabled()
                    notificationAllowed = Build.VERSION.SDK_INT < 33 || checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED
                }
            }
            lifecycleOwner.lifecycle.addObserver(observer)
            onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
        }

        MaterialTheme(colorScheme = darkColorScheme(
            background = Ink, surface = Color(0xFF111621), primary = GlassBlue,
            onBackground = Color.White, onSurface = Color.White
        )) {
            Box(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Color(0xFF151B28), Ink, Color.Black)))) {
                Column(
                    Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 22.dp, vertical = 26.dp),
                    verticalArrangement = Arrangement.spacedBy(19.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(Modifier.size(42.dp).background(Brush.linearGradient(listOf(Color(0xFFB8D9FF), Color(0xFF5D73C8))), RoundedCornerShape(14.dp)), contentAlignment = Alignment.Center) {
                            Icon(Icons.Default.Bolt, null, tint = Ink, modifier = Modifier.size(25.dp))
                        }
                        Spacer(Modifier.width(12.dp))
                        Column {
                            Text("NEXORA", color = Color.White, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium, letterSpacing = 3.sp)
                            Text("HALO  /  VERSION 2.0", color = GlassBlue, style = MaterialTheme.typography.labelSmall, letterSpacing = 1.5.sp)
                        }
                        Spacer(Modifier.weight(1f))
                        Surface(color = Color.White.copy(.07f), shape = RoundedCornerShape(50), border = androidx.compose.foundation.BorderStroke(1.dp, Color.White.copy(.12f))) {
                            Text("BETA", color = Muted, modifier = Modifier.padding(horizontal = 11.dp, vertical = 6.dp), style = MaterialTheme.typography.labelSmall)
                        }
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
                        Text("A calmer way to stay in the moment.", color = Color.White, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Light)
                        Text("Your music, alerts and quick controls — held in one discreet glass layer.", color = Muted, style = MaterialTheme.typography.bodyMedium)
                    }

                    // Static product preview: the real overlay is rendered by the foreground service below.
                    Column(
                        Modifier.fillMaxWidth().background(Color.White.copy(.045f), RoundedCornerShape(26.dp))
                            .border(1.dp, Color.White.copy(.13f), RoundedCornerShape(26.dp)).padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("ISLAND PREVIEW", color = Muted, style = MaterialTheme.typography.labelSmall, letterSpacing = 1.7.sp)
                            Spacer(Modifier.weight(1f))
                            Text("LIVE OVERLAY", color = Color(0xFF80DDB8), style = MaterialTheme.typography.labelSmall)
                        }
                        Row(
                            Modifier.fillMaxWidth().height(58.dp)
                                .background(Brush.verticalGradient(listOf(Color(0xFF3B414D), Color(0xFF090B10))), RoundedCornerShape(32.dp))
                                .border(1.dp, Color.White.copy(.48f), RoundedCornerShape(32.dp)).padding(horizontal = 15.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(Modifier.size(8.dp).background(Color(0xFF7DDBB4), RoundedCornerShape(50)))
                            Spacer(Modifier.width(10.dp))
                            Column(Modifier.weight(1f)) {
                                Text("NEXORA HALO", color = Color.White, fontWeight = FontWeight.SemiBold, style = MaterialTheme.typography.labelMedium)
                                Text("Tap to expand your controls", color = Muted, style = MaterialTheme.typography.labelSmall)
                            }
                            Icon(Icons.Default.Bolt, null, tint = GlassBlue)
                        }
                        Text("A translucent layered-glass effect with a soft edge highlight. Appearance depends on your Android device and wallpaper.", color = Muted, style = MaterialTheme.typography.bodySmall)
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("SETUP", color = Color.White, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                        PermissionCard("Display over other apps", "Allows the island to appear above other apps.", overlayAllowed, "Enable") {
                            startActivity(Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:$packageName")))
                        }
                        PermissionCard("Notification access", "Reads notification previews on this device only.", listenerAllowed, "Open settings") {
                            startActivity(Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS))
                        }
                        PermissionCard("Service notifications", "Shows Android's required active-service notification.", notificationAllowed, "Enable") {
                            if (Build.VERSION.SDK_INT >= 33) notificationPermission.launch(Manifest.permission.POST_NOTIFICATIONS)
                        }
                    }

                    Button(
                        onClick = {
                            overlayAllowed = Settings.canDrawOverlays(this@MainActivity)
                            if (!overlayAllowed) startActivity(Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:$packageName")))
                            else {
                                ContextCompat.startForegroundService(this@MainActivity, Intent(this@MainActivity, IslandOverlayService::class.java))
                                running = true
                            }
                        },
                        enabled = overlayAllowed,
                        modifier = Modifier.fillMaxWidth().height(56.dp),
                        shape = RoundedCornerShape(18.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE3EEFF), contentColor = Color(0xFF101725))
                    ) {
                        Icon(Icons.Default.PowerSettingsNew, null); Spacer(Modifier.width(9.dp)); Text("Start NEXORA HALO", fontWeight = FontWeight.Bold)
                    }
                    OutlinedButton(
                        onClick = { stopService(Intent(this@MainActivity, IslandOverlayService::class.java)); running = false },
                        modifier = Modifier.fillMaxWidth().height(50.dp), shape = RoundedCornerShape(18.dp),
                        border = androidx.compose.foundation.BorderStroke(1.dp, Color.White.copy(.16f))
                    ) { Text("Stop island", color = Color.White) }
                    OutlinedButton(
                        onClick = { startActivity(Intent(this@MainActivity, CustomizationActivity::class.java)) },
                        modifier = Modifier.fillMaxWidth().height(54.dp), shape = RoundedCornerShape(18.dp),
                        border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF789AC8).copy(.55f))
                    ) {
                        Icon(Icons.Default.Tune, null, tint = GlassBlue); Spacer(Modifier.width(8.dp)); Text("Open customization studio", color = GlassBlue)
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.CheckCircle, null, tint = if (running) Color(0xFF80DDB8) else Muted, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(7.dp))
                        Text(if (running) "Island service started" else "Island service not running", color = Muted, style = MaterialTheme.typography.labelSmall)
                    }
                    Text("NEXORA HALO 2.0  ·  Settings and notification previews stay on your device.", color = Color.White.copy(.35f), style = MaterialTheme.typography.labelSmall)
                }
            }
        }
    }

    @Composable
    private fun PermissionCard(title: String, detail: String, granted: Boolean, action: String, onClick: () -> Unit) {
        Row(
            Modifier.fillMaxWidth().background(Color.White.copy(.045f), RoundedCornerShape(18.dp))
                .border(1.dp, Color.White.copy(.10f), RoundedCornerShape(18.dp)).padding(start = 15.dp, end = 8.dp, top = 13.dp, bottom = 13.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(if (granted) Icons.Default.CheckCircle else Icons.Default.Notifications, null, tint = if (granted) Color(0xFF80DDB8) else GlassBlue)
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(title, color = Color.White, fontWeight = FontWeight.SemiBold, style = MaterialTheme.typography.bodyMedium)
                Text(detail, color = Muted, style = MaterialTheme.typography.bodySmall)
            }
            TextButton(onClick = onClick) { Text(if (granted) "Ready" else action, color = if (granted) Color(0xFF80DDB8) else GlassBlue) }
        }
    }

    private fun isNotificationAccessEnabled(): Boolean {
        val flat = Settings.Secure.getString(contentResolver, "enabled_notification_listeners") ?: return false
        return flat.split(":").any { ComponentName.unflattenFromString(it)?.packageName == packageName }
    }
}
