package com.drbreadz.lexura.ui

import android.speech.tts.TextToSpeech
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.drbreadz.lexura.data.Lesson
import com.drbreadz.lexura.data.Question
import com.drbreadz.lexura.data.Sfx
import com.drbreadz.lexura.data.SoundManager
import java.util.Locale

@Composable
fun LessonScreen(lesson: Lesson, sound: SoundManager, onExit: () -> Unit, onFinish: (Int) -> Unit) {
    val ctx = LocalContext.current
    val tts = remember { mutableStateOf<TextToSpeech?>(null) }
    DisposableEffect(Unit) {
        var engine: TextToSpeech? = null
        engine = TextToSpeech(ctx) { if (it == TextToSpeech.SUCCESS) engine?.language = Locale.US }
        tts.value = engine
        onDispose { engine?.shutdown() }
    }
    val speak: (String) -> Unit = { if (sound.enabled) tts.value?.speak(it, TextToSpeech.QUEUE_FLUSH, null, null) }

    var stage by remember { mutableIntStateOf(0) } // 0 materi, 1 kuis, 2 selesai, 3 gagal
    var correct by remember { mutableIntStateOf(0) }
    var attempt by remember { mutableIntStateOf(0) }

    when (stage) {
        0 -> Column(Modifier.fillMaxSize().padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Row(Modifier.fillMaxWidth()) { IconButton(onExit) { Icon(Icons.Default.Close, null) } }
            Spacer(Modifier.height(16.dp))
            Text(lesson.emoji, fontSize = 64.sp)
            Text(lesson.title, fontSize = 28.sp, fontWeight = FontWeight.ExtraBold)
            Spacer(Modifier.height(24.dp))
            lesson.notes.forEach { note ->
                // Baris berformat "English = Indonesia" bisa diketuk untuk mendengar pengucapannya
                val english = note.substringBefore(" = ", "").takeIf { " = " in note }
                if (english != null) {
                    Text("🔊 $note", fontSize = 17.sp, modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .clickable { sound.play(Sfx.TAP); speak(english) }.padding(vertical = 6.dp, horizontal = 4.dp))
                } else {
                    Text("• $note", fontSize = 17.sp, modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp, horizontal = 4.dp))
                }
            }
            Text("Ketuk baris 🔊 untuk mendengar pengucapan", color = GrayDark, fontSize = 13.sp,
                modifier = Modifier.padding(top = 8.dp))
            Spacer(Modifier.weight(1f))
            BigButton("MULAI", Green, GreenDark) { sound.play(Sfx.TAP); stage = 1 }
        }
        1 -> key(attempt) {
            Quiz(lesson, sound, speak, onExit) { c, failed ->
                correct = c; stage = if (failed) 3 else 2
                sound.play(if (failed) Sfx.FAIL else Sfx.COMPLETE)
            }
        }
        2 -> Column(Modifier.fillMaxSize().padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Spacer(Modifier.weight(1f))
            Text("🎉", fontSize = 72.sp)
            Text("Pelajaran selesai!", fontSize = 26.sp, fontWeight = FontWeight.ExtraBold, color = Orange)
            Spacer(Modifier.height(12.dp))
            Text("+${correct * 10} XP", fontSize = 22.sp, fontWeight = FontWeight.Bold)
            Text("Benar $correct dari ${lesson.questions.size}", color = GrayDark)
            Spacer(Modifier.weight(1f))
            BigButton("LANJUT", Green, GreenDark) { onFinish(correct * 10) }
        }
        else -> Column(Modifier.fillMaxSize().padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Spacer(Modifier.weight(1f))
            Text("💔", fontSize = 72.sp)
            Text("Hati habis!", fontSize = 26.sp, fontWeight = FontWeight.ExtraBold, color = Red)
            Text("Jangan menyerah, coba lagi ya.", color = GrayDark)
            Spacer(Modifier.weight(1f))
            BigButton("COBA LAGI", Green, GreenDark) { sound.play(Sfx.TAP); attempt++; stage = 1 }
            Spacer(Modifier.height(8.dp))
            TextButton(onExit) { Text("Keluar", color = GrayDark) }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun Quiz(lesson: Lesson, sound: SoundManager, speak: (String) -> Unit, onExit: () -> Unit, onEnd: (Int, Boolean) -> Unit) {
    val qs = lesson.questions
    var i by remember { mutableIntStateOf(0) }
    var hearts by remember { mutableIntStateOf(5) }
    var correct by remember { mutableIntStateOf(0) }
    var checked by remember { mutableStateOf(false) }
    var ok by remember { mutableStateOf(false) }
    var selected by remember(i) { mutableStateOf<String?>(null) }
    val picked = remember(i) { mutableStateListOf<Int>() }
    val q = qs[i]
    val bank = remember(i) {
        when (q) {
            is Question.Order -> (q.answer + q.extra).shuffled()
            is Question.Choice -> q.options.shuffled()
        }
    }
    val progress by animateFloatAsState(i.toFloat() / qs.size, label = "progress")

    fun check() {
        ok = when (q) {
            is Question.Choice -> selected == q.answer
            is Question.Order -> picked.map { bank[it] } == q.answer
        }
        checked = true
        if (ok) {
            correct++
            sound.play(Sfx.CORRECT)
            speak(if (q is Question.Order) q.answer.joinToString(" ") else (q as Question.Choice).answer)
        } else { hearts--; sound.play(Sfx.WRONG) }
    }

    fun next() {
        if (hearts <= 0) onEnd(correct, true)
        else if (i + 1 >= qs.size) onEnd(correct, false)
        else { i++; checked = false }
    }

    val canCheck = when (q) { is Question.Choice -> selected != null; is Question.Order -> picked.isNotEmpty() }

    Column(Modifier.fillMaxSize()) {
        Row(Modifier.fillMaxWidth().padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            IconButton(onExit) { Icon(Icons.Default.Close, null, tint = GrayDark) }
            LinearProgressIndicator(
                progress = { progress }, modifier = Modifier.weight(1f).height(14.dp).clip(RoundedCornerShape(8.dp)),
                color = Green, trackColor = Gray, strokeCap = androidx.compose.ui.graphics.StrokeCap.Round
            )
            Text("  ❤️ $hearts", fontWeight = FontWeight.Bold, color = Red, fontSize = 16.sp)
        }

        Column(Modifier.weight(1f).padding(horizontal = 20.dp)) {
            Text(q.prompt, fontSize = 22.sp, fontWeight = FontWeight.ExtraBold, modifier = Modifier.padding(vertical = 16.dp))
            when (q) {
                is Question.Choice -> bank.forEach { opt ->
                    val sel = selected == opt
                    val border = when {
                        checked && opt == q.answer -> Green
                        checked && sel -> Red
                        sel -> Blue
                        else -> Gray
                    }
                    val bg by animateColorAsState(
                        when { checked && opt == q.answer -> LightGreen; checked && sel -> LightRed
                            sel -> Color(0xFFDDF4FF); else -> Color.White }, label = "bg"
                    )
                    Text(
                        opt, fontSize = 18.sp, fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp)
                            .clip(RoundedCornerShape(14.dp)).background(bg)
                            .border(BorderStroke(2.dp, border), RoundedCornerShape(14.dp))
                            .clickable(enabled = !checked) { sound.play(Sfx.TAP); selected = opt }.padding(16.dp)
                    )
                }
                is Question.Order -> {
                    FlowRow(
                        Modifier.fillMaxWidth().heightIn(min = 96.dp)
                            .border(BorderStroke(2.dp, Gray), RoundedCornerShape(14.dp)).padding(10.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        picked.toList().forEach { idx ->
                            Chip(bank[idx], enabled = !checked) { sound.play(Sfx.TAP); picked.remove(idx) }
                        }
                    }
                    Spacer(Modifier.height(24.dp))
                    FlowRow(
                        Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        bank.forEachIndexed { idx, w ->
                            val used = idx in picked
                            if (used) Chip(w, enabled = false, faded = true) {}
                            else Chip(w, enabled = !checked) { sound.play(Sfx.TAP); picked.add(idx) }
                        }
                    }
                }
            }
        }

        Column(
            Modifier.fillMaxWidth()
                .background(if (!checked) Color.White else if (ok) LightGreen else LightRed)
                .padding(16.dp)
        ) {
            if (checked) {
                Text(if (ok) "Benar! 🎉" else "Kurang tepat", fontSize = 20.sp, fontWeight = FontWeight.ExtraBold,
                    color = if (ok) GreenDark else Red)
                if (!ok) Text(
                    "Jawaban: " + when (q) { is Question.Choice -> q.answer; is Question.Order -> q.answer.joinToString(" ") },
                    color = Red, modifier = Modifier.padding(top = 2.dp)
                )
                Spacer(Modifier.height(12.dp))
            }
            when {
                !checked -> BigButton("PERIKSA", if (canCheck) Green else Gray, if (canCheck) GreenDark else GrayDark, canCheck) { check() }
                ok -> BigButton("LANJUT", Green, GreenDark) { next() }
                else -> BigButton("LANJUT", Red, Color(0xFFC62828)) { next() }
            }
        }
    }
}

@Composable
private fun Chip(text: String, enabled: Boolean, faded: Boolean = false, onClick: () -> Unit) {
    Text(
        text, fontSize = 17.sp, fontWeight = FontWeight.SemiBold,
        color = if (faded) Color.Transparent else Ink,
        modifier = Modifier.clip(RoundedCornerShape(12.dp))
            .background(if (faded) Gray else Color.White)
            .border(BorderStroke(2.dp, Gray), RoundedCornerShape(12.dp))
            .clickable(enabled = enabled, onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 10.dp)
    )
}

@Composable
private fun BigButton(text: String, color: Color, shadow: Color, enabled: Boolean = true, onClick: () -> Unit) {
    Button(
        onClick = onClick, enabled = enabled, shape = RoundedCornerShape(16.dp),
        modifier = Modifier.fillMaxWidth().height(54.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = color, contentColor = if (color == Gray) GrayDark else Color.White,
            disabledContainerColor = Gray, disabledContentColor = GrayDark
        )
    ) { Text(text, fontWeight = FontWeight.ExtraBold, fontSize = 16.sp, textAlign = TextAlign.Center) }
}
