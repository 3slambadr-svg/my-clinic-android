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
}
