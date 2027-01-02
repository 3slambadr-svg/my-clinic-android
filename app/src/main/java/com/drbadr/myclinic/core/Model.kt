package com.drbadr.myclinic.core

import com.drbadr.myclinic.ui.ClinicInfo
import java.time.Instant
import java.time.LocalDate

/**
 * نموذج البيانات — نفس مجموعات Firestore في الصفحة: clinics/main2/{collection}
 * الأسماء هنا مطابقة للأسماء هناك، عشان المزامنة تبقى واحدة.
 */

data class Patient(
    val id: String,
    val name: String,
    val phone: String = "",
    val address: String = "",
    val note: String = "",
    val createdAt: Instant = Instant.now(),
    /**
     * السن زي ما هو مكتوب على ملف المريض في السحابة (`age`)، وبيتطبع في خانته في
     * ورقة الروشتة. **قراية بس**: التطبيق مابيكتبهوش ومابيعملش له خانة، لأن الصفحة
     * نفسها مالهاش خانة سن — المريض اللي اتسجل من الصفحة أو من التطبيق مالوش سن،
     * وخانته بتفضل فاضية زي ما هي (SPEC 8.1: ممنوع رقم مخترع). اللي عنده سن في
     * السجل بيطلع في الورقة زي ما الصفحة بتعمله بالظبط (`rx-canvas.js`: `if (patient.age)`).
     */
    val age: String = "",
    /**
     * خطة علاج المريض — جوه مستند المريض في الحقل `dental` (شوف [PlanStep]).
     *
     * مالهاش مجموعة لوحدها بالقصد: قواعد السحابة بتحرس `dental` بمفتاح `dentalEdit`،
     * والخطة بتوصل مع الملف نفسه في نفس القراية والكاش والنسخة الاحتياطية.
     */
    val plan: List<PlanStep> = emptyList()
)

data class Service(
    val id: String,
    val name: String,
    val price: Double,
    val active: Boolean = true,
    // حقل `order` اللي الصفحة بتحفظه مع الخدمة. بيستخدم في [ServiceOrder] كترتيب
    // احتياطي للخدمة اللي اسمها مش في قايمة الصفحة، و`null` معناها إن المستند مالوش
    // الحقل خالص — مش صفر (صفر ترتيب حقيقي، و`null` معناها «مالهاش ترتيب»).
    val order: Double? = null
)

data class Visit(
    val id: String,
    val patientId: String,
    val at: Instant,
    val services: List<VisitLine> = emptyList(),
    val discount: Double = 0.0,
    val priceOverride: Double? = null,
    val isFollowUp: Boolean = false,
    /**
     * الحجز اللي الزيارة اتسجلت منه. مسح الحجز **مابيمسحش** الزيارة — هي حساب مش ميعاد —
     * بس بيشيل الرقم ده عشان مايفضلش صف بيشاور على ممسوح (`app.js:3722`).
     */
    val bookingId: String = ""
) {
    val total: Double
        get() = priceOverride ?: (services.sumOf { it.price * it.qty } - discount)
}

data class VisitLine(val serviceId: String, val name: String, val price: Double, val qty: Int = 1)

data class Payment(
    val id: String,
    val patientId: String,
    val amount: Double,
    val method: PayMethod,
    val at: Instant,
    val recordedBy: String,
    val note: String = "",
    /**
     * الزيارة اللي الدفعة بتسددها — `visitId` في مستند الدفعة (SPEC 5.10).
     * الصفحة بتكتبها في مسار الحساب مع الزيارة/الحجز (`app.js:5815`, `5926`)، وبتسيبها
     * فاضية في «+ دفعة» اليدوية (`5902`)، وبتفضّيها لو الزيارة اتمسحت (`3665`) — عشان
     * مايفضلش رقم زيارة ممسوحة معلّق في دفعة. فاضية = دفعة على الحساب مش على زيارة.
     */
    val visitId: String = "",
    /**
     * أثر التعديل: وقت آخر تعديل على المبلغ/الطريقة. `null` = الدفعة زي ما اتسجلت.
     * بيسيب أثر مقروء بدل ما الرقم يتغيّر من غير ما حد يعرف إنه اتغيّر.
     */
    val editedAt: Instant? = null,
    /**
     * الدفعة اتلغت بقرار الدكتور بعد تعارض (٢٩/١٢): المبلغ لسه في المستند، والسجل لسه
     * فيه مين سجّلها وإمتى — بس **مش بتتحسب** في أي مجموع. ده اللي بيخلي «احتفظ
     * بالتاني» يتحقق من غير ما يمسح دفعة حصلت فعلًا.
     */
    val voidedAt: Instant? = null,
    val voidedBy: String = ""
) {
    /** ملغاة = مش داخلة في أي حساب. */
    val isVoided: Boolean get() = voidedAt != null
}

enum class PayMethod(val label: String) {
    CASH("كاش"),
    INSTAPAY("إنستاباي"),
    WALLET("محفظة"),
    /** تحويل بنكي — الصفحة بتقبله، والتطبيق كان بيحوّله كاش. */
    BANK("تحويل بنكي"),
    VODAFONE_CASH("فودافون كاش"),
    ETISALAT_CASH("اتصالات كاش"),
    ORANGE_CASH("أورنج كاش"),
    WE_PAY("WE Pay"),
    CARD("بطاقة")
}

/** حالة كتابة واحدة. `QUEUED` يعني محفوظة على الجهاز وهتتبعت لما النت يرجع. */
enum class WriteState { ACKED, QUEUED, FAILED }

/** إيصال كتابة: الشاشة بتعرض حالة السجل ده وحده، مش حالة عامة للتطبيق. */
data class WriteReceipt(val collection: String, val id: String, val state: WriteState)

data class Booking(
    val id: String,
    val patientId: String,
    val patientName: String,
    val date: LocalDate,
    val at: Instant,
    val isFollowUp: Boolean = false,
    val note: String = "",
    /** اسم الخدمة اللي الحجز عليها — سطر الطابور في الصفحة بيطبعه (`app.js:1972`). */
    val serviceName: String = "",
    /** معرّف الخدمة اللي الحجز عليها (`services/{id}`) — بيمشي لسطر الزيارة عند الحساب. */
    val serviceId: String = "",
    /** سعر الخدمة وقت الحجز (`price` في المستند)، والخصم لو فيه (`discount`). */
    val price: Double = 0.0,
    /**
     * السعر **لسه مش معروف** — الحجز اتكتب من جهاز مساعد، والمساعد مابيشوفش أسعار
     * (`serviceBrief` بترجّع `price = 0.0`). صفر مخفي ≠ صفر حقيقي: الحجز ده بيتحاسب
     * بالسعر الحقيقي أول ما جهاز الدكتور يفتح (`SweepWorker`)، والتحصيل بيتوقف عليه.
     */
    val pricePending: Boolean = false,
    val discount: Double = 0.0,
    /**
     * سعر الخدمة **قبل** الخصم (`serviceGross`). `price` هو الصافي بعد الخصم، فلما
     * الخصم يوصل لسعر الخدمة أو يعديه الصافي بيبقى صفر — والسعر الأصلي كان بيضيع،
     * فخصم ٧٠٠ على خدمة ٥٠٠ كان بيتسجل صفر على الحساب بدل ٢٠٠ (SPEC 5.3/M2).
     * حجز قديم من غير الحقل = صفر، والكود بيرجع لـ `price + discount`.
     */
    val serviceGross: Double = 0.0,
    /**
     * حالة الحجز — نفس قيم الصفحة بالحرف (`STATUS` في app.js:1656):
     * `booked` محجوز · `arrived` وصل/مستني · `inchair` في الكرسي · `done` خلص ·
     * `cancelled` ملغي. و[status] نص مش enum مقصود: قيمة جديدة من الصفحة ماينفعش
     * توقّف التطبيق، والقايمة هنا للعرض بس.
     */
    val status: String = BookingStatus.BOOKED,
    /** `noshow` لما الإلغاء يكون «لم يحضر» — الصفحة بتعدّه لوحده في العدّادات. */
    val cancelKind: String = "",
    /**
     * المتابعة اللي الحجز ده جاء منها (`fromFollowup` في المستند).
     *
     * الصفحة بتكتب معرّف المتابعة في الحقل ده (`app.js` في `fuAttended`)، والرابط هو
     * اللي بيخلّي الحساب يسدّد باقي المتابعة بدل ما يحاسبها تاني، وبيخلّي مسح الحجز
     * يرجّع المتابعة. التطبيق كان بيكتب boolean في نفس الحقل، فالصفحة مكانتش تعرف
     * إن الحجز جاي من متابعة.
     */
    val followUpId: String = "",
    /**
     * النقل التلقائي (`rolloverDue`): التاريخ الأصلي بيتحفظ مرة واحدة، و`rollFrom` هو
     * التاريخ اللي كان قبل النقل الأخير، و`rollCount` عدد مرات النقل، و`rolledAt` وقت آخر
     * نقل. الصفحة بتكتب الأربعة (`app.js:1796-1806`)، واللي بيتحوّل بيتحوّل من غير غياب
     * ومن غير أي فلوس.
     */
    val origDate: LocalDate? = null,
    val rollFrom: LocalDate? = null,
    val rollCount: Int = 0,
    val rolledAt: Instant? = null
)

/** قيم حالة الحجز زي ما الصفحة بتكتبها بالظبط. */
object BookingStatus {
    const val BOOKED = "booked"
    const val ARRIVED = "arrived"
    const val IN_CHAIR = "inchair"
    const val DONE = "done"
    const val CANCELLED = "cancelled"
    const val NO_SHOW = "noshow"

    /** الاسم اللي الدكتور بيقراه — نفس تسميات الصفحة. */
    fun label(status: String): String = when (status) {
        BOOKED -> "محجوز"
        ARRIVED -> "وصل / مستني"
        IN_CHAIR -> "في الكرسي"
        DONE -> "خلص"
        CANCELLED -> "ملغي"
        else -> status
    }

    /** اللي لسه في العيادة: وصل أو في الكرسي — ده اللي «مستنيين الدكتور» بيعدّه. */
    fun waiting(status: String): Boolean = status == ARRIVED || status == IN_CHAIR
}

data class FollowUp(
    val id: String,
    val patientId: String,
    val patientName: String,
    val due: LocalDate,
    val note: String = "",
    /** المتابعة خلصت ولا اتلغت — من غيرهم المتابعة القديمة بتفضل «مفتوحة» للأبد. */
    val done: Boolean = false,
    val cancelled: Boolean = false,
    /**
     * كل كام يوم تتكرر — الصفحة بتحفظها في `everyDays` (كل يوم / يومين / أسبوع / 15 يوم /
     * شهر). صفر يعني متابعة مرة واحدة. من غيرها المتابعة المتكررة بتفقد دورتها.
     */
    val everyDays: Int = 0,
    /** عدد مرات الغياب — «غاب ٣ مرات» في كارت المتابعة (`app.js:1703`). */
    val missedCount: Int = 0,
    /** عدد مرات ما اتحوّل تاريخه — سطر «متحوّل من … · اتأجل …» (`rolledNote`, `app.js:1751`). */
    val rollCount: Int = 0,
    /** التاريخ الأصلي قبل التحويل — بيتقرا في نفس السطر. */
    val origDate: java.time.LocalDate? = null,
    /** التاريخ اللي كان قبل النقل الأخير، ووقته — نفس اللي بتكتبه الصفحة في النقل التلقائي. */
    val rollFrom: java.time.LocalDate? = null,
    val rolledAt: java.time.Instant? = null,
    /**
     * وقت ما المتابعة اتقفلت (خلصت أو اتلغت) — `closedAt` في المستند.
     * من غيره عدّاد التأخير بيبدأ من تاريخ الزيارة، والمواصفة بتقول من يوم القفل (SPEC 5.6/M6).
     * السجلات القديمة اللي مالهاش الحقل بتفضل على السلوك القديم، مش على تاريخ مخترع.
     */
    val closedAt: String = "",
    /**
     * آخر إجراء على المتابعة — `lastAction` في المستند. الصفحة بتكتبها `attended` /
     * `missed` / `restored` مع `lastActionAt` (`app.js:5213`, `5242`, `5253`)، وبتعدّ
     * بيها «اللي حضروا في الفترة» في التقرير (`periodActivity`). التطبيق كان بينقل
     * الميعاد من غير ما يكتبها، فمتابعة حضرت من التطبيق مكانتش بتتعدّ في تقرير الصفحة.
     *
     * `closedAt` مش بديلها: هو وقت القفل أو الإلغاء بس، والمتابعة اللي حضرت بتفضل مفتوحة.
     */
    val lastAction: String = "",
    /** وقت آخر إجراء — بيتكتب مع `lastAction` في نفس الكتابة. */
    val lastActionAt: java.time.Instant? = null,
    /**
     * الحجز اللي المتابعة دي اتعملت منه — مسح الحجز بيمسح المتابعات اللي جوه منه
     * (`app.js:3714`)، إلا لو الحجز نفسه جاي من متابعة: ساعتها المتابعة **بترجع**
     * مستحقة زي ما كانت، مش بتتمسح.
     */
    val bookingId: String = "",
    /**
     * يوم ما الغياب اتسجل — `missedOn` في المستند. الصفحة بتكتبه مع «لم يحضر»
     * (`app.js:5245`) وبتقراه عشان تعرض «رجّعه النهاردة» (`fuUndoable`، `app.js:1821`).
     * غياب اتسجل من التطبيق من غير الحقل ده كان بيمنع الرجوع من الصفحة.
     */
    val missedOn: java.time.LocalDate? = null,
    /** التاريخ اللي كان قبل النقل — `prevDate` في المستند، بيتكتب مع الغياب نفسه. */
    val prevDate: java.time.LocalDate? = null
) {
    companion object {
        /** «حضر» — المريض جه، والميعاد اتقدّم. */
        const val ATTENDED = "attended"
        /** «لم يحضر» — الغياب اتسجل والميعاد اتنقل. */
        const val MISSED = "missed"
        /** «رجّعه النهاردة». */
        const val RESTORED = "restored"
    }
}

data class Expense(
    val id: String,
    val type: String,
    val amount: Double,
    val at: Instant,
    val note: String = ""
)

data class Supply(
    val id: String,
    val name: String,
    val qty: Int,
    val minQty: Int,
    /** الاستور اللي البند بيتطلب منه — `storeId` عند الصفحة. */
    val storeId: String = "",
    /**
     * حالة الصنف: `need` / `ordered` / `arrived` — زي `status` عند الصفحة بالحرف.
     *
     * الافتراضي `need` مش `pending`: الصفحة مالهاش حالة اسمها `pending` خالص، وهي بتقرا
     * الصنف من غير `status` على إنه **مطلوب** (`(it.status || 'need')`). التطبيق كان بيبدأ
     * بـ`pending`، فالصنف اللي بيتعمل من الصفحة كان بيتعدّ في شارة النواقص وبيتوه من
     * تذكير المستلزمات — نفس الصنف، حكمين مختلفين.
     */
    val status: String = "need",
    /** وقت ما الطلب اتبعت للاستور (`orderedAt`). */
    val orderedAt: String = "",
    /**
     * ملاحظة على الصنف — `note` عند الصفحة (app.js:5635). الاسم بالحرف زي الصفحة:
     * هي اللي بتقراها وبتكتبها، فحقل باسم تاني كان هيبقى نفس ضياع الملاحظة في الاتجاه التاني.
     */
    val note: String = "",
    /**
     * الاستور اللي الصنف اتنقل منه، ووقت النقل — `movedFrom` / `movedAt` عند الصفحة
     * (app.js:5461). بيتكتبوا مع النقل بس، وبيعيشوا على الصنف زي ما الصفحة بتسيبهم.
     */
    val movedFrom: String = "",
    val movedAt: String = ""
) {
    val low: Boolean get() = qty <= minQty
}

/** استور مستلزمات — مجموعة `stores` عند الصفحة: {name, phone, opening, createdAt}. */
data class Store(
    val id: String,
    val name: String,
    val phone: String = "",
    /** «كان عليا» وقت ما الاستور اتضاف. */
    val opening: Double = 0.0,
    /**
     * مصروفات الاستور — «مصروف اليوم» بيتجمع منها، والرصيد بيرحّل بيها.
     *
     * مصفوفة على مستند الاستور نفسه، مش مجموعة جديدة: `firestore.rules` بتسمح
     * بالكتابة في `stores`، ومجموعة جديدة كانت هتحتاج تعديل في ملف ممنوع نلمسه.
     */
    val buys: List<StoreBuy> = emptyList()
)

/**
 * دفعة لاستور — مجموعة `storePays` عند الصفحة، ومربوطة بمصروف في «المصروفات»
 * بـ [expenseId]. المصروف هو اللي بيخلي الفلوس تبان مرة واحدة، ومسح الدفعة بيمسحه.
 */
data class StorePay(
    val id: String,
    val storeId: String,
    val amount: Double,
    val at: Instant,
    val note: String = "",
    val expenseId: String? = null
)

data class Prescription(
    val id: String,
    val patientId: String,
    val patientName: String,
    val at: Instant,
    val lines: List<RxLine>,
    /** ملاحظات الروشتة — الصفحة بتحفظها في `notes`، وكانت بتضيع عند القراءة. */
    val notes: String = ""
)

/**
 * خصم على حساب المريض — مجموعة `discounts` في الصفحة، والرصيد بيطرحها.
 *
 * [date] و[note] من نفس السجل اللي الصفحة بتكتبه: `{patientId, amount, date, note}` مع
 * `createdAt`. الصفحة بترتب الخصومات بـ `date` وبعدها `createdAt`، وفلتر الفترة في
 * التقارير بيقارن `d.date` — فالسجل اللي من غير تاريخ بيفقد مكانه في كشف الحساب
 * وبيخلي التقرير يحسبه في الفترة الغلط. [date] نص ISO (`yyyy-MM-dd`) زي ما الصفحة
 * بتكتبه بالظبط، عشان الترتيب يبقى نفسه ترتيبها.
 */
data class Discount(
    val id: String,
    val patientId: String,
    val amount: Double,
    val date: String = "",
    val note: String = "",
    /** وقت إنشاء السجل — الفاصل بين خصمين في نفس اليوم، زي ما الصفحة بتعمل. */
    val createdAt: String = ""
)

/** سطر الروشتة: الاسم إنجليزي + رقمه، والجرعة عربي. */
data class RxLine(val drugEn: String, val doseAr: String, val qty: Int = 1)

/**
 * خطوة في خطة علاج المريض — مجموعة `planSteps` في السحابة: `clinics/main2/planSteps/{id}`.
 *
 * **كانت شاشة ملف المريض بتكتب قايمة فاضية بالإيد** (`val plan: List<PlanStep> = emptyList()`)
 * وكلاس شكل جوه الشاشة نفسها، فالكارت كان بيقول «مفيش خطة علاج مسجلة» و٠٪ لكل مريض
 * للأبد — مش لأن الخطة فاضية، لأنها مش موصولة بأي حاجة. ده الموديل الحقيقي.
 *
 * [tooth] رقم السن بنظام FDI زي خريطة الأسنان (`18..48`)، و`null` = خطوة عامة على
 * الفم كله مش على سن. [serviceName] اسم الإجراء من قايمة الخدمات اللي في التطبيق،
 * و[serviceId] بيتبعت معاه عشان الاسم يتغيّر في القايمة والخطة تفضل مربوطة بالخدمة.
 * [doneAt] بيتسجّل أول ما الخطوة تتعلّم «تمت» وبيتشال لو اترجعت — والتاريخ ده هو
 * اللي بيبان في السطر، مش تاريخ الإضافة.
 */
data class PlanStep(
    val id: String,
    val patientId: String,
    /** رقم السن FDI (`18..48`)، أو `null` للخطوة العامة. */
    val tooth: Int? = null,
    val serviceId: String = "",
    val serviceName: String = "",
    val done: Boolean = false,
    val addedAt: Instant = Instant.now(),
    val doneAt: Instant? = null,
    val note: String = ""
)

/**
 * نسبة إنجاز الخطة = اللي تمت ÷ الإجمالي، و٠٪ لو مفيش خطوات.
 *
 * دالة نقية عشان الشاشة والفحص يقيسوا نفس الرقم: الشاشة كانت بتحسبها من قايمة
 * فاضية، فأي حساب تاني كان هيدّي نفس الصفر ومحدش يلاحظ الفرق.
 */
fun planRatioOf(steps: List<PlanStep>): Float =
    if (steps.isEmpty()) 0f else steps.count { it.done }.toFloat() / steps.size.toFloat()

/** ترتيب الخطة زي ما بتتعرض: اللي لسه ما تمش الأول (الأقدم أولًا)، وبعدها اللي تمت. */
fun planOrdered(steps: List<PlanStep>): List<PlanStep> =
    steps.sortedWith(compareBy({ it.done }, { it.addedAt }))

/**
 * دوا في قايمة الأدوية المحفوظة — مجموعة `drugs` عند الصفحة: `{name, dose, price, active}`.
 *
 * [active] = false يعني «متوقف»: الدوا بيفضل في القايمة ومعاه العلامة، زي الصفحة
 * (`app.js` بيكتب `active` من الخانة اللي اسمها «مفعّل في قايمة الأدوية»).
 * القايمة عايشة في السحابة زي باقي المجموعات، مش في ذاكرة الشاشة: قبل كده كانت
 * `RxStore.medicines` ليستة في الجلسة، فاللي بيتبنى على الصفحة ماكانش بيوصل
 * للتطبيق، وكل جرعة محفوظة كانت بتضيع مع أول خروج.
 */
data class Drug(
    val id: String,
    val name: String,
    val dose: String = "",
    val price: Double = 0.0,
    val active: Boolean = true
)

/**
 * قايمة الأدوية **بالترتيب الأبجدي**، مش بترتيب المستندات.
 *
 * المستودع بيرجّعها بترتيب المعرّفات: `dr_dg1, dr_dg10, dr_dg11, dr_dg2…` — ترتيب
 * مالهوش معنى للدكتور اللي بيدوّر على «Augmentin» في قايمة 60 دوا. الترتيب بيحصل هنا
 * مرة واحدة، فالروشتة والإعدادات بيعرضوا نفس الترتيب.
 *
 * `sortedBy` مستقر، فالدواين اللي اسمهم واحد بيفضلوا بترتيبهم الأصلي (مفيش قفز عشوائي
 * بين الرسمة واللي بعدها). و`lowercase()` مش متأثرة بلغة الجهاز، فـ«Brufen» و«brufen»
 * بيتقارنوا زي بعض.
 */
fun drugsAlphabetical(list: List<Drug>): List<Drug> =
    list.sortedBy { it.name.trim().lowercase() }

/**
 * مصدر البيانات. النسخة الحقيقية بتتكلم مع Firestore، والنسخة التجريبية في الذاكرة
 * عشان البوابة الآلية تمشي المسارات من غير أي كتابة على السحابة الحقيقية.
 */
interface ClinicRepo {
    /**
     * قايمة المرضى للتصفح: الليستة، البحث، والتقارير. محتاجة صلاحية «عرض المرضى»؛
     * اللي معندوش المفتاح بياخد ليستة فاضية، والشاشة بتقول السبب بنفسها.
     */
    fun patients(): List<Patient>

    /**
     * نفس المرضى، بس لاختيار مريض واحد: حجز، روشتة، أو ربط دفعة بمريض.
     * مش تصفح: ده اللي بيخلي المساعد اللي معندهوش «عرض المرضى» يعمل شغله
     * (يحجز ويكتب روشتة) من غير ما يشوف ملفات العيادة كلها.
     * الافتراضي بيرجع نفس `patients()`، فاللي مش فارق معاه مابيتغيرش.
     */
    fun patientsForLookup(): List<Patient> = patients()

    /**
     * هل الحساب ده مسموح له يقرا قايمة المرضى كلها؟
     * `BackupPayload` بيقف على العلم ده: النسخة الاحتياطية بتبني من `patients()`،
     * فحساب مش مسموح له مايبنيش نسخة — **مش** نسخة فاضية. النسخة الفاضية بتتبعت
     * وتنجح وبتلف على درايف وتمسح اللي قبلها، وده أسوأ من إنها ترفض.
     * الافتراضي هنا `true` للـfakes والاختبارات؛ المستودعات الحقيقية بتحطّه بنفسها.
     */
    // الافتراضي مقفول زي المستودع نفسه: أي مستودع جديد يتكتب من غير ما يقرر
    // بيفتح؟ لأ. اللي عايز يفتح بيقولها صريح.
    val canBrowsePatients: Boolean get() = false

    fun patient(id: String): Patient?
    fun bookingsOn(date: LocalDate): List<Booking>

    /** كل الحجوزات — بحث الشاشة بيدوّر في كل الأيام، مش في اليوم المعروض بس. */
    fun bookings(): List<Booking> = emptyList()
    fun followUps(): List<FollowUp>
    fun visitsOf(patientId: String): List<Visit>
    fun paymentsOf(patientId: String): List<Payment>

    /**
     * كل الدفعات، من غير ما تعدي على قايمة المرضى.
     *
     * الشاشة كانت بتبني سطورها من `patients().flatMap { paymentsOf(it.id) }`، فدفعة
     * في الطابور لمريض مش في القايمة (فتحة على نت واقع وكاش فاضي) مالهاش سطر خالص —
     * الطابور شايلها والشاشة مابتوريهاش، والدكتور يسجلها تاني. الأرقام نفسها
     * (`periodTotals`) بتعدي على نفس الباب، فبتطلع صفر في نفس الحالة.
     * الافتراضي بيرجع لنفس الطريق القديم (`patients` + `paymentsOf`) — مش فاضي: المستودعات
     * اللي في التستات مابتعدّلش الدالة دي، ولو الافتراضي فاضي كانت `periodTotals` طلعت
     * صفر في `MoneyRulesTest` و`ReportsMoneyTest` واتنين اتكسروا من غير ما حد يلمسهم.
     * المستودع الحقيقي بيعدّي الدالة دي ويقرا القايمة على طول.
     */
    fun payments(): List<Payment> = patients().flatMap { paymentsOf(it.id) }
    fun services(): List<Service>
    fun expenses(): List<Expense>
    fun supplies(): List<Supply>
    fun prescriptions(): List<Prescription>

    /**
     * حفظ روشتة. كانت الشاشة بتحفظها في الجلسة بس (`RxStore`) وبتقول للدكتور
     * «الروشتة اتحفظت» — وهي مش محفوظة في أي مكان: تختفي مع الخروج ومابتوصلش
     * للسحابة ولا لملف المريض. الدكتور بيسلمها للمريض والعيادة مالهاش سجل بيها.
     */
    fun addPrescription(p: Prescription, notes: String): WriteReceipt =
        WriteReceipt("prescriptions", p.id, WriteState.FAILED)

    /**
     * مسح روشتة — نفس مسار `delPrescription` في الصفحة (`delRec('prescriptions', id)`):
     * بتتشال من السحابة، وبتختفي من قايمة الروشتات ومن تاب الروشتات في ملف المريض.
     * الافتراضي **بيفشل** مش بينجح: مستودع مابيمسحش لازم يقول «ماتمسحتش»، لأن
     * المسح اللي بيقول «اتمسحت» ويسيب السجل بيرجع في أول تحميل — والتطبيق بيبان كداب.
     */
    fun deletePrescription(id: String): WriteReceipt =
        WriteReceipt("prescriptions", id, WriteState.FAILED)

    /**
     * خطوات خطة علاج المريض، مرتّبة زي ما بتتعرض ([planOrdered]).
     *
     * الافتراضي بيرجّع قايمة فاضية — بس الشاشة **مش** بتفترض إنها فاضية لما
     * المستودع مايعرفش الخطة: الكارت بيقول «مفيش خطة علاج مسجلة» على قايمة فاضية
     * فعلًا، زي باقي المجموعات.
     */
    fun planStepsOf(patientId: String): List<PlanStep> = emptyList()

    /**
     * إضافة خطوة للخطة — استبدال بالمعرّف زي كل كتابة في التطبيق، فاللي في الطابور
     * مايتكررش لما النت يرجع.
     *
     * الافتراضي **بيفشل** مش بينجح: مستودع ماعندهوش كتابة خطة لازم يقول «متحفظتش»
     * عشان الكارت مايوريش خطوة اتقال إنها اتحفظت وهي راحت مع أول خروج.
     */
    fun addPlanStep(s: PlanStep): WriteReceipt =
        WriteReceipt("planSteps", s.id, WriteState.FAILED)

    /**
     * تعليم خطوة «تمت» أو ترجيعها. كتابة على الحقلين بس (`done` و`doneAt`) مش
     * استبدال للمستند: الخطوة اللي بتتعلم من جهاز مش بتمسح ملاحظتها من جهاز تاني.
     *
     * الافتراضي بيفشل، زي [addPlanStep].
     */
    fun setPlanStepDone(id: String, done: Boolean, at: Instant): WriteReceipt =
        WriteReceipt("planSteps", id, WriteState.FAILED)

    /**
     * إضافة خدمة لقايمة الأسعار. الافتراضي بيفشل، زي كل كتابة مش متعمولة في المستودع —
     * والاسترجاع بيقول «اتخطى» بدل ما يدّعي إنه كتبها.
     */
    fun addService(sv: Service): WriteReceipt = WriteReceipt("services", sv.id, WriteState.FAILED)

    /** قايمة الأدوية المحفوظة (SPEC 4.12 بند 10) — مجموعة `drugs` في السحابة. */
    fun drugs(): List<Drug> = emptyList()

    /** إضافة دوا للقايمة. الافتراضي بيفشل، زي كل كتابة مش متعمولة في المستودع. */
    fun addDrug(d: Drug): WriteReceipt = WriteReceipt("drugs", d.id, WriteState.FAILED)

    /** تعديل اسم أو جرعة أو سعر أو «متوقف» — `patchRec('drugs', …)` في الصفحة. */
    fun updateDrug(d: Drug): WriteReceipt = WriteReceipt("drugs", d.id, WriteState.FAILED)

    /** مسح دوا من القايمة نهائي من الجهاز ومن السحابة (SPEC 4.9). */
    fun deleteDrug(id: String): WriteReceipt = WriteReceipt("drugs", id, WriteState.FAILED)

    /** الرصيد = الزيارات − المدفوعات − الخصومات. مفيش سالب. */
    fun balance(patientId: String): Double

    /**
     * تعديل بيانات مريض موجود — «تعديل البيانات» في رأس ملف المريض: الاسم والتليفون
     * والعنوان والملاحظة. استبدال بالمعرّف: مريض مش موجود = فشل، مش مريض جديد،
     * لأن الإضافة كانت هتعمل ملف تاني بنفس الاسم وتقسّم زياراته وفلوسه على الاتنين.
     */
    fun updatePatient(p: Patient): WriteReceipt = WriteReceipt("patients", p.id, WriteState.FAILED)

    /**
     * مصروف — مجموعة `expenses` عند الصفحة: `{category, amount, date, note}`.
     * الحقل عندنا اسمه [Expense.type] لكنه بيتكتب `category`، لأن ده اللي الصفحة بتقراه.
     */
    fun addExpense(e: Expense): WriteReceipt = WriteReceipt("expenses", e.id, WriteState.FAILED)

    /**
     * مسح مصروف — نفس مسار `delExpense` في الصفحة (app.js:5122): بيسأل الأول
     * «تحذف المصروف ده؟» وبعدها بيتشال من السحابة. الافتراضي **بيفشل** مش بينجح:
     * مستودع مابيمسحش لازم يقول «ماتمسحش»، مش يقول «اتمسح».
     */
    fun deleteExpense(id: String): WriteReceipt = WriteReceipt("expenses", id, WriteState.FAILED)

    /**
     * أنواع المصروفات اللي الدكتور ضافها بنفسه — `expenseCats` على مستند العيادة
     * (`clinics/main2`)، مش مجموعة. الأنواع الثمانية الثابتة مش هنا: دي في الكود
     * ومابتتشالش (SPEC 4.7).
     */
    fun expenseCats(): List<String> = emptyList()

    fun addExpenseCat(name: String): WriteReceipt =
        WriteReceipt("clinic", "expenseCats", WriteState.FAILED)

    fun removeExpenseCat(name: String): WriteReceipt =
        WriteReceipt("clinic", "expenseCats", WriteState.FAILED)

    fun addPatient(p: Patient): Patient
    /**
     * تغيير حالة حجز — وصل / دخل الكرسي / خلص / إلغاء (و«لم يحضر» بـ cancelKind).
     * استبدال بالمعرّف: حجز مش موجود = فشل، مش حجز جديد.
     */
    fun setBookingStatus(id: String, status: String, cancelKind: String = ""): WriteReceipt =
        WriteReceipt("bookings", id, WriteState.FAILED)

    fun addBooking(b: Booking)

    /**
     * نقل حجز للنهاردة (rollover). الافتراضي بيكتب السجل كامل عن طريق [addBooking]،
     * عشان أي مستودع مايعرفش يعدّل جزئيًا يفضل يشتغل.
     *
     * **FirestoreRepo بتعمل override بـpatch للحقول الخمسة بس**، والفرق مش تفصيلة:
     * الكتابة الكاملة بتمسح أي دفعة أو تعديل حد تاني كتبه على نفس الحجز في نفس اللحظة.
     * والـrollover بيلف كل يوم لوحده، فده مسح صامت بيتكرر كل ليلة.
     */
    fun rollBooking(b: Booking): WriteReceipt {
        addBooking(b)
        return WriteReceipt("bookings", b.id, WriteState.QUEUED)
    }

    /**
     * تعديل حجز موجود — حقول التعديل بس (المريض، الميعاد، الخدمة، السعر، الخصم، الملاحظات).
     * `createdAt` مابيتكتبش عشان التعديل مايمسحش تاريخ إنشاء الحجز، والحالة مابتتلمسش.
     * الافتراضي فشل مش نجاح: مستودع مايعرفش يعدّل لازم يقول «ماتعدلش».
     */
    fun updateBooking(b: Booking): WriteReceipt = WriteReceipt("bookings", b.id, WriteState.FAILED)

    /**
     * تعديل حجز من غير صلاحية «الحسابات»: المريض والميعاد والخدمة والملاحظات — **والفلوس زي ما هي**.
     *
     * المساعد بيقرا الحجز من نسخة بلا فلوس (`BOOKING_BRIEF`)، فالسعر اللي في الفورم عنده صفر.
     * لو التعديل كتب `price`، الكتابة بتمسح سعر الحجز الحقيقي وتخليه صفر على السحابة. القاعدة
     * إن اللي مش شايف الفلوس مايكتبهاش: التعديل ده مابيبعتش `price`/`discount`/`serviceGross`/`items`
     * خالص، فالمستند بيسيب اللي فيه.
     */
    fun updateBookingKeepingMoney(b: Booking): WriteReceipt = updateBooking(b)

    /**
     * سعر الحجز بعد «خلص»: السعر والخصم والإجمالي بس — **من غير ما يلمس البنود ولا الاسم**.
     *
     * ليه مش [updateBooking]: التعديل بيكتب `items` من خدمة واحدة (`FirestoreRepo`)، فحجز
     * بـ٣ خدمات بيتحول لسطر واحد والاسم بيتغيّر. الحساب مش تعديل حجز — بيغيّر الفلوس بس.
     * الصفحة بتحدّث سعر الحجز وقت الحساب (`app.js:7655`)، ومن غير الدالة دي التطبيق بيوري
     * سعر الحجز القديم للأبد — حجز متابعة بـ٠ بيتحاسب ٩٠٠ ويفضل الكارت بيقول ٠ (٢/١).
     *
     * الافتراضي فشل: مستودع مايعرفش يعدّل لازم يقول «ماتعدلش».
     */
    fun settleBookingMoney(id: String, price: Double, discount: Double, gross: Double): WriteReceipt =
        WriteReceipt("bookings", id, WriteState.FAILED)

    fun addPayment(p: Payment): WriteReceipt

    /**
     * تعديل دفعة موجودة في مكانها: المبلغ والطريقة بس.
     * `id` و`date` و`createdAt` و`visitId` و`by` مابتتلمسش — مسح وإعادة تسجيل بتحرّك
     * يوم التحصيل وتكسر ربط الزيارة، فالتعديل كتابة على نفس المستند مش سجل جديد.
     * وكل تعديل بيسيب أثر: `editedAt` و`editedBy`.
     * الافتراضي فشل مش نجاح: مستودع مايعرفش يعدّل لازم يقول «ماتعدلش».
     */
    /**
     * إلغاء دفعة بقرار بعد تعارض: **بتفضل في السجل** بمبلغها ومين سجّلها، وبتخرج من
     * المجاميع بس. مش مسح — المسح بيمسح الدليل.
     */
    fun voidPayment(id: String, by: String): WriteReceipt =
        WriteReceipt("payments", id, WriteState.FAILED)

    fun editPayment(id: String, amount: Double, method: PayMethod): WriteReceipt =
        WriteReceipt("payments", id, WriteState.FAILED)

    /**
     * تعديل مبلغ خصم موجود في مكانه — date وcreatedAt وnote مابتتلمسش،
     * والتعديل بيسيب editedAt/editedBy. الافتراضي فشل مش نجاح.
     */
    fun editDiscount(id: String, amount: Double): WriteReceipt =
        WriteReceipt("discounts", id, WriteState.FAILED)
    fun addVisit(v: Visit)
    fun deletePatient(id: String)

    /**
     * مسح حجز — نفس مسار `deleteBookingNow` في الصفحة (`app.js:3710-3730`):
     * الحجز بيتشال، والمتابعات اللي اتعملت منه بتتشال، لكن المتابعة اللي الحجز جاء منها
     * **بترجع** مستحقة زي ما كانت، والزيارة اللي اتسجلت منه بتفضل (حساب) ويشال منها رقم
     * الحجز بس، والدفعات مابتتلمسش. الافتراضي فشل مش نجاح: مستودع مايعرفش يمسح
     * لازم يقول «ماتمسحش».
     */
    fun deleteBooking(id: String): WriteReceipt = WriteReceipt("bookings", id, WriteState.FAILED)
    /**
     * خصم على حساب المريض — نفس مجموعة `discounts` اللي الصفحة بتكتبها
     * (`{patientId, amount, date, note}` مع `createdAt`).
     *
     * الافتراضي **بيفشل** مش بينجح، نفس قاعدة [deletePayment]: مستودع ماعندهوش كتابة
     * خصم لازم يقول «ماحفظتش»، مش يدّي إيصال بكتابة ماحصلتش.
     */
    fun addDiscount(d: Discount): WriteReceipt = WriteReceipt("discounts", d.id, WriteState.FAILED)

    fun deleteDiscount(id: String): WriteReceipt = WriteReceipt("discounts", id, WriteState.FAILED)

    /** متابعة — مجموعة `followups` عند الصفحة: `{patientId, date, note, everyDays, done, cancelled}`. */
    fun addFollowUp(f: FollowUp): WriteReceipt = WriteReceipt("followups", f.id, WriteState.FAILED)

    /** نفس [rollBooking] للمتابعة: الافتراضي كتابة كاملة، وFirestoreRepo بـpatch. */
    fun rollFollowUp(f: FollowUp): WriteReceipt {
        val r = addFollowUp(f)
        return if (r.state == WriteState.FAILED) r else WriteReceipt("followups", f.id, WriteState.QUEUED)
    }

    // ---------- المستلزمات والاستورات ----------
    // بتتقري عند فتح شاشة المستلزمات بس، مش مع فتح التطبيق: قراءة واحدة لكل شاشة،
    // زي قاعدة الدكتور — مفيش سحب على حصة فايربيز وهو مش واقف على الشاشة.

    fun stores(): List<Store> = emptyList()
    fun storePaysOf(storeId: String): List<StorePay> = emptyList()

    /**
     * **كل** دفعات الاستورات، حتى دفعات استور اتشال.
     *
     * `storePaysOf` بتلف على الاستورات الموجودة، فدفعة استور اتمسح كانت بتختفي من
     * القسم خلاص: مفيش كارت استور تفتح منه سجلها، ومفيش طريق تمسحها، وهي لسه في
     * «المصروفات» وفي حساب الشهر. القارئ الوحيد اللي بيلف على الدفعات نفسها هو ده.
     */
    fun allStorePays(): List<StorePay> = emptyList()

    /** قراءة الاستورات ودفعاتها مرة واحدة. */
    fun loadStores(onDone: (Boolean) -> Unit = {}) = onDone(false)

    fun addStore(s: Store): WriteReceipt = WriteReceipt("stores", s.id, WriteState.FAILED)

    /**
     * مصروف على حساب استور — «مصروف اليوم» في الكارت.
     *
     * **مابيعملش مصروف في «المصروفات»** عن قصد: دفعة الاستور هي الفلوس الخارجة، والمصروف
     * ده هو اللي اتأخر على الدكتور. لو اتحسب في الاتنين كان الحساب عدّ الفلوس مرتين.
     */
    fun addStoreBuy(storeId: String, amount: Double, date: String): WriteReceipt =
        WriteReceipt("stores", storeId, WriteState.FAILED)

    /**
     * دفعة استور = مصروف مربوط بيها، زي `addStorePay` عند الصفحة: بيكتب `storePays`
     * و`expenses` بتصنيف «خامات ومستلزمات»، ويرجّع معرّف المصروف جوه الدفعة.
     * من غير الربط ده الفلوس تتحسب مرتين أو تختفي.
     */
    fun addStorePay(
        storeId: String,
        amount: Double,
        date: String,
        note: String,
        attemptId: String = ""
    ): WriteReceipt = WriteReceipt("storePays", "", WriteState.FAILED)

    /** مسح دفعة الاستور **والمصروف اللي اتعمل معاها** — مصروف بيفضل لوحده فلوس مدفوعة مش حقيقية. */
    fun deleteStorePay(id: String): WriteReceipt = WriteReceipt("storePays", id, WriteState.FAILED)

    /** الطلب اتبعت للاستور: `status = ordered` و`orderedAt`. */
    fun markSupplyOrdered(itemId: String, at: Instant): WriteReceipt =
        WriteReceipt("supplies", itemId, WriteState.FAILED)

    /** نقل بند لاستور تاني. */
    fun setSupplyStore(itemId: String, storeId: String): WriteReceipt =
        WriteReceipt("supplies", itemId, WriteState.FAILED)

    /**
     * إضافة أو تعديل صنف مستلزمات — نفس `supply` عند الصفحة (app.js:5081):
     * استبدال بالمعرّف، والحالة بتتحفظ زي ما هي عند التعديل.
     */
    fun saveSupply(s: Supply): WriteReceipt = WriteReceipt("supplies", s.id, WriteState.FAILED)

    /** مسح صنف — «تشيل «X» من النواقص؟» عند الصفحة (app.js:5085). */
    fun deleteSupply(id: String): WriteReceipt = WriteReceipt("supplies", id, WriteState.FAILED)

    /**
     * مسح استور — الأصناف اللي عليه بتتنقل للاستور التاني قبل المسح
     * (`delStore`، app.js:5097)، فتاريخها مايضيعش.
     */
    fun deleteStore(id: String): WriteReceipt = WriteReceipt("stores", id, WriteState.FAILED)

    /** نص رسالة طلب المستلزمات من مستند العيادة — `supplyTemplate` (SPEC ح11). */
    fun supplyTemplate(): String = ""

    /**
     * حفظ نص رسالة الطلب — حقل `supplyTemplate` على مستند العيادة، زي
     * `patchClinic({supplyTemplate})` عند الصفحة (app.js:5665). الافتراضي بيفشل:
     * مستودع مابيكتبش لازم يقول إنه ماحفظش، مش يبان كأنه حفظ.
     */
    fun saveSupplyTemplate(text: String): WriteReceipt =
        WriteReceipt("clinic", "supplyTemplate", WriteState.FAILED)

    /** حالة البند عند الصفحة: `need` / `ordered` / `arrived`. */
    fun setSupplyStatus(itemId: String, status: String): WriteReceipt =
        WriteReceipt("supplies", itemId, WriteState.FAILED)

    /**
     * تعديل فلوس زيارة موجودة — «تعديل الفلوس».
     *
     * الاستبدال بالمعرّف مقصود: [addVisit] بتضيف، فتصحيح زيارة بالإضافة كان بيحسب
     * الخدمة مرتين ويزحزح كل «الرصيد بعدها» اللي بعده. مفيش زيارة بالمعرّف ده = فشل،
     * مش زيارة جديدة.
     */
    fun setVisitPrice(visitId: String, price: Double, discount: Double): WriteReceipt =
        WriteReceipt("visits", visitId, WriteState.FAILED)

    /**
     * حذف دفعة — بيرجع إيصال، والمرآة بتتشال بنفس اللحظة.
     * الافتراضي **بيفشل** مش بينجح: مستودع ماعندهوش حذف لازم يقول «متحذفتش»،
     * مش يقول «اتمسحت» وهو مابيمسحش حاجة. ده كان بيخلي الشاشة تكدب على الدكتور.
     */
    fun deletePayment(id: String): WriteReceipt = WriteReceipt("payments", id, WriteState.FAILED)

    /** خصومات الحساب — الرصيد بيطرحها زي الصفحة. */
    fun discountsOf(patientId: String): List<Discount> = emptyList()

    /**
     * **كل** الزيارات اللي على الجهاز، من غير ما تعدي على قايمة المرضى.
     *
     * التقارير كانت بتجمع الزيارات بـ`patients().flatMap { visitsOf(it.id) }`: زيارة
     * لمريض مش في القايمة (مريض قديم لسه ملفه ماجاش، أو قايمة مقصورة على الشهر)
     * كانت بتختفي من الإجمالي **من غير ما حد يعرف** — رقم أقل من الحقيقة في صمت.
     * المصدر بقى قايمة الزيارات نفسها، واللي محمّل هو اللي بيتحسب، والفترة اللي مش
     * محمّلة الشاشة بتقول عليها «بيتحمّل» ([com.drbadr.myclinic.core.coversRange]).
     *
     * الافتراضي بيرجع لنفس الطريق القديم: المستودعات اللي في التستات مابتعدّلش
     * الدالة دي، ولو الافتراضي فاضي كانت كل أرقام التقارير طلعت صفر.
     */
    fun visits(): List<Visit> = patients().flatMap { visitsOf(it.id) }

    /** كل الخصومات اللي على الجهاز — نفس سبب [visits]. */
    fun discounts(): List<Discount> = patients().flatMap { discountsOf(it.id) }

    /**
     * حالة كتابة سجل واحد. الافتراضي `FAILED` مش `ACKED`: أي مستودع مابيقلش الحقيقة
     * عن كتابة لازم يبان إنه مش متأكد، مش يبان إنه نجح.
     */
    fun writeState(collection: String, id: String): WriteState = WriteState.FAILED

    /**
     * نفس [writeState] لمجموعة سطور في نداء واحد.
     *
     * الافتراضي بيلف على [writeState] — أي مستودع تاني بيفضل زي ما هو. المستودع اللي
     * بيقرا الطابور من الجهاز بيغلّبها عشان يقراه **مرة واحدة** بدل مرة لكل سطر.
     */
    fun writeStatesOf(collection: String, ids: List<String>): Map<String, WriteState> =
        ids.associateWith { writeState(collection, it) }

    /** إعادة إرسال سجل من الطابور. مستودع ماعندهوش طابور مايدّعيش إنه بيعيد. */
    fun retryWrite(collection: String, id: String): Unit =
        throw UnsupportedOperationException("retryWrite مش متنفذ في المستودع ده")

    /** `overdueDays` من مستند العيادة، والافتراضي 7 (SPEC 4.5). */
    /**
     * الترحيل من السيرفر (١/١). الافتراضي مقفول: العميل بيرحّل بنفسه زي ما كان.
     * اللي بيفتحها هو مستند العيادة (`settings.rolloverOnServer`).
     */
    fun clinicRolloverOnServer(): Boolean = false

    fun clinicOverdueDays(): Long = 7L

    /**
     * بيانات العيادة اللي بتتطبع في الهيدر وبتتكتب في رسالة الواتساب.
     * `null` يعني الحقل مش موجود — والورقة بتشيله، ممنوع نكتب اسم أو رقم من دماغنا.
     */
    fun clinicName(): String? = null
    fun clinicSubtitle(): String? = null
    fun clinicPhone(): String? = null
    fun clinicAddress(): String? = null
    fun clinicHours(): String? = null
}

/**
 * «متابعة مفتوحة» — **تعريف واحد** للاتنين: `Money` والمستودع.
 *
 * القاعدة (SPEC 5.2): المريض اللي لسه بيتابع مش مديون، وميعاد المتابعة مابيفرقش —
 * اللي بيفرق إنها اتقفلت (خلصت أو اتلغت). قبل كده كان فيه تعريفين: واحد بيشترط
 * `due >= today` والتاني لأ، فالمريض كان بيطلع مديون في شاشة ومش مديون في التانية.
 */
fun ClinicRepo.isInFollowUp(patientId: String): Boolean =
    followUps().any { it.patientId == patientId && !it.done && !it.cancelled }

/**
 * سبب رفض الدفعة، أو `null` لو مقبولة. **البوابة هنا، مش في الحوار**: الصفحة والجهاز
 * التاني وإعادة الإرسال كلهم بيكتبوا في نفس المستودع، فالحوار لوحده مش حماية.
 *
 * بترفض: مبلغ مش صالح (صفر، سالب، NaN، فوق السقف)، مريض مش موجود، ودفعة مطابقة
 * (نفس المبلغ ونفس الطريقة) مسجلة النهاردة والحساب خلاص مسدد — ده الضغط مرتين
 * أو تسجيل نفس الدفعة من الحجز ومن ملف المريض، والفلوس كانت بتتحسب مرتين.
 */
fun ClinicRepo.paymentRefusal(p: Payment): String? {
    if (patient(p.patientId) == null) return "المريض مش موجود"
    if (!Money.isValidAmount(p.amount)) {
        return "المبلغ لازم يكون أكبر من صفر وأقل من " + Money.textOf(Money.MAX_PIAASTERS)
    }
    val day = Fmt.date(p.at)
    val same = paymentsOf(p.patientId).firstOrNull {
        it.id != p.id && Fmt.date(it.at) == day && it.method == p.method &&
            Money.piastersOf(it.amount) == Money.piastersOf(p.amount)
    }
    if (same != null && Money(this).balance(p.patientId) <= 0L) {
        return "فيه دفعة " + Money.textOf(Money.piastersOf(p.amount)) + " " + p.method.label +
            " مسجلة النهاردة بالفعل والحساب مسدد — راجع قبل ما تسجل تاني"
    }
    return null
}

/**
 * «تعديل الفلوس» (SPEC 5.5): البنود تفضل زي ما هي، والفرق يتحوّل خصم على الزيارة لو
 * المبلغ الجديد أقل، أو يتزوّد على أول بند لو أكتر. من غير كده `price` بيتغيّر والبنود لأ،
 * والعمود مش بيطابق الكارت: زيارة بصفر اتسعرت 400 كانت بتعرض «الخدمات 0 − خصم 0» جنب 400.
 *
 * **والخصم المخزّن بيتحسب من الاتنين، مش بيتكتب زي ما اتقال** (SPEC 5.10: `price` هو
 * الصافي بعد الخصم، والبنود هي الإجمالي). قبل كده كان بيتخزّن الرقم اللي في خانة الخصم
 * حتى لو السعر الجديد مابقاش = البنود − الخصم، فالمستند نفسه كان بيقول رقمين: القارئ
 * اللي بيقرا الخصم المسجّل (ملف المريض) يشوف 400، والقارئ اللي بيطرح السعر من البنود
 * (`Money`) يشوف 350 — على نفس الزيارة، وعلى نفس الشاشة.
 */
internal fun reprice(v: Visit, price: Double, discount: Double): Visit {
    val net = if (price > 0.0) price else 0.0
    // زيارة مالهاش بنود: مفيش خدمات يتخصم منها حاجة، فالسعر هو الزيارة والخصم صفر.
    if (v.services.isEmpty()) return v.copy(priceOverride = net, discount = 0.0)
    var services = v.services
    var gross = services.sumOf { it.price * it.qty }
    val typed = if (discount > 0.0) discount else 0.0
    val diff = (net + typed) - gross
    if (diff > 0.004) {
        val first = services.first()
        val qty = if (first.qty > 0) first.qty else 1
        services = listOf(first.copy(price = first.price + diff / qty)) + services.drop(1)
        gross = services.sumOf { it.price * it.qty }
    }
    val disc = Math.round((gross - net) * 100.0) / 100.0
    val clipped = when {
        disc < 0.0 -> 0.0
        disc > gross -> gross
        else -> disc
    }
    return v.copy(services = services, priceOverride = net, discount = clipped)
}

/**
 * بيانات مخترعة بالكامل. أي اسم أو رقم هنا مش حقيقي.
 *
 * النسخة دي بتقلّد السحابة في حاجة مهمة: الكتابة **مابتتأكدش على طول**. بترجع
 * `QUEUED` الأول وبعدها `ACKED` بعد جزء من الثانية، زي الطابور الحقيقي. النسخة
 * القديمة كانت بترجع `ACKED` فوراً، فحالة «هيتبعت لما النت يرجع» ماكانتش بتتجرّب
 * أبداً على المحاكي، وأي ترتيب غلط في الشاشة كان بيستخبى ورا تأكيد وهمي.
 */
class DemoRepo(
    private val today: LocalDate = LocalDate.now(),
    // آمن بالعكس: اللي بينسى يمرّرها بياخد منع، مش صلاحية.
    override val canBrowsePatients: Boolean = false
) : ClinicRepo, ClinicInfo {

    private val states = java.util.concurrent.ConcurrentHashMap<String, WriteState>()
    private val acker = java.util.concurrent.Executors.newSingleThreadScheduledExecutor()

    private fun queue(collection: String, id: String) {
        val key = "$collection/$id"
        states[key] = WriteState.QUEUED
        acker.schedule({ states[key] = WriteState.ACKED }, 600, java.util.concurrent.TimeUnit.MILLISECONDS)
    }

    override fun writeState(collection: String, id: String): WriteState =
        states["$collection/$id"] ?: WriteState.ACKED

    /** الحذف في النسخة التجريبية بيحذف بجد، مش بيقول إنه حذف. */
    override fun deletePayment(id: String): WriteReceipt {
        val existed = paymentList.removeAll { it.id == id }
        if (!existed) return WriteReceipt("payments", id, WriteState.FAILED)
        queue("payments", id)
        return WriteReceipt("payments", id, WriteState.QUEUED)
    }

    override fun retryWrite(collection: String, id: String) {
        queue(collection, id)
    }

    private val patientList = mutableListOf(
        // p1 عليه خطة علاج حقيقية: خطوة تمت وتلات لسه — عشان الكارت يبان بنسبة
        // (٢٥٪) في الشاشات واللقطات من غير سحابة، ومحدش يشوف كارت ميت تاني.
        Patient(
            "p1", "أحمد محمود", "01000000001", "ابودره", "",
            plan = listOf(
                PlanStep("pl1", "p1", 36, "s2", "حشو", false, Instant.now().minusSeconds(86400 * 4)),
                PlanStep("pl2", "p1", 46, "s5", "إعادة معالجة", false, Instant.now().minusSeconds(86400 * 4)),
                PlanStep("pl3", "p1", 11, "s3", "تنظيف جير", false, Instant.now().minusSeconds(86400 * 2), note = "بعد ما يخلص الحشو"),
                PlanStep(
                    "pl4", "p1", 26, "s1", "كشف", true,
                    Instant.now().minusSeconds(86400 * 5), Instant.now().minusSeconds(86400 * 5)
                )
            )
        ),
        Patient("p2", "منى سعيد", "01000000002", "دمنهور", ""),
        Patient("p3", "كريم عبد الله", "01000000003", "ابودره", ""),
        Patient("p4", "هدى فتحي", "01000000004", "شبرا", "")
    )
    private val serviceList = mutableListOf(
        Service("s1", "كشف", 50.0),
        Service("s2", "حشو", 400.0),
        Service("s3", "تنظيف جير", 250.0),
        Service("s4", "خلع أطفال", 100.0),
        Service("s5", "إعادة معالجة", 1500.0)
    )
    private val visitList = mutableListOf(
        Visit("v1", "p1", Instant.now().minusSeconds(86400 * 3), listOf(VisitLine("s2", "حشو", 400.0))),
        Visit("v2", "p2", Instant.now().minusSeconds(86400 * 10), listOf(VisitLine("s3", "تنظيف جير", 250.0)))
    )
    private val paymentList = mutableListOf(
        Payment("pay1", "p1", 200.0, PayMethod.CASH, Instant.now().minusSeconds(86400 * 2), "د. محمود"),
        Payment("pay2", "p2", 250.0, PayMethod.INSTAPAY, Instant.now().minusSeconds(86400 * 9), "منى (مساعد)")
    )
    private val bookingList = mutableListOf(
        Booking("b1", "p3", "كريم عبد الله", today, Instant.now(), false, ""),
        Booking("b2", "p4", "هدى فتحي", today, Instant.now(), false, "حساسية")
    )
    private val followUpList = mutableListOf(
        FollowUp("f1", "p1", "أحمد محمود", today.minusDays(2), "مراجعة حشو"),
        FollowUp("f2", "p2", "منى سعيد", today.plusDays(5), "تنظيف تاني")
    )
    private val expenseList = mutableListOf(
        Expense("e1", "مستلزمات", 350.0, Instant.now().minusSeconds(86400), "قفازات"),
        Expense("e2", "كهربا", 600.0, Instant.now().minusSeconds(86400 * 5), "")
    )
    // الأصناف موزّعة على الاستورات زي الواقع: من غير كده الشاشة التجريبية بتفتح
    // كلها تحت «أصناف من غير استور» ومحدش يشوف كارت استور.
    private val supplyList = mutableListOf(
        Supply("sup1", "قفازات", 2, 10, "st1", note = "علبة 100"),
        Supply("sup2", "مخدر", 15, 5, "st1", "ordered", Instant.now().minusSeconds(3600).toString()),
        Supply("sup3", "حشو ضوء", 1, 4, "st2")
    )
    private val rxList = mutableListOf(
        Prescription(
            "rx1", "p1", "أحمد محمود", Instant.now().minusSeconds(86400 * 3),
            listOf(RxLine("Augmentin 1g", "قرص كل 12 ساعة لمدة 5 أيام", 1), RxLine("Brufen 600", "قرص عند اللزوم", 1))
        )
    )

    override fun patients(): List<Patient> =
        if (canBrowsePatients) patientList.toList() else emptyList()

    override fun patientsForLookup(): List<Patient> = patientList.toList()

    override fun patient(id: String): Patient? = patientList.firstOrNull { it.id == id }

    override fun bookingsOn(date: LocalDate): List<Booking> = bookingList.filter { it.date == date }
    override fun bookings(): List<Booking> = bookingList.toList()

    override fun followUps(): List<FollowUp> = followUpList.sortedBy { it.due }

    override fun visitsOf(patientId: String): List<Visit> = visitList.filter { it.patientId == patientId }

    override fun paymentsOf(patientId: String): List<Payment> = paymentList.filter { it.patientId == patientId }
    override fun payments(): List<Payment> = paymentList.toList()

    override fun services(): List<Service> = serviceList.toList()

    override fun expenses(): List<Expense> = expenseList.toList()

    override fun supplies(): List<Supply> = supplyList.toList()

    override fun prescriptions(): List<Prescription> = rxList.toList()

    override fun addPrescription(p: Prescription, notes: String): WriteReceipt {
        rxList.removeAll { it.id == p.id }
        rxList.add(if (p.notes == notes) p else p.copy(notes = notes))
        return WriteReceipt("prescriptions", p.id, WriteState.ACKED)
    }

    override fun deletePrescription(id: String): WriteReceipt {
        val existed = rxList.removeAll { it.id == id }
        if (!existed) return WriteReceipt("prescriptions", id, WriteState.FAILED)
        queue("prescriptions", id)
        return WriteReceipt("prescriptions", id, WriteState.QUEUED)
    }

    override fun planStepsOf(patientId: String): List<PlanStep> =
        planOrdered(patient(patientId)?.plan.orEmpty().map { it.copy(patientId = patientId) })

    override fun addPlanStep(s: PlanStep): WriteReceipt {
        val idx = patientList.indexOfFirst { it.id == s.patientId }
        if (idx < 0) return WriteReceipt("patients", s.patientId, WriteState.FAILED)
        val cur = patientList[idx]
        patientList[idx] = cur.copy(plan = planOrdered(cur.plan.filter { it.id != s.id } + s))
        queue("patients", s.patientId)
        return WriteReceipt("patients", s.patientId, WriteState.QUEUED)
    }

    override fun setPlanStepDone(id: String, done: Boolean, at: Instant): WriteReceipt {
        val idx = patientList.indexOfFirst { p -> p.plan.any { it.id == id } }
        if (idx < 0) return WriteReceipt("patients", "", WriteState.FAILED)
        val cur = patientList[idx]
        patientList[idx] = cur.copy(
            plan = cur.plan.map { if (it.id == id) it.copy(done = done, doneAt = if (done) at else null) else it }
        )
        queue("patients", cur.id)
        return WriteReceipt("patients", cur.id, WriteState.QUEUED)
    }

    /**
     * قايمة أدوية صغيرة في النسخة التجريبية — كفاية إن شاشة الروشتة تفتح بقايمة
     * مش فاضية، والاختبارات تشوف مسار الإضافة والحذف من غير سحابة.
     */
    private val drugList = mutableListOf(
        Drug("dr1", "Augmentin 1g", "قرص كل 12 ساعة لمدة 5 أيام", 0.0, true),
        Drug("dr2", "Brufen 600", "قرص عند اللزوم", 0.0, true),
        Drug("dr3", "Flagyl 500", "", 0.0, false)
    )

    override fun addService(sv: Service): WriteReceipt {
        serviceList.removeAll { it.id == sv.id }
        serviceList.add(sv)
        queue("services", sv.id)
        return WriteReceipt("services", sv.id, WriteState.QUEUED)
    }

    override fun drugs(): List<Drug> = drugList.toList()

    override fun addDrug(d: Drug): WriteReceipt {
        drugList.removeAll { it.id == d.id }
        drugList.add(d)
        queue("drugs", d.id)
        return WriteReceipt("drugs", d.id, WriteState.QUEUED)
    }

    override fun updateDrug(d: Drug): WriteReceipt {
        val idx = drugList.indexOfFirst { it.id == d.id }
        if (idx < 0) return WriteReceipt("drugs", d.id, WriteState.FAILED)
        drugList[idx] = d
        queue("drugs", d.id)
        return WriteReceipt("drugs", d.id, WriteState.QUEUED)
    }

    override fun deleteDrug(id: String): WriteReceipt {
        val existed = drugList.removeAll { it.id == id }
        if (!existed) return WriteReceipt("drugs", id, WriteState.FAILED)
        queue("drugs", id)
        return WriteReceipt("drugs", id, WriteState.QUEUED)
    }

    override fun clinicName(): String = "عيادة تجريبية"
    override fun clinicSubtitle(): String = "أسنان"
    override fun clinicPhone(): String = "01000000000"
    override fun clinicAddress(): String = "عنوان تجريبي"
    override fun clinicHours(): String = "من 4 لـ 10 مساءً"

    private val discountList = mutableListOf<Discount>()

    override fun discountsOf(patientId: String): List<Discount> =
        discountList.filter { it.patientId == patientId }
            .sortedWith(compareBy({ it.date }, { it.createdAt }))

    /**
     * الرصيد = الزيارات − المدفوعات − الخصومات، وممكن يبقى سالب (له) — SPEC 5.2.
     * القص عند صفر كان بيخلي «له 200» يبان «مسدد»، و«بيتابع» صفر في كل الحالات.
     */
    override fun balance(patientId: String): Double {
        val visits = visitList.filter { it.patientId == patientId }.sumOf { it.total }
        // الملغاة مش فلوس — نفس قاعدة المستودع الحقيقي، وإلا نسخة العرض بتقيس رقم
        // الدكتور بيشوفه غلط (الدفعة الملغاة كانت بتقلل الرصيد هنا وبتخرج منه هناك).
        val paid = paymentList.filter { it.patientId == patientId && !it.isVoided }.sumOf { it.amount }
        val discounts = discountList.filter { it.patientId == patientId }.sumOf { it.amount }
        return visits - paid - discounts
    }

    override fun addDiscount(d: Discount): WriteReceipt {
        discountList.removeAll { it.id == d.id }
        discountList.add(d)
        queue("discounts", d.id)
        return WriteReceipt("discounts", d.id, WriteState.QUEUED)
    }

    override fun editDiscount(id: String, amount: Double): WriteReceipt {
        val idx = discountList.indexOfFirst { it.id == id }
        if (idx < 0 || amount <= 0) return WriteReceipt("discounts", id, WriteState.FAILED)
        discountList[idx] = discountList[idx].copy(amount = amount)
        queue("discounts", id)
        return WriteReceipt("discounts", id, WriteState.QUEUED)
    }

    override fun deleteDiscount(id: String): WriteReceipt {
        val existed = discountList.removeAll { it.id == id }
        if (!existed) return WriteReceipt("discounts", id, WriteState.FAILED)
        queue("discounts", id)
        return WriteReceipt("discounts", id, WriteState.QUEUED)
    }

    override fun addFollowUp(f: FollowUp): WriteReceipt {
        val stamped = if ((f.done || f.cancelled) && f.closedAt.isBlank()) f.copy(closedAt = Instant.now().toString()) else f
        followUpList.removeAll { it.id == f.id }
        followUpList.add(stamped)
        queue("followups", f.id)
        return WriteReceipt("followups", f.id, WriteState.QUEUED)
    }

    override fun setVisitPrice(visitId: String, price: Double, discount: Double): WriteReceipt {
        val idx = visitList.indexOfFirst { it.id == visitId }
        if (idx < 0) return WriteReceipt("visits", visitId, WriteState.FAILED)
        visitList[idx] = reprice(visitList[idx], price, discount)
        queue("visits", visitId)
        return WriteReceipt("visits", visitId, WriteState.QUEUED)
    }

    // ---------- المستلزمات والاستورات ----------

    private val storeList = mutableListOf(
        Store("st1", "استور النور", "01000000011", 1200.0),
        Store("st2", "استور الشفاء", "01000000012", 0.0)
    )
    private val storePayList = mutableListOf<StorePay>()

    override fun stores(): List<Store> = storeList.toList()

    override fun storePaysOf(storeId: String): List<StorePay> =
        storePayList.filter { it.storeId == storeId }.sortedBy { it.at }

    override fun allStorePays(): List<StorePay> = storePayList.toList()

    override fun loadStores(onDone: (Boolean) -> Unit) { onDone(true) }

    override fun addStore(s: Store): WriteReceipt {
        storeList.removeAll { it.id == s.id }
        storeList.add(s)
        queue("stores", s.id)
        return WriteReceipt("stores", s.id, WriteState.QUEUED)
    }

    override fun addStoreBuy(storeId: String, amount: Double, date: String): WriteReceipt {
        val store = storeList.firstOrNull { it.id == storeId }
            ?: return WriteReceipt("stores", storeId, WriteState.FAILED)
        if (amount <= 0.0) return WriteReceipt("stores", storeId, WriteState.FAILED)
        val at = runCatching { Instant.parse(date) }.getOrNull() ?: Instant.now()
        val buy = StoreBuy("buy-" + System.currentTimeMillis(), amount, at)
        storeList.removeAll { it.id == storeId }
        storeList.add(Store(store.id, store.name, store.phone, store.opening, store.buys + buy))
        queue("stores", storeId)
        return WriteReceipt("stores", storeId, WriteState.QUEUED)
    }

    override fun saveSupply(s: Supply): WriteReceipt {
        supplyList.removeAll { it.id == s.id }
        supplyList.add(s)
        queue("supplies", s.id)
        return WriteReceipt("supplies", s.id, WriteState.QUEUED)
    }

    override fun deleteSupply(id: String): WriteReceipt {
        val existed = supplyList.removeAll { it.id == id }
        if (!existed) return WriteReceipt("supplies", id, WriteState.FAILED)
        queue("supplies", id)
        return WriteReceipt("supplies", id, WriteState.QUEUED)
    }

    override fun deleteStore(id: String): WriteReceipt {
        val existed = storeList.removeAll { it.id == id }
        if (!existed) return WriteReceipt("stores", id, WriteState.FAILED)
        queue("stores", id)
        return WriteReceipt("stores", id, WriteState.QUEUED)
    }

    private var supplyTemplateText = ""

    override fun supplyTemplate(): String = supplyTemplateText

    override fun saveSupplyTemplate(text: String): WriteReceipt {
        supplyTemplateText = text.trim()
        queue("clinic", "supplyTemplate")
        return WriteReceipt("clinic", "supplyTemplate", WriteState.QUEUED)
    }

    override fun addStorePay(
        storeId: String,
        amount: Double,
        date: String,
        note: String,
        attemptId: String
    ): WriteReceipt {
        val store = storeList.firstOrNull { it.id == storeId }
            ?: return WriteReceipt("storePays", "", WriteState.FAILED)
        if (amount <= 0.0) return WriteReceipt("storePays", "", WriteState.FAILED)
        val now = Instant.now()
        val payId = if (attemptId.isNotBlank()) attemptId else "sp-" + now.toEpochMilli()
        val expId = if (attemptId.isNotBlank()) "ex-" + attemptId else "ex-" + now.toEpochMilli()
        val expNote = "دفعة لاستور ${store.name}" + if (note.isNotBlank()) " — $note" else ""
        storePayList.add(StorePay(payId, storeId, amount, now, note, expId))
        expenseList.add(Expense(expId, FirestoreRepo.SUPPLY_EXPENSE_CAT, amount, now, expNote))
        queue("storePays", payId)
        queue("expenses", expId)
        return WriteReceipt("storePays", payId, WriteState.QUEUED)
    }

    override fun deleteStorePay(id: String): WriteReceipt {
        val pay = storePayList.firstOrNull { it.id == id }
            ?: return WriteReceipt("storePays", id, WriteState.FAILED)
        storePayList.removeAll { it.id == id }
        pay.expenseId?.let { exId -> expenseList.removeAll { it.id == exId } }
        queue("storePays", id)
        return WriteReceipt("storePays", id, WriteState.QUEUED)
    }

    override fun markSupplyOrdered(itemId: String, at: Instant): WriteReceipt {
        val idx = supplyList.indexOfFirst { it.id == itemId }
        if (idx < 0) return WriteReceipt("supplies", itemId, WriteState.FAILED)
        supplyList[idx] = supplyList[idx].copy(status = "ordered", orderedAt = at.toString())
        queue("supplies", itemId)
        return WriteReceipt("supplies", itemId, WriteState.QUEUED)
    }

    override fun setSupplyStore(itemId: String, storeId: String): WriteReceipt {
        val idx = supplyList.indexOfFirst { it.id == itemId }
        if (idx < 0) return WriteReceipt("supplies", itemId, WriteState.FAILED)
        supplyList[idx] = SupplyMove.applied(supplyList[idx], storeId, Instant.now().toString())
        queue("supplies", itemId)
        return WriteReceipt("supplies", itemId, WriteState.QUEUED)
    }

    override fun setSupplyStatus(itemId: String, status: String): WriteReceipt {
        val idx = supplyList.indexOfFirst { it.id == itemId }
        if (idx < 0) return WriteReceipt("supplies", itemId, WriteState.FAILED)
        supplyList[idx] = supplyList[idx].copy(status = status)
        queue("supplies", itemId)
        return WriteReceipt("supplies", itemId, WriteState.QUEUED)
    }

    override fun addPatient(p: Patient): Patient {
        patientList.add(p)
        return p
    }

    override fun updatePatient(p: Patient): WriteReceipt {
        val idx = patientList.indexOfFirst { it.id == p.id }
        if (idx < 0) return WriteReceipt("patients", p.id, WriteState.FAILED)
        patientList[idx] = p
        queue("patients", p.id)
        return WriteReceipt("patients", p.id, WriteState.QUEUED)
    }

    override fun addExpense(e: Expense): WriteReceipt {
        expenseList.removeAll { it.id == e.id }
        expenseList.add(e)
        queue("expenses", e.id)
        return WriteReceipt("expenses", e.id, WriteState.QUEUED)
    }

    /** الحذف في النسخة التجريبية بيحذف بجد، مش بيقول إنه حذف. */
    override fun deleteExpense(id: String): WriteReceipt {
        val existed = expenseList.removeAll { it.id == id }
        if (!existed) return WriteReceipt("expenses", id, WriteState.FAILED)
        queue("expenses", id)
        return WriteReceipt("expenses", id, WriteState.QUEUED)
    }

    /** الأنواع المضافة — في النسخة التجريبية على الجهاز بس، زي باقي بياناتها. */
    private val catList = mutableListOf("أدوات تعقيم")

    override fun expenseCats(): List<String> = catList.toList()

    override fun addExpenseCat(name: String): WriteReceipt {
        val clean = name.trim()
        if (clean.isBlank()) return WriteReceipt("clinic", "expenseCats", WriteState.FAILED)
        if (catList.any { it == clean }) return WriteReceipt("clinic", "expenseCats", WriteState.ACKED)
        catList.add(clean)
        return WriteReceipt("clinic", "expenseCats", WriteState.ACKED)
    }

    override fun removeExpenseCat(name: String): WriteReceipt {
        catList.removeAll { it == name.trim() }
        return WriteReceipt("clinic", "expenseCats", WriteState.ACKED)
    }

    override fun addBooking(b: Booking) {
        bookingList.removeAll { it.id == b.id }
        bookingList.add(b)
        queue("bookings", b.id)
    }

    override fun updateBooking(b: Booking): WriteReceipt {
        val idx = bookingList.indexOfFirst { it.id == b.id }
        if (idx < 0) return WriteReceipt("bookings", b.id, WriteState.FAILED)
        bookingList[idx] = b
        queue("bookings", b.id)
        return WriteReceipt("bookings", b.id, WriteState.QUEUED)
    }

    /** سعر الحجز بعد «خلص» — الفلوس بس، والبنود والاسم زي ما هما. */
    override fun settleBookingMoney(id: String, price: Double, discount: Double, gross: Double): WriteReceipt {
        val idx = bookingList.indexOfFirst { it.id == id }
        if (idx < 0) return WriteReceipt("bookings", id, WriteState.FAILED)
        bookingList[idx] = bookingList[idx].copy(
            price = price, discount = discount, serviceGross = gross, pricePending = false
        )
        queue("bookings", id)
        return WriteReceipt("bookings", id, WriteState.QUEUED)
    }

    override fun setBookingStatus(id: String, status: String, cancelKind: String): WriteReceipt {
        val idx = bookingList.indexOfFirst { it.id == id }
        if (idx < 0) return WriteReceipt("bookings", id, WriteState.FAILED)
        bookingList[idx] = bookingList[idx].copy(status = status, cancelKind = cancelKind)
        queue("bookings", id)
        return WriteReceipt("bookings", id, WriteState.QUEUED)
    }

    override fun addPayment(p: Payment): WriteReceipt {
        paymentRefusal(p)?.let { return WriteReceipt("payments", p.id, WriteState.FAILED) }
        paymentList.removeAll { it.id == p.id }
        paymentList.add(p)
        queue("payments", p.id)
        return WriteReceipt("payments", p.id, WriteState.QUEUED)
    }

    override fun editPayment(id: String, amount: Double, method: PayMethod): WriteReceipt {
        val idx = paymentList.indexOfFirst { it.id == id }
        if (idx < 0 || amount <= 0) return WriteReceipt("payments", id, WriteState.FAILED)
        paymentList[idx] = paymentList[idx].copy(amount = amount, method = method, editedAt = Instant.now())
        queue("payments", id)
        return WriteReceipt("payments", id, WriteState.QUEUED)
    }

    /**
     * الإلغاء بقرار بعد تعارض — بنفس شكل المستودع الحقيقي (`FirestoreRepo.voidPayment`):
     * الدفعة **بتفضل في السجل** بمبلغها ومين سجّلها، وبتخرج من المجاميع بس (`isVoided`)،
     * والكتابة بتحمل وقت الإلغاء ومين ألغى.
     *
     * ليه ده مهم هنا تحديدًا: الواجهة `ClinicRepo.voidPayment` بترجّع FAILED افتراضيًا،
     * و`ConflictResolve.keepSecond` بيلغي الأول وبيوقف لو الإلغاء فشل. من غير الدالة دي
     * نسخة العرض كانت بتقول «مقدرتش» على زر شغال في النسخة الحقيقية — وكل تست على
     * الجهاز بيمرّ على نسخة العرض، فكان بيقيس سلوك مش موجود في التطبيق اللي الدكتور بيستخدمه.
     */
    override fun voidPayment(id: String, by: String): WriteReceipt {
        val idx = paymentList.indexOfFirst { it.id == id }
        if (idx < 0) return WriteReceipt("payments", id, WriteState.FAILED)
        paymentList[idx] = paymentList[idx].copy(voidedAt = Instant.now(), voidedBy = by)
        queue("payments", id)
        return WriteReceipt("payments", id, WriteState.QUEUED)
    }

    override fun addVisit(v: Visit) {
        visitList.add(v)
    }

    /** مسح حجز بالمسار اللي في الصفحة: المتابعة اللي جاء منها بترجع، واللي جوه منه بتتشال. */
    override fun deleteBooking(id: String): WriteReceipt {
        val b = bookingList.firstOrNull { it.id == id }
            ?: return WriteReceipt("bookings", id, WriteState.FAILED)
        // الحجز جاي من متابعة: المتابعة ترجع مستحقة زي ما كانت، مش بتتمسح.
        // القاعدة في `core/BookingDelete.kt` — نفسها اللي `FirestoreRepo` بينادي عليها.
        val fromFollowUp = followUpToRestore(id, b.followUpId, followUpList)
        if (fromFollowUp != null) {
            followUpList[followUpList.indexOf(fromFollowUp)] = restoredFollowUp(fromFollowUp, b.date)
        } else {
            followUpList.removeAll { it.bookingId == id }
        }
        // الزيارة بتفضل (حساب)، ويشال منها رقم الحجز عشان مايفضلش صف بيشاور على ممسوح
        visitList.forEachIndexed { i, v -> if (v.bookingId == id) visitList[i] = v.copy(bookingId = "") }
        bookingList.removeAll { it.id == id }
        queue("bookings", id)
        return WriteReceipt("bookings", id, WriteState.QUEUED)
    }

    override fun deletePatient(id: String) {
        patientList.removeAll { it.id == id }
        visitList.removeAll { it.patientId == id }
        paymentList.removeAll { it.patientId == id }
        bookingList.removeAll { it.patientId == id }
        followUpList.removeAll { it.patientId == id }
        rxList.removeAll { it.patientId == id }
        discountList.removeAll { it.patientId == id }
    }
}

/**
 * اللي بيتكتب على حجز سعره «لسه مش معروف» لما السعر الحقيقي يبقى معروف.
 *
 * `null` = لسه مش معروف (مفيش سعر، أو صفر) — والحجز بيفضل موقوف. الدالة في `core`
 * عشان تتفحص من غير جهاز ولا Firestore.
 */
fun pendingPricePatch(serviceId: String, serviceName: String, price: Double?): Map<String, Any?>? {
    val real = price?.takeIf { it > 0.0 } ?: return null
    return mapOf(
        "price" to real,
        "serviceGross" to real,
        "items" to listOf(
            mapOf("serviceId" to serviceId, "name" to serviceName, "price" to real, "qty" to 1)
        ),
        "pricePending" to false
    )
}

/** التحصيل بيتوقف على السعر: صفر مخفي مش صفر حقيقي. */
fun bookingPriceKnown(b: Booking): Boolean = !b.pricePending
