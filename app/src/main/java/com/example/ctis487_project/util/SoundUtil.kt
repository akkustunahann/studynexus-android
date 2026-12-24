package com.example.ctis487_project.util

import android.content.Context
import android.media.MediaPlayer
import com.example.ctis487_project.R

object SoundUtil {
    //plays res/raw/complete.wav when an item is completed
    fun completed(context: Context) {
        val player = MediaPlayer.create(context, R.raw.complete)
        player.setOnCompletionListener {
            player.release()
        }
        player.start()
    }
}
