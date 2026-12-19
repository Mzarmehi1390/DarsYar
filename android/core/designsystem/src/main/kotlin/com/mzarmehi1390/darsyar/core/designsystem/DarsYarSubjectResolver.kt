package com.mzarmehi1390.darsyar.core.designsystem

import androidx.compose.ui.graphics.Color

/**
 * One resolved subject identity for the clay icon family.
 *
 * The resolver is presentation-only: it reads the existing subject string and
 * never changes the value stored in Room or backups. Unknown or empty subjects
 * resolve to the general-study glyph and color so every row still receives a
 * clear, consistent visual.
 */
enum class DarsYarSubjectKind {
    Math,
    Science,
    Physics,
    Chemistry,
    Biology,
    Literature,
    Language,
    General,
}

data class DarsYarSubjectArt(
    val kind: DarsYarSubjectKind,
    val icon: DarsYarClayIcon,
    val strong: Color,
    val soft: Color,
    val accent: Color,
)

/**
 * Maps the existing free-form Persian (and common Latin) subject strings onto
 * the harmonized 3D clay subject glyphs. More specific subjects are matched
 * before the general science and fallback buckets.
 */
object DarsYarSubjectResolver {
    val math = DarsYarSubjectArt(
        kind = DarsYarSubjectKind.Math,
        icon = DarsYarClayIcon.SubjectMath,
        strong = DarsYarTokens.subjectMath,
        soft = DarsYarTokens.subjectMathSoft,
        accent = DarsYarTokens.subjectMathAccent,
    )
    val science = DarsYarSubjectArt(
        kind = DarsYarSubjectKind.Science,
        icon = DarsYarClayIcon.SubjectScience,
        strong = DarsYarTokens.subjectScience,
        soft = DarsYarTokens.subjectScienceSoft,
        accent = DarsYarTokens.subjectScienceAccent,
    )
    val physics = DarsYarSubjectArt(
        kind = DarsYarSubjectKind.Physics,
        icon = DarsYarClayIcon.SubjectPhysics,
        strong = DarsYarTokens.subjectPhysics,
        soft = DarsYarTokens.subjectPhysicsSoft,
        accent = DarsYarTokens.subjectPhysicsAccent,
    )
    val chemistry = DarsYarSubjectArt(
        kind = DarsYarSubjectKind.Chemistry,
        icon = DarsYarClayIcon.SubjectChemistry,
        strong = DarsYarTokens.subjectChemistry,
        soft = DarsYarTokens.subjectChemistrySoft,
        accent = DarsYarTokens.subjectChemistryAccent,
    )
    val biology = DarsYarSubjectArt(
        kind = DarsYarSubjectKind.Biology,
        icon = DarsYarClayIcon.SubjectBiology,
        strong = DarsYarTokens.subjectBiology,
        soft = DarsYarTokens.subjectBiologySoft,
        accent = DarsYarTokens.subjectBiologyAccent,
    )
    val literature = DarsYarSubjectArt(
        kind = DarsYarSubjectKind.Literature,
        icon = DarsYarClayIcon.SubjectLiterature,
        strong = DarsYarTokens.subjectLiterature,
        soft = DarsYarTokens.subjectLiteratureSoft,
        accent = DarsYarTokens.subjectLiteratureAccent,
    )
    val language = DarsYarSubjectArt(
        kind = DarsYarSubjectKind.Language,
        icon = DarsYarClayIcon.SubjectLanguage,
        strong = DarsYarTokens.subjectLanguage,
        soft = DarsYarTokens.subjectLanguageSoft,
        accent = DarsYarTokens.subjectLanguageAccent,
    )
    val general = DarsYarSubjectArt(
        kind = DarsYarSubjectKind.General,
        icon = DarsYarClayIcon.SubjectGeneral,
        strong = DarsYarTokens.subjectGeneral,
        soft = DarsYarTokens.subjectGeneralSoft,
        accent = DarsYarTokens.subjectGeneralAccent,
    )

    fun resolve(subject: String): DarsYarSubjectArt {
        val normalized = normalize(subject)
        if (normalized.isEmpty()) return general
        return when {
            containsAny(normalized, MATH_KEYWORDS) -> math
            containsAny(normalized, PHYSICS_KEYWORDS) -> physics
            containsAny(normalized, CHEMISTRY_KEYWORDS) -> chemistry
            containsAny(normalized, BIOLOGY_KEYWORDS) -> biology
            containsAny(normalized, SCIENCE_KEYWORDS) -> science
            containsAny(normalized, LITERATURE_KEYWORDS) -> literature
            containsAny(normalized, LANGUAGE_KEYWORDS) -> language
            else -> general
        }
    }

    private fun normalize(value: String): String =
        value.trim()
            .replace('ي', 'ی')
            .replace('ك', 'ک')
            .replace('\u200c', ' ')
            .replace(Regex("\\s+"), " ")
            .lowercase()

    private fun containsAny(value: String, keywords: List<String>): Boolean =
        keywords.any { value.contains(it) }

    private val MATH_KEYWORDS = listOf(
        "ریاضی", "رياضي", "هندسه", "حساب", "جبر", "آمار", "مثلث", "math", "geometry", "algebra",
    )
    private val PHYSICS_KEYWORDS = listOf("فیزیک", "فيزيك", "مکانیک", "الکتریسیته", "physics")
    private val CHEMISTRY_KEYWORDS = listOf("شیمی", "شيمی", "chemistry")
    private val BIOLOGY_KEYWORDS = listOf("زیست", "زیست‌شناسی", "زيست", "سلولی", "biology")
    private val SCIENCE_KEYWORDS = listOf("علوم", "تجربی", "science")
    private val LITERATURE_KEYWORDS = listOf(
        "ادبیات", "فارسی", "نگارش", "شعر", "literature", "persian",
    )
    private val LANGUAGE_KEYWORDS = listOf(
        "زبان", "انگلیسی", "عربی", "عربى", "language", "english", "arabic",
    )
}
