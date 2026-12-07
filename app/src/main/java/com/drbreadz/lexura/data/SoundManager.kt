package com.drbreadz.lexura.data

import android.content.Context
import android.content.SharedPreferences
import android.media.AudioAttributes
import android.media.SoundPool
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.drbreadz.lexura.R

enum class Sfx { TAP, CORRECT, WRONG, COMPLETE, FAIL }

/** Efek suara pendek lewat SoundPool. Bisa dimatikan; pilihan disimpan di SharedPreferences. */
class SoundManager(ctx: Context, private val prefs: SharedPreferences) {
    private val pool = SoundPool.Builder()
        .setMaxStreams(4)
        .setAudioAttributes(
            AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_GAME)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .build()
        ).build()

    private val ids = mapOf(
        Sfx.TAP to pool.load(ctx, R.raw.sfx_tap, 1),
        Sfx.CORRECT to pool.load(ctx, R.raw.sfx_correct, 1),
        Sfx.WRONG to pool.load(ctx, R.raw.sfx_wrong, 1),
        Sfx.COMPLETE to pool.load(ctx, R.raw.sfx_complete, 1),
        Sfx.FAIL to pool.load(ctx, R.raw.sfx_fail, 1)
    )

    var enabled by mutableStateOf(prefs.getBoolean("sound", true))
        private set

    fun play(sfx: Sfx) {
        if (enabled) pool.play(ids.getValue(sfx), 1f, 1f, 1, 0, 1f)
    }

    fun setEnabled(on: Boolean) {
        enabled = on
        prefs.edit().putBoolean("sound", on).apply()
        if (on) play(Sfx.TAP)
    }

    fun release() = pool.release()
}
