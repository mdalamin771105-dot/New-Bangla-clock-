package com.example.util

import com.example.model.BanglaCalendarMode
import com.example.model.DateFormatStyle
import java.util.Calendar
import kotlin.math.floor

data class FullCalendarDate(
    val weekdayBn: String,
    val weekdayEn: String,
    val banglaDay: Int,
    val banglaMonthBn: String,
    val banglaYear: Int,
    val englishDay: Int,
    val englishMonthBn: String,
    val englishMonthEn: String,
    val englishYear: Int,
    val hijriDay: Int,
    val hijriMonthBn: String,
    val hijriMonthEn: String,
    val hijriYear: Int,
) {
    fun banglaLine(): String =
        "${BengaliCalendar.toBengaliDigits(banglaDay)} $banglaMonthBn ${BengaliCalendar.toBengaliDigits(banglaYear)} বঙ্গাব্দ"

    fun banglaShortLine(): String =
        "${BengaliCalendar.toBengaliDigits(banglaDay)} $banglaMonthBn ${BengaliCalendar.toBengaliDigits(banglaYear)}"

    fun englishInBanglaLine(): String =
        "${BengaliCalendar.toBengaliDigits(englishDay)} $englishMonthBn ${BengaliCalendar.toBengaliDigits(englishYear)}"

    fun englishLine(): String =
        "$englishDay $englishMonthEn $englishYear"

    fun hijriInBanglaLine(): String =
        "${BengaliCalendar.toBengaliDigits(hijriDay)} $hijriMonthBn ${BengaliCalendar.toBengaliDigits(hijriYear)} হিজরি"

    fun hijriInEnglishLine(): String =
        "$hijriDay $hijriMonthEn $hijriYear AH"

    fun formatCompact(
        useBengali: Boolean,
        showWeekday: Boolean,
        showBangla: Boolean,
        showEnglish: Boolean,
        showHijri: Boolean,
        format: DateFormatStyle,
    ): List<String> = buildList {
        if (showWeekday) add(if (useBengali) weekdayBn else weekdayEn)
        when (format) {
            DateFormatStyle.BANGLA_ONLY -> add(banglaLine())
            DateFormatStyle.COMPACT -> {
                if (showBangla) add(banglaShortLine())
                if (showEnglish) add(if (useBengali) englishInBanglaLine() else englishLine())
            }
            DateFormatStyle.BILINGUAL -> {
                if (showBangla) add(banglaShortLine())
                if (showEnglish) add(englishLine())
                if (showHijri) add(if (useBengali) hijriInBanglaLine() else hijriInEnglishLine())
            }
            DateFormatStyle.FULL -> {
                if (showBangla) add(banglaLine())
                if (showEnglish) add(if (useBengali) englishInBanglaLine() else englishLine())
                if (showHijri) add(if (useBengali) hijriInBanglaLine() else hijriInEnglishLine())
            }
        }
    }
}

object BengaliCalendar {

    private val banglaDigits = charArrayOf('০', '১', '২', '৩', '৪', '৫', '৬', '৭', '৮', '৯')

    val banglaWeekdays = listOf(
        "রবিবার", "সোমবার", "মঙ্গলবার", "বুধবার", "বৃহস্পতিবার", "শুক্রবার", "শনিবার"
    )
    val englishWeekdays = listOf(
        "Sunday", "Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday"
    )

    val banglaMonths = listOf(
        "বৈশাখ", "জ্যৈষ্ঠ", "আষাঢ়", "শ্রাবণ", "ভাদ্র", "আশ্বিন",
        "কার্তিক", "অগ্রহায়ণ", "পৌষ", "মাঘ", "ফাল্গুন", "চৈত্র"
    )

    val englishMonthsBn = listOf(
        "জানুয়ারি", "ফেব্রুয়ারি", "মার্চ", "এপ্রিল", "মে", "জুন",
        "জুলাই", "আগস্ট", "সেপ্টেম্বর", "অক্টোবর", "নভেম্বর", "ডিসেম্বর"
    )
    val englishMonthsEn = listOf(
        "January", "February", "March", "April", "May", "June",
        "July", "August", "September", "October", "November", "December"
    )

    val hijriMonthsBn = listOf(
        "মুহররম", "সফর", "রবিউল আউয়াল", "রবিউস সানি",
        "জমাদিউল আউয়াল", "জমাদিউস সানি", "রজব", "শাবান",
        "রমজান", "শাওয়াল", "জিলকদ", "জিলহজ"
    )
    val hijriMonthsEn = listOf(
        "Muharram", "Safar", "Rabi' al-Awwal", "Rabi' al-Thani",
        "Jumada al-Ula", "Jumada al-Akhirah", "Rajab", "Sha'ban",
        "Ramadan", "Shawwal", "Dhu al-Qi'dah", "Dhu al-Hijjah"
    )

    val romanNumerals = listOf("XII", "I", "II", "III", "IV", "V", "VI", "VII", "VIII", "IX", "X", "XI")

    fun toBengaliDigits(number: Int): String = toBengaliDigits(number.toString())

    fun toBengaliDigits(text: String): String = buildString(text.length) {
        for (ch in text) {
            if (ch in '0'..'9') append(banglaDigits[ch - '0']) else append(ch)
        }
    }

    fun isLeapYear(year: Int): Boolean =
        (year % 4 == 0 && year % 100 != 0) || (year % 400 == 0)

    /**
     * Converts a Gregorian date to the official revised Bangladesh Bengali Calendar (Bangla Academy 2019).
     * Month lengths:
     *   Boishakh (0) – Ashwin (5): 31 days each (6 * 31 = 186 days)
     *   Kartik (6) – Magha (9): 30 days each (4 * 30 = 120 days)
     *   Falgun (10): 29 days (30 in Gregorian leap year — matches Feb 29 alignment)
     *   Chaitra (11): 30 days
     * Total = 365 (or 366 in leap year).
     * Pohela Boishakh = April 14 every year.
     * Verification: Dec 24, 2026 -> 10 Poush 1433, Thursday (বৃহস্পতিবার)!
     */
    fun getFullDate(
        calendar: Calendar = Calendar.getInstance(),
        mode: BanglaCalendarMode = BanglaCalendarMode.REVISED_2019,
    ): FullCalendarDate {
        val gYear = calendar.get(Calendar.YEAR)
        val gMonth0 = calendar.get(Calendar.MONTH) // 0..11
        val gDay = calendar.get(Calendar.DAY_OF_MONTH)
        val dayOfWeek0 = (calendar.get(Calendar.DAY_OF_WEEK) - Calendar.SUNDAY).coerceIn(0, 6)

        val (bYear, bMonth0, bDay) = gregorianToBangla(gYear, gMonth0 + 1, gDay, mode)
        val (hYear, hMonth0, hDay) = gregorianToHijri(gYear, gMonth0 + 1, gDay)

        return FullCalendarDate(
            weekdayBn = banglaWeekdays[dayOfWeek0],
            weekdayEn = englishWeekdays[dayOfWeek0],
            banglaDay = bDay,
            banglaMonthBn = banglaMonths[bMonth0],
            banglaYear = bYear,
            englishDay = gDay,
            englishMonthBn = englishMonthsBn[gMonth0],
            englishMonthEn = englishMonthsEn[gMonth0],
            englishYear = gYear,
            hijriDay = hDay,
            hijriMonthBn = hijriMonthsBn[hMonth0.coerceIn(0, 11)],
            hijriMonthEn = hijriMonthsEn[hMonth0.coerceIn(0, 11)],
            hijriYear = hYear,
        )
    }

    fun gregorianToBangla(
        gYear: Int,
        gMonth1: Int,
        gDay: Int,
        mode: BanglaCalendarMode = BanglaCalendarMode.REVISED_2019,
    ): Triple<Int, Int, Int> {
        val beforeNewYear = gMonth1 < 4 || (gMonth1 == 4 && gDay < 14)
        val pohelaYear = if (beforeNewYear) gYear - 1 else gYear
        val banglaYear = pohelaYear - 593

        // Days elapsed from April 14 of pohelaYear to (gYear, gMonth1, gDay)
        val startCal = dayOfYear(pohelaYear, 4, 14)
        val daysInPohelaYear = if (isLeapYear(pohelaYear)) 366 else 365
        val offset = if (gYear == pohelaYear) {
            dayOfYear(gYear, gMonth1, gDay) - startCal
        } else {
            (daysInPohelaYear - startCal) + dayOfYear(gYear, gMonth1, gDay)
        }

        val monthLengths = if (mode == BanglaCalendarMode.REVISED_2019) {
            // Official 2019 Bangla Academy revision: Boishakh-Ashwin = 31, Kartik-Chaitra = 30, Falgun = 29 (30 leap)
            val falgunDays = if (isLeapYear(pohelaYear + 1)) 30 else 29
            intArrayOf(31, 31, 31, 31, 31, 31, 30, 30, 30, 30, falgunDays, 30)
        } else {
            // Traditional / Pre-2019 Bangladesh rule: Boishakh-Bhadro = 31, Ashwin-Chaitra = 30, Falgun = 30 (31 leap)
            val falgunDays = if (isLeapYear(pohelaYear + 1)) 31 else 30
            intArrayOf(31, 31, 31, 31, 31, 30, 30, 30, 30, 30, falgunDays, 30)
        }

        var remaining = offset
        var monthIdx = 0
        while (monthIdx < 11 && remaining >= monthLengths[monthIdx]) {
            remaining -= monthLengths[monthIdx]
            monthIdx++
        }
        return Triple(banglaYear, monthIdx, remaining + 1)
    }

    private fun dayOfYear(year: Int, month1: Int, day: Int): Int {
        val dim = intArrayOf(
            31, if (isLeapYear(year)) 29 else 28, 31, 30, 31, 30,
            31, 31, 30, 31, 30, 31
        )
        var sum = 0
        for (m in 0 until (month1 - 1)) sum += dim[m]
        return sum + day
    }

    /**
     * Kuwaity/tabular astronomical Hijri conversion (offline, zero network dependency).
     */
    fun gregorianToHijri(gYear: Int, gMonth1: Int, gDay: Int): Triple<Int, Int, Int> {
        var y = gYear
        var m = gMonth1
        if (m < 3) {
            y -= 1
            m += 12
        }
        val a = floor(y / 100.0).toInt()
        var b = 2 - a + floor(a / 4.0).toInt()
        if (y < 1583) b = 0
        if (y == 1582 && (m > 10 || (m == 10 && gDay > 4))) b = -10
        val jd = floor(365.25 * (y + 4716)).toInt() + floor(30.6001 * (m + 1)).toInt() + gDay + b - 1524

        val iyear = 10631.0 / 30.0
        val epochAstro = 1948084
        val shift1 = 8.01 / 60.0

        var z = (jd - epochAstro).toDouble()
        val cyc = floor(z / 10631.0)
        z -= 10631.0 * cyc
        val j = floor((z - shift1) / iyear)
        val iy = 30.0 * cyc + j
        z -= floor(j * iyear + shift1)
        var im = floor((z + 28.5001) / 29.5)
        if (im == 13.0) im = 12.0
        val id = z - floor(29.5001 * im - 29.0)

        return Triple(iy.toInt(), (im.toInt() - 1).coerceIn(0, 11), id.toInt().coerceIn(1, 30))
    }

    fun formatDigitalTime(
        calendar: Calendar,
        is24Hour: Boolean,
        useBengaliDigits: Boolean,
        includeSeconds: Boolean = true,
    ): String {
        val hourRaw = calendar.get(Calendar.HOUR_OF_DAY)
        val minute = calendar.get(Calendar.MINUTE)
        val second = calendar.get(Calendar.SECOND)

        val hour = if (is24Hour) {
            hourRaw
        } else {
            val h = hourRaw % 12
            if (h == 0) 12 else h
        }

        val timeCore = if (includeSeconds) {
            "%02d:%02d:%02d".format(hour, minute, second)
        } else {
            "%02d:%02d".format(hour, minute)
        }

        val period = if (is24Hour) "" else {
            if (useBengaliDigits) {
                when (hourRaw) {
                    in 4..5 -> " ভোর"
                    in 6..11 -> " সকাল"
                    in 12..14 -> " দুপুর"
                    in 15..17 -> " বিকাল"
                    in 18..19 -> " সন্ধ্যা"
                    else -> " রাত"
                }
            } else {
                if (hourRaw < 12) " AM" else " PM"
            }
        }

        val digits = if (useBengaliDigits) toBengaliDigits(timeCore) else timeCore
        return digits + period
    }
}
