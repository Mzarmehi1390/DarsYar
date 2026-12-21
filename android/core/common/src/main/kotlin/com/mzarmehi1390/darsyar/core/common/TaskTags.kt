package com.mzarmehi1390.darsyar.core.common

/**
 * Normalization and storage contract for optional planner task tags.
 *
 * Tags are short, free-form Persian or Latin labels. They are trimmed, stripped
 * of a leading «#», deduplicated case-insensitively and capped so a task row
 * and its backup entry stay compact. The same normalization runs on input, in
 * Room storage and in backup files, so old and new data always agree.
 */
object TaskTags {
    const val MAX_TAG_LENGTH = 24
    const val MAX_TAGS = 6
    private const val STORAGE_SEPARATOR = ","
    private val TAG_SEPARATORS = charArrayOf(',', '،', '\n')

    /** Splits comma/semicolon-style user input into clean, distinct tags. */
    fun normalize(raw: String): List<String> = sanitize(listOf(raw))

    /** Cleans any collection of raw tag strings into the stored tag list. */
    fun sanitize(values: Iterable<String>): List<String> =
        values.asSequence()
            .flatMap { value -> value.split(*TAG_SEPARATORS).asSequence() }
            .map(::clean)
            .filter { it.isNotEmpty() }
            .distinctBy { it.lowercase() }
            .take(MAX_TAGS)
            .toList()

    /** Comma-separated local storage format used by the Room task row. */
    fun toStorage(tags: Iterable<String>): String = sanitize(tags).joinToString(STORAGE_SEPARATOR)

    /** Reads the stored task column back into the domain tag list. */
    fun fromStorage(raw: String?): List<String> =
        if (raw.isNullOrBlank()) emptyList() else sanitize(listOf(raw))

    /** True when both tags name the same label regardless of case or spacing. */
    fun same(first: String, second: String): Boolean {
        val left = clean(first)
        val right = clean(second)
        return left.isNotEmpty() && left.equals(right, ignoreCase = true)
    }

    private fun clean(raw: String): String =
        raw.trim().removePrefix("#").trim().take(MAX_TAG_LENGTH).trim()
}
