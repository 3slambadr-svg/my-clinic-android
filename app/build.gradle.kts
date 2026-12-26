plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
}

// ---------------------------------------------------------------------------------------
// إعدادات السحابة، ونسخة الـ CI (citest). مكانها هنا فوق عشان الحارس يشتغل **وقت
// الإعداد**، قبل ما أي مهمة تجمع حاجة. حارس بيشتغل بعد التجميع مش حارس.
// ---------------------------------------------------------------------------------------

// إعدادات Firebase بتيجي من local.properties أو متغيرات البيئة — **مش** من الريبو.
// الريبو عام، فمفيش مفتاح ولا project id مكتوب فيه. لو مفيش إعدادات، التطبيق بيشتغل
// على البيانات التجريبية (demo) وكل حاجة تفضل شغالة.
val fbApiKey = (project.findProperty("MYCLINIC_FB_API_KEY") as String?)
    ?: System.getenv("MYCLINIC_FB_API_KEY") ?: ""
val fbProjectId = (project.findProperty("MYCLINIC_FB_PROJECT_ID") as String?)
    ?: System.getenv("MYCLINIC_FB_PROJECT_ID") ?: ""
val fbAppId = (project.findProperty("MYCLINIC_FB_APP_ID") as String?)
    ?: System.getenv("MYCLINIC_FB_APP_ID") ?: ""

// نسخة الـ CI (`citest`) بتتكلم مع عالم تاني، وممنوع تلمس مشروع العيادة:
//
//   * emulator — Auth و Firestore إيميوليتور على جهاز الـ CI نفسه (10.0.2.2 من
//     جوه الإيميوليتور). مفيش حساب، ومفيش مفتاح، ومفيش حاجة تتسرّب. القيم اللي
//     بتتحقن في النسخة دي مخترعة وشكلها صالح بس عشان الـ SDK يشتغل، و
//     `useEmulator` في Cloud.init بيحوّل كل طلب للإيميوليتور.
//   * project — مشروع Firebase مؤقت لليوم ده بس، ومفيهوش ولا مريض حقيقي.
//     معرّفه **لازم** يبدأ بـ`ci-`. السبب مش شكلي: الريبو عام، وأي إعداد بيوصل
//     لـ Actions في ريبو عام ممكن يتسرّب؛ المشروع المؤقت بيخلي التسريب مالهوش
//     قيمة، والبادئة بتضمن إن المشروع اللي بيتسرّب مستحيل يكون مشروع العيادة.
//
// الاتنين تحت خط واحد: نسخة الـ CI بتتبني بأمر صريح، والبناء بيفشل بدل ما يخمّن.
val ciBackend = (project.findProperty("MYCLINIC_CI_BACKEND") as String?)
    ?: System.getenv("MYCLINIC_CI_BACKEND") ?: ""
val ciProjectId = (project.findProperty("MYCLINIC_CI_FB_PROJECT_ID") as String?)
    ?: System.getenv("MYCLINIC_CI_FB_PROJECT_ID") ?: ""
val ciApiKey = (project.findProperty("MYCLINIC_CI_FB_API_KEY") as String?)
    ?: System.getenv("MYCLINIC_CI_FB_API_KEY") ?: ""
val ciAppId = (project.findProperty("MYCLINIC_CI_FB_APP_ID") as String?)
    ?: System.getenv("MYCLINIC_CI_FB_APP_ID") ?: ""
val ciEmail = (project.findProperty("MYCLINIC_CI_EMAIL") as String?)
    ?: System.getenv("MYCLINIC_CI_EMAIL") ?: ""
val ciPassword = (project.findProperty("MYCLINIC_CI_PASSWORD") as String?)
    ?: System.getenv("MYCLINIC_CI_PASSWORD") ?: ""

fun citestFail(why: String): Nothing = throw GradleException("citest: $why")

// المهمة اللي بتتبني بتحكم الحارس: أي حاجة اسمها فيه `citest`، أو أي إعداد CI موجود.
val citestRequested = gradle.startParameter.taskNames.any { it.contains("citest", ignoreCase = true) }
if (citestRequested || ciBackend.isNotBlank()) {
    when (ciBackend) {
        "emulator" -> {}
        "project" -> {
            if (ciProjectId.isBlank() || ciApiKey.isBlank() || ciAppId.isBlank()) {
                citestFail(
                    "MYCLINIC_CI_BACKEND=project محتاج التلاتة: " +
                        "MYCLINIC_CI_FB_PROJECT_ID و MYCLINIC_CI_FB_API_KEY و MYCLINIC_CI_FB_APP_ID. " +
                        "نسخة CI من غير إعدادات بتفشل، مابتقعش على مشروع تاني."
                )
            }
            if (!ciProjectId.startsWith("ci-")) {
                citestFail(
                    "معرّف مشروع الـ CI لازم يبدأ بـ`ci-` (اللي وصل: '${ciProjectId.take(6)}…'). " +
                        "ده اللي بيمنع أي تشغيل CI إنه يوجّه نفسه لمشروع العيادة، ويفشل مقفول."
                )
            }
            if (!ciAppId.contains(":android:")) {
                citestFail("معرّف تطبيق الـ CI لازم يكون معرّف أندرويد (…:android:…)، مش ويب")
            }
            if (ciEmail.isBlank() || ciPassword.isBlank()) {
                citestFail("تشغيل الـ CI محتاج إيميل وباسورد لحسابه هو، مش لحساب الدكتور")
            }
        }
        else -> citestFail("MYCLINIC_CI_BACKEND لازم يكون 'emulator' أو 'project' (اللي وصل: '$ciBackend')")
    }
}

// والاتجاه التاني كمان: ولا نوع بناء تاني مسموح له يشيل مشروع CI. لو حد حط معرّف
// `ci-` في إعدادات التطبيق الحقيقية، البناء بيفشل — بدل ما تطلع نسخة بتتكلم مع
// مشروع مؤقت وتبان سليمة.
if (fbProjectId.startsWith("ci-")) {
    citestFail("MYCLINIC_FB_PROJECT_ID بيشاور على مشروع ci-؛ إعدادات الـ CI ممنوعة على أي نوع بناء غير citest")
}

android {
    namespace = "com.drbadr.myclinic"
    compileSdk = 35

    // إعدادات Firebase بقت فوق `android { }` — الحارس بيشتغل وقت الإعداد ومحتاجها.
    // نفس المتغيرات، مش نسخة تانية.

    defaultConfig {
        applicationId = "com.drbadr.myclinic"
        minSdk = 26
        targetSdk = 35
        versionCode = 1
        versionName = "1.0.0"
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        // اختبارات الجهاز بتتبني على demo، مش على debug. debug بيحمل مفاتيح
        // السحابة الحقيقية، واختبار بيكتب على مشروع الدكتور مش اختبار — ده حادث.
        // من غير السطر ده مفيش مهام connectedDemo* أصلاً (الافتراضي debug).
        testBuildType = "demo"
    }

    // حقول الـ CI موجودة في **كل** نوع بناء (فاضية إلا في citest) عشان الكود المشترك
    // في app/src/main و app/src/androidTest يقدر يشاور عليها من غير تفرّع على النوع.
    fun ciFields(
        t: com.android.build.api.dsl.BuildType,
        backend: String = "",
        email: String = "",
        password: String = "",
    ) {
        val ciHost = (project.findProperty("MYCLINIC_CI_HOST") as String?)
            ?: System.getenv("MYCLINIC_CI_HOST") ?: "10.0.2.2"
        val fsPort = (project.findProperty("MYCLINIC_CI_FIRESTORE_PORT") as String?)
            ?: System.getenv("MYCLINIC_CI_FIRESTORE_PORT") ?: "8080"
        val authPort = (project.findProperty("MYCLINIC_CI_AUTH_PORT") as String?)
            ?: System.getenv("MYCLINIC_CI_AUTH_PORT") ?: "9099"
        t.buildConfigField("String", "CI_BACKEND", "\"$backend\"")
        t.buildConfigField("String", "CI_HOST", "\"$ciHost\"")
        t.buildConfigField("int", "CI_FIRESTORE_PORT", "$fsPort")
        t.buildConfigField("int", "CI_AUTH_PORT", "$authPort")
        t.buildConfigField("String", "CI_EMAIL", "\"$email\"")
        t.buildConfigField("String", "CI_PASSWORD", "\"$password\"")
    }

    buildTypes {
        debug {
            buildConfigField("boolean", "DEMO_MODE", "false")
            buildConfigField("String", "FB_API_KEY", "\"$fbApiKey\"")
            buildConfigField("String", "FB_PROJECT_ID", "\"$fbProjectId\"")
            buildConfigField("String", "FB_APP_ID", "\"$fbAppId\"")
            buildConfigField("String", "DEMO_PASSWORD", "\"\"")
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
            buildConfigField("boolean", "DEMO_MODE", "false")
            buildConfigField("boolean", "READ_ONLY", "false")
            buildConfigField("String", "FB_API_KEY", "\"$fbApiKey\"")
            buildConfigField("String", "FB_PROJECT_ID", "\"$fbProjectId\"")
            buildConfigField("String", "FB_APP_ID", "\"$fbAppId\"")
            buildConfigField("String", "DEMO_PASSWORD", "\"\"")
            matchingFallbacks += listOf("debug")
        }
        // نسخة الـ CI: نفس التطبيق، على عالم مؤقت، ومفيش فيها أي إعداد بيوصل
        // لمشروع العيادة. مابتتبنيش في أي مسار عادي (مفيش `assembleDemo` ولا
        // release بيعتمد عليها)، وبتتبني بأمر صريح بس، والحارس فوق بيفشل لو
        // الإعداد ناقص أو مش `ci-`.
        create("citest") {
            initWith(getByName("debug"))
            applicationIdSuffix = ".citest"
            versionNameSuffix = "-citest"
            buildConfigField("boolean", "DEMO_MODE", "false")
            buildConfigField("boolean", "READ_ONLY", "false")
            val emu = ciBackend == "emulator"
            val proj = ciBackend == "project"
            // في وضع الإيميوليتور القيم دي مش سر ولا مشروع حقيقي: شكل صالح وبس،
            // و`useEmulator` بيمنع أي طلب يخرج للسحابة.
            buildConfigField("String", "FB_API_KEY", "\"${if (emu) "emulator-only" else if (proj) ciApiKey else ""}\"")
            buildConfigField("String", "FB_PROJECT_ID", "\"${if (emu) "demo-clinic" else if (proj) ciProjectId else ""}\"")
            buildConfigField("String", "FB_APP_ID", "\"${if (emu) "1:000000000000:android:citest" else if (proj) ciAppId else ""}\"")
            buildConfigField("String", "DEMO_PASSWORD", "\"\"")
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
        }
    }

    // الحقول الفاضية لكل نوع بناء، وبعدها القيم في citest وحدها.
    listOf("debug", "release", "demo", "readonly", "clinic").forEach { ciFields(buildTypes.getByName(it)) }
    ciFields(buildTypes.getByName("citest"), ciBackend, ciEmail, ciPassword)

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
    // نفس السبب: createComposeRule() محتاج الـ manifest، و citest نوع بناء مستقل.
    "citestImplementation"("androidx.compose.ui:ui-test-manifest")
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
