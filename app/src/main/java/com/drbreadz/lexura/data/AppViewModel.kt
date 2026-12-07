package com.drbreadz.lexura.data

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import java.time.LocalDate

class AppViewModel(app: Application) : AndroidViewModel(app) {
    private val sp = app.getSharedPreferences("lexura", 0)

    val sound = SoundManager(app, sp)

    override fun onCleared() { sound.release() }

    var xp by mutableIntStateOf(sp.getInt("xp", 0)); private set
    var streak by mutableIntStateOf(sp.getInt("streak", 0)); private set
    var done by mutableStateOf(sp.getStringSet("done", emptySet())!!.toSet()); private set

    fun isUnlocked(index: Int) = index == 0 || Content.lessons[index - 1].id in done

    fun complete(id: String, gained: Int) {
        xp += gained
        done = done + id
        val today = LocalDate.now()
        val last = sp.getString("last", null)?.let { LocalDate.parse(it) }
        if (last != today) streak = if (last == today.minusDays(1)) streak + 1 else 1
        sp.edit().putInt("xp", xp).putInt("streak", streak)
            .putString("last", today.toString()).putStringSet("done", done).apply()
    }
}
