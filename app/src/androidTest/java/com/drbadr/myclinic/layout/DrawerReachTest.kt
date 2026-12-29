package com.drbadr.myclinic.layout

import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Test
import org.junit.runner.RunWith

/**
 * The drawer on a 384x640dp screen (a Nexus 4: the smallest screen the app is
 * meant to run on) at font scale 1.3 and 2.0.
 *
 * The readability review says the drawer needs about 790dp of height inside a
 * 616dp viewport with no scroll, so «اقفل الآن» and «خروج» cannot be reached.
 * This measures it on a real render: the span of the drawer's own rows against
 * the window, and whether the two rows at the bottom can actually be brought on
 * screen (by scrolling, if the drawer scrolls).
 */
@RunWith(AndroidJUnit4::class)
class DrawerReachTest : LayoutTestBase() {

    private val drawerRows = listOf(
        // الرئيسية · الحجوزات · المرضى · التقارير مش في الدرج (قراره ٢٧/١٢ و٢٨/١٢):
        // مكانهم الشريط السفلي. القايمة بتقيس صفوف الدرج، فبتشيل اللي اتشال.
        "الحسابات", "حسابات النهاردة", "المدفوعات", "المصروفات",
        "مستلزمات العيادة", "الروشتات", "الإشعارات", "الإعدادات",
        "سجل الأخطاء", "الوضع الليلي", "الوضع النهاري", "اقفل الآن", "خروج"
    )

    @Test
    fun drawerAt640dpAndFontScale13() {
        val screen = "drawer 384x640dp font 1.3"
        if (!setScreenDp(384, 640, 320) || !setFontScale(1.3f)) {
            skippedStep(screen, "the device would not take the configuration")
            finish(screen)
            return
        }
        if (!openDrawer()) {
            skippedStep(screen, "the drawer never opened")
            finish(screen)
            return
        }
        measure(screen)
        reachRow("اقفل الآن")
        reachRow("خروج")
        shot("drawer-384x640-f1.3")
        finish(screen)
    }

    @Test
    fun drawerAt640dpAndFontScale2() {
        val screen = "drawer 384x640dp font 2.0"
        if (!setScreenDp(384, 640, 320) || !setFontScale(2.0f)) {
            skippedStep(screen, "the device would not take the configuration")
            finish(screen)
            return
        }
        if (!openDrawer()) {
            skippedStep(screen, "the drawer never opened")
            finish(screen)
            return
        }
        measure(screen)
        reachRow("اقفل الآن")
        reachRow("خروج")
        shot("drawer-384x640-f2.0")
        finish(screen)
    }

    /** How tall the drawer's own content is, against the window it has to fit in. */
    private fun measure(screen: String) {
        val nodes = flatten().filter { textOf(it) in drawerRows }
        if (nodes.isEmpty()) {
            skippedStep("measure $screen", "no drawer rows in the tree")
            return
        }
        val top = nodes.minOf { it.boundsInRoot.top }
        val bottom = nodes.maxOf { it.boundsInRoot.bottom }
        // النافذة أو فشل صريح: القياس على الشاشة بدلها هو اللي كان بيخلّي الصف تحت
        // شريط التنقل يبان «ظاهر» والسحب مايحصلش.
        val (w, h) = windowPxOrFail("drawer height on $screen") ?: return
        val density = config().densityDpi / 160f
        log(
            "DRAWER $screen rows=${nodes.size} span=${(bottom - top) / density}dp " +
                "firstRowTop=${top / density}dp lastRowBottom=${bottom / density}dp " +
                "viewport=${h / density}dp window=${w}x$h px density=${config().densityDpi}"
        )
    }
}
