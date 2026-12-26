package com.drbadr.myclinic.core

import java.util.UUID

/**
 * معرّف السجل من العميل قبل الكتابة (SPEC 5.9): الكتابة `set` على نفس المعرّف، فإعادة
 * المحاولة بتكتب نفس المستند مش سجل جديد.
 *
 * الجزء العشوائي مش زينة: المعرّفات كانت `"pay" + System.currentTimeMillis()`، فدفعتين
 * في نفس المللي ثانية بياخدوا نفس المعرّف، والتانية بتستبدل الأولى — ٣٠٠ جنيه اختفت
 * في الفحص (M-11). ١٢ حرف عشوائي = مساحة تكفي عيادة، ومعاها الوقت عشان الترتيب يبان.
 */
fun newId(prefix: String): String =
    prefix + System.currentTimeMillis().toString(36) + UUID.randomUUID().toString().replace("-", "").take(6)
