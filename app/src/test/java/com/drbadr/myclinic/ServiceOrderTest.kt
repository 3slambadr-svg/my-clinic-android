package com.drbadr.myclinic

import com.drbadr.myclinic.core.Service
import com.drbadr.myclinic.core.ServiceOrder
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Test

/**
 * ترتيب الخدمات في التطبيق = ترتيب الصفحة.
 *
 * الدكتور قال بالحرف: «عاوز اسعار الخدمات بنفس الترتيب اللي في الصفحه الويب». الترتيب
 * ده في الصفحة مش محفوظ في البيانات — الصفحة بتفرز بـ`SERVICE_ORDER` + `svcKey` +
 * `svcRank` (`app.js`)، والتطبيق كان بيعرض الخدمات بترتيب المستندات (ترتيب الـid،
 * عشوائي) فكان بيطلع ترتيب مختلف.
 *
 * الاختبار بيقفل الحاجتين:
 *  1. قايمة [ServiceOrder.ORDER] هي نفس قايمة الصفحة بالحرف.
 *  2. خدمات العيادة الحقيقية (٢٢ خدمة، بأسمائها وأرقام `order` بتاعتها زي ما هي في
 *     السحابة) بتطلع بنفس الترتيب اللي الصفحة بتعرضه — والترتيب ده اتأخد من تشغيل
 *     كود الصفحة نفسه على نفس البيانات، مش من راس حد.
 */
class ServiceOrderTest {

    /** نفس `SERVICE_ORDER` في `app.js` — مقفولة هنا عشان ما تتغيرش من غير ما حد ياخد باله. */
    private val pageOrder = listOf(
        "كشف", "اشعه", "حشو ليزر", "ليزر", "حشو نص عصب", "حشو بالاتين",
        "حشو عصب 1", "حشو عصب 2", "حشو عصب 3", "معالجه", "حشو اطفال", "خلع اطفال",
        "خلع عادي", "خلع جراحي", "تركيب بورسلين", "تركيب زركون 1", "تركيب زركون 2",
        "لزق تركيبه", "حافظ مسافه", "دعامه تفصيل", "فتح لاثه", "تنظيف جير",
        "ماده حافظ اسنان", "أخرى (اكتب)"
    )

    /**
     * خدمات العيادة زي ما هي في السحابة يوم 27/12 — **بترتيب المستندات** (اللي كان
     * التطبيق بيعرضه)، ومعاها حقل `order` اللي الصفحة حفظته.
     */
    private val clinic = listOf(
        Service("svc_mx42lfnczupl", "كشف", 50.0, true, 1.0),
        Service("svc_mx42lpodf1xj", "اشعه", 50.0, true, 2.0),
        Service("svc_mx42md5kvrdz", "حشو عصب 1", 1100.0, true, 6.0),
        Service("svc_mx42mkbsdg2s", "حشو عصب 2", 1200.0, true, 7.0),
        Service("svc_mx42mrspngvj", "حشو نص عصب", 900.0, true, 4.0),
        Service("svc_mx42mzy04klf", "معالجه", 1500.0, true, 9.0),
        Service("svc_mx42ni77g9gg", "تركيبه بورسلين", 1000.0, true, 14.0),
        Service("svc_mx42o0wffuwz", "تركيبه زركون 1", 1200.0, true, 15.0),
        Service("svc_mx42o9d9to8r", "تركيبه زركون 2", 1500.0, true, 16.0),
        Service("svc_mx42oo5e8zek", "خلع عادي", 200.0, true, 12.0),
        Service("svc_mx42p29z4o2w", "خلع جراحي", 300.0, true, 13.0),
        Service("svc_mx42pochvhkk", "فتح لاثه", 300.0, true, 20.0),
        Service("svc_mx42q0a7jd6h", "لزق تركيبه", 200.0, true, 17.0),
        Service("svc_mx4t8hnrq4kf", "دعامه تفصيل", 800.0, true, 19.0),
        Service("svc_mx4t8t7b6wii", "حافظ مسافه", 800.0, true, 18.0),
        Service("svc_mx4t96cvevls", "ماده حافظ اسنان", 400.0, true, 22.0),
        Service("svc_mx4tyhd3cegz", "تنظيف جير", 250.0, true, 21.0),
        Service("svc_mx4tyqxsedvn", "حشو اطفال", 600.0, true, 10.0),
        Service("svc_mx4wmcg2teq7", "خلع اطفال", 100.0, true, 11.0),
        Service("svc_mx63v7vlfpk5", "حشو عصب 3", 1500.0, true, 8.0),
        Service("svc_my1s0s2kg8w28", "حشو ليزر", 800.0, true, 3.0),
        Service("svc_svpalatin1", "حشو بالاتين", 700.0, true, 5.0)
    )

    /** نفس الترتيب اللي كود الصفحة طلعه على نفس الـ٢٢ خدمة دول. */
    private val asThePageShowsThem = listOf(
        "كشف", "اشعه", "حشو ليزر", "حشو نص عصب", "حشو بالاتين",
        "حشو عصب 1", "حشو عصب 2", "حشو عصب 3", "معالجه", "حشو اطفال", "خلع اطفال",
        "خلع عادي", "خلع جراحي", "تركيبه بورسلين", "تركيبه زركون 1", "تركيبه زركون 2",
        "لزق تركيبه", "حافظ مسافه", "دعامه تفصيل", "فتح لاثه", "تنظيف جير", "ماده حافظ اسنان"
    )

    @Test
    fun theListIsThePagesList() {
        assertEquals("قايمة الترتيب لازم تفضل نسخة من قايمة الصفحة بالحرف", pageOrder, ServiceOrder.ORDER)
    }

    @Test
    fun theClinicsServicesComeOutInThePagesOrder() {
        val shown = ServiceOrder.ordered(clinic).map { it.name }
        assertEquals(asThePageShowsThem, shown)
    }

    @Test
    fun documentOrderIsNotTheAnswer() {
        // الحراسة الحقيقية: لو الفرز اتشال (رجعت `serviceList.toList()`)، الليسته دي
        // هي اللي هتطلع — والاختبار اللي فوق هيفشل. السطر ده بيقول الفرق صريح.
        assertNotEquals(clinic.map { it.name }, ServiceOrder.ordered(clinic).map { it.name })
    }

    @Test
    fun thePageNamesFindTheClinicNames() {
        // أسماء البيانات مش زي أسماء القايمة حرف بحرف، والفرز بيلاقيها بالتطبيع:
        // الهاء بتتشال، والتاء المربوطة بتبقى هاء وبعدها بتتشال، والهمزة بتتوحد.
        assertEquals(ServiceOrder.key("تركيب بورسلين"), ServiceOrder.key("تركيبه بورسلين"))
        assertEquals(ServiceOrder.key("تركيب زركون 1"), ServiceOrder.key("تركيبه زركون 1"))
        assertEquals(ServiceOrder.key("اشعه"), ServiceOrder.key("اشعة"))
        assertEquals(ServiceOrder.key("معالجه"), ServiceOrder.key("معالجة"))
        assertEquals(ServiceOrder.key("إعادة معالجة"), ServiceOrder.key("اعادة معالجه"))
        // والتشكيل والتطويل مش بيغيّروا المفتاح.
        assertEquals(ServiceOrder.key("كشف"), ServiceOrder.key("كَشْف"))
    }

    @Test
    fun aNameThePageDoesNotKnowFallsBackToItsOrderField() {
        val extra = Service("svc_new", "خدمة جديدة", 100.0, true, 30.0)
        val shown = ServiceOrder.ordered(clinic + extra).map { it.name }
        assertEquals("خدمة جديدة", shown.last())
    }

    @Test
    fun aNameWithNoOrderAtAllGoesLastInDocumentOrder() {
        val a = Service("svc_a", "حاجة أولى", 10.0)
        val b = Service("svc_b", "حاجة تانية", 20.0)
        val shown = ServiceOrder.ordered(clinic + a + b).map { it.name }
        assertEquals(listOf("حاجة أولى", "حاجة تانية"), shown.takeLast(2))
    }
}
