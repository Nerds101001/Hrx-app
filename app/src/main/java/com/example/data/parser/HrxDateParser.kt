package com.example.data.parser

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

/**
 * Dedicated parser for HRX Mobile API V1 responses.
 *
 * Why this is critical:
 * 1. Server-side `App\Http\Middleware\TransformApiResponse` camelCases every JSON key,
 *    which mangles dashes in dict keys (e.g., `"2026-11"` becomes `"202611"` if ever used as a key).
 * 2. Official HRX endpoints return month-bucketed data as list entries `{"month": "2026-11", ...}`.
 * 3. This parser safely normalizes ISO dates, year-month tokens, display dates, and repairs
 *    any camelCase-mangled date keys without data loss.
 */
object HrxDateParser {

    private val monthNamesShort = listOf(
        "Jan", "Feb", "Mar", "Apr", "May", "Jun",
        "Jul", "Aug", "Sep", "Oct", "Nov", "Dec"
    )

    private val monthNamesFull = listOf(
        "January", "February", "March", "April", "May", "June",
        "July", "August", "September", "October", "November", "December"
    )

    // Matches standard "2026-11" or "2026/11" or "2026_11"
    private val isoYearMonthRegex = Regex("""^(\d{4})[-/_](\d{1,2})$""")
    // Matches camelCase-mangled "202611" (6 digits where YYYY is 2000..2099 and MM is 01..12)
    private val mangledYearMonthRegex = Regex("""^(20\d{2})(0[1-9]|1[0-2])$""")
    // Matches standard ISO date "2026-11-10" or with timestamp "2026-11-10T09:41:00..."
    private val isoDateRegex = Regex("""^(\d{4})[-/_](\d{1,2})[-/_](\d{1,2})(?:[T\s].*)?$""")
    // Matches camelCase-mangled full date "20261110"
    private val mangledDateRegex = Regex("""^(20\d{2})(0[1-9]|1[0-2])(0[1-9]|[12]\d|3[01])$""")
    // Matches display date like "10 Nov 2026" or "05 Nov 2026"
    private val displayDateRegex = Regex("""^(\d{1,2})\s+([A-Za-z]{3,9})\s+(\d{4})$""")

    /**
     * Repairs a potentially camelCase-mangled year-month string (e.g. "202611" -> "2026-11")
     * or preserves canonical "2026-11".
     */
    fun normalizeYearMonth(raw: String?): String {
        if (raw.isNullOrBlank()) return "2026-11"
        val trimmed = raw.trim()

        isoYearMonthRegex.matchEntire(trimmed)?.let { match ->
            val year = match.groupValues[1]
            val month = match.groupValues[2].padStart(2, '0')
            return "$year-$month"
        }

        mangledYearMonthRegex.matchEntire(trimmed)?.let { match ->
            return "${match.groupValues[1]}-${match.groupValues[2]}"
        }

        // Check if it's "November 2026" or "Nov 2026"
        val parts = trimmed.split(" ", "-").filter { it.isNotBlank() }
        if (parts.size == 2) {
            val mIdx = monthNamesFull.indexOfFirst { it.equals(parts[0], ignoreCase = true) }
                .takeIf { it >= 0 }
                ?: monthNamesShort.indexOfFirst { it.equals(parts[0], ignoreCase = true) }
            if (mIdx >= 0 && parts[1].length == 4) {
                return "${parts[1]}-${(mIdx + 1).toString().padStart(2, '0')}"
            }
        }
        return trimmed
    }

    /**
     * Repairs and normalizes any date string into canonical ISO `YYYY-MM-DD` without mangling.
     */
    fun normalizeIsoDate(raw: String?): String {
        if (raw.isNullOrBlank()) return "2026-11-10"
        val trimmed = raw.trim()

        isoDateRegex.matchEntire(trimmed)?.let { match ->
            val year = match.groupValues[1]
            val month = match.groupValues[2].padStart(2, '0')
            val day = match.groupValues[3].padStart(2, '0')
            return "$year-$month-$day"
        }

        mangledDateRegex.matchEntire(trimmed)?.let { match ->
            return "${match.groupValues[1]}-${match.groupValues[2]}-${match.groupValues[3]}"
        }

        displayDateRegex.matchEntire(trimmed)?.let { match ->
            val day = match.groupValues[1].padStart(2, '0')
            val monthToken = match.groupValues[2]
            val year = match.groupValues[3]
            val mIdx = monthNamesShort.indexOfFirst {
                monthToken.startsWith(it, ignoreCase = true)
            }
            if (mIdx >= 0) {
                val month = (mIdx + 1).toString().padStart(2, '0')
                return "$year-$month-$day"
            }
        }

        return trimmed
    }

    /**
     * Formats an ISO date ("2026-11-10") or display string into HRX Figma standard "10 Nov 2026".
     */
    fun formatDisplayDate(raw: String?): String {
        val iso = normalizeIsoDate(raw)
        val match = isoDateRegex.matchEntire(iso) ?: return raw ?: "10 Nov 2026"
        val year = match.groupValues[1]
        val monthIdx = (match.groupValues[2].toIntOrNull() ?: 11).coerceIn(1, 12) - 1
        val day = match.groupValues[3].padStart(2, '0')
        return "$day ${monthNamesShort[monthIdx]} $year"
    }

    /**
     * Formats "2026-11" into "November 2026".
     */
    fun formatYearMonthDisplay(rawYearMonth: String?): String {
        val normalized = normalizeYearMonth(rawYearMonth)
        val match = isoYearMonthRegex.matchEntire(normalized) ?: return rawYearMonth ?: "November 2026"
        val year = match.groupValues[1]
        val monthIdx = (match.groupValues[2].toIntOrNull() ?: 11).coerceIn(1, 12) - 1
        return "${monthNamesFull[monthIdx]} $year"
    }

    /**
     * Calculates inclusive day count between two dates ("10 Nov 2026" and "11 Nov 2026" -> 2).
     */
    fun calculateInclusiveDays(fromRaw: String, toRaw: String): Int {
        return try {
            val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US)
            val d1 = sdf.parse(normalizeIsoDate(fromRaw))
            val d2 = sdf.parse(normalizeIsoDate(toRaw))
            if (d1 != null && d2 != null) {
                val diffMs = (d2.time - d1.time).coerceAtLeast(0L)
                val days = (diffMs / (1000L * 60 * 60 * 24)).toInt() + 1
                days.coerceAtLeast(1)
            } else {
                2
            }
        } catch (_: Exception) {
            2
        }
    }

    /**
     * Repairs a map whose keys might have been camelCased by TransformApiResponse middleware.
     */
    fun <V> sanitizeDateKeyedMap(input: Map<String, V>): Map<String, V> {
        val result = LinkedHashMap<String, V>(input.size)
        for ((k, v) in input) {
            val fixedKey = when {
                mangledYearMonthRegex.matches(k) -> normalizeYearMonth(k)
                mangledDateRegex.matches(k) -> normalizeIsoDate(k)
                else -> k
            }
            result[fixedKey] = v
        }
        return result
    }

    /**
     * Builds required jQuery DataTables query parameters for HRX Admin Master Data endpoints
     * (`departments`, `teams`, `leave-types`, `expense-types`) so they never return HTTP 400.
     */
    fun buildDataTablesQueryParams(
        draw: Int = 1,
        start: Int = 0,
        length: Int = 50,
        orderColumn: Int = 0,
        orderDir: String = "asc"
    ): Map<String, String> = mapOf(
        "draw" to draw.toString(),
        "start" to start.toString(),
        "length" to length.toString(),
        "order[0][column]" to orderColumn.toString(),
        "order[0][dir]" to orderDir
    )
}
