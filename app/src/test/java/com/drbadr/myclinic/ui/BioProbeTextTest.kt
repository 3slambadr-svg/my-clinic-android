package com.drbadr.myclinic.ui

import org.junit.Assert.assertEquals
import org.junit.Test

class BioProbeTextTest {
    @Test
    fun textCoversEveryStrongWeakAndFaceFeatureCombination() {
        data class Case(
            val strong: Int,
            val weak: Int,
            val faceFeature: Boolean,
            val expected: List<String>
        )

        val cases = listOf(
            Case(0, 0, false, listOf("الصباع: متاح", "الوش للتطبيقات: متاح", "(strong=0 weak=0 face=false)")),
            Case(0, 0, true, listOf("الصباع: متاح", "الوش للتطبيقات: متاح", "(strong=0 weak=0 face=true)")),
            Case(0, 11, false, listOf("الصباع: متاح", "الوش للتطبيقات: مش معلن، وهو المتاح (مفيش صباع)", "(strong=0 weak=11 face=false)")),
            Case(0, 11, true, listOf("الصباع: متاح", "الوش للتطبيقات: الجهاز بيعلنه والتطبيقات مش مسموحة له", "(strong=0 weak=11 face=true)")),
            Case(11, 0, false, listOf("الصباع: مش متاح", "الوش للتطبيقات: مش معلن، وهو المتاح (مفيش صباع)", "(strong=11 weak=0 face=false)")),
            Case(11, 0, true, listOf("الصباع: مش متاح", "الوش للتطبيقات: الجهاز بيعلنه والتطبيقات مش مسموحة له", "(strong=11 weak=0 face=true)")),
            Case(11, 11, false, listOf("الصباع: مش متاح", "الوش للتطبيقات: الجهاز مابيديهوش للتطبيقات", "(strong=11 weak=11 face=false)")),
            Case(11, 11, true, listOf("الصباع: مش متاح", "الوش للتطبيقات: متاح", "(strong=11 weak=11 face=true)"))
        )

        cases.forEach { case ->
            assertEquals(
                "strong=${case.strong}, weak=${case.weak}, faceFeature=${case.faceFeature}",
                case.expected,
                bioProbeText(BioProbe(case.strong, case.weak, case.faceFeature))
            )
        }
    }
}
