package com.drbadr.myclinic

import com.drbadr.myclinic.core.SettingsStore
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * اسم الصلاحية لازم يقول اللي بتعمله.
 *
 * `prices` بتقرا الخدمات والأسعار بس - القواعد مابتسمحش لغير المدير يكتب
 * `/services`. والاسم كان «تعديل الخدمات والأسعار»، فاللي بيقراه في شاشة
 * الصلاحيات بيدي صلاحية تعديل مش موجودة، وبعدها بيلاقي الزرار بيرجع «تم» ومفيش
 * حاجة اتكتبت. الاسم بقى «عرض»، وده اللي التست بيثبته.
 */
class SettingsPermsLabelTest {

    private fun label(key: String): String? =
        SettingsStore.PERMS.firstOrNull { it.first == key }?.second

    @Test
    fun thePricesPermissionSaysViewNotEdit() {
        val l = label("prices")
        assertEquals("عرض الخدمات والأسعار", l)
        assertFalse("«تعديل» في اسم صلاحية بتقرا بس = وعد كاذب", l!!.contains("تعديل"))
        assertTrue("الاسم لازم يقول إنها بتشوف", l.contains("عرض"))
    }

    @Test
    fun everyPermissionHasANameAndNoTwoShareOne() {
        val names = SettingsStore.PERMS.map { it.second }
        assertTrue("مفيش صلاحية من غير اسم", SettingsStore.PERMS.all { it.second.isNotBlank() })
        assertEquals("اسمين لصلاحيتين مختلفتين = المستخدم مش عارف بيدّي إيه", names.size, names.toSet().size)
    }
}
