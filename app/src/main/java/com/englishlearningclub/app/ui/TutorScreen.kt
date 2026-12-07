package com.englishlearningclub.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.englishlearningclub.app.data.AiTutor
import com.englishlearningclub.app.data.ChatMsg
import kotlinx.coroutines.launch

@Composable
fun TutorScreen() {
    val msgs = remember {
        mutableStateListOf(
            ChatMsg(false, "Hi! I'm Coach Ellie 👋\nTanyakan apa saja tentang bahasa Inggris, atau tulis kalimat dan aku akan koreksi!")
        )
    }
    var input by remember { mutableStateOf("") }
    var loading by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    val listState = rememberLazyListState()

    LaunchedEffect(msgs.size, loading) { listState.animateScrollToItem(msgs.lastIndex) }

    fun send(text: String) {
        if (text.isBlank() || loading) return
        msgs.add(ChatMsg(true, text.trim()))
        input = ""
        loading = true
        val snapshot = msgs.toList()
        scope.launch {
            val reply = AiTutor.chat(snapshot)
            msgs.add(ChatMsg(false, reply))
            loading = false
        }
    }

    Column(Modifier.fillMaxSize()) {
        Text("🤖 AI Tutor", fontWeight = FontWeight.ExtraBold, fontSize = 22.sp, modifier = Modifier.padding(16.dp))
        LazyColumn(
            Modifier.weight(1f).fillMaxWidth(), state = listState,
            contentPadding = PaddingValues(horizontal = 12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(msgs) { m ->
                Box(Modifier.fillMaxWidth(), contentAlignment = if (m.fromUser) Alignment.CenterEnd else Alignment.CenterStart) {
                    Text(
                        m.text,
                        color = if (m.fromUser) Color.White else Ink,
                        modifier = Modifier.widthIn(max = 300.dp)
                            .clip(RoundedCornerShape(18.dp))
                            .background(if (m.fromUser) Green else Color(0xFFF1F1F1))
                            .padding(horizontal = 14.dp, vertical = 10.dp)
                    )
                }
            }
            if (loading) item { Text("Coach Ellie sedang mengetik…", color = GrayDark, fontSize = 13.sp) }
        }
        Row(Modifier.horizontalScroll(rememberScrollState()).padding(horizontal = 12.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("Ajak aku latihan percakapan", "Jelaskan Present Perfect", "Beri 5 kosakata bisnis").forEach { s ->
                Text(s, fontSize = 13.sp, color = Blue, fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.clip(RoundedCornerShape(20.dp)).border(2.dp, Gray, RoundedCornerShape(20.dp))
                        .clickable { send(s) }.padding(horizontal = 12.dp, vertical = 8.dp))
            }
        }
        Row(Modifier.fillMaxWidth().padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            OutlinedTextField(
                input, { input = it }, Modifier.weight(1f),
                placeholder = { Text("Tulis pesan…") }, shape = RoundedCornerShape(24.dp), maxLines = 4
            )
            Spacer(Modifier.width(8.dp))
            Button(onClick = { send(input) }, enabled = !loading && input.isNotBlank(),
                colors = ButtonDefaults.buttonColors(containerColor = Green)) { Text("Kirim") }
        }
    }
}
