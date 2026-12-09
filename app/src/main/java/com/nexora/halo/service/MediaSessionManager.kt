package com.nexora.halo.service

import android.content.ComponentName
import android.content.Context
import android.media.session.MediaController
import android.media.session.MediaSessionManager as AndroidMediaSessionManager
import android.os.Handler
import android.os.Looper

/** Reads active media sessions only after the user grants notification access. */
class MediaSessionManager(private val context: Context) {
    private val manager = context.getSystemService(Context.MEDIA_SESSION_SERVICE) as AndroidMediaSessionManager
    private val listener = AndroidMediaSessionManager.OnActiveSessionsChangedListener { refresh() }
    private val component = ComponentName(context, NexoraNotificationListener::class.java)
    private val handler = Handler(Looper.getMainLooper())
    @Volatile var title: String = "No media playing"
        private set
    @Volatile var artist: String = ""
        private set
    @Volatile var playing: Boolean = false
        private set
    private var controller: MediaController? = null

    fun start() {
        try { manager.addOnActiveSessionsChangedListener(listener, component, handler) } catch (_: SecurityException) { }
        refresh()
    }
    fun stop() {
        try { manager.removeOnActiveSessionsChangedListener(listener) } catch (_: Exception) { }
    }
    fun refresh() {
        try {
            controller = manager.getActiveSessions(component).firstOrNull()
            val metadata = controller?.metadata
            title = metadata?.getString(android.media.MediaMetadata.METADATA_KEY_TITLE) ?: "No media playing"
            artist = metadata?.getString(android.media.MediaMetadata.METADATA_KEY_ARTIST).orEmpty()
            playing = controller?.playbackState?.state == android.media.session.PlaybackState.STATE_PLAYING
        } catch (_: SecurityException) { controller = null; title = "Grant notification access"; artist = ""; playing = false }
    }
    fun togglePlayback() {
        val c = controller ?: return
        if (playing) c.transportControls.pause() else c.transportControls.play()
        refresh()
    }
}
