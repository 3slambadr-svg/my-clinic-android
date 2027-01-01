package com.drbadr.myclinic.ui.skins

import androidx.compose.ui.unit.sp

/**
 * مقاسات الخط وأوزانها من النموذج بالحرف.
 *
 * المصدر: `prototype-full-spec.css` — الـCSS الكامل المستخرج من
 * `clinic-themes-prototype-145d7769.html`. كل رقم هنا مكتوب جنبه الـselector اللي
 * جابه. اللي مش في النموذج مش هنا: مفيش رقم من عندنا.
 *
 * **الوزن الأقصى في النموذج ٧٠٠.** مفيش أي قاعدة بتطلب ٨٠٠؛ الـ٨٠٠ اللي في الملف
 * بتاع `@font-face` بس (خطوط مقصوصة بوزن ٨٠٠)، ومش مستخدم في أي selector.
 *
 * **مش مطبّق هنا، وبعنيه:**
 * - ارتفاع السطر: `.proto:not(.mini)` بـ`1.45`، و`.theme-text p` بـ`1.35`،
 *   و`.mascot-card p` بـ`1.4`. التطبيق بيرسم بارتفاع سطر Compose الافتراضي؛
 *   تغييره بيحرّك كل ليستة في كل شاشة — ده تغيير تخطيط مش مقاس خط، ومش في الطلب.
 * - `.money-top strong` و`.stat-value` بياخدوا `font-family: var(--font-display)`
 *   في النموذج؛ خط العرض في التطبيق هو خط الثيم الواحد (قرار «خط واحد» في المواصفة).
 */
object ProtoType {

    /**
     * **مفتاح واحد بيقلب التطبيق كله.**
     *
     * `true` = مقاسات النموذج (اللي تحت، وكل رقم جنبه الـselector).
     * `false` = المقاسات القديمة بتاعة التطبيق القديم (17.6 / 16 / 14 / 12 / 11).
     *
     * السطر ده لوحده بيرجّع كل الشاشات زي ما كانت — مفيش بيلد تاني ولا لمس شاشة.
     */
    const val USE_PROTOTYPE = true

    // ---- العناوين ----
    val pageTitle = if (USE_PROTOTYPE) 19.sp else 17.6.sp            // .screen-head h1
    val cardHeading = if (USE_PROTOTYPE) 13.5.sp else 16.sp         // .card-head h2
    val hero = if (USE_PROTOTYPE) 18.sp else 19.sp                   // .hero-text h1

    // ---- الهيرو ----
    val heroDate = if (USE_PROTOTYPE) 11.5.sp else 12.5.sp           // .hero-text p

    // ---- الأرقام ----
    val statValue = if (USE_PROTOTYPE) 19.sp else 16.sp              // .stat-value
    val bigMoney = if (USE_PROTOTYPE) 21.sp else 20.sp               // .money-top strong
    val statLabel = if (USE_PROTOTYPE) 10.5.sp else 10.5.sp          // .stat-label

    // ---- النص ----
    val body = if (USE_PROTOTYPE) 13.5.sp else 14.sp                 // .proto:not(.mini) — الجذر
    val secondary = if (USE_PROTOTYPE) 10.5.sp else 12.sp            // .hint / .q-main small
    val meta = if (USE_PROTOTYPE) 10.sp else 11.sp                   // .foot-note
    val input = if (USE_PROTOTYPE) 12.5.sp else 15.sp                // .search input
    val button = if (USE_PROTOTYPE) 12.5.sp else 14.5.sp             // .btn
    val pill = if (USE_PROTOTYPE) 10.sp else 12.sp                   // .chip
    val brand = if (USE_PROTOTYPE) 15.sp else 15.6.sp                // .who strong
    val brandFloor = if (USE_PROTOTYPE) 10.5.sp else 11.5.sp         // .who span
    val drawerItem = if (USE_PROTOTYPE) 13.sp else 16.5.sp           // .theme-text strong
    val navLabel = if (USE_PROTOTYPE) 9.5.sp else 10.2.sp            // .tab-label

    // ---- الأوزان ----
    //
    // مش متحوّلة لـvals: الشاشات بتحط الوزن بنفسها (`FontWeight.Bold`)، والـvals
    // كانت هتبقى ثوابت مكرّرة مع `WeightBold` في `Tokens.kt` من غير مستخدم.
    //
    // ٧٠٠ (`.font-weight: 700` صريح):
    //   `.screen-head h1` · `.card-head h2` · `.hero-text h1` · `.stat-value` · `.btn`
    //   · `.chip` · `.who strong` · `.link` · `.badge` · `.seg` · `.toast` · `.avatar`
    //   · `.q-num` · `.td-num` · `.td-cond` · `.inv-amount` · `.row-main strong`
    //   · `.q-main strong` · `.pill-soft` · `.tab.is-on .tab-label`
    // ٦٠٠ — تلاتة بس: `.tab-label` · `.step-main strong` · `.kids-note`
    // ٤٠٠ — اللي من غير `font-weight` خالص: الجذر · `.stat-label` · `.hint`
    //   · `.foot-note` · `.search input` · `.hero-text p` · `.appt-main small`
    //
    // **مفيش ٨٠٠ في أي قاعدة.** الـ٨٠٠ اللي في أول الملف في `@font-face` بس.
}
