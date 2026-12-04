package com.example.core.calendar

import java.util.Calendar
import java.util.TimeZone
import kotlin.math.floor

data class HijriDate(
    val year: Int,
    val month: Int, // 1..12
    val day: Int    // 1..30
) {
    val monthNameEn: String get() = MONTH_NAMES_EN.getOrElse(month - 1) { "" }
    val monthNameAr: String get() = MONTH_NAMES_AR.getOrElse(month - 1) { "" }

    fun formattedEn(): String = "$day $monthNameEn $year AH"
    fun formattedAr(): String = "$day $monthNameAr $year هـ"

    companion object {
        val MONTH_NAMES_EN = listOf(
            "Muharram", "Safar", "Rabi al-Awwal", "Rabi al-Thani",
            "Jumada al-Ula", "Jumada al-Thani", "Rajab", "Sha'ban",
            "Ramadan", "Shawwal", "Dhu al-Qi'dah", "Dhu al-Hijjah"
        )
        val MONTH_NAMES_AR = listOf(
            "محرم", "صفر", "ربيع الأول", "ربيع الآخر",
            "جمادى الأولى", "جمادى الآخرة", "رجب", "شعبان",
            "رمضان", "شوال", "ذو القعدة", "ذو الحجة"
        )
    }
}

enum class OccasionCategory(val labelEn: String) {
    WILADAT("Wiladat"),
    SHAHADAT("Shahadat"),
    EID("Eid & Joy"),
    COMMEMORATION("Commemoration")
}

data class IslamicOccasion(
    val key: String,
    val month: Int,
    val day: Int,
    val titleEn: String,
    val titleUr: String,
    val titleRoman: String,
    val category: OccasionCategory,
    val descriptionEn: String,
    val descriptionUr: String,
    val amaalSuggestion: String
)

object HijriCalendarEngine {

    /**
     * Converts a Gregorian Calendar date (with optional moon-sighting day adjustment in -2..2)
     * into an astronomical tabular Hijri date using the standard Kuwaiti / Civil Islamic JDN algorithm.
     */
    fun gregorianToHijri(
        gregorianYear: Int,
        gregorianMonth1Based: Int,
        gregorianDay: Int,
        adjustmentDays: Int = 0
    ): HijriDate {
        val cal = Calendar.getInstance(TimeZone.getDefault()).apply {
            set(gregorianYear, gregorianMonth1Based - 1, gregorianDay, 12, 0, 0)
            add(Calendar.DAY_OF_MONTH, adjustmentDays)
        }
        val y = cal.get(Calendar.YEAR)
        val m = cal.get(Calendar.MONTH) + 1
        val d = cal.get(Calendar.DAY_OF_MONTH)

        val jd = gregorianToJulianDay(y, m, d)
        return julianDayToHijri(jd)
    }

    fun todayHijri(adjustmentDays: Int = 0): HijriDate {
        val cal = Calendar.getInstance(TimeZone.getDefault())
        return gregorianToHijri(
            cal.get(Calendar.YEAR),
            cal.get(Calendar.MONTH) + 1,
            cal.get(Calendar.DAY_OF_MONTH),
            adjustmentDays
        )
    }

    fun hijriMonthLength(year: Int, month: Int): Int {
        // Odd months have 30 days, even months have 29 days, 12th month has 30 in leap years
        return if (month % 2 == 1 || (month == 12 && isHijriLeapYear(year))) 30 else 29
    }

    fun isHijriLeapYear(year: Int): Boolean {
        return ((11 * year + 14) % 30) < 11
    }

    fun hijriToGregorianString(hijriYear: Int, hijriMonth: Int, hijriDay: Int, adjustmentDays: Int = 0): String {
        val jd = hijriToJulianDay(hijriYear, hijriMonth, hijriDay) - adjustmentDays
        val (gy, gm, gd) = julianDayToGregorian(jd)
        val monthShort = listOf("Jan", "Feb", "Mar", "Apr", "May", "Jun", "Jul", "Aug", "Sep", "Oct", "Nov", "Dec")
        return "$gd ${monthShort.getOrElse(gm - 1) { "" }} $gy"
    }

    fun hijriWeekdayOffset(hijriYear: Int, hijriMonth: Int, adjustmentDays: Int = 0): Int {
        val jd = hijriToJulianDay(hijriYear, hijriMonth, 1) - adjustmentDays
        // JDN 0 is Monday; ((jd + 1) % 7) gives 0=Sun, 1=Mon, ..., 6=Sat
        return ((jd + 1) % 7 + 7) % 7
    }

    private fun gregorianToJulianDay(year: Int, month: Int, day: Int): Int {
        val a = (14 - month) / 12
        val y = year + 4800 - a
        val m = month + 12 * a - 3
        return day + (153 * m + 2) / 5 + 365 * y + y / 4 - y / 100 + y / 400 - 32045
    }

    private fun julianDayToGregorian(jd: Int): Triple<Int, Int, Int> {
        val a = jd + 32044
        val b = (4 * a + 3) / 146097
        val c = a - (146097 * b) / 4
        val d = (4 * c + 3) / 1461
        val e = c - (1461 * d) / 4
        val m = (5 * e + 2) / 153
        val day = e - (153 * m + 2) / 5 + 1
        val month = m + 3 - 12 * (m / 10)
        val year = 100 * b + d - 4800 + (m / 10)
        return Triple(year, month, day)
    }

    private fun julianDayToHijri(jd: Int): HijriDate {
        val l = jd - 1948440 + 10632
        val n = floor((l - 1) / 10631.0).toInt()
        val l2 = l - 10631 * n + 354
        val j = (floor((10985 - l2) / 5316.0).toInt()) * (floor((50 * l2) / 17719.0).toInt()) +
            (floor(l2 / 5670.0).toInt()) * (floor((43 * l2) / 15238.0).toInt())
        val l3 = l2 - (floor((30 - j) / 15.0).toInt()) * (floor((17719 * j) / 50.0).toInt()) -
            (floor(j / 16.0).toInt()) * (floor((15238 * j) / 43.0).toInt()) + 29
        val month = floor((24 * l3) / 709.0).toInt()
        val day = l3 - floor((709 * month) / 24.0).toInt()
        val year = 30 * n + j - 30
        return HijriDate(year = year, month = month.coerceIn(1, 12), day = day.coerceIn(1, 30))
    }

    private fun hijriToJulianDay(year: Int, month: Int, day: Int): Int {
        return day +
            floor(29.5 * (month - 1) + 0.99).toInt() +
            (year - 1) * 354 +
            floor((3 + 11 * year) / 30.0).toInt() +
            1948440 - 385
    }

    val SHIA_OCCASIONS: List<IslamicOccasion> = listOf(
        IslamicOccasion(
            key = "muharram_1", month = 1, day = 1,
            titleEn = "Islamic New Year & Start of Muharram",
            titleUr = "نیا اسلامی سال اور ماہِ محرم کا آغاز",
            titleRoman = "Naya Islami Saal aur Muharram ka Aghaz",
            category = OccasionCategory.COMMEMORATION,
            descriptionEn = "Beginning of the sacred month of Muharram al-Haram commemorating the stand of Imam Hussain (AS) at Karbala.",
            descriptionUr = "ماہِ محرم الحرام کا آغاز، امام حسینؑ کی قربانی کی یاد۔",
            amaalSuggestion = "Recite Ziyarat Ashura and fast on the first day if able."
        ),
        IslamicOccasion(
            key = "muharram_9", month = 1, day = 9,
            titleEn = "Tasu'a (9th Muharram)",
            titleUr = "تاسوعائے حسینیؑ",
            titleRoman = "Tasua-e-Hussaini (AS)",
            category = OccasionCategory.SHAHADAT,
            descriptionEn = "Eve of Ashura, honoring the loyalty of Hazrat Abbas ibn Ali (AS) and the companions at Karbala.",
            descriptionUr = "شبِ عاشور اور حضرت عباس علمدارؑ کی وفا کی یاد۔",
            amaalSuggestion = "Night of Ashura vigil prayers and Ziyarat of Imam Hussain (AS)."
        ),
        IslamicOccasion(
            key = "muharram_10", month = 1, day = 10,
            titleEn = "Day of Ashura — Martyrdom of Imam Hussain (AS)",
            titleUr = "یومِ عاشورہ — شہادتِ امام حسینؑ",
            titleRoman = "Yaum-e-Ashura — Shahadat Imam Hussain (AS)",
            category = OccasionCategory.SHAHADAT,
            descriptionEn = "Martyrdom of Imam Hussain (AS), his family, and loyal companions on the plains of Karbala (61 AH).",
            descriptionUr = "٦١ ہجری میں میدانِ کربلا میں امام حسینؑ اور ان کے اصحاب کی عظیم شہادت۔",
            amaalSuggestion = "Recite Ziyarat Ashura, refrain from worldly festivities, offer condolence (Ta'ziyah)."
        ),
        IslamicOccasion(
            key = "muharram_25", month = 1, day = 25,
            titleEn = "Shahadat of Imam Zain ul Abideen (AS) (reported)",
            titleUr = "شہادتِ امام زین العابدینؑ (روایت)",
            titleRoman = "Shahadat Imam Zain ul Abideen (AS)",
            category = OccasionCategory.SHAHADAT,
            descriptionEn = "Martyrdom anniversary of the 4th Imam (95 AH), commemorated on 25th Muharram (also reported 12th Muharram).",
            descriptionUr = "چوتھے امام حضرت علی زین العابدینؑ کا یومِ شہادت (٩٥ ہجری)۔",
            amaalSuggestion = "Read Sahifa Sajjadiya and Ziyarat of the Imams of Baqi."
        ),
        IslamicOccasion(
            key = "safar_7", month = 2, day = 7,
            titleEn = "Wiladat of Imam Musa al-Kazim (AS)",
            titleUr = "ولادتِ امام موسیٰ کاظمؑ",
            titleRoman = "Wiladat Imam Musa Kazim (AS)",
            category = OccasionCategory.WILADAT,
            descriptionEn = "Birth of the 7th Imam, Musa ibn Ja'far al-Kazim (AS), in al-Abwa (128 AH).",
            descriptionUr = "ساتویں امام حضرت موسیٰ کاظمؑ کی ولادت باسعادت (١٢٨ ہجری)۔",
            amaalSuggestion = "Recite Ziyarat of Imam Musa al-Kazim (AS)."
        ),
        IslamicOccasion(
            key = "safar_20", month = 2, day = 20,
            titleEn = "Arbaeen (Chehlum) of Imam Hussain (AS)",
            titleUr = "اربعین (چہلم) امام حسینؑ",
            titleRoman = "Arbaeen-e-Hussaini (AS)",
            category = OccasionCategory.COMMEMORATION,
            descriptionEn = "40th day after Ashura, marking the return of the captives of Karbala and Jabir ibn Abdullah's visitation.",
            descriptionUr = "شہادتِ امام حسینؑ کا چہلم اور اہلِ بیتؑ کی کربلا واپسی۔",
            amaalSuggestion = "Recite Ziyarat Arbaeen, one of the five signs of a believer."
        ),
        IslamicOccasion(
            key = "safar_28", month = 2, day = 28,
            titleEn = "Wafat of Prophet Muhammad (SAWW) & Shahadat of Imam Hasan (AS)",
            titleUr = "وفاتِ رسولِ خداؐ اور شہادتِ امام حسن مجتبیٰؑ",
            titleRoman = "Wafat Rasool-e-Khuda (SAWW) aur Shahadat Imam Hasan (AS)",
            category = OccasionCategory.SHAHADAT,
            descriptionEn = "Passing of the Holy Prophet Muhammad (SAWW) (11 AH) and martyrdom of Imam Hasan al-Mujtaba (AS) (50 AH).",
            descriptionUr = "١١ ہجری میں رسول اللہؐ کی رحلت اور ٥٠ ہجری میں امام حسنؑ کی شہادت۔",
            amaalSuggestion = "Recite Ziyarat of Prophet Muhammad (SAWW) and Imam Hasan (AS)."
        ),
        IslamicOccasion(
            key = "safar_29_30", month = 2, day = 29,
            titleEn = "Shahadat of Imam Ali al-Rida (AS)",
            titleUr = "شہادتِ امام علی رضاؑ",
            titleRoman = "Shahadat Imam Ali Raza (AS)",
            category = OccasionCategory.SHAHADAT,
            descriptionEn = "Martyrdom of the 8th Imam, Ali ibn Musa al-Rida (AS), in Mashhad/Tus (203 AH; commemorated at the end of Safar).",
            descriptionUr = "آٹھویں امام حضرت علی رضاؑ کی شہادت (٢٠٣ ہجری)۔",
            amaalSuggestion = "Recite Ziyarat of Imam Ali al-Rida (AS)."
        ),
        IslamicOccasion(
            key = "rabi1_8", month = 3, day = 8,
            titleEn = "Shahadat of Imam Hasan al-Askari (AS)",
            titleUr = "شہادتِ امام حسن عسکریؑ",
            titleRoman = "Shahadat Imam Hasan Askari (AS)",
            category = OccasionCategory.SHAHADAT,
            descriptionEn = "Martyrdom of the 11th Imam (260 AH), ushering in the Imamate of Imam al-Mahdi (AJTF) on 9 Rabi al-Awwal.",
            descriptionUr = "گیارہویں امام حضرت حسن عسکریؑ کی شہادت (٢٦٠ ہجری)۔",
            amaalSuggestion = "Recite Ziyarat of Imam Hasan Askari (AS) and Dua Faraj."
        ),
        IslamicOccasion(
            key = "rabi1_17", month = 3, day = 17,
            titleEn = "Wiladat of Prophet Muhammad (SAWW) & Imam Ja'far Sadiq (AS)",
            titleUr = "ولادتِ رسولِ اکرمؐ اور امام جعفر صادقؑ",
            titleRoman = "Eid-e-Milad Prophet Muhammad (SAWW) aur Imam Sadiq (AS)",
            category = OccasionCategory.WILADAT,
            descriptionEn = "Blessed birth of the Final Messenger (SAWW) (53 BH) and the 6th Imam Ja'far al-Sadiq (AS) (83 AH) per Shia tradition.",
            descriptionUr = "رسولِ اکرمؐ اور چھٹے امام جعفر صادقؑ کا جشنِ ولادت۔",
            amaalSuggestion = "Recommended fast, Ghusl, and Salawat upon Muhammad and Aale Muhammad."
        ),
        IslamicOccasion(
            key = "jamadi1_13", month = 5, day = 13,
            titleEn = "Ayyam-e-Fatimiya (First Narration)",
            titleUr = "ایامِ فاطمیہ (روایتِ اول)",
            titleRoman = "Ayyam-e-Fatimiya (Awwal)",
            category = OccasionCategory.SHAHADAT,
            descriptionEn = "75 days after the passing of the Prophet (SAWW), marking the martyrdom of Sayyida Fatima al-Zahra (SA) in the first narration.",
            descriptionUr = "رحلتِ نبویؐ کے ٧٥ دن بعد سیدہ فاطمہ زہراؑ کی شہادت کی پہلی روایت۔",
            amaalSuggestion = "Recite Ziyarat of Bibi Fatima Zahra (SA) and Tasbih-e-Fatima."
        ),
        IslamicOccasion(
            key = "jamadi2_3", month = 6, day = 3,
            titleEn = "Shahadat of Sayyida Fatima Zahra (SA) (Second Narration)",
            titleUr = "شہادتِ سیدہ فاطمہ زہراؑ (روایتِ دوم)",
            titleRoman = "Shahadat Bibi Fatima Zahra (SA)",
            category = OccasionCategory.SHAHADAT,
            descriptionEn = "95 days after the Prophet's passing (11 AH), widely commemorated across Shia communities as the martyrdom of Lady Fatima (SA).",
            descriptionUr = "٩٥ دن بعد ٣ جمادی الثانی کو حضرت فاطمہ زہراؑ کی شہادت کی مشہور روایت۔",
            amaalSuggestion = "Recite Ziyarat of Lady Fatima Zahra (SA) and Dua Tawassul."
        ),
        IslamicOccasion(
            key = "jamadi2_20", month = 6, day = 20,
            titleEn = "Wiladat of Sayyida Fatima Zahra (SA)",
            titleUr = "ولادتِ سیدہ فاطمہ زہراؑ",
            titleRoman = "Wiladat Bibi Fatima Zahra (SA)",
            category = OccasionCategory.WILADAT,
            descriptionEn = "Birth of the Chief of the Women of Paradise, Sayyida Fatima al-Zahra (SA), in Makkah.",
            descriptionUr = "خاتونِ جنت حضرت فاطمہ زہراؑ کی ولادتِ باسعادت۔",
            amaalSuggestion = "Recite Surah al-Kawthar and Ziyarat of Lady Fatima (SA)."
        ),
        IslamicOccasion(
            key = "rajab_1", month = 7, day = 1,
            titleEn = "Wiladat of Imam Muhammad al-Baqir (AS)",
            titleUr = "ولادتِ امام محمد باقرؑ",
            titleRoman = "Wiladat Imam Muhammad Baqir (AS)",
            category = OccasionCategory.WILADAT,
            descriptionEn = "Birth of the 5th Imam, Muhammad ibn Ali al-Baqir (AS) (57 AH).",
            descriptionUr = "پانچویں امام حضرت محمد باقرؑ کی ولادت (٥٧ ہجری)۔",
            amaalSuggestion = "Begin Rajab Amaal, Istighfar, and Salawat."
        ),
        IslamicOccasion(
            key = "rajab_10", month = 7, day = 10,
            titleEn = "Wiladat of Imam Muhammad al-Taqi al-Jawad (AS)",
            titleUr = "ولادتِ امام محمد تقی الجوادؑ",
            titleRoman = "Wiladat Imam Muhammad Taqi (AS)",
            category = OccasionCategory.WILADAT,
            descriptionEn = "Birth of the 9th Imam, al-Jawad (AS), in Madinah (195 AH).",
            descriptionUr = "نویں امام حضرت محمد تقیؑ کی ولادت باسعادت (١٩٥ ہجری)۔",
            amaalSuggestion = "Recite Ziyarat of Imam al-Jawad (AS)."
        ),
        IslamicOccasion(
            key = "rajab_13", month = 7, day = 13,
            titleEn = "Wiladat of Imam Ali (AS) in the Holy Kaaba",
            titleUr = "ولادتِ امام علیؑ (خانہ کعبہ)",
            titleRoman = "Wiladat Imam Ali (AS) — 13 Rajab",
            category = OccasionCategory.WILADAT,
            descriptionEn = "Birth of Amir al-Mu'minin Ali ibn Abi Talib (AS) inside the Sacred Kaaba (30 Year of Elephant).",
            descriptionUr = "امیرالمؤمنین حضرت علیؑ کی خانہ کعبہ میں ولادتِ باسعادت۔",
            amaalSuggestion = "Recommended Ayyam al-Beed fasts (13–15 Rajab) and Ziyarat Aminullah."
        ),
        IslamicOccasion(
            key = "rajab_27", month = 7, day = 27,
            titleEn = "Eid al-Mab'ath (Declaration of Prophethood)",
            titleUr = "عیدِ مبعثِ نبویؐ",
            titleRoman = "Eid-e-Mabath",
            category = OccasionCategory.EID,
            descriptionEn = "Day when Prophet Muhammad (SAWW) received the first Quranic revelation in Cave Hira.",
            descriptionUr = "وہ مبارک دن جب حضور اکرمؐ پر پہلی وحی نازل ہوئی۔",
            amaalSuggestion = "Fast, Ghusl, Ziyarat of Imam Ali (AS) and Prophet (SAWW)."
        ),
        IslamicOccasion(
            key = "shaban_3", month = 8, day = 3,
            titleEn = "Wiladat of Imam Hussain (AS)",
            titleUr = "ولادتِ امام حسینؑ",
            titleRoman = "Wiladat Imam Hussain (AS)",
            category = OccasionCategory.WILADAT,
            descriptionEn = "Birth of Sayyid al-Shuhada Imam Hussain (AS) in Madinah (4 AH).",
            descriptionUr = "سید الشہداء حضرت امام حسینؑ کی ولادت باسعادت (٤ ہجری)۔",
            amaalSuggestion = "Fast, recite Dua of 3rd Sha'ban, and Ziyarat Imam Hussain (AS)."
        ),
        IslamicOccasion(
            key = "shaban_15", month = 8, day = 15,
            titleEn = "Wiladat of Imam al-Mahdi (AJTF) — Mid-Sha'ban",
            titleUr = "ولادتِ امام مہدیؑ — شبِ برات",
            titleRoman = "15 Shaban — Wiladat Imam Mahdi (AJTF)",
            category = OccasionCategory.WILADAT,
            descriptionEn = "Birth of the 12th Imam, Hujjat ibn al-Hasan al-Mahdi (AJTF), in Samarra (255 AH).",
            descriptionUr = "بارہویں امام حضرت مہدیؑ کی ولادتِ باسعادت (٢٥٥ ہجری)۔",
            amaalSuggestion = "Night vigil, Dua Kumayl, Ziyarat Aal-e-Yaseen, and Dua Faraj."
        ),
        IslamicOccasion(
            key = "ramadan_15", month = 9, day = 15,
            titleEn = "Wiladat of Imam Hasan al-Mujtaba (AS)",
            titleUr = "ولادتِ امام حسن مجتبیٰؑ",
            titleRoman = "Wiladat Imam Hasan (AS)",
            category = OccasionCategory.WILADAT,
            descriptionEn = "Birth of the 2nd Imam, Hasan ibn Ali al-Mujtaba (AS), in Madinah (3 AH).",
            descriptionUr = "دوسرے امام حضرت حسن مجتبیٰؑ کی ولادتِ باسعادت (٣ ہجری)۔",
            amaalSuggestion = "Charity, Quran recitation, and Dua Iftitah."
        ),
        IslamicOccasion(
            key = "ramadan_19", month = 9, day = 19,
            titleEn = "First Laylatul Qadr & Attack on Imam Ali (AS)",
            titleUr = "پہلی شبِ قدر اور ضربتِ امام علیؑ",
            titleRoman = "19 Ramadan — Zarbat Imam Ali (AS) & Shab-e-Qadr",
            category = OccasionCategory.SHAHADAT,
            descriptionEn = "Imam Ali (AS) was struck with a poisoned sword during Fajr prayer in Masjid Kufa (40 AH).",
            descriptionUr = "٤٠ ہجری میں مسجدِ کوفہ میں نمازِ فجر کے دوران امام علیؑ پر قاتلانہ حملہ۔",
            amaalSuggestion = "Laylatul Qadr Amaal, placing Quran on the head, Dua Jawshan Kabeer."
        ),
        IslamicOccasion(
            key = "ramadan_21", month = 9, day = 21,
            titleEn = "Shahadat of Imam Ali (AS) & Second Laylatul Qadr",
            titleUr = "شہادتِ امام علیؑ اور شبِ قدر",
            titleRoman = "21 Ramadan — Shahadat Imam Ali (AS)",
            category = OccasionCategory.SHAHADAT,
            descriptionEn = "Martyrdom of Amir al-Mu'minin Imam Ali (AS) in Kufa (40 AH) and second Night of Power.",
            descriptionUr = "٢١ رمضان ٤٠ ہجری کو امیرالمؤمنین امام علیؑ کی شہادت۔",
            amaalSuggestion = "Laylatul Qadr vigil, Ziyarat Aminullah, and Dua Jawshan Kabeer."
        ),
        IslamicOccasion(
            key = "ramadan_23", month = 9, day = 23,
            titleEn = "Major Laylatul Qadr",
            titleUr = "تئیسویں شبِ قدر",
            titleRoman = "23 Ramadan — Laylatul Qadr",
            category = OccasionCategory.COMMEMORATION,
            descriptionEn = "Widely emphasized as the most likely Night of Decree (Laylatul Qadr), better than a thousand months.",
            descriptionUr = "رمضان کی اہم ترین شبِ قدر جو ہزار مہینوں سے بہتر ہے۔",
            amaalSuggestion = "Recite Surahs al-Ankabut, al-Rum, al-Dukhan, al-Qadr, and Dua Jawshan Kabeer."
        ),
        IslamicOccasion(
            key = "shawwal_1", month = 10, day = 1,
            titleEn = "Eid ul-Fitr",
            titleUr = "عید الفطر",
            titleRoman = "Eid ul-Fitr",
            category = OccasionCategory.EID,
            descriptionEn = "Festival marking the completion of the blessed month of Ramadan and giving of Zakat al-Fitrah.",
            descriptionUr = "ماہِ رمضان کے اختتام پر خوشی کا دن اور فطرانہ ادا کرنے کا دن۔",
            amaalSuggestion = "Ghusl, Zakat al-Fitrah, Eid Prayer, and Ziyarat Imam Hussain (AS)."
        ),
        IslamicOccasion(
            key = "shawwal_25", month = 10, day = 25,
            titleEn = "Shahadat of Imam Ja'far al-Sadiq (AS)",
            titleUr = "شہادتِ امام جعفر صادقؑ",
            titleRoman = "Shahadat Imam Jafar Sadiq (AS)",
            category = OccasionCategory.SHAHADAT,
            descriptionEn = "Martyrdom of the 6th Imam and founder of the Ja'fari school of jurisprudence (148 AH).",
            descriptionUr = "چھٹے امام حضرت جعفر صادقؑ کا یومِ شہادت (١٤٨ ہجری)۔",
            amaalSuggestion = "Recite Ziyarat of the Imams of Baqi."
        ),
        IslamicOccasion(
            key = "dhulqadah_11", month = 11, day = 11,
            titleEn = "Wiladat of Imam Ali al-Rida (AS)",
            titleUr = "ولادتِ امام علی رضاؑ",
            titleRoman = "Wiladat Imam Ali Raza (AS)",
            category = OccasionCategory.WILADAT,
            descriptionEn = "Birth of the 8th Imam, Ali ibn Musa al-Rida (AS), in Madinah (148 AH).",
            descriptionUr = "آٹھویں امام حضرت علی رضاؑ کی ولادت باسعادت (١٤٨ ہجری)۔",
            amaalSuggestion = "Recite Ziyarat of Imam al-Rida (AS) and Salawat-e-Khassah."
        ),
        IslamicOccasion(
            key = "dhulhijjah_9", month = 12, day = 9,
            titleEn = "Day of Arafah",
            titleUr = "یومِ عرفہ",
            titleRoman = "Yaum-e-Arafah",
            category = OccasionCategory.COMMEMORATION,
            descriptionEn = "Day of standing at Arafat during Hajj and reciting Imam Hussain's profound Dua Arafah.",
            descriptionUr = "حج کا رکنِ اعظم اور امام حسینؑ کی عظیم دعائے عرفہ پڑھنے کا دن۔",
            amaalSuggestion = "Recite Dua Arafah of Imam Hussain (AS) and Ziyarat Imam Hussain (AS)."
        ),
        IslamicOccasion(
            key = "dhulhijjah_10", month = 12, day = 10,
            titleEn = "Eid ul-Adha",
            titleUr = "عید الاضحیٰ",
            titleRoman = "Eid ul-Adha",
            category = OccasionCategory.EID,
            descriptionEn = "Feast of Sacrifice commemorating Prophet Ibrahim's (AS) devotion and obedience to Allah.",
            descriptionUr = "سنتِ ابراہیمیؑ کی یاد میں قربانی اور عید کا دن۔",
            amaalSuggestion = "Ghusl, Eid Prayer, Dua Nudba, and Qurbani."
        ),
        IslamicOccasion(
            key = "dhulhijjah_18", month = 12, day = 18,
            titleEn = "Eid-e-Ghadeer Khumm",
            titleUr = "عیدِ غدیر خم",
            titleRoman = "Eid-e-Ghadeer",
            category = OccasionCategory.EID,
            descriptionEn = "Announcement of the Wilayah of Imam Ali (AS) at Ghadir Khumm (10 AH) and revelation of Ayat al-Ikmal (5:3).",
            descriptionUr = "١٠ ہجری میں غدیرِ خم کے مقام پر ولایتِ علیؑ کا اعلان اور تکمیلِ دین۔",
            amaalSuggestion = "Fast, Ghusl, Ziyarat Aminullah, Dua Nudba, and sharing joy with believers."
        ),
        IslamicOccasion(
            key = "dhulhijjah_24", month = 12, day = 24,
            titleEn = "Eid-e-Mubahala",
            titleUr = "عیدِ مباہلہ",
            titleRoman = "Eid-e-Mubahala",
            category = OccasionCategory.EID,
            descriptionEn = "Event of Mubahala (10 AH) where the Prophet (SAWW) brought Ali, Fatima, Hasan, and Hussain (AS) per Quran 3:61.",
            descriptionUr = "١٠ ہجری میں واقعہ مباہلہ جب حضورؐ پنجتنِ پاکؑ کو ساتھ لے کر تشریف لے گئے۔",
            amaalSuggestion = "Fast, Ghusl, and recite Ziyarat Jamia Kabeera & Dua Mubahala."
        )
    )

    fun occasionsForDate(month: Int, day: Int): List<IslamicOccasion> =
        SHIA_OCCASIONS.filter { it.month == month && it.day == day }

    fun upcomingOccasions(from: HijriDate, limit: Int = 5): List<Pair<IslamicOccasion, Int>> {
        val fromJd = hijriToJulianDay(from.year, from.month, from.day)
        return SHIA_OCCASIONS.map { occ ->
            val currentYearDay = occ.day.coerceAtMost(hijriMonthLength(from.year, occ.month))
            val currentYearJd = hijriToJulianDay(from.year, occ.month, currentYearDay)
            val targetJd = if (currentYearJd >= fromJd) {
                currentYearJd
            } else {
                val nextYear = from.year + 1
                val nextYearDay = occ.day.coerceAtMost(hijriMonthLength(nextYear, occ.month))
                hijriToJulianDay(nextYear, occ.month, nextYearDay)
            }
            occ to (targetJd - fromJd).coerceAtLeast(0)
        }.sortedBy { it.second }.take(limit)
    }
}
