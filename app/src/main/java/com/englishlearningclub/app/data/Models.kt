package com.englishlearningclub.app.data

enum class Level(val title: String, val subtitle: String, val colorHex: Long) {
    BASIC("Dasar", "Kosakata & kalimat sehari-hari", 0xFF58CC02),
    INTERMEDIATE("Menengah", "Tenses, perjalanan & percakapan", 0xFF1CB0F6),
    PROFESSIONAL("Profesional", "Email, meeting & karier", 0xFFCE82FF)
}

sealed class Question {
    abstract val prompt: String

    /** Pilihan ganda. [answer] harus ada di dalam [options]. */
    data class Choice(override val prompt: String, val options: List<String>, val answer: String) : Question()

    /** Susun kata menjadi kalimat. [extra] = kata pengecoh. */
    data class Order(override val prompt: String, val answer: List<String>, val extra: List<String>) : Question()
}

data class Lesson(
    val id: String,
    val level: Level,
    val title: String,
    val emoji: String,
    val notes: List<String>,
    val questions: List<Question>
)

data class ChatMsg(val fromUser: Boolean, val text: String)
