package com.nexora.halo.service

import android.app.*
import android.content.*
import android.graphics.PixelFormat
import android.media.AudioManager
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.os.*
import android.view.Gravity
import android.view.WindowManager
import android.widget.Toast
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.ViewCompositionStrategy
import androidx.core.app.NotificationCompat
import androidx.lifecycle.LifecycleService
import androidx.lifecycle.ViewTreeLifecycleOwner
import com.nexora.halo.data.SettingsRepository
import kotlinx.coroutines.*

class IslandOverlayService : LifecycleService() {
    private lateinit var wm: WindowManager
    private lateinit var root: ComposeView
    private lateinit var settings: SettingsRepository
    private lateinit var media: MediaSessionManager
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private var battery by mutableIntStateOf(100)
    private var network by mutableStateOf("Offline")
    private var notification by mutableStateOf("")
    private var volume by mutableIntStateOf(0)
    private var mediaTitle by mutableStateOf("No media playing")
    private var mediaPlaying by mutableStateOf(false)
    private var lastRx = 0L
    private var lastTx = 0L
    private var lastTime = 0L

    private val batteryReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            val level = intent?.getIntExtra("level", -1) ?: -1
            val scale = intent?.getIntExtra("scale", 100) ?: 100
            if (level >= 0 && scale > 0) battery = level * 100 / scale
        }
    }

    override fun onCreate() {
        super.onCreate()
        settings = SettingsRepository(this)
        media = MediaSessionManager(this)
        wm = getSystemService(WINDOW_SERVICE) as WindowManager
        createChannel()
        startForeground(71, buildNotification())
        media.start()
        registerReceiver(batteryReceiver, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
        root = ComposeView(this).apply {
            ViewTreeLifecycleOwner.set(this, this@IslandOverlayService)
            setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnDetachedFromWindow)
            setContent {
                IslandView(settings, battery, network, notification, mediaTitle, mediaPlaying, volume,
                    onVolume = { changeVolume(it) }, onMediaToggle = { media.togglePlayback(); refreshMedia() })
            }
        }
        val params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT, WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL or WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
            PixelFormat.TRANSLUCENT
        ).apply { gravity = Gravity.TOP or Gravity.CENTER_HORIZONTAL; y = dp(settings.offsetY + 8); x = dp(settings.offsetX) }
        try { wm.addView(root, params) } catch (_: Exception) { Toast.makeText(this, "Overlay permission is required", Toast.LENGTH_LONG).show(); stopSelf(); return }
        scope.launch {
            while (isActive) {
                notification = settings.latestNotification
                refreshMedia()
                volume = currentVolume()
                updateNetwork()
                delay(1200)
            }
        }
    }

    private fun refreshMedia() { media.refresh(); mediaTitle = media.title; mediaPlaying = media.playing }
    private fun updateNetwork() {
        val cm = getSystemService(CONNECTIVITY_SERVICE) as ConnectivityManager
        val caps = cm.getNetworkCapabilities(cm.activeNetwork)
        val type = when {
            caps == null -> "Offline"
            caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) -> "Wi-Fi"
            caps.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) -> "Mobile"
            else -> "Online"
        }
        val now = SystemClock.elapsedRealtime(); val rx = android.net.TrafficStats.getTotalRxBytes(); val tx = android.net.TrafficStats.getTotalTxBytes()
        var rate = ""
        if (lastTime > 0 && now > lastTime && rx >= lastRx && tx >= lastTx) {
            val kbps = ((rx - lastRx + tx - lastTx) * 8 / (now - lastTime) / 1000).toInt()
            if (kbps > 0) rate = " · ${kbps}kb/s"
        }
        network = type + rate; lastRx = rx; lastTx = tx; lastTime = now
    }
    private fun currentVolume(): Int {
        val am = getSystemService(AUDIO_SERVICE) as AudioManager
        return (am.getStreamVolume(AudioManager.STREAM_MUSIC) * 100f / am.getStreamMaxVolume(AudioManager.STREAM_MUSIC)).toInt()
    }
    private fun changeVolume(up: Boolean) {
        val am = getSystemService(AUDIO_SERVICE) as AudioManager
        am.adjustStreamVolume(AudioManager.STREAM_MUSIC, if (up) AudioManager.ADJUST_RAISE else AudioManager.ADJUST_LOWER, 0)
        volume = currentVolume()
    }
    private fun dp(v: Int) = (v * resources.displayMetrics.density).toInt()
    private fun createChannel() {
        if (Build.VERSION.SDK_INT >= 26) getSystemService(NotificationManager::class.java)
            .createNotificationChannel(NotificationChannel("nexora_halo_overlay", "NEXORA HALO overlay", NotificationManager.IMPORTANCE_LOW))
    }
    private fun buildNotification(): Notification = NotificationCompat.Builder(this, "nexora_halo_overlay")
        .setContentTitle("NEXORA HALO is active").setContentText("Tap the island to expand · Stop from the app")
        .setSmallIcon(android.R.drawable.ic_dialog_info).setOngoing(true).build()
    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int { super.onStartCommand(intent, flags, startId); return START_STICKY }
    override fun onDestroy() {
        scope.cancel(); media.stop()
        try { unregisterReceiver(batteryReceiver) } catch (_: Exception) { }
        if (::root.isInitialized) try { wm.removeView(root) } catch (_: Exception) { }
        super.onDestroy()
    }
}
