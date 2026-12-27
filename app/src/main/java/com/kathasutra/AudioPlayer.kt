package com.kathasutra

import android.content.Context
import androidx.media3.common.MediaItem
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import kotlinx.coroutines.flow.MutableStateFlow

// Real mp3 audio (human voice) chalanor jonno. File: assets/audio/<name> ba https link.
class AudioPlayer(ctx: Context) {
    private val exo = ExoPlayer.Builder(ctx).build()
    val playing = MutableStateFlow(false)
    val position = MutableStateFlow(0L)
    val duration = MutableStateFlow(0L)
    val error = MutableStateFlow(false)

    init {
        exo.addListener(object : Player.Listener {
            override fun onIsPlayingChanged(isPlaying: Boolean) { playing.value = isPlaying }
            override fun onPlaybackStateChanged(state: Int) {
                if (state == Player.STATE_READY) duration.value = exo.duration.coerceAtLeast(0L)
                if (state == Player.STATE_ENDED) { exo.seekTo(0); exo.pause(); position.value = 0L }
            }
            override fun onPlayerError(e: PlaybackException) {
                error.value = true; playing.value = false
            }
        })
    }

    fun load(file: String) {
        error.value = false
        position.value = 0L
        duration.value = 0L
        val uri = if (file.startsWith("http")) file else "asset:///audio/$file"
        exo.setMediaItem(MediaItem.fromUri(uri))
        exo.prepare()
    }

    fun toggle() { if (exo.isPlaying) exo.pause() else exo.play() }
    fun seekTo(ms: Long) { exo.seekTo(ms); position.value = ms }
    fun skip(ms: Long) {
        val target = (exo.currentPosition + ms).coerceIn(0L, duration.value.coerceAtLeast(0L))
        seekTo(target)
    }
    fun tick() { position.value = exo.currentPosition }
    fun stop() {
        exo.stop(); exo.clearMediaItems()
        playing.value = false; position.value = 0L; duration.value = 0L
    }
    fun release() { exo.release() }
}
