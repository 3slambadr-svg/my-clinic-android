package com.drbadr.myclinic.ui

import android.content.Intent
import android.net.Uri
import com.drbadr.myclinic.core.Wa

object RxShare {
    fun intent(phone: String, text: String): Intent? {
        val intl = international(phone) ?: return null
        val q = if (text.isBlank()) "" else "?text=" + Uri.encode(text)
        return Intent(Intent.ACTION_VIEW, Uri.parse("https://wa.me/$intl$q")).setPackage(Wa.BUSINESS)
    }

    /** رقم مصري للصيغة الدولية: 01000000001 -> 201000000001. أقل من ٩ أرقام = مش رقم. */
    fun international(phone: String): String? {
        val digits = phone.filter { it.isDigit() }
        if (digits.length < 9) return null
        val noZero = if (digits.startsWith("0")) digits.substring(1) else digits
        return if (noZero.startsWith("20")) noZero else "20$noZero"
    }
}
