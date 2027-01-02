package com.drbadr.myclinic

object BuildConfig {
    const val READ_ONLY = false
    const val DEMO_MODE = false
    const val FB_API_KEY = "test-key"
    const val FB_PROJECT_ID = "test-project"
    const val FB_APP_ID = "1:000:android:abc"
    const val DEMO_PASSWORD = ""
    // النسخة الاحتياطية بتكتب إصدار التطبيق ومسار العيادة في المانيفست.
    const val VERSION_NAME = "1.0.0 (test)"
    const val CLINIC_PATH = "clinics/main2"
    /** نوع البناء: `probe` مابيبعتش تنبيهات للعيادة الحقيقية ([PushAlert]). */
    const val BUILD_TYPE = "clinic"
    const val VERSION_CODE = 2389
}
