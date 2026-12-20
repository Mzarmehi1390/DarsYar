package com.mzarmehi1390.darsyar.core.designsystem

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class DarsYarSubjectResolverTest {
    @Test
    fun eachExistingSubjectStringResolvesToItsOwnClayGlyph() {
        val expected = mapOf(
            "ریاضی" to DarsYarSubjectResolver.math,
            "علوم" to DarsYarSubjectResolver.science,
            "فیزیک" to DarsYarSubjectResolver.physics,
            "شیمی" to DarsYarSubjectResolver.chemistry,
            "زیست" to DarsYarSubjectResolver.biology,
            "ادبیات" to DarsYarSubjectResolver.literature,
            "زبان" to DarsYarSubjectResolver.language,
            "عمومی" to DarsYarSubjectResolver.general,
        )

        expected.forEach { (subject, art) ->
            val resolved = DarsYarSubjectResolver.resolve(subject)
            assertEquals(subject, art.kind, resolved.kind)
            assertEquals(subject, art.icon, resolved.icon)
            assertTrue(subject, art.strong == resolved.strong)
            assertTrue(subject, art.soft == resolved.soft)
            assertTrue(subject, art.accent == resolved.accent)
        }

        val subjectArts = expected.values.toList()
        assertEquals(8, subjectArts.map { it.kind }.toSet().size)
        assertEquals(8, subjectArts.map { it.icon }.toSet().size)
    }

    @Test
    fun moreSpecificSubjectsWinOverGeneralScienceAndLiteratureWords() {
        assertEquals(DarsYarSubjectKind.Math, DarsYarSubjectResolver.resolve("ریاضی تجربی").kind)
        assertEquals(DarsYarSubjectKind.Physics, DarsYarSubjectResolver.resolve("فیزیک ۳").kind)
        assertEquals(DarsYarSubjectKind.Chemistry, DarsYarSubjectResolver.resolve("شیمی آلی").kind)
        assertEquals(DarsYarSubjectKind.Biology, DarsYarSubjectResolver.resolve("زیست‌شناسی").kind)
        assertEquals(DarsYarSubjectKind.Science, DarsYarSubjectResolver.resolve("علوم تجربی").kind)
        assertEquals(DarsYarSubjectKind.Literature, DarsYarSubjectResolver.resolve("ادبیات فارسی").kind)
        assertEquals(DarsYarSubjectKind.Language, DarsYarSubjectResolver.resolve("زبان انگلیسی").kind)
        assertEquals(DarsYarSubjectKind.Language, DarsYarSubjectResolver.resolve("عربی").kind)
    }

    @Test
    fun latinAndArabicSpellingVariantsResolveToTheSameGlyph() {
        assertEquals(DarsYarSubjectKind.Math, DarsYarSubjectResolver.resolve("  Math  ").kind)
        assertEquals(DarsYarSubjectKind.Physics, DarsYarSubjectResolver.resolve("فيزيك").kind)
        assertEquals(DarsYarSubjectKind.Chemistry, DarsYarSubjectResolver.resolve("شيمي").kind)
        assertEquals(DarsYarSubjectKind.Science, DarsYarSubjectResolver.resolve("Science").kind)
        assertEquals(DarsYarSubjectKind.Biology, DarsYarSubjectResolver.resolve("Biology").kind)
        assertEquals(DarsYarSubjectKind.Language, DarsYarSubjectResolver.resolve("English").kind)
    }

    @Test
    fun arbitraryOrBlankSubjectsUseTheClearGeneralFallback() {
        val fallback = DarsYarSubjectResolver.resolve("موسیقی")
        assertEquals(DarsYarSubjectKind.General, fallback.kind)
        assertEquals(DarsYarClayIcon.SubjectGeneral, fallback.icon)
        assertTrue(fallback.strong != fallback.soft)
        assertNotEquals(DarsYarSubjectResolver.math.icon, fallback.icon)
        assertTrue(DarsYarSubjectResolver.math.icon != DarsYarSubjectResolver.science.icon)

        assertEquals(DarsYarSubjectKind.General, DarsYarSubjectResolver.resolve("").kind)
        assertEquals(DarsYarSubjectKind.General, DarsYarSubjectResolver.resolve("   ").kind)
    }

    @Test
    fun everyFeatureGlyphIsPresentInTheClayFamily() {
        val expected = listOf(
            DarsYarClayIcon.Tasks,
            DarsYarClayIcon.StudySession,
            DarsYarClayIcon.FocusTimer,
            DarsYarClayIcon.Break,
            DarsYarClayIcon.Flashcards,
            DarsYarClayIcon.Reminder,
            DarsYarClayIcon.Planner,
            DarsYarClayIcon.Exams,
            DarsYarClayIcon.Calculator,
            DarsYarClayIcon.Progress,
            DarsYarClayIcon.Insights,
            DarsYarClayIcon.Backup,
            DarsYarClayIcon.Restore,
            DarsYarClayIcon.Storage,
            DarsYarClayIcon.Settings,
            DarsYarClayIcon.Search,
            DarsYarClayIcon.Export,
            DarsYarClayIcon.Key,
            DarsYarClayIcon.Flag,
            DarsYarClayIcon.Review,
            DarsYarClayIcon.Retake,
            DarsYarClayIcon.Check,
            DarsYarClayIcon.Cross,
            DarsYarClayIcon.Minus,
        )
        assertTrue(DarsYarClayIcon.entries.containsAll(expected))
        assertEquals(DarsYarClayIcon.entries.size, DarsYarClayIcon.entries.toSet().size)
    }
}
