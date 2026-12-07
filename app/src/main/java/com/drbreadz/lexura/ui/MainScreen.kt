package com.drbreadz.lexura.ui

import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.drbreadz.lexura.data.AppViewModel
import com.drbreadz.lexura.data.Content
import com.drbreadz.lexura.data.Level
import com.drbreadz.lexura.data.Sfx

@Composable
fun MainScreen(vm: AppViewModel, onOpenLesson: (String) -> Unit) {
    var tab by remember { mutableIntStateOf(0) }
    Scaffold(
        bottomBar = {
            NavigationBar(containerColor = Color.White) {
                listOf("🏠" to "Belajar", "🤖" to "AI Tutor", "👤" to "Profil").forEachIndexed { i, (e, l) ->
                    NavigationBarItem(
                        selected = tab == i, onClick = { if (tab != i) vm.sound.play(Sfx.TAP); tab = i },
                        icon = { Text(e, fontSize = 22.sp) }, label = { Text(l) },
                        colors = NavigationBarItemDefaults.colors(indicatorColor = LightGreen)
                    )
                }
            }
        }
    ) { pad ->
        Box(Modifier.padding(pad).fillMaxSize()) {
            when (tab) {
                0 -> PathScreen(vm, onOpenLesson)
                1 -> TutorScreen()
                else -> ProfileScreen(vm)
            }
        }
    }
}

@Composable
private fun PathScreen(vm: AppViewModel, onOpen: (String) -> Unit) {
    val zigzag = listOf(0, 36, 56, 36, 0, -36, -56, -36)
    Column(Modifier.fillMaxSize()) {
        Row(
            Modifier.fillMaxWidth().padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text("Lexura English Club", fontWeight = FontWeight.ExtraBold, fontSize = 18.sp, color = GreenDark)
            Text("🔥 ${vm.streak}   ⭐ ${vm.xp}", fontWeight = FontWeight.Bold, fontSize = 16.sp)
        }
        LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(bottom = 32.dp)) {
            Level.entries.forEach { level ->
                item {
                    Column(
                        Modifier.padding(16.dp).fillMaxWidth().clip(RoundedCornerShape(16.dp))
                            .background(Color(level.colorHex)).padding(16.dp)
                    ) {
                        Text(level.title.uppercase(), color = Color.White, fontWeight = FontWeight.ExtraBold, fontSize = 18.sp)
                        Text(level.subtitle, color = Color.White.copy(alpha = .9f), fontSize = 14.sp)
                    }
                }
                val items = Content.lessons.withIndex().filter { it.value.level == level }
                items(items.size) { n ->
                    val (idx, lesson) = items[n]
                    val unlocked = vm.isUnlocked(idx)
                    val finished = lesson.id in vm.done
                    val current = unlocked && !finished
                    val color = when { finished -> Orange; unlocked -> Color(level.colorHex); else -> Gray }
                    val pulse by rememberInfiniteTransition(label = "p").animateFloat(
                        1f, 1.08f, infiniteRepeatable(tween(700), RepeatMode.Reverse), label = "s"
                    )
                    Column(
                        Modifier.fillMaxWidth().padding(vertical = 10.dp)
                            .offset(x = zigzag[idx % zigzag.size].dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(
                            Modifier.size(78.dp).scale(if (current) pulse else 1f)
                                .clip(CircleShape).background(color)
                                .clickable(enabled = unlocked) { vm.sound.play(Sfx.TAP); onOpen(lesson.id) },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(if (!unlocked) "🔒" else if (finished) "✅" else lesson.emoji, fontSize = 32.sp)
                        }
                        Spacer(Modifier.height(6.dp))
                        Text(lesson.title, fontWeight = FontWeight.Bold, fontSize = 14.sp,
                            color = if (unlocked) Ink else GrayDark, textAlign = TextAlign.Center)
                    }
                }
            }
        }
    }
}

@Composable
private fun ProfileScreen(vm: AppViewModel) {
    val level = when { vm.xp < 100 -> "Pemula 🌱"; vm.xp < 250 -> "Pelajar 📘"; else -> "Profesional 🏆" }
    Column(Modifier.fillMaxSize().padding(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Text("Profil", fontWeight = FontWeight.ExtraBold, fontSize = 26.sp)
        Text("Peringkat: $level", fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            StatCard("🔥", "${vm.streak}", "Hari beruntun", Modifier.weight(1f))
            StatCard("⭐", "${vm.xp}", "Total XP", Modifier.weight(1f))
        }
        StatCard("📚", "${vm.done.size} / ${Content.lessons.size}", "Pelajaran selesai", Modifier.fillMaxWidth())
        OutlinedCard(Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp), border = BorderStroke(2.dp, Gray)) {
            Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("🔊 Suara", fontWeight = FontWeight.ExtraBold, fontSize = 18.sp)
                    Text("Efek suara & pengucapan", color = GrayDark, fontSize = 13.sp)
                }
                Switch(
                    checked = vm.sound.enabled, onCheckedChange = { vm.sound.setEnabled(it) },
                    colors = SwitchDefaults.colors(checkedTrackColor = Green)
                )
            }
        }
    }
}

@Composable
private fun StatCard(emoji: String, value: String, label: String, modifier: Modifier) {
    OutlinedCard(modifier, shape = RoundedCornerShape(16.dp), border = BorderStroke(2.dp, Gray)) {
        Column(Modifier.padding(16.dp)) {
            Text("$emoji $value", fontWeight = FontWeight.ExtraBold, fontSize = 22.sp)
            Text(label, color = GrayDark, fontSize = 13.sp)
        }
    }
}
