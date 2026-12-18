package com.example.zerostoragestreamer.player

import android.content.Context
import android.net.Uri
import org.videolan.libvlc.Media
import org.videolan.libvlc.MediaPlayer
import org.videolan.libvlc.VLC

class LibVLCPlayer(context: Context) {
    private val vlc = VLC(context)
    private val mediaPlayer = MediaPlayer(vlc)

    fun play(url: String) {
        val uri = Uri.parse(url)
        val media = Media(mediaPlayer, uri)
        mediaPlayer.setMedia(media)
        mediaPlayer.setOption(":network-caching=1500")
        mediaPlayer.setOption(":hwdec=auto")
        mediaPlayer.play()
    }

    fun release() {
        mediaPlayer.stop()
        mediaPlayer.release()
        vlc.release()
    }
}