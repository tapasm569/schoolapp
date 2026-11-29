package com.school.manage.core.utils

object WeeklyOffHelper {
    val ALL_DAYS = listOf(
        "SUNDAY", "MONDAY", "TUESDAY", "WEDNESDAY", "THURSDAY", "FRIDAY", "SATURDAY"
    )

    fun parseDays(raw: String): Set<String> {
        val parsed = raw.split(",")
            .map { it.trim().uppercase() }
            .filter { it in ALL_DAYS }
            .toSet()
        return parsed.ifEmpty { setOf("SUNDAY") }
    }

    fun encodeDays(days: Set<String>): String {
        val ordered = ALL_DAYS.filter { it in days }
        return if (ordered.isEmpty()) "SUNDAY" else ordered.joinToString(",")
    }

    fun formatReadable(raw: String): String {
        return parseDays(raw).joinToString(", ") { day ->
            day.lowercase().replaceFirstChar { it.uppercase() }
        }
    }

    /**
     * Returns day name ("SUNDAY".."SATURDAY") for a given year, month (1..12), day (1..31).
     */
    fun getDayOfWeek(year: Int, month: Int, day: Int): String {
        val epochDays = toEpochDays(year, month, day)
        // 1970-01-01 was Thursday (index 4 in SUNDAY=0..SATURDAY=6)
        val idx = ((epochDays + 4) % 7 + 7) % 7
        return ALL_DAYS[idx]
    }

    /**
     * Checks whether a DD/MM/YYYY or YYYY-MM-DD date falls on any configured weekly off day.
     */
    fun isWeeklyOff(dateStr: String, weeklyOffDays: String): Boolean {
        val parts = parseDateParts(dateStr) ?: return false
        val dayName = getDayOfWeek(parts.third, parts.second, parts.first)
        return dayName in parseDays(weeklyOffDays)
    }

    private fun parseDateParts(dateStr: String): Triple<Int, Int, Int>? {
        val s = dateStr.trim()
        val tokens = s.split("/", "-").mapNotNull { it.trim().toIntOrNull() }
        if (tokens.size < 3) return null
        return if (tokens[0] > 1900) {
            Triple(tokens[2], tokens[1], tokens[0]) // YYYY-MM-DD -> (d, m, y)
        } else {
            Triple(tokens[0], tokens[1], tokens[2]) // DD/MM/YYYY -> (d, m, y)
        }
    }

    private fun toEpochDays(year: Int, month: Int, day: Int): Int {
        val y = if (month <= 2) year - 1 else year
        val m = if (month <= 2) month + 9 else month - 3
        val era = (if (y >= 0) y else y - 399) / 400
        val yoe = y - era * 400
        val doy = (153 * m + 2) / 5 + day - 1
        val doe = yoe * 365 + yoe / 4 - yoe / 100 + doy
        return era * 146097 + doe - 719468
    }
}
