package com.example

import com.example.data.parser.HrxDateParser
import org.junit.Assert.assertEquals
import org.junit.Test

class ExampleUnitTest {
    @Test
    fun dateParser_preventsCamelCaseManglingAndNormalizesFormats() {
        // Repairs camelCase-mangled year-month keys ("202611" -> "2026-11")
        assertEquals("2026-11", HrxDateParser.normalizeYearMonth("202611"))
        assertEquals("2026-11", HrxDateParser.normalizeYearMonth("2026-11"))
        assertEquals("2026-11", HrxDateParser.normalizeYearMonth("November 2026"))
        assertEquals("November 2026", HrxDateParser.formatYearMonthDisplay("202611"))

        // Repairs camelCase-mangled full dates ("20261110" -> "2026-11-10" -> "10 Nov 2026")
        assertEquals("2026-11-10", HrxDateParser.normalizeIsoDate("20261110"))
        assertEquals("2026-11-10", HrxDateParser.normalizeIsoDate("10 Nov 2026"))
        assertEquals("10 Nov 2026", HrxDateParser.formatDisplayDate("2026-11-10"))

        // Sanitizes dictionary maps whose keys were mangled by TransformApiResponse
        val rawMap = mapOf("202611" to 1860000, "202610" to 1750000)
        val sanitized = HrxDateParser.sanitizeDateKeyedMap(rawMap)
        assertEquals(1860000, sanitized["2026-11"])
        assertEquals(1750000, sanitized["2026-10"])

        // Calculates inclusive leave days
        assertEquals(2, HrxDateParser.calculateInclusiveDays("10 Nov 2026", "11 Nov 2026"))
    }
}
