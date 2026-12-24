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
    }

    buildTypes {
        debug {
            buildConfigField("boolean", "DEMO_MODE", "false")
            buildConfigField("String", "FB_API_KEY", "\"$fbApiKey\"")
            buildConfigField("String", "FB_PROJECT_ID", "\"$fbProjectId\"")
            buildConfigField("String", "FB_APP_ID", "\"$fbAppId\"")
            buildConfigField("String", "DEMO_PASSWORD", "\"\"")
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
            matchingFallbacks += listOf("debug")
        }
        release {
            isMinifyEnabled = false
            buildConfigField("boolean", "DEMO_MODE", "false")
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
}
