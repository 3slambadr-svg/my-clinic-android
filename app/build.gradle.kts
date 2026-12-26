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
}
