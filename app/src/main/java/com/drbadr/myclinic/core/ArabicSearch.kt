package com.drbadr.myclinic.core

/**
 * تطبيع ومطابقة النص العربي — في مكان واحد للتطبيق كله.
 *
 * كانت الدوال دي جوّه `BookingsScreen.kt` وبس، فبحث الحجوزات كان بيتعامل مع «احمد» و«أحمد»
 * كأنهم ناس مختلفين، وبحث المرضى في الهيدر (Shell.kt) كان بيقارن `contains` بالحرف ومابيعرفش
 * حاجة عن الهمزات ولا الأرقام العربية. نفس المرض اللي في مستند الحجز: منطق واحد مكتوب في
 * شاشة واحدة ومش مستخدم في التانية.
 *
 * المنطق ده هو اللي كان في شاشة الحجوزات (اتنقل زي ما هو، مش اتكتب تاني)، وزوّد عليه
 * قاعدة «ال»: الدكتور بيكتب «السيد» والمريض متسجل «سيد» — أو العكس.
 */

/** تطبيع النص زي Search.norm في التطبيق القديم: أ/إ/آ = ا، ى/ئ = ي، ة = ه، وأرقام عربية = لاتينية. */
fun arabicNorm(text: String): String {
    val out = StringBuilder(text.length + 4)
    var lastSpace = false
    for (raw in text) {
        var c = raw
        if (c in '\u064B'..'\u065F' || c == '\u0670' || c == '\u0640') continue
        if (c == '\u200B' || c == '\u200C' || c == '\u200D' || c == '\u200E' || c == '\u200F' || c == '\uFEFF') continue
        if (c == '\u0621') continue
        when (c) {
            '\u0623', '\u0625', '\u0622', '\u0671' -> c = '\u0627'
            '\u0649', '\u0626', '\u06CC' -> c = '\u064A'
            '\u0624' -> c = '\u0648'
            '\u0629' -> c = '\u0647'
            '\u06A9' -> c = '\u0643'
        }
        if (c in '\u0660'..'\u0669') c = '0' + (c - '\u0660')
        else if (c in '\u06F0'..'\u06F9') c = '0' + (c - '\u06F0')
        if (c.isWhitespace() || c == '\u00A0') {
            if (out.isNotEmpty() && !lastSpace) {
                out.append(' ')
                lastSpace = true
            }
            continue
        }
        out.append(c)
        lastSpace = false
    }
    return out.toString().trim().lowercase()
}

/** نفس التطبيع من غير أي حاجة مش حرف أو رقم — للمقارنة اللي مش فارقة فيها المسافات. */
fun arabicKey(text: String): String = arabicNorm(text).filter { it.isLetterOrDigit() }

/** الأرقام بس، عربية كانت أو لاتينية. */
fun arabicDigits(text: String): String {
    val out = StringBuilder()
    for (raw in text) {
        var c = raw
        if (c in '\u0660'..'\u0669') c = '0' + (c - '\u0660')
        else if (c in '\u06F0'..'\u06F9') c = '0' + (c - '\u06F0')
        if (c in '0'..'9') out.append(c)
    }
    return out.toString()
}

/** الرقم المصري: من غير الصفر الأول ومن غير كود الدولة. */
fun egyptianPhoneKey(text: String): String {
    var d = arabicDigits(text)
    if (d.startsWith("00")) d = d.substring(2)
    if (d.startsWith("20") && d.length > 10) d = d.substring(2)
    var i = 0
    while (i < d.length - 1 && d[i] == '0') i++
    return d.substring(i)
}

/**
 * «ال» التعريف بتتشال من أول كل كلمة — الطرفين بيتقارنوا بالشكلين، فاللي بيكتب «السيد»
 * بيلاقي «سيد»، واللي بيكتب «سيد» بيلاقي «السيد».
 */
fun withoutDefiniteArticle(folded: String): String =
    folded.split(' ').joinToString(" ") { w ->
        if (w.length > 2 && w.startsWith("ال")) w.substring(2) else w
    }

/** الكلمة موجودة في الاسم — بالشكلين، وبكل كلمة لو البحث كذا كلمة. */
fun nameMatches(query: String, name: String): Boolean {
    val q = arabicNorm(query)
    if (q.isEmpty()) return true
    val n = arabicNorm(name)
    if (n.isEmpty()) return false
    val qa = withoutDefiniteArticle(q)
    val na = withoutDefiniteArticle(n)
    if (n.contains(q) || na.contains(qa)) return true
    val qk = arabicKey(query)
    if (qk.isNotEmpty() && (arabicKey(name).contains(qk) || arabicKey(withoutDefiniteArticle(name)).contains(qk))) return true
    val parts = qa.split(' ')
    if (parts.size > 1) {
        var all = true
        for (part in parts) {
            if (part.isEmpty()) continue
            if (!na.contains(part)) {
                all = false
                break
            }
        }
        if (all) return true
    }
    return false
}

/** الرقم موجود — من غير ما تفرق المسافات ولا الشرطات ولا الصفر الأول. */
fun phoneMatches(query: String, phone: String): Boolean {
    val qd = arabicDigits(query)
    if (qd.length < 3) return false
    val qk = egyptianPhoneKey(qd)
    val pk = egyptianPhoneKey(phone)
    if (qk.isEmpty() || pk.isEmpty()) return false
    if (pk.contains(qk)) return true
    return pk.length >= 7 && qk.contains(pk)
}

/** الاسم أو الرقم — نفس اللي شاشة الحجوزات بتستخدمه. */
fun patientMatches(query: String, name: String, phone: String): Boolean =
    nameMatches(query, name) || phoneMatches(query, phone)
