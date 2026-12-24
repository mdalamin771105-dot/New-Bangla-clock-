package com.example.util

import com.example.model.AppLanguage
import java.util.Calendar

object VoiceTimeFormatter {

    private val banglaNumberWords = arrayOf(
        "শূন্য", "এক", "দুই", "তিন", "চার", "পাঁচ", "ছয়", "সাত", "আট", "নয়",
        "দশ", "এগারো", "বারো", "তেরো", "চৌদ্দ", "পনেরো", "ষোল", "সতেরো", "আঠারো", "উনিশ",
        "বিশ", "একুশ", "বাইশ", "তেইশ", "চব্বিশ", "পঁচিশ", "ছাব্বিশ", "সাতাশ", "আটাশ", "ঊনত্রিশ",
        "ত্রিশ", "একত্রিশ", "বত্রিশ", "তেত্রিশ", "চৌত্রিশ", "পঁয়ত্রিশ", "ছত্রিশ", "সাঁইত্রিশ", "আটত্রিশ", "ঊনচল্লিশ",
        "চল্লিশ", "একচল্লিশ", "বিয়াল্লিশ", "তেতাল্লিশ", "চুয়াল্লিশ", "পঁয়তাল্লিশ", "ছেচল্লিশ", "সাতচল্লিশ", "আটচল্লিশ", "ঊনপঞ্চাশ",
        "পঞ্চাশ", "একান্ন", "বায়ান্ন", "তিপ্পান্ন", "চুয়ান্ন", "পঞ্চান্ন", "ছাপ্পান্ন", "সাতান্ন", "আটান্ন", "ঊনষাট"
    )

    fun formatAnnouncement(
        calendar: Calendar,
        language: AppLanguage,
        is24Hour: Boolean = false,
    ): String {
        val hour24 = calendar.get(Calendar.HOUR_OF_DAY)
        val minute = calendar.get(Calendar.MINUTE)

        return if (language == AppLanguage.BENGALI) {
            val partOfDay = when (hour24) {
                in 4..5 -> "ভোর"
                in 6..11 -> "সকাল"
                in 12..14 -> "দুপুর"
                in 15..17 -> "বিকাল"
                in 18..19 -> "সন্ধ্যা"
                else -> "রাত"
            }
            val hour12 = when {
                is24Hour -> hour24
                hour24 % 12 == 0 -> 12
                else -> hour24 % 12
            }
            val hourWord = "${banglaNumberWords[hour12.coerceIn(0, 59)]}টা"
            if (minute == 0) {
                "এখন সময় $partOfDay $hourWord।"
            } else {
                val minWord = banglaNumberWords[minute.coerceIn(0, 59)]
                "এখন সময় $partOfDay $hourWord $minWord মিনিট।"
            }
        } else {
            val displayHour = if (is24Hour) hour24 else {
                val h = hour24 % 12
                if (h == 0) 12 else h
            }
            val period = if (is24Hour) "" else if (hour24 < 12) " AM" else " PM"
            if (minute == 0) {
                "The time is $displayHour o'clock$period."
            } else {
                val minStr = if (minute < 10) "oh $minute" else "$minute"
                "The time is $displayHour $minStr$period."
            }
        }
    }
}
