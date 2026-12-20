package com.mzarmehi1390.darsyar.core.common

/**
 * Bounds and normalization for the learner's recent global search queries.
 *
 * Queries are kept newest first, trimmed, whitespace-collapsed and
 * deduplicated so the same search never appears twice in the recent list.
 */
object RecentSearchQueries {
    const val MAX_COUNT = 8
    const val MAX_QUERY_LENGTH = 80

    private val whitespace = Regex("\\s+")

    fun normalize(query: String): String? =
        query.trim()
            .replace(whitespace, " ")
            .take(MAX_QUERY_LENGTH)
            .trim()
            .takeIf { it.isNotBlank() }

    fun sanitize(queries: List<String>): List<String> =
        queries.mapNotNull(::normalize).distinct().take(MAX_COUNT)

    fun add(existing: List<String>, query: String): List<String> {
        val normalized = normalize(query) ?: return sanitize(existing)
        return sanitize(listOf(normalized) + existing)
    }

    fun remove(existing: List<String>, query: String): List<String> {
        val normalized = normalize(query) ?: return sanitize(existing)
        return sanitize(existing).filterNot { it == normalized }
    }

    fun encode(queries: List<String>): String = sanitize(queries).joinToString("\n")

    fun decode(raw: String?): List<String> =
        raw?.split('\n')?.let(::sanitize) ?: emptyList()
}
