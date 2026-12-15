package com.example.data

import com.example.model.StemActivity
import com.example.model.SubjectCategory

object StemBookCatalog {

    const val BOOK_TITLE = "هيا نفكّر، نبني، ونكتشف!"
    const val BOOK_SUBTITLE = "دليل ستم STEM لمعلمي الصف الخامس"
    const val TOTAL_PAGES = 167
    const val TOC_PAGE = 19

    val allActivities: List<StemActivity> =
        scienceActivities + techActivities + mathActivitiesPart1 + mathActivitiesPart2

    fun findById(id: String): StemActivity? = allActivities.find { it.id == id }

    fun findByPage(pageNumber: Int): StemActivity? =
        allActivities.find { pageNumber in it.startPage..it.endPage }

    fun filterBySubject(subject: SubjectCategory?): List<StemActivity> =
        if (subject == null) allActivities else allActivities.filter { it.subject == subject }

    data class FrontSection(
        val title: String,
        val page: Int,
        val subtitle: String
    )

    val frontMatterSections = listOf(
        FrontSection("الغلاف والمقدمة", 1, "دليل ستم STEM لمعلمي الصف الخامس"),
        FrontSection("شكر وتقدير", 3, "وزارة التربية والتعليم ومركز EDC"),
        FrontSection("نتائج التعلم وطرق التدريس", 4, "الإطار الوطني لتعليم STEM"),
        FrontSection("تحقيق الأهداف في الصف", 7, "التعلم القائم على الاستقصاء والتواصل"),
        FrontSection("المؤشرات والأدوات والتأمل", 11, "التقييم والشمولية ودعم المتعلمين"),
        FrontSection("فهرس الأنشطة (18 نشاطاً)", 19, "العلوم، التكنولوجيا، والرياضيات")
    )
}
