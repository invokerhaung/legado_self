package io.legado.app.ui.book.video

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import androidx.media3.exoplayer.ExoPlayer

class PipBroadcastReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        when (intent.action) {
            ACTION_PIP_CONTROL -> {
                val controlType = intent.getIntExtra(EXTRA_CONTROL_TYPE, -1)
                val player = playerInstance ?: return
                when (controlType) {
                    CONTROL_REWIND -> {
                        val newPos = (player.currentPosition - 10000).coerceAtLeast(0)
                        player.seekTo(newPos)
                    }
                    CONTROL_PLAY_PAUSE -> {
                        if (player.isPlaying) player.pause() else player.play()
                    }
                    CONTROL_FAST_FORWARD -> {
                        val newPos = (player.currentPosition + 10000).coerceAtMost(player.duration)
                        player.seekTo(newPos)
                    }
                }
            }
        }
    }

    companion object {
        const val ACTION_PIP_CONTROL = "io.legado.app.PIP_CONTROL"
        const val EXTRA_CONTROL_TYPE = "control_type"
        const val CONTROL_REWIND = 0
        const val CONTROL_PLAY_PAUSE = 1
        const val CONTROL_FAST_FORWARD = 2

        var playerInstance: ExoPlayer? = null
    }
}
