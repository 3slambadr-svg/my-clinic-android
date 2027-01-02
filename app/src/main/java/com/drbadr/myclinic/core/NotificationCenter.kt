package com.drbadr.myclinic.core

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Rect
import android.graphics.RectF
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.drbadr.myclinic.BuildConfig
import com.drbadr.myclinic.MainActivity
import com.drbadr.myclinic.R

/**
 * المكان الوحيد اللي بيطلع إشعار نظام.
 *
 * ليه مكان واحد: التطبيق كان بيطلع إشعارات من تلات أماكن (خدمة FCM، مزامنة الخلفية،
 * والزرار التجريبي)، وكل واحد بيبني النص بنفسه — فأي تفصيلة خصوصية أو تجميع كانت
 * بتتصلّح في واحد وتنسى في التاني. دلوقتي كلهم بيمروا من هنا.
 *
 * القواعد:
 *  - **النص من [NotifyText] بس.** مفيش حقل بيانات بيتبني في الإشعار، والتفاصيل
 *    بتتسجل في السجل المحلي ([AlertLog]) اللي ورا القفل.
 *  - **قناة لكل نوع** (SPEC 12.7): الحجوزات والدفعات أهمية عالية، وتنبيهات النظام
 *    متوسطة. القناة بتتعمل في `MyClinicApp.onCreate` قبل أي push.
 *  - **مجموعة صريحة + ملخص** (SPEC 12.5): أندرويد 16 بيعمل تجميع تلقائي وبيخلي
 *    التاني صامت، والحجوزات بتيجي ورا بعض في العيادة — فالتجميع بيتكتب هنا.
 *  - **الحدث بيتسجل قبل ما يتحاول يتعرض.** إذن مقفول = الإشعار ماتعرضش، بس الحدث
 *    مايضيعش من السجل.
 *  - نسخة القراءة فقط مابتنبّهش (زي [Notify])، عشان النسختين ما يزعّجوش مرتين.
 */
object NotificationCenter {

    /**
     * **`_v2` مش تسمية شكلية** (عيب الدكتور ٣١/١٢ ٥:٠٣، على جهازين: سطر الفيبريشن
     * بيقول «مقفول»).
     *
     * القنوات القديمة اتكريت **قبل** ما إذن `VIBRATE` يدخل الـmanifest، وأندرويد
     * بيقفل إعدادات القناة بعد إنشائها — فالقنوات اللي على أجهزته قعدت على «اهتزاز
     * مقفول» ومفيش كود يقدر يغيّرها (المستخدم بس من إعدادات النظام). الحل الصح:
     * قنوات جديدة بمعرّف جديد بتتكريت بـ`enableVibration(true)` من أول لحظة،
     * والقديمة بتتمسح بعدها عشان ماتفضلش قناتين في إعدادات الموبايل.
     */
    const val CHANNEL_BOOKINGS = "bookings_v2"
    const val CHANNEL_PAYMENTS = "payments_v2"
    /** **`system_v2`** بنفس السبب: الدكتور طلب (٣١/١٢ ٥:٣٤) «فعّله على جميع الإشعارات»،
     *  وقناة تنبيهات العيادة كانت `DEFAULT` من غير فيبريشن صريح — والقناة اللي على
     *  أجهزته اتكريت خلاص بإعدادها القديم، فمفيش كود يغيّرها. معرّف جديد = إعداد جديد. */
    const val CHANNEL_SYSTEM = "system_v2"

    /**
     * قناة التنبيهات المدفوعة (FCM) — `IMPORTANCE_HIGH`.
     *
     * ليه معرّف جديد و`system_v2` مش اتعدّلت: أهمية القناة بتتقفل بعد إنشائها،
     * و`system_v2` اتكريت `DEFAULT`. الـpush لازم يعدّي الـDoze، وده بيحتاج
     * `HIGH` من أول إنشاء.
     */
    const val CHANNEL_EVENTS = "events_v3"

    /** المعرّفات القديمة — بتتمسح مرة واحدة عند أول إنشاء للجديدة. */
    const val CHANNEL_BOOKINGS_OLD = "bookings"
    const val CHANNEL_PAYMENTS_OLD = "payments"
    const val CHANNEL_SYSTEM_OLD = "system"

    /** المسار اللي الشاشة بتقراه لما الإشعار يتضغط (SPEC 12.8). */
    const val EXTRA_ROUTE = "clinic.route"

    private const val GROUP_EVENTS = "clinic-events"
    private const val GROUP_SYSTEM = "clinic-system"
    private const val PREFS = "clinic_notif_ids"
    private const val K_SEQ = "seq"

    /**
     * كل أحداث العيادة على قناة واحدة عالية الأهمية — نفس القناة اللي الـpush
     * بيستخدمها في الخلفية (`channel_id` في الرسالة). لو الاتنين على قناتين،
     * الدكتور يشوف نفس الحدث بسلوكين حسب التطبيق مفتوح ولا مقفول.
     */
    fun channelFor(kind: String): String = CHANNEL_EVENTS

    fun routeFor(kind: String): String = when (kind) {
        NotifyText.KIND_BOOKING -> "bookings"
        NotifyText.KIND_PAYMENT -> "accounts"
        else -> "notifications"
    }

    /** القنوات بتتعمل مرة واحدة، وقبل أي push — الاسم والأهمية مقفولين بعد الإنشاء. */
    fun ensureChannels(ctx: Context) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val mgr = ctx.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager ?: return
        channel(mgr, CHANNEL_BOOKINGS, "الحجوزات", "حجز جديد — من غير بيانات مريض")
        channel(mgr, CHANNEL_PAYMENTS, "الدفعات", "دفعة جديدة — من غير بيانات مريض")
        channel(mgr, CHANNEL_SYSTEM, "تنبيهات العيادة", "مستلزمات، مديونيات، تقرير اليوم، وحالة النسخ الاحتياطي")
        channel(mgr, CHANNEL_EVENTS, "أحداث العيادة", "حجز، دفعة، تعديل ملف، خصم — عالية الأهمية")
        // **بعد** ما الجديدة اتكريت: القديمة بتتمسح. لو مسحناها قبل، إشعار جاي في
        // اللحظة دي كان هيقع على قناة مش موجودة. والمسح مش بيرجع في التحديث —
        // `createNotificationChannel` مابيعيدش قناة اتشالت بنفس المعرّف بنفس الإعدادات.
        runCatching { mgr.deleteNotificationChannel(CHANNEL_BOOKINGS_OLD) }
        runCatching { mgr.deleteNotificationChannel(CHANNEL_PAYMENTS_OLD) }
        runCatching { mgr.deleteNotificationChannel(CHANNEL_SYSTEM_OLD) }
    }

    private fun channel(mgr: NotificationManager, id: String, name: String, about: String) {
        if (mgr.getNotificationChannel(id) != null) return
        val importance = if (id == CHANNEL_SYSTEM) NotificationManager.IMPORTANCE_DEFAULT
        else NotificationManager.IMPORTANCE_HIGH
        mgr.createNotificationChannel(
            NotificationChannel(id, name, importance).apply {
                description = about
                // **الفيبريشن صريح على كل قنوات التنبيه التلاتة** — الحجوزات والدفعات
                // وتنبيهات العيادة (طلبه ٣١/١٢ ٣:٣٧، وبعده ٥:٣٤: «فعّله على جميع
                // الإشعارات»). كان ماشي على افتراضي أندرويد، وده مايتعوّلش عليه في
                // حاجة الدكتور سأل عنها بالنص.
                //
                // **الاستثناء الوحيد** قناة الخدمة الدايمة (`IMPORTANCE_LOW` في
                // [ClinicLiveService]): شريط ثابت طول اليوم، وهزّه مزعج ومش مفيد —
                // وهي أصلاً مش بتتكريت هنا.
                //
                // **ومهم:** إعدادات القناة بتتقفل بعد إنشائها — التغيير ده بيسري على
                // التثبيتات الجديدة بس، واللي على أجهزته اتكريت خلاص محتاج معرّف جديد.
                enableVibration(true)
                // **قفل الشاشة خاص** (طلب ٢/١): الإشعار اللي النظام بيعرضه والتطبيق
                // مقفول بياخد إعداد القناة ده، مش إعداد الإشعار المحلي. القيمة
                // الافتراضية خاصة أصلاً، والقيمة دي بتقولها بالنص عشان أي حد يقرا
                // الكود مايفترضش إن الفلوس بتتعرض على القفل.
                lockscreenVisibility = Notification.VISIBILITY_PRIVATE
            }
        )
    }

    /**
     * حدث حجز أو دفعة. [log] هي سطور السجل المحلي (اسم ومبلغ)، ولو مش موجودة
     * بيتسجل نفس النص المسموح.
     */
    fun event(
        ctx: Context,
        kind: String,
        by: String,
        log: Pair<String, String>? = null,
        route: String = "",
        tag: String = "",
        openUrl: String = ""
    ) {
        // **الإشعار بيقول إيه اللي حصل ومين ومتى** (قرار الدكتور 28/12 23:34:
        // «كل الاشعارات عوزها تتعرف»). قبل كده كان `NotifyText.forKind` بيبعت
        // «افتح التطبيق للتفاصيل» والاسم والمبلغ محبوسين في السجل المحلي بس.
        // النص التفصيلي هو نفسه اللي `EventDetails` بتبنيه للسجل — مصدر واحد،
        // فالإشعار والسجل مابيفترقوش.
        // **مسار واحد:** التفاصيل بتدخل `NotifyText`، والنص النهائي بيطلع منه —
        // مفيش فرعين ولا نص عام بديل.
        val (title, body) = NotifyText.forKind(kind, by, log)
        AlertLog.record(ctx, title, body)
        // مفيش حاجة تتقال = مفيش إشعار. إشعار فاضي أسوأ من مفيش إشعار.
        if (body.isBlank()) return
        // **تنبيهات الفلوس خاصة على شاشة القفل** (طلب ٢/١ ١٥:٥٢): الدفعة والخصم
        // فيهم مبلغ، والمبلغ ده مش حاجة تبان للي واقف جنب الموبايل. غيرهم (حجز،
        // حدث) بيتعرض على القفل زي ما هو — قراره ٢٨/١٢.
        val money = kind == NotifyText.KIND_PAYMENT
        deliver(
            ctx, channelFor(kind), title, body, route.ifBlank { routeFor(kind) },
            nextId(ctx), money, tag, openUrl
        )
    }

    /**
     * «فيه تحديث» — التنبيه اللي بيتنادى من `UpdateWatch` لما الـpush بيقول إن فيه
     * نسخة أحدث. [label] اسم النسخة (زي «1.0.0 (2390)»)، و[url] رابط التحميل.
     *
     * **الضغطة بتفتح الرابط** لو `https` سليم؛ غير كده بترجع لشاشة الإعدادات (مكان
     * التحديث المعتاد). الرابط بيتفلتر في [PushPayload.link] قبل ما يوصل هنا.
     */
    fun update(ctx: Context, label: String?, url: String?) {
        val name = label.orEmpty().trim()
        val body = if (name.isNotEmpty()) "النسخة الجديدة: " + name else "النسخة الجديدة جاهزة للتنزيل"
        AlertLog.record(ctx, "فيه تحديث جديد", body)
        deliver(
            ctx, CHANNEL_SYSTEM, "فيه تحديث جديد", body, "settings",
            stableId("update:" + body), money = false, tag = "", openUrl = PushPayload.link(url.orEmpty())
        )
    }

    /**
     * تذكير (مستلزمات، مديونية، تقرير، متابعات). [details] سطور السجل المحلي بس،
     * ومابتدخلش في الإشعار. المفتاح [key] ثابت، فإعادة نفس التذكير بتحل محل نفسه.
     */
    fun reminder(
        ctx: Context,
        key: String,
        title: String,
        body: String,
        route: String,
        details: List<Pair<String, String>> = emptyList(),
        money: Boolean = false
    ) {
        if (details.isEmpty()) {
            AlertLog.record(ctx, title, body)
        } else {
            for (line in details) AlertLog.record(ctx, line.first, line.second)
        }
        deliver(ctx, CHANNEL_SYSTEM, title, body, route, stableId(key), money)
    }

    private fun deliver(
        ctx: Context,
        channel: String,
        title: String,
        body: String,
        route: String,
        id: Int,
        money: Boolean = false,
        tag: String = "",
        openUrl: String = ""
    ) {
        if (BuildConfig.READ_ONLY) return
        ensureChannels(ctx)
        if (AlertLog.permissionState(ctx) != 1) return
        // **تنبيه «فيه تحديث» بيفتح الرابط** اللي جه في الرسالة، ولو مفيش رابط
        // بيرجع لمسار التطبيق المعتاد. الرابط بيتفلتر في [PushPayload.link]
        // (`https` بس) قبل ما يوصل هنا.
        val open = PendingIntent.getActivity(
            ctx, id,
            if (openUrl.isNotBlank()) browserFor(openUrl) else openIntent(ctx, route),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val builder = NotificationCompat.Builder(ctx, channel)
            .setSmallIcon(R.drawable.ic_stat_tooth)
            // أيقونة التطبيق الكبيرة (SPEC 12.4، وطلبه 28/12 23:32): نفس الأصل اللي
            // على اللانشر — السنة الدهبي على الأسود — مش مربع أبيض.
            .setLargeIcon(largeIconBitmap(ctx))
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setAutoCancel(true)
            .setContentIntent(open)
            .setOnlyAlertOnce(true)
            // **التفاصيل على شاشة القفل كمان** (قراره 28/12 23:34: «عادي تبان مفيش
            // مشكلة») — **على جهاز المدير بس**. النسخة العامة كانت بتتحط على كل جهاز
            // بلا شرط، فاللي بيقرا نص الإشعار على قفل جهاز المساعد هو نص الدكتور.
            // النص نفسه بقى مفلتر قبل هنا ([Notify] مابياخدش نص جاي من بره لو
            // الجهاز مابيشوفش فلوس)، والقفل بيمشي على نفس القرار.
            .setVisibility(NotificationCompat.VISIBILITY_PRIVATE)
            .setGroup(groupFor(channel))
            .setGroupAlertBehavior(NotificationCompat.GROUP_ALERT_CHILDREN)
        // **النسخة العامة (اللي بتتعرض على شاشة القفل) مابتعملش لتنبيه فيه فلوس.**
        // غير كده الجهاز بيوري النص التفصيلي على القفل، وده كان قراره ٢٨/١٢ للمدير
        // بس. للفلوس: `VISIBILITY_PRIVATE` من غير نسخة عامة = النظام بيوري
        // «محتوى مخفي» بدل الاسم والمبلغ.
        if (!money && NotifyGate.isManager(ctx)) builder.setPublicVersion(publicVersion(ctx, channel, title, body))
        val n = builder.build()
        // **الوسم = معرّف الحدث** (طلب ٢/١): لو نفس الحدث وصل مرتين (الخدمة الحية
        // وFCM)، النظام بيستبدل الإشعار اللي بنفس الوسم بدل ما يكدّس اتنين. الوسم
        // الفاضي معناه «من غير وسم» زي الأول.
        val useTag: String? = if (tag.isBlank()) null else tag
        NotificationManagerCompat.from(ctx).notify(useTag, id, n)
        // الحقيقة اللي الشاشة بتعرضها: إشعار خرج فعلاً.
        NotifyHealth.delivered(ctx)
        summary(ctx, channel, title, body)
    }

    /** ملخص المجموعة: من غيره أندرويد 16 ممكن يخرّس التاني (SPEC 12.5). */
    private fun summary(ctx: Context, channel: String, title: String, body: String) {
        val group = groupFor(channel)
        val s = NotificationCompat.Builder(ctx, channel)
            .setSmallIcon(R.drawable.ic_stat_tooth)
            .setLargeIcon(largeIconBitmap(ctx))
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.InboxStyle().addLine(body))
            .setAutoCancel(true)
            .setVisibility(NotificationCompat.VISIBILITY_PRIVATE)
            .setGroup(group)
            .setGroupSummary(true)
            .setGroupAlertBehavior(NotificationCompat.GROUP_ALERT_CHILDREN)
            .build()
        NotificationManagerCompat.from(ctx).notify(stableId("summary:" + group), s)
    }

    /** الأيقونة الكبيرة بعد ما تترسم — مرة واحدة في عمر العملية. */
    private var iconCache: Bitmap? = null

    /**
     * أيقونة التطبيق نفسها كصورة كبيرة — مرة واحدة وبتتحفظ.
     *
     * **مش `R.mipmap.ic_fg` لوحدها.** دي طبقة الأيقونة الأمامية بس: ضرس ذهبي على
     * شفافية جوه هامش الـ108dp بتاع الأيقونات التكيّفية. قِسنا الأصل: المحتوى
     * 120×123 بكسل جوه 324×324 — الضرس بياخد ~37% من العرض، والباقي فراغ، ومفيش
     * اللوحة السودا اللي على اللانشر. فاللي بيترسم هنا: اللوحة السودا من
     * `@color/ic_bg` (نفس مصدر الأيقونة، مش لون مكتوب بالإيد) والضرس فوقها، وحدود
     * الرسم بتتاخد من قناة الشفافية بدل الهامش، فيبان بحجمه مش نقطة في نص مربع.
     */
    internal fun largeIconBitmap(ctx: Context): Bitmap? {
        iconCache?.let { return it }
        val bmp = runCatching {
            val fg = BitmapFactory.decodeResource(ctx.resources, R.mipmap.ic_fg)
                ?: return@runCatching null
            val size = (64 * ctx.resources.displayMetrics.density).toInt().coerceIn(96, 288)
            val out = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
            val c = Canvas(out)
            val plate = Paint(Paint.ANTI_ALIAS_FLAG)
            plate.color = ContextCompat.getColor(ctx, R.color.ic_bg)
            val corner = size * 0.22f
            c.drawRoundRect(0f, 0f, size.toFloat(), size.toFloat(), corner, corner, plate)
            val ink = inkBounds(fg)
            val room = size * 0.74f
            val k = minOf(room / ink.width(), room / ink.height())
            val w = ink.width() * k
            val h = ink.height() * k
            val left = (size - w) / 2f
            val top = (size - h) / 2f
            val paint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)
            c.drawBitmap(fg, ink, RectF(left, top, left + w, top + h), paint)
            out
        }.getOrNull() ?: return null
        iconCache = bmp
        return bmp
    }

    /** حدود الرسم الفعلية في أصل شفاف: الهامش بيتشال والضرس هو اللي يفضل. */
    private fun inkBounds(bmp: Bitmap): Rect {
        var l = bmp.width
        var t = bmp.height
        var r = -1
        var b = -1
        for (y in 0 until bmp.height) {
            for (x in 0 until bmp.width) {
                if (Color.alpha(bmp.getPixel(x, y)) > 24) {
                    if (x < l) l = x
                    if (x > r) r = x
                    if (y < t) t = y
                    if (y > b) b = y
                }
            }
        }
        return if (r < l || b < t) Rect(0, 0, bmp.width, bmp.height)
        else Rect(l, t, r + 1, b + 1)
    }

    /** نسخة القفل: نفس النص التفصيلي، بنفس القناة والأيقونة. */
    private fun publicVersion(ctx: Context, channel: String, title: String, body: String) =
        NotificationCompat.Builder(ctx, channel)
            .setSmallIcon(R.drawable.ic_stat_tooth)
            .setLargeIcon(largeIconBitmap(ctx))
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .build()

    private fun groupFor(channel: String): String =
        if (channel == CHANNEL_SYSTEM) GROUP_SYSTEM else GROUP_EVENTS

    /**
     * النية اللي بتفتح التطبيق على [route]. **عامة** عشان تتقاس من غير جهاز:
     * `UpdateNoticeTest` بيتأكد إن تنبيه التحديث بيفتح الشاشة الصح، وبناء الـIntent
     * هو اللي بيتقاس، مش الشكل اللي على الشاشة.
     */
    fun openIntent(ctx: Context, route: String): Intent {
        val open = Intent(ctx, MainActivity::class.java)
        open.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP or
            Intent.FLAG_ACTIVITY_CLEAR_TOP
        open.putExtra(EXTRA_ROUTE, route)
        return open
    }

    /** ضغطة تنبيه التحديث: المتصفح على الرابط، من غير أي مسار جوّه التطبيق. */
    private fun browserFor(url: String): Intent =
        Intent(Intent.ACTION_VIEW, Uri.parse(url)).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }

    /** معرّف متزايد ومحفوظ: حدثين ورا بعض ما يمسحوش بعض. */
    private fun nextId(ctx: Context): Int {
        val prefs = ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val seq = (prefs.getInt(K_SEQ, 1000) + 1) % 100000
        prefs.edit().putInt(K_SEQ, seq).apply()
        return 1000 + seq
    }

    /** معرّف ثابت للمفتاح: نفس التذكير بيحل محل نفسه بدل ما يتكرر في الشريط. */
    fun stableId(key: String): Int = 200000 + (key.hashCode() and 0xFFFFF)

    /** قفل الشاشة والشارة: الإشعارات بتتشال لما الحساب يخرج (SPEC 12.6). */
    fun cancelAll(ctx: Context) {
        NotificationManagerCompat.from(ctx).cancelAll()
    }
}
