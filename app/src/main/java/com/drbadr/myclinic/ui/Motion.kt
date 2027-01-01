package com.drbadr.myclinic.ui

/**
 * الحركة (SPEC 2.7): القرار كله هنا، من غير أي حاجة من Compose.
 *
 * ليه ملف لوحده: الحركة اللي بتتقاس على جهاز بتتقاس على إحساس، واللي بيتقاس هنا
 * هو الشروط اللي الإحساس ده لازم يحترمها. الدالة نضيفة، فالاختبار بيقيسها من غير
 * محاكي (`MotionTest`)، والـ composable بيبني الحركة من نفس الأرقام — يعني مفيش
 * نسختين من القرار يتفرّقوا مع الوقت.
 *
 * الأرقام من SPEC 2.7: ٣٠dp من ناحية البداية، ألفا من ٠٫٣٥ لـ١، ٣٢٠ms، ومنحنى
 * `cubic-bezier(0.22, 1, 0.36, 1)`. والحد: مفيش حركة أطول من ٣٥٠ms، وعلى transform
 * وopacity بس، ومفيش حاجة بتستنى البيانات.
 */
enum class ScreenKind {
    HOME,
    PATIENT_FILE,
    RX_OF_PATIENT,
    ACCOUNTS,
    ACCOUNTS_TODAY,
    PAYMENTS,
    REPORTS,
    EXPENSES,
    SUPPLIES,
    OTHER;

    /**
     * الشاشة اللي أول حاجة فيها رقم فلوس (إجمالي، محصّل، رصيد).
     *
     * الرقم ده ماينزلقش: الدكتور بيبص على الشاشة عشان يقرا الرقم، ورقم بيزحف من
     * برّه الشاشة معناه إنه بيقراه متأخر — أو غلط وهو لسه بيدخل.
     */
    val showsMoney: Boolean
        get() = when (this) {
            HOME, PATIENT_FILE, ACCOUNTS, ACCOUNTS_TODAY, PAYMENTS, REPORTS, EXPENSES, SUPPLIES -> true
            RX_OF_PATIENT, OTHER -> false
        }

    /** شاشة تفاصيل بتتفتح من صف/كارت — الرجوع منها هو اللي بيتعكس. */
    val isDetail: Boolean
        get() = this == PATIENT_FILE || this == RX_OF_PATIENT
}

enum class MotionKind {
    /** مفيش حركة: الشاشة اللي بعدها بترسم كاملة في أول فريم. */
    NONE,

    /** ملف المريض بيفتح من الكارت: بيكبر، مش بينزلق. */
    OPEN_FROM_CARD,

    /** شفافية بس: الشاشة في مكانها والرقم مايتحركش. */
    FADE,

    /** الانتقال العادي بين الشاشات: انزلاق من ناحية البداية. */
    SLIDE
}

/**
 * حركة انتقال واحدة. كل حقل بيتقرا مرة واحدة في `transitionSpec`، والاختبار
 * بيقيس نفس الحقول.
 */
data class ScreenMotion(
    val kind: MotionKind,
    val durationMs: Int,
    /** ألفا الشاشة الجديدة في أول فريم — مش صفر، وإلا البيانات بتظهر متأخرة. */
    val enterAlpha: Float,
    val enterScale: Float,
    /** إزاحة الدخول بالـdp. صفر = مفيش انزلاق. */
    val enterSlideDp: Int,
    /** جهة الانزلاق: ١ من ناحية البداية، −١ في الرجوع. */
    val direction: Int,
    val exitMs: Int,
    val exitAlpha: Float,
    val exitSlideDp: Int
)

/**
 * حركة الدرج: الشريط بيتوسّع من ناحية النهاية بقصّ الرسم.
 *
 * القصّ مش `scaleX`: الـscaleX بيضغط الصف نفسه (عرض ٣٠٪ = حروف مضغوطة مش مقروءة)،
 * وكان الحل قبل كده إن التسميات تتأخر لحد ما الشريط يتوسّع — وده بالظبط «البيانات
 * ظهرت متأخرة». القصّ بيخلي الصف مقاسه الطبيعي من أول فريم، والشريط هو اللي بيكشفه.
 */
data class DrawerMotion(
    val revealFrom: Float,
    val revealTo: Float,
    val labelsFrom: Float,
    val labelsTo: Float,
    val durationMs: Int,
    val labelsDelayMs: Int
)

object Motion {
    /** مدة الانتقال (SPEC 2.7). */
    const val DURATION_MS = 320

    /** أطول حركة مسموحة (SPEC 2.7: مفيش حركة أطول من ٣٥٠ms). */
    const val MAX_MS = 350

    /** أقل ألفا في أول فريم — تحت كده البيانات بتبقى مش ظاهرة، وده تأخير. */
    const val ALPHA_FLOOR = 0.35f

    /** مسافة الانزلاق (SPEC 2.7). */
    const val SLIDE_DP = 30

    /** الفتح من الكارت: بيكبر من ٠٫٩٢ بدل ما ينزلق. */
    const val CARD_SCALE = 0.92f

    // منحنى SPEC 2.7 — cubic-bezier(0.22, 1, 0.36, 1)
    const val BEZIER_X1 = 0.22f
    const val BEZIER_Y1 = 1f
    const val BEZIER_X2 = 0.36f
    const val BEZIER_Y2 = 1f

    /** الدرج: الشريط بيبدأ بعرض ٣٠٪ وبيتوسّع. */
    const val DRAWER_REVEAL_FROM = 0.30f

    /** الدرج: التسميات ظاهرة من أول فريم (٤٠٪) — مش مستنية الشريط يخلص. */
    const val DRAWER_LABELS_FROM = 0.40f

    /**
     * قرار الحركة لانتقال واحد.
     *
     * @param from الشاشة اللي رايحة، `null` أول ما التطبيق يرسم (مفيش حركة).
     * @param back الانتقال رجوع من شاشة تفاصيل — بيتعكس في الاتجاه.
     * @param instant الحركة مقفولة: «تقليل الحركة» على الجهاز، أو دوسة رجوع في نص
     *   انتقال. الشاشة اللي بعدها بترسم كاملة في أول فريم.
     */
    fun plan(
        from: ScreenKind?,
        to: ScreenKind,
        back: Boolean = false,
        instant: Boolean = false,
        // بروفايل حركة الثيم. الافتراضي = أرقام SPEC 2.7 بالحرف، فكل الاختبارات
        // والسلوك الحالي زي ما هما.
        motion: com.drbadr.myclinic.ui.skins.SkinMotion = com.drbadr.myclinic.ui.skins.SkinMotion()
    ): ScreenMotion {
        // السقف مش قابل للتفاوض: مفيش ثيم بياخد أكتر من MAX_MS، ولا ألفا أقل من
        // ALPHA_FLOOR، ولا مقاس بره (٠٫٥…١). الثيم بيختار جوّه الحدود، مش فوقها.
        val ms = motion.screenMs.coerceIn(0, MAX_MS)
        val slide = motion.slideDp.coerceIn(0, 120)
        val fromCard = motion.cardScale.coerceIn(0.5f, 1f)
        val still = ScreenMotion(MotionKind.NONE, 0, 1f, 1f, 0, 1, 0, 1f, 0)
        // أول رسم، أو الحركة مقفولة، أو دوسة رجوع في نص انتقال: مفيش حركة أصلاً.
        if (instant || from == null) return still
        // ملف المريض بيفتح من الكارت اللي اتلمس: بيكبر من مقاسه، مش بينزلق من برّه.
        if (to.isDetail) {
            return ScreenMotion(
                kind = MotionKind.OPEN_FROM_CARD,
                durationMs = ms,
                enterAlpha = ALPHA_FLOOR,
                enterScale = fromCard,
                enterSlideDp = 0,
                direction = 1,
                exitMs = ms,
                exitAlpha = 0f,
                exitSlideDp = 0
            )
        }
        // شاشة فيها رقم فلوس: بتظهر في مكانها. الشفافية بس، مفيش انزلاق.
        if (to.showsMoney) {
            return ScreenMotion(
                kind = MotionKind.FADE,
                durationMs = ms,
                enterAlpha = ALPHA_FLOOR,
                enterScale = 1f,
                enterSlideDp = 0,
                direction = 1,
                exitMs = ms,
                exitAlpha = 0f,
                exitSlideDp = 0
            )
        }
        // الباقي: انزلاق ٣٠dp من ناحية البداية، والرجوع بالعكس.
        val dir = if (back) -1 else 1
        return ScreenMotion(
            kind = MotionKind.SLIDE,
            durationMs = ms,
            enterAlpha = ALPHA_FLOOR,
            enterScale = 1f,
            enterSlideDp = slide,
            direction = dir,
            exitMs = ms,
            exitAlpha = 0f,
            exitSlideDp = slide / 2
        )
    }

    /** حركة الدرج. [instant] بترجّع مدة صفر — اللي بيرسمها بيستخدم `snap()`. */
    fun drawer(instant: Boolean = false): DrawerMotion = DrawerMotion(
        revealFrom = DRAWER_REVEAL_FROM,
        revealTo = 1f,
        labelsFrom = DRAWER_LABELS_FROM,
        labelsTo = 1f,
        durationMs = if (instant) 0 else DURATION_MS,
        labelsDelayMs = 0
    )

    /** حالة الدرج اللي بيتقرر عليها قصّه وشفافية تسمياته. */
    enum class DrawerPhase { OPENING, CLOSING, CLOSED }

    /**
     * قصّ اللوح في كل حالة — **القفل مابيقصّش**.
     *
     * القفل كان بيرجّع القصّ لـ`revealFrom` (٠٫٣٠)، والمنحنى
     * `cubic-bezier(0.22,1,0.36,1)` بيسرّع الأول: العرض بيبقى ٨٥٪ بعد ١٦ms، و٧٢٪
     * بعد ٣٢ms، و٥٣٪ بعد ٦٤ms — يعني اللوح بيتصغّر لنص عرضه في أول ٦٤ms وهو لسه
     * بيتزحلق بره. المرجع (درج ماتيريال) بيزحلق اللوح بره **بعرضه الكامل**؛
     * التوسيع حاجة بتحصل عند الفتح بس.
     *
     * فالقفل بيفضل ١، والقصّ بيتصفّر لـ`revealFrom` **بعد** ما اللوح يخرج خالص —
     * عشان الفتحة الجاية تبدأ من ٣٠٪ زي ما القاعدة بتقول.
     */
    fun drawerReveal(phase: DrawerPhase, m: DrawerMotion = drawer()): Float = when (phase) {
        DrawerPhase.OPENING -> m.revealTo
        DrawerPhase.CLOSING -> 1f
        // الدرج المقفول مابيرسمش حاجة. كان بيرجّع `revealFrom` (٠٫٣٠)، فبعد الإغلاق
        // كان بيفضل شريط بعرض ٣٠٪ ظاهر على الشاشة — اتقاس على الجهاز: ٢٧٨px من ٨٨٠
        // بعد ٧٢٠ms من دوسة الإغلاق. الصفر هنا للراحة بس؛ مسار الفتح لسه بيبدأ من
        // `revealFrom` زي ما هو.
        DrawerPhase.CLOSED -> 0f
    }

    /** شفافية تسميات الدرج — نفس القاعدة: القفل مابيخفّضهاش، والتصفير بعد الخروج. */
    fun drawerLabels(phase: DrawerPhase, m: DrawerMotion = drawer()): Float = when (phase) {
        DrawerPhase.OPENING -> m.labelsTo
        DrawerPhase.CLOSING -> 1f
        DrawerPhase.CLOSED -> m.labelsFrom
    }

    /**
     * القواعد اللي أي حركة لازم تحترمها. بترجّع المخالفات بالعربي، وفاضية = سليمة.
     *
     * موجودة عشان الاختبار يقدر يقول «الحركة القديمة دي مرفوضة» بدل ما يقول
     * «الحركة الجديدة فيها كذا» — قاعدة بتوافق أي حاجة مش قاعدة.
     */
    fun violations(m: ScreenMotion, to: ScreenKind): List<String> {
        val out = mutableListOf<String>()
        if (m.durationMs < 0 || m.exitMs < 0) out += "مدة سالبة"
        if (m.durationMs > MAX_MS) out += "دخول أطول من ${MAX_MS}ms (${m.durationMs})"
        if (m.exitMs > MAX_MS) out += "خروج أطول من ${MAX_MS}ms (${m.exitMs})"
        if (m.enterAlpha < ALPHA_FLOOR) out += "البيانات مش ظاهرة في أول فريم (ألفا ${m.enterAlpha})"
        if (m.enterAlpha > 1f) out += "ألفا أكبر من ١"
        if (m.enterScale <= 0f || m.enterScale > 1f) out += "مقاس دخول غلط (${m.enterScale})"
        if (to.showsMoney && m.enterSlideDp != 0) out += "رقم الفلوس بينزلق (${m.enterSlideDp}dp)"
        if (m.kind == MotionKind.OPEN_FROM_CARD && m.enterSlideDp != 0) out += "الفتح من الكارت بينزلق"
        if (m.kind == MotionKind.NONE) {
            if (m.durationMs != 0 || m.exitMs != 0) out += "الفوري بياخد وقت"
            if (m.enterAlpha != 1f || m.enterScale != 1f || m.enterSlideDp != 0) out += "الفوري مش كامل"
        }
        if (m.kind == MotionKind.FADE && m.enterSlideDp != 0) out += "الشفافية بتنزلق"
        if (m.direction != 1 && m.direction != -1) out += "جهة غلط"
        return out
    }

    /** قواعد الدرج: الشريط بيتوسّع، والتسميات ظاهرة من أول فريم، ومفيش تأخير. */
    fun drawerViolations(d: DrawerMotion): List<String> {
        val out = mutableListOf<String>()
        if (d.revealFrom <= 0f || d.revealFrom >= 1f) out += "بداية توسيع غلط (${d.revealFrom})"
        if (d.revealTo != 1f) out += "الشريط ماوصلش لعرضه الكامل"
        if (d.labelsFrom < ALPHA_FLOOR) out += "تسميات الدرج بتظهر متأخرة (${d.labelsFrom})"
        if (d.labelsTo != 1f) out += "تسميات الدرج مش كاملة في الآخر"
        if (d.labelsDelayMs != 0) out += "تسميات الدرج مستنية ${d.labelsDelayMs}ms"
        if (d.durationMs < 0 || d.durationMs > MAX_MS) out += "مدة الدرج بره الحد (${d.durationMs})"
        return out
    }
}
