package com.leowalls.app

import android.service.wallpaper.WallpaperService
import android.view.SurfaceHolder
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer

class VideoWallpaperService : WallpaperService() {
    override fun onCreateEngine(): Engine = VideoEngine()

    inner class VideoEngine : Engine() {
        private var player: ExoPlayer? = null
        private var visibleNow = false

        override fun onSurfaceCreated(holder: SurfaceHolder) {
            super.onSurfaceCreated(holder)
            startPlayback(holder)
        }

        override fun onVisibilityChanged(visible: Boolean) {
            visibleNow = visible
            if (visible) {
                val holder = surfaceHolder
                if (player == null && holder.surface.isValid) startPlayback(holder)
                player?.play()
            } else {
                player?.pause()
            }
        }

        override fun onSurfaceDestroyed(holder: SurfaceHolder) {
            releasePlayer()
            super.onSurfaceDestroyed(holder)
        }

        override fun onDestroy() {
            releasePlayer()
            super.onDestroy()
        }

        private fun startPlayback(holder: SurfaceHolder) {
            if (player != null || !holder.surface.isValid) return
            val uriText = getSharedPreferences("leo_walls", MODE_PRIVATE).getString("video_uri", null) ?: return
            val exo = ExoPlayer.Builder(this@VideoWallpaperService).build()
            player = exo
            exo.setVideoSurfaceHolder(holder)
            exo.setMediaItem(MediaItem.fromUri(android.net.Uri.parse(uriText)))
            exo.repeatMode = Player.REPEAT_MODE_ONE
            exo.volume = 0f
            exo.prepare()
            exo.playWhenReady = visibleNow || isVisible
        }

        private fun releasePlayer() {
            player?.run {
                clearVideoSurface()
                release()
            }
            player = null
        }
    }
}
