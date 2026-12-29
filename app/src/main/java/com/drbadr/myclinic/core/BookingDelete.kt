package com.drbadr.myclinic.core

import java.time.LocalDate

/**
 * مسح حجز جاي من متابعة: المتابعة ترجع لقايمتها **مستحقة زي ما كانت**.
 *
 * الجملة دي مكتوبة في حوار المسح اللي الدكتور بيقراه، فالمعنى بتاعها هو العقد:
 * «زي ما كانت» = التاريخ اللي كانت مستحقة فيه قبل «حضر» يقدّمها، مش تاريخ الحجز.
 * مريض جاي متأخر يومين كان هياخد متابعته متأخرة يومين، والحوار كان هيبقى كذب.
 *
 * الصفحة بتدور على المتابعة من ناحية الحجز (`fromFollowup`)، والتطبيق كان بيدور
 * بالرابط العكسي بس (`followups[].bookingId`) — وهو حقل «حضر» مابيكتبهوش، فالمتابعة
 * كانت تفضل مقدّمة والحجز يتمسح: الوعد مكسور بصمت.
 *
 * القاعدة هنا **مرة واحدة**، و`FirestoreRepo` و`DemoRepo` الاتنين بينادوا عليها —
 * مش نسختين لازم يتفقوا.
 */
fun followUpToRestore(
    bookingId: String,
    fromFollowUp: String?,
    followUps: List<FollowUp>,
): FollowUp? {
    val byId = fromFollowUp?.takeIf { it.isNotBlank() }
        ?.let { fid -> followUps.firstOrNull { it.id == fid } }
    if (byId != null) return byId
    return followUps.firstOrNull { it.bookingId == bookingId }
}

/**
 * المتابعة في حالتها المستحقة بعد ما الحجز اللي جاء منها اتمسح.
 *
 * [origDate] هو تاريخها الأصلي اللي «حضر» بيختمه قبل أول تقديم. لو مش متسجل — وده حال
 * كل متابعة اتحضرت قبل ما الختم يتكتب — بترجع على [bookingDate]، يعني سلوك النهاردة
 * بالحرف بدل تاريخ مخترع.
 */
fun restoredFollowUp(
    f: FollowUp,
    bookingDate: LocalDate,
    origDate: LocalDate? = f.origDate,
): FollowUp = f.copy(
    // **بترجع بتاريخ النهاردة** (قراره ٢٩/١٢: «يرجع تاني للمتابعات من جديد وأنا
    // أحضره»). كانت بترجع بأصلها، فمتابعة أصلها ٢٦/١٢ كانت بتنزل تحت «متأخرة» —
    // بعيدة عن عينه، وهو مستنيها قدامه في نفس القايمة اللي بيدوس فيها.
    //
    // والأصل مابيضيعش: `origDate` بيفضل على المتابعة، وبيبان في سطر «الميعاد الأصلي»
    // على الكارت. يعني التاريخ القديم معلومة، مش مكان.
    due = bookingDate,
    origDate = origDate ?: f.origDate,
    prevDate = origDate ?: f.origDate,
    done = false,
    cancelled = false,
    bookingId = "",
)
