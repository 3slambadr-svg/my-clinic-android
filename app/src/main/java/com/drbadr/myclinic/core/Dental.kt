package com.drbadr.myclinic.core

import java.time.Instant
import kotlin.math.roundToInt

/**
 * خريطة الأسنان وخطة العلاج — الحقل `dental` **جوه مستند المريض** (`patients/{id}`).
 *
 * **ليه جوه المريض ومش مجموعة جديدة:** كل مستند جديد بيتحسب في حصة فايربيج اليومية،
 * والحصة دي اتقفلت على العيادة قبل كده (٢٣/١٢) والتطبيق وقف. خريطة أسنان مريض
 * بتتقري مع ملفه في نفس المستند = صفر قراية زيادة.
 *
 * **وليه `update` مش `set`:** قاعدة فايربيج اللي اتنشرت (البصمة `4cfdcdef…`) بتسمح
 * بتعديل المريض، وأي طلب فيه `dental` لازم معاه صلاحية `dentalEdit`. الطلب اللي
 * بيبعت الحقل ده **لوحده** هو أضيق طلب ممكن: مش بيمسح اسم ولا تليفون ولا ملاحظات،
 * ومابيعيدش كتابة المستند كله — والكتابة على الحقل ده بس هي اللي في [DentalStore].
 *
 * **الملف ده مافيهوش أي حاجة من أندرويد ولا من فايربيج**: الموديل والتسلسل والانحناء
 * كله دوال نضيفة، عشان تتفحص باختبار وحدة من غير جهاز ولا محاكي.
 */

/**
 * حالة السنة — الخمسة اللي في النموذج، ومفتاح كل واحدة هو اللي بيتخزن على السحابة.
 *
 * الحالة اللي بتتقرا ومش من الخمسة دول **مابتتخيلش**: السنة بتتسيب بره الخريطة،
 * وتتعدّ في [DentalRecord.unreadable]، والشاشة تقول «في حالة مش مفهومة» بدل ما ترسم
 * ضرس مريض «سليمة». الصفحة (الويب) مابتقراش الحقل ده أصلاً، فمفيش طرف تاني بيكتب
 * مفاتيح تانية — اللي بيحصل إن مستند اتعدّل بإيد حد أو بنسخة أقدم.
 */
enum class ToothCondition(val key: String, val label: String) {
    HEALTHY("healthy", "سليمة"),
    CARIES("caries", "تسوس"),
    FILLING("filling", "حشو"),
    ROOT("root", "عصب"),
    CROWN("crown", "تركيبة");

    companion object {
        /** `null` = الحالة مش من الخمسة. النداء هو اللي يقرر: يتخطى ويتعدّ، مش يخترع. */
        fun ofKey(key: String?): ToothCondition? {
            val k = key?.trim()?.lowercase() ?: return null
            return entries.firstOrNull { it.key == k }
        }
    }
}

/**
 * عنوان الخطوة اللي بتتولّد من السن — من اسم الحالة اللي الدكتور سجّلها بس، مش علاج
 * مخترع: تسوس → «علاج تسوس»، حشو → «حشو»، عصب → «علاج عصب»، تركيبة → «تركيبة»،
 * ومعاه رقم السن عشان الدكتور يعرف هي على أنهي ضرس من غير ما يفتح الخريطة.
 */
internal fun ToothCondition.planTitle(number: Int): String = when (this) {
    ToothCondition.HEALTHY -> ""
    ToothCondition.CARIES -> "علاج تسوس"
    ToothCondition.FILLING -> "حشو"
    ToothCondition.ROOT -> "علاج عصب"
    ToothCondition.CROWN -> "تركيبة"
} + " سنة " + number

/**
 * سطر في سجل السنة: الحالة اللي بقت كده، ووقت ما بقت، والملاحظة اللي معاها.
 *
 * السجل **بزيادة بس**: مفيش تعديل على سطر قديم ولا مسح. الطبيب بيحتاج يعرف إن الضرس
 * كان تسوس وبقى حشو في يوم معين — ده اللي بيفرق بين «حشو جديد» و«حشو قديم فشل».
 */
data class ToothEvent(val at: Instant, val state: ToothCondition, val note: String = "")

/**
 * سنة واحدة في الخريطة.
 *
 * [note] هي الملاحظة اللي بتظهر في مربع التفاصيل، و[history] كل التغييرات بتواريخها.
 * السنة اللي محدش لمسها مش بتتخزن خالص (مفيش مفتاح ليها في المستند) — الغياب معناه
 * «سليمة ومحدش كتب عليها حاجة»، مش «مش معروف»، وده اللي بيخلي المستند صغير.
 */
data class Tooth(
    val state: ToothCondition = ToothCondition.HEALTHY,
    val note: String = "",
    val history: List<ToothEvent> = emptyList()
) {
    /** سليمة وبدون ملاحظة وسجل = مفيش حاجة تتكتب على السحابة. */
    val isEmpty: Boolean get() = state == ToothCondition.HEALTHY && note.isBlank() && history.isEmpty()
}

/**
 * خطوة في خطة العلاج.
 *
 * [tooth] هو السن اللي الخطوة بتخصه (٠ = خطوة مش مربوطة بسنة، زي «تنظيف عام»)، وهو
 * اللي بيخلي السن يتملى من تحت لفوق على الشاشة لما الخطوة تخلص. [id] ثابت من لحظة
 * الإنشاء عشان تحديد «خلصت» يروح لنفس الخطوة مهما اتغيّر ترتيبها.
 */
data class ToothPlanStep(
    val id: String,
    val title: String,
    val tooth: Int = 0,
    val done: Boolean = false,
    val doneAt: Instant? = null
)

/**
 * خريطة أسنان مريض + خطة علاجه.
 *
 * [updatedAt] و[updatedBy] بيتكتبوا جوه الحقل نفسه (`dental.updatedAt`)، مش على
 * المستند: الطلب بيمس `dental` بس، فمينفعش يكتب `updatedAt` بتاع المريض كله — ده كان
 * هيخلي آخر واحد عدّل ضرس يبان كأنه عدّل بيانات المريض.
 */
data class DentalRecord(
    val teeth: Map<Int, Tooth> = emptyMap(),
    val plan: List<ToothPlanStep> = emptyList(),
    val updatedAt: Instant? = null,
    val updatedBy: String = "",
    /**
     * عدد الحالات اللي اتقرت من المستند ومش مفهومة (حالة مش من الخمسة، أو رقم سن
     * بره الترقيم، أو تاريخ مش مقروء). **مش بيتكتب على السحابة** — ده عدّاد للشاشة،
     * زي `unreadableDates` في المستودع.
     */
    val unreadable: Int = 0
) {

    fun tooth(number: Int): Tooth = teeth[number] ?: Tooth()

    /**
     * تغيير حالة سنة أو ملاحظتها — ويسجل سطر في السجل بتاريخه.
     *
     * مفيش تغيير = مفيش سطر جديد ومفيش كتابة (بترجع نفس النسخة). السن اللي بره
     * الترقيم بيرجع زي ما هو: الكتابة على رقم غلط بتخلق مفتاح مايتقراش في المستند.
     */
    fun withTooth(number: Int, state: ToothCondition, note: String, at: Instant): DentalRecord {
        if (number !in DentalArch.ALL) return this
        val before = tooth(number)
        val clean = note.trim()
        if (before.state == state && before.note == clean) return this
        val after = before.copy(
            state = state,
            note = clean,
            history = before.history + ToothEvent(at = at, state = state, note = clean)
        )
        return copy(teeth = teeth + (number to after), updatedAt = at)
    }

    /** خطوة خلصت أو رجعت — الوقت بيتسجل معاها، والرجوع بيفضّي الوقت. */
    fun withStep(id: String, done: Boolean, at: Instant): DentalRecord {
        val index = plan.indexOfFirst { it.id == id }
        if (index < 0) return this
        val step = plan[index]
        if (step.done == done) return this
        val after = step.copy(done = done, doneAt = if (done) at else null)
        val next = plan.toMutableList()
        next[index] = after
        return copy(plan = next, updatedAt = at)
    }

    /** خطوة جديدة في آخر الخطة. العنوان الفاضي مش خطوة — مش بيتضاف. */
    fun addStep(title: String, at: Instant, tooth: Int = 0, id: String = newId("pl")): DentalRecord {
        val clean = title.trim()
        if (clean.isEmpty()) return this
        val number = if (tooth in DentalArch.ALL) tooth else 0
        return copy(
            plan = plan + ToothPlanStep(id = id, title = clean, tooth = number),
            updatedAt = at
        )
    }

    fun removeStep(id: String): DentalRecord {
        if (plan.none { it.id == id }) return this
        return copy(plan = plan.filterNot { it.id == id })
    }

    /**
     * **خطة العلاج اللي بتتولّد من أسنانه** (قرار الدكتور: «الخطة تتولّد من أسنانه،
     * وفيه زرار أضف خطوة كمان»): كل سن حالته مش «سليمة» ومالوش خطوة مربوطة بيه في
     * الخطة بيطلعله خطوة مربوطة بيه (`tooth = رقمه`).
     *
     * العنوان من اسم الحالة بس ([planTitle]) — مفيش خطوة طبية مخترعة. الخطوة اللي
     * اتخزنت قبل كده (حتى لو اللي كتبها الدكتور بإيده) بتغطي السن، فمفيش تكرار.
     * والخطوة المولّدة ليها `id` ثابت (`auto-18`) عشان «خلصت» تروح لنفس الخطوة.
     */
    fun generatedPlan(): List<ToothPlanStep> {
        val covered = plan.map { it.tooth }.toSet()
        return DentalArch.ALL.mapNotNull { number ->
            val t = teeth[number] ?: return@mapNotNull null
            if (t.state == ToothCondition.HEALTHY || number in covered) return@mapNotNull null
            ToothPlanStep(id = autoId(number), title = t.state.planTitle(number), tooth = number)
        }
    }

    /** الخطة اللي بتتعرض: اللي اتخزنت + اللي بتتولّد من الأسنان. */
    fun withGeneratedPlan(): DentalRecord {
        val generated = generatedPlan()
        if (generated.isEmpty()) return this
        return copy(plan = plan + generated)
    }

    val doneCount: Int get() = plan.count { it.done }

    /** نسبة الخطة اللي خلصت — اللي شريط التقدّم بيرسمها (٠ لما مفيش خطة). */
    val ratio: Float
        get() = if (plan.isEmpty()) 0f else doneCount.toFloat() / plan.size.toFloat()

    /**
     * اللي بيتكتب على السحابة: أرقام الأسنان بس، وكل حالة بمفتاحها، والتواريخ نص ISO
     * (نفس عُرف باقي المستندات). المفاتيح مرتّبة عشان مستندين متساويين يطلعوا نفس
     * البايتات — الفرق بيبان في سجل التعديلات من غير سبب.
     */
    fun toMap(): Map<String, Any> {
        val teethMap = LinkedHashMap<String, Any>()
        teeth.toSortedMap().forEach { (number, t) ->
            if (number !in DentalArch.ALL) return@forEach
            val history = t.history.map { e ->
                val row = LinkedHashMap<String, Any>()
                row["at"] = e.at.toString()
                row["state"] = e.state.key
                row["note"] = e.note
                row
            }
            val entry = LinkedHashMap<String, Any>()
            entry["state"] = t.state.key
            entry["note"] = t.note
            entry["history"] = history
            teethMap[number.toString()] = entry
        }
        val planList = plan.map { s ->
            val row = LinkedHashMap<String, Any>()
            row["id"] = s.id
            row["title"] = s.title
            row["tooth"] = s.tooth
            row["done"] = s.done
            s.doneAt?.let { row["doneAt"] = it.toString() }
            row
        }
        // مفيش قيمة `null` في المستند: الحقل الغايب معناه «مفيش»، والقيمة الفاضية
        // بتتكتب صريحة. ده بيخلي `update` تنفع على الخريطة زي ما هي.
        val out = LinkedHashMap<String, Any>()
        out["teeth"] = teethMap
        out["plan"] = planList
        updatedAt?.let { out["updatedAt"] = it.toString() }
        if (updatedBy.isNotBlank()) out["updatedBy"] = updatedBy
        return out
    }

    /**
     * اللي بيتكتب فعلاً: أرقام الأسنان اللي في الترقيم بس، وعناوين مش فاضية، وسنة
     * الخطوة إما في الترقيم أو صفر. أي حاجة تانية بتتشال قبل الكتابة بدل ما تتخزن
     * كمفتاح المستند مايقدرش يقراه حد تاني.
     */
    fun sanitized(): DentalRecord = copy(
        teeth = teeth.filterKeys { it in DentalArch.ALL },
        plan = plan.mapNotNull { step ->
            val title = step.title.trim()
            if (title.isEmpty()) return@mapNotNull null
            step.copy(title = title, tooth = if (step.tooth in DentalArch.ALL) step.tooth else 0)
        }
    )

    companion object {
        /** اسم الحقل في مستند المريض — مكان واحد يعرفه الكود والفحص. */
        const val FIELD = "dental"

        /** بادئة `id` الخطوة اللي بتتولّد من السن — بيفرقها عن اللي الدكتور كتبها. */
        const val AUTO_ID_PREFIX = "auto-"

        fun autoId(number: Int): String = AUTO_ID_PREFIX + number

        fun isAutoStep(id: String): Boolean = id.startsWith(AUTO_ID_PREFIX)

        val EMPTY = DentalRecord()

        /**
         * مستند أو حقل فاضي → سجل فاضي (مش `null`): مريض لسه مالوش خريطة أسنان
         * حالة عادية جدًا — أول مريض في العيادة. أي حاجة مش مفهومة جواه بتتعدّ في
         * [unreadable] وبتتسيب بره، ومفيش استثناء بيطلع منها.
         */
        fun fromMap(raw: Any?): DentalRecord {
            val map = raw as? Map<*, *> ?: return EMPTY
            var unreadable = 0

            val teeth = LinkedHashMap<Int, Tooth>()
            (map["teeth"] as? Map<*, *>)?.forEach { (key, value) ->
                // أرقام عربية على تليفون بلغته ar-EG: `toIntOrNull` على «١٨» بيرجّع
                // `null`، فالسنة كانت هتتشال من الخريطة على تليفونه هو. `Fmt.latinDigits`
                // بتحوّل الأول (نفس اللي الكشف والفلوس بيعملوه).
                val number = Fmt.latinDigits((key as? String)?.trim() ?: "").toIntOrNull()
                    ?: (key as? Number)?.toInt()
                val entry = value as? Map<*, *>
                if (number == null || number !in DentalArch.ALL || entry == null) {
                    unreadable++
                    return@forEach
                }
                val state = ToothCondition.ofKey(entry["state"] as? String)
                if (state == null) {
                    // حالة مش مفهومة: السنة كلها بتتسيب بره. رسمها «سليمة» كذب على
                    // شاشة طبية، ورسمها بأي لون تاني اختراع.
                    unreadable++
                    return@forEach
                }
                val history = mutableListOf<ToothEvent>()
                (entry["history"] as? List<*>)?.forEach { line ->
                    val row = line as? Map<*, *>
                    val at = instant((row?.get("at") as? String) ?: "")
                    val lineState = ToothCondition.ofKey(row?.get("state") as? String)
                    if (row == null || at == null || lineState == null) {
                        unreadable++
                        return@forEach
                    }
                    history.add(
                        ToothEvent(
                            at = at,
                            state = lineState,
                            note = (row["note"] as? String) ?: ""
                        )
                    )
                }
                teeth[number] = Tooth(
                    state = state,
                    note = (entry["note"] as? String) ?: "",
                    history = history.sortedBy { it.at }
                )
            }

            val plan = mutableListOf<ToothPlanStep>()
            (map["plan"] as? List<*>)?.forEach { line ->
                val row = line as? Map<*, *>
                val id = (row?.get("id") as? String)?.trim() ?: ""
                val title = (row?.get("title") as? String)?.trim() ?: ""
                if (row == null || id.isEmpty() || title.isEmpty()) {
                    unreadable++
                    return@forEach
                }
                val tooth = (row["tooth"] as? Number)?.toInt() ?: 0
                plan.add(
                    ToothPlanStep(
                        id = id,
                        title = title,
                        tooth = if (tooth in DentalArch.ALL) tooth else 0,
                        done = row["done"] == true,
                        doneAt = instant((row["doneAt"] as? String) ?: "")
                    )
                )
            }

            return DentalRecord(
                teeth = teeth,
                plan = plan,
                updatedAt = instant((map["updatedAt"] as? String) ?: ""),
                updatedBy = (map["updatedBy"] as? String) ?: "",
                unreadable = unreadable
            )
        }
    }
}

/**
 * ترتيب الأسنان وانحناء الصف — من النموذج بالحرف، ومكان واحد بس.
 *
 * الترقيم FDI: فوق من ١٨ لـ٢٨، وتحت من ٤٨ لـ٣٨ (يعني ٤٨…٤١ على يمين المريض).
 * الانحناء: `round(((i − 7.5) / 7.5)² × 9)` بالـdp — صفر في نص الصف و٩ في الطرفين،
 * وبإشارة معاكسة في الصف السفلي عشان الصفين يتقابلوا في شكل بيضاوي زي الخريطة.
 */
object DentalArch {

    val UPPER: List<Int> = listOf(18, 17, 16, 15, 14, 13, 12, 11, 21, 22, 23, 24, 25, 26, 27, 28)
    val LOWER: List<Int> = listOf(48, 47, 46, 45, 44, 43, 42, 41, 31, 32, 33, 34, 35, 36, 37, 38)

    /** الـ٣٢ سنة اللي ليها مكان في الخريطة — أي رقم تاني مالوش مكان. */
    val ALL: List<Int> = UPPER + LOWER

    /** انحناء السنة رقم [index] في صفها (٠ في النص، ٩ في الطرفين). */
    fun curve(index: Int): Int {
        val x = (index - 7.5f) / 7.5f
        return (x * x * 9f).roundToInt()
    }

    /** إزاحة الصف بالسنة: موجب فوق، سالب تحت. `null` = السنة مش في الخريطة. */
    fun offsetY(tooth: Int): Int? = when (tooth) {
        in UPPER -> curve(UPPER.indexOf(tooth))
        in LOWER -> -curve(LOWER.indexOf(tooth))
        else -> null
    }
}
