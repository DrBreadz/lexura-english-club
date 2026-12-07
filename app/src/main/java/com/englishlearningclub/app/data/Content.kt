package com.englishlearningclub.app.data

import com.englishlearningclub.app.data.Question.Choice
import com.englishlearningclub.app.data.Question.Order

private fun mc(p: String, a: String, vararg o: String) = Choice(p, listOf(a) + o.toList(), a)
private fun ord(p: String, answer: String, vararg extra: String) =
    Order(p, answer.split(" "), extra.toList())

object Content {
    val lessons: List<Lesson> = listOf(
        // ---------------- DASAR ----------------
        Lesson("b1", Level.BASIC, "Sapaan", "👋",
            listOf("Hello / Hi = Halo", "Good morning = Selamat pagi", "Nice to meet you = Senang bertemu denganmu"),
            listOf(
                mc("Apa arti \"Good morning\"?", "Selamat pagi", "Selamat malam", "Terima kasih", "Sampai jumpa"),
                mc("Balasan yang tepat untuk \"How are you?\"", "I'm fine, thank you.", "I'm Budi's.", "It's blue.", "Yes, I'm six."),
                ord("Susun: \"Nama saya Ani\"", "My name is Ani", "am", "your"),
                mc("Lengkapi: ___ to meet you.", "Nice", "Good", "Happy day", "Morning")
            )),
        Lesson("b2", Level.BASIC, "Angka & Warna", "🎨",
            listOf("One, two, three ... ten", "Red = merah, Blue = biru, Green = hijau", "I have three apples = Saya punya tiga apel"),
            listOf(
                mc("Bahasa Inggris dari \"merah\"?", "Red", "Blue", "Green", "Black"),
                mc("Pilih: \"sepuluh\"", "Ten", "Tan", "Tin", "Net"),
                ord("Susun: \"Saya punya tiga apel\"", "I have three apples", "has", "a"),
                mc("Twelve = ?", "12", "20", "2", "120")
            )),
        Lesson("b3", Level.BASIC, "Rutinitas Harian", "🏠",
            listOf("Present Simple untuk kebiasaan", "I/You/We/They + verb; He/She/It + verb-s", "She goes to school every day"),
            listOf(
                mc("She ___ to school every day.", "goes", "go", "going", "gone"),
                mc("I ___ breakfast at seven.", "eat", "eats", "eating", "ate"),
                ord("Susun: \"Dia bekerja di kantor\"", "She works in an office", "work", "at"),
                mc("They ___ football on Sunday.", "play", "plays", "playing", "played")
            )),
        // ---------------- MENENGAH ----------------
        Lesson("m1", Level.INTERMEDIATE, "Past Simple", "⏪",
            listOf("Dipakai untuk kejadian lampau yang selesai", "Regular: work → worked; Irregular: go → went, see → saw", "Penanda: yesterday, last night, ago"),
            listOf(
                mc("Yesterday, I ___ to the market.", "went", "go", "goes", "going"),
                mc("Bentuk lampau dari \"see\"?", "saw", "seen", "seed", "sawed"),
                ord("Susun: \"Kami menonton film kemarin\"", "We watched a movie yesterday", "watch", "tomorrow"),
                mc("She ___ her homework last night.", "finished", "finish", "finishes", "finishing")
            )),
        Lesson("m2", Level.INTERMEDIATE, "Rencana & Masa Depan", "🔮",
            listOf("will = keputusan spontan / prediksi", "be going to = rencana yang sudah ada", "might = mungkin"),
            listOf(
                mc("I ___ visit Bali next month.", "will", "did", "was", "am"),
                mc("\"Saya akan belajar malam ini.\"", "I am going to study tonight.", "I studied tonight.", "I was study tonight.", "I studying tonight."),
                ord("Susun: \"Dia akan datang besok\"", "He will come tomorrow", "came", "yesterday"),
                mc("It's cloudy. It ___ rain.", "might", "did", "mighted", "rains")
            )),
        Lesson("m3", Level.INTERMEDIATE, "Restoran & Travel", "✈️",
            listOf("Could I have ...? = Bolehkah saya minta ...?", "Where is ...? = Di mana ...?", "Boarding pass, passport, luggage"),
            listOf(
                mc("Waiter: \"Are you ready to ___?\"", "order", "orders", "ordering", "ordered"),
                mc("\"Bisakah saya minta tagihan?\"", "Could I have the bill, please?", "Can I bill you?", "I am bill now.", "Where is bill me?"),
                ord("Susun: \"Di mana stasiunnya?\"", "Where is the station", "are", "at"),
                mc("\"Boarding pass\" dibutuhkan di ...", "airport", "restaurant", "school", "market")
            )),
        // ---------------- PROFESIONAL ----------------
        Lesson("p1", Level.PROFESSIONAL, "Email Bisnis", "✉️",
            listOf("Opening: Dear Mr./Ms. ...", "Closing: Best regards / Kind regards", "Please find the attached file = Silakan lihat file terlampir"),
            listOf(
                mc("Pembuka formal: ___ Mr. Smith,", "Dear", "Hey", "Yo", "Hi guys"),
                mc("Penutup: \"Best ___\"", "regards", "wishes you", "friend", "bye bye"),
                ord("Susun: \"Saya melampirkan laporan itu\"", "I have attached the report", "attach", "your"),
                mc("\"Please find the attached file\" artinya?", "Silakan lihat file terlampir", "Tolong hapus file", "Saya kirim kopi", "File hilang")
            )),
        Lesson("p2", Level.PROFESSIONAL, "Meeting & Presentasi", "📊",
            listOf("Let's move on to ... = Mari lanjut ke ...", "I see your point, but ... = sopan untuk tidak setuju", "Deadline = batas waktu"),
            listOf(
                mc("\"Let's move on to the next agenda item\" artinya?", "Mari lanjut ke agenda berikutnya", "Mari tutup rapat", "Mari ulangi dari awal", "Mari makan siang"),
                mc("Cara sopan untuk tidak setuju:", "I see your point, but I have a different view.", "You are wrong.", "That's stupid.", "No way."),
                ord("Susun: \"Saya ingin memulai presentasi\"", "I would like to begin the presentation", "want", "too"),
                mc("\"Deadline\" artinya?", "Batas waktu", "Gaji", "Rapat", "Klien")
            )),
        Lesson("p3", Level.PROFESSIONAL, "Wawancara & Negosiasi", "🤝",
            listOf("Tell me about yourself = Ceritakan tentang dirimu", "Strengths / weaknesses = kelebihan / kekurangan", "Would you consider ...? = Apakah Anda mau mempertimbangkan ...?"),
            listOf(
                mc("Interview: \"Tell me about ___.\"", "yourself", "you self", "your", "myself"),
                mc("\"Strengths\" artinya?", "Kelebihan", "Kelemahan", "Gaji", "Jabatan"),
                ord("Susun: \"Kami bisa menawarkan diskon 10%\"", "We can offer a 10% discount", "offers", "an"),
                mc("Negosiasi sopan: \"Would you ___ a lower price?\"", "consider", "considering", "considered", "considers")
            ))
    )
}
