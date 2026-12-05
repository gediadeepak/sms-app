package com.gediadeepak.smsapp.core

import java.util.Calendar
import java.util.Locale
import java.util.regex.Pattern

enum class SmartCategory(val label: String) {
    OTP("OTP & security"),
    BANKING("Banking"),
    BILLS("Bills & payments"),
    SHOPPING("Shopping"),
    TRAVEL("Travel"),
    PROMOTIONS("Promotions"),
    PERSONAL("Personal"),
}

/** Conservative, deterministic classification. SMS text never leaves the device. */
object OfflineSmsClassifier {
    fun category(address: String, text: String): SmartCategory {
        val value = "$address $text".lowercase(Locale.ROOT)
        return when {
            Regex("\\b(otp|one[- ]time|verification|verify|passcode|security code|login code)\\b").containsMatchIn(value) -> SmartCategory.OTP
            Regex("\\b(bank|banking|account|debit|credit|transaction|withdraw|deposit|upi|neft|imps|card)\\b").containsMatchIn(value) -> SmartCategory.BANKING
            Regex("\\b(due|bill|billing|invoice|payment|pay|recharge|utility|electricity|water bill|renewal|subscription)\\b").containsMatchIn(value) -> SmartCategory.BILLS
            Regex("\\b(order|delivery|delivered|shipped|shopping|cart|amazon|flipkart|ebay|myntra|parcel)\\b").containsMatchIn(value) -> SmartCategory.SHOPPING
            Regex("\\b(flight|train|railway|pnr|boarding|hotel|booking|travel|trip|airport)\\b").containsMatchIn(value) -> SmartCategory.TRAVEL
            Regex("\\b(offer|sale|discount|deal|promo|promotion|unsubscribe|cashback|win|reward)\\b").containsMatchIn(value) -> SmartCategory.PROMOTIONS
            else -> SmartCategory.PERSONAL
        }
    }
}

data class OfflineDueDate(val dueAt: Long, val source: String)

/** Finds only explicit payment/deadline language and calendar dates. No network or AI. */
object OfflineDueDateParser {
    private val trigger = Regex("\\b(due|payment|pay|bill|invoice|renew|renewal|expiry|expires|deadline|overdue)\\b", RegexOption.IGNORE_CASE)
    private val iso = Pattern.compile("\\b(20\\d{2})[-/](\\d{1,2})[-/](\\d{1,2})\\b")
    private val numeric = Pattern.compile("\\b(\\d{1,2})[-/](\\d{1,2})[-/](20\\d{2})\\b")
    private val named = Regex("\\b(\\d{1,2})(?:st|nd|rd|th)?\\s+(Jan(?:uary)?|Feb(?:ruary)?|Mar(?:ch)?|Apr(?:il)?|May|Jun(?:e)?|Jul(?:y)?|Aug(?:ust)?|Sep(?:t(?:ember)?)?|Oct(?:ober)?|Nov(?:ember)?|Dec(?:ember)?)(?:\\s+(20\\d{2}))?\\b", RegexOption.IGNORE_CASE)

    fun find(text: String, now: Long = System.currentTimeMillis()): OfflineDueDate? {
        if (!trigger.containsMatchIn(text)) return null
        val lower = text.lowercase(Locale.ROOT)
        val base = Calendar.getInstance().apply { timeInMillis = now }
        val date = when {
            Regex("\\btomorrow\\b").containsMatchIn(lower) -> Calendar.getInstance().apply { timeInMillis = now; add(Calendar.DAY_OF_YEAR, 1) }
            Regex("\\btoday\\b").containsMatchIn(lower) -> Calendar.getInstance().apply { timeInMillis = now }
            else -> parseExplicit(text, base) ?: return null
        }
        val due = Calendar.getInstance().apply {
            set(Calendar.YEAR, date.get(Calendar.YEAR)); set(Calendar.MONTH, date.get(Calendar.MONTH)); set(Calendar.DAY_OF_MONTH, date.get(Calendar.DAY_OF_MONTH))
            set(Calendar.HOUR_OF_DAY, 9); set(Calendar.MINUTE, 0); set(Calendar.SECOND, 0); set(Calendar.MILLISECOND, 0)
        }
        if (due.timeInMillis < now - 86_400_000L) return null
        return OfflineDueDate(due.timeInMillis, text.trim().take(160))
    }

    private fun parseExplicit(text: String, base: Calendar): Calendar? {
        iso.matcher(text).let { if (it.find()) return calendar(it.group(1).toInt(), it.group(2).toInt(), it.group(3).toInt()) }
        numeric.matcher(text).let { if (it.find()) return calendar(it.group(3).toInt(), it.group(2).toInt(), it.group(1).toInt()) }
        named.find(text)?.let { match ->
            val day = match.groupValues[1].toInt(); val month = month(match.groupValues[2]); if (month == 0) return null
            val year = match.groupValues[3].takeIf { it.isNotBlank() }?.toInt() ?: base.get(Calendar.YEAR)
            return calendar(year, month, day)?.also { if (it.timeInMillis < base.timeInMillis - 86_400_000L && match.groupValues[3].isBlank()) it.add(Calendar.YEAR, 1) }
        }
        return null
    }

    private fun calendar(year: Int, month: Int, day: Int): Calendar? = runCatching { Calendar.getInstance().apply { clear(); setLenient(false); set(year, month - 1, day); timeInMillis } }.getOrNull()
    private fun month(value: String): Int {
        return when (value.lowercase(Locale.ROOT).take(3)) { "jan" -> 1; "feb" -> 2; "mar" -> 3; "apr" -> 4; "may" -> 5; "jun" -> 6; "jul" -> 7; "aug" -> 8; "sep" -> 9; "oct" -> 10; "nov" -> 11; "dec" -> 12; else -> 0 }
    }
}
