package com.drbadr.myclinic.ui

/**
 * من معرّف المسار اللي جوه الإشعار لشاشة.
 *
 * الإشعار بيحمل معرّف نصي بس (مفيش اسم مريض ولا مبلغ)، والتحويل هنا عشان
 * `MainActivity` ما تعرفش تفاصيل المسارات، و`App.kt` يفضل زي ما هو.
 */
object NotificationRoutes {

    fun of(id: String): Route? = when (id) {
        "home" -> Route.Home
        "bookings" -> Route.Bookings
        "patients" -> Route.Patients
        "accounts" -> Route.Accounts
        "payments" -> Route.Payments
        "expenses" -> Route.Expenses
        "supplies" -> Route.Supplies
        "prescriptions" -> Route.Prescriptions
        "reports" -> Route.Reports
        "settings" -> Route.Settings
        "notifications" -> Route.Notifications
        else -> null
    }
}
