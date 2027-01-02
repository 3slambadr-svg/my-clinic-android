import org.gradle.api.tasks.Optional
import org.gradle.api.tasks.PathSensitive
import org.gradle.api.tasks.PathSensitivity

/** عدد الكوميتات على الفرع — رقم بيتزايد لوحده مع كل كوميت. */
fun gitCommitCount(): Int = try {
    val p = ProcessBuilder("git", "rev-list", "--count", "HEAD")
        .directory(rootDir)
        .redirectErrorStream(true)
        .start()
    val out = p.inputStream.bufferedReader().readText().trim()
    p.waitFor()
    out.toIntOrNull() ?: 1
} catch (e: Exception) {
    1
}

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
}

android {
    namespace = "com.drbadr.myclinic"
    compileSdk = 35

    // إعدادات Firebase بتيجي من local.properties أو متغيرات البيئة — **مش** من الريبو.
    // الريبو عام، فمفيش مفتاح ولا project id مكتوب فيه. لو مفيش إعدادات، التطبيق بيشتغل
    // على البيانات التجريبية (demo) وكل حاجة تفضل شغالة.
    val fbApiKey = (project.findProperty("MYCLINIC_FB_API_KEY") as String?)
        ?: System.getenv("MYCLINIC_FB_API_KEY") ?: ""
    val fbProjectId = (project.findProperty("MYCLINIC_FB_PROJECT_ID") as String?)
        ?: System.getenv("MYCLINIC_FB_PROJECT_ID") ?: ""
    val fbAppId = (project.findProperty("MYCLINIC_FB_APP_ID") as String?)
        ?: System.getenv("MYCLINIC_FB_APP_ID") ?: ""

    // **بابين للاختبار بس، والافتراضي هو الحقيقي.** السايكل القديم→الجديد لازم يتجرّب
    // من غير ما حد ياخد بايت من `/dl`: بنبني نسختين برقمين مصطنعين (٤٩٩ و٥٠٠) وبمسار
    // ملف تجريبي. من غير الخواص دي، الرقم = عدد الكوميتات والمسار = أصل `/dl` نفسه.
    val forcedVcode: Int? = (project.findProperty("vcode") as String?)?.toIntOrNull()
    val updateManifest: String = (project.findProperty("updateManifest") as String?)
        ?: "https://3slambadr-svg.github.io/clinic-app/download/app-version.json"

    // **مفتاح توقيع واحد ثابت.** كل نسخة بتوصل تليفونه لازم تكون موقّعة بنفس المفتاح،
    // وإلا مفيش نسخة تتركب فوق اللي قبلها غير بمسح — والمسح بيمسح الطابور اللي لسه
    // ما وصلش للسحابة. والـSHA-1 بتاع المفتاح ده هو اللي متسجل في جوجل لدرايف.
    // المفتاح بييجي من متغير بيئة (من secret في الـworkflow)، ومفيش ملف في الريبو.
    // لو مش موجود — جهاز مطوّر أو بناء من غير السر — بنرجع لتوقيع debug والبناء بيكمّل.
    val ciKeyStore = System.getenv("MYCLINIC_KEYSTORE")?.let { file(it) }
    val hasCiKey = ciKeyStore != null && ciKeyStore.exists()

    signingConfigs {
        if (hasCiKey) {
            create("clinicKey") {
                storeFile = ciKeyStore
                storePassword = System.getenv("MYCLINIC_KEYSTORE_PASSWORD")
                keyAlias = System.getenv("MYCLINIC_KEY_ALIAS")
                keyPassword = System.getenv("MYCLINIC_KEY_PASSWORD")
                enableV1Signing = true
                enableV2Signing = true
            }
        }
    }

    defaultConfig {
        applicationId = "com.drbadr.myclinic"
        minSdk = 26
        targetSdk = 35
        // **`versionCode` بيتغيّر مع كل بيلد** — من غيره التحديث من جوّه التطبيق ما
        // بيشتغلش أبدًا: كل نسخة بتحمل ١، والتطبيق بيشوف كل حاجة «زي اللي عندي».
        // الرقم = عدد الكوميتات على الفرع (تراكمي، ومش بيتكرر). `ship-apk.sh` بيرفض
        // تسليم رقمه أقل من المنشور، فالحارس على الريباس في التسليم مش هنا.
        versionCode = forcedVcode ?: gitCommitCount()
        // **رقم النسخة بيقول أي بيلد بالظبط** — `DeviceRegistry` بيكتب `appVersion` في
        // السحابة، ولما كل النسخ تقول «1.0.0» محدش يعرف محمود على أنهي واحدة. الرقم
        // اللي في القوس هو نفسه `versionCode`، فاللي في السحابة يتطابق مع اللي في الـAPK.
        versionName = "1.0.0 (" + (forcedVcode ?: gitCommitCount()) + ")"
        // مسار ملف التحديث اللي التطبيق بيقراه — نفس القيمة اللي فوق، مقروءة من الكود.
        buildConfigField("String", "UPDATE_MANIFEST", "\"" + updateManifest + "\"")
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        // اختبارات الجهاز بتتبني على demo، مش على debug. debug بيحمل مفاتيح
        // السحابة الحقيقية، واختبار بيكتب على مشروع الدكتور مش اختبار — ده حادث.
        // من غير السطر ده مفيش مهام connectedDemo* أصلاً (الافتراضي debug).
        testBuildType = "demo"
    }

    buildTypes {
        debug {
            buildConfigField("boolean", "DEMO_MODE", "false")
            buildConfigField("String", "FB_API_KEY", "\"$fbApiKey\"")
            buildConfigField("String", "FB_PROJECT_ID", "\"$fbProjectId\"")
            buildConfigField("String", "FB_APP_ID", "\"$fbAppId\"")
            buildConfigField("String", "DEMO_PASSWORD", "\"\"")
            buildConfigField("String", "CLINIC_PATH", "\"clinics/main2\"")
            // البناء العادي بيكتب. العلم ده بيخلي المستودع نفسه يرفض الكتابة في `readonly`.
            buildConfigField("boolean", "READ_ONLY", "false")
        }
        // نسخة التشغيل الآلي: بيانات مخترعة على الجهاز، عشان البوابة تقدر تمشي المسارات
        // من غير أي كتابة على السحابة الحقيقية.
        create("demo") {
            initWith(getByName("debug"))
            applicationIdSuffix = ".demo"
            versionNameSuffix = "-demo"
            buildConfigField("boolean", "DEMO_MODE", "true")
            // نكهة الاختبار ممنوع فيها أي إعداد سحابة حقيقي — ده اللي بيضمن إن
            // تشغيل البوابة مايلمسش بيانات العيادة الحقيقية.
            buildConfigField("String", "FB_API_KEY", "\"\"")
            buildConfigField("String", "FB_PROJECT_ID", "\"\"")
            buildConfigField("String", "FB_APP_ID", "\"\"")
            // باسورد نسخة العرض بس: موثّق في docs/ACCEPTANCE.md، ومالوش أي علاقة
            // بحساب الدكتور. النسخة دي مالهاش مفاتيح سحابة فمستحيل توصل للمشروع الحقيقي.
            buildConfigField("String", "DEMO_PASSWORD", "\"test1234\"")
            buildConfigField("boolean", "READ_ONLY", "false")
            // مسار منفصل حتى في الوهمي: لو حد شغّل النسخة دي على مفاتيح حقيقية بالغلط،
            // مش هتوصل لبيانات العيادة.
            buildConfigField("String", "CLINIC_PATH", "\"clinics/demo\"")
            matchingFallbacks += listOf("debug")
        }
        // نسخة القراءة فقط: نفس مفاتيح السحابة الحقيقية زي debug، وكل كتابة مرفوضة جوه
        // المستودع (FirestoreRepo) مش مخفية في الشاشة. دي النسخة اللي تتحط على تليفونه
        // الأول: بيشوف مرضاه وحجوزاته ومدفوعاته الحقيقية، ومستحيل يكتب حاجة عليها.
        // النسخة التجريبية (demo) مالهاش أي علاقة بالبناء ده ومابتتغيرش.
        create("readonly") {
            initWith(getByName("debug"))
            // معرّف تطبيق مختلف: النسخة دي بتتركب **جنب** التطبيق اللي على تليفونه، مش فوقه.
            // نفس المعرّف كان معناه إن أندرويد يرفض التركيب (توقيع مختلف) أو يطلب مسح
            // التطبيق القديم — والمسح بيمسح اللقطات المحلية والطابور اللي لسه ما وصلش للسحابة.
            // معرّف مختلف = بيانات وطابور وعالمين منفصلين.
            applicationIdSuffix = ".readonly"
            versionNameSuffix = "-readonly"
            buildConfigField("boolean", "READ_ONLY", "true")
            buildConfigField("String", "FB_API_KEY", "\"$fbApiKey\"")
            buildConfigField("String", "FB_PROJECT_ID", "\"$fbProjectId\"")
            buildConfigField("String", "FB_APP_ID", "\"$fbAppId\"")
            buildConfigField("String", "DEMO_PASSWORD", "\"\"")
            buildConfigField("String", "CLINIC_PATH", "\"clinics/main2\"")
            matchingFallbacks += listOf("debug")
        }
        // النسخة اللي بتشتغل في العيادة: مفاتيح السحابة الحقيقية، **وبتكتب**.
        // قبل كده مكانش في المستودع نسخة واحدة بتكتب على بيانات حقيقية: readonly بترفض
        // كل كتابة، وdemo على بيانات مخترعة، وdebug بنفس معرّف التطبيق القديم (مستحيل
        // تتركب جنبه). النسخة دي بمعرّف مختلف، فبتتركب جنب التطبيق القديم، وبتكتب على
        // نفس مشروع Firebase بنفس حساب الدكتور.
        create("clinic") {
            initWith(getByName("debug"))
            applicationIdSuffix = ".clinic"
            versionNameSuffix = "-clinic"
            // **التوقيع والفلاج حاجتين مستقلتين، والنسخة دي بتتسلّم لناس حقيقية.**
            // `initWith(debug)` بياخد `isDebuggable = true` معاه: أي جهاز عليه ADB
            // مرخّص يقدر يتعلّق بالعملية ويقرا بيانات المرضى اللي في الذاكرة. التوقيع
            // بـdebug مالوش علاقة — ده بيقول مين بنى، مش بيفتح العملية. فبنسيب
            // التوقيع بمفتاح واحد ثابت (فوق)، والفلاج بيتقفل هنا.
            isDebuggable = false
            signingConfig = if (hasCiKey) signingConfigs.getByName("clinicKey")
                            else signingConfigs.getByName("debug")
            buildConfigField("boolean", "DEMO_MODE", "false")
            buildConfigField("boolean", "READ_ONLY", "false")
            buildConfigField("String", "FB_API_KEY", "\"$fbApiKey\"")
            buildConfigField("String", "FB_PROJECT_ID", "\"$fbProjectId\"")
            buildConfigField("String", "FB_APP_ID", "\"$fbAppId\"")
            buildConfigField("String", "DEMO_PASSWORD", "\"\"")
            buildConfigField("String", "CLINIC_PATH", "\"clinics/main2\"")
            matchingFallbacks += listOf("debug")
        }
        // **نسخة القياس (`probe`)** — للاختبار الآلي بس، ومش بتتسلّم لحد.
        //
        // نفس مفاتيح السحابة الحقيقية، بس على مسار تاني (`clinics/probe`): أي حجز أو
        // دفعة تجريبية في التست بتتكتب في عيادة فاضية منفصلة، ومستحيل تلمس مرضى أو
        // فلوس الدكتور. معرّف تطبيق مختلف فبتتركب جنب التطبيق الحقيقي على نفس الجهاز.
        create("probe") {
            initWith(getByName("debug"))
            applicationIdSuffix = ".probe"
            versionNameSuffix = "-probe"
            buildConfigField("boolean", "DEMO_MODE", "false")
            buildConfigField("boolean", "READ_ONLY", "false")
            buildConfigField("String", "FB_API_KEY", "\"$fbApiKey\"")
            buildConfigField("String", "FB_PROJECT_ID", "\"$fbProjectId\"")
            buildConfigField("String", "FB_APP_ID", "\"$fbAppId\"")
            buildConfigField("String", "DEMO_PASSWORD", "\"\"")
            buildConfigField("String", "CLINIC_PATH", "\"clinics/probe\"")
            matchingFallbacks += listOf("debug")
        }
        release {
            isMinifyEnabled = false
            buildConfigField("boolean", "DEMO_MODE", "false")
            buildConfigField("boolean", "READ_ONLY", "false")
            buildConfigField("String", "FB_API_KEY", "\"$fbApiKey\"")
            buildConfigField("String", "FB_PROJECT_ID", "\"$fbProjectId\"")
            buildConfigField("String", "FB_APP_ID", "\"$fbAppId\"")
            buildConfigField("String", "DEMO_PASSWORD", "\"\"")
            buildConfigField("String", "CLINIC_PATH", "\"clinics/main2\"")
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    kotlinOptions {
        jvmTarget = "17"
    }

    buildFeatures {
        compose = true
        buildConfig = true
    }

    packaging {
        resources.excludes += "/META-INF/{AL2.0,LGPL2.1}"
    }

    testOptions {
        unitTests.isIncludeAndroidResources = true
        // **روبوليكتريك بينزّل `android-all` وقت التشغيل، مش عن طريق Gradle**،
        // فكان بيتضرب بـ429 من repo1.maven.org لوحده (٢ يناير ٢٠٢٧: ١٣٥ تست وقعوا
        // بـ«Failed to fetch maven artifact org.robolectric:android-all-instrumented»).
        // الخاصية دي بتوجّه التنزيل للمرآة نفسها اللي Gradle بيستخدمها.
        unitTests.all {
            it.systemProperty(
                "robolectric.dependency.repo.url",
                "https://maven-central.storage-download.googleapis.com/maven2/"
            )
        }
    }
}

/**
 * ليه السطر ده موجود: الـ workflow بتاع CI بينده `./gradlew assembleDemo` وبس، وملف الـ
 * workflow مش بيتعدل من توكن مالوش صلاحية workflow. فبدل ما نسيب نسخة `readonly` عمرها
 * ما اتجمعت في CI، بنخليها تبني مع المهمة اللي الـ workflow بينده عليها أصلاً: لو وقفت
 * عن التجميع، الـ job بيفشل في دقيقتين بدل ما نصدّق بناء عمره ما اتجمع.
 * ماتشيلهوش على إنه زيادة.
 */
// tasks.named() بيتنفذ وقت الإعداد، و AGP بتعمل مهمة assembleDemo بعد كده، فبترمي
// "Task with name 'assembleDemo' not found" (حصلت فعلًا في run 51546750272).
// matching().configureEach بتستنى المهمة تظهر، وبعدها تربطها.
tasks.matching { it.name == "assembleDemo" }.configureEach { dependsOn("assembleReadonly") }

dependencies {
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.activity.compose)
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.biometric)
    implementation(libs.androidx.security.crypto)
    implementation(platform(libs.firebase.bom))
    implementation(libs.firebase.auth)
    implementation(libs.firebase.firestore)
    implementation(libs.firebase.messaging)
    implementation(libs.coroutines.android)
    implementation(libs.coroutines.play.services)
    implementation(libs.androidx.work.runtime.ktx)
    implementation(libs.play.services.auth)

    testImplementation(libs.junit)
    testImplementation(libs.robolectric)

    // اختبارات على جهاز حقيقي/إيميوليتور. من غير السطرين دول الـ lane بيمشي
    // ومالوش أي اختبار يشغّله — إيميوليتور بيصوّر بس.
    androidTestImplementation("androidx.test.ext:junit:1.2.1")
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation("androidx.compose.ui:ui-test-junit4")
    // التثبيت الفعلي: النسخة بتتحسم من الكتالوج بدل ما تيجي transitive بنسخة
    // مااتحلّش، واللين كان بيفشل على processDemoAndroidTestManifest قبل الكومبايل.
    androidTestImplementation(libs.coroutines.test)
    // createComposeRule() محتاج الـ manifest ده عشان يلاقي Activity يشغّلها.
    // الاختبارات بتشتغل على demo، فلازم demoImplementation — debugImplementation
    // لوحدها مابتوصلهاش.
    // بصيغة النص مش الـ accessor: build type اسمه demo متعرّف في نفس الملف،
    // فالـ accessor بتاعه مش موجود وقت تجميع السكربت (Unresolved reference: demoImplementation).
    "demoImplementation"("androidx.compose.ui:ui-test-manifest")
    "debugImplementation"("androidx.compose.ui:ui-test-manifest")
}

// ---------------------------------------------------------------------------------------
// كل فئة @RunWith(RobolectricTestRunner) مابتبدأش لو الأرتيفاكت ماجاش من Maven: التقرير
// بيطلع من غيرها، وعدّاد التيستات (C02 في acceptance) بيفضل يعدّي عشان فئات تانية اشتغلت.
// المهمة دي بتسأل عن كل فئة بعينها بعد التيستات. مربوطة على withType<Test> مش على `test`
// المجمّعة: اللي بينده هنا هو testDemoUnitTest، و`test` مش بيتنادى في المسار ده أصلاً.
val robolectricClassesRan = tasks.register("robolectricClassesRan") {
    group = "verification"
    description = "كل فئة Robolectric في src/test لازم يكون لها ملف نتيجة — مش بس عدّاد تيستات"
    val srcRoot: java.io.File = layout.projectDirectory.dir("src/test").asFile
    val resultsRoot: java.io.File = layout.buildDirectory.dir("test-results").get().asFile
    doLast {
        fun readText(f: java.io.File) = f.readText(Charsets.UTF_8)
        val wanted = mutableListOf<Pair<java.io.File, String>>()
        val sourceFiles: List<java.io.File> = srcRoot.walkTopDown()
            .filter { it.isFile && (it.name.endsWith(".kt") || it.name.endsWith(".java")) }
            .toList()
        for (f in sourceFiles) {
            val body = readText(f)
            if (!body.contains("@RunWith(RobolectricTestRunner::class)") &&
                !body.contains("@RunWith(RobolectricTestRunner.class)")
            ) continue
            val pkg = Regex("^\\s*package\\s+([\\w.]+)", RegexOption.MULTILINE).find(body)?.groupValues?.get(1) ?: ""
            val cls = Regex("^\\s*(?:open\\s+|internal\\s+|abstract\\s+)*class\\s+(\\w+)", RegexOption.MULTILINE)
                .find(body)?.groupValues?.get(1)
            if (cls == null) {
                println("::error file=${f.path}::ملف Robolectric من غير سطر class — مش قادر أفحصه")
                continue
            }
            wanted.add(f to (if (pkg.isEmpty()) cls else "$pkg.$cls"))
        }
        val ran = mutableSetOf<String>()
        val zero = mutableSetOf<String>()
        // فشل التيست وفشل الفئة حاجتين مختلفين: failures يعني التوقع غلط، و errors يعني
        // الفئة نفسها وقعت (Before أو static initialiser) والتيستات ماتشغلتش. عدّاد C02
        // بيقرا failures بس، فسويت كل التيستات error كانت بتطلع PASS.
        val failed = mutableMapOf<String, Pair<Int, Int>>()
        var infra = false
        if (resultsRoot.exists()) {
            val resultFiles: List<java.io.File> = resultsRoot.walkTopDown()
                .filter { it.isFile && it.name.startsWith("TEST-") && it.name.endsWith(".xml") }
                .toList()
            for (f in resultFiles) {
                val body = readText(f)
                if (body.contains("MavenArtifactFetcher") || body.contains("ExecutionException")) infra = true
                val fq = f.name.removePrefix("TEST-").removeSuffix(".xml")
                ran.add(fq)
                fun attr(name: String): Int =
                    Regex("\\b$name=\"(\\d+)\"").find(body)?.groupValues?.get(1)?.toIntOrNull() ?: 0
                if (attr("tests") == 0) zero.add(fq)
                if (attr("failures") > 0 || attr("errors") > 0) failed[fq] = attr("failures") to attr("errors")
            }
        }
        val missing = wanted.filter { it.second !in ran }
        println("robolectric classes in sources: ${wanted.size}, with a result file: ${wanted.size - missing.size}")
        missing.forEach { (f, fq) ->
            println("::error file=${f.path}::$fq never produced a result file - the class did not start")
        }
        zero.sorted().forEach { fq ->
            println("::error::$fq produced a result file with 0 tests - it started and ran nothing")
        }
        // الفشل والخطأ حاجتين: التوقع غلط ≠ الفئة وقعت قبل ما التيست يبدأ.
        failed.toSortedMap().forEach { (fq, counts) ->
            val f = counts.first
            val e = counts.second
            val what = when {
                f > 0 && e > 0 -> "$f test failure(s) and $e error(s) - errors are the class throwing outside a test (Before or a static initialiser)"
                e > 0 -> "$e error(s) - the class threw outside a test (Before or a static initialiser), so its tests never ran"
                else -> "$f test failure(s) - the tests ran and the expectation was wrong"
            }
            println("::error::$fq: $what")
        }
        if (missing.isNotEmpty() || zero.isNotEmpty() || failed.isNotEmpty()) {
            if (infra) println(
                "cause: a Maven artifact fetch failed in this run (MavenArtifactFetcher) - " +
                    "counted as one infrastructure failure, not as ${missing.size + zero.size} separate test failure(s)"
            )
            throw GradleException(
                "Robolectric classes did not pass: " +
                    (missing.map { it.second } + zero + failed.keys).distinct().joinToString(", ")
            )
        }
    }
}

tasks.withType<Test>().configureEach { finalizedBy(robolectricClassesRan) }

// ---------------------------------------------------------------------------------------
// الـandroidTest هو اللي بيشتغل على التليفون، ومحدش كان بيترجمه غير شريحة الجهاز.
// C02 كان بيطلع أخضر (146/0/20) والمصدر اللي بيتشغّل على جهاز مش بيترجم أصلاً — تلات
// مراجع مش محلولة في 4ce49b6، والتليفون عمره ما شاف تيست. المهمة دي بتربط ترجمة
// androidTest على أي Test، فأول ما المصدر يتكسر الـC02 يبقى أحمر مش أخضر.
tasks.withType<Test>().configureEach { dependsOn("compileDemoAndroidTestKotlin") }

// ---------------------------------------------------------------------------------------
// **علبة الفحص (`compilekit`)** — العمال ماعندهمش Android SDK ولا Gradle، فمش قادرين
// يقولوا «الشجرة بتكومبايل» قبل ما يسلّموا. أربع دفعات ورا بعض رجعت من الـCI على import
// ناقص أو باراميتر ناقص، وكل واحدة كلّفت رن ~٢٠ دقيقة. البوابة الستاتيكية والهارنس
// بيقيسوا `core/` بس — `ui/` عمره ما اتقيس محليًا.
//
// المهمة دي بتطلّع مرة واحدة كل حاجة الكومبايل محتاجها، والفريق بينزّلها ويشغّل
// `tools/check.sh` عنده في دقيقتين: `android.jar` + مكتبات الكومبايل + `R.jar` بتاع
// الموارد + الـclasses اللي بتتولّد (زي `BuildConfig`) اللي مش موجودة في `app/src`.
//
// **ليه الكلاس ده مش `doLast` بيلمس `project`:** الريبو شغّال بـ
// `org.gradle.configuration-cache=true`، وأي لمس لـ`project` (أو `tasks.getByName`، أو
// `android`، أو `layout`) وقت التنفيذ بيوقّع الرن بـ
// «Cannot read field "$$implicitReceiver_Project" because "$this" is null».
// فالـclasspath كله بيتجمّع وقت الإعداد وبيوصل للمهمة كـinputs، والـ`@TaskAction`
// بيتعامل مع ملفات وبس.
//
// **مش بديل عن `acceptance`.** دي بتقول «الشجرة مكسورة ولا لأ» وخلاص.
// ---------------------------------------------------------------------------------------
abstract class ExportCompileKit : DefaultTask() {

    /** `android.jar` + مكتبات الكومبايل (الـAARs بتوصل هنا كـclasses.jar بعد تحويل AGP) + `R.jar`. */
    @get:InputFiles
    @get:PathSensitive(PathSensitivity.NAME_ONLY)
    abstract val kitJars: ConfigurableFileCollection

    /** ناتج جافا (`BuildConfig` وغيره) — اللي مش موجود في `app/src`. */
    @get:InputFiles
    @get:PathSensitive(PathSensitivity.RELATIVE)
    abstract val javaClasses: ConfigurableFileCollection

    /** ناتج كوتلن — للوضع السريع (ملف واحد) بس، مش للفحص الكامل. */
    @get:InputFiles
    @get:PathSensitive(PathSensitivity.RELATIVE)
    abstract val kotlinClasses: ConfigurableFileCollection

    @get:Input
    abstract val kotlinVersion: Property<String>

    @get:Input
    abstract val compileSdk: Property<Int>

    @get:Input
    @get:Optional
    abstract val commit: Property<String>

    /** مسار الريبو — للـgit اللي بيقرا الكوميت لو الـCI مادّهوش في البيئة. */
    @get:Internal
    abstract val rootPath: Property<String>

    @get:OutputDirectory
    abstract val outDir: DirectoryProperty

    @TaskAction
    fun export() {
        val out = outDir.get().asFile
        out.deleteRecursively()
        val lib = out.resolve("lib").apply { mkdirs() }

        // الفلترة على `jar` بس: الملفات اللي مش jar (مجلدات، .aar خام) مش بتنفع `kotlinc`.
        val jars = kitJars.files.filter { it.isFile && it.extension == "jar" }
        jars.forEachIndexed { i, f -> f.copyTo(lib.resolve("$i-${f.name}"), overwrite = true) }

        // **جافا بس في `app/`، وكومبايل الكوتلن في `classes/` منفصل:** لو كل الـclasses
        // (بما فيها اللي بيتولّد من نفس المصدر) اتحطّت على الـclasspath، فحص الشجرة كلها
        // بيبقى بيكدب: ملف بينادي على دالة اتشالت من ملف تاني بيلاقيها في النسخة القديمة
        // ويعدّي. `classes/` بتتستخدم في الوضع السريع بس، و`tools/check.sh` بيقولها صريح.
        javaClasses.files.filter { it.isDirectory }
            .forEach { it.copyRecursively(out.resolve("app"), overwrite = true) }
        kotlinClasses.files.filter { it.isDirectory }
            .forEach { it.copyRecursively(out.resolve("classes"), overwrite = true) }

        // العلبة بتقول هي مبنية على إيه: اللي بيفحص لازم يعرف إنها من نفس الفرع، وإلا
        // «بيتجمّع» بيبقى كلام عن كود تاني خالص.
        out.resolve("kit.txt").writeText(
            buildString {
                appendLine("kotlin=" + kotlinVersion.get())
                appendLine("compileSdk=" + compileSdk.get())
                appendLine("variant=demo")
                appendLine("commit=" + (commit.orNull?.takeIf { it.isNotBlank() } ?: gitSha()))
                appendLine("jars=" + jars.size)
            }
        )
        println("compilekit: ${out.absolutePath} (${jars.size} jars)")
    }

    // الـgit بيتنفّذ **وقت التنفيذ** مش وقت الإعداد: الـconfiguration cache بيعتبر أي
    // عملية خارجية وقت الإعداد مشكلة، والريبو ده شغّال بالـcache.
    private fun gitSha(): String = try {
        ProcessBuilder("git", "-C", rootPath.get(), "rev-parse", "--short", "HEAD")
            .redirectErrorStream(true).start().inputStream.bufferedReader().readText()
            .trim().lineSequence().firstOrNull() ?: "unknown"
    } catch (e: Exception) {
        "unknown"
    }
}

// **`afterEvaluate` مقصودة:** AGP بتعمل مهام `compileDemoKotlin` و`compileDemoJavaWithJavac`
// بعد ما السكربت يخلص، فـ`tasks.named` وقت الإعداد بيرمي «Task with name ... not found»
// (نفس اللي حصل مع `assembleDemo` فوق). الـconfiguration cache بيتعامل معاها عادي.
afterEvaluate {
    val kitKotlin = tasks.named<org.jetbrains.kotlin.gradle.tasks.KotlinCompile>("compileDemoKotlin")
    val kitJava = tasks.named<JavaCompile>("compileDemoJavaWithJavac")
    // **`R.jar` بالاسم.** بيظهر جوه `kc.libraries` ساعات وساعات لأ حسب ترتيب حل الـclasspath،
    // و`R` مستخدم في ٢٣ ملف: علبة من غيره بتفشل على كل حاجة فيها `R.` وتبقى كدب.
    val kitR = tasks.named("processDemoResources")

    tasks.register<ExportCompileKit>("exportCompileKit") {
        group = "verification"
        description = "يطلّع علبة فيها classpath الكومبايل كامل (app/build/compilekit) عشان فحص محلي من غير SDK."
        dependsOn(kitKotlin, kitJava, kitR)
        kitJars.from(android.bootClasspath, kitKotlin.map { it.libraries }, kitR.map { it.outputs.files })
        javaClasses.from(kitJava.map { it.destinationDirectory })
        kotlinClasses.from(kitKotlin.map { it.destinationDirectory })
        kotlinVersion.set(libs.versions.kotlin.get())
        compileSdk.set(android.compileSdk ?: 0)
        // في الـCI الكوميت بييجي من البيئة؛ محليًا المهمة بتقراه من git وقت التنفيذ.
        commit.set(System.getenv("GITHUB_SHA")?.take(7) ?: "")
        rootPath.set(rootDir.absolutePath)
        outDir.set(layout.buildDirectory.dir("compilekit"))
    }
}
