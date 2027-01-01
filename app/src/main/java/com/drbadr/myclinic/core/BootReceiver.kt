package com.drbadr.myclinic.core

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

/**
 * **الإشعارات بعد ما التليفون يتقفل ويتفتح.**
 *
 * الخدمة `START_STICKY`، بس ده بيغطي إن النظام يقتلها وهي شغالة — مش إن التليفون
 * يتقفل. بعد إعادة التشغيل مفيش حاجة بتشغّل الخدمة، فمفيش مستمع، فمفيش إشعارات
 * لحد ما الدكتور يفتح التطبيق بنفسه. وده بالظبط اللي بيخلي «الإشعارات مش شغالة»
 * يتكرر كل صبح.
 *
 * المستقبل ده بيرجّع الخدمة (واللي فيها بيرجّع المستمع) من غير ما حد يفتح حاجة.
 * `MY_PACKAGE_REPLACED` بيغطي نفس الحالة لما النسخة تتحدّث.
 */
class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        when (intent.action) {
            Intent.ACTION_BOOT_COMPLETED,
            Intent.ACTION_MY_PACKAGE_REPLACED,
            // **بنقول للخدمة مين اللي طلبها** (١/١): لو النظام رفض التشغيل (سقف الست
            // ساعات، أو نوع مش مسموح من البوت)، الرفض بيتسجل باسم الحالة دي في السجل
            // وفي شاشة الإشعارات — مش بيتبلع في صمت زي قبل كده.
            Intent.ACTION_USER_UNLOCKED -> ClinicLiveService.start(context, intent.action.orEmpty())
        }
    }
}
