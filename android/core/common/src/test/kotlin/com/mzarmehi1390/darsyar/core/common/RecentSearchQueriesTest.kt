package com.mzarmehi1390.darsyar.core.common

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class RecentSearchQueriesTest {
    @Test
    fun normalizeTrimsCollapsesWhitespaceAndRejectsBlankQueries() {
        assertEquals("ریاضی فصل اول", RecentSearchQueries.normalize("  ریاضی   فصل\tاول \n"))
        assertNull(RecentSearchQueries.normalize(""))
        assertNull(RecentSearchQueries.normalize("   \n\t "))
        assertEquals(
            RecentSearchQueries.MAX_QUERY_LENGTH,
            RecentSearchQueries.normalize("x".repeat(RecentSearchQueries.MAX_QUERY_LENGTH + 20))?.length,
        )
    }

    @Test
    fun addKeepsNewestFirstAndDeduplicates() {
        val first = RecentSearchQueries.add(emptyList(), "ریاضی")
        val second = RecentSearchQueries.add(first, "فیزیک")
        val repeated = RecentSearchQueries.add(second, " ریاضی ")

        assertEquals(listOf("ریاضی", "فیزیک"), repeated)
    }

    @Test
    fun addKeepsOnlyTheLatestBoundedQueries() {
        val queries = (1..RecentSearchQueries.MAX_COUNT + 4).fold(emptyList<String>()) { acc, index ->
            RecentSearchQueries.add(acc, "search-$index")
        }

        assertEquals(RecentSearchQueries.MAX_COUNT, queries.size)
        assertEquals("search-${RecentSearchQueries.MAX_COUNT + 4}", queries.first())
        assertEquals("search-5", queries.last())
    }

    @Test
    fun removingAQueryKeepsTheOthersAndIgnoresUnknownOnes() {
        val existing = listOf("ریاضی", "فیزیک", "شیمی")

        assertEquals(listOf("ریاضی", "شیمی"), RecentSearchQueries.remove(existing, " فیزیک "))
        assertEquals(existing, RecentSearchQueries.remove(existing, "زیست"))
    }

    @Test
    fun encodeAndDecodeRoundTripQueriesAndIgnoreMalformedEntries() {
        val queries = listOf("ریاضی", "فیزیک \n فصل اول", "ریاضی", "  ")
        val encoded = RecentSearchQueries.encode(queries)

        assertEquals(listOf("ریاضی", "فیزیک فصل اول"), RecentSearchQueries.decode(encoded))
        assertEquals(emptyList<String>(), RecentSearchQueries.decode(null))
        assertEquals(emptyList<String>(), RecentSearchQueries.decode("\n\n  \n"))
    }
}
