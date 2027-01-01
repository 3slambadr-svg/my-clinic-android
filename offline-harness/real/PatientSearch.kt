package com.drbadr.myclinic.core

/**
 * بحث المرضى في الهيدر — بالاسم أو بالرقم.
 *
 * التطبيع نفسه مش هنا: `core/ArabicSearch.kt` هو المكان الوحيد لتطبيع النص العربي في
 * التطبيق (اتنقل من `BookingsScreen.kt` زي ما هو، وزوّد قاعدة «ال»). الدالة دي بس
 * بتختار مين يتعرض وبأي ترتيب: المرضى بس — الأدوية مكانها بحث الروشتة، والحجوزات
 * مكانها شاشتها — واللي اسمه بيبدأ باللي مكتوب بييجي الأول.
 */
object PatientSearch {

    /** المرضى المطابقين للبحث، بحد أقصى [limit]. */
    fun patients(all: List<Patient>, query: String, limit: Int = 6): List<Patient> {
        val folded = arabicNorm(query)
        if (folded.isEmpty()) return emptyList()
        val qa = withoutDefiniteArticle(folded)
        val hits = all.filter { patientMatches(query, it.name, it.phone) }
        val starts = hits.filter { p ->
            val n = arabicNorm(p.name)
            n.startsWith(folded) || withoutDefiniteArticle(n).startsWith(qa)
        }
        val rest = hits.filterNot { it in starts }
        return (starts + rest).take(limit)
    }
}
