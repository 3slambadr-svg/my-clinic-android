package com.drbadr.myclinic.core

import android.content.Context
import java.time.ZonedDateTime

object NotificationCenter {
    val sent = mutableListOf<String>()
    fun reminder(
        ctx: Context, key: String, title: String, body: String, route: String,
        details: List<Pair<String, String>> = emptyList()
    ) {
        sent.add(key)
    }
    fun reset() { sent.clear() }
}

object ReminderLog {
    private val sentKeys = mutableSetOf<String>()
    fun wasSent(ctx: Context, key: String): Boolean = sentKeys.contains(key)
    fun markSent(ctx: Context, key: String, at: ZonedDateTime) { sentKeys.add(key) }
    fun reset() { sentKeys.clear() }
}

object DeviceRegistry {
    @Volatile var accounts = true
    @Volatile var currentRole = Role.ADMIN
    fun canSeeAccounts(ctx: Context): Boolean = accounts
    fun role(ctx: Context): Role = currentRole
    fun rememberRole(ctx: Context, role: Role) { currentRole = role }
}

/** سجل الأخطاء في الهارنس: بنسجّل اللي كان هيتبعت، عشان الفحص يشوفه. */
object AlertLog {
    val recorded = mutableListOf<Pair<String, String>>()
    fun record(ctx: Context, title: String, body: String) { recorded.add(title to body) }
    fun reset() { recorded.clear() }
}
