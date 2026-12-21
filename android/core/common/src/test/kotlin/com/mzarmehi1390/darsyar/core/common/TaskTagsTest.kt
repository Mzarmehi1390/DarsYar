package com.mzarmehi1390.darsyar.core.common

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class TaskTagsTest {
    @Test
    fun normalizesCommaAndPersianSeparatorsAndStripsHashes() {
        assertEquals(
            listOf("مرور", "مهم", "فردا"),
            TaskTags.normalize(" #مرور ، مهم, فردا "),
        )
        assertEquals(
            listOf("مرور", "مهم"),
            TaskTags.normalize("مرور\nمهم"),
        )
    }

    @Test
    fun removesBlankDuplicatesAndOverlongValuesAndCapsCount() {
        val normalized = TaskTags.normalize(
            "مرور، مرور، , Mهم، مهم، یک، دو، سه، چهار، پنج، شش",
        )
        assertTrue(normalized.size <= TaskTags.MAX_TAGS)
        assertEquals(normalized.map { it.lowercase() }.distinct(), normalized.map { it.lowercase() })
        assertFalse(normalized.any(String::isBlank))

        val longTag = "ب".repeat(TaskTags.MAX_TAG_LENGTH + 10)
        assertEquals(TaskTags.MAX_TAG_LENGTH, TaskTags.normalize(longTag).single().length)
    }

    @Test
    fun storageRoundTripsTheSameTagListAndReadsLegacyEmptyValues() {
        val tags = listOf("مرور", "مهم")
        val stored = TaskTags.toStorage(tags)

        assertEquals(tags, TaskTags.fromStorage(stored))
        assertTrue(TaskTags.fromStorage(null).isEmpty())
        assertTrue(TaskTags.fromStorage("  ").isEmpty())
        // Older task rows store no tags and read back as an empty list.
        assertTrue(TaskTags.fromStorage("").isEmpty())
    }

    @Test
    fun sameComparesNormalizedTagsCaseInsensitively() {
        assertTrue(TaskTags.same("#مرور", "مرور"))
        assertTrue(TaskTags.same("Math", "math"))
        assertFalse(TaskTags.same("ریاضی", "علوم"))
        assertFalse(TaskTags.same("  ", ""))
    }
}
