package com.example.data.parser

import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import retrofit2.Response

/**
 * Extracts typed payloads and error messages from real HRX Mobile API V1 responses.
 *
 * Server conventions handled:
 * 1. `App\Http\Middleware\TransformApiResponse` converts every key to camelCase.
 * 2. Envelope format A: `{"statusCode": 200, "status": "success", "data": { ... }}` or `"data": [ ... ]`
 * 3. Top-level JSON arrays `[ ... ]` (wrapped by HrxUniversalMapConverterFactory into `{"data": [...]}`)
 * 4. Laravel paginated objects `{"data": {"currentPage": 1, "data": [ ... ]}}`
 * 5. Date-keyed dictionaries `{"data": {"2026-11-01": {...}, "2026-11-02": {...}}}`
 * 6. Error Envelope: `{"statusCode": 400, "status": "failed", "data": "The employee id field is required."}`
 */
object HrxJsonExtractor {

    private val moshi: Moshi = Moshi.Builder()
        .add(KotlinJsonAdapterFactory())
        .build()

    private val anyAdapter = moshi.adapter(Any::class.java).lenient()

    @Suppress("UNCHECKED_CAST")
    fun parseJsonStringToMap(rawJson: String?): Map<String, Any?> {
        if (rawJson.isNullOrBlank()) return emptyMap()
        return try {
            when (val parsed = anyAdapter.fromJson(rawJson.trim())) {
                is Map<*, *> -> {
                    val map = LinkedHashMap<String, Any?>()
                    for ((k, v) in parsed) {
                        if (k != null) map[k.toString()] = v
                    }
                    map
                }
                is List<*> -> mapOf("data" to parsed, "items" to parsed)
                is String -> mapOf("data" to parsed)
                else -> emptyMap()
            }
        } catch (_: Exception) {
            emptyMap()
        }
    }

    /**
     * Extracts human-readable error message from a failed HTTP Response or HRX `Error` payload.
     * Specifically handles `{"statusCode":400,"status":"failed","data":"<error string>"}`.
     */
    fun extractErrorMessage(response: Response<*>): String {
        val code = response.code()
        val errorRaw = try {
            response.errorBody()?.string()
        } catch (_: Exception) {
            null
        }
        val parsed = parseJsonStringToMap(errorRaw)

        val directDataString = (parsed["data"] as? String)?.takeIf { it.isNotBlank() }
        val nestedDataMap = parsed["data"] as? Map<*, *>
        val nestedDataMsg = nestedDataMap?.stringOrNull("message", "error")
            ?: nestedDataMap?.values?.firstOrNull()?.let { firstVal ->
                when (firstVal) {
                    is List<*> -> firstVal.firstOrNull()?.toString()
                    else -> firstVal.toString()
                }
            }

        val msg = directDataString
            ?: parsed.stringOrNull("message", "error")
            ?: nestedDataMsg
            ?: (parsed["errors"] as? Map<*, *>)?.values?.firstOrNull()?.let { firstErr ->
                when (firstErr) {
                    is List<*> -> firstErr.firstOrNull()?.toString()
                    else -> firstErr.toString()
                }
            }

        return if (!msg.isNullOrBlank()) {
            "$msg (HTTP $code)"
        } else {
            "Server returned HTTP $code ${response.message().takeIf { it.isNotBlank() } ?: ""}".trim()
        }
    }

    /**
     * Unwraps the primary object map from `response.body()`.
     * If `body["data"]` is a Map, returns that map merged with root keys; otherwise returns `body`.
     */
    @Suppress("UNCHECKED_CAST")
    fun unwrapDataMap(body: Map<String, Any?>?): Map<String, Any?> {
        if (body == null) return emptyMap()
        val dataObj = body["data"]
        return when (dataObj) {
            is Map<*, *> -> {
                val merged = LinkedHashMap<String, Any?>()
                merged.putAll(body)
                for ((k, v) in dataObj) {
                    if (k != null) merged[k.toString()] = v
                }
                HrxDateParser.sanitizeDateKeyedMap(merged)
            }
            else -> HrxDateParser.sanitizeDateKeyedMap(body)
        }
    }

    @Suppress("UNCHECKED_CAST")
    private fun coerceListToMapItems(list: List<*>, sourceTag: String? = null): List<Map<String, Any?>> {
        val out = mutableListOf<Map<String, Any?>>()
        for (elem in list) {
            when (elem) {
                is Map<*, *> -> {
                    val m = LinkedHashMap<String, Any?>()
                    for ((k, v) in elem) {
                        if (k != null) m[k.toString()] = v
                    }
                    if (!sourceTag.isNullOrBlank() && !m.containsKey("_sourceKey")) {
                        m["_sourceKey"] = sourceTag
                    }
                    out.add(HrxDateParser.sanitizeDateKeyedMap(m))
                }
                is String -> {
                    if (elem.isNotBlank()) {
                        out.add(mapOf("name" to elem, "title" to elem, "value" to elem))
                    }
                }
            }
        }
        return out
    }

    /**
     * Unwraps a list of item maps from `body["data"]`, `body["items"]`, `body["list"]`, `body["records"]`,
     * nested keys like `body["data"]["items"]`, `body["data"]["data"]` (Laravel pagination),
     * or date-keyed maps `{"2026-11-01": {...}}`.
     */
    @Suppress("UNCHECKED_CAST")
    fun unwrapDataList(body: Map<String, Any?>?, vararg candidateKeys: String): List<Map<String, Any?>> {
        if (body == null) return emptyList()

        val dataNode = body["data"]
        if (dataNode is List<*>) {
            val coerced = coerceListToMapItems(dataNode)
            if (coerced.isNotEmpty()) return coerced
        }

        // Collect all non-empty candidate lists (supports endpoints like /approval that return both profileApprovals and documentApprovals)
        val combinedFromCandidates = mutableListOf<Map<String, Any?>>()
        for (key in candidateKeys) {
            val fromData = (dataNode as? Map<*, *>)?.get(key)
            if (fromData is List<*>) {
                combinedFromCandidates.addAll(coerceListToMapItems(fromData, key))
            }
            val fromRoot = body[key]
            if (fromRoot is List<*>) {
                combinedFromCandidates.addAll(coerceListToMapItems(fromRoot, key))
            }
        }
        if (combinedFromCandidates.isNotEmpty()) return combinedFromCandidates

        if (dataNode is Map<*, *>) {
            for (nestedKey in listOf("data", "items", "rows", "list", "records", "results", "history", "requests", "leaves", "logs", "entries")) {
                val nested = dataNode[nestedKey]
                if (nested is List<*>) {
                    val coerced = coerceListToMapItems(nested, nestedKey)
                    if (coerced.isNotEmpty()) return coerced
                }
            }

            // Combine any List<Map> values inside dataNode
            val anyNestedLists = mutableListOf<Map<String, Any?>>()
            for ((k, v) in dataNode) {
                if (v is List<*> && v.isNotEmpty()) {
                    anyNestedLists.addAll(coerceListToMapItems(v, k?.toString()))
                }
            }
            if (anyNestedLists.isNotEmpty()) return anyNestedLists

            // Check if dataNode is a date-keyed map or ID-keyed map of objects (e.g. {"2026-11-01": {"status": "Present"}})
            val sanitisedDataNode = HrxDateParser.sanitizeDateKeyedMap(
                dataNode.entries.associate { (k, v) -> k.toString() to v }
            )
            val mapEntriesAsRows = mutableListOf<Map<String, Any?>>()
            for ((k, v) in sanitisedDataNode) {
                if (k in setOf("statusCode", "status", "message", "currentPage", "lastPage", "perPage", "total")) continue
                when (v) {
                    is Map<*, *> -> {
                        val row = LinkedHashMap<String, Any?>()
                        row["id"] = k
                        row["date"] = k
                        for ((rk, rv) in v) {
                            if (rk != null) row[rk.toString()] = rv
                        }
                        mapEntriesAsRows.add(HrxDateParser.sanitizeDateKeyedMap(row))
                    }
                    is String -> {
                        if (k.all { it.isDigit() } && v.isNotBlank()) {
                            mapEntriesAsRows.add(mapOf("id" to k, "name" to v, "title" to v))
                        }
                    }
                }
            }
            if (mapEntriesAsRows.isNotEmpty()) return mapEntriesAsRows
        }

        for (rootKey in listOf("items", "rows", "list", "records", "results", "history", "requests", "leaves", "logs", "entries")) {
            val rootVal = body[rootKey]
            if (rootVal is List<*>) {
                val coerced = coerceListToMapItems(rootVal, rootKey)
                if (coerced.isNotEmpty()) return coerced
            }
        }

        return emptyList()
    }

    fun Map<*, *>.stringOrNull(vararg keys: String): String? {
        for (k in keys) {
            val v = this[k]
            if (v != null && v !is Map<*, *> && v !is List<*>) {
                val s = v.toString().trim()
                if (s.isNotEmpty() && s != "null") return s
            }
        }
        return null
    }

    fun Map<*, *>.stringOrEmpty(vararg keys: String): String =
        stringOrNull(*keys) ?: ""

    fun Map<*, *>.intOrZero(vararg keys: String): Int {
        for (k in keys) {
            val v = this[k]
            when (v) {
                is Number -> return v.toInt()
                is String -> v.trim().replace("%", "").toDoubleOrNull()?.toInt()?.let { return it }
            }
        }
        return 0
    }

    fun Map<*, *>.doubleOrZero(vararg keys: String): Double {
        for (k in keys) {
            val v = this[k]
            when (v) {
                is Number -> return v.toDouble()
                is String -> v.trim().replace("%", "").toDoubleOrNull()?.let { return it }
            }
        }
        return 0.0
    }

    fun Map<*, *>.booleanOrFalse(vararg keys: String): Boolean {
        for (k in keys) {
            val v = this[k]
            when (v) {
                is Boolean -> return v
                is Number -> return v.toInt() != 0
                is String -> if (v.equals("true", ignoreCase = true) || v == "1" || v.equals("yes", ignoreCase = true)) return true
            }
        }
        return false
    }
}
