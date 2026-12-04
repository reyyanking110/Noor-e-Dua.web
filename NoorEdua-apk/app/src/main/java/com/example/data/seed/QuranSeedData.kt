package com.example.data.seed

import com.example.data.local.AyahEntity
import com.example.data.local.ParaEntity
import com.example.data.local.SurahEntity

object QuranSeedData {

    private fun surahAudio(num: Int): String =
        "https://cdn.islamic.network/quran/audio-surah/128/ar.alafasy/$num.mp3"

    private fun ayahAudio(surah: Int, ayah: Int): String {
        val s = surah.toString().padStart(3, '0')
        val a = ayah.toString().padStart(3, '0')
        return "https://everyayah.com/data/Alafasy_128kbps/${s}${a}.mp3"
    }

    val paras: List<ParaEntity> = listOf(
        ParaEntity(1, "الم", "Alif Lam Meem", 1, 1, 2, 141),
        ParaEntity(2, "سَيَقُولُ", "Sayaqool", 2, 142, 2, 252),
        ParaEntity(3, "تِلْكَ الرُّسُلُ", "Tilka ar-Rusul", 2, 253, 3, 92),
        ParaEntity(4, "لَنْ تَنَالُوا", "Lan Tanaaloo", 3, 93, 4, 23),
        ParaEntity(5, "وَالْمُحْصَنَاتُ", "Wal Muhsanat", 4, 24, 4, 147),
        ParaEntity(6, "لَا يُحِبُّ اللَّهُ", "La Yuhibbullah", 4, 148, 5, 81),
        ParaEntity(7, "وَإِذَا سَمِعُوا", "Wa Iza Sami'u", 5, 82, 6, 110),
        ParaEntity(8, "وَلَوْ أَنَّنَا", "Wa Law Annana", 6, 111, 7, 87),
        ParaEntity(9, "قَالَ الْمَلَأُ", "Qalal Mala'u", 7, 88, 8, 40),
        ParaEntity(10, "وَاعْلَمُوا", "Wa'lamoo", 8, 41, 9, 92),
        ParaEntity(11, "يَعْتَذِرُونَ", "Ya'tadhirun", 9, 93, 11, 5),
        ParaEntity(12, "وَمَا مِنْ دَابَّةٍ", "Wa Ma Min Dabbah", 11, 6, 12, 52),
        ParaEntity(13, "وَمَا أُبَرِّئُ", "Wa Ma Ubarri'u", 12, 53, 14, 52),
        ParaEntity(14, "رُبَمَا", "Rubama", 15, 1, 16, 128),
        ParaEntity(15, "سُبْحَانَ الَّذِي", "Subhanalladhi", 17, 1, 18, 74),
        ParaEntity(16, "قَالَ أَلَمْ", "Qala Alam", 18, 75, 20, 135),
        ParaEntity(17, "اقْتَرَبَ لِلنَّاسِ", "Iqtaraba lin-Nasi", 21, 1, 22, 78),
        ParaEntity(18, "قَدْ أَفْلَحَ", "Qad Aflaha", 23, 1, 25, 20),
        ParaEntity(19, "وَقَالَ الَّذِينَ", "Wa Qalalladhina", 25, 21, 27, 55),
        ParaEntity(20, "أَمَّنْ خَلَقَ", "Amman Khalaqa", 27, 56, 29, 45),
        ParaEntity(21, "اتْلُ مَا أُوحِيَ", "Utlu Ma Uhiya", 29, 46, 33, 30),
        ParaEntity(22, "وَمَنْ يَقْنُتْ", "Wa Man Yaqnut", 33, 31, 36, 27),
        ParaEntity(23, "وَمَا لِيَ", "Wa Maliya", 36, 28, 39, 31),
        ParaEntity(24, "فَمَنْ أَظْلَمُ", "Faman Azlamu", 39, 32, 41, 46),
        ParaEntity(25, "إِلَيْهِ يُرَدُّ", "Ilayhi Yuraddu", 41, 47, 45, 37),
        ParaEntity(26, "حم", "Ha Meem", 46, 1, 51, 30),
        ParaEntity(27, "قَالَ فَمَا خَطْبُكُمْ", "Qala Fama Khatbukum", 51, 31, 57, 29),
        ParaEntity(28, "قَدْ سَمِعَ اللَّهُ", "Qad Sami'allahu", 58, 1, 66, 12),
        ParaEntity(29, "تَبَارَكَ الَّذِي", "Tabarakalladhi", 67, 1, 77, 50),
        ParaEntity(30, "عَمَّ", "Amma Yatasa'aloon", 78, 1, 114, 6)
    )

    private data class SSpec(
        val num: Int,
        val ar: String,
        val en: String,
        val meaning: String,
        val type: String,
        val ayahs: Int,
        val jStart: Int,
        val jEnd: Int,
        val ruku: Int
    )

    private val rawSurahs = listOf(
        SSpec(1, "الفاتحة", "Al-Fatihah", "The Opening", "Makki", 7, 1, 1, 1),
        SSpec(2, "البقرة", "Al-Baqarah", "The Cow", "Madani", 286, 1, 3, 40),
        SSpec(3, "آل عمران", "Aal-e-Imran", "Family of Imran", "Madani", 200, 3, 4, 20),
        SSpec(4, "النساء", "An-Nisa", "The Women", "Madani", 176, 4, 6, 24),
        SSpec(5, "المائدة", "Al-Ma'idah", "The Table Spread", "Madani", 120, 6, 7, 16),
        SSpec(6, "الأنعام", "Al-An'am", "The Cattle", "Makki", 165, 7, 8, 20),
        SSpec(7, "الأعراف", "Al-A'raf", "The Heights", "Makki", 206, 8, 9, 24),
        SSpec(8, "الأنفال", "Al-Anfal", "The Spoils of War", "Madani", 75, 9, 10, 10),
        SSpec(9, "التوبة", "At-Tawbah", "The Repentance", "Madani", 129, 10, 11, 16),
        SSpec(10, "يونس", "Yunus", "Jonah", "Makki", 109, 11, 11, 11),
        SSpec(11, "هود", "Hud", "Hud", "Makki", 123, 11, 12, 10),
        SSpec(12, "يوسف", "Yusuf", "Joseph", "Makki", 111, 12, 13, 12),
        SSpec(13, "الرعد", "Ar-Ra'd", "The Thunder", "Madani", 43, 13, 13, 6),
        SSpec(14, "إبراهيم", "Ibrahim", "Abraham", "Makki", 52, 13, 13, 7),
        SSpec(15, "الحجر", "Al-Hijr", "The Rocky Tract", "Makki", 99, 14, 14, 6),
        SSpec(16, "النحل", "An-Nahl", "The Bee", "Makki", 128, 14, 14, 16),
        SSpec(17, "الإسراء", "Al-Isra", "The Night Journey", "Makki", 111, 15, 15, 12),
        SSpec(18, "الكهف", "Al-Kahf", "The Cave", "Makki", 110, 15, 16, 12),
        SSpec(19, "مريم", "Maryam", "Mary", "Makki", 98, 16, 16, 6),
        SSpec(20, "طه", "Ta-Ha", "Ta-Ha", "Makki", 135, 16, 16, 8),
        SSpec(21, "الأنبياء", "Al-Anbiya", "The Prophets", "Makki", 112, 17, 17, 7),
        SSpec(22, "الحج", "Al-Hajj", "The Pilgrimage", "Madani", 78, 17, 17, 10),
        SSpec(23, "المؤمنون", "Al-Mu'minun", "The Believers", "Makki", 118, 18, 18, 6),
        SSpec(24, "النور", "An-Nur", "The Light", "Madani", 64, 18, 18, 9),
        SSpec(25, "الفرقان", "Al-Furqan", "The Criterion", "Makki", 77, 18, 19, 6),
        SSpec(26, "الشعراء", "Ash-Shu'ara", "The Poets", "Makki", 227, 19, 19, 11),
        SSpec(27, "النمل", "An-Naml", "The Ant", "Makki", 93, 19, 20, 7),
        SSpec(28, "القصص", "Al-Qasas", "The Stories", "Makki", 88, 20, 20, 9),
        SSpec(29, "العنكبوت", "Al-Ankabut", "The Spider", "Makki", 69, 20, 21, 7),
        SSpec(30, "الروم", "Ar-Rum", "The Romans", "Makki", 60, 21, 21, 6),
        SSpec(31, "لقمان", "Luqman", "Luqman", "Makki", 34, 21, 21, 4),
        SSpec(32, "السجدة", "As-Sajdah", "The Prostration", "Makki", 30, 21, 21, 3),
        SSpec(33, "الأحزاب", "Al-Ahzab", "The Combined Forces", "Madani", 73, 21, 22, 9),
        SSpec(34, "سبأ", "Saba", "Sheba", "Makki", 54, 22, 22, 6),
        SSpec(35, "فاطر", "Fatir", "Originator", "Makki", 45, 22, 22, 5),
        SSpec(36, "يس", "Ya-Sin", "Ya Sin", "Makki", 83, 22, 23, 5),
        SSpec(37, "الصافات", "As-Saffat", "Those Ranged in Ranks", "Makki", 182, 23, 23, 5),
        SSpec(38, "ص", "Sad", "Sad", "Makki", 88, 23, 23, 5),
        SSpec(39, "الزمر", "Az-Zumar", "The Troops", "Makki", 75, 23, 24, 8),
        SSpec(40, "غافر", "Ghafir", "The Forgiver", "Makki", 85, 24, 24, 9),
        SSpec(41, "فصلت", "Fussilat", "Explained in Detail", "Makki", 54, 24, 25, 6),
        SSpec(42, "الشورى", "Ash-Shura", "The Consultation", "Makki", 53, 25, 25, 5),
        SSpec(43, "الزخرف", "Az-Zukhruf", "The Ornaments of Gold", "Makki", 89, 25, 25, 7),
        SSpec(44, "الدخان", "Ad-Dukhan", "The Smoke", "Makki", 59, 25, 25, 3),
        SSpec(45, "الجاثية", "Al-Jathiyah", "The Crouching", "Makki", 37, 25, 25, 4),
        SSpec(46, "الأحقاف", "Al-Ahqaf", "The Wind-Curved Sandhills", "Makki", 35, 26, 26, 4),
        SSpec(47, "محمد", "Muhammad", "Muhammad", "Madani", 38, 26, 26, 4),
        SSpec(48, "الفتح", "Al-Fath", "The Victory", "Madani", 29, 26, 26, 4),
        SSpec(49, "الحجرات", "Al-Hujurat", "The Rooms", "Madani", 18, 26, 26, 2),
        SSpec(50, "ق", "Qaf", "Qaf", "Makki", 45, 26, 26, 3),
        SSpec(51, "الذاريات", "Adh-Dhariyat", "The Winnowing Winds", "Makki", 60, 26, 27, 3),
        SSpec(52, "الطور", "At-Tur", "The Mount", "Makki", 49, 27, 27, 2),
        SSpec(53, "النجم", "An-Najm", "The Star", "Makki", 62, 27, 27, 3),
        SSpec(54, "القمر", "Al-Qamar", "The Moon", "Makki", 55, 27, 27, 3),
        SSpec(55, "الرحمن", "Ar-Rahman", "The Beneficent", "Madani", 78, 27, 27, 3),
        SSpec(56, "الواقعة", "Al-Waqi'ah", "The Inevitable", "Makki", 96, 27, 27, 3),
        SSpec(57, "الحديد", "Al-Hadid", "The Iron", "Madani", 29, 27, 27, 4),
        SSpec(58, "المجادلة", "Al-Mujadila", "The Pleading Woman", "Madani", 22, 28, 28, 3),
        SSpec(59, "الحشر", "Al-Hashr", "The Exile", "Madani", 24, 28, 28, 3),
        SSpec(60, "الممتحنة", "Al-Mumtahanah", "She That Is to Be Examined", "Madani", 13, 28, 28, 2),
        SSpec(61, "الصف", "As-Saff", "The Ranks", "Madani", 14, 28, 28, 2),
        SSpec(62, "الجمعة", "Al-Jumu'ah", "The Congregation", "Madani", 11, 28, 28, 2),
        SSpec(63, "المنافقون", "Al-Munafiqun", "The Hypocrites", "Madani", 11, 28, 28, 2),
        SSpec(64, "التغابن", "At-Taghabun", "The Mutual Disillusion", "Madani", 18, 28, 28, 2),
        SSpec(65, "الطلاق", "At-Talaq", "The Divorce", "Madani", 12, 28, 28, 2),
        SSpec(66, "التحريم", "At-Tahrim", "The Prohibition", "Madani", 12, 28, 28, 2),
        SSpec(67, "الملك", "Al-Mulk", "The Sovereignty", "Makki", 30, 29, 29, 2),
        SSpec(68, "القلم", "Al-Qalam", "The Pen", "Makki", 52, 29, 29, 2),
        SSpec(69, "الحاقة", "Al-Haqqah", "The Reality", "Makki", 52, 29, 29, 2),
        SSpec(70, "المعارج", "Al-Ma'arij", "The Ascending Stairways", "Makki", 44, 29, 29, 2),
        SSpec(71, "نوح", "Nuh", "Noah", "Makki", 28, 29, 29, 2),
        SSpec(72, "الجن", "Al-Jinn", "The Jinn", "Makki", 28, 29, 29, 2),
        SSpec(73, "المزمل", "Al-Muzzammil", "The Enshrouded One", "Makki", 20, 29, 29, 2),
        SSpec(74, "المدثر", "Al-Muddaththir", "The Cloaked One", "Makki", 56, 29, 29, 2),
        SSpec(75, "القيامة", "Al-Qiyamah", "The Resurrection", "Makki", 40, 29, 29, 2),
        SSpec(76, "الإنسان", "Al-Insan", "Man", "Madani", 31, 29, 29, 2),
        SSpec(77, "المرسلات", "Al-Mursalat", "The Emissaries", "Makki", 50, 29, 29, 2),
        SSpec(78, "النبأ", "An-Naba", "The Tidings", "Makki", 40, 30, 30, 2),
        SSpec(79, "النازعات", "An-Nazi'at", "Those Who Drag Forth", "Makki", 46, 30, 30, 2),
        SSpec(80, "عبس", "Abasa", "He Frowned", "Makki", 42, 30, 30, 1),
        SSpec(81, "التكوير", "At-Takwir", "The Overthrowing", "Makki", 29, 30, 30, 1),
        SSpec(82, "الانفطار", "Al-Infitar", "The Cleaving", "Makki", 19, 30, 30, 1),
        SSpec(83, "المطففين", "Al-Mutaffifin", "Defrauding", "Makki", 36, 30, 30, 1),
        SSpec(84, "الانشقاق", "Al-Inshiqaq", "The Sundering", "Makki", 25, 30, 30, 1),
        SSpec(85, "البروج", "Al-Buruj", "The Mansions of the Stars", "Makki", 22, 30, 30, 1),
        SSpec(86, "الطارق", "At-Tariq", "The Morning Star", "Makki", 17, 30, 30, 1),
        SSpec(87, "الأعلى", "Al-A'la", "The Most High", "Makki", 19, 30, 30, 1),
        SSpec(88, "الغاشية", "Al-Ghashiyah", "The Overwhelming", "Makki", 26, 30, 30, 1),
        SSpec(89, "الفجر", "Al-Fajr", "The Dawn", "Makki", 30, 30, 30, 1),
        SSpec(90, "البلد", "Al-Balad", "The City", "Makki", 20, 30, 30, 1),
        SSpec(91, "الشمس", "Ash-Shams", "The Sun", "Makki", 15, 30, 30, 1),
        SSpec(92, "الليل", "Al-Layl", "The Night", "Makki", 21, 30, 30, 1),
        SSpec(93, "الضحى", "Ad-Duhaa", "The Morning Hours", "Makki", 11, 30, 30, 1),
        SSpec(94, "الشرح", "Ash-Sharh", "The Relief", "Makki", 8, 30, 30, 1),
        SSpec(95, "التين", "At-Tin", "The Fig", "Makki", 8, 30, 30, 1),
        SSpec(96, "العلق", "Al-Alaq", "The Clot", "Makki", 19, 30, 30, 1),
        SSpec(97, "القدر", "Al-Qadr", "The Power", "Makki", 5, 30, 30, 1),
        SSpec(98, "البينة", "Al-Bayyinah", "The Clear Proof", "Madani", 8, 30, 30, 1),
        SSpec(99, "الزلزلة", "Az-Zalzalah", "The Earthquake", "Madani", 8, 30, 30, 1),
        SSpec(100, "العاديات", "Al-Adiyat", "The Courser", "Makki", 11, 30, 30, 1),
        SSpec(101, "القارعة", "Al-Qari'ah", "The Calamity", "Makki", 11, 30, 30, 1),
        SSpec(102, "التكاثر", "At-Takathur", "The Rivalry in World Increase", "Makki", 8, 30, 30, 1),
        SSpec(103, "العصر", "Al-Asr", "The Declining Day", "Makki", 3, 30, 30, 1),
        SSpec(104, "الهمزة", "Al-Humazah", "The Traducer", "Makki", 9, 30, 30, 1),
        SSpec(105, "الفيل", "Al-Fil", "The Elephant", "Makki", 5, 30, 30, 1),
        SSpec(106, "قريش", "Quraysh", "Quraysh", "Makki", 4, 30, 30, 1),
        SSpec(107, "الماعون", "Al-Ma'un", "The Small Kindnesses", "Makki", 7, 30, 30, 1),
        SSpec(108, "الكوثر", "Al-Kawthar", "The Abundance", "Makki", 3, 30, 30, 1),
        SSpec(109, "الكافرون", "Al-Kafirun", "The Disbelievers", "Makki", 6, 30, 30, 1),
        SSpec(110, "النصر", "An-Nasr", "The Divine Support", "Madani", 3, 30, 30, 1),
        SSpec(111, "المسد", "Al-Masad", "The Palm Fiber", "Makki", 5, 30, 30, 1),
        SSpec(112, "الإخلاص", "Al-Ikhlas", "The Sincerity", "Makki", 4, 30, 30, 1),
        SSpec(113, "الفلق", "Al-Falaq", "The Daybreak", "Makki", 5, 30, 30, 1),
        SSpec(114, "الناس", "An-Nas", "Mankind", "Makki", 6, 30, 30, 1)
    )

    private val customIntros: Map<Int, Triple<String, String, String>> = mapOf(
        1 to Triple(
            "Surah al-Fatihah ('The Opening') is the foundational chapter of the Holy Quran, recited in every unit of daily ritual prayer (Salah). Known as Umm al-Kitab (Mother of the Book) and al-Sab' al-Mathani (the Seven Oft-Repeated Verses), it encapsulates Tawheed, Divine Mercy, accountability, and guidance.",
            "سورہ فاتحہ قرآنِ مجید کی ابتدائی اور بنیادی سورت ہے جو ہر نماز کی ہر رکعت میں پڑھی جاتی ہے۔ اسے ام الکتاب اور سبع مثانی کہا جاتا ہے۔",
            "Surah al-Fatihah Quran-e-Majeed ki ibtidai surah hai jo har namaz ki har rakat mein padhi jati hai."
        ),
        2 to Triple(
            "Surah al-Baqarah is the longest chapter of the Holy Quran, revealed in Madinah. It contains foundational rulings of worship, social ethics, fasting, Hajj, and Ayat al-Kursi (2:255), the greatest verse of Divine Sovereignty.",
            "سورہ بقرہ قرآن مجید کی سب سے طویل مدنی سورت ہے جس میں عبادات، احکامِ شریعت اور آیت الکرسی (٢:٢٥٥) شامل ہیں۔",
            "Surah al-Baqarah Quran ki sab se lambi Madani surah hai jismein Ayat al-Kursi (2:255) bhi shamil hai."
        ),
        33 to Triple(
            "Surah al-Ahzab addresses community resilience, prophetic etiquette, and the purity of the Ahlul Bayt in Ayat al-Tatheer (33:33).",
            "سورہ احزاب مدنی سورت ہے جس میں آیتِ تطہیر (٣٣:٣٣) میں اہلِ بیتؑ کی طہارت و عصمت کا بیان ہے۔",
            "Surah al-Ahzab mein Ayat-e-Tatheer (33:33) nazil hui jismein Ahlul Bayt (AS) ki taharat ka bayan hai."
        ),
        36 to Triple(
            "Surah Ya-Sin is revered in prophetic narrations as the 'Heart of the Quran'. It affirms prophethood, signs of creation, and resurrection.",
            "سورہ یٰسین کو احادیثِ نبویؐ میں قلبِ قرآن قرار دیا گیا ہے، جو نبوت اور معاد کے دلائل پر مشتمل ہے۔",
            "Surah Ya-Sin ko Hadees mein Quran ka dil (Qalb-e-Quran) kaha gaya hai."
        ),
        76 to Triple(
            "Surah al-Insan (al-Dahr) was revealed in Madinah and highlights the selfless charity of Ali, Fatima, Hasan, and Hussain (AS), who fed the needy, orphan, and captive for three consecutive days while fasting.",
            "سورہ انسان (سورہ دہر) مدنی سورت ہے جو حضرت علیؑ، سیدہ فاطمہؑ اور حسنین کریمینؑ کے تین دن کے روزے اور ایثار کے واقعے کی شان میں نازل ہوئی۔",
            "Surah al-Insan (Surah Dahr) Ahlul Bayt (AS) ke teen din ke roze aur miskeen, yateem o aseer ko khana khilane ke waqia par nazil hui."
        ),
        97 to Triple(
            "Surah al-Qadr describes the Night of Decree (Laylatul Qadr), when the Holy Quran was sent down in full and angels descend with the Spirit by Allah's leave.",
            "سورہ قدر میں شبِ قدر کی عظمت کا بیان ہے جو ہزار مہینوں سے بہتر ہے اور جس میں فرشتے اور روح نازل ہوتے ہیں۔",
            "Surah al-Qadr Shab-e-Qadr ki fazilat bayan karti hai jo hazaar mahinon se behtar hai."
        ),
        108 to Triple(
            "Surah al-Kawthar is the shortest chapter of the Quran, promising abundant goodness (Kawthar) to the Holy Prophet (SAWW) and honoring his blessed lineage through Lady Fatima al-Zahra (SA).",
            "سورہ کوثر قرآن کی مختصر ترین سورت ہے جس میں رسولِ اکرمؐ کو خیرِ کثیر اور کوثر کی بشارت دی گئی ہے۔",
            "Surah al-Kawthar Quran ki sab se chhoti surah hai jo Huzoor (SAWW) ko ataa-e-Kawthar ki basharat deti hai."
        ),
        112 to Triple(
            "Surah al-Ikhlas (al-Tawheed) defines pure Islamic monotheism: Allah is One, Eternal Refuge, neither begetting nor begotten, with none comparable to Him.",
            "سورہ اخلاص (توحید) خالص توحیدِ الٰہی کا جامع بیان ہے کہ اللہ یکتا اور بے نیاز ہے۔",
            "Surah al-Ikhlas khalis Tawheed-e-Ilahi ka mukammal bayan hai."
        )
    )

    private val customTafsir: Map<Int, Pair<String, String>> = mapOf(
        1 to (
            "Al-Fatihah opens with Bismillah as its first verse according to Shia and classical Makki/Kufi jurisprudence. 'Al-Rahman' denotes universal mercy to all creation, while 'Al-Rahim' reflects special mercy for believers." to
                "Tafsir al-Mizan (Allamah Tabatabai), Vol. 1"
            ),
        2 to (
            "Ayat al-Kursi (2:255) establishes Allah's absolute living sovereignty (al-Hayy al-Qayyum) and clarifies that intercession (Shafa'ah) occurs solely by His permission." to
                "Tafsir al-Mizan, Vol. 2"
            ),
        5 to (
            "Verse 5:3 ('Today I have perfected your religion for you') was revealed at Ghadir Khumm, and Verse 5:55 establishes the Wilayah of Allah, His Messenger, and the believers who give charity while bowing in prayer." to
                "Tafsir al-Mizan, Vol. 5–6; Al-Ghadir"
            ),
        33 to (
            "In 33:33 (Ayat al-Tatheer), the masculine plural pronoun ('ankum / yutahhirakum') confirms inclusion of the Five People of the Cloak (Muhammad, Ali, Fatima, Hasan, Hussain AS) as narrated in Sahih Muslim and Shia sources." to
                "Tafsir al-Mizan, Vol. 16; Tafsir Nemooneh"
            ),
        76 to (
            "Classical commentators including Zamakhshari (al-Kashshaf) and Tabatabai document the revelation of verses 76:5–12 after the household of Ali and Fatima (AS) gave away their iftar meals three nights in a row." to
                "Tafsir al-Mizan, Vol. 20; Majma al-Bayan"
            ),
        97 to (
            "Tafsir al-Mizan notes that Laylatul Qadr continues each year as the night in which divine decrees are sent down to the living Proof of Allah (Imam of the Age)." to
                "Tafsir al-Mizan, Vol. 20"
            ),
        112 to (
            "Al-Samad signifies the Absolute Refuge upon whom all creation depends while He depends on none." to
                "Tafsir al-Mizan, Vol. 20; Kitab al-Tawheed (Shaykh Saduq)"
            )
    )

    val surahs: List<SurahEntity> = rawSurahs.map { s ->
        val intro = customIntros[s.num] ?: Triple(
            "Surah ${s.en} (${s.meaning}) is chapter ${s.num} of the Holy Quran, revealed in ${s.type} with ${s.ayahs} verses spanning Juz ${s.jStart}${if (s.jEnd > s.jStart) "–${s.jEnd}" else ""}.",
            "سورہ ${s.ar} قرآنِ مجید کی سورت نمبر ${s.num} ہے جو ${if (s.type == "Makki") "مکہ مکرمہ" else "مدینہ منورہ"} میں نازل ہوئی اور اس میں ${s.ayahs} آیات ہیں۔",
            "Surah ${s.en} (${s.meaning}) Quran ki ${s.num}ween surah hai jo ${s.type} mein nazil hui aur ismein ${s.ayahs} ayaat hain."
        )
        val tafsir = customTafsir[s.num] ?: (
            "Overview commentary is summarized from classical Shia exegetical tradition; full verse-by-verse verses can be imported via a verified Quran JSON pack." to
                "Tafsir al-Mizan (Allamah Tabatabai) / Tafsir Nemooneh"
            )
        SurahEntity(
            surahNumber = s.num,
            arabicName = s.ar,
            englishName = s.en,
            englishMeaning = s.meaning,
            revelationType = s.type,
            ayahCount = s.ayahs,
            juzStart = s.jStart,
            juzEnd = s.jEnd,
            rukuCount = s.ruku,
            introductionEn = intro.first,
            introductionUr = intro.second,
            introductionRoman = intro.third,
            tafsirSummary = tafsir.first,
            tafsirSource = tafsir.second,
            audioUrl = surahAudio(s.num)
        )
    }

    // Verified exact Quranic Ayahs (Arabic, English Shakir/Qarai, Urdu, Roman Urdu)
    val verifiedAyahs: List<AyahEntity> = listOf(
        // Surah 1: Al-Fatihah (Complete 1:1-7)
        AyahEntity(
            id = "1:1", surahNumber = 1, ayahNumber = 1, paraNumber = 1, rukuNumber = 1,
            arabicText = "بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ",
            translationEn = "In the Name of Allah, the All-beneficent, the All-merciful.",
            translationUr = "شروع اللہ کے نام سے جو بڑا مہربان نہایت رحم والا ہے۔",
            transliterationRoman = "Bismillahir Rahmanir Raheem",
            translationSource = "Ali Quli Qarai / Fateh Muhammad Jalandhri",
            tafsirNote = "Every Surah except At-Tawbah begins with Bismillah; in Shia jurisprudence Bismillah is an integral first verse of Al-Fatihah and every Surah.",
            tafsirSource = "Tafsir al-Mizan, Vol. 1",
            audioUrl = ayahAudio(1, 1)
        ),
        AyahEntity(
            id = "1:2", surahNumber = 1, ayahNumber = 2, paraNumber = 1, rukuNumber = 1,
            arabicText = "الْحَمْدُ لِلَّهِ رَبِّ الْعَالَمِينَ",
            translationEn = "All praise belongs to Allah, Lord of all the worlds,",
            translationUr = "سب تعریفیں اللہ ہی کے لیے ہیں جو تمام جہانوں کا پالنے والا ہے۔",
            transliterationRoman = "Al-hamdu lillahi Rabbil 'aalameen",
            translationSource = "Ali Quli Qarai / Fateh Muhammad Jalandhri",
            tafsirNote = "All true praise returns to the Creator and Sustainer of every realm of existence.",
            tafsirSource = "Tafsir al-Mizan, Vol. 1",
            audioUrl = ayahAudio(1, 2)
        ),
        AyahEntity(
            id = "1:3", surahNumber = 1, ayahNumber = 3, paraNumber = 1, rukuNumber = 1,
            arabicText = "الرَّحْمَٰنِ الرَّحِيمِ",
            translationEn = "the All-beneficent, the All-merciful,",
            translationUr = "بڑا مہربان، نہایت رحم فرمانے والا،",
            transliterationRoman = "Ar-Rahmanir Raheem",
            translationSource = "Ali Quli Qarai / Fateh Muhammad Jalandhri",
            tafsirNote = "Reiterates universal mercy (Rahman) and special enduring mercy for believers (Raheem).",
            tafsirSource = "Tafsir al-Mizan, Vol. 1",
            audioUrl = ayahAudio(1, 3)
        ),
        AyahEntity(
            id = "1:4", surahNumber = 1, ayahNumber = 4, paraNumber = 1, rukuNumber = 1,
            arabicText = "مَالِكِ يَوْمِ الدِّينِ",
            translationEn = "Master of the Day of Retribution.",
            translationUr = "روزِ جزا کا مالک ہے۔",
            transliterationRoman = "Maaliki yawmid-deen",
            translationSource = "Ali Quli Qarai / Fateh Muhammad Jalandhri",
            tafsirNote = "Reminds the servant of accountability on the Day of Judgment where only Divine authority stands.",
            tafsirSource = "Tafsir al-Mizan, Vol. 1",
            audioUrl = ayahAudio(1, 4)
        ),
        AyahEntity(
            id = "1:5", surahNumber = 1, ayahNumber = 5, paraNumber = 1, rukuNumber = 1,
            arabicText = "إِيَّاكَ نَعْبُدُ وَإِيَّاكَ نَسْتَعِينُ",
            translationEn = "You [alone] do we worship, and to You [alone] do we turn for help.",
            translationUr = "ہم تیری ہی عبادت کرتے ہیں اور تجھی سے مدد مانگتے ہیں۔",
            transliterationRoman = "Iyyaka na'budu wa iyyaka nasta'een",
            translationSource = "Ali Quli Qarai / Fateh Muhammad Jalandhri",
            tafsirNote = "Marks the shift from praise in the third person to intimate direct address in worship.",
            tafsirSource = "Tafsir al-Mizan, Vol. 1",
            audioUrl = ayahAudio(1, 5)
        ),
        AyahEntity(
            id = "1:6", surahNumber = 1, ayahNumber = 6, paraNumber = 1, rukuNumber = 1,
            arabicText = "اهْدِنَا الصِّرَاطَ الْمُسْتَقِيمَ",
            translationEn = "Guide us on the straight path,",
            translationUr = "ہمیں سیدھے راستے کی ہدایت عطا فرما،",
            transliterationRoman = "Ihdinas-siratal mustaqeem",
            translationSource = "Ali Quli Qarai / Fateh Muhammad Jalandhri",
            tafsirNote = "A continuous supplication for steadfastness upon truth, knowledge, and moral uprightness.",
            tafsirSource = "Tafsir al-Mizan, Vol. 1",
            audioUrl = ayahAudio(1, 6)
        ),
        AyahEntity(
            id = "1:7", surahNumber = 1, ayahNumber = 7, paraNumber = 1, rukuNumber = 1,
            arabicText = "صِرَاطَ الَّذِينَ أَنْعَمْتَ عَلَيْهِمْ غَيْرِ الْمَغْضُوبِ عَلَيْهِمْ وَلَا الضَّالِّينَ",
            translationEn = "the path of those whom You have blessed — such as have not incurred Your wrath, nor are astray.",
            translationUr = "ان لوگوں کا راستہ جن پر تو نے انعام فرمایا، نہ ان کا جن پر غضب ہوا اور نہ گمراہوں کا۔",
            transliterationRoman = "Siratalladhina an'amta 'alayhim ghayril-maghdubi 'alayhim wa lad-daalleen",
            translationSource = "Ali Quli Qarai / Fateh Muhammad Jalandhri",
            tafsirNote = "Imam Ja'far al-Sadiq (AS) explained 'those blessed' refers to the Prophets, the truthful, the martyrs, and the Ahlul Bayt (AS).",
            tafsirSource = "Tafsir al-Burhan / Tafsir al-Mizan, Vol. 1",
            audioUrl = ayahAudio(1, 7)
        ),

        // Key Verified Verses across the Quran
        AyahEntity(
            id = "2:255", surahNumber = 2, ayahNumber = 255, paraNumber = 3, rukuNumber = 34,
            arabicText = "اللَّهُ لَا إِلَٰهَ إِلَّا هُوَ الْحَيُّ الْقَيُّومُ ۚ لَا تَأْخُذُهُ سِنَةٌ وَلَا نَوْمٌ ۚ لَّهُ مَا فِي السَّمَاوَاتِ وَمَا فِي الْأَرْضِ ۗ مَن ذَا الَّذِي يَشْفَعُ عِندَهُ إِلَّا بِإِذْنِهِ ۚ يَعْلَمُ مَا بَيْنَ أَيْدِيهِمْ وَمَا خَلْفَهُمْ ۖ وَلَا يُحِيطُونَ بِشَيْءٍ مِّنْ عِلْمِهِ إِلَّا بِمَا شَاءَ ۚ وَسِعَ كُرْسِيُّهُ السَّمَاوَاتِ وَالْأَرْضَ ۖ وَلَا يَئُودُهُ حِفْظُهُمَا ۚ وَهُوَ الْعَلِيُّ الْعَظِيمُ",
            translationEn = "Allah—there is no god except Him—is the Living One, the All-sustainer. Neither drowsiness befalls Him nor sleep. To Him belongs whatever is in the heavens and whatever is on the earth. Who is it that may intercede with Him except with His permission? He knows what is before them and what is behind them, and they do not comprehend anything of His knowledge except what He wishes. His seat embraces the heavens and the earth and He is not wearied by their preservation, and He is the All-exalted, the All-supreme.",
            translationUr = "اللہ وہ معبودِ برحق ہے جس کے سوا کوئی عبادت کے لائق نہیں، وہ زندہ اور سب کا تھامنے والا ہے، نہ اسے اونگھ آتی ہے نہ نیند۔ جو کچھ آسمانوں اور زمین میں ہے سب اسی کا ہے۔ کون ہے جو اس کی اجازت کے بغیر اس کے حضور شفاعت کرے؟ وہ جانتا ہے جو ان کے آگے ہے اور جو ان کے پیچھے ہے، اور لوگ اس کے علم میں سے کسی چیز کا احاطہ نہیں کر سکتے مگر جتنا وہ چاہے۔ اس کی کرسی آسمانوں اور زمین پر حاوی ہے اور ان دونوں کی حفاظت اسے تھکاتی نہیں، اور وہ بلند مرتبہ و عظیم ہے۔",
            transliterationRoman = "Allahu la ilaha illa Huwal-Hayyul-Qayyum, la ta'khudhuhu sinatun wa la nawm, lahu ma fis-samawati wa ma fil-ard, man dhalladhi yashfa'u 'indahu illa bi-idhnih, ya'lamu ma bayna aydihim wa ma khalfahum, wa la yuhituna bi-shay'in min 'ilmihi illa bima sha'a, wasi'a kursiyyuhus-samawati wal-ard, wa la ya'uduhu hifzuhuma, wa Huwal-'Aliyyul-'Azim.",
            translationSource = "Ali Quli Qarai",
            tafsirNote = "Ayat al-Kursi — widely recited for spiritual protection, after daily prayers, and before travel or sleep.",
            tafsirSource = "Tafsir al-Mizan, Vol. 2",
            audioUrl = ayahAudio(2, 255)
        ),
        AyahEntity(
            id = "3:61", surahNumber = 3, ayahNumber = 61, paraNumber = 3, rukuNumber = 6,
            arabicText = "فَمَنْ حَاجَّكَ فِيهِ مِن بَعْدِ مَا جَاءَكَ مِنَ الْعِلْمِ فَقُلْ تَعَالَوْا نَدْعُ أَبْنَاءَنَا وَأَبْنَاءَكُمْ وَنِسَاءَنَا وَنِسَاءَكُمْ وَأَنفُسَنَا وَأَنفُسَكُمْ ثُمَّ نَبْتَهِلْ فَنَجْعَل لَّعْنَتَ اللَّهِ عَلَى الْكَاذِبِينَ",
            translationEn = "Should anyone argue with you concerning him, after the knowledge that has come to you, say, 'Come! Let us call our sons and your sons, our women and your women, our souls and your souls, then let us pray earnestly and call down Allah's curse upon the liars.'",
            translationUr = "پس علم آ جانے کے بعد جو شخص آپ سے اس (عیسیٰؑ) کے بارے میں حجت کرے تو کہہ دیجیے کہ آؤ ہم اپنے بیٹوں کو بلائیں اور تم اپنے بیٹوں کو، ہم اپنی عورتوں کو بلائیں اور تم اپنی عورتوں کو، ہم اپنے نفسوں کو بلائیں اور تم اپنے نفسوں کو، پھر ہم سب التجا کریں اور جھوٹوں پر اللہ کی لعنت بھیجیں۔",
            transliterationRoman = "Faman hajjaka fihi min ba'di ma ja'aka minal-'ilmi faqul ta'alaw nad'u abna'ana wa abna'akum wa nisa'ana wa nisa'akum wa anfusana wa anfusakum thumma nabtahil fanaj'al la'natallahi 'alal-kadhibin.",
            translationSource = "Ali Quli Qarai",
            tafsirNote = "Verse of Mubahala (10 AH): The Prophet (SAWW) brought Hasan & Hussain ('our sons'), Fatima ('our women'), and Ali ('our souls').",
            tafsirSource = "Tafsir al-Mizan, Vol. 3; Sahih Muslim",
            audioUrl = ayahAudio(3, 61)
        ),
        AyahEntity(
            id = "5:3", surahNumber = 5, ayahNumber = 3, paraNumber = 6, rukuNumber = 1,
            arabicText = "الْيَوْمَ يَئِسَ الَّذِينَ كَفَرُوا مِن دِينِكُمْ فَلَا تَخْشَوْهُمْ وَاخْشَوْنِ ۚ الْيَوْمَ أَكْمَلْتُ لَكُمْ دِينَكُمْ وَأَتْمَمْتُ عَلَيْكُمْ نِعْمَتِي وَرَضِيتُ لَكُمُ الْإِسْلَامَ دِينًا",
            translationEn = "Today the faithless have despaired of your religion. So do not fear them, but fear Me. Today I have perfected your religion for you, and I have completed My blessing upon you, and I have approved Islam as your religion.",
            translationUr = "آج کافر لوگ تمہارے دین سے مایوس ہو گئے ہیں، پس تم ان سے نہ ڈرو اور مجھ ہی سے ڈرو۔ آج میں نے تمہارے لیے تمہارا دین مکمل کر دیا اور اپنی نعمت تم پر تمام کر دی اور تمہارے لیے اسلام کو بطور دین پسند کر لیا۔",
            transliterationRoman = "Al-yawma ya'isalladhina kafaru min dinikum fala takhshawhum wakhshawn, al-yawma akmaltu lakum dinakum wa atmamtu 'alaykum ni'mati wa raditu lakumul-Islama dina.",
            translationSource = "Ali Quli Qarai (excerpt of 5:3)",
            tafsirNote = "Revealed after the declaration of Imam Ali's (AS) Wilayah at Ghadir Khumm on 18 Dhul Hijjah 10 AH.",
            tafsirSource = "Tafsir al-Mizan, Vol. 5; Tarikh al-Khatib",
            audioUrl = ayahAudio(5, 3)
        ),
        AyahEntity(
            id = "5:55", surahNumber = 5, ayahNumber = 55, paraNumber = 6, rukuNumber = 8,
            arabicText = "إِنَّمَا وَلِيُّكُمُ اللَّهُ وَرَسُولُهُ وَالَّذِينَ آمَنُوا الَّذِينَ يُقِيمُونَ الصَّلَاةَ وَيُؤْتُونَ الزَّكَاةَ وَهُمْ رَاكِعُونَ",
            translationEn = "Your guardian is only Allah, His Apostle, and the faithful who maintain the prayer and give the zakat while bowing down.",
            translationUr = "تمہارا ولی تو صرف اللہ ہے اور اس کا رسول اور وہ ایمان والے جو نماز قائم کرتے ہیں اور رکوع کی حالت میں زکوٰۃ دیتے ہیں۔",
            transliterationRoman = "Innama waliyyukumullahu wa Rasuluhu walladhina amanu-lladhina yuqimunas-salata wa yu'tunaz-zakata wa hum raki'un.",
            translationSource = "Ali Quli Qarai",
            tafsirNote = "Ayat al-Wilayah — revealed when Imam Ali (AS) gave his ring to a beggar while bowing in Ruku inside Masjid al-Nabawi.",
            tafsirSource = "Tafsir al-Mizan, Vol. 6; Tafsir al-Tha'labi",
            audioUrl = ayahAudio(5, 55)
        ),
        AyahEntity(
            id = "33:33", surahNumber = 33, ayahNumber = 33, paraNumber = 22, rukuNumber = 4,
            arabicText = "إِنَّمَا يُرِيدُ اللَّهُ لِيُذْهِبَ عَنكُمُ الرِّجْسَ أَهْلَ الْبَيْتِ وَيُطَهِّرَكُمْ تَطْهِيرًا",
            translationEn = "Indeed Allah desires to repel all impurity from you, O People of the Household, and purify you with a thorough purification.",
            translationUr = "اے اہلِ بیتؑ! اللہ بس یہی چاہتا ہے کہ تم سے ہر طرح کی ناپاکی دور رکھے اور تمہیں ایسا پاک کرے جیسا پاک کرنے کا حق ہے۔",
            transliterationRoman = "Innama yuridullahu liyudh-hiba 'ankumur-rijsa Ahlal-Bayti wa yutahhirakum tathira.",
            translationSource = "Ali Quli Qarai (Ayat al-Tatheer)",
            tafsirNote = "Ayat al-Tatheer — revealed under the cloak (Hadith al-Kisa) for Muhammad, Ali, Fatima, Hasan, and Hussain (AS).",
            tafsirSource = "Tafsir al-Mizan, Vol. 16",
            audioUrl = ayahAudio(33, 33)
        ),
        AyahEntity(
            id = "36:1", surahNumber = 36, ayahNumber = 1, paraNumber = 22, rukuNumber = 1,
            arabicText = "يس",
            translationEn = "Ya, Sin.",
            translationUr = "یٰسین۔",
            transliterationRoman = "Ya-Seen",
            translationSource = "Ali Quli Qarai",
            tafsirNote = "One of the Huruf al-Muqatta'at; also a title of the Holy Prophet (SAWW).",
            tafsirSource = "Tafsir Nemooneh, Vol. 18",
            audioUrl = ayahAudio(36, 1)
        ),
        AyahEntity(
            id = "36:2", surahNumber = 36, ayahNumber = 2, paraNumber = 22, rukuNumber = 1,
            arabicText = "وَالْقُرْآنِ الْحَكِيمِ",
            translationEn = "By the Wise Quran,",
            translationUr = "حکمت والے قرآن کی قسم،",
            transliterationRoman = "Wal-Qur'anil-Hakeem",
            translationSource = "Ali Quli Qarai",
            tafsirNote = "Allah swears by the Quran's unshakable wisdom and coherence.",
            tafsirSource = "Tafsir al-Mizan, Vol. 17",
            audioUrl = ayahAudio(36, 2)
        ),
        AyahEntity(
            id = "36:3", surahNumber = 36, ayahNumber = 3, paraNumber = 22, rukuNumber = 1,
            arabicText = "إِنَّكَ لَمِنَ الْمُرْسَلِينَ",
            translationEn = "you are indeed one of the apostles,",
            translationUr = "بے شک آپ رسولوں میں سے ہیں،",
            transliterationRoman = "Innaka laminal-mursaleen",
            translationSource = "Ali Quli Qarai",
            tafsirNote = "Direct Divine affirmation of Prophet Muhammad's (SAWW) messengership.",
            tafsirSource = "Tafsir al-Mizan, Vol. 17",
            audioUrl = ayahAudio(36, 3)
        ),
        AyahEntity(
            id = "36:4", surahNumber = 36, ayahNumber = 4, paraNumber = 22, rukuNumber = 1,
            arabicText = "عَلَىٰ صِرَاطٍ مُّسْتَقِيمٍ",
            translationEn = "on a straight path.",
            translationUr = "سیدھے راستے پر قائم ہیں۔",
            transliterationRoman = "'Ala siratim-mustaqeem",
            translationSource = "Ali Quli Qarai",
            tafsirNote = "Prophethood rests upon balanced, unwavering guidance.",
            tafsirSource = "Tafsir al-Mizan, Vol. 17",
            audioUrl = ayahAudio(36, 4)
        ),
        AyahEntity(
            id = "42:23", surahNumber = 42, ayahNumber = 23, paraNumber = 25, rukuNumber = 3,
            arabicText = "قُل لَّا أَسْأَلُكُمْ عَلَيْهِ أَجْرًا إِلَّا الْمَوَدَّةَ فِي الْقُرْبَىٰ",
            translationEn = "Say, 'I do not ask you any reward for it except the love of [my] relatives.'",
            translationUr = "کہہ دیجیے کہ میں تم سے اس (تبلیغِ رسالت) پر کوئی اجرت نہیں مانگتا سوائے میرے قرابت داروں (اہلِ بیتؑ) کی محبت کے۔",
            transliterationRoman = "Qul la as'alukum 'alayhi ajran illal-mawaddata fil-qurba.",
            translationSource = "Ali Quli Qarai (Ayat al-Mawaddah)",
            tafsirNote = "Ayat al-Mawaddah — classical Shia and Sunni exegetes narrate the Prophet (SAWW) identified al-Qurba as Ali, Fatima, Hasan, and Hussain (AS).",
            tafsirSource = "Tafsir al-Mizan, Vol. 18; Musnad Ahmad",
            audioUrl = ayahAudio(42, 23)
        ),
        AyahEntity(
            id = "55:1", surahNumber = 55, ayahNumber = 1, paraNumber = 27, rukuNumber = 1,
            arabicText = "الرَّحْمَٰنُ",
            translationEn = "The All-beneficent",
            translationUr = "بڑا مہربان (اللہ)،",
            transliterationRoman = "Ar-Rahman",
            translationSource = "Ali Quli Qarai",
            tafsirNote = "Opens with the attribute of all-encompassing mercy.",
            tafsirSource = "Tafsir al-Mizan, Vol. 19",
            audioUrl = ayahAudio(55, 1)
        ),
        AyahEntity(
            id = "55:2", surahNumber = 55, ayahNumber = 2, paraNumber = 27, rukuNumber = 1,
            arabicText = "عَلَّمَ الْقُرْآنَ",
            translationEn = "has taught the Quran,",
            translationUr = "اسی نے قرآن سکھایا،",
            transliterationRoman = "'Allamal-Qur'an",
            translationSource = "Ali Quli Qarai",
            tafsirNote = "Teaching revelation is placed even before mentioning human creation as the highest mercy.",
            tafsirSource = "Tafsir al-Mizan, Vol. 19",
            audioUrl = ayahAudio(55, 2)
        ),
        AyahEntity(
            id = "55:3", surahNumber = 55, ayahNumber = 3, paraNumber = 27, rukuNumber = 1,
            arabicText = "خَلَقَ الْإِنسَانَ",
            translationEn = "created man,",
            translationUr = "انسان کو پیدا کیا،",
            transliterationRoman = "Khalaqal-insan",
            translationSource = "Ali Quli Qarai",
            tafsirNote = "Human creation designed for reflection and gratitude.",
            tafsirSource = "Tafsir al-Mizan, Vol. 19",
            audioUrl = ayahAudio(55, 3)
        ),
        AyahEntity(
            id = "55:4", surahNumber = 55, ayahNumber = 4, paraNumber = 27, rukuNumber = 1,
            arabicText = "عَلَّمَهُ الْبَيَانَ",
            translationEn = "[and] taught him articulate speech.",
            translationUr = "اسے بولنا (بیان کرنا) سکھایا۔",
            transliterationRoman = "'Allamahul-bayan",
            translationSource = "Ali Quli Qarai",
            tafsirNote = "Articulate speech and rational expression distinguish humanity.",
            tafsirSource = "Tafsir al-Mizan, Vol. 19",
            audioUrl = ayahAudio(55, 4)
        ),

        // Surah 97: Al-Qadr (Complete 97:1-5)
        AyahEntity(
            id = "97:1", surahNumber = 97, ayahNumber = 1, paraNumber = 30, rukuNumber = 1,
            arabicText = "إِنَّا أَنزَلْنَاهُ فِي لَيْلَةِ الْقَدْرِ",
            translationEn = "Indeed We sent it down on the Night of Ordainment.",
            translationUr = "بے شک ہم نے اس (قرآن) کو شبِ قدر میں نازل کیا۔",
            transliterationRoman = "Inna anzalnahu fi laylatil-qadr",
            translationSource = "Ali Quli Qarai",
            tafsirNote = "Refers to the descent of the Quran on the sacred Night of Power.",
            tafsirSource = "Tafsir al-Mizan, Vol. 20",
            audioUrl = ayahAudio(97, 1)
        ),
        AyahEntity(
            id = "97:2", surahNumber = 97, ayahNumber = 2, paraNumber = 30, rukuNumber = 1,
            arabicText = "وَمَا أَدْرَاكَ مَا لَيْلَةُ الْقَدْرِ",
            translationEn = "What will show you what is the Night of Ordainment?",
            translationUr = "اور آپ کو کیا معلوم کہ شبِ قدر کیا ہے؟",
            transliterationRoman = "Wa ma adraka ma laylatul-qadr",
            translationSource = "Ali Quli Qarai",
            tafsirNote = "Rhetorical emphasis highlighting its immense spiritual station.",
            tafsirSource = "Tafsir al-Mizan, Vol. 20",
            audioUrl = ayahAudio(97, 2)
        ),
        AyahEntity(
            id = "97:3", surahNumber = 97, ayahNumber = 3, paraNumber = 30, rukuNumber = 1,
            arabicText = "لَيْلَةُ الْقَدْرِ خَيْرٌ مِّنْ أَلْفِ شَهْرٍ",
            translationEn = "The Night of Ordainment is better than a thousand months.",
            translationUr = "شبِ قدر ہزار مہینوں سے بہتر ہے۔",
            transliterationRoman = "Laylatul-qadri khayrum-min alfi shahr",
            translationSource = "Ali Quli Qarai",
            tafsirNote = "Worship and devotion during this single night exceed eighty-three years of ordinary worship.",
            tafsirSource = "Tafsir al-Mizan, Vol. 20",
            audioUrl = ayahAudio(97, 3)
        ),
        AyahEntity(
            id = "97:4", surahNumber = 97, ayahNumber = 4, paraNumber = 30, rukuNumber = 1,
            arabicText = "تَنَزَّلُ الْمَلَائِكَةُ وَالرُّوحُ فِيهَا بِإِذْنِ رَبِّهِم مِّن كُلِّ أَمْرٍ",
            translationEn = "In it the angels and the Spirit descend, by the leave of their Lord, with every command.",
            translationUr = "اس رات فرشتے اور روح اپنے رب کے حکم سے ہر امر (کی تدبیر) لے کر اترتے ہیں۔",
            transliterationRoman = "Tanazzalul-mala'ikatu war-ruhu fiha bi-idhni rabbihim min kulli amr",
            translationSource = "Ali Quli Qarai",
            tafsirNote = "Imam al-Baqir (AS) & Imam al-Sadiq (AS) taught that the angels descend to the Imam of the Age with the decrees of the coming year.",
            tafsirSource = "Al-Kafi; Tafsir al-Mizan, Vol. 20",
            audioUrl = ayahAudio(97, 4)
        ),
        AyahEntity(
            id = "97:5", surahNumber = 97, ayahNumber = 5, paraNumber = 30, rukuNumber = 1,
            arabicText = "سَلَامٌ هِيَ حَتَّىٰ مَطْلَعِ الْفَجْرِ",
            translationEn = "It is peaceful until the rising of the dawn.",
            translationUr = "یہ (رات) طلوعِ فجر تک سراپا سلامتی ہے۔",
            transliterationRoman = "Salamun hiya hatta matla'il-fajr",
            translationSource = "Ali Quli Qarai",
            tafsirNote = "A night of unbroken spiritual tranquility from sunset until Fajr.",
            tafsirSource = "Tafsir al-Mizan, Vol. 20",
            audioUrl = ayahAudio(97, 5)
        ),

        // Surah 103: Al-Asr (Complete 103:1-3)
        AyahEntity(
            id = "103:1", surahNumber = 103, ayahNumber = 1, paraNumber = 30, rukuNumber = 1,
            arabicText = "وَالْعَصْرِ",
            translationEn = "By Time!",
            translationUr = "زمانے کی قسم،",
            transliterationRoman = "Wal-'asr",
            translationSource = "Ali Quli Qarai",
            tafsirNote = "Oath by time and historical epochs.",
            tafsirSource = "Tafsir Nemooneh, Vol. 27",
            audioUrl = ayahAudio(103, 1)
        ),
        AyahEntity(
            id = "103:2", surahNumber = 103, ayahNumber = 2, paraNumber = 30, rukuNumber = 1,
            arabicText = "إِنَّ الْإِنسَانَ لَفِي خُسْرٍ",
            translationEn = "Indeed man is in loss,",
            translationUr = "بے شک انسان گھاٹے میں ہے،",
            transliterationRoman = "Innal-insana lafi khusr",
            translationSource = "Ali Quli Qarai",
            tafsirNote = "Humanity squanders fleeting life unless anchored in faith and action.",
            tafsirSource = "Tafsir Nemooneh, Vol. 27",
            audioUrl = ayahAudio(103, 2)
        ),
        AyahEntity(
            id = "103:3", surahNumber = 103, ayahNumber = 3, paraNumber = 30, rukuNumber = 1,
            arabicText = "إِلَّا الَّذِينَ آمَنُوا وَعَمِلُوا الصَّالِحَاتِ وَتَوَاصَوْا بِالْحَقِّ وَتَوَاصَوْا بِالصَّبْرِ",
            translationEn = "except those who have faith and do righteous deeds, and enjoin one another to follow the truth, and enjoin one another to patience.",
            translationUr = "سوائے ان لوگوں کے جو ایمان لائے اور نیک عمل کرتے رہے اور آپس میں حق کی تلقین اور صبر کی وصیت کرتے رہے۔",
            transliterationRoman = "Illalladhina amanu wa 'amilus-salihati wa tawasaw bil-haqqi wa tawasaw bis-sabr",
            translationSource = "Ali Quli Qarai",
            tafsirNote = "Four pillars of salvation: faith, righteous deeds, mutual counsel to truth, and steadfast patience.",
            tafsirSource = "Tafsir Nemooneh, Vol. 27",
            audioUrl = ayahAudio(103, 3)
        ),

        // Surah 108: Al-Kawthar (Complete 108:1-3)
        AyahEntity(
            id = "108:1", surahNumber = 108, ayahNumber = 1, paraNumber = 30, rukuNumber = 1,
            arabicText = "إِنَّا أَعْطَيْنَاكَ الْكَوْثَرَ",
            translationEn = "Indeed We have given you abundance.",
            translationUr = "بے شک ہم نے آپ کو کوثر (خیرِ کثیر) عطا فرمایا۔",
            transliterationRoman = "Inna a'taynakal-kawthar",
            translationSource = "Ali Quli Qarai",
            tafsirNote = "Al-Kawthar signifies abundant goodness, the Pond of Kawthar, and the blessed progeny of the Prophet (SAWW) through Lady Fatima (SA).",
            tafsirSource = "Tafsir al-Mizan, Vol. 20",
            audioUrl = ayahAudio(108, 1)
        ),
        AyahEntity(
            id = "108:2", surahNumber = 108, ayahNumber = 2, paraNumber = 30, rukuNumber = 1,
            arabicText = "فَصَلِّ لِرَبِّكَ وَانْحَرْ",
            translationEn = "So pray to your Lord, and sacrifice [the sacrificial camel].",
            translationUr = "پس اپنے رب کے لیے نماز پڑھیے اور قربانی دیجیے۔",
            transliterationRoman = "Fasalli li-rabbika wanhar",
            translationSource = "Ali Quli Qarai",
            tafsirNote = "Gratitude is expressed through prayer and selfless sacrifice.",
            tafsirSource = "Tafsir al-Mizan, Vol. 20",
            audioUrl = ayahAudio(108, 2)
        ),
        AyahEntity(
            id = "108:3", surahNumber = 108, ayahNumber = 3, paraNumber = 30, rukuNumber = 1,
            arabicText = "إِنَّ شَانِئَكَ هُوَ الْأَبْتَرُ",
            translationEn = "Indeed it is your enemy who is without posterity.",
            translationUr = "بے شک آپ کا دشمن ہی بے نام و نشان (ابتر) ہے۔",
            transliterationRoman = "Inna shani'aka huwal-abtar",
            translationSource = "Ali Quli Qarai",
            tafsirNote = "Revealed in response to taunts after the passing of the Prophet's sons, affirming his spiritual and physical legacy endures forever.",
            tafsirSource = "Tafsir al-Mizan, Vol. 20",
            audioUrl = ayahAudio(108, 3)
        ),

        // Surah 112: Al-Ikhlas (Complete 112:1-4)
        AyahEntity(
            id = "112:1", surahNumber = 112, ayahNumber = 1, paraNumber = 30, rukuNumber = 1,
            arabicText = "قُلْ هُوَ اللَّهُ أَحَدٌ",
            translationEn = "Say, 'He is Allah, the One.",
            translationUr = "کہہ دیجیے کہ وہ اللہ یکتا ہے۔",
            transliterationRoman = "Qul Huwallahu Ahad",
            translationSource = "Ali Quli Qarai",
            tafsirNote = "Allah's Oneness is indivisible and unique.",
            tafsirSource = "Tafsir al-Mizan, Vol. 20",
            audioUrl = ayahAudio(112, 1)
        ),
        AyahEntity(
            id = "112:2", surahNumber = 112, ayahNumber = 2, paraNumber = 30, rukuNumber = 1,
            arabicText = "اللَّهُ الصَّمَدُ",
            translationEn = "Allah is the All-embracing.",
            translationUr = "اللہ بے نیاز ہے۔",
            transliterationRoman = "Allahus-Samad",
            translationSource = "Ali Quli Qarai",
            tafsirNote = "All creation turns to Him in need while He is entirely self-sufficient.",
            tafsirSource = "Tafsir al-Mizan, Vol. 20",
            audioUrl = ayahAudio(112, 2)
        ),
        AyahEntity(
            id = "112:3", surahNumber = 112, ayahNumber = 3, paraNumber = 30, rukuNumber = 1,
            arabicText = "لَمْ يَلِدْ وَلَمْ يُولَدْ",
            translationEn = "He neither begat, nor was begotten,",
            translationUr = "نہ اس نے کسی کو جنا اور نہ وہ کسی سے جنا گیا،",
            transliterationRoman = "Lam yalid wa lam yulad",
            translationSource = "Ali Quli Qarai",
            tafsirNote = "Negates physical lineage, division, or temporal origin.",
            tafsirSource = "Tafsir al-Mizan, Vol. 20",
            audioUrl = ayahAudio(112, 3)
        ),
        AyahEntity(
            id = "112:4", surahNumber = 112, ayahNumber = 4, paraNumber = 30, rukuNumber = 1,
            arabicText = "وَلَمْ يَكُن لَّهُ كُفُوًا أَحَدٌ",
            translationEn = "nor has He any equal.'",
            translationUr = "اور کوئی اس کا ہمسر نہیں ہے۔",
            transliterationRoman = "Wa lam yakullahu kufuwan ahad",
            translationSource = "Ali Quli Qarai",
            tafsirNote = "Establishes absolute transcendence beyond any likeness.",
            tafsirSource = "Tafsir al-Mizan, Vol. 20",
            audioUrl = ayahAudio(112, 4)
        ),

        // Surah 113: Al-Falaq (Complete 113:1-5)
        AyahEntity(
            id = "113:1", surahNumber = 113, ayahNumber = 1, paraNumber = 30, rukuNumber = 1,
            arabicText = "قُلْ أَعُوذُ بِرَبِّ الْفَلَقِ",
            translationEn = "Say, 'I seek the protection of the Lord of the daybreak",
            translationUr = "کہہ دیجیے کہ میں صبح کے رب کی پناہ مانگتا ہوں،",
            transliterationRoman = "Qul a'udhu bi-rabbil-falaq",
            translationSource = "Ali Quli Qarai",
            tafsirNote = "Seeking refuge with the Creator who splits darkness with dawn.",
            tafsirSource = "Tafsir Nemooneh, Vol. 27",
            audioUrl = ayahAudio(113, 1)
        ),
        AyahEntity(
            id = "113:2", surahNumber = 113, ayahNumber = 2, paraNumber = 30, rukuNumber = 1,
            arabicText = "مِن شَرِّ مَا خَلَقَ",
            translationEn = "from the evil of what He has created,",
            translationUr = "ہر اس چیز کے شر سے جو اس نے پیدا کی،",
            transliterationRoman = "Min sharri ma khalaq",
            translationSource = "Ali Quli Qarai",
            tafsirNote = "Protection from harm arising from created beings.",
            tafsirSource = "Tafsir Nemooneh, Vol. 27",
            audioUrl = ayahAudio(113, 2)
        ),
        AyahEntity(
            id = "113:3", surahNumber = 113, ayahNumber = 3, paraNumber = 30, rukuNumber = 1,
            arabicText = "وَمِن شَرِّ غَاسِقٍ إِذَا وَقَبَ",
            translationEn = "and from the evil of the dark night when it settles,",
            translationUr = "اور اندھیری رات کے شر سے جب وہ چھا جائے،",
            transliterationRoman = "Wa min sharri ghasiqin idha waqab",
            translationSource = "Ali Quli Qarai",
            tafsirNote = "Protection from hidden dangers of the night.",
            tafsirSource = "Tafsir Nemooneh, Vol. 27",
            audioUrl = ayahAudio(113, 3)
        ),
        AyahEntity(
            id = "113:4", surahNumber = 113, ayahNumber = 4, paraNumber = 30, rukuNumber = 1,
            arabicText = "وَمِن شَرِّ النَّفَّاثَاتِ فِي الْعُقَدِ",
            translationEn = "and from the evil of the witches, blowing on knots,",
            translationUr = "اور گرہوں میں پھونکنے والیوں کے شر سے،",
            transliterationRoman = "Wa min sharrin-naffathati fil-'uqad",
            translationSource = "Ali Quli Qarai",
            tafsirNote = "Protection from malice, sorcery, and divisive whisperers.",
            tafsirSource = "Tafsir Nemooneh, Vol. 27",
            audioUrl = ayahAudio(113, 4)
        ),
        AyahEntity(
            id = "113:5", surahNumber = 113, ayahNumber = 5, paraNumber = 30, rukuNumber = 1,
            arabicText = "وَمِن شَرِّ حَاسِدٍ إِذَا حَسَدَ",
            translationEn = "and from the evil of the envious one when he envies.'",
            translationUr = "اور حسد کرنے والے کے شر سے جب وہ حسد کرے۔",
            transliterationRoman = "Wa min sharri hasidin idha hasad",
            translationSource = "Ali Quli Qarai",
            tafsirNote = "Protection from active envy and ill intent.",
            tafsirSource = "Tafsir Nemooneh, Vol. 27",
            audioUrl = ayahAudio(113, 5)
        ),

        // Surah 114: An-Nas (Complete 114:1-6)
        AyahEntity(
            id = "114:1", surahNumber = 114, ayahNumber = 1, paraNumber = 30, rukuNumber = 1,
            arabicText = "قُلْ أَعُوذُ بِرَبِّ النَّاسِ",
            translationEn = "Say, 'I seek the protection of the Lord of humans,",
            translationUr = "کہہ دیجیے کہ میں تمام انسانوں کے رب کی پناہ مانگتا ہوں،",
            transliterationRoman = "Qul a'udhu bi-rabbin-nas",
            translationSource = "Ali Quli Qarai",
            tafsirNote = "Refuge in Allah's nurturing Lordship over mankind.",
            tafsirSource = "Tafsir Nemooneh, Vol. 27",
            audioUrl = ayahAudio(114, 1)
        ),
        AyahEntity(
            id = "114:2", surahNumber = 114, ayahNumber = 2, paraNumber = 30, rukuNumber = 1,
            arabicText = "مَلِكِ النَّاسِ",
            translationEn = "Sovereign of humans,",
            translationUr = "انسانوں کے بادشاہ،",
            transliterationRoman = "Malikin-nas",
            translationSource = "Ali Quli Qarai",
            tafsirNote = "True Sovereignty belongs solely to Allah.",
            tafsirSource = "Tafsir Nemooneh, Vol. 27",
            audioUrl = ayahAudio(114, 2)
        ),
        AyahEntity(
            id = "114:3", surahNumber = 114, ayahNumber = 3, paraNumber = 30, rukuNumber = 1,
            arabicText = "إِلَٰهِ النَّاسِ",
            translationEn = "God of humans,",
            translationUr = "انسانوں کے معبود،",
            transliterationRoman = "Ilahin-nas",
            translationSource = "Ali Quli Qarai",
            tafsirNote = "Sole object of worship and devotion.",
            tafsirSource = "Tafsir Nemooneh, Vol. 27",
            audioUrl = ayahAudio(114, 3)
        ),
        AyahEntity(
            id = "114:4", surahNumber = 114, ayahNumber = 4, paraNumber = 30, rukuNumber = 1,
            arabicText = "مِن شَرِّ الْوَسْوَاسِ الْخَنَّاسِ",
            translationEn = "from the evil of the sneaky tempter",
            translationUr = "وسوسہ ڈالنے والے کے شر سے جو (اللہ کے ذکر پر) پیچھے ہٹ جاتا ہے،",
            transliterationRoman = "Min sharril-waswasil-khannas",
            translationSource = "Ali Quli Qarai",
            tafsirNote = "Al-Khannas retreats when the believer remembers Allah.",
            tafsirSource = "Tafsir Nemooneh, Vol. 27",
            audioUrl = ayahAudio(114, 4)
        ),
        AyahEntity(
            id = "114:5", surahNumber = 114, ayahNumber = 5, paraNumber = 30, rukuNumber = 1,
            arabicText = "الَّذِي يُوَسْوِسُ فِي صُدُورِ النَّاسِ",
            translationEn = "who puts temptations into the breasts of humans,",
            translationUr = "جو لوگوں کے دلوں میں وسوسے ڈالتا ہے،",
            transliterationRoman = "Alladhi yuwaswisu fi sudurin-nas",
            translationSource = "Ali Quli Qarai",
            tafsirNote = "Inner whisperings are countered by mindfulness and Dhikr.",
            tafsirSource = "Tafsir Nemooneh, Vol. 27",
            audioUrl = ayahAudio(114, 5)
        ),
        AyahEntity(
            id = "114:6", surahNumber = 114, ayahNumber = 6, paraNumber = 30, rukuNumber = 1,
            arabicText = "مِنَ الْجِنَّةِ وَالنَّاسِ",
            translationEn = "from among the jinn and humans.'",
            translationUr = "خواہ وہ جنوں میں سے ہو یا انسانوں میں سے۔",
            transliterationRoman = "Minal-jinnati wan-nas",
            translationSource = "Ali Quli Qarai",
            tafsirNote = "Concludes the Quran by reminding believers to seek refuge from both unseen and human misguidance.",
            tafsirSource = "Tafsir Nemooneh, Vol. 27",
            audioUrl = ayahAudio(114, 6)
        )
    )
}
