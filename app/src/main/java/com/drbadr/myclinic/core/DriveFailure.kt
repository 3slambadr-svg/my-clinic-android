package com.drbadr.myclinic.core

/**
 * ليه ربط درايف فشل — بكلام مفهوم، مش بكود جوجل.
 *
 * العيب اللي الملف ده بيقفله: الكارت كان بيعرض `Step.Failed(e.message)`، ورسالة
 * `ApiException` من جوجل بتبقى «10: » وبس. يعني الدكتور بيضغط «اربط درايف»،
 * جوجل بترفض، والشاشة بتكتب سطر مش مفهوم — يعني عملياً زرار مابيعملش حاجة.
 *
 * كل كود ليه جملة بتقول السبب **واللي يعمله دلوقتي**، والكود الرقمي بيفضل جوه
 * الجملة عشان يتنقل في سجل الأخطاء لو احتجناه.
 *
 * مفيش أندرويد هنا على قصد: المنطق ده بيتفحص بتيست عادي من غير جهاز.
 */
object DriveFailure {

    /** أكواد Google Play services اللي بترجع من Identity.getAuthorizationClient. */
    const val NETWORK_ERROR = 7
    const val INTERNAL_ERROR = 8
    const val DEVELOPER_ERROR = 10
    const val ERROR = 13
    const val TIMEOUT = 15
    const val CANCELED = 16
    const val API_NOT_CONNECTED = 17
    const val SIGN_IN_REQUIRED = 4
    const val INVALID_ACCOUNT = 5

    /**
     * مش كود من جوجل: خدمات جوجل بلاي نفسها مش جاهزة على الموبايل.
     *
     * ليه ده مش `API_NOT_CONNECTED` (17): لما الشاشة كانت بتكتب «كود 17» كان معناها
     * «جوجل ردّت بخطأ مؤقت، جرّب تاني» — وده كلام غلط على باب مقفول: خدمات متقفلة
     * أو محتاجة تحديث مش بتتصلح بإعادة المحاولة، ولا هي كود جوجل أصلاً.
     */
    const val PLAY_SERVICES = 101

    /** أكواد GoogleSignIn القديمة — بتيجي من نفس المكتبة في بعض المسارات. */
    const val SIGN_IN_FAILED = 12500
    const val CANCELLED_BY_USER = 12501

    /**
     * الفشل ده مش بيخف بالتكرار: التطبيق نفسه مش متسجّل عند جوجل، فلازم إعداد
     * يتظبط مرة واحدة. التطبيق مابيعملش retry عليه ومابيوعدش إنه هيتصلح لوحده.
     */
    fun isConfigProblem(code: Int?): Boolean =
        code == DEVELOPER_ERROR || code == SIGN_IN_FAILED || code == PLAY_SERVICES

    /** جملة واحدة للدكتور: السبب، واللي يعمله، والكود لو موجود. */
    fun explain(code: Int?, raw: String? = null): String = when (code) {
        DEVELOPER_ERROR ->
            "الربط مش متاح في النسخة دي: إعداد جوجل للتطبيق ناقص (كود 10). " +
                "ده مش عيب في الموبايل ولا في حسابك — النسخة نفسها محتاجة تسجيل عند جوجل. " +
                "النسخ على الموبايل شغال عادي."
        SIGN_IN_FAILED ->
            "جوجل ماعرفتش تسجّل الدخول (كود 12500). جرّب تاني، ولو فضلت شوف حساب جوجل على الموبايل."
        CANCELLED_BY_USER, CANCELED ->
            "قفلت شاشة الموافقة قبل ما تخلص، فمفيش ربط. اضغط «اربط درايف» تاني لو عايز تربط."
        SIGN_IN_REQUIRED, INVALID_ACCOUNT ->
            "جوجل عايزة تتأكد من حسابك الأول. افتح حساب جوجل على الموبايل واتأكد إنه شغال، وبعدها جرّب تاني."
        NETWORK_ERROR ->
            "النت وقع وسط الربط. اتأكد إن النت شغال وجرّب تاني."
        TIMEOUT ->
            "جوجل اتأخرت في الرد. جرّب تاني."
        INTERNAL_ERROR, ERROR, API_NOT_CONNECTED ->
            "جوجل ردّت بخطأ مؤقت (كود $code). جرّب تاني بعد شوية." + rawLine(raw)
        // الجملة الخاصة جاية من `playServicesText` (محتاجة تحديث / متقفلة / مش متسطّبة).
        // لو مجاتش، بنقول العام بدل ما نقول «كود 101» اللي مالوش معنى للدكتور.
        PLAY_SERVICES ->
            raw?.trim()?.takeIf { it.isNotEmpty() && it != "null" } ?: playServicesText(0)
        null -> fromGoogle(raw)
        else -> "الربط ماحصلش (كود $code). جرّب تاني، ولو فضلت ابعت السطر ده من سجل الأخطاء."
    }

    /**
     * سطر قصير لسجل الأخطاء. من غير أرقام على قصد: `Diagnostics` بيشيل كل رقم
     * قبل ما يكتب (عشان مبالغ المرضى)، فـ«كود 10» كان هيطلع «كود [رقم]».
     */
    fun diary(code: Int?): String = when (code) {
        DEVELOPER_ERROR, SIGN_IN_FAILED ->
            "إعداد جوجل للتطبيق ناقص — درايف مش متاح في النسخة دي"
        NETWORK_ERROR -> "النت وقع وسط ربط درايف"
        TIMEOUT -> "جوجل اتأخرت في رد ربط درايف"
        CANCELLED_BY_USER, CANCELED -> "الموافقة اتقفلت قبل ما تخلص"
        SIGN_IN_REQUIRED, INVALID_ACCOUNT -> "جوجل عايزة تتأكد من حساب المستخدم"
        INTERNAL_ERROR, ERROR, API_NOT_CONNECTED -> "جوجل ردّت بخطأ مؤقت في ربط درايف"
        PLAY_SERVICES -> "خدمات جوجل بلاي مش جاهزة على الموبايل"
        null -> "ربط درايف فشل من غير سبب من جوجل"
        else -> "ربط درايف فشل"
    }

    /**
     * **رسالة جوجل الخام كانت بتتبهدل قبل ما توصل.** `explain` كانت بترجع جملة ثابتة
     * لكود 8 ومابتقراش `raw` خالص، و`raw` مكانش بيتخزن في مكان مستقل — والسجل
     * (`Diag`) بيشيل كل رقم قبل ما يكتب، فالكود اللي الدكتور يبعته بيوصل بلا رقم
     * أصلاً. الدالة دي بتضيف رسالة جوجل للجملة، و`DriveAuth` بتخزن الخام في
     * SharedPreferences لوحده عشان يفضل زي ما هو.
     */
    private fun rawLine(raw: String?): String {
        val t = raw?.trim().orEmpty()
        if (t.isEmpty() || t == "null") return ""
        return " — رسالة جوجل: $t"
    }

    /**
     * خدمات جوجل بلاي نفسها مش جاهزة على الموبايل.
     *
     * ده مش زي «جوجل اتعثرت»: ده باب مقفول، و«جرّب تاني» عليه كلام فارغ. الأرقام
     * من `GoogleApiAvailability` (SERVICE_MISSING=1، SERVICE_VERSION_UPDATE_REQUIRED=2،
     * SERVICE_DISABLED=3، SERVICE_INVALID=9).
     */
    fun playServicesText(status: Int): String = when (status) {
        1 -> "خدمات جوجل بلاي مش متسطّبة على الموبايل، فمفيش ربط درايف. سطّبها من بلاي ستور وجرّب تاني."
        2 -> "خدمات جوجل بلاي محتاجة تحديث على الموبايل. حدّثها من بلاي ستور وجرّب تاني."
        3 -> "خدمات جوجل بلاي متقفلة على الموبايل. شغّلها من إعدادات الموبايل ← التطبيقات، وجرّب تاني."
        9 -> "نسخة خدمات جوجل بلاي على الموبايل مش متوافقة مع التطبيق. حدّثها وجرّب تاني."
        else -> "خدمات جوجل بلاي مش جاهزة على الموبايل، وربط درايف محتاجها. حدّثها أو شغّلها من إعدادات الموبايل، وبعدها جرّب تاني."
    }

    /** اللي جوجل قالته بالحرف — بيتعرض لما مفيش كود نعرفه. */
    private fun fromGoogle(raw: String?): String {
        val t = raw?.trim().orEmpty()
        return if (t.isEmpty() || t == "null")
            "الربط ماحصلش ومجاش سبب من جوجل. جرّب تاني."
        else "الربط ماحصلش: $t"
    }
}
