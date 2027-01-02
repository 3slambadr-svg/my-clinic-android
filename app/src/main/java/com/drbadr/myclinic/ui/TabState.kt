package com.drbadr.myclinic.ui

/**
 * حالة التابات: كل تاب بيرجع بحالته لما ترجع له.
 *
 * **المشكلة:** الشاشة بتترسم جوه `AnimatedContent` (`App.kt`، `Box2`)، وأول ما تخرج من
 * التركيب اللي جواها بيتمسح — `remember` و`rememberSaveable` الاتنين. فاللي كان بيدوّر
 * في «المرضى» ويروح للرئيسية ويرجع كان بيلاقي خانة البحث فاضية، والفلتر اللي اختاره
 * رجع لأوله، والشهر اللي فتحه في التقارير/المصروفات رجع للنهاردة. الشاشة «بتتبني من
 * الأول» حتى لو نفس التاب.
 *
 * **الحل:** `SaveableStateHolder` — نفس اللي `NavHost` بيستخدمه. الشاشة بتترسم جوه
 * `SaveableStateProvider(مفتاح)`، فحالة `rememberSaveable` بتتحفظ مع المفتاح وترجع
 * لما الشاشة ترجع للتركيب. الحفظ ده بيعدّي كمان على `SavedStateRegistry` بتاع النشاط،
 * فبيفضل مع الدوران وإعادة إنشاء العملية زي أي `rememberSaveable`.
 *
 * **ليه سياسة مفاتيح في ملف لوحدها ومش `SaveableStateProvider(target.id)` على طول:**
 * مسارات التفاصيل بتشترك في الـ`id` — كل ملف مريض اسمه `patient`، وروشتات مريض واحد
 * بتاخد `prescriptions` زي تاب الروشتات نفسه. لو الاتنين اتفتحوا بنفس المفتاح، حالة
 * ملف مريض تتنقل لملف مريض تاني، وروشتات مريض تورّث فلتر تاب الروشتات. ده نفس العطل
 * اللي `ScrollMemory.keyFor` بيحلّه للإزاحة، ونفس السبب.
 *
 * فالتفاصيل مالهاش مفتاح — بتبدأ من أولها زي دلوقتي بالحرف — والتابات (اللي في الشريط
 * السفلي واللي في «المزيد») هي اللي بتحتفظ. الليستة دي مقفولة على المسارات اللي
 * في [Route]، والاختبار (`TabStateTest`) بيفشل لو مسار تاب اتضاف واتنسي هنا.
 */
internal object TabState {

    /**
     * الوجهات اللي بترجع بحالتها. اللي مش في الليستة (ومالهاش مفتاح في [keyFor])
     * بيفتح من أول وجديد.
     */
    private val kept: Set<String> = setOf(
        Route.Home.id,
        Route.Bookings.id,
        Route.Patients.id,
        Route.Accounts.id,
        Route.AccountsToday.id,
        Route.Payments.id,
        Route.Expenses.id,
        Route.Supplies.id,
        Route.Prescriptions.id,
        Route.Reports.id,
        Route.Settings.id,
        Route.Notifications.id,
        Route.QrDownload.id,
        Route.DiagnosticsScreen.id
    )

    /**
     * مفتاح الحفظ للوجهة، أو `null` لو الوجهة بتفتح من أول وجديد في كل مرة.
     *
     * المفتاح = `id` الوجهة، وهو نفسه اللي `AnimatedContent` بيستخدمه (`contentKey`)،
     * فاللي الحركة بتعتبره شاشة واحدة هو اللي الحفظ بيعتبره تاب واحد. مسارات التفاصيل
     * مستثناة صريحة — مش معتمدة على إنها مش في الليستة — عشان الـ`id` بتاعها مشغول
     * بتاب تاني.
     */
    fun keyFor(r: Route): String? = when (r) {
        // ملف مريض: كل الملفات بنفس الـ`id`، فمفتاح واحد كان هينقل حالة مريض لمريض.
        is Route.PatientFile -> null
        // روشتات مريض واحد: نفس `id` تاب الروشتات، فمفتاحها كان هيلخبط الاتنين.
        is Route.PrescriptionsFor -> null
        else -> if (r.id in kept) r.id else null
    }
}
